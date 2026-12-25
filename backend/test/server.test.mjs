import assert from "node:assert/strict";
import { mkdtemp, rm } from "node:fs/promises";
import { tmpdir } from "node:os";
import { join } from "node:path";
import { test } from "node:test";
import { createAppServer } from "../src/server.mjs";

async function startTestServer(options = {}) {
  const dir = await mkdtemp(join(tmpdir(), "asf-test-"));
  const server = createAppServer({
    dataFile: join(dir, "memory.json"),
    ...options,
  });
  await new Promise((resolve) => server.listen(0, "127.0.0.1", resolve));
  const { port } = server.address();
  const baseUrl = `http://127.0.0.1:${port}`;
  return {
    baseUrl,
    close: async () => {
      await new Promise((resolve) => server.close(resolve));
      await rm(dir, { recursive: true, force: true });
    },
  };
}

test("GET /api/health reports service status and aiConfigured flag", async () => {
  const srv = await startTestServer({ apiKey: "" });
  try {
    const res = await fetch(`${srv.baseUrl}/api/health`);
    assert.equal(res.status, 200);
    const data = await res.json();
    assert.equal(data.status, "ok");
    assert.equal(data.aiConfigured, false);
  } finally {
    await srv.close();
  }
});

test("POST /api/chat-turn fails honestly with 503 when GEMINI_API_KEY is missing", async () => {
  const srv = await startTestServer({ apiKey: "", groqApiKey: "", openRouterApiKey: "" });
  try {
    const res = await fetch(`${srv.baseUrl}/api/chat-turn`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ userId: "u1", userText: "I go to school yesterday." }),
    });
    assert.equal(res.status, 503);
    const data = await res.json();
    assert.equal(data.code, "MISSING_API_KEY");
  } finally {
    await srv.close();
  }
});

test("POST /api/chat-turn parses correction and persists learning memory", async () => {
  const mockFetch = async () => ({
    ok: true,
    json: async () => ({
      candidates: [
        {
          content: {
            parts: [
              {
                text: JSON.stringify({
                  reply: "Good try! Let's make that past tense.",
                  speakLanguage: "en-US",
                  hasCorrection: true,
                  originalSentence: "I go to school yesterday.",
                  correctedSentence: "I went to school yesterday.",
                  explanation: "Use 'went' for past time like yesterday.",
                  repeatPrompt: "Now try saying: I went to school yesterday.",
                  mistakePattern: "past tense verb",
                  followUpQuestion: "What did you study yesterday?",
                }),
              },
            ],
          },
        },
      ],
    }),
  });

  const srv = await startTestServer({ apiKey: "test-key", fetchImpl: mockFetch });
  try {
    const res = await fetch(`${srv.baseUrl}/api/chat-turn`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        userId: "student-1",
        userText: "I go to school yesterday.",
        learningDirection: "km_to_en",
      }),
    });
    assert.equal(res.status, 200);
    const data = await res.json();
    assert.equal(data.tutor.hasCorrection, true);
    assert.equal(data.tutor.correctedSentence, "I went to school yesterday.");
    assert.equal(data.profile.totalTurns, 1);
    assert.equal(data.profile.correctionsCount, 1);
    assert.equal(data.profile.repeatedMistakes["past tense verb"], 1);

    // Confirm memory endpoint returns persisted state
    const memRes = await fetch(`${srv.baseUrl}/api/memory?userId=student-1`);
    assert.equal(memRes.status, 200);
    const mem = await memRes.json();
    assert.equal(mem.profile.totalTurns, 1);
    assert.equal(mem.history.length, 2);
  } finally {
    await srv.close();
  }
});

test("POST /api/evaluate-repeat scores exact and partial matches", async () => {
  const srv = await startTestServer();
  try {
    const res1 = await fetch(`${srv.baseUrl}/api/evaluate-repeat`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        userId: "student-1",
        targetSentence: "I went to school yesterday.",
        spokenAttempt: "I went to school yesterday",
      }),
    });
    assert.equal(res1.status, 200);
    const data1 = await res1.json();
    assert.equal(data1.evaluation.improved, true);
    assert.equal(data1.evaluation.similarity, 1);
    assert.equal(data1.profile.repeatSuccessCount, 1);
  } finally {
    await srv.close();
  }
});

test("Optional Bearer token protects private endpoints", async () => {
  const srv = await startTestServer({ appClientToken: "secret-123" });
  try {
    const unauth = await fetch(`${srv.baseUrl}/api/memory?userId=u1`);
    assert.equal(unauth.status, 401);

    const auth = await fetch(`${srv.baseUrl}/api/memory?userId=u1`, {
      headers: { Authorization: "Bearer secret-123" },
    });
    assert.equal(auth.status, 200);
  } finally {
    await srv.close();
  }
});

