export const CEFR_LEVELS = ["A1", "A2", "B1", "B2"];

export const PLACEMENT_QUESTIONS = [
  {
    id: "pt_1",
    level: "A1",
    promptEn: "She ___ a teacher.",
    hintKm: "រើសកិរិយាសព្ទត្រឹមត្រូវសម្រាប់ 'She'",
    options: ["am", "is", "are"],
    correctIndex: 1,
  },
  {
    id: "pt_2",
    level: "A1",
    promptEn: "I eat ___ apple every morning.",
    hintKm: "ពាក្យ 'apple' ផ្ដើមដោយស្រៈ 'a'",
    options: ["a", "an", "are"],
    correctIndex: 1,
  },
  {
    id: "pt_3",
    level: "A2",
    promptEn: "Yesterday I ___ to the market.",
    hintKm: "មានពាក្យ 'Yesterday' (ម្សិលមិញ = អតីតកាល)",
    options: ["go", "went", "going"],
    correctIndex: 1,
  },
  {
    id: "pt_4",
    level: "B1",
    promptEn: "If it rains tomorrow, I ___ at home.",
    hintKm: "ប្រយោគលក្ខខណ្ឌ First Conditional (បើ...នោះ...)",
    options: ["will stay", "stayed", "staying"],
    correctIndex: 0,
  },
  {
    id: "pt_5",
    level: "B2",
    promptEn: "Would you mind ___ the window, please?",
    hintKm: "ក្រោយ 'Would you mind' ត្រូវប្រើកិរិយាសព្ទបែបណា?",
    options: ["open", "to open", "opening"],
    correctIndex: 2,
  },
];

export function evaluatePlacementTest(answers = []) {
  const safeAnswers = Array.isArray(answers) ? answers : [];
  let score = 0;
  for (let i = 0; i < PLACEMENT_QUESTIONS.length; i += 1) {
    if (Number(safeAnswers[i]) === PLACEMENT_QUESTIONS[i].correctIndex) {
      score += 1;
    }
  }

  let cefrLevel = "A1";
  let cefrTitleKm = "A1 — អ្នកចាប់ផ្ដើម (Beginner)";
  let feedbackKm = "ល្អណាស់បង! យើងចាប់ផ្ដើមពីគ្រឹះ A1 ម្ដងមួយជំហានៗ ដើម្បីឱ្យចេះច្បាស់រឹងមាំ!";

  if (score === 2 || score === 3) {
    cefrLevel = "A2";
    cefrTitleKm = "A2 — កម្រិតមូលដ្ឋាន (Elementary)";
    feedbackKm = "ពូកែណាស់បង! បងមានគ្រឹះល្អហើយ យើងអាចរៀនកម្រិត A2 (អតីតកាល អនាគត និងសន្ទនាប្រចាំថ្ងៃ)!";
  } else if (score === 4) {
    cefrLevel = "B1";
    cefrTitleKm = "B1 — កម្រិតមធ្យម (Intermediate)";
    feedbackKm = "អស្ចារ្យណាស់បង! កម្រិត B1 — បងអាចហាត់វេយ្យាករណ៍កម្រិតខ្ពស់ និងសន្ទនាពិតៗបានហើយ!";
  } else if (score >= 5) {
    cefrLevel = "B2";
    cefrTitleKm = "B2 — កម្រិតខ្ពស់ (Upper-Intermediate)";
    feedbackKm = "ពូកែខ្លាំងណាស់បង! ត្រូវទាំងអស់ 5/5 (កម្រិត B2) — តោះហាត់និយាយបែបអាជីព!";
  }

  return {
    score,
    total: PLACEMENT_QUESTIONS.length,
    cefrLevel,
    cefrTitleKm,
    feedbackKm,
  };
}

