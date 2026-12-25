import http from "node:http";
import { readFileSync } from "node:fs";
import { resolve } from "node:path";
import { fileURLToPath } from "node:url";
import { MemoryStore } from "./memoryStore.mjs";
import { evaluateRepeatAttempt, generateTutorTurn } from "./aiTutor.mjs";
import {
  evaluateSpeakingTest,
  getDailyLesson,
  getListeningQuiz,
  getMissionById,
  ROLEPLAY_MISSIONS,
} from "./dailyLessons.mjs";
import {
  evaluatePlacementTest,
  getGrammarLessons,
  PLACEMENT_QUESTIONS,
} from "./cefrCurriculum.mjs";
import { getLessonBookById, listLessonBooks } from "./lessonBooks.mjs";
import {
  getAllVocab100Words,
  getVocab100LessonById,
  listVocab100Lessons,
} from "./vocab100Lessons.mjs";
import {
  getBookPhraseCount,
  getBookPhrasesPage,
  getTotalPhraseBankCount,
} from "./phraseBankEngine.mjs";
import {
  BUSINESS_QUICK_TEMPLATES,
  translateBusinessMessage,
} from "./businessTranslator.mjs";
import {
  evaluateDocumentSentence,
  extractUploadedText,
  splitIntoPracticeSentences,
} from "./docParser.mjs";
import { createTraceId, ERROR_CODES, mapErrorToCode } from "./errorCodes.mjs";

const APP_RELEASE_INFO = {
  latestVersionCode: 10,
  latestVersionName: "2.4.0",
  minSupportedVersionCode: 1,
  forceUpdate: false,
  downloadUrl:
    process.env.APK_DOWNLOAD_URL ||
    "https://github.com/fcvichhai2-maker/ai-speaking-friend/releases/download/latest/ai-speaking-friend-latest.apk",
  releasePageUrl: "https://github.com/fcvichhai2-maker/ai-speaking-friend/releases/latest",
  releaseNotesKm:
    "v2.4.0 (1-Tap In-App Auto-Update!): ចុចអាប់ដេតផ្ទាល់ក្នុង App មានរបារ % (0-100%) ហើយលោត Install ស្វ័យប្រវត្តិ — លែងបាច់ដោនឡូតដៃទៀតហើយ! បូកបន្ថែម Busuu CEFR, 12 សៀវភៅ, 300 ពាក្យ + SRS!",
};

function loadEnvFile(envPath = resolve(process.cwd(), ".env")) {
  try {
    const content = readFileSync(envPath, "utf8");
    for (const rawLine of content.split(/\r?\n/)) {
      const line = rawLine.trim();
      if (!line || line.startsWith("#")) continue;
      const eq = line.indexOf("=");
      if (eq === -1) continue;
      const key = line.slice(0, eq).trim();
      const value = line.slice(eq + 1).trim();
      if (key && process.env[key] === undefined) {
        process.env[key] = value;
      }
    }
  } catch {
    // .env is optional
  }
}

loadEnvFile();

const MAX_BODY_BYTES = 32 * 1024;

const SECURITY_HEADERS = {
  "X-Content-Type-Options": "nosniff",
  "X-Frame-Options": "DENY",
  "Referrer-Policy": "no-referrer",
  "X-XSS-Protection": "1; mode=block",
  "Permissions-Policy": "geolocation=(), camera=()",
};

function sendJson(res, statusCode, payload) {
  const body = JSON.stringify(payload);
  res.writeHead(statusCode, {
    "Content-Type": "application/json; charset=utf-8",
    "Content-Length": Buffer.byteLength(body),
    "Cache-Control": "no-store",
    ...SECURITY_HEADERS,
  });
  res.end(body);
}