test("GET /api/daily-words and POST /api/speaking-test work end-to-end", async () => {
  const srv = await startTestServer();
  try {
    const wordsRes = await fetch(`${srv.baseUrl}/api/daily-words?topic=greetings`);
    assert.equal(wordsRes.status, 200);
    const wordsData = await wordsRes.json();
    assert.ok(Array.isArray(wordsData.topics) && wordsData.topics.length >= 4);
    assert.equal(wordsData.currentTopic.id, "greetings");
    assert.equal(wordsData.currentTopic.words.length, 5);

    const testRes = await fetch(`${srv.baseUrl}/api/speaking-test`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        userId: "student-daily",
        targetSentence: "Nice to meet you.",
        spokenAttempt: "nice to meet you",
      }),
    });
    assert.equal(testRes.status, 200);
    const testData = await testRes.json();
    assert.equal(testData.result.passed, true);
    assert.equal(testData.result.score, 100);
    assert.equal(testData.profile.repeatSuccessCount, 1);
  } finally {
    await srv.close();
  }
});

test("GET /api/missions and /api/saved-words CRUD work end-to-end", async () => {
  const srv = await startTestServer();
  try {
    const mRes = await fetch(`${srv.baseUrl}/api/missions`);
    assert.equal(mRes.status, 200);
    const mData = await mRes.json();
    assert.ok(Array.isArray(mData.missions) && mData.missions.length >= 4);

    const addRes = await fetch(`${srv.baseUrl}/api/saved-words`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        userId: "student-save",
        english: "How much is this?",
        khmer: "តើអានេះថ្លៃប៉ុន្មាន?",
        pronunciationHint: "ហាវ ម៉ាច់ អ៊ីស ឌីស?",
      }),
    });
    assert.equal(addRes.status, 200);
    const addData = await addRes.json();
    assert.equal(addData.words.length, 1);
    const savedId = addData.words[0].id;

    const delRes = await fetch(
      `${srv.baseUrl}/api/saved-words?userId=student-save&id=${encodeURIComponent(savedId)}`,
      { method: "DELETE" }
    );
    assert.equal(delRes.status, 200);
    const delData = await delRes.json();
    assert.equal(delData.words.length, 0);

    const quizRes = await fetch(`${srv.baseUrl}/api/listening-quiz?topic=food`);
    assert.equal(quizRes.status, 200);
    const quizData = await quizRes.json();
    assert.equal(quizData.topicId, "food");
    assert.equal(quizData.questions.length, 5);
    assert.equal(quizData.questions[0].optionsKm.length, 3);

    const gramRes = await fetch(`${srv.baseUrl}/api/grammar?level=A1`);
    assert.equal(gramRes.status, 200);
    const gramData = await gramRes.json();
    assert.equal(gramData.currentLevel, "A1");
    assert.ok(gramData.lessons.length >= 3);

    const ptGet = await fetch(`${srv.baseUrl}/api/placement-test`);
    assert.equal(ptGet.status, 200);
    const ptQ = await ptGet.json();
    assert.equal(ptQ.questions.length, 5);

    const ptPost = await fetch(`${srv.baseUrl}/api/placement-test`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ userId: "student-cefr", answers: [1, 1, 1, 0, 2] }),
    });
    assert.equal(ptPost.status, 200);
    const ptResult = await ptPost.json();
    assert.equal(ptResult.evaluation.cefrLevel, "B2");
    assert.equal(ptResult.profile.cefrLevel, "B2");

    const doneRes = await fetch(`${srv.baseUrl}/api/grammar-complete`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ userId: "student-cefr", lessonId: "a1_be" }),
    });
    assert.equal(doneRes.status, 200);
    const doneData = await doneRes.json();
    assert.ok(doneData.profile.completedGrammarIds.includes("a1_be"));
    assert.ok(doneData.profile.todayTurns >= 1);
  } finally {
    await srv.close();
  }
});

