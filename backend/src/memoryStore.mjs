import { mkdir, readFile, writeFile } from "node:fs/promises";
import { dirname } from "node:path";

const DEFAULT_LEVELS = [
  "Absolute Beginner",
  "Beginner",
  "Elementary",
  "Pre-Intermediate",
  "Intermediate",
  "Upper-Intermediate",
  "Advanced",
  "Proficient",
];

function createEmptyDb() {
  return {
    profiles: {},
    conversations: {},
  };
}

function createDefaultProfile(userId, learningDirection = "km_to_en") {
  return {
    userId,
    learningDirection, // "km_to_en" | "en_to_km"
    level: "Absolute Beginner",
    cefrLevel: "A1",
    levelIndex: 0,
    totalTurns: 0,
    streakDays: 0,
    lastPracticeDate: "",
    xp: 0,
    dailyGoalTurns: 10,
    todayTurns: 0,
    todayDate: "",
    completedLessonIds: [],
    completedGrammarIds: [],
    lessonProgress: {}, // bookId -> { practicedLines: number[], completed: boolean, bestScore: number }
    wordReviews: {}, // wordId -> { wordId, english, khmer, ipa, pronunciationHint, exampleEn, box, intervalDays, nextReviewDate, lastScore, reviewCount, mastered }
    uploadedDocs: [], // [{ id, title, fileName, sentences: [{ index, text, bestScore, lastSpoken, missingWords }], uploadedAt }]
    correctionsCount: 0,
    repeatSuccessCount: 0,
    knownVocabulary: [],
    savedWords: [], // [{ id, english, khmer, pronunciationHint, savedAt }]
    repeatedMistakes: {}, // pattern -> count
    practicedSentences: [],
    scores: {
      fluency: 0,
      grammar: 0,
      vocabulary: 0,
      listening: 0,
      sentenceConstruction: 0,
    },
    updatedAt: new Date().toISOString(),
  };
}

function getCambodiaDateString(offsetDays = 0) {
  const now = new Date(Date.now() + 7 * 60 * 60 * 1000 + offsetDays * 24 * 60 * 60 * 1000);
  return now.toISOString().slice(0, 10);
}

function updateStreak(profile) {
  const today = getCambodiaDateString(0);
  const yesterday = getCambodiaDateString(-1);
  if (profile.lastPracticeDate === today) {
    if (!profile.streakDays || profile.streakDays < 1) profile.streakDays = 1;
  } else if (profile.lastPracticeDate === yesterday) {
    profile.streakDays = (Number(profile.streakDays) || 0) + 1;
    profile.lastPracticeDate = today;
  } else {
    profile.streakDays = 1;
    profile.lastPracticeDate = today;
  }

  if (profile.todayDate !== today) {
    profile.todayDate = today;
    profile.todayTurns = 0;
  }
  if (typeof profile.xp !== "number") profile.xp = 0;
  if (typeof profile.dailyGoalTurns !== "number") profile.dailyGoalTurns = 10;
  if (!Array.isArray(profile.completedLessonIds)) profile.completedLessonIds = [];
  if (!profile.lessonProgress || typeof profile.lessonProgress !== "object") profile.lessonProgress = {};
}

export class MemoryStore {
  constructor(filePath) {
    this.filePath = filePath;
    this.db = null;
    this.writeQueue = Promise.resolve();
  }

  async load() {
    if (this.db) return this.db;
    try {
      const raw = await readFile(this.filePath, "utf8");
      const parsed = JSON.parse(raw);
      this.db = {
        profiles: parsed.profiles && typeof parsed.profiles === "object" ? parsed.profiles : {},
        conversations:
          parsed.conversations && typeof parsed.conversations === "object" ? parsed.conversations : {},
      };
    } catch (err) {
      if (err && err.code !== "ENOENT") {
        throw err;
      }
      this.db = createEmptyDb();
    }
    return this.db;
  }

  async save() {
    await this.load();
    const payload = JSON.stringify(this.db, null, 2);
    this.writeQueue = this.writeQueue.then(async () => {
      await mkdir(dirname(this.filePath), { recursive: true });
      await writeFile(this.filePath, payload, "utf8");
    });
    return this.writeQueue;
  }

