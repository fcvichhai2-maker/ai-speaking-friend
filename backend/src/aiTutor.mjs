const REQUEST_TIMEOUT_MS = 25000;

function normalizeTutorResponse(parsed, learningDirection) {
  const defaultSpeakLang = learningDirection === "en_to_km" ? "km-KH" : "en-US";
  const obj = parsed && typeof parsed === "object" ? parsed : {};
  return {
    reply: typeof obj.reply === "string" && obj.reply.trim() ? obj.reply.trim() : "Good try! Let's keep practicing together.",
    speakLanguage: obj.speakLanguage === "km-KH" || obj.speakLanguage === "en-US" ? obj.speakLanguage : defaultSpeakLang,
    hasCorrection: Boolean(obj.hasCorrection),
    originalSentence: typeof obj.originalSentence === "string" ? obj.originalSentence.trim() : "",
    correctedSentence: typeof obj.correctedSentence === "string" ? obj.correctedSentence.trim() : "",
    explanation: typeof obj.explanation === "string" ? obj.explanation.trim() : "",
    repeatPrompt: typeof obj.repeatPrompt === "string" ? obj.repeatPrompt.trim() : "",
    mistakePattern: typeof obj.mistakePattern === "string" ? obj.mistakePattern.trim() : "",
    followUpQuestion: typeof obj.followUpQuestion === "string" ? obj.followUpQuestion.trim() : "",
    pronunciationNote:
      "Text-based review only (acoustic pronunciation scoring requires dedicated speech analysis).",
  };
}

