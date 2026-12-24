import { inflateRawSync } from "node:zlib";

function decodeXmlEntities(str) {
  return String(str || "")
    .replace(/&amp;/g, "&")
    .replace(/&lt;/g, "<")
    .replace(/&gt;/g, ">")
    .replace(/&quot;/g, '"')
    .replace(/&apos;/g, "'")
    .replace(/&#(\d+);/g, (_, code) => String.fromCharCode(Number(code)))
    .replace(/&#x([0-9a-fA-F]+);/g, (_, hex) => String.fromCharCode(parseInt(hex, 16)));
}

/**
 * Extract plain text from a .docx (ZIP containing word/document.xml) buffer using Node built-in zlib.
 */
export function extractTextFromDocxBuffer(buf) {
  if (!Buffer.isBuffer(buf) || buf.length < 30) {
    throw Object.assign(new Error("Invalid .docx file."), { statusCode: 400 });
  }

  // Locate End of Central Directory (EOCD) signature 0x06054b50
  let eocdOffset = -1;
  const minOffset = Math.max(0, buf.length - 65557);
  for (let i = buf.length - 22; i >= minOffset; i--) {
    if (buf.readUInt32LE(i) === 0x06054b50) {
      eocdOffset = i;
      break;
    }
  }
  if (eocdOffset === -1) {
    throw Object.assign(new Error("Invalid .docx archive (missing ZIP directory)."), { statusCode: 400 });
  }

  const cdEntries = buf.readUInt16LE(eocdOffset + 10);
  const cdOffset = buf.readUInt32LE(eocdOffset + 16);

  let pos = cdOffset;
  let xmlText = "";

  for (let i = 0; i < cdEntries; i++) {
    if (pos + 46 > buf.length || buf.readUInt32LE(pos) !== 0x02014b50) break;
    const compressionMethod = buf.readUInt16LE(pos + 10);
    const compressedSize = buf.readUInt32LE(pos + 20);
    const fileNameLen = buf.readUInt16LE(pos + 28);
    const extraLen = buf.readUInt16LE(pos + 30);
    const commentLen = buf.readUInt16LE(pos + 32);
    const localHeaderOffset = buf.readUInt32LE(pos + 42);
    const name = buf.subarray(pos + 46, pos + 46 + fileNameLen).toString("utf8");

    if (name === "word/document.xml") {
      if (localHeaderOffset + 30 > buf.length || buf.readUInt32LE(localHeaderOffset) !== 0x04034b50) {
        throw Object.assign(new Error("Corrupted .docx entry."), { statusCode: 400 });
      }
      const lNameLen = buf.readUInt16LE(localHeaderOffset + 26);
      const lExtraLen = buf.readUInt16LE(localHeaderOffset + 28);
      const dataStart = localHeaderOffset + 30 + lNameLen + lExtraLen;
      const slice = buf.subarray(dataStart, dataStart + compressedSize);
      const rawXml =
        compressionMethod === 0
          ? slice
          : compressionMethod === 8
            ? inflateRawSync(slice)
            : null;
      if (!rawXml) {
        throw Object.assign(new Error("Unsupported compression method in .docx."), { statusCode: 400 });
      }
      xmlText = rawXml.toString("utf8");
      break;
    }

    pos += 46 + fileNameLen + extraLen + commentLen;
  }

  if (!xmlText) {
    throw Object.assign(new Error("Could not find document text inside .docx file."), { statusCode: 400 });
  }

  // Extract paragraphs (<w:p>...</w:p>) and text runs (<w:t>...</w:t>)
  const paragraphs = [];
  const pMatches = xmlText.match(/<w:p\b[\s\S]*?<\/w:p>/g) || [];
  for (const pXml of pMatches) {
    const runs = [];
    const tMatches = pXml.match(/<w:t\b[^>]*>([\s\S]*?)<\/w:t>/g) || [];
    for (const tXml of tMatches) {
      const inner = tXml.replace(/^<w:t\b[^>]*>/, "").replace(/<\/w:t>$/, "");
      runs.push(decodeXmlEntities(inner));
    }
    const line = runs.join("").replace(/\s+/g, " ").trim();
    if (line) paragraphs.push(line);
  }

  return paragraphs.join("\n");
}

export function extractUploadedText({ fileName = "", contentBase64 = "", rawText = "" }) {
  const cleanName = String(fileName || "").trim();
  const ext = cleanName.toLowerCase().split(".").pop() || "";

  let text = "";
  if (rawText && String(rawText).trim()) {
    text = String(rawText);
  } else if (contentBase64) {
    const cleanB64 = String(contentBase64).replace(/^data:[^;]+;base64,/, "").trim();
    const buf = Buffer.from(cleanB64, "base64");
    if (ext === "docx" || (buf.length >= 4 && buf[0] === 0x50 && buf[1] === 0x4b && buf[2] === 0x03 && buf[3] === 0x04)) {
      text = extractTextFromDocxBuffer(buf);
    } else {
      text = buf.toString("utf8");
    }
  }

  const normalized = text.replace(/\r\n/g, "\n").replace(/\r/g, "\n").trim();
  if (!normalized) {
    throw Object.assign(new Error("File appears to be empty. Please upload a .txt, .md, or .docx file with text."), {
      statusCode: 400,
    });
  }

  return normalized;
}

/**
 * Split document text into clean practice sentences (capped at 150 sentences per file).
 */
export function splitIntoPracticeSentences(text) {
  const lines = String(text || "")
    .split(/\n+/)
    .map((l) => l.replace(/^[-*•\d.)\s]+/, "").trim())
    .filter(Boolean);

  const sentences = [];
  for (const line of lines) {
    if (line.length <= 160) {
      sentences.push(line);
    } else {
      const parts = line.split(/(?<=[.!?។])\s+/).map((p) => p.trim()).filter(Boolean);
      for (const p of parts) {
        sentences.push(p.slice(0, 260));
      }
    }
    if (sentences.length >= 150) break;
  }

  return sentences.slice(0, 150);
}

/**
 * Detailed word-by-word speaking error checker & scorer for uploaded lesson files.
 */
export function evaluateDocumentSentence(targetSentence, spokenAttempt) {
  const cleanWord = (w) =>
    String(w || "")
      .toLowerCase()
      .replace(/['’]/g, "")
      .replace(/[^\p{L}\p{M}\p{N}]/gu, "")
      .trim();

  const rawTargetWords = String(targetSentence || "").trim().split(/\s+/).filter(Boolean);
  const rawSpokenWords = String(spokenAttempt || "").trim().split(/\s+/).filter(Boolean);

  const targetNorm = rawTargetWords.map((w) => ({ raw: w, norm: cleanWord(w) })).filter((x) => x.norm);
  const spokenNorm = rawSpokenWords.map((w) => ({ raw: w, norm: cleanWord(w) })).filter((x) => x.norm);

  if (targetNorm.length === 0 || spokenNorm.length === 0) {
    return {
      passed: false,
      score: 0,
      matchedCount: 0,
      totalWords: targetNorm.length,
      wordComparison: targetNorm.map((t) => ({ word: t.raw, status: "missing" })),
      missingWords: targetNorm.map((t) => t.raw),
      extraWords: [],
      feedbackKm: "សូមសាកនិយាយ ឬវាយប្រយោគម្ដងទៀតណាបង!",
      feedbackEn: "Please try speaking or typing the sentence again.",
    };
  }

  // Count frequencies in spoken words for fair word-by-word matching
  const spokenCounts = new Map();
  for (const s of spokenNorm) {
    spokenCounts.set(s.norm, (spokenCounts.get(s.norm) || 0) + 1);
  }

  const wordComparison = [];
  const missingWords = [];
  let matchedCount = 0;

  for (const t of targetNorm) {
    const left = spokenCounts.get(t.norm) || 0;
    if (left > 0) {
      spokenCounts.set(t.norm, left - 1);
      matchedCount += 1;
      wordComparison.push({ word: t.raw, status: "matched" });
    } else {
      missingWords.push(t.raw);
      wordComparison.push({ word: t.raw, status: "missing" });
    }
  }

  const extraWords = [];
  for (const [normWord, count] of spokenCounts.entries()) {
    for (let i = 0; i < count; i++) extraWords.push(normWord);
  }

  const rawRatio = matchedCount / targetNorm.length;
  // Mild penalty for lots of extra wrong words
  const extraPenalty = Math.min(0.15, (extraWords.length / Math.max(1, targetNorm.length)) * 0.15);
  const score = Math.max(0, Math.min(100, Math.round((rawRatio - extraPenalty) * 100)));
  const passed = score >= 75;

  let feedbackKm;
  let feedbackEn;
  if (score === 100) {
    feedbackKm = "អស្ចារ្យណាស់បង! ត្រូវ 100% គ្មានកំហុសទេ! 🏆";
    feedbackEn = "Perfect! 100% accurate with zero mistakes!";
  } else if (passed) {
    feedbackKm = `ល្អណាស់បង! បាន ${score}% (ជាប់ហើយ 🎉)។ ពាក្យខ្វះ/ខុស (${missingWords.length})៖ ${missingWords.join(", ") || "គ្មាន"}`;
    feedbackEn = `Great job! ${score}%. Check words: ${missingWords.join(", ") || "none"}`;
  } else {
    feedbackKm = `បាន ${score}% — សូមហាត់និយាយពាក្យពណ៌ក្រហមម្ដងទៀត (${missingWords.length} ពាក្យ)៖ ${missingWords.slice(0, 6).join(", ")}`;
    feedbackEn = `Score ${score}% — practice the highlighted words: ${missingWords.slice(0, 6).join(", ")}`;
  }

  return {
    passed,
    score,
    matchedCount,
    totalWords: targetNorm.length,
    wordComparison,
    missingWords,
    extraWords,
    feedbackKm,
    feedbackEn,
  };
}
