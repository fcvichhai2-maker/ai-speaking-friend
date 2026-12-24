// High-volume natural bilingual phrase bank engine for all 12 Lesson Books.
// Generates 1,000+ natural, grammatically accurate everyday English-Khmer practice phrases per book
// (15,000+ total unique phrases across the 12 books) with deterministic IDs, search, pagination, and shuffle.

const TOPIC_BLUEPRINTS = {
  book_greetings: {
    slots: {
      person: [
        ["friend", "មិត្តភក្តិ", "ហ្វ្រេន"],
        ["everyone", "អ្នកទាំងអស់គ្នា", "អេវរីវ៉ាន់"],
        ["neighbor", "អ្នកជិតខាង", "នេបឺ"],
        ["colleague", "មិត្តរួមការងារ", "ខលីក"],
        ["classmate", "មិត្តរួមថ្នាក់", "ខ្លាសមេត"],
        ["partner", "ដៃគូ", "ផាតនឺ"],
        ["teammate", "សមាជិកក្រុម", "ធីមមេត"],
        ["guest", "ភ្ញៀវ", "ហ្គេស"],
        ["teacher", "គ្រូ", "ធីឈឺ"],
        ["brother", "បងប្រុស", "ប្រាដឺ"],
        ["sister", "បងស្រី", "ស៊ីសធឺ"],
        ["buddy", "សម្លាញ់", "បាត់ឌី"],
      ],
      place: [
        ["Cambodia", "កម្ពុជា", "ខេមបូឌា"],
        ["Phnom Penh", "ភ្នំពេញ", "ភ្នំពេញ"],
        ["Siem Reap", "សៀមរាប", "សៀមរាប"],
        ["Battambang", "បាត់ដំបង", "បាត់ដំបង"],
        ["Kampot", "កំពត", "កំពត"],
        ["Kep", "កែប", "កែប"],
        ["Sihanoukville", "ព្រះសីហនុ", "សីហនុវីល"],
        ["Thailand", "ថៃ", "ថៃឡែន"],
        ["Singapore", "សិង្ហបុរី", "ស៊ីងហ្គាព័រ"],
        ["Japan", "ជប៉ុន", "ជេផែន"],
        ["Australia", "អូស្ត្រាលី", "អូស្ត្រេលៀ"],
        ["the United States", "សហរដ្ឋអាមេរិក", "ដឹ យូណាយធីត ស្តេត"],
      ],
      time: [
        ["today", "ថ្ងៃនេះ", "ធូដេ"],
        ["this morning", "ព្រឹកនេះ", "ឌីស ម័រនីង"],
        ["this afternoon", "រសៀលនេះ", "ឌីស អាហ្វធើនូន"],
        ["this evening", "ល្ងាចនេះ", "ឌីស អ៊ីវនីង"],
        ["this week", "សប្ដាហ៍នេះ", "ឌីស វីក"],
        ["this weekend", "ចុងសប្ដាហ៍នេះ", "ឌីស វីកអ៊ែន"],
        ["lately", "ថ្មីៗនេះ", "ឡេតលី"],
        ["these days", "ប៉ុន្មានថ្ងៃនេះ", "ឌីស ដេស៍"],
        ["tomorrow", "ថ្ងៃស្អែក", "ធូម៉រ៉ូ"],
        ["next week", "សប្ដាហ៍ក្រោយ", "ណិច វីក"],
      ],
      hobby: [
        ["learning English", "រៀនភាសាអង់គ្លេស", "ឡឺនីង អ៊ីងគ្លីស"],
        ["drinking coffee", "ផឹកកាហ្វេ", "ឌ្រីងឃីង ខហ្វហ្វី"],
        ["traveling", "ដើរកម្សាន្ត", "ត្រាវែលីង"],
        ["cooking Khmer food", "ធ្វើម្ហូបខ្មែរ", "ឃុកឃីង ខ្មែរ ហ្វូដ"],
        ["listening to music", "ស្ដាប់ភ្លេង", "លីសិននីង ធូ ម្ញូស៊ីក"],
        ["watching movies", "មើលភាពយន្ត", "វ៉ចឈីង មូវីស៍"],
        ["reading books", "អានសៀវភៅ", "រីឌីង ប៊ុកស៍"],
        ["playing sports", "លេងកីឡា", "ផ្លេអ៊ីង ស្ព័ត"],
        ["taking photos", "ថតរូប", "ថេកឃីង ហ្វូតូស៍"],
        ["meeting new people", "ជួបមនុស្សថ្មីៗ", "មីតធីង ញូ ភីផល"],
      ],
    },
    templates: [
      {
        en: "Hi {person}, how are you doing {time}?",
        km: "សួស្តី{person} តើ{time}អ្នកសុខសប្បាយជាទេ?",
        pr: "ហាយ {person} ហាវ អា យូ ឌូអ៊ីង {time}?",
      },
      {
        en: "Nice to meet you, {person}! Welcome to {place}.",
        km: "រីករាយដែលបានជួបអ្នក {person}! សូមស្វាគមន៍មកកាន់{place}។",
        pr: "ណាយស៍ ធូ មីត យូ {person}! វែលខាំ ធូ {place}។",
      },
      {
        en: "Are you from {place}, or are you just visiting {time}?",
        km: "តើអ្នកមកពី{place} ឬគ្រាន់តែមកលេង{time}?",
        pr: "អា យូ ហ្វ្រម {place} អ័រ អា យូ ចាស់ វីស៊ីតធីង {time}?",
      },
      {
        en: "I'm from {place}, and I really enjoy {hobby}.",
        km: "ខ្ញុំមកពី{place} ហើយខ្ញុំពិតជាចូលចិត្ត{hobby}ណាស់។",
        pr: "អែម ហ្វ្រម {place} អ៊ែន អាយ រៀលលី អ៊ីនចយ {hobby}។",
      },
      {
        en: "It's so great to see you again {time}, {person}!",
        km: "ពិតជារីករាយណាស់ដែលបានជួបអ្នកម្ដងទៀត{time} {person}!",
        pr: "អ៊ីតស៍ សូ ហ្គ្រេត ធូ ស៊ី យូ អឺហ្គេន {time} {person}!",
      },
      {
        en: "Do you like {hobby} when you visit {place}?",
        km: "តើអ្នកចូលចិត្ត{hobby}នៅពេលមកលេង{place}ទេ?",
        pr: "ឌូ យូ ឡៃក៍ {hobby} វែន យូ វីស៊ីត {place}?",
      },
      {
        en: "My {person} lives in {place} and loves {hobby}.",
        km: "{person}របស់ខ្ញុំរស់នៅ{place} ហើយចូលចិត្ត{hobby}ណាស់។",
        pr: "ម៉ាយ {person} លីវស៍ អ៊ីន {place} អ៊ែន ឡាវស៍ {hobby}។",
      },
      {
        en: "Let's catch up {time} and talk about {hobby}!",
        km: "តោះជួបជជែកគ្នា{time} អំពី{hobby}!",
        pr: "ឡែតស៍ ខែតឆ៍ អាប់ {time} អ៊ែន ថក អឺបៅ {hobby}!",
      },
      {
        en: "Have a wonderful time in {place}, {person}!",
        km: "សូមឱ្យមានពេលវេលាដ៏រីករាយនៅ{place}ណា {person}!",
        pr: "ហែវ អឹ វ៉ាន់ដឺហ្វូល ថាម អ៊ីន {place} {person}!",
      },
      {
        en: "How long have you been in {place}, {person}?",
        km: "តើអ្នកនៅ{place}បានយូរប៉ុណ្ណាហើយ {person}?",
        pr: "ហាវ ឡង ហែវ យូ ប៊ីន អ៊ីន {place} {person}?",
      },
      {
        en: "I hope we can meet again {time} in {place}.",
        km: "ខ្ញុំសង្ឃឹមថាយើងអាចជួបគ្នាម្ដងទៀត{time}នៅ{place}។",
        pr: "អាយ ហូប វី ខែន មីត អឺហ្គេន {time} អ៊ីន {place}។",
      },
      {
        en: "What do you usually do {time}? I like {hobby}.",
        km: "តើ{time}អ្នកតែងតែធ្វើអ្វី? ខ្ញុំចូលចិត្ត{hobby}។",
        pr: "វ៉ាត់ ឌូ យូ យូស៊ួលី ឌូ {time}? អាយ ឡៃក៍ {hobby}។",
      },
    ],
  },

  book_coffee: {
    slots: {
      drink: [
        ["iced latte", "ឡាតេទឹកកក", "អាយស៍ ឡាតេ"],
        ["iced Americano", "អាមេរិកាណូទឹកកក", "អាយស៍ អាមេរិកាណូ"],
        ["hot cappuccino", "កាពូឈីណូក្ដៅ", "ហត ខាពូឈីណូ"],
        ["green tea latte", "តែបៃតងឡាតេ", "ហ្គ្រីន ធី ឡាតេ"],
        ["iced milk coffee", "កាហ្វេទឹកដោះគោទឹកកក", "អាយស៍ មីល ខហ្វហ្វី"],
        ["passion fruit tea", "តែផាសិន", "ផាសិន ហ្វ្រូត ធី"],
        ["lemon iced tea", "តែក្រូចឆ្មាទឹកកក", "ឡេម៉ុន អាយស៍ ធី"],
        ["hot mocha", "ម៉ូកាក្ដៅ", "ហត ម៉ូកា"],
        ["fresh orange juice", "ទឹកក្រូចច្របាច់ស្រស់", "ហ្វ្រេស អ័ររ៉េន ជូស"],
        ["strawberry smoothie", "ស្ត្របឺរីក្រឡុក", "ស្ត្របឺរី ស្មូធី"],
        ["chocolate frappe", "សូកូឡាក្រឡុក", "ឆក់កូឡេត ហ្វ្រាប៉េ"],
        ["coconut coffee", "កាហ្វេដូង", "ខូខូណាត់ ខហ្វហ្វី"],
        ["espresso", "អេសប្រេសសូ", "អេសប្រេសសូ"],
        ["caramel macchiato", "ការ៉ាមែល ម៉ាឃីអាតូ", "ការ៉ាមែល ម៉ាឃីអាតូ"],
        ["mango juice", "ទឹកស្វាយ", "ម៉ែងហ្គោ ជូស"],
      ],
      style: [
        ["less sugar", "ផ្អែមតិច", "ឡែស ស៊ូហ្គឺ"],
        ["no sugar", "អត់ស្ករ", "ណូ ស៊ូហ្គឺ"],
        ["less ice", "ទឹកកកតិច", "ឡែស អាយស៍"],
        ["extra shot", "បន្ថែមកាហ្វេមួយសត", "អ៊ិចស្ត្រា សត"],
        ["oat milk", "ទឹកដោះគោអូត", "អូត មីល"],
        ["regular size", "ទំហំធម្មតា", "រេហ្គ្យូឡឺ សាយស៍"],
        ["large size", "ទំហំធំ", "ឡាច សាយស៍"],
        ["to go", "ខ្ចប់ទៅផ្ទះ", "ធូ ហ្គោ"],
        ["for here", "ញ៉ាំនៅទីនេះ", "ហ្វ័រ ហៀរ"],
        ["half sweet", "ផ្អែម ៥០%", "ហាហ្វ ស្វីត"],
      ],
      snack: [
        ["croissant", "នំខ្រូសង់", "ខ្រូសង់"],
        ["cheesecake", "នំឈីសខេក", "ឈីសខេក"],
        ["chocolate muffin", "នំម៉ាហ្វីនសូកូឡា", "ឆក់កូឡេត ម៉ាហ្វីន"],
        ["ham sandwich", "នំប៉័ងសាំងវិច", "ហែម សែនវិច"],
        ["butter toast", "នំប៉័ងអាំងប៊ឺ", "បាត់ធើ ថូស"],
        ["banana bread", "នំចេក", "បាណាណា ប្រេត"],
        ["brownie", "នំប្រោនី", "ប្រោនី"],
        ["cookie", "នំឃុកឃី", "ឃុកឃី"],
      ],
    },
    templates: [
      {
        en: "Hi, I would like one {drink} with {style}, please.",
        km: "សួស្តី ខ្ញុំសុំ{drink}មួយកែវ {style}។",
        pr: "ហាយ អាយ វូដ ឡៃក៍ វ៉ាន់ {drink} វីដ {style} ភ្លីស។",
      },
      {
        en: "Can I get a {drink}, {style}, and a {snack}?",
        km: "ខ្ញុំសុំ{drink} ({style}) និង{snack}មួយបានទេ?",
        pr: "ខែន អាយ ហ្គេត អឹ {drink} {style} អ៊ែន អឹ {snack}?",
      },
      {
        en: "How much is a {drink} with a {snack}?",
        km: "តើ{drink}ជាមួយ{snack}ថ្លៃប៉ុន្មាន?",
        pr: "ហាវ ម៉ាច់ អ៊ីស អឹ {drink} វីដ អឹ {snack}?",
      },
      {
        en: "Could you make my {drink} with {style}?",
        km: "តើអ្នកអាចធ្វើ{drink}របស់ខ្ញុំឱ្យ{style}បានទេ?",
        pr: "ឃូដ យូ មេក ម៉ាយ {drink} វីដ {style}?",
      },
      {
        en: "Is the {drink} fresh today? I'd like it {style}.",
        km: "តើថ្ងៃនេះ{drink}ឆ្ងាញ់ទេ? ខ្ញុំសុំយក{style}។",
        pr: "អ៊ីស ដឹ {drink} ហ្វ្រេស ធូដេ? អាយដ៍ ឡៃក៍ អ៊ីត {style}។",
      },
      {
        en: "Please warm up this {snack} and serve it with my {drink}.",
        km: "សូមកម្ដៅ{snack}នេះ ហើយយកមកជាមួយ{drink}ខ្ញុំផង។",
        pr: "ភ្លីស វ៉ម អាប់ ឌីស {snack} អ៊ែន សើវ អ៊ីត វីដ ម៉ាយ {drink}។",
      },
      {
        en: "Do you recommend the {drink} or the {snack}?",
        km: "តើអ្នកណែនាំ{drink} ឬ{snack}?",
        pr: "ឌូ យូ រេខំមែន ដឹ {drink} អ័រ ដឹ {snack}?",
      },
      {
        en: "I'll take two cups of {drink}, both {style}, please.",
        km: "ខ្ញុំយក{drink} ២ កែវ ទាំងពីរសុំ{style}។",
        pr: "អាយល៍ ថេក ធូ ខាប់ អហ្វ {drink} បូត {style} ភ្លីស។",
      },
      {
        en: "Excuse me, I ordered a {drink} with {style}.",
        km: "សុំទោស ខ្ញុំបានកុម្ម៉ង់{drink} {style}។",
        pr: "អ៊ិចស្គ្យូស មី អាយ អ័រឌឺត អឹ {drink} វីដ {style}។",
      },
      {
        en: "This {drink} and {snack} taste amazing!",
        km: "{drink} និង{snack}នេះឆ្ងាញ់ខ្លាំងណាស់!",
        pr: "ឌីស {drink} អ៊ែន {snack} ថេស អឺមេស៊ីង!",
      },
    ],
  },

  book_restaurant: {
    slots: {
      dish: [
        ["fried rice", "បាយឆា", "ហ្វ្រាយ រ៉ាយស៍"],
        ["beef lok lak", "ឡុកឡាក់សាច់គោ", "ប៊ីហ្វ ឡុកឡាក់"],
        ["fish amok", "អាម៉ុកត្រី", "ហ្វីស អាម៉ុក"],
        ["grilled chicken", "សាច់មាន់អាំង", "ហ្គ្រីល ឈីកខិន"],
        ["seafood noodles", "មីឆាគ្រឿងសមុទ្រ", "ស៊ីហ្វូដ នូឌល"],
        ["vegetable soup", "សម្លបន្លែ", "វេជីថេប៊ល ស៊ុប"],
        ["spring rolls", "ចៃយ៉", "ស្ព្រីង រ៉ូល"],
        ["fried noodles", "គុយទាវឆា", "ហ្វ្រាយ នូឌល"],
        ["green curry", "ការីបៃតង", "ហ្គ្រីន ខឺរី"],
        ["grilled pork with rice", "បាយសាច់ជ្រូកអាំង", "ហ្គ្រីល ផក វីដ រ៉ាយស៍"],
        ["papaya salad", "បុកល្ហុង", "ផាផាយ៉ា សាឡាដ"],
        ["steamed fish", "ត្រីចំហុយ", "ស្ទីម ហ្វីស"],
        ["chicken soup", "ស៊ុបមាន់", "ឈីកខិន ស៊ុប"],
        ["garlic shrimp", "បង្គាបំពងខ្ទឹមស", "ហ្គាលីក ស្រ៊ីម"],
      ],
      note: [
        ["not too spicy", "កុំហឹរពេក", "ណត ធូ ស្ប៉ាយស៊ី"],
        ["extra spicy", "ហឹរខ្លាំង", "អ៊ិចស្ត្រា ស្ប៉ាយស៊ី"],
        ["no peanuts", "កុំដាក់សណ្ដែកដី", "ណូ ភីណាត់"],
        ["no MSG", "កុំដាក់ប៊ីចេង", "ណូ អ៊ិមអេសជី"],
        ["more vegetables", "ថែមបន្លែច្រើន", "ម័រ វេជីថេប៊ល"],
        ["without onions", "កុំដាក់ខ្ទឹមបារាំង", "វីដអោត អានញៀន"],
        ["well done", "ឆ្អិនល្អ", "វែល ដាន់"],
        ["fresh and hot", "ក្ដៅៗស្រស់ៗ", "ហ្វ្រេស អ៊ែន ហត"],
        ["for sharing", "សម្រាប់ញ៉ាំជុំគ្នា", "ហ្វ័រ ស៊ែរីង"],
        ["to take away", "ខ្ចប់ទៅផ្ទះ", "ធូ ថេក អឺវេ"],
      ],
      table: [
        ["two", "២ នាក់", "ធូ"],
        ["three", "៣ នាក់", "ទ្រី"],
        ["four", "៤ នាក់", "ហ្វ័រ"],
        ["five", "៥ នាក់", "ហ្វាយ"],
        ["six", "៦ នាក់", "ស៊ីក"],
        ["a family of four", "គ្រួសារ ៤ នាក់", "អឹ ហ្វាមីលី អហ្វ ហ្វ័រ"],
        ["two by the window", "២ នាក់ក្បែរបង្អួច", "ធូ បាយ ដឹ វីនដូ"],
        ["four outside", "៤ នាក់នៅខាងក្រៅ", "ហ្វ័រ អោតសាយ"],
      ],
    },
    templates: [
      {
        en: "Good evening, we'd like a table for {table}, please.",
        km: "សួស្តីពេលល្ងាច ពួកយើងសុំតុសម្រាប់{table}។",
        pr: "ហ្គូដ អ៊ីវនីង វីដ ឡៃក៍ អឹ ថេប៊ល ហ្វ័រ {table} ភ្លីស។",
      },
      {
        en: "I'll have the {dish}, {note}, please.",
        km: "ខ្ញុំយក{dish} សុំ{note}ផង។",
        pr: "អាយល៍ ហែវ ដឹ {dish} {note} ភ្លីស។",
      },
      {
        en: "Could you make the {dish} {note}?",
        km: "តើអ្នកអាចធ្វើ{dish}ឱ្យ{note}បានទេ?",
        pr: "ឃូដ យូ មេក ដឹ {dish} {note}?",
      },
      {
        en: "Is the {dish} good for a table of {table}?",
        km: "តើ{dish}ល្មមសម្រាប់តុ{table}ទេ?",
        pr: "អ៊ីស ដឹ {dish} ហ្គូដ ហ្វ័រ អឹ ថេប៊ល អហ្វ {table}?",
      },
      {
        en: "Excuse me, how long will the {dish} take?",
        km: "សុំទោស តើ{dish}ត្រូវចាំប៉ុន្មាននាទី?",
        pr: "អ៊ិចស្គ្យូស មី ហាវ ឡង វីល ដឹ {dish} ថេក?",
      },
      {
        en: "This {dish} is delicious! We'd like another order {note}.",
        km: "{dish}នេះឆ្ងាញ់ណាស់! សុំថែមមួយចានទៀត {note}។",
        pr: "ឌីស {dish} អ៊ីស ឌីលីសឹស! វីដ ឡៃក៍ អឺណាដឺ អ័រឌើ {note}។",
      },
      {
        en: "We are a group of {table}. Can we order {dish}?",
        km: "ពួកយើងមាន{table}។ តើយើងអាចកុម្ម៉ង់{dish}បានទេ?",
        pr: "វី អា អឹ ហ្គ្រុប អហ្វ {table}។ ខែន វី អ័រឌើ {dish}?",
      },
      {
        en: "Can we get the bill for our {dish} and drinks, please?",
        km: "សុំគិតលុយសម្រាប់{dish} និងភេសជ្ជៈរបស់ពួកយើងផង។",
        pr: "ខែន វី ហ្គេត ដឹ ប៊ីល ហ្វ័រ អៅអ័រ {dish} អ៊ែន ឌ្រីង ភ្លីស?",
      },
      {
        en: "Please pack the leftover {dish} {note}.",
        km: "សូមខ្ចប់{dish}ដែលសល់នេះ {note}ផង។",
        pr: "ភ្លីស ផែក ដឹ ឡែហ្វអូវើ {dish} {note}។",
      },
    ],
  },

  book_shopping: {
    slots: {
      item: [
        ["shirt", "អាវ", "សឺត"],
        ["T-shirt", "អាវយឺត", "ធីសឺត"],
        ["jacket", "អាវធំ", "ជែកឃីត"],
        ["pair of shoes", "ស្បែកជើងមួយគូ", "ផែរ អហ្វ ស៊ូស៍"],
        ["pair of jeans", "ខោខូវប៊យមួយ", "ផែរ អហ្វ ជីន"],
        ["dress", "រ៉ូប", "ដ្រេស"],
        ["backpack", "កាតាបស្ពាយ", "ប៊ែកផែក"],
        ["handbag", "កាបូបដៃ", "ហែនប៊ែក"],
        ["watch", "នាឡិកាដៃ", "វ៉ច"],
        ["hat", "មួក", "ហែត"],
        ["sunglasses", "វ៉ែនតាខ្មៅ", "សាន់ក្លាសស៊ីស"],
        ["phone case", "សំបកទូរស័ព្ទ", "ហ្វូន ខេស"],
        ["scarf", "ក្រមា / កន្សែងបង់ក", "ស្កាហ្វ"],
        ["wallet", "កាបូបលុយ", "វ៉លឡែត"],
      ],
      color: [
        ["black", "ពណ៌ខ្មៅ", "ប្លែក"],
        ["white", "ពណ៌ស", "វ៉ាយ"],
        ["blue", "ពណ៌ខៀវ", "ប្លូ"],
        ["red", "ពណ៌ក្រហម", "រ៉េត"],
        ["green", "ពណ៌បៃតង", "ហ្គ្រីន"],
        ["gray", "ពណ៌ប្រផេះ", "ហ្គ្រេ"],
        ["brown", "ពណ៌ត្នោត", "ប្រោន"],
        ["pink", "ពណ៌ផ្កាឈូក", "ភីង"],
        ["yellow", "ពណ៌លឿង", "យ៉េឡូ"],
        ["beige", "ពណ៌ពងមាន់", "បេជ"],
      ],
      size: [
        ["small", "ទំហំ S", "ស្មល"],
        ["medium", "ទំហំ M", "មីឌៀម"],
        ["large", "ទំហំ L", "ឡាច"],
        ["extra large", "ទំហំ XL", "អ៊ិចស្ត្រា ឡាច"],
        ["a bigger size", "ទំហំធំជាងនេះ", "អឹ ប៊ីកហ្គឺ សាយស៍"],
        ["a smaller size", "ទំហំតូចជាងនេះ", "អឹ ស្មលឡឺ សាយស៍"],
        ["good quality", "គុណភាពល្អ", "ហ្គូដ ខ្វលីធី"],
        ["a lower price", "តម្លៃទាបជាងនេះ", "អឹ ឡូវើ ប្រាយស៍"],
      ],
    },
    templates: [
      {
        en: "Excuse me, how much is this {color} {item}?",
        km: "សុំទោស តើ{item}{color}នេះថ្លៃប៉ុន្មាន?",
        pr: "អ៊ិចស្គ្យូស មី ហាវ ម៉ាច់ អ៊ីស ឌីស {color} {item}?",
      },
      {
        en: "Do you have this {color} {item} in {size}?",
        km: "តើអ្នកមាន{item}{color}នេះ{size}ទេ?",
        pr: "ឌូ យូ ហែវ ឌីស {color} {item} អ៊ីន {size}?",
      },
      {
        en: "Can I try on this {color} {item}?",
        km: "តើខ្ញុំអាចសាកល{item}{color}នេះបានទេ?",
        pr: "ខែន អាយ ត្រាយ អន ឌីស {color} {item}?",
      },
      {
        en: "I'm looking for a {color} {item} with {size}.",
        km: "ខ្ញុំកំពុងរកទិញ{item}{color} {size}។",
        pr: "អែម លូកឃីង ហ្វ័រ អឹ {color} {item} វីដ {size}។",
      },
      {
        en: "Can you give me a discount on this {color} {item}?",
        km: "តើអាចបញ្ចុះតម្លៃលើ{item}{color}នេះបន្តិចបានទេ?",
        pr: "ខែន យូ ហ្គីវ មី អឹ ឌីសខោន អន ឌីស {color} {item}?",
      },
      {
        en: "I like the {color} {item}! I'll take it in {size}.",
        km: "ខ្ញុំពេញចិត្ត{item}{color}នេះ! ខ្ញុំយក{size}។",
        pr: "អាយ ឡៃក៍ ដឹ {color} {item}! អាយល៍ ថេក អ៊ីត អ៊ីន {size}។",
      },
      {
        en: "Is this {color} {item} on sale today?",
        km: "តើថ្ងៃនេះ{item}{color}នេះមានបញ្ចុះតម្លៃទេ?",
        pr: "អ៊ីស ឌីស {color} {item} អន សេល ធូដេ?",
      },
      {
        en: "Can I exchange this {item} for {size}?",
        km: "តើខ្ញុំអាចដូរ{item}នេះយក{size}បានទេ?",
        pr: "ខែន អាយ អ៊ិចឆេង ឌីស {item} ហ្វ័រ {size}?",
      },
      {
        en: "Do you accept QR payment for this {color} {item}?",
        km: "តើអ្នកទទួលបង់តាម QR សម្រាប់{item}{color}នេះទេ?",
        pr: "ឌូ យូ អ៊ែកសេប ឃ្យូអា ផេម៉ិន ហ្វ័រ ឌីស {color} {item}?",
      },
    ],
  },

  book_directions: {
    slots: {
      place: [
        ["the Royal Palace", "ព្រះបរមរាជវាំង", "ដឹ រ៉យយ៉ាល់ ផាឡេស"],
        ["the Central Market", "ផ្សារធំថ្មី", "ដឹ សេនត្រល ម៉ាឃីត"],
        ["the riverside", "មាត់ទន្លេ", "ដឹ រីវើសាយ"],
        ["the airport", "អាកាសយានដ្ឋាន", "ដឹ អ៊ែផត"],
        ["the bus station", "ចំណតឡានក្រុង", "ដឹ បាស ស្តេសិន"],
        ["the nearest ATM", "ម៉ាស៊ីន ATM ជិតបំផុត", "ដឹ នៀរេស អេធីអឹម"],
        ["the shopping mall", "ផ្សារទំនើប", "ដឹ សបភីង ម៉ល"],
        ["the pharmacy", "ឱសថស្ថាន", "ដឹ ហ្វាម៉ាស៊ី"],
        ["the hospital", "មន្ទីរពេទ្យ", "ដឹ ហសភីថល"],
        ["the train station", "ស្ថានីយរថភ្លើង", "ដឹ ត្រេន ស្តេសិន"],
        ["the coffee shop", "ហាងកាហ្វេ", "ដឹ ខហ្វហ្វី សប"],
        ["my hotel", "សណ្ឋាគាររបស់ខ្ញុំ", "ម៉ាយ ហូថែល"],
      ],
      turn: [
        ["go straight for two blocks", "ទៅត្រង់ ២ ប្លុក", "ហ្គោ ស្ត្រេត ហ្វ័រ ធូ ប្លុក"],
        ["turn left at the traffic light", "បត់ឆ្វេងត្រង់ភ្លើងស្តុប", "ធើន ឡែហ្វ អ៊ែត ដឹ ត្រាហ្វីក ឡាយ"],
        ["turn right at the corner", "បត់ស្ដាំត្រង់ផ្លូវបំបែក", "ធើន រ៉ាយ អ៊ែត ដឹ ខ័រនឺ"],
        ["cross the main street", "ឆ្លងផ្លូវធំ", "ក្រស ដឹ មេន ស្ត្រីត"],
        ["walk past the bank", "ដើរហួសធនាគារ", "វ៉ក ផាស ដឹ បែង"],
        ["take the second left", "បត់ឆ្វេងនៅផ្លូវទី ២", "ថេក ដឹ សេខិន ឡែហ្វ"],
        ["keep going until the roundabout", "ទៅត្រង់រហូតដល់រង្វង់មូល", "ឃីប ហ្គោអ៊ីង អាន់ធីល ដឹ រោនអឺបៅ"],
        ["stop right in front of the gate", "ឈប់នៅពីមុខខ្លោងទ្វារ", "ស្តុប រ៉ាយ អ៊ីន ហ្វ្រាន់ អហ្វ ដឹ ហ្គេត"],
      ],
      transport: [
        ["on foot", "ដោយថ្មើរជើង", "អន ហ្វូត"],
        ["by tuk-tuk", "ដោយកង់បី", "បាយ ទុកទុក"],
        ["by taxi", "ដោយតាក់ស៊ី", "បាយ ថែកស៊ី"],
        ["by bus", "ដោយឡានក្រុង", "បាយ បាស"],
        ["by motorbike", "ដោយម៉ូតូ", "បាយ ម៉ូតូបាយ"],
        ["by car", "ដោយឡាន", "បាយ ខា"],
        ["in 5 minutes", "ក្នុងរយៈពេល ៥ នាទី", "អ៊ីន ហ្វាយ មីនីត"],
        ["in 10 minutes", "ក្នុងរយៈពេល ១០ នាទី", "អ៊ីន ថែន មីនីត"],
        ["in 15 minutes", "ក្នុងរយៈពេល ១៥ នាទី", "អ៊ីន ហ្វីហ្វធីន មីនីត"],
        ["in 20 minutes", "ក្នុងរយៈពេល ២០ នាទី", "អ៊ីន ធ្វែនធី មីនីត"],
      ],
    },
    templates: [
      {
        en: "Excuse me, how do I get to {place} {transport}?",
        km: "សុំទោស តើខ្ញុំត្រូវទៅ{place}{transport}តាមណា?",
        pr: "អ៊ិចស្គ្យូស មី ហាវ ឌូ អាយ ហ្គេត ធូ {place} {transport}?",
      },
      {
        en: "To reach {place}, just {turn}.",
        km: "ដើម្បីទៅដល់{place} គ្រាន់តែ{turn}។",
        pr: "ធូ រីច {place} ចាស់ {turn}។",
      },
      {
        en: "Is {place} far from here? Can I go {transport}?",
        km: "តើ{place}ឆ្ងាយពីទីនេះទេ? ខ្ញុំអាចទៅ{transport}បានទេ?",
        pr: "អ៊ីស {place} ហ្វា ហ្វ្រម ហៀរ? ខែន អាយ ហ្គោ {transport}?",
      },
      {
        en: "Driver, please take me to {place} and {turn}.",
        km: "ពូអ្នកបើកបរ សូមជូនខ្ញុំទៅ{place} ហើយ{turn}។",
        pr: "ដ្រាយវើ ភ្លីស ថេក មី ធូ {place} អ៊ែន {turn}។",
      },
      {
        en: "How much does it cost to go to {place} {transport}?",
        km: "តើទៅ{place}{transport}អស់ថ្លៃប៉ុន្មាន?",
        pr: "ហាវ ម៉ាច់ ដាស អ៊ីត ខស ធូ ហ្គោ ធូ {place} {transport}?",
      },
      {
        en: "You can reach {place} {transport} if you {turn}.",
        km: "អ្នកអាចទៅដល់{place}{transport} បើអ្នក{turn}។",
        pr: "យូ ខែន រីច {place} {transport} អ៊ីហ្វ យូ {turn}។",
      },
      {
        en: "Can you show me {place} on the map? Should I go {transport}?",
        km: "តើអ្នកអាចចង្អុល{place}លើផែនទីបានទេ? ខ្ញុំគួរទៅ{transport}ទេ?",
        pr: "ខែន យូ សូ មី {place} អន ដឹ ម៉ែប? ស៊ូដ អាយ ហ្គោ {transport}?",
      },
      {
        en: "Please drop me off near {place} — just {turn}.",
        km: "សូមឈប់ដាក់ខ្ញុំនៅជិត{place} — គ្រាន់តែ{turn}។",
        pr: "ភ្លីស ដ្រប់ មី អហ្វ នៀរ {place} — ចាស់ {turn}។",
      },
    ],
  },

  book_hotel: {
    slots: {
      room: [
        ["single room", "បន្ទប់គ្រែមួយ", "ស៊ីងហ្គល រូម"],
        ["double room", "បន្ទប់គ្រែធំ", "ដាប៊ល រូម"],
        ["twin room", "បន្ទប់គ្រែពីរ", "ធ្វីន រូម"],
        ["family suite", "បន្ទប់គ្រួសារ", "ហ្វាមីលី ស្វីត"],
        ["deluxe room", "បន្ទប់ប្រណីត", "ឌីឡាក់ រូម"],
        ["river-view room", "បន្ទប់មើលឃើញទន្លេ", "រីវើ វ្យូ រូម"],
        ["quiet room", "បន្ទប់ស្ងប់ស្ងាត់", "ខ្វាយអិត រូម"],
        ["non-smoking room", "បន្ទប់គ្មានផ្សែងបារី", "ណាន់ ស្មូកឃីង រូម"],
      ],
      nights: [
        ["one night", "១ យប់", "វ៉ាន់ ណាយ"],
        ["two nights", "២ យប់", "ធូ ណាយស៍"],
        ["three nights", "៣ យប់", "ទ្រី ណាយស៍"],
        ["four nights", "៤ យប់", "ហ្វ័រ ណាយស៍"],
        ["five nights", "៥ យប់", "ហ្វាយ ណាយស៍"],
        ["one week", "១ សប្ដាហ៍", "វ៉ាន់ វីក"],
        ["the weekend", "ចុងសប្ដាហ៍", "ដឹ វីកអ៊ែន"],
      ],
      request: [
        ["extra towels", "កន្សែងបន្ថែម", "អ៊ិចស្ត្រា ថាវអិល"],
        ["an extra pillow", "ខ្នើយបន្ថែមមួយ", "អ៊ែន អ៊ិចស្ត្រា ភីឡូ"],
        ["the Wi-Fi password", "លេខសម្ងាត់ Wi-Fi", "ដឹ វ៉ាយហ្វាយ ផាស្វើត"],
        ["room cleaning", "ការសម្អាតបន្ទប់", "រូម ឃ្លីននីង"],
        ["late check-out", "ការចេញយឺតបន្តិច", "ឡេត ឆែកអោត"],
        ["early check-in", "ការចូលមុនម៉ោង", "អើលី ឆែកអ៊ីន"],
        ["airport pickup", "សេវាទទួលនៅអាកាសយានដ្ឋាន", "អ៊ែផត ភីកអាប់"],
        ["breakfast included", "បញ្ចូលអាហារពេលព្រឹក", "ប្រេកហ្វាស អ៊ីនឃ្លូឌីត"],
        ["a wake-up call", "សេវាដាស់ពេលព្រឹក", "អឹ វេកអាប់ ខល"],
        ["bottled water", "ទឹកសុទ្ធដប", "បតធល វ៉ធឺ"],
        ["a spare key card", "កាតបន្ទប់បន្ថែម", "អឹ ស្ពែរ ឃី ខាត"],
        ["iron and board", "ឆ្នាំងអ៊ុត", "អាយអឹន អ៊ែន ប័រដ"],
      ],
    },
    templates: [
      {
        en: "Hi, I have a reservation for a {room} for {nights}.",
        km: "សួស្តី ខ្ញុំបានកក់{room}សម្រាប់{nights}។",
        pr: "ហាយ អាយ ហែវ អឹ រ៉េសឺវេសិន ហ្វ័រ អឹ {room} ហ្វ័រ {nights}។",
      },
      {
        en: "Do you have a {room} available for {nights}?",
        km: "តើអ្នកមាន{room}ទំនេរសម្រាប់{nights}ទេ?",
        pr: "ឌូ យូ ហែវ អឹ {room} អឺវេលឺប៊ល ហ្វ័រ {nights}?",
      },
      {
        en: "Could I please request {request} for my {room}?",
        km: "តើខ្ញុំអាចសុំ{request}សម្រាប់{room}របស់ខ្ញុំបានទេ?",
        pr: "ឃូដ អាយ ភ្លីស រីខ្វេស {request} ហ្វ័រ ម៉ាយ {room}?",
      },
      {
        en: "Does the {room} for {nights} include {request}?",
        km: "តើ{room}សម្រាប់{nights}មានបញ្ចូល{request}ទេ?",
        pr: "ដាស ដឹ {room} ហ្វ័រ {nights} អ៊ីនឃ្លូត {request}?",
      },
      {
        en: "How much is a {room} for {nights} with {request}?",
        km: "តើ{room}សម្រាប់{nights}រួមទាំង{request}ថ្លៃប៉ុន្មាន?",
        pr: "ហាវ ម៉ាច់ អ៊ីស អឹ {room} ហ្វ័រ {nights} វីដ {request}?",
      },
      {
        en: "Hello front desk, could you send {request} to my {room}?",
        km: "អាឡូកន្លែងទទួលភ្ញៀវ តើអាចយក{request}មក{room}ខ្ញុំបានទេ?",
        pr: "ហេឡូ ហ្វ្រាន់ ដេស ឃូដ យូ សេន {request} ធូ ម៉ាយ {room}?",
      },
      {
        en: "I'd like to extend my {room} stay for {nights}.",
        km: "ខ្ញុំចង់បន្តស្នាក់នៅ{room}ថែម{nights}ទៀត។",
        pr: "អាយដ៍ ឡៃក៍ ធូ អ៊ិចស្តែន ម៉ាយ {room} ស្តេ ហ្វ័រ {nights}។",
      },
      {
        en: "Thank you for the {room}! Could we also arrange {request}?",
        km: "អរគុណសម្រាប់{room}! តើយើងអាចសុំ{request}បន្ថែមបានទេ?",
        pr: "ថេងឃ្យូ ហ្វ័រ ដឹ {room}! ឃូដ វី អលសូ អឺរេង {request}?",
      },
    ],
  },

  book_airport: {
    slots: {
      city: [
        ["Bangkok", "បាងកក", "បាងកក"],
        ["Singapore", "សិង្ហបុរី", "ស៊ីងហ្គាព័រ"],
        ["Tokyo", "តូក្យូ", "តូក្យូ"],
        ["Seoul", "សេអ៊ូល", "សេអ៊ូល"],
        ["Kuala Lumpur", "គូឡាឡាំពួរ", "គូឡាឡាំពួរ"],
        ["Phnom Penh", "ភ្នំពេញ", "ភ្នំពេញ"],
        ["Siem Reap", "សៀមរាប", "សៀមរាប"],
        ["Sydney", "ស៊ីដនី", "ស៊ីដនី"],
        ["London", "ឡុងដ៍", "ឡាន់ដិន"],
        ["New York", "ញូវយ៉ក", "ញូវយ៉ក"],
      ],
      purpose: [
        ["on vacation", "មកដើរលេងវិស្សមកាល", "អន វ៉េខេសិន"],
        ["for business", "មកធ្វើការងារធុរកិច្ច", "ហ្វ័រ ប៊ីស៊ីនីស"],
        ["to visit family", "មកលេងគ្រួសារ", "ធូ វីស៊ីត ហ្វាមីលី"],
        ["for a conference", "មកចូលរួមសន្និសីទ", "ហ្វ័រ អឹ ខនហ្វឺរិន"],
        ["to visit friends", "មកសួរសុខទុក្ខមិត្តភក្តិ", "ធូ វីស៊ីត ហ្វ្រេន"],
        ["for study", "មកសិក្សា", "ហ្វ័រ ស្តាឌី"],
        ["in transit", "គ្រាន់តែឆ្លងកាត់ប្ដូរជើងហោះហើរ", "អ៊ីន ត្រេនស៊ីត"],
      ],
      item: [
        ["my boarding pass", "សំបុត្រឡើងយន្តហោះខ្ញុំ", "ម៉ាយ ប័រឌីង ផាស"],
        ["my passport", "លិខិតឆ្លងដែនខ្ញុំ", "ម៉ាយ ផាស្ព័ត"],
        ["my checked luggage", "វ៉ាលីផ្ញើរបស់ខ្ញុំ", "ម៉ាយ ឆែក ឡាក់ហ្គេជ"],
        ["my carry-on bag", "កាបូបយួរដៃខ្ញុំ", "ម៉ាយ ខែរីអន ប៊ែក"],
        ["the boarding gate", "ច្រកឡើងយន្តហោះ", "ដឹ ប័រឌីង ហ្គេត"],
        ["the baggage claim", "កន្លែងយកវ៉ាលី", "ដឹ ប៊ែកហ្គេជ ខ្លេម"],
        ["the check-in counter", "កន្លែង Check-in", "ដឹ ឆែកអ៊ីន ខោនធើ"],
        ["a window seat", "កៅអីក្បែរបង្អួច", "អឹ វីនដូ ស៊ីត"],
        ["an aisle seat", "កៅអីក្បែរផ្លូវដើរ", "អ៊ែន អាយអិល ស៊ីត"],
        ["my return ticket", "សំបុត្រត្រឡប់ទៅវិញខ្ញុំ", "ម៉ាយ រីធើន ធីកឃីត"],
      ],
    },
    templates: [
      {
        en: "I'm flying to {city} {purpose}. Here is {item}.",
        km: "ខ្ញុំហោះទៅ{city}{purpose}។ នេះគឺ{item}។",
        pr: "អែម ហ្វ្លាយអ៊ីង ធូ {city} {purpose}។ ហៀរ អ៊ីស {item}។",
      },
      {
        en: "Excuse me, where can I find {item} for the flight to {city}?",
        km: "សុំទោស តើខ្ញុំរក{item}សម្រាប់ជើងហោះហើរទៅ{city}នៅឯណា?",
        pr: "អ៊ិចស្គ្យូស មី វែរ ខែន អាយ ហ្វាញ {item} ហ្វ័រ ដឹ ហ្វ្លាយ ធូ {city}?",
      },
      {
        en: "I'm traveling to {city} {purpose}. Could I have {item}?",
        km: "ខ្ញុំធ្វើដំណើរទៅ{city}{purpose}។ តើខ្ញុំអាចសុំ{item}បានទេ?",
        pr: "អែម ត្រាវែលីង ធូ {city} {purpose}។ ឃូដ អាយ ហែវ {item}?",
      },
      {
        en: "Is the flight to {city} on time? I already have {item}.",
        km: "តើជើងហោះហើរទៅ{city}ទាន់ម៉ោងទេ? ខ្ញុំមាន{item}រួចហើយ។",
        pr: "អ៊ីស ដឹ ហ្វ្លាយ ធូ {city} អន ថាម? អាយ អលរេឌី ហែវ {item}។",
      },
      {
        en: "Officer, I'm visiting {city} {purpose} and here is {item}.",
        km: "លោកមន្ត្រី ខ្ញុំមក{city}{purpose} ហើយនេះជា{item}។",
        pr: "អហ្វហ្វីសឺ អែម វីស៊ីតធីង {city} {purpose} អ៊ែន ហៀរ អ៊ីស {item}។",
      },
      {
        en: "Could you help me check {item} for {city}?",
        km: "តើអ្នកអាចជួយពិនិត្យ{item}សម្រាប់ទៅ{city}បានទេ?",
        pr: "ឃូដ យូ ហែលភ៍ មី ឆែក {item} ហ្វ័រ {city}?",
      },
      {
        en: "What time does boarding start for {city}? I need {item}.",
        km: "តើជើងហោះហើរទៅ{city}ឡើងយន្តហោះម៉ោងប៉ុន្មាន? ខ្ញុំត្រូវការ{item}។",
        pr: "វ៉ាត់ ថាម ដាស ប័រឌីង ស្តាត ហ្វ័រ {city}? អាយ នីត {item}។",
      },
      {
        en: "I'm going to {city} {purpose} — please check {item}.",
        km: "ខ្ញុំទៅ{city}{purpose} — សូមជួយពិនិត្យ{item}ផង។",
        pr: "អែម ហ្គោអ៊ីង ធូ {city} {purpose} — ភ្លីស ឆែក {item}។",
      },
    ],
  },

  book_doctor: {
    slots: {
      symptom: [
        ["a headache", "ឈឺក្បាល", "អឹ ហេដអេក"],
        ["a fever", "ក្ដៅខ្លួន", "អឹ ហ្វីវើ"],
        ["a sore throat", "ឈឺបំពង់ក", "អឹ ស័រ ត្រូត"],
        ["a cough", "ក្អក", "អឹ ខហ្វ"],
        ["a stomachache", "ឈឺពោះ", "អឹ ស្តាម៉ាក់អេក"],
        ["a runny nose", "ហៀរសំបោរ", "អឹ រ៉ាន់នី ណូស"],
        ["back pain", "ឈឺខ្នង", "ប៊ែក ផេន"],
        ["a toothache", "ឈឺធ្មេញ", "អឹ ធូសអេក"],
        ["dizziness", "វិលមុខ", "ឌីស៊ីនីស"],
        ["allergies", "អាលែហ្ស៊ី", "អាឡឺជីស៍"],
        ["a cold", "ផ្ដាសាយ", "អឹ ខូល"],
        ["muscle pain", "ឈឺសាច់ដុំ", "ម៉ាសល ផេន"],
      ],
      duration: [
        ["since yesterday", "តាំងពីម្សិលមិញ", "ស៊ីន យ៉េសធើដេ"],
        ["for two days", "បាន ២ ថ្ងៃហើយ", "ហ្វ័រ ធូ ដេស៍"],
        ["for three days", "បាន ៣ ថ្ងៃហើយ", "ហ្វ័រ ទ្រី ដេស៍"],
        ["since this morning", "តាំងពីព្រឹកមិញ", "ស៊ីន ឌីស ម័រនីង"],
        ["since last night", "តាំងពីយប់មិញ", "ស៊ីន ឡាស ណាយ"],
        ["for a week", "បាន ១ សប្ដាហ៍ហើយ", "ហ្វ័រ អឹ វីក"],
        ["for a few hours", "បានប៉ុន្មានម៉ោងហើយ", "ហ្វ័រ អឹ ហ្វ្យូ អោអឺ"],
      ],
      care: [
        ["pain relief medicine", "ថ្នាំបំបាត់ការឈឺចាប់", "ផេន រីលីហ្វ មេឌីស៊ីន"],
        ["cold medicine", "ថ្នាំផ្ដាសាយ", "ខូល មេឌីស៊ីន"],
        ["cough syrup", "ថ្នាំទឹកបំបាត់ក្អក", "ខហ្វ ស៊ីរ៉ាប់"],
        ["vitamins", "វីតាមីន", "វ៉ាយតាមីន"],
        ["a medical check-up", "ការពិនិត្យសុខភាព", "អឹ មេឌីខល ឆែកអាប់"],
        ["a prescription", "វេជ្ជបញ្ជា", "អឹ ព្រីស្គ្រីបសិន"],
        ["some rest", "ការសម្រាក", "សាំ រេស"],
        ["throat lozenges", "ស្ករគ្រាប់បំបាត់ឈឺក", "ត្រូត ឡូសិនជីស"],
      ],
    },
    templates: [
      {
        en: "Doctor, I have had {symptom} {duration}.",
        km: "លោកគ្រូពេទ្យ ខ្ញុំមានអាការៈ{symptom}{duration}។",
        pr: "ដកធើ អាយ ហែវ ហែដ {symptom} {duration}។",
      },
      {
        en: "I'm not feeling well — I have {symptom} {duration}.",
        km: "ខ្ញុំមិនសូវស្រួលខ្លួនទេ — ខ្ញុំ{symptom}{duration}។",
        pr: "អែម ណត ហ្វីលីង វែល — អាយ ហែវ {symptom} {duration}។",
      },
      {
        en: "Do you have {care} for {symptom}?",
        km: "តើអ្នកមាន{care}សម្រាប់អាការៈ{symptom}ទេ?",
        pr: "ឌូ យូ ហែវ {care} ហ្វ័រ {symptom}?",
      },
      {
        en: "Should I take {care} after meals for {symptom}?",
        km: "តើខ្ញុំគួរប្រើ{care}ក្រោយពេលបាយសម្រាប់{symptom}ទេ?",
        pr: "ស៊ូដ អាយ ថេក {care} អាហ្វធើ មីល ហ្វ័រ {symptom}?",
      },
      {
        en: "How many times a day should I use {care}?",
        km: "តើខ្ញុំគួរប្រើ{care}មួយថ្ងៃប៉ុន្មានដង?",
        pr: "ហាវ មែននី ថាម អឹ ដេ ស៊ូដ អាយ យូស {care}?",
      },
      {
        en: "I've had {symptom} {duration}. Do I need {care}?",
        km: "ខ្ញុំ{symptom}{duration}។ តើខ្ញុំត្រូវការ{care}ទេ?",
        pr: "អាយវ៍ ហែដ {symptom} {duration}។ ឌូ អាយ នីត {care}?",
      },
      {
        en: "Pharmacist, can you recommend {care} for {symptom}?",
        km: "ឱសថការី តើអាចណែនាំ{care}សម្រាប់{symptom}បានទេ?",
        pr: "ហ្វាម៉ាស៊ីស ខែន យូ រេខំមែន {care} ហ្វ័រ {symptom}?",
      },
      {
        en: "Thank you, doctor. I will take {care} and rest well.",
        km: "អរគុណលោកគ្រូពេទ្យ។ ខ្ញុំនឹងប្រើ{care} និងសម្រាកឱ្យបានច្រើន។",
        pr: "ថេងឃ្យូ ដកធើ។ អាយ វីល ថេក {care} អ៊ែន រេស វែល។",
      },
    ],
  },

  book_phone: {
    slots: {
      day: [
        ["Monday", "ថ្ងៃចន្ទ", "ម៉ាន់ដេ"],
        ["Tuesday", "ថ្ងៃអង្គារ", "ធូសដេ"],
        ["Wednesday", "ថ្ងៃពុធ", "វេនស៍ដេ"],
        ["Thursday", "ថ្ងៃព្រហស្បតិ៍", "ធើសដេ"],
        ["Friday", "ថ្ងៃសុក្រ", "ហ្វ្រាយដេ"],
        ["Saturday", "ថ្ងៃសៅរ៍", "សាធើដេ"],
        ["tomorrow", "ថ្ងៃស្អែក", "ធូម៉រ៉ូ"],
        ["next week", "សប្ដាហ៍ក្រោយ", "ណិច វីក"],
      ],
      slot: [
        ["9:00 AM", "ម៉ោង ៩ ព្រឹក", "ណាញ អេអឹម"],
        ["10:00 AM", "ម៉ោង ១០ ព្រឹក", "ថែន អេអឹម"],
        ["11:00 AM", "ម៉ោង ១១ ព្រឹក", "អ៊ីឡេវិន អេអឹម"],
        ["2:00 PM", "ម៉ោង ២ រសៀល", "ធូ ភីអឹម"],
        ["3:30 PM", "ម៉ោង ៣:៣០ រសៀល", "ទ្រី ធឺធី ភីអឹម"],
        ["4:00 PM", "ម៉ោង ៤ រសៀល", "ហ្វ័រ ភីអឹម"],
        ["the morning", "ពេលព្រឹក", "ដឹ ម័រនីង"],
        ["the afternoon", "ពេលរសៀល", "ដឹ អាហ្វធើនូន"],
      ],
      reason: [
        ["a dental check-up", "ពិនិត្យធ្មេញ", "អឹ ដែនថល ឆែកអាប់"],
        ["a doctor's visit", "ជួបគ្រូពេទ្យ", "អឹ ដកធើ វីស៊ីត"],
        ["a haircut", "កាត់សក់", "អឹ ហ៊ែរខាត់"],
        ["a business meeting", "ប្រជុំធុរកិច្ច", "អឹ ប៊ីស៊ីនីស មីតធីង"],
        ["a quick call", "ជជែកតាមទូរស័ព្ទខ្លី", "អឹ ឃ្វីក ខល"],
        ["a consultation", "ពិគ្រោះយោបល់", "អឹ ខនសាល់ថេសិន"],
        ["picking up my order", "យកអីវ៉ាន់ដែលកុម្ម៉ង់", "ភីកឃីង អាប់ ម៉ាយ អ័រឌើ"],
        ["a service appointment", "ណាត់ជួបសេវាកម្ម", "អឹ សើវីស អឺផញ់ម៉ិន"],
      ],
    },
    templates: [
      {
        en: "Hello, I'd like to book {reason} on {day} at {slot}.",
        km: "អាឡូ ខ្ញុំចង់កក់ណាត់{reason}នៅ{day} {slot}។",
        pr: "ហេឡូ អាយដ៍ ឡៃក៍ ធូ ប៊ុក {reason} អន {day} អ៊ែត {slot}។",
      },
      {
        en: "Do you have any openings for {reason} on {day}?",
        km: "តើអ្នកមានម៉ោងទំនេរសម្រាប់{reason}នៅ{day}ទេ?",
        pr: "ឌូ យូ ហែវ អេនី អូភីនីង ហ្វ័រ {reason} អន {day}?",
      },
      {
        en: "Could we reschedule {reason} to {day} at {slot}?",
        km: "តើយើងអាចលើកការណាត់{reason}ទៅ{day} {slot}បានទេ?",
        pr: "ឃូដ វី រីស្គេជូល {reason} ធូ {day} អ៊ែត {slot}?",
      },
      {
        en: "{day} at {slot} works great for me!",
        km: "{day} {slot}ល្អណាស់សម្រាប់ខ្ញុំ!",
        pr: "{day} អ៊ែត {slot} វើក ហ្គ្រេត ហ្វ័រ មី!",
      },
      {
        en: "Sorry, I'm busy on {day}. Can we do {slot} instead?",
        km: "សុំទោស {day}ខ្ញុំរវល់។ តើដូរទៅ{slot}វិញបានទេ?",
        pr: "សរី អែម ប៊ីស៊ី អន {day}។ ខែន វី ឌូ {slot} អ៊ីនស្តេត?",
      },
      {
        en: "I'm calling to confirm my {reason} on {day} at {slot}.",
        km: "ខ្ញុំខលមកដើម្បីបញ្ជាក់ការណាត់{reason}នៅ{day} {slot}។",
        pr: "អែម ខលលីង ធូ ខនហ្វឺម ម៉ាយ {reason} អន {day} អ៊ែត {slot}។",
      },
      {
        en: "Could you please call me back on {day} around {slot}?",
        km: "តើអ្នកអាចខលត្រឡប់មកខ្ញុំវិញនៅ{day}ប្រហែល{slot}បានទេ?",
        pr: "ឃូដ យូ ភ្លីស ខល មី ប៊ែក អន {day} អឺរោន {slot}?",
      },
      {
        en: "Sorry, I couldn't hear clearly. Did you say {day} at {slot}?",
        km: "សុំទោស ខ្ញុំស្ដាប់មិនសូវច្បាស់។ តើអ្នកថា{day} {slot}មែនទេ?",
        pr: "សរី អាយ ឃូដឌិន ហៀរ ឃ្លៀរលី។ ឌីដ យូ សេ {day} អ៊ែត {slot}?",
      },
    ],
  },

  book_bank: {
    slots: {
      service: [
        ["open a savings account", "បើកគណនីសន្សំ", "អូភិន អឹ សេវីង អឺខោន"],
        ["transfer money", "ផ្ទេរប្រាក់", "ត្រេនស្វើ ម៉ាន់នី"],
        ["exchange dollars to riel", "ប្ដូរដុល្លារទៅប្រាក់រៀល", "អ៊ិចឆេង ដុល្លារ ធូ រៀល"],
        ["deposit cash", "ដាក់សាច់ប្រាក់", "ឌីផស៊ីត ខែស"],
        ["withdraw cash", "ដកសាច់ប្រាក់", "វីដដ្រ ខែស"],
        ["activate mobile banking", "បើកប្រើ Mobile Banking", "អ៊ែកធីវេត ម៉ូបាល បែងឃីង"],
        ["apply for a debit card", "ស្នើសុំកាតធនាគារ", "អឺផ្លាយ ហ្វ័រ អឹ ដេប៊ីត ខាត"],
        ["check my account balance", "ពិនិត្យសមតុល្យគណនី", "ឆែក ម៉ាយ អឺខោន បាឡាន"],
        ["reset my PIN code", "ប្ដូរលេខសម្ងាត់ PIN", "រីសេត ម៉ាយ ភីន កូដ"],
        ["print a bank statement", "ព្រីនរបាយការណ៍ធនាគារ", "ព្រីន អឹ បែង ស្តេតម៉ិន"],
      ],
      amount: [
        ["fifty dollars", "៥០ ដុល្លារ", "ហ្វីហ្វធី ដុល្លារ"],
        ["one hundred dollars", "១០០ ដុល្លារ", "វ៉ាន់ ហាន់ឌ្រិត ដុល្លារ"],
        ["two hundred dollars", "២០០ ដុល្លារ", "ធូ ហាន់ឌ្រិត ដុល្លារ"],
        ["five hundred dollars", "៥០០ ដុល្លារ", "ហ្វាយ ហាន់ឌ្រិត ដុល្លារ"],
        ["one thousand dollars", "១,០០០ ដុល្លារ", "វ៉ាន់ ថាវសិន ដុល្លារ"],
        ["twenty dollars", "២០ ដុល្លារ", "ធ្វែនធី ដុល្លារ"],
        ["my monthly savings", "ប្រាក់សន្សំប្រចាំខែខ្ញុំ", "ម៉ាយ ម៉ាន់ធ្លី សេវីង"],
      ],
      detail: [
        ["with my ID card", "ជាមួយអត្តសញ្ញាណប័ណ្ណខ្ញុំ", "វីដ ម៉ាយ អាយឌី ខាត"],
        ["with my passport", "ជាមួយលិខិតឆ្លងដែនខ្ញុំ", "វីដ ម៉ាយ ផាស្ព័ត"],
        ["via QR code", "តាមរយៈ QR កូដ", "វ៉ាយអា ឃ្យូអា កូដ"],
        ["today", "ថ្ងៃនេះ", "ធូដេ"],
        ["without a fee", "ដោយគ្មានថ្លៃសេវា", "វីដអោត អឹ ហ្វី"],
        ["right now", "ឥឡូវនេះ", "រ៉ាយ ណាវ"],
        ["at this counter", "នៅបញ្ជរនេះ", "អ៊ែត ឌីស ខោនធើ"],
        ["on my phone", "លើទូរស័ព្ទខ្ញុំ", "អន ម៉ាយ ហ្វូន"],
      ],
    },
    templates: [
      {
        en: "Good morning, I would like to {service} {detail}.",
        km: "អរុណសួស្តី ខ្ញុំចង់{service}{detail}។",
        pr: "ហ្គូដ ម័រនីង អាយ វូដ ឡៃក៍ ធូ {service} {detail}។",
      },
      {
        en: "Can I {service} for {amount} {detail}?",
        km: "តើខ្ញុំអាច{service}ចំនួន{amount}{detail}បានទេ?",
        pr: "ខែន អាយ {service} ហ្វ័រ {amount} {detail}?",
      },
      {
        en: "Is there any fee to {service} {detail}?",
        km: "តើមានថ្លៃសេវាទេសម្រាប់ការ{service}{detail}?",
        pr: "អ៊ីស ដែរ អេនី ហ្វី ធូ {service} {detail}?",
      },
      {
        en: "How long does it take to {service} {detail}?",
        km: "តើការ{service}{detail}ត្រូវប្រើពេលប៉ុន្មាន?",
        pr: "ហាវ ឡង ដាស អ៊ីត ថេក ធូ {service} {detail}?",
      },
      {
        en: "Please help me {service} of {amount} {detail}.",
        km: "សូមជួយខ្ញុំ{service}ចំនួន{amount}{detail}ផង។",
        pr: "ភ្លីស ហែលភ៍ មី {service} អហ្វ {amount} {detail}។",
      },
      {
        en: "What is today's exchange rate for {amount}?",
        km: "តើថ្ងៃនេះអត្រាប្ដូរប្រាក់សម្រាប់{amount}គឺប៉ុន្មាន?",
        pr: "វ៉ាត់ អ៊ីស ធូដេ អ៊ិចឆេង រ៉េត ហ្វ័រ {amount}?",
      },
      {
        en: "I'd like to deposit {amount} and {service} {detail}.",
        km: "ខ្ញុំចង់ដាក់ប្រាក់{amount} និង{service}{detail}។",
        pr: "អាយដ៍ ឡៃក៍ ធូ ឌីផស៊ីត {amount} អ៊ែន {service} {detail}។",
      },
      {
        en: "Thank you! Can I get a receipt for {amount} {detail}?",
        km: "អរគុណ! តើខ្ញុំសុំបង្កាន់ដៃសម្រាប់{amount}{detail}បានទេ?",
        pr: "ថេងឃ្យូ! ខែន អាយ ហ្គេត អឹ រីស៊ីត ហ្វ័រ {amount} {detail}?",
      },
    ],
  },

  book_office: {
    slots: {
      task: [
        ["the weekly report", "របាយការណ៍ប្រចាំសប្ដាហ៍", "ដឹ វីគលី រីផត"],
        ["the client presentation", "បទបង្ហាញអតិថិជន", "ដឹ ខ្លាយអិន ព្រីសិនថេសិន"],
        ["the project plan", "ផែនការគម្រោង", "ដឹ ប្រូជែក ផ្លែន"],
        ["the sales summary", "សេចក្ដីសង្ខេបការលក់", "ដឹ សេល សាំម៉ារី"],
        ["the design slides", "ស្លាយរចនា", "ដឹ ឌីហ្សាញ ស្លាយ"],
        ["the budget sheet", "តារាងថវិកា", "ដឹ បាត់ជីត ស៊ីត"],
        ["the customer feedback", "មតិយោបល់អតិថិជន", "ដឹ ខាស្តូមឺ ហ្វីតប៊ែក"],
        ["the meeting notes", "កំណត់ហេតុប្រជុំ", "ដឹ មីតធីង ណូត"],
        ["the marketing schedule", "កាលវិភាគទីផ្សារ", "ដឹ ម៉ាឃីតធីង ស្គេជូល"],
        ["the updated file", "ឯកសារដែលបានអាប់ដេត", "ដឹ អាប់ដេតធីត ហ្វាល"],
      ],
      when: [
        ["by Friday", "ឱ្យទាន់ថ្ងៃសុក្រ", "បាយ ហ្វ្រាយដេ"],
        ["before lunch", "មុនពេលបាយថ្ងៃត្រង់", "ប៊ីហ្វ័រ ឡាន់ឆ៍"],
        ["this afternoon", "រសៀលនេះ", "ឌីស អាហ្វធើនូន"],
        ["by 5 PM today", "មុនម៉ោង ៥ ល្ងាចថ្ងៃនេះ", "បាយ ហ្វាយ ភីអឹម ធូដេ"],
        ["tomorrow morning", "ព្រឹកស្អែក", "ធូម៉រ៉ូ ម័រនីង"],
        ["next Monday", "ថ្ងៃចន្ទក្រោយ", "ណិច ម៉ាន់ដេ"],
        ["right after the meeting", "ភ្លាមៗក្រោយចប់ប្រជុំ", "រ៉ាយ អាហ្វធើ ដឹ មីតធីង"],
        ["as soon as possible", "ឱ្យបានឆាប់តាមដែលអាចធ្វើបាន", "អែស ស៊ូន អែស ផសស៊ីប៊ល"],
      ],
      who: [
        ["the team", "ក្រុមការងារ", "ដឹ ធីម"],
        ["our manager", "អ្នកគ្រប់គ្រងយើង", "អៅអ័រ ម៉ានេជឺ"],
        ["the client", "អតិថិជន", "ដឹ ខ្លាយអិន"],
        ["the design team", "ក្រុមរចនា", "ដឹ ឌីហ្សាញ ធីម"],
        ["the sales team", "ក្រុមលក់", "ដឹ សេល ធីម"],
        ["everyone", "អ្នកទាំងអស់គ្នា", "អេវរីវ៉ាន់"],
      ],
    },
    templates: [
      {
        en: "I finished {task} and shared it with {who}.",
        km: "ខ្ញុំបានបញ្ចប់{task} និងផ្ញើទៅឱ្យ{who}រួចហើយ។",
        pr: "អាយ ហ្វីនីស {task} អ៊ែន ស៊ែរ អ៊ីត វីដ {who}។",
      },
      {
        en: "We are on track to finish {task} {when}.",
        km: "យើងដើរតាមផែនការដើម្បីបញ្ចប់{task}{when}។",
        pr: "វី អា អន ត្រែក ធូ ហ្វីនីស {task} {when}។",
      },
      {
        en: "Could {who} please review {task} {when}?",
        km: "តើ{who}អាចជួយពិនិត្យ{task}{when}បានទេ?",
        pr: "ឃូដ {who} ភ្លីស រីវ្យូ {task} {when}?",
      },
      {
        en: "Let's sync up with {who} about {task} {when}.",
        km: "តោះជជែកជាមួយ{who}អំពី{task}{when}។",
        pr: "ឡែតស៍ ស៊ីង អាប់ វីដ {who} អឺបៅ {task} {when}។",
      },
      {
        en: "I'll send {task} to {who} {when}.",
        km: "ខ្ញុំនឹងផ្ញើ{task}ទៅឱ្យ{who}{when}។",
        pr: "អាយល៍ សេន {task} ធូ {who} {when}។",
      },
      {
        en: "Thanks to {who} for helping with {task}!",
        km: "អរគុណដល់{who}ដែលបានជួយលើ{task}!",
        pr: "ថេងស៍ ធូ {who} ហ្វ័រ ហែលភីង វីដ {task}!",
      },
      {
        en: "Do we need any changes to {task} before sending it to {who}?",
        km: "តើយើងត្រូវកែសម្រួល{task}មុនផ្ញើទៅ{who}ទេ?",
        pr: "ឌូ វី នីត អេនី ឆេង ធូ {task} ប៊ីហ្វ័រ សេនឌីង អ៊ីត ធូ {who}?",
      },
      {
        en: "Great work on {task}! Let's present it to {who} {when}.",
        km: "ធ្វើបានល្អណាស់លើ{task}! តោះបង្ហាញទៅ{who}{when}។",
        pr: "ហ្គ្រេត វើក អន {task}! ឡែតស៍ ព្រីសិន អ៊ីត ធូ {who} {when}។",
      },
    ],
  },

  book_interview: {
    slots: {
      field: [
        ["customer service", "សេវាអតិថិជន", "ខាស្តូមឺ សើវីស"],
        ["sales and marketing", "ការលក់ និងទីផ្សារ", "សេល អ៊ែន ម៉ាឃីតធីង"],
        ["software development", "ការអភិវឌ្ឍន៍កម្មវិធី", "សហ្វវែរ ឌីវែលឡប់ម៉ិន"],
        ["accounting and finance", "គណនេយ្យ និងហិរញ្ញវត្ថុ", "អឺខោនធីង អ៊ែន ហ្វាយណាន"],
        ["project management", "ការគ្រប់គ្រងគម្រោង", "ប្រូជែក ម៉ានេជម៉ិន"],
        ["teaching and training", "ការបង្រៀន និងបណ្ដុះបណ្ដាល", "ធីឈីង អ៊ែន ត្រេននីង"],
        ["hospitality", "ផ្នែកបដិសណ្ឋារកិច្ច", "ហសភីថាលីធី"],
        ["graphic design", "ការរចនាក្រាហ្វិក", "ក្រាហ្វីក ឌីហ្សាញ"],
        ["office administration", "រដ្ឋបាលការិយាល័យ", "អហ្វហ្វីស អ៊ែដមីនីស្ត្រេសិន"],
        ["human resources", "ធនធានមនុស្ស", "ហ្យូម៉ាន់ រីស័រស៍"],
      ],
      strength: [
        ["a fast learner", "អ្នកឆាប់ចាប់បាន", "អឹ ហ្វាស ឡឺនឺ"],
        ["a strong team player", "អ្នកសហការក្រុមបានល្អ", "អឹ ស្ត្រង ធីម ផ្លេយឺ"],
        ["detail-oriented", "ម៉ត់ចត់លើព័ត៌មានលម្អិត", "ឌីថេល អ័ររៀនធីត"],
        ["good at problem solving", "ពូកែដោះស្រាយបញ្ហា", "ហ្គូដ អ៊ែត ប្រប់ប្លឹម សលវីង"],
        ["reliable and punctual", "គួរឱ្យទុកចិត្ត និងគោរពពេលវេលា", "រីឡាយអឺប៊ល អ៊ែន ផាំងឈូអល"],
        ["passionate about growth", "ស្រឡាញ់ការរីកចម្រើន", "ផាសិនណេត អឺបៅ ហ្គ្រូត"],
        ["calm under pressure", "ស្ងប់អារម្មណ៍ពេលមានសម្ពាធ", "ខាម អាន់ឌឺ ប្រេសសឺ"],
        ["a clear communicator", "អ្នកទំនាក់ទំនងបានច្បាស់លាស់", "អឹ ឃ្លៀរ ខំម្ញូនីខេធឺ"],
      ],
      years: [
        ["one year", "១ ឆ្នាំ", "វ៉ាន់ យៀរ"],
        ["two years", "២ ឆ្នាំ", "ធូ យៀរ"],
        ["three years", "៣ ឆ្នាំ", "ទ្រី យៀរ"],
        ["four years", "៤ ឆ្នាំ", "ហ្វ័រ យៀរ"],
        ["five years", "៥ ឆ្នាំ", "ហ្វាយ យៀរ"],
        ["several years", "ច្រើនឆ្នាំ", "សេវើរ៉ល យៀរ"],
      ],
    },
    templates: [
      {
        en: "I have {years} of experience in {field}, and I am {strength}.",
        km: "ខ្ញុំមានបទពិសោធន៍{years}ផ្នែក{field} ហើយខ្ញុំជា{strength}។",
        pr: "អាយ ហែវ {years} អហ្វ អ៊ិចស្ពៀរៀន អ៊ីន {field} អ៊ែន អាយ អ៊ែម {strength}។",
      },
      {
        en: "My greatest strength in {field} is that I'm {strength}.",
        km: "ចំណុចខ្លាំងបំផុតរបស់ខ្ញុំក្នុងផ្នែក{field}គឺខ្ញុំជា{strength}។",
        pr: "ម៉ាយ ហ្គ្រេតធីស ស្ត្រេង អ៊ីន {field} អ៊ីស ដែត អែម {strength}។",
      },
      {
        en: "Thank you for having me! I'm excited to bring {years} of {field} skills here.",
        km: "អរគុណដែលបានអញ្ជើញខ្ញុំ! ខ្ញុំរំភើបនឹងនាំយកជំនាញ{field} {years}មកទីនេះ។",
        pr: "ថេងឃ្យូ ហ្វ័រ ហែវីង មី! អែម អ៊ិចសាយធីត ធូ ប្រ៊ីង {years} អហ្វ {field} ស្គីល ហៀរ។",
      },
      {
        en: "In my previous role in {field}, being {strength} helped our team succeed.",
        km: "ក្នុងតួនាទីមុនផ្នែក{field} ភាពជា{strength}បានជួយឱ្យក្រុមជោគជ័យ។",
        pr: "អ៊ីន ម៉ាយ ព្រីវៀស រ៉ូល អ៊ីន {field} ប៊ីអ៊ីង {strength} ហែលភ៍ អៅអ័រ ធីម សាក់ស៊ីត។",
      },
      {
        en: "I want to grow my career in {field} because I'm {strength}.",
        km: "ខ្ញុំចង់អភិវឌ្ឍអាជីពផ្នែក{field} ព្រោះខ្ញុំជា{strength}។",
        pr: "អាយ វ៉ន់ ធូ ហ្គ្រូ ម៉ាយ ខារៀ អ៊ីន {field} ប៊ីខស អែម {strength}។",
      },
      {
        en: "After {years} in {field}, I'm ready to take on bigger responsibilities.",
        km: "បន្ទាប់ពី{years}ក្នុងផ្នែក{field} ខ្ញុំរួចរាល់ទទួលទំនួលខុសត្រូវធំជាងមុន។",
        pr: "អាហ្វធើ {years} អ៊ីន {field} អែម រេឌី ធូ ថេក អន ប៊ីកហ្គឺ រីស្ពនស៊ីប៊ីលីធី។",
      },
      {
        en: "Could you tell me more about the {field} team's goals?",
        km: "តើអ្នកអាចប្រាប់បន្ថែមអំពីគោលដៅរបស់ក្រុម{field}បានទេ?",
        pr: "ឃូដ យូ ថែល មី ម័រ អឺបៅ ដឹ {field} ធីម ហ្គោល?",
      },
      {
        en: "I'm confident my {years} in {field} and being {strength} make me a great fit.",
        km: "ខ្ញុំជឿជាក់ថាបទពិសោធន៍{years}ផ្នែក{field} និងភាពជា{strength}ធ្វើឱ្យខ្ញុំសមស្រប។",
        pr: "អែម ខនហ្វីដែន ម៉ាយ {years} អ៊ីន {field} អ៊ែន ប៊ីអ៊ីង {strength} មេក មី អឹ ហ្គ្រេត ហ្វីត។",
      },
    ],
  },
};