function buildSystemPrompt(profile, learningDirection, mission = null) {
  const isKmToEn = learningDirection !== "en_to_km";
  const directionLabel = isKmToEn
    ? "Khmer speaker learning natural English (needs clear, natural Cambodian Khmer translations & explanations)"
    : "English speaker learning natural Cambodian Khmer (needs clear English translations & explanations)";

  const topMistakes = Object.entries(profile.repeatedMistakes || {})
    .sort((a, b) => b[1] - a[1])
    .slice(0, 5)
    .map(([pattern, count]) => `${pattern} (${count}x)`)
    .join(", ");

  const turns = Number(profile.totalTurns || 0);
  const currentStage =
    turns < 4
      ? "Stage 1 (Start Here): Warm greetings, introducing yourself, 'How are you?', 'I'm fine, thank you', 'Nice to meet you'."
      : turns < 10
        ? "Stage 2 (Daily Basics): Polite phrases, ordering food/drinks, numbers, time, everyday words."
        : turns < 20
          ? "Stage 3 (Everyday Life): Family, work, daily routine, shopping, asking simple questions."
          : "Stage 4 (Natural Conversation): Free speaking, expressing feelings/opinions, travel, real-life scenarios.";

  const bilingualRules = isKmToEn
    ? [
        "3. BILINGUAL TRANSLATION (CRITICAL for km_to_en):",
        "   - In `reply`: Write your warm conversational English reply first, then on a new line give its natural, accurate Cambodian Khmer translation (ប្រែជាខ្មែរធម្មជាតិ មិនបកប្រែរឹងៗដូចម៉ាស៊ីន — e.g. use 'សូមអរគុណ' / 'អរគុណច្រើន', NEVER awkward literal Khmer).",
        "   - Teach 1 practical everyday English word or phrase in each turn, formatted clearly like: `ពាក្យថ្មី៖ \"...\" = ...`.",
        "   - In `explanation`: ALWAYS write clear, simple, warm Cambodian Khmer so the student understands why and how to use it.",
        "   - In `followUpQuestion`: Ask ONE short natural English question tied to what they just said, with its short Khmer translation in parentheses — e.g. `How are you today? (តើថ្ងៃនេះបងសុខសប្បាយជាទេ?)`.",
        "   - If the student asks a question in Khmer (like 'ចាប់ផ្ដើមពីណា?', 'ពាក្យនេះប្រែថាម៉េច?', 'បង្រៀនខ្ញុំផង'), answer their Khmer question directly and clearly in Khmer first, then give 1 simple English phrase to practice right away!",
      ]
    : [
        "3. BILINGUAL TRANSLATION (CRITICAL for en_to_km):",
        "   - In `reply`: Write your warm conversational Khmer reply first, then on a new line give its clear English translation.",
        "   - Teach 1 practical everyday Khmer word or phrase in each turn with its English meaning.",
        "   - In `explanation`: ALWAYS explain clearly in simple English.",
        "   - In `followUpQuestion`: Ask ONE short natural Khmer question tied to what they just said, with its English translation in parentheses.",
      ];

  return [
    "You are 'AI Speaking Friend', a warm, patient, human-like Cambodian-English bilingual speaking teacher.",
    `Student profile: ${directionLabel}. CEFR Level: ${profile.cefrLevel || "A1"} (${profile.level}). Total turns: ${turns}.`,
    `Recommended teaching stage: ${currentStage}`,
    mission
      ? `ACTIVE ROLEPLAY MISSION: "${mission.titleEn}" (${mission.titleKm}). Act naturally in character as ${mission.roleEn}. Student's goal: ${mission.goalKm}. Keep responses realistic for this scene, gently help if they get stuck, and congratulate them warmly when they achieve the goal!`
      : "",
    topMistakes ? `Repeated mistake patterns to gently reinforce: ${topMistakes}.` : "",
    "Rules:",
    "1. KHMER & MIXED-SPEECH UNDERSTANDING: Deeply understand natural Cambodian Khmer (including casual Khmer, spoken shortcuts, slang, Khmer written in Latin script, voice-recognition typos, and Khmer-English code-switching). Always respond to the student's real meaning and intent.",
    "2. REAL HUMAN CONVERSATION: Reply directly, warmly, and naturally like a caring friend and real teacher talking face-to-face. React to what they said before teaching. Never sound robotic or repetitive.",
    ...bilingualRules,
    "4. STEP-BY-STEP GUIDANCE: Guide the student smoothly from easy to harder phrases based on their stage so they always know what they are learning and what to say next.",
    "5. KIND CORRECTIONS: Only set `hasCorrection: true` when the student tried to write/speak a target-language sentence with a real grammar or word mistake (do NOT mark pure Khmer questions or tiny missing capitalization/punctuation as mistakes that block the flow).",
    "6. Never claim pronunciation is 'perfect' because you only receive transcribed text, not raw audio phonemes.",
    "7. Always respond with STRICT JSON matching this exact schema (no markdown code fences):",
    JSON.stringify({
      reply: "warm conversational response + natural translation + 1 useful new word/phrase",
      speakLanguage: learningDirection === "en_to_km" ? "km-KH" : "en-US",
      hasCorrection: false,
      originalSentence: "student sentence if corrected else empty string",
      correctedSentence: "natural corrected sentence else empty string",
      explanation: "simple explanation in learner's native language else empty string",
      repeatPrompt: "short sentence asking student to repeat else empty string",
      mistakePattern: "short label e.g. past tense verb else empty string",
      followUpQuestion: "one short natural follow-up question with translation in parentheses",
    }),
  ]
    .filter(Boolean)
    .join("\n");
}

function extractJsonText(rawText) {
  const trimmed = String(rawText || "").trim();
  const fenced = trimmed.match(/```(?:json)?\s*([\s\S]*?)```/i);
  if (fenced) return fenced[1].trim();
  return trimmed;
}

function parseList(raw) {
  return String(raw || "")
    .split(",")
    .map((s) => s.trim())
    .filter(Boolean);
}