function createRateLimiter({ windowMs = 60_000, maxRequests = 120 } = {}) {
  const buckets = new Map();
  return (key) => {
    const now = Date.now();
    let b = buckets.get(key);
    if (!b || now > b.resetAt) {
      b = { count: 0, resetAt: now + windowMs };
      buckets.set(key, b);
    }
    b.count += 1;
    if (buckets.size > 5000) {
      for (const [k, v] of buckets.entries()) {
        if (now > v.resetAt) buckets.delete(k);
      }
    }
    return b.count <= maxRequests;
  };
}

function readJsonBody(req, maxBytes = MAX_BODY_BYTES) {
  return new Promise((resolveBody, rejectBody) => {
    let size = 0;
    const chunks = [];
    req.on("data", (chunk) => {
      size += chunk.length;
      if (size > maxBytes) {
        rejectBody(Object.assign(new Error("Request body too large"), { statusCode: 413 }));
        req.destroy();
        return;
      }
      chunks.push(chunk);
    });
    req.on("end", () => {
      if (chunks.length === 0) return resolveBody({});
      try {
        resolveBody(JSON.parse(Buffer.concat(chunks).toString("utf8")));
      } catch {
        rejectBody(Object.assign(new Error("Invalid JSON body"), { statusCode: 400 }));
      }
    });
    req.on("error", rejectBody);
  });
}

function isAuthorized(req, expectedToken) {
  if (!expectedToken) return true;
  const auth = req.headers.authorization || "";
  return auth === `Bearer ${expectedToken}`;
}