test("GET /api/books, /api/books/:id and POST /api/lesson-progress work end-to-end", async () => {
  const srv = await startTestServer();
  try {
    const listRes = await fetch(`${srv.baseUrl}/api/books?userId=book-user`);
    assert.equal(listRes.status, 200);
    const listData = await listRes.json();
    assert.equal(listData.books.length, 12);

    const filterRes = await fetch(`${srv.baseUrl}/api/books?level=A1&q=coffee`);
    assert.equal(filterRes.status, 200);
    const filterData = await filterRes.json();
    assert.equal(filterData.books.length, 1);
    assert.equal(filterData.books[0].id, "book_coffee");

    const detailRes = await fetch(`${srv.baseUrl}/api/books/book_coffee?userId=book-user`);
    assert.equal(detailRes.status, 200);
    const detailData = await detailRes.json();
    assert.equal(detailData.book.id, "book_coffee");
    assert.ok(detailData.book.dialogue.length >= 6);
    assert.ok(detailData.book.keyVocabulary.length >= 5);
    assert.equal(detailData.linkedMission.id, "coffee_shop");

    const progRes = await fetch(`${srv.baseUrl}/api/lesson-progress`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        userId: "book-user",
        bookId: "book_coffee",
        lineIndex: 1,
        score: 95,
        completed: true,
      }),
    });
    assert.equal(progRes.status, 200);
    const progData = await progRes.json();
    assert.equal(progData.progress.completed, true);
    assert.deepEqual(progData.progress.practicedLines, [1]);
    assert.equal(progData.progress.bestScore, 95);
    assert.ok(progData.profile.xp >= 60);
    assert.ok(progData.profile.completedLessonIds.includes("book_coffee"));
  } finally {
    await srv.close();
  }
});

test("100-word lessons and Spaced Repetition SRS review queue work end-to-end", async () => {
  const srv = await startTestServer();
  try {
    const listRes = await fetch(`${srv.baseUrl}/api/vocab-lessons?userId=srs-user`);
    assert.equal(listRes.status, 200);
    const listData = await listRes.json();
    assert.equal(listData.lessons.length, 3);
    assert.equal(listData.lessons[0].totalWords, 100);
    assert.equal(listData.lessons[1].totalWords, 100);
    assert.equal(listData.lessons[2].totalWords, 100);

    const detailRes = await fetch(`${srv.baseUrl}/api/vocab-lessons/v100_daily_core?userId=srs-user`);
    assert.equal(detailRes.status, 200);
    const detailData = await detailRes.json();
    assert.equal(detailData.words.length, 100);
    assert.equal(detailData.words[0].english, "Hello");

    const revRes = await fetch(`${srv.baseUrl}/api/vocab-review`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        userId: "srs-user",
        wordId: "v1_001",
        english: "Hello",
        khmer: "សួស្តី",
        rating: "again",
      }),
    });
    assert.equal(revRes.status, 200);
    const revData = await revRes.json();
    assert.equal(revData.review.box, 1);

    const queueRes = await fetch(`${srv.baseUrl}/api/review-queue?userId=srs-user`);
    assert.equal(queueRes.status, 200);
    const queueData = await queueRes.json();
    assert.equal(queueData.isStarterBatch, false);
    assert.equal(queueData.due.length, 1);
    assert.equal(queueData.due[0].wordId, "v1_001");
  } finally {
    await srv.close();
  }
});

test("GET /api/books/:id/phrases delivers 10,000+ bilingual practice phrases across all 12 books", async () => {
  const srv = await startTestServer();
  try {
    const booksRes = await fetch(`${srv.baseUrl}/api/books?userId=pb-user`);
    assert.equal(booksRes.status, 200);
    const booksData = await booksRes.json();
    assert.ok(booksData.totalPhraseBankCount >= 10000, `Expected >= 10000 phrases, got ${booksData.totalPhraseBankCount}`);
    for (const b of booksData.books) {
      assert.ok(b.phraseBankCount >= 500, `Book ${b.id} has only ${b.phraseBankCount} phrases`);
    }

    const pageRes = await fetch(`${srv.baseUrl}/api/books/book_coffee/phrases?page=1&limit=20`);
    assert.equal(pageRes.status, 200);
    const pageData = await pageRes.json();
    assert.equal(pageData.phrases.length, 20);
    assert.ok(pageData.totalInBook >= 1000);

    const randRes = await fetch(`${srv.baseUrl}/api/books/book_interview/phrases?random=true&limit=15`);
    assert.equal(randRes.status, 200);
    const randData = await randRes.json();
    assert.equal(randData.phrases.length, 15);
  } finally {
    await srv.close();
  }
});