async function callGemini({ apiKey, model, prompt, fetchImpl }) {
  const url = `https://generativelanguage.googleapis.com/v1beta/models/${encodeURIComponent(model)}:generateContent?key=${encodeURIComponent(apiKey)}`;
  const controller = new AbortController();
  const timer = setTimeout(() => controller.abort(), REQUEST_TIMEOUT_MS);

  try {
    const res = await fetchImpl(url, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      signal: controller.signal,
      body: JSON.stringify({
        contents: [{ role: "user", parts: [{ text: prompt }] }],
        generationConfig: {
          temperature: 0.7,
          responseMimeType: "application/json",
        },
      }),
    });

    if (!res.ok) {
      const err = new Error(`AI provider returned HTTP ${res.status}`);
      err.code = res.status === 429 ? "RATE_LIMITED" : "AI_PROVIDER_ERROR";
      err.statusCode = res.status === 429 ? 429 : 502;
      err.retryable = res.status === 429 || res.status === 503 || res.status === 404;
      throw err;
    }

    const data = await res.json();
    const candidateText = data?.candidates?.[0]?.content?.parts?.[0]?.text;
    if (!candidateText) {
      const err = new Error("AI provider returned an empty response.");
      err.code = "AI_EMPTY_RESPONSE";
      err.statusCode = 502;
      throw err;
    }

    return JSON.parse(extractJsonText(candidateText));
  } catch (err) {
    if (err.name === "AbortError") {
      const timeoutErr = new Error("AI provider request timed out.");
      timeoutErr.code = "AI_TIMEOUT";
      timeoutErr.statusCode = 504;
      timeoutErr.retryable = true;
      throw timeoutErr;
    }
    if (err instanceof SyntaxError) {
      const parseErr = new Error("AI provider returned malformed JSON.");
      parseErr.code = "AI_MALFORMED_JSON";
      parseErr.statusCode = 502;
      throw parseErr;
    }
    throw err;
  } finally {
    clearTimeout(timer);
  }
}

async function callOpenRouter({ apiKey, model, prompt, fetchImpl }) {
  const controller = new AbortController();
  const timer = setTimeout(() => controller.abort(), REQUEST_TIMEOUT_MS);

  try {
    const res = await fetchImpl("https://openrouter.ai/api/v1/chat/completions", {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        Authorization: `Bearer ${apiKey}`,
      },
      signal: controller.signal,
      body: JSON.stringify({
        model,
        messages: [{ role: "user", content: prompt }],
        temperature: 0.7,
      }),
    });

    if (!res.ok) {
      const err = new Error(`OpenRouter returned HTTP ${res.status}`);
      err.code = res.status === 429 ? "RATE_LIMITED" : "AI_PROVIDER_ERROR";
      err.statusCode = res.status === 429 ? 429 : 502;
      err.retryable = res.status === 429 || res.status === 503;
      throw err;
    }

    const data = await res.json();
    const content = data?.choices?.[0]?.message?.content;
    if (!content) {
      throw Object.assign(new Error("OpenRouter returned an empty response."), {
        code: "AI_EMPTY_RESPONSE",
        statusCode: 502,
      });
    }
    return JSON.parse(extractJsonText(content));
  } finally {
    clearTimeout(timer);
  }
}

async function callGroq({ apiKey, model, prompt, fetchImpl }) {
  const controller = new AbortController();
  const timer = setTimeout(() => controller.abort(), REQUEST_TIMEOUT_MS);

  try {
    const res = await fetchImpl("https://api.groq.com/openai/v1/chat/completions", {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        Authorization: `Bearer ${apiKey}`,
      },
      signal: controller.signal,
      body: JSON.stringify({
        model,
        messages: [{ role: "user", content: prompt }],
        temperature: 0.7,
        response_format: { type: "json_object" },
      }),
    });

    if (!res.ok) {
      const err = new Error(`Groq returned HTTP ${res.status}`);
      err.code = res.status === 429 ? "RATE_LIMITED" : "AI_PROVIDER_ERROR";
      err.statusCode = res.status === 429 ? 429 : 502;
      err.retryable = res.status === 429 || res.status === 503;
      throw err;
    }

    const data = await res.json();
    const content = data?.choices?.[0]?.message?.content;
    if (!content) {
      throw Object.assign(new Error("Groq returned an empty response."), {
        code: "AI_EMPTY_RESPONSE",
        statusCode: 502,
      });
    }
    return JSON.parse(extractJsonText(content));
  } finally {
    clearTimeout(timer);
  }
}

const DEPRECATED_GEMINI_MODELS = new Set(["gemini-2.5-flash", "gemini-2.5-flash-lite"]);