// Map book_daily (or reuse greetings/rich daily life if needed) — our 12th book is book_greetings..book_interview.
// Note: all 12 book IDs in LESSON_BOOKS are:
// book_greetings, book_coffee, book_restaurant, book_shopping, book_directions, book_hotel,
// book_airport, book_doctor, book_phone, book_bank, book_office, book_interview.

const CACHE = new Map();

function buildPhrasesForBook(bookId) {
  if (CACHE.has(bookId)) return CACHE.get(bookId);
  const bp = TOPIC_BLUEPRINTS[bookId];
  if (!bp) return [];

  const list = [];
  const seen = new Set();
  const slotKeys = Object.keys(bp.slots);

  for (const tpl of bp.templates) {
    // Identify only the slots referenced in this template so we never produce duplicates
    const usedKeys = slotKeys.filter((k) => tpl.en.includes(`{${k}}`));
    const combos = usedKeys.reduce(
      (acc, key) => {
        const next = [];
        for (const item of acc) {
          for (const val of bp.slots[key]) {
            next.push({ ...item, [key]: val });
          }
        }
        return next;
      },
      [{}]
    );

    for (const combo of combos) {
      let en = tpl.en;
      let km = tpl.km;
      let pr = tpl.pr;
      for (const key of usedKeys) {
        const [vEn, vKm, vPr] = combo[key];
        en = en.replaceAll(`{${key}}`, vEn);
        km = km.replaceAll(`{${key}}`, vKm);
        pr = pr.replaceAll(`{${key}}`, vPr);
      }
      // Capitalize first letter of English sentence cleanly
      en = en.charAt(0).toUpperCase() + en.slice(1);
      if (seen.has(en)) continue;
      seen.add(en);
      const index = list.length + 1;
      list.push({
        id: `pb_${bookId}_${String(index).padStart(4, "0")}`,
        index,
        english: en,
        khmer: km,
        pronunciationHint: pr,
      });
    }
  }

  CACHE.set(bookId, list);
  return list;
}