  async getOrCreateProfile(userId, learningDirection = "km_to_en") {
    await this.load();
    if (!this.db.profiles[userId]) {
      this.db.profiles[userId] = createDefaultProfile(userId, learningDirection);
      await this.save();
    }
    const p = this.db.profiles[userId];
    if (typeof p.xp !== "number") p.xp = 0;
    if (typeof p.dailyGoalTurns !== "number") p.dailyGoalTurns = 10;
    if (typeof p.todayTurns !== "number") p.todayTurns = 0;
    if (typeof p.todayDate !== "string") p.todayDate = "";
    if (!Array.isArray(p.completedLessonIds)) p.completedLessonIds = [];
    if (!p.lessonProgress || typeof p.lessonProgress !== "object") p.lessonProgress = {};
    if (!p.wordReviews || typeof p.wordReviews !== "object") p.wordReviews = {};
    if (!Array.isArray(p.uploadedDocs)) p.uploadedDocs = [];
    return p;
  }

  async getConversation(userId, limit = 12) {
    await this.load();
    const list = this.db.conversations[userId] || [];
    return list.slice(-limit);
  }

  async appendMessage(userId, message) {
    await this.load();
    if (!this.db.conversations[userId]) {
      this.db.conversations[userId] = [];
    }
    this.db.conversations[userId].push({
      ...message,
      timestamp: new Date().toISOString(),
    });
    // Cap history per user to avoid unbounded file growth
    if (this.db.conversations[userId].length > 100) {
      this.db.conversations[userId] = this.db.conversations[userId].slice(-100);
    }
    await this.save();
  }

  async recordTurnOutcome(userId, { userText, learningDirection, hasCorrection, mistakePattern, correctedSentence }) {
    const profile = await this.getOrCreateProfile(userId, learningDirection);
    if (learningDirection === "km_to_en" || learningDirection === "en_to_km") {
      profile.learningDirection = learningDirection;
    }

    profile.totalTurns += 1;
    updateStreak(profile);
    profile.todayTurns += 1;
    profile.xp += hasCorrection ? 10 : 15;

    if (hasCorrection) {
      profile.correctionsCount += 1;
      if (mistakePattern) {
        const key = String(mistakePattern).trim().toLowerCase().slice(0, 80);
        if (key) {
          profile.repeatedMistakes[key] = (profile.repeatedMistakes[key] || 0) + 1;
        }
      }
      if (correctedSentence) {
        const sentence = String(correctedSentence).trim().slice(0, 240);
        if (sentence && !profile.practicedSentences.includes(sentence)) {
          profile.practicedSentences.push(sentence);
          if (profile.practicedSentences.length > 50) {
            profile.practicedSentences = profile.practicedSentences.slice(-50);
          }
        }
      }
    }

    // Track basic unique words as vocabulary exposure (evidence-based)
    const words = String(userText || "")
      .toLowerCase()
      .split(/\s+/)
      .map((w) => w.replace(/[^\p{L}\p{M}]/gu, ""))
      .filter((w) => w.length >= 2);
    for (const word of words) {
      if (!profile.knownVocabulary.includes(word)) {
        profile.knownVocabulary.push(word);
        if (profile.knownVocabulary.length > 500) {
          profile.knownVocabulary.shift();
        }
      }
    }

    // Evidence-based conservative progress scores (0..100)
    const accuracyRatio =
      profile.totalTurns > 0
        ? Math.max(0, (profile.totalTurns - profile.correctionsCount) / profile.totalTurns)
        : 0;
    profile.scores.grammar = Math.round(accuracyRatio * 100);
    profile.scores.vocabulary = Math.min(100, Math.round((profile.knownVocabulary.length / 200) * 100));
    profile.scores.fluency = Math.min(100, Math.round((profile.totalTurns / 60) * 100));
    profile.scores.listening = Math.min(100, Math.round((profile.totalTurns / 50) * 100));
    profile.scores.sentenceConstruction = Math.round((profile.scores.grammar + profile.scores.vocabulary) / 2);

    // Adaptive level progression based on actual turns & accuracy
    const avgScore =
      (profile.scores.grammar + profile.scores.vocabulary + profile.scores.fluency) / 3;
    const desiredIndex = Math.min(
      DEFAULT_LEVELS.length - 1,
      Math.floor(avgScore / 13)
    );
    if (profile.totalTurns >= 5 && desiredIndex > profile.levelIndex) {
      profile.levelIndex = desiredIndex;
      profile.level = DEFAULT_LEVELS[desiredIndex];
    }

    profile.updatedAt = new Date().toISOString();
    await this.save();
    return profile;
  }

