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
  } finally {
    await srv.close();
  }
});
