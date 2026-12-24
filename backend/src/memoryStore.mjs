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
    levelIndex: 0,
    totalTurns: 0,
    streakDays: 0,
    lastPracticeDate: "",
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
    return this.db.profiles[userId];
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
    if (improved) {
      profile.repeatSuccessCount += 1;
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

  async removeSavedWord(userId, wordId) {
    const profile = await this.getOrCreateProfile(userId);
    if (!Array.isArray(profile.savedWords)) profile.savedWords = [];
    profile.savedWords = profile.savedWords.filter((w) => w.id !== wordId);
    profile.updatedAt = new Date().toISOString();
    await this.save();
    return profile.savedWords;
  }
}
