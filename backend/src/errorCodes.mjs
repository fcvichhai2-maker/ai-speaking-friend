// Centralized Error Code Registry for AI Speaking Friend
// Whenever any error occurs, users can share the exact ERR-xxxx code for instant diagnosis.

export const ERROR_CODES = {
  NETWORK_ERROR: { code: "ERR-1001", km: "មិនអាចភ្ជាប់ទៅ Server បានទេ (សូមពិនិត្យអ៊ីនធឺណិត)" },
  TIMEOUT: { code: "ERR-1002", km: "អស់ពេលរង់ចាំ Server ឆ្លើយតប" },
  UNAUTHORIZED: { code: "ERR-1003", km: "គ្មានសិទ្ធិចូលប្រើប្រាស់ (Unauthorized)" },
  RATE_LIMITED: { code: "ERR-1004", km: "សំណើច្រើនពេក — សូមរង់ចាំបន្តិចរួចសាកម្ដងទៀត" },
  BAD_REQUEST: { code: "ERR-1005", km: "ទិន្នន័យដែលផ្ញើមកមិនត្រឹមត្រូវ" },
  NOT_FOUND: { code: "ERR-1006", km: "រកមិនឃើញទិន្នន័យ ឬទំព័រនេះទេ" },
  PAYLOAD_TOO_LARGE: { code: "ERR-1007", km: "ទំហំឯកសារ ឬទិន្នន័យធំពេក" },
  MISSING_API_KEY: { code: "ERR-2001", km: "Server មិនទាន់ភ្ជាប់ AI API Key ទេ" },
  AI_PROVIDER_ERROR: { code: "ERR-2002", km: "ប្រព័ន្ធ AI កំពុងមមាញឹក ឬមានបញ្ហាបណ្ដោះអាសន្ន" },
  AI_CHAT_ERROR: { code: "ERR-2003", km: "មានបញ្ហាក្នុងការឆ្លើយតប AI Chat" },
  BOOK_ERROR: { code: "ERR-3001", km: "មានបញ្ហាក្នុងការទាញយកសៀវភៅមេរៀន" },
  PHRASE_BANK_ERROR: { code: "ERR-3002", km: "មានបញ្ហាក្នុងការទាញយកឃ្លាអនុវត្ត" },
  VOCAB_SRS_ERROR: { code: "ERR-4001", km: "មានបញ្ហាក្នុងប្រព័ន្ធ ១០០ ពាក្យ / រំលឹកមេរៀន" },
  BUSINESS_TRANSLATE_ERROR: { code: "ERR-5001", km: "មានបញ្ហាក្នុងការបកប្រែពាណិជ្ជកម្ម" },
  DOC_UPLOAD_ERROR: { code: "ERR-6001", km: "មានបញ្ហាក្នុងការអាប់ឡូត ឬអាន File (Word/Note)" },
  DOC_CHECK_ERROR: { code: "ERR-6002", km: "មានបញ្ហាក្នុងការពិនិត្យពិន្ទុកំហុសលើ File" },
  VOICE_MIC_ERROR: { code: "ERR-7001", km: "មានបញ្ហាម៉ៃក្រូហ្វូន ឬការស្ដាប់សំឡេង" },
  VOICE_TTS_ERROR: { code: "ERR-7002", km: "ឧបករណ៍មិនទាន់មានកញ្ចប់សំឡេង (TTS)" },
  UPDATE_CHECK_ERROR: { code: "ERR-8001", km: "មិនអាចពិនិត្យ Version ថ្មីបានទេ" },
  INTERNAL_ERROR: { code: "ERR-9000", km: "មានបញ្ហាបច្ចេកទេសខាងក្នុង Server" },
};

export function mapErrorToCode(err, pathname = "") {
  const rawCode = String(err?.code || "").toUpperCase();
  const status = Number(err?.statusCode) || 500;

  if (rawCode === "MISSING_API_KEY") return ERROR_CODES.MISSING_API_KEY;
  if (rawCode === "RATE_LIMITED" || status === 429) return ERROR_CODES.RATE_LIMITED;
  if (rawCode === "AI_TIMEOUT" || status === 504) return ERROR_CODES.TIMEOUT;
  if (rawCode.startsWith("AI_")) return ERROR_CODES.AI_PROVIDER_ERROR;
  if (status === 401) return ERROR_CODES.UNAUTHORIZED;
  if (status === 413) return ERROR_CODES.PAYLOAD_TOO_LARGE;
  if (status === 404) return ERROR_CODES.NOT_FOUND;

  if (pathname.startsWith("/api/docs/upload")) return ERROR_CODES.DOC_UPLOAD_ERROR;
  if (pathname.startsWith("/api/docs")) return ERROR_CODES.DOC_CHECK_ERROR;
  if (pathname.startsWith("/api/business-translate")) return ERROR_CODES.BUSINESS_TRANSLATE_ERROR;
  if (pathname.startsWith("/api/chat-turn")) return ERROR_CODES.AI_CHAT_ERROR;
  if (pathname.includes("/phrases")) return ERROR_CODES.PHRASE_BANK_ERROR;
  if (pathname.startsWith("/api/books")) return ERROR_CODES.BOOK_ERROR;
  if (pathname.startsWith("/api/vocab") || pathname.startsWith("/api/review-queue")) return ERROR_CODES.VOCAB_SRS_ERROR;

  if (status === 400) return ERROR_CODES.BAD_REQUEST;
  return ERROR_CODES.INTERNAL_ERROR;
}

export function createTraceId() {
  return `TR-${Date.now().toString(36).toUpperCase().slice(-5)}-${Math.random().toString(36).slice(2, 5).toUpperCase()}`;
}