  async recordRepeatAttempt(userId, improved) {
    const profile = await this.getOrCreateProfile(userId);
    updateStreak(profile);
    profile.todayTurns += 1;
    if (improved) {
      profile.repeatSuccessCount += 1;
      profile.xp += 15;
    } else {
      profile.xp += 5;
    }
    profile.updatedAt = new Date().toISOString();
    await this.save();
    return profile;
  }

  async recordLessonProgress(userId, { bookId, lineIndex = null, score = 0, completed = false }) {
    const profile = await this.getOrCreateProfile(userId);
    updateStreak(profile);

    const cleanId = String(bookId || "").trim().slice(0, 64);
    if (!cleanId) return profile;

    if (!profile.lessonProgress[cleanId]) {
      profile.lessonProgress[cleanId] = {
        practicedLines: [],
        completed: false,
        bestScore: 0,
      };
    }

    const entry = profile.lessonProgress[cleanId];
    if (typeof lineIndex === "number" && Number.isInteger(lineIndex) && lineIndex >= 0) {
      if (!entry.practicedLines.includes(lineIndex)) {
        entry.practicedLines.push(lineIndex);
        profile.xp += 10;
        profile.todayTurns += 1;
      }
    }
    if (typeof score === "number" && score > (entry.bestScore || 0)) {
      entry.bestScore = Math.min(100, Math.max(0, Math.round(score)));
    }
    if (completed && !entry.completed) {
      entry.completed = true;
      if (!profile.completedLessonIds.includes(cleanId)) {
        profile.completedLessonIds.push(cleanId);
      }
      profile.xp += 50;
      profile.todayTurns += 1;
    }

    profile.updatedAt = new Date().toISOString();
    await this.save();
    return profile;
  }

  async getSavedWords(userId) {
    const profile = await this.getOrCreateProfile(userId);
    if (!Array.isArray(profile.savedWords)) profile.savedWords = [];
    return profile.savedWords;
  }

  async addSavedWord(userId, { english, khmer = "", pronunciationHint = "" }) {
    const profile = await this.getOrCreateProfile(userId);
    if (!Array.isArray(profile.savedWords)) profile.savedWords = [];
    const cleanEn = String(english || "").trim().slice(0, 200);
    if (!cleanEn) return profile.savedWords;
    const exists = profile.savedWords.some((w) => w.english.toLowerCase() === cleanEn.toLowerCase());
    if (!exists) {
      profile.savedWords.unshift({
        id: `w_${Date.now()}_${Math.random().toString(36).slice(2, 6)}`,
        english: cleanEn,
        khmer: String(khmer || "").trim().slice(0, 240),
        pronunciationHint: String(pronunciationHint || "").trim().slice(0, 200),
        savedAt: new Date().toISOString(),
      });
      if (profile.savedWords.length > 100) {
        profile.savedWords = profile.savedWords.slice(0, 100);
      }
      profile.updatedAt = new Date().toISOString();
      await this.save();
    }
    return profile.savedWords;
  }