test("GET /api/business-templates and POST /api/business-translate work end-to-end", async () => {
  const mockFetch = async () => ({
    ok: true,
    json: async () => ({
      candidates: [
        {
          content: {
            parts: [
              {
                text: JSON.stringify({
                  detectedLanguage: "khmer",
                  polishedKhmer: "សួស្តីបង បើខ្ញុំកុម្ម៉ង់ចំនួនច្រើន តើអាចជួយផ្ដល់តម្លៃពិសេសបានទេ?",
                  khmerAdvice: "គួរសរសេររបៀបនេះ ព្រោះបង្ហាញពីបំណងសហការរយៈពេលវែង ធ្វើឱ្យដៃគូងាយបញ្ចុះតម្លៃ។",
                  businessEnglish: "Hi! If we place a bulk order, could you offer us your best wholesale price? We're looking for a long-term partner.",
                  businessChinese: "您好！如果我们批量下单，可以给个最优惠的批发价吗？我们希望能长期合作。",
                  chinesePinyin: "Nín hǎo! Rúguǒ wǒmen pīliàng xiàdān, kěyǐ gěi gè zuì yōuhuì de pīfājià ma?",
                  quickReplies: [
                    { labelKm: "សួរ MOQ", english: "What's your MOQ?", chinese: "起订量是多少？" },
                  ],
                }),
              },
            ],
          },
        },
      ],
    }),
  });

  const srv = await startTestServer({ apiKey: "test-key", fetchImpl: mockFetch });
  try {
    const tplRes = await fetch(`${srv.baseUrl}/api/business-templates`);
    assert.equal(tplRes.status, 200);
    const tplData = await tplRes.json();
    assert.ok(tplData.templates.length >= 6);

    const trRes = await fetch(`${srv.baseUrl}/api/business-translate`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        text: "បើទិញច្រើនចុះថ្លៃអត់បង?",
        tone: "negotiation",
        platform: "wechat",
      }),
    });
    assert.equal(trRes.status, 200);
    const trData = await trRes.json();
    assert.equal(trData.translation.detectedLanguage, "khmer");
    assert.ok(trData.translation.businessEnglish.includes("wholesale"));
    assert.ok(trData.translation.businessChinese.includes("批量下单"));
    assert.equal(trData.translation.quickReplies.length, 1);
  } finally {
    await srv.close();
  }
});

test("Upload Note (.txt) & Word (.docx) files and check word-by-word speaking errors", async () => {
  const srv = await startTestServer();
  try {
    // 1. Upload .txt note via base64
    const noteText = "Good morning everyone.\nI want to practice English speaking every day.";
    const upRes = await fetch(`${srv.baseUrl}/api/docs/upload`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        userId: "doc-user",
        fileName: "my_lesson.txt",
        contentBase64: Buffer.from(noteText, "utf8").toString("base64"),
      }),
    });
    assert.equal(upRes.status, 200);
    const upData = await upRes.json();
    assert.equal(upData.doc.sentences.length, 2);
    const docId = upData.doc.id;

    // 2. Check sentence with a missing word -> detailed wordComparison & score
    const chkRes = await fetch(`${srv.baseUrl}/api/docs/${encodeURIComponent(docId)}/check`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        userId: "doc-user",
        sentenceIndex: 1,
        spokenAttempt: "I want to practice English every day",
      }),
    });
    assert.equal(chkRes.status, 200);
    const chkData = await chkRes.json();
    assert.equal(chkData.evaluation.passed, true);
    assert.ok(chkData.evaluation.missingWords.includes("speaking"));
    assert.ok(chkData.evaluation.wordComparison.some((w) => w.word === "speaking" && w.status === "missing"));
    assert.ok(chkData.evaluation.wordComparison.some((w) => w.word === "English" && w.status === "matched"));

    // 3. List & delete uploaded doc
    const listRes = await fetch(`${srv.baseUrl}/api/docs?userId=doc-user`);
    const listData = await listRes.json();
    assert.equal(listData.docs.length, 1);
    assert.equal(listData.docs[0].practicedCount, 1);

    const delRes = await fetch(`${srv.baseUrl}/api/docs/${encodeURIComponent(docId)}?userId=doc-user`, {
      method: "DELETE",
    });
    const delData = await delRes.json();
    assert.equal(delData.docs.length, 0);
  } finally {
    await srv.close();
  }
});

test("GET /api/app-version, security headers, and structured ERR-xxxx codes work", async () => {
  const srv = await startTestServer({ apiKey: "", groqApiKey: "", openRouterApiKey: "" });
  try {
    const vRes = await fetch(`${srv.baseUrl}/api/app-version`);
    assert.equal(vRes.status, 200);
    assert.equal(vRes.headers.get("x-frame-options"), "DENY");
    assert.equal(vRes.headers.get("x-content-type-options"), "nosniff");
    const vData = await vRes.json();
    assert.ok(vData.latestVersionCode >= 8);
    assert.ok(vData.downloadUrl.includes("releases"));

    const errRes = await fetch(`${srv.baseUrl}/api/chat-turn`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ userId: "u1", userText: "Hello" }),
    });
    assert.equal(errRes.status, 503);
    const errData = await errRes.json();
    assert.equal(errData.errorCode, "ERR-2001");
    assert.ok(String(errData.traceId || "").startsWith("TR-"));
  } finally {
    await srv.close();
  }
});
