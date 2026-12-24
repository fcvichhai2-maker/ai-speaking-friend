const REQUEST_TIMEOUT_MS = 25000;
const DEPRECATED_GEMINI_MODELS = new Set(["gemini-2.5-flash", "gemini-2.5-flash-lite"]);

export const BUSINESS_QUICK_TEMPLATES = [
  {
    id: "ask_price_moq",
    labelKm: "💰 សួរតម្លៃ & ចំនួនកុម្ម៉ង់អប្បបរមា (MOQ)",
    sampleKm: "សួស្តីបង តើទំនិញនេះតម្លៃប៉ុន្មាន ហើយត្រូវយកយ៉ាងតិចប៉ុន្មាន?",
  },
  {
    id: "negotiate_discount",
    labelKm: "🔥 សុំបញ្ចុះតម្លៃសម្រាប់ការទិញច្រើន",
    sampleKm: "បើខ្ញុំយកច្រើន តើបងអាចជួយបញ្ចុះតម្លៃពិសេសឱ្យបន្តិចបានទេ? យើងនឹងធ្វើការរកស៊ីយូរអង្វែងជាមួយគ្នា។",
  },
  {
    id: "ask_sample",
    labelKm: "📦 សុំមើលគំរូទំនិញ (Sample)",
    sampleKm: "ខ្ញុំចង់សុំមើលគំរូទំនិញជាមុនសិន ដើម្បីពិនិត្យគុណភាព មុននឹងកុម្ម៉ង់ចំនួនច្រើន។",
  },
  {
    id: "check_shipping",
    labelKm: "🚚 សួរពេលវេលាដឹកជញ្ជូន",
    sampleKm: "តើបងអាចរៀបចំផ្ញើទំនិញបានថ្ងៃណា ហើយប្រើពេលប៉ុន្មានថ្ងៃដល់កម្ពុជា?",
  },
  {
    id: "payment_sent",
    labelKm: "✅ ប្រាប់ថាបានផ្ទេរលុយរួចហើយ",
    sampleKm: "ខ្ញុំបានផ្ទេរប្រាក់កក់រួចហើយបង សូមជួយពិនិត្យ និងរៀបចំទំនិញឱ្យខ្ញុំផងណា។",
  },
  {
    id: "polite_followup",
    labelKm: "🤝 តាមដានសួរសុខទុក្ខ/សួរព័ត៌មានបន្ត",
    sampleKm: "សួស្តីបង តើខាងបងបានពិនិត្យតម្លៃដែលខ្ញុំសួរម្សិលមិញហើយឬនៅ?",
  },
];

function parseList(raw) {
  return String(raw || "")
    .split(",")
    .map((s) => s.trim())
    .filter(Boolean);
}

function extractJsonText(rawText) {
  const trimmed = String(rawText || "").trim();
  const fenced = trimmed.match(/```(?:json)?\s*([\s\S]*?)```/i);
  if (fenced) return fenced[1].trim();
  return trimmed;
}

function buildBusinessPrompt({ text, tone = "wechat_chat", platform = "wechat" }) {
  const toneGuide =
    tone === "formal"
      ? "Formal, respectful VIP/B2B business tone suitable for executives, contracts, and official proposals."
      : tone === "negotiation"
        ? "Savvy, polite, persuasive business negotiation tone for bargaining price, MOQ, payment terms, and closing deals while keeping strong guanxi/relationship."
        : "Natural, warm, real-human WeChat / Telegram business chat style — concise, friendly, professional, never robotic or stiff like a textbook.";

  const platformName = platform === "telegram" ? "Telegram" : "WeChat";

  return [
    "You are an elite Trilingual Business Interpreter & Negotiation Coach fluent in Cambodian Khmer (ភាសាខ្មែរ), Business English, and Business Mandarin Chinese (简体中文).",
    `Target chat platform: ${platformName}. Tone: ${toneGuide}`,
    "The user may input text in Khmer, English, Chinese, or mixed languages (possibly casual, rough, or spoken style).",
    "Your job:",
    "1. Detect the input language (`khmer`, `english`, `chinese`, or `mixed`).",
    "2. Refine & polish the message into smooth, professional, persuasive Cambodian Khmer (`polishedKhmer`) so the user knows the best way to express it.",
    "3. Give short, practical coaching advice in Cambodian Khmer (`khmerAdvice`) starting with something like 'គួរសរសេររបៀបនេះ ព្រោះ...' explaining how to sound professional and win trust in negotiation (or explaining what the other party means if the user pasted an English/Chinese message from a supplier/client!).",
    `4. Translate & adapt into natural, human-sounding Business English ready to paste directly into ${platformName} (\`businessEnglish\`).`,
    `5. Translate & adapt into natural, authentic Business Mandarin Chinese (简体中文) that real Chinese businesspeople/suppliers actually write on ${platformName} (\`businessChinese\`), plus clear Pinyin (\`chinesePinyin\`).`,
    "6. Provide 2 short, practical follow-up quick replies (`quickReplies`) in Khmer label + ready-to-send English & Chinese.",
    "STRICT JSON output only (no markdown code fences):",
    JSON.stringify({
      detectedLanguage: "khmer",
      polishedKhmer: "ឃ្លាខ្មែរដែលបានសម្រួលឱ្យអាជីព និងទន់ភ្លន់",
      khmerAdvice: "ណែនាំខ្លីៗជាភាសាខ្មែរថាគួរសរសេរ ឬឆ្លើយតបរបៀបណា",
      businessEnglish: "Natural human business English ready for WeChat/Telegram",
      businessChinese: "地道自然的微信/电报商务中文回复",
      chinesePinyin: "Dìdào zìrán de shāngwù Zhōngwén huífù",
      quickReplies: [
        { labelKm: "ជម្រើសតបទី ១", english: "...", chinese: "..." },
        { labelKm: "ជម្រើសតបទី ២", english: "...", chinese: "..." },
      ],
    }),
    "",
    `USER INPUT: ${text}`,
  ].join("\n");
}