  async recordWordReview(
    userId,
    { wordId, english, khmer = "", ipa = "", pronunciationHint = "", exampleEn = "", rating = "good", score = null }
  ) {
    const profile = await this.getOrCreateProfile(userId);
    updateStreak(profile);
    if (!profile.wordReviews || typeof profile.wordReviews !== "object") {
      profile.wordReviews = {};
    }

    const cleanId = String(wordId || "").trim().slice(0, 64);
    if (!cleanId) return { profile, review: null };

    const prev = profile.wordReviews[cleanId] || {
      wordId: cleanId,
      english: String(english || "").trim().slice(0, 120),
      khmer: String(khmer || "").trim().slice(0, 200),
      ipa: String(ipa || "").trim().slice(0, 80),
      pronunciationHint: String(pronunciationHint || "").trim().slice(0, 160),
      exampleEn: String(exampleEn || "").trim().slice(0, 220),
      box: 0,
      intervalDays: 0,
      nextReviewDate: getCambodiaDateString(0),
      lastScore: 0,
      reviewCount: 0,
      mastered: false,
    };

    const effectiveRating =
      typeof score === "number"
        ? score >= 90
          ? "easy"
          : score >= 75
            ? "good"
            : "again"
        : rating;

    const INTERVALS = { 1: 1, 2: 2, 3: 4, 4: 7, 5: 14 };
    let nextBox = prev.box || 0;
    if (effectiveRating === "again") {
      nextBox = 1;
    } else if (effectiveRating === "easy") {
      nextBox = Math.min(5, Math.max(2, nextBox + 2));
    } else {
      nextBox = Math.min(5, nextBox + 1);
    }

    const intervalDays = effectiveRating === "again" ? 0 : INTERVALS[nextBox] || 1;
    const nextReviewDate = getCambodiaDateString(intervalDays);

    const updated = {
      ...prev,
      english: String(english || prev.english).trim().slice(0, 120),
      khmer: String(khmer || prev.khmer).trim().slice(0, 200),
      ipa: String(ipa || prev.ipa).trim().slice(0, 80),
      pronunciationHint: String(pronunciationHint || prev.pronunciationHint).trim().slice(0, 160),
      exampleEn: String(exampleEn || prev.exampleEn).trim().slice(0, 220),
      box: nextBox,
      intervalDays,
      nextReviewDate,
      lastScore: typeof score === "number" ? Math.round(score) : prev.lastScore,
      reviewCount: (prev.reviewCount || 0) + 1,
      mastered: nextBox >= 5,
      lastReviewedAt: new Date().toISOString(),
    };

    profile.wordReviews[cleanId] = updated;
    profile.todayTurns += 1;
    profile.xp += effectiveRating === "easy" ? 15 : effectiveRating === "good" ? 10 : 5;
    profile.updatedAt = new Date().toISOString();
    await this.save();
    return { profile, review: updated };
  }

  async getDueWordReviews(userId) {
    const profile = await this.getOrCreateProfile(userId);
    const today = getCambodiaDateString(0);
    const all = Object.values(profile.wordReviews || {});
    const due = all
      .filter((r) => !r.nextReviewDate || r.nextReviewDate <= today)
      .sort((a, b) => (a.box || 0) - (b.box || 0));
    return {
      today,
      due,
      totalTracked: all.length,
      masteredCount: all.filter((r) => r.mastered).length,
    };
  }

  async addUploadedDoc(userId, { title, fileName = "note.txt", sentences = [] }) {
    const profile = await this.getOrCreateProfile(userId);
    if (!Array.isArray(profile.uploadedDocs)) profile.uploadedDocs = [];
    const doc = {
      id: `doc_${Date.now()}_${Math.random().toString(36).slice(2, 6)}`,
      title: String(title || fileName || "Untitled Lesson").trim().slice(0, 120),
      fileName: String(fileName || "note.txt").trim().slice(0, 120),
      sentences: sentences.map((text, idx) => ({
        index: idx,
        text: String(text || "").trim(),
        bestScore: 0,
        practiced: false,
        lastSpoken: "",
        missingWords: [],
      })),
      uploadedAt: new Date().toISOString(),
    };
    profile.uploadedDocs.unshift(doc);
    if (profile.uploadedDocs.length > 25) {
      profile.uploadedDocs = profile.uploadedDocs.slice(0, 25);
    }
    profile.updatedAt = new Date().toISOString();
    await this.save();
    return doc;
  }