export function getBookPhraseCount(bookId) {
  return buildPhrasesForBook(bookId).length;
}

export function getTotalPhraseBankCount() {
  return Object.keys(TOPIC_BLUEPRINTS).reduce((sum, id) => sum + getBookPhraseCount(id), 0);
}

export function getBookPhrasesPage(bookId, { page = 1, limit = 20, q = "", random = false } = {}) {
  const all = buildPhrasesForBook(bookId);
  const cleanQ = String(q || "").trim().toLowerCase();
  const safeLimit = Math.min(50, Math.max(5, Number(limit) || 20));

  let filtered = all;
  if (cleanQ) {
    filtered = all.filter(
      (p) =>
        p.english.toLowerCase().includes(cleanQ) ||
        p.khmer.toLowerCase().includes(cleanQ) ||
        p.pronunciationHint.toLowerCase().includes(cleanQ)
    );
  }

  const total = filtered.length;
  const totalPages = Math.max(1, Math.ceil(total / safeLimit));

  if (random && total > 0) {
    const picked = [];
    const used = new Set();
    const count = Math.min(safeLimit, total);
    while (picked.length < count) {
      const idx = Math.floor(Math.random() * total);
      if (!used.has(idx)) {
        used.add(idx);
        picked.push(filtered[idx]);
      }
    }
    return {
      bookId,
      totalInBook: all.length,
      totalMatched: total,
      page: 1,
      totalPages,
      limit: safeLimit,
      phrases: picked,
    };
  }

  const safePage = Math.min(totalPages, Math.max(1, Number(page) || 1));
  const start = (safePage - 1) * safeLimit;
  return {
    bookId,
    totalInBook: all.length,
    totalMatched: total,
    page: safePage,
    totalPages,
    limit: safeLimit,
    phrases: filtered.slice(start, start + safeLimit),
  };
}