export function createAppServer({
  dataFile = process.env.DATA_FILE || "./data/learning_memory.json",
  apiKey = process.env.GEMINI_API_KEY || "",
  model = process.env.GEMINI_MODEL || "gemini-3.5-flash-lite",
  groqApiKey = process.env.GROQ_API_KEY || "",
  openRouterApiKey = process.env.OPENROUTER_API_KEY || "",
  appClientToken = process.env.APP_CLIENT_TOKEN || "",
  fetchImpl = fetch,
} = {}) {
  const store = new MemoryStore(resolve(dataFile));
  const checkApiRate = createRateLimiter({ windowMs: 60_000, maxRequests: 150 });
  const checkAiRate = createRateLimiter({ windowMs: 60_000, maxRequests: 30 });

  return http.createServer(async (req, res) => {
    const url = new URL(req.url || "/", `http://${req.headers.host || "localhost"}`);
    const method = req.method || "GET";
    const clientIp =
      String(req.headers["x-forwarded-for"] || req.socket?.remoteAddress || "local")
        .split(",")[0]
        .trim();

    try {
      if (method === "GET" && (url.pathname === "/" || url.pathname === "/index.html")) {
        const html = readFileSync(resolve(fileURLToPath(new URL("../public/index.html", import.meta.url))));
        res.writeHead(200, { "Content-Type": "text/html; charset=utf-8", ...SECURITY_HEADERS });
        return res.end(html);
      }

      if (method === "GET" && url.pathname === "/api/health") {
        return sendJson(res, 200, {
          status: "ok",
          service: "ai-speaking-friend-backend",
          version: APP_RELEASE_INFO.latestVersionName,
          aiConfigured: Boolean(apiKey),
          model,
          timestamp: new Date().toISOString(),
        });
      }

      if (method === "GET" && url.pathname === "/api/app-version") {
        return sendJson(res, 200, APP_RELEASE_INFO);
      }

      if (url.pathname.startsWith("/api/") && !checkApiRate(clientIp)) {
        return sendJson(res, 429, {
          error: ERROR_CODES.RATE_LIMITED.km,
          errorCode: ERROR_CODES.RATE_LIMITED.code,
          traceId: createTraceId(),
        });
      }

      if (
        (url.pathname === "/api/chat-turn" || url.pathname === "/api/business-translate") &&
        !checkAiRate(clientIp)
      ) {
        return sendJson(res, 429, {
          error: ERROR_CODES.RATE_LIMITED.km,
          errorCode: ERROR_CODES.RATE_LIMITED.code,
          traceId: createTraceId(),
        });
      }

      if (!isAuthorized(req, appClientToken)) {
        return sendJson(res, 401, {
          error: "Unauthorized",
          errorCode: ERROR_CODES.UNAUTHORIZED.code,
          traceId: createTraceId(),
        });
      }

      if (method === "GET" && url.pathname === "/api/memory") {
        const userId = (url.searchParams.get("userId") || "default").trim().slice(0, 64);
        const profile = await store.getOrCreateProfile(userId);
        const history = await store.getConversation(userId, 20);
        return sendJson(res, 200, { profile, history });
      }

      if (method === "GET" && url.pathname === "/api/daily-words") {
        const topicId = (url.searchParams.get("topic") || "").trim().slice(0, 40);
        return sendJson(res, 200, getDailyLesson(topicId));
      }

      if (method === "GET" && url.pathname === "/api/listening-quiz") {
        const topicId = (url.searchParams.get("topic") || "").trim().slice(0, 40);
        return sendJson(res, 200, getListeningQuiz(topicId));
      }

      if (method === "GET" && url.pathname === "/api/grammar") {
        const level = (url.searchParams.get("level") || "A1").trim().slice(0, 10);
        return sendJson(res, 200, getGrammarLessons(level));
      }

      if (method === "POST" && url.pathname === "/api/grammar-complete") {
        const body = await readJsonBody(req);
        const userId = String(body.userId || "default").trim().slice(0, 64);
        const lessonId = String(body.lessonId || "").trim();
        if (!lessonId) {
          return sendJson(res, 400, { error: "lessonId is required." });
        }
        const profile = await store.recordGrammarCompletion(userId, lessonId);
        return sendJson(res, 200, { profile });
      }

      if (method === "GET" && url.pathname === "/api/placement-test") {
        return sendJson(res, 200, { questions: PLACEMENT_QUESTIONS });
      }

      if (method === "POST" && url.pathname === "/api/placement-test") {
        const body = await readJsonBody(req);
        const userId = String(body.userId || "default").trim().slice(0, 64);
        const evaluation = evaluatePlacementTest(body.answers);
        const profile = await store.setCefrLevel(userId, evaluation.cefrLevel);
        return sendJson(res, 200, { evaluation, profile });
      }

      if (method === "GET" && url.pathname === "/api/docs") {
        const userId = (url.searchParams.get("userId") || "default").trim().slice(0, 64);
        const docs = await store.listUploadedDocs(userId);
        return sendJson(res, 200, { docs });
      }

      if (method === "POST" && url.pathname === "/api/docs/upload") {
        const body = await readJsonBody(req, 4 * 1024 * 1024); // Up to 4MB for Word/Note uploads
        const userId = String(body.userId || "default").trim().slice(0, 64);
        const fileName = String(body.fileName || "lesson.txt").trim();
        const title = String(body.title || fileName.replace(/\.[^.]+$/, "") || "My Lesson").trim();
        const extracted = extractUploadedText({
          fileName,
          contentBase64: body.contentBase64 || "",
          rawText: body.rawText || "",
        });
        const sentences = splitIntoPracticeSentences(extracted);
        if (sentences.length === 0) {
          return sendJson(res, 400, { error: "No readable sentences found in this file." });
        }
        const doc = await store.addUploadedDoc(userId, { title, fileName, sentences });
        const docs = await store.listUploadedDocs(userId);
        return sendJson(res, 200, { doc, docs });
      }

      if (method === "POST" && /^\/api\/docs\/[^/]+\/check$/.test(url.pathname)) {
        const docId = decodeURIComponent(url.pathname.split("/")[3] || "").trim();
        const body = await readJsonBody(req);
        const userId = String(body.userId || "default").trim().slice(0, 64);
        const sentenceIndex = Number(body.sentenceIndex);
        const spokenAttempt = String(body.spokenAttempt || "").trim();
        const doc = await store.getUploadedDoc(userId, docId);
        if (!doc) return sendJson(res, 404, { error: "Uploaded lesson file not found." });
        if (!Number.isInteger(sentenceIndex) || sentenceIndex < 0 || sentenceIndex >= doc.sentences.length) {
          return sendJson(res, 400, { error: "Invalid sentenceIndex." });
        }
        if (!spokenAttempt) return sendJson(res, 400, { error: "spokenAttempt is required." });
        const targetText = doc.sentences[sentenceIndex].text;
        const evaluation = evaluateDocumentSentence(targetText, spokenAttempt);
        const { doc: updatedDoc, profile } = await store.recordDocSentenceCheck(userId, {
          docId,
          sentenceIndex,
          spokenAttempt,
          score: evaluation.score,
          passed: evaluation.passed,
          missingWords: evaluation.missingWords,
        });
        return sendJson(res, 200, { evaluation, doc: updatedDoc, profile });
      }

      if (method === "GET" && url.pathname.startsWith("/api/docs/")) {
        const docId = decodeURIComponent(url.pathname.slice("/api/docs/".length)).trim();
        const userId = (url.searchParams.get("userId") || "default").trim().slice(0, 64);
        const doc = await store.getUploadedDoc(userId, docId);
        if (!doc) return sendJson(res, 404, { error: "Uploaded lesson file not found." });
        return sendJson(res, 200, { doc });
      }

      if (method === "DELETE" && url.pathname.startsWith("/api/docs/")) {
        const docId = decodeURIComponent(url.pathname.slice("/api/docs/".length)).trim();
        const userId = (url.searchParams.get("userId") || "default").trim().slice(0, 64);
        const docs = await store.deleteUploadedDoc(userId, docId);
        return sendJson(res, 200, { docs });
      }

      if (method === "GET" && url.pathname === "/api/business-templates") {
        return sendJson(res, 200, { templates: BUSINESS_QUICK_TEMPLATES });
      }

      if (method === "POST" && url.pathname === "/api/business-translate") {
        const body = await readJsonBody(req);
        const text = String(body.text || "").trim();
        const tone = String(body.tone || "wechat_chat").trim();
        const platform = body.platform === "telegram" ? "telegram" : "wechat";
        if (!text) {
          return sendJson(res, 400, { error: "text is required." });
        }
        if (text.length > 1500) {
          return sendJson(res, 400, { error: "text exceeds maximum length of 1500 characters." });
        }
        const translation = await translateBusinessMessage({
          text,
          tone,
          platform,
          apiKey,
          model,
          groqApiKey,
          openRouterApiKey,
          fetchImpl,
        });
        return sendJson(res, 200, { translation });
      }

      if (method === "GET" && url.pathname === "/api/missions") {
        return sendJson(res, 200, { missions: ROLEPLAY_MISSIONS });
      }

      if (method === "GET" && url.pathname === "/api/books") {
        const level = (url.searchParams.get("level") || "").trim().slice(0, 16);
        const category = (url.searchParams.get("category") || "").trim().slice(0, 40);
        const q = (url.searchParams.get("q") || "").trim().slice(0, 80);
        const userId = (url.searchParams.get("userId") || "default").trim().slice(0, 64);
        const profile = await store.getOrCreateProfile(userId);
        const progressMap = profile.lessonProgress || {};
        const books = listLessonBooks({ level, category, q }).map((b) => {
          const prog = progressMap[b.id] || { practicedLines: [], completed: false, bestScore: 0 };
          return {
            ...b,
            phraseBankCount: getBookPhraseCount(b.id),
            completed: Boolean(prog.completed),
            practicedCount: Array.isArray(prog.practicedLines) ? prog.practicedLines.length : 0,
            bestScore: Number(prog.bestScore) || 0,
          };
        });
        return sendJson(res, 200, {
          books,
          totalBooks: books.length,
          totalPhraseBankCount: getTotalPhraseBankCount(),
          completedCount: (profile.completedLessonIds || []).length,
        });
      }

      if (method === "GET" && /^\/api\/books\/[^/]+\/phrases$/.test(url.pathname)) {
        const bookId = decodeURIComponent(url.pathname.split("/")[3] || "").trim();
        const book = getLessonBookById(bookId);
        if (!book) {
          return sendJson(res, 404, { error: "Lesson book not found." });
        }
        const page = Number(url.searchParams.get("page") || 1);
        const limit = Number(url.searchParams.get("limit") || 20);
        const q = (url.searchParams.get("q") || "").trim().slice(0, 80);
        const random = url.searchParams.get("random") === "true";
        const result = getBookPhrasesPage(book.id, { page, limit, q, random });
        return sendJson(res, 200, result);
      }

      if (method === "GET" && (url.pathname === "/api/book" || url.pathname.startsWith("/api/books/"))) {
        const bookId =
          url.pathname.startsWith("/api/books/")
            ? decodeURIComponent(url.pathname.slice("/api/books/".length)).trim()
            : (url.searchParams.get("id") || "").trim();
        const book = getLessonBookById(bookId);
        if (!book) {
          return sendJson(res, 404, { error: "Lesson book not found." });
        }
        const userId = (url.searchParams.get("userId") || "default").trim().slice(0, 64);
        const profile = await store.getOrCreateProfile(userId);
        const progress = (profile.lessonProgress || {})[book.id] || {
          practicedLines: [],
          completed: false,
          bestScore: 0,
        };
        const linkedMission = getMissionById(book.linkedMissionId);
        const phraseBankCount = getBookPhraseCount(book.id);
        return sendJson(res, 200, { book: { ...book, phraseBankCount }, progress, linkedMission });
      }

      if (method === "POST" && url.pathname === "/api/lesson-progress") {
        const body = await readJsonBody(req);
        const userId = String(body.userId || "default").trim().slice(0, 64);
        const bookId = String(body.bookId || "").trim();
        if (!bookId || !getLessonBookById(bookId)) {
          return sendJson(res, 400, { error: "Valid bookId is required." });
        }
        const profile = await store.recordLessonProgress(userId, {
          bookId,
          lineIndex: typeof body.lineIndex === "number" ? body.lineIndex : null,
          score: typeof body.score === "number" ? body.score : 0,
          completed: Boolean(body.completed),
        });
        return sendJson(res, 200, {
          profile,
          progress: profile.lessonProgress[bookId],
        });
      }

      if (method === "GET" && url.pathname === "/api/vocab-lessons") {
        const userId = (url.searchParams.get("userId") || "default").trim().slice(0, 64);
        const profile = await store.getOrCreateProfile(userId);
        const reviewMap = profile.wordReviews || {};
        const today = new Date(Date.now() + 7 * 60 * 60 * 1000).toISOString().slice(0, 10);
        const lessons = listVocab100Lessons().map((l) => {
          const full = getVocab100LessonById(l.id);
          let learnedCount = 0;
          let masteredCount = 0;
          let dueCount = 0;
          for (const w of full.words) {
            const r = reviewMap[w.id];
            if (r) {
              learnedCount += 1;
              if (r.mastered) masteredCount += 1;
              if (!r.nextReviewDate || r.nextReviewDate <= today) dueCount += 1;
            }
          }
          return { ...l, learnedCount, masteredCount, dueCount };
        });
        return sendJson(res, 200, { lessons });
      }

      if (method === "GET" && url.pathname.startsWith("/api/vocab-lessons/")) {
        const lessonId = decodeURIComponent(url.pathname.slice("/api/vocab-lessons/".length)).trim();
        const lesson = getVocab100LessonById(lessonId);
        if (!lesson) {
          return sendJson(res, 404, { error: "Vocab 100 lesson not found." });
        }
        const userId = (url.searchParams.get("userId") || "default").trim().slice(0, 64);
        const profile = await store.getOrCreateProfile(userId);
        const reviewMap = profile.wordReviews || {};
        const today = new Date(Date.now() + 7 * 60 * 60 * 1000).toISOString().slice(0, 10);
        const words = lesson.words.map((w) => {
          const r = reviewMap[w.id];
          return {
            ...w,
            box: r?.box || 0,
            mastered: Boolean(r?.mastered),
            due: r ? !r.nextReviewDate || r.nextReviewDate <= today : false,
            lastScore: r?.lastScore || 0,
            reviewCount: r?.reviewCount || 0,
            nextReviewDate: r?.nextReviewDate || "",
          };
        });
        return sendJson(res, 200, {
          lesson: {
            id: lesson.id,
            lessonNumber: lesson.lessonNumber,
            level: lesson.level,
            icon: lesson.icon,
            titleEn: lesson.titleEn,
            titleKm: lesson.titleKm,
            subtitleKm: lesson.subtitleKm,
            totalWords: words.length,
          },
          words,
        });
      }

      if (method === "GET" && url.pathname === "/api/review-queue") {
        const userId = (url.searchParams.get("userId") || "default").trim().slice(0, 64);
        const summary = await store.getDueWordReviews(userId);
        let queue = summary.due;
        let isStarterBatch = false;
        if (queue.length === 0) {
          // Recommend up to 10 unlearned words from the 100-word lessons so daily review is always actionable
          const profile = await store.getOrCreateProfile(userId);
          const reviewedIds = new Set(Object.keys(profile.wordReviews || {}));
          const unlearned = getAllVocab100Words().filter((w) => !reviewedIds.has(w.id)).slice(0, 10);
          queue = unlearned.map((w) => ({
            wordId: w.id,
            english: w.english,
            khmer: w.khmer,
            ipa: w.ipa,
            pronunciationHint: w.pronunciationHint,
            exampleEn: w.exampleEn,
            box: 0,
            mastered: false,
          }));
          isStarterBatch = true;
        }
        return sendJson(res, 200, {
          ...summary,
          queue,
          isStarterBatch,
        });
      }

      if (method === "POST" && url.pathname === "/api/vocab-review") {
        const body = await readJsonBody(req);
        const userId = String(body.userId || "default").trim().slice(0, 64);
        const wordId = String(body.wordId || "").trim();
        const english = String(body.english || "").trim();
        if (!wordId || !english) {
          return sendJson(res, 400, { error: "wordId and english are required." });
        }
        const { profile, review } = await store.recordWordReview(userId, {
          wordId,
          english,
          khmer: body.khmer,
          ipa: body.ipa,
          pronunciationHint: body.pronunciationHint,
          exampleEn: body.exampleEn,
          rating: body.rating === "again" || body.rating === "easy" ? body.rating : "good",
          score: typeof body.score === "number" ? body.score : null,
        });
        return sendJson(res, 200, { review, profile });
      }

      if (method === "GET" && url.pathname === "/api/saved-words") {
        const userId = (url.searchParams.get("userId") || "default").trim().slice(0, 64);
        const words = await store.getSavedWords(userId);
        return sendJson(res, 200, { words });
      }

      if (method === "POST" && url.pathname === "/api/saved-words") {
        const body = await readJsonBody(req);
        const userId = String(body.userId || "default").trim().slice(0, 64);
        const english = String(body.english || "").trim();
        if (!english) {
          return sendJson(res, 400, { error: "english is required." });
        }
        const words = await store.addSavedWord(userId, {
          english,
          khmer: body.khmer,
          pronunciationHint: body.pronunciationHint,
        });
        return sendJson(res, 200, { words });
      }

      if (method === "DELETE" && url.pathname === "/api/saved-words") {
        const userId = (url.searchParams.get("userId") || "default").trim().slice(0, 64);
        const wordId = (url.searchParams.get("id") || "").trim();
        const words = await store.removeSavedWord(userId, wordId);
        return sendJson(res, 200, { words });
      }

      if (method === "POST" && url.pathname === "/api/speaking-test") {
        const body = await readJsonBody(req);
        const userId = String(body.userId || "default").trim().slice(0, 64);
        const targetSentence = String(body.targetSentence || "").trim();
        const spokenAttempt = String(body.spokenAttempt || "").trim();
        if (!targetSentence || !spokenAttempt) {
          return sendJson(res, 400, { error: "targetSentence and spokenAttempt are required." });
        }
        const result = evaluateSpeakingTest(targetSentence, spokenAttempt);
        const profile = await store.recordRepeatAttempt(userId, result.passed);
        return sendJson(res, 200, { result, profile });
      }

      if (method === "POST" && url.pathname === "/api/evaluate-repeat") {
        const body = await readJsonBody(req);
        const userId = String(body.userId || "default").trim().slice(0, 64);
        const targetSentence = String(body.targetSentence || "").trim();
        const spokenAttempt = String(body.spokenAttempt || "").trim();
        if (!targetSentence || !spokenAttempt) {
          return sendJson(res, 400, { error: "targetSentence and spokenAttempt are required." });
        }
        const evaluation = evaluateRepeatAttempt(targetSentence, spokenAttempt);
        const profile = await store.recordRepeatAttempt(userId, evaluation.improved);
        return sendJson(res, 200, { evaluation, profile });
      }

      if (method === "POST" && url.pathname === "/api/chat-turn") {
        const body = await readJsonBody(req);
        const userId = String(body.userId || "default").trim().slice(0, 64);
        const userText = String(body.userText || "").trim();
        const learningDirection =
          body.learningDirection === "en_to_km" ? "en_to_km" : "km_to_en";

        if (!userText) {
          return sendJson(res, 400, { error: "userText is required." });
        }
        if (userText.length > 1000) {
          return sendJson(res, 400, { error: "userText exceeds maximum length of 1000 characters." });
        }

        const profile = await store.getOrCreateProfile(userId, learningDirection);
        const history = await store.getConversation(userId, 16);
        const mission = getMissionById(body.missionId);

        const tutor = await generateTutorTurn({
          apiKey,
          model,
          groqApiKey,
          openRouterApiKey,
          userText,
          learningDirection,
          profile,
          history,
          mission,
          fetchImpl,
        });

        await store.appendMessage(userId, { role: "user", text: userText });
        await store.appendMessage(userId, {
          role: "assistant",
          text: tutor.reply,
          correctedSentence: tutor.correctedSentence,
        });

        const updatedProfile = await store.recordTurnOutcome(userId, {
          userText,
          learningDirection,
          hasCorrection: tutor.hasCorrection,
          mistakePattern: tutor.mistakePattern,
          correctedSentence: tutor.correctedSentence,
        });

        return sendJson(res, 200, { tutor, profile: updatedProfile });
      }

      return sendJson(res, 404, {
        error: "Not found",
        errorCode: ERROR_CODES.NOT_FOUND.code,
        traceId: createTraceId(),
      });
    } catch (err) {
      const status = Number(err?.statusCode) || 500;
      const code = err?.code || "INTERNAL_ERROR";
      const mapped = mapErrorToCode(err, url.pathname);
      const traceId = createTraceId();
      if (status >= 500) {
        console.error(`[${mapped.code}] [${traceId}] ${method} ${url.pathname}:`, err?.message || err);
      }
      return sendJson(res, status, {
        error: status >= 500 ? `${mapped.km} [${mapped.code}]` : err.message || mapped.km,
        code,
        errorCode: mapped.code,
        traceId,
        where: url.pathname,
      });
    }
  });
}

// Start server when run directly
if (process.argv[1] && resolve(process.argv[1]) === resolve(fileURLToPath(import.meta.url))) {
  const port = Number(process.env.PORT || 3006);
  const host = process.env.HOST || "0.0.0.0";
  const server = createAppServer();
  server.listen(port, host, () => {
    console.log(`AI Speaking Friend backend listening on http://${host}:${port}`);
  });
}