function normalizeBusinessResponse(parsed, originalText) {
  const obj = parsed && typeof parsed === "object" ? parsed : {};
  const quickReplies = Array.isArray(obj.quickReplies)
    ? obj.quickReplies
        .filter((q) => q && typeof q === "object")
        .slice(0, 3)
        .map((q) => ({
          labelKm: String(q.labelKm || "").trim(),
          english: String(q.english || "").trim(),
          chinese: String(q.chinese || "").trim(),
        }))
        .filter((q) => q.english || q.chinese)
    : [];

  return {
    detectedLanguage: String(obj.detectedLanguage || "mixed").trim().toLowerCase(),
    polishedKhmer: String(obj.polishedKhmer || originalText).trim(),
    khmerAdvice: String(obj.khmerAdvice || "").trim(),
    businessEnglish: String(obj.businessEnglish || "").trim(),
    businessChinese: String(obj.businessChinese || "").trim(),
    chinesePinyin: String(obj.chinesePinyin || "").trim(),
    quickReplies,
  };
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
        generationConfig: { temperature: 0.5, responseMimeType: "application/json" },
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
    const text = data?.candidates?.[0]?.content?.parts?.[0]?.text;
    if (!text) throw Object.assign(new Error("AI returned empty response."), { statusCode: 502, code: "AI_EMPTY_RESPONSE" });
    return JSON.parse(extractJsonText(text));
  } finally {
    clearTimeout(timer);
  }
}

async function callOpenAiCompatible({ url, apiKey, model, prompt, jsonMode = false, fetchImpl }) {
  const controller = new AbortController();
  const timer = setTimeout(() => controller.abort(), REQUEST_TIMEOUT_MS);
  try {
    const payload = {
      model,
      messages: [{ role: "user", content: prompt }],
      temperature: 0.5,
    };
    if (jsonMode) payload.response_format = { type: "json_object" };
    const res = await fetchImpl(url, {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        Authorization: `Bearer ${apiKey}`,
      },
      signal: controller.signal,
      body: JSON.stringify(payload),
    });
    if (!res.ok) {
      const err = new Error(`AI provider returned HTTP ${res.status}`);
      err.code = res.status === 429 ? "RATE_LIMITED" : "AI_PROVIDER_ERROR";
      err.statusCode = res.status === 429 ? 429 : 502;
      err.retryable = res.status === 429 || res.status === 503;
      throw err;
    }
    const data = await res.json();
    const content = data?.choices?.[0]?.message?.content;
    if (!content) throw Object.assign(new Error("AI returned empty response."), { statusCode: 502, code: "AI_EMPTY_RESPONSE" });
    return JSON.parse(extractJsonText(content));
  } finally {
    clearTimeout(timer);
  }
}

export async function translateBusinessMessage({
  text,
  tone = "wechat_chat",
  platform = "wechat",
  apiKey = process.env.GEMINI_API_KEY || "",
  apiKeys,
  model = process.env.GEMINI_MODEL || "gemini-3.5-flash-lite",
  groqApiKey = process.env.GROQ_API_KEY || "",
  groqModel = process.env.GROQ_MODEL && process.env.GROQ_MODEL !== "llama-3.3-70b-versatile"
    ? process.env.GROQ_MODEL
    : "openai/gpt-oss-20b",
  openRouterApiKey = process.env.OPENROUTER_API_KEY || "",
  openRouterModel = process.env.OPENROUTER_MODEL || "openrouter/free",
  fetchImpl = fetch,
}) {
  const geminiKeys = Array.from(
    new Set([...parseList(apiKeys || process.env.GEMINI_API_KEYS), ...parseList(apiKey)])
  );
  const effectiveModel = DEPRECATED_GEMINI_MODELS.has(model) ? "gemini-3.5-flash-lite" : model;
  const geminiModels = Array.from(
    new Set([effectiveModel, "gemini-3.5-flash-lite", "gemini-3-flash-preview"])
  ).filter(Boolean);

  if (geminiKeys.length === 0 && !groqApiKey && !openRouterApiKey) {
    const err = new Error("AI API key is not configured on the backend server.");
    err.code = "MISSING_API_KEY";
    err.statusCode = 503;
    throw err;
  }

  const prompt = buildBusinessPrompt({ text, tone, platform });
  let lastError = null;

  for (const gModel of geminiModels) {
    for (const gKey of geminiKeys) {
      try {
        const parsed = await callGemini({ apiKey: gKey, model: gModel, prompt, fetchImpl });
        return normalizeBusinessResponse(parsed, text);
      } catch (err) {
        lastError = err;
        if (!err.retryable) break;
      }
    }
  }

  if (groqApiKey) {
    try {
      const parsed = await callOpenAiCompatible({
        url: "https://api.groq.com/openai/v1/chat/completions",
        apiKey: groqApiKey,
        model: groqModel,
        prompt,
        jsonMode: true,
        fetchImpl,
      });
      return normalizeBusinessResponse(parsed, text);
    } catch (err) {
      lastError = err;
    }
  }

  if (openRouterApiKey) {
    try {
      const parsed = await callOpenAiCompatible({
        url: "https://openrouter.ai/api/v1/chat/completions",
        apiKey: openRouterApiKey,
        model: openRouterModel,
        prompt,
        jsonMode: false,
        fetchImpl,
      });
      return normalizeBusinessResponse(parsed, text);
    } catch (err) {
      lastError = err;
    }
  }

  throw lastError || Object.assign(new Error("Unable to translate business message."), { statusCode: 502 });
}