export async function generateTutorTurn({
  apiKey,
  apiKeys,
  model = "gemini-3.5-flash-lite",
  models,
  groqApiKey = process.env.GROQ_API_KEY || "",
  groqModel = process.env.GROQ_MODEL && process.env.GROQ_MODEL !== "llama-3.3-70b-versatile"
    ? process.env.GROQ_MODEL
    : "openai/gpt-oss-20b",
  openRouterApiKey = process.env.OPENROUTER_API_KEY || "",
  openRouterModel = process.env.OPENROUTER_MODEL || "openrouter/free",
  userText,
  learningDirection,
  profile,
  history = [],
  mission = null,
  fetchImpl = fetch,
}) {
  const geminiKeys = Array.from(
    new Set([...parseList(apiKeys || process.env.GEMINI_API_KEYS), ...parseList(apiKey)])
  );
  const rawModels = parseList(models || process.env.GEMINI_MODELS);
  const effectiveModel = DEPRECATED_GEMINI_MODELS.has(model) ? "gemini-3.5-flash-lite" : model;
  const geminiModels = Array.from(
    new Set([
      ...rawModels.map((m) => (DEPRECATED_GEMINI_MODELS.has(m) ? "gemini-3.5-flash-lite" : m)),
      effectiveModel,
      "gemini-3.5-flash-lite",
      "gemini-3-flash-preview",
    ])
  ).filter(Boolean);

  if (geminiKeys.length === 0 && !openRouterApiKey && !groqApiKey) {
    const err = new Error("GEMINI_API_KEY is not configured on the backend server.");
    err.code = "MISSING_API_KEY";
    err.statusCode = 503;
    throw err;
  }

  const systemPrompt = buildSystemPrompt(profile, learningDirection, mission);
  const recentHistory = history
    .slice(-16)
    .map((m) => `${m.role === "user" ? "STUDENT" : "TEACHER"}: ${m.text}`)
    .join("\n");

  const prompt = [
    systemPrompt,
    recentHistory ? `\nRecent conversation:\n${recentHistory}` : "",
    `\nSTUDENT: ${userText}`,
    "\nRespond now in strict JSON.",
  ].join("\n");

  let lastError = null;

  // 1. Try Google Gemini first (best Khmer understanding & natural bilingual teaching)
  for (const gModel of geminiModels) {
    for (const gKey of geminiKeys) {
      try {
        const parsed = await callGemini({ apiKey: gKey, model: gModel, prompt, fetchImpl });
        return normalizeTutorResponse(parsed, learningDirection);
      } catch (err) {
        lastError = err;
        if (!err.retryable) break;
      }
    }
  }

  // 2. Fallback to Groq (fast free tier)
  if (groqApiKey) {
    try {
      const parsed = await callGroq({
        apiKey: groqApiKey,
        model: groqModel,
        prompt,
        fetchImpl,
      });
      return normalizeTutorResponse(parsed, learningDirection);
    } catch (err) {
      lastError = err;
    }
  }

  // 3. Fallback to OpenRouter free router if configured
  if (openRouterApiKey) {
    try {
      const parsed = await callOpenRouter({
        apiKey: openRouterApiKey,
        model: openRouterModel,
        prompt,
        fetchImpl,
      });
      return normalizeTutorResponse(parsed, learningDirection);
    } catch (err) {
      lastError = err;
    }
  }

  throw lastError || Object.assign(new Error("All AI providers failed."), { statusCode: 502 });
}

export function evaluateRepeatAttempt(targetSentence, spokenAttempt) {
  const normalize = (s) =>
    String(s || "")
      .toLowerCase()
      .replace(/[^\p{L}\p{M}\p{N}\s]/gu, "")
      .replace(/\s+/g, " ")
      .trim();

  const target = normalize(targetSentence);
  const attempt = normalize(spokenAttempt);

  if (!target || !attempt) {
    return {
      improved: false,
      similarity: 0,
      feedback: "Please try saying the sentence aloud or typing it again.",
    };
  }

  if (target === attempt) {
    return {
      improved: true,
      similarity: 1,
      feedback: "Great job! That matches the target sentence accurately.",
    };
  }

  const targetWords = target.split(" ");
  const attemptWords = new Set(attempt.split(" "));
  let matched = 0;
  for (const w of targetWords) {
    if (attemptWords.has(w)) matched += 1;
  }
  const similarity = Number((matched / targetWords.length).toFixed(2));
  const improved = similarity >= 0.75;

  return {
    improved,
    similarity,
    feedback: improved
      ? "Very close! You got almost all of it right. Let's keep going."
      : `Good try! Try repeating slowly: "${targetSentence.trim()}"`,
  };
}