  async listUploadedDocs(userId) {
    const profile = await this.getOrCreateProfile(userId);
    if (!Array.isArray(profile.uploadedDocs)) profile.uploadedDocs = [];
    return profile.uploadedDocs.map((d) => {
      const practiced = d.sentences.filter((s) => s.practiced);
      const avg = practiced.length
        ? Math.round(practiced.reduce((sum, s) => sum + (s.bestScore || 0), 0) / practiced.length)
        : 0;
      return {
        id: d.id,
        title: d.title,
        fileName: d.fileName,
        sentenceCount: d.sentences.length,
        practicedCount: practiced.length,
        averageScore: avg,
        uploadedAt: d.uploadedAt,
      };
    });
  }

  async getUploadedDoc(userId, docId) {
    const profile = await this.getOrCreateProfile(userId);
    if (!Array.isArray(profile.uploadedDocs)) return null;
    return profile.uploadedDocs.find((d) => d.id === docId) || null;
  }

  async deleteUploadedDoc(userId, docId) {
    const profile = await this.getOrCreateProfile(userId);
    if (!Array.isArray(profile.uploadedDocs)) profile.uploadedDocs = [];
    profile.uploadedDocs = profile.uploadedDocs.filter((d) => d.id !== docId);
    profile.updatedAt = new Date().toISOString();
    await this.save();
    return this.listUploadedDocs(userId);
  }

  async recordDocSentenceCheck(userId, { docId, sentenceIndex, spokenAttempt, score, passed, missingWords = [] }) {
    const profile = await this.getOrCreateProfile(userId);
    updateStreak(profile);
    const doc = (profile.uploadedDocs || []).find((d) => d.id === docId);
    if (!doc) return { doc: null, profile };
    const sent = doc.sentences[sentenceIndex];
    if (sent) {
      sent.practiced = true;
      sent.lastSpoken = String(spokenAttempt || "").trim().slice(0, 300);
      sent.missingWords = Array.isArray(missingWords) ? missingWords.slice(0, 20) : [];
      if (score > (sent.bestScore || 0)) sent.bestScore = score;
    }
    profile.todayTurns += 1;
    profile.xp += passed ? 15 : 5;
    profile.updatedAt = new Date().toISOString();
    await this.save();
    return { doc, profile };
  }

  async removeSavedWord(userId, wordId) {
    const profile = await this.getOrCreateProfile(userId);
    if (!Array.isArray(profile.savedWords)) profile.savedWords = [];
    profile.savedWords = profile.savedWords.filter((w) => w.id !== wordId);
    profile.updatedAt = new Date().toISOString();
    await this.save();
    return profile.savedWords;
  }

  async setCefrLevel(userId, cefrLevel) {
    const profile = await this.getOrCreateProfile(userId);
    const clean = String(cefrLevel || "A1").toUpperCase();
    profile.cefrLevel = ["A1", "A2", "B1", "B2"].includes(clean) ? clean : "A1";
    const levelNameMap = {
      A1: "Beginner (A1)",
      A2: "Elementary (A2)",
      B1: "Intermediate (B1)",
      B2: "Upper-Intermediate (B2)",
    };
    profile.level = levelNameMap[profile.cefrLevel] || profile.level;
    updateStreak(profile);
    profile.updatedAt = new Date().toISOString();
    await this.save();
    return profile;
  }

  async recordGrammarCompletion(userId, lessonId) {
    const profile = await this.getOrCreateProfile(userId);
    if (!Array.isArray(profile.completedGrammarIds)) profile.completedGrammarIds = [];
    const cleanId = String(lessonId || "").trim().slice(0, 64);
    if (cleanId && !profile.completedGrammarIds.includes(cleanId)) {
      profile.completedGrammarIds.push(cleanId);
    }
    updateStreak(profile);
    profile.todayTurns = (Number(profile.todayTurns) || 0) + 1;
    profile.xp = (Number(profile.xp) || 0) + 15;
    profile.updatedAt = new Date().toISOString();
    await this.save();
    return profile;
  }
}
