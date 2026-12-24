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

function sendJson(res, statusCode, payload) {
  const body = JSON.stringify(payload);
  res.writeHead(statusCode, {
    "Content-Type": "application/json; charset=utf-8",
    "Content-Length": Buffer.byteLength(body),
    "X-Content-Type-Options": "nosniff",
  });
  res.end(body);
}

function readJsonBody(req) {
  return new Promise((resolveBody, rejectBody) => {
    let size = 0;
    const chunks = [];
    req.on("data", (chunk) => {
      size += chunk.length;
      if (size > MAX_BODY_BYTES) {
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

  return http.createServer(async (req, res) => {
    const url = new URL(req.url || "/", `http://${req.headers.host || "localhost"}`);
    const method = req.method || "GET";

    try {
      if (method === "GET" && (url.pathname === "/" || url.pathname === "/index.html")) {
        const html = readFileSync(resolve(fileURLToPath(new URL("../public/index.html", import.meta.url))));
        res.writeHead(200, { "Content-Type": "text/html; charset=utf-8" });
        return res.end(html);
      }

      if (method === "GET" && url.pathname === "/api/health") {
        return sendJson(res, 200, {
          status: "ok",
          service: "ai-speaking-friend-backend",
          aiConfigured: Boolean(apiKey),
          model,
          timestamp: new Date().toISOString(),
        });
      }

      if (!isAuthorized(req, appClientToken)) {
        return sendJson(res, 401, { error: "Unauthorized" });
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

      if (method === "GET" && url.pathname === "/api/missions") {
        return sendJson(res, 200, { missions: ROLEPLAY_MISSIONS });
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

      return sendJson(res, 404, { error: "Not found" });
    } catch (err) {
      const status = Number(err?.statusCode) || 500;
      const code = err?.code || "INTERNAL_ERROR";
      return sendJson(res, status, {
        error: status >= 500 ? err.message || "Internal server error" : err.message,
        code,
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