export const CEFR_GRAMMAR_LESSONS = [
  // A1
  {
    id: "a1_be",
    cefrLevel: "A1",
    titleEn: "Verb to Be (am / is / are)",
    titleKm: "ការប្រើ am / is / are",
    formula: "I am  •  He / She / It is  •  You / We / They are",
    explanationKm:
      "ប្រើដើម្បីប្រាប់ឈ្មោះ មុខរបរ អារម្មណ៍ ឬទីតាំង។ ឧ. ខ្ញុំជាសិស្ស (I am a student), គាត់សប្បាយចិត្ត (He is happy)។",
    examples: [
      { en: "I am from Cambodia.", km: "ខ្ញុំមកពីប្រទេសកម្ពុជា។" },
      { en: "They are my friends.", km: "ពួកគេជាមិត្តភក្តិរបស់ខ្ញុំ។" },
    ],
    quizQuestionEn: "We ___ ready to learn English.",
    quizHintKm: "ប្រធាន 'We' (ពួកយើង) ត្រូវប្រើជាមួយអ្វី?",
    quizOptions: ["am", "is", "are"],
    correctOption: "are",
    speakingChallengeEn: "I am happy to learn English today.",
  },
  {
    id: "a1_articles",
    cefrLevel: "A1",
    titleEn: "Articles (a / an / the)",
    titleKm: "ការប្រើ a / an / the",
    formula: "a + ព្យញ្ជនៈ (a book)  •  an + ស្រៈ a,e,i,o,u (an apple)  •  the = ច្បាស់លាស់",
    explanationKm:
      "ប្រើ 'a' មុខពាក្យផ្ដើមដោយសំឡេងព្យញ្ជនៈ, 'an' មុខពាក្យផ្ដើមដោយសំឡេងស្រៈ (a, e, i, o, u), និង 'the' ពេលសំដៅលើរបស់ជាក់លាក់។",
    examples: [
      { en: "I want a cup of coffee.", km: "ខ្ញុំចង់បានកាហ្វេមួយកែវ។" },
      { en: "She has an umbrella.", km: "នាងមានឆត្រមួយ។" },
    ],
    quizQuestionEn: "He bought ___ orange at the market.",
    quizHintKm: "ពាក្យ 'orange' ផ្ដើមដោយស្រៈ 'o'",
    quizOptions: ["a", "an", "the"],
    correctOption: "an",
    speakingChallengeEn: "I would like an iced coffee and a sandwich.",
  },
  {
    id: "a1_present",
    cefrLevel: "A1",
    titleEn: "Present Simple (do / does)",
    titleKm: "បច្ចុប្បន្នកាលធម្មតា (ទម្លាប់ប្រចាំថ្ងៃ)",
    formula: "I/You/We/They + V1 (do)  •  He/She/It + V1-s/es (does)",
    explanationKm:
      "ប្រើសម្រាប់ទម្លាប់ប្រចាំថ្ងៃ ឬការពិតទូទៅ។ ចំណាំ៖ ជាមួយ He/She/It ត្រូវថែម -s លើកិរិយាសព្ទ និងប្រើ 'Does' ពេលសួរ។",
    examples: [
      { en: "Do you like Khmer food?", km: "តើអ្នកចូលចិត្តម្ហូបខ្មែរទេ?" },
      { en: "She drinks coffee every morning.", km: "នាងផឹកកាហ្វេរៀងរាល់ព្រឹក។" },
    ],
    quizQuestionEn: "___ she live in Phnom Penh?",
    quizHintKm: "សំណួរជាមួយប្រធាន 'she' ត្រូវប្រើ Do ឬ Does?",
    quizOptions: ["Do", "Does", "Is"],
    correctOption: "Does",
    speakingChallengeEn: "I practice English every day.",
  },

  // A2
  {
    id: "a2_past",
    cefrLevel: "A2",
    titleEn: "Past Simple (went / ate / did)",
    titleKm: "អតីតកាលធម្មតា (រឿងដែលកើតរួចហើយ)",
    formula: "Subject + V2 (worked / went / ate)  •  Did + Subject + V1?",
    explanationKm:
      "ប្រើសម្រាប់សកម្មភាពដែលបានបញ្ចប់ក្នុងអតីតកាល (yesterday, last week)។ កិរិយាសព្ទខ្លះប្ដូររូប (go → went, eat → ate)។",
    examples: [
      { en: "I went to Siem Reap last month.", km: "ខ្ញុំបានទៅសៀមរាបកាលពីខែមុន។" },
      { en: "Did you sleep well last night?", km: "តើយប់មិញអ្នកគេងលក់ស្រួលទេ?" },
    ],
    quizQuestionEn: "We ___ delicious noodles yesterday.",
    quizHintKm: "អតីតកាលរបស់ពាក្យ 'eat' គឺអ្វី?",
    quizOptions: ["eat", "ate", "eating"],
    correctOption: "ate",
    speakingChallengeEn: "Yesterday I went to work early.",
  },
  {
    id: "a2_future",
    cefrLevel: "A2",
    titleEn: "Future (going to / will)",
    titleKm: "អនាគតកាល (គម្រោង និងការសម្រេចចិត្ត)",
    formula: "am/is/are + going to + V1 (គម្រោង)  •  will + V1 (សម្រេចចិត្តភ្លាមៗ)",
    explanationKm:
      "ប្រើ 'going to' សម្រាប់អ្វីដែលបងបានរៀបចំគម្រោងទុកជាមុន និង 'will' សម្រាប់ការសម្រេចចិត្តភ្លាមៗ ឬការសន្យា។",
    examples: [
      { en: "I am going to visit my family.", km: "ខ្ញុំនឹងទៅលេងគ្រួសាររបស់ខ្ញុំ។" },
      { en: "I will help you right now.", km: "ខ្ញុំនឹងជួយអ្នកឥឡូវនេះ។" },
    ],
    quizQuestionEn: "Tomorrow I am ___ study English with my AI friend.",
    quizHintKm: "ទម្រង់អនាគតកាល 'am + ___ + V1'",
    quizOptions: ["go to", "going to", "will"],
    correctOption: "going to",
    speakingChallengeEn: "Tomorrow I am going to practice speaking English.",
  },

  // B1
  {
    id: "b1_perfect",
    cefrLevel: "B1",
    titleEn: "Present Perfect (have / has + V3)",
    titleKm: "បទពិសោធន៍ និងសកម្មភាពពីអតីតដល់ឥឡូវ",
    formula: "I/You/We/They have + V3  •  He/She/It has + V3",
    explanationKm:
      "ប្រើដើម្បីនិយាយពីបទពិសោធន៍ជីវិត (ធ្លាប់/មិនធ្លាប់) ឬសកម្មភាពដែលទើបតែធ្វើរួចថ្មីៗ (already, yet, ever)។",
    examples: [
      { en: "Have you ever visited Angkor Wat?", km: "តើអ្នកធ្លាប់ទៅលេងអង្គរវត្តទេ?" },
      { en: "I have already eaten lunch.", km: "ខ្ញុំញ៉ាំបាយថ្ងៃត្រង់រួចហើយ។" },
    ],
    quizQuestionEn: "She ___ lived in Cambodia for three years.",
    quizHintKm: "ប្រធាន 'She' ត្រូវប្រើ have ឬ has?",
    quizOptions: ["have", "has", "is"],
    correctOption: "has",
    speakingChallengeEn: "I have learned many new English words this week.",
  },
  {
    id: "b1_conditional",
    cefrLevel: "B1",
    titleEn: "First Conditional (If + Present, will...)",
    titleKm: "ប្រយោគលក្ខខណ្ឌ (បើ... នោះនឹង...)",
    formula: "If + Present Simple, Subject + will + V1",
    explanationKm:
      "ប្រើដើម្បីនិយាយពីលទ្ធផលដែលអាចកើតឡើងក្នុងអនាគត បើលក្ខខណ្ឌមួយកើតឡើង។ ឧ. បើហាត់រាល់ថ្ងៃ នឹងឆាប់ពូកែ។",
    examples: [
      { en: "If you practice daily, you will speak fluently.", km: "បើអ្នកហាត់រាល់ថ្ងៃ អ្នកនឹងនិយាយបានស្ទាត់។" },
      { en: "If I have time, I will call you.", km: "បើខ្ញុំមានពេល ខ្ញុំនឹងតេទៅអ្នក។" },
    ],
    quizQuestionEn: "If it is sunny, we ___ to the beach.",
    quizHintKm: "ផ្នែកទី ២ នៃ First Conditional ប្រើ 'will + V1'",
    quizOptions: ["will go", "went", "going"],
    correctOption: "will go",
    speakingChallengeEn: "If I practice every day, I will speak English well.",
  },

  // B2
  {
    id: "b2_polite",
    cefrLevel: "B2",
    titleEn: "Polite Requests (Could / Would you mind...)",
    titleKm: "ការស្នើសុំបែបគួរសម និងអាជីព",
    formula: "Could you please + V1?  •  Would you mind + V-ing?",
    explanationKm:
      "នៅកន្លែងការងារ ឬនិយាយជាមួយភ្ញៀវ ការប្រើ 'Could you...' ឬ 'Would you mind + V-ing' ស្ដាប់ទៅគួរសម និងអាជីពជាង 'Can you...' ឆ្ងាយ។",
    examples: [
      { en: "Could you please send me the file?", km: "តើអ្នកអាចជួយផ្ញើឯកសារមកខ្ញុំបានទេ?" },
      { en: "Would you mind speaking a bit slower?", km: "តើអ្នកអាចនិយាយយឺតជាងនេះបន្តិចបានទេ?" },
    ],
    quizQuestionEn: "Would you mind ___ that sentence again?",
    quizHintKm: "ក្រោយ 'Would you mind' ត្រូវប្រើ V-ing",
    quizOptions: ["repeat", "repeating", "to repeat"],
    correctOption: "repeating",
    speakingChallengeEn: "Would you mind speaking a little slower, please?",
  },
];

export function getGrammarLessons(level = "") {
  const clean = String(level || "").trim().toUpperCase();
  const currentLevel = CEFR_LEVELS.includes(clean) ? clean : "A1";
  return {
    levels: CEFR_LEVELS,
    currentLevel,
    lessons: CEFR_GRAMMAR_LESSONS.filter((l) => l.cefrLevel === currentLevel),
  };
}
