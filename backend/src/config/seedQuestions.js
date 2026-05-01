const mongoose = require('mongoose');
const dotenv   = require('dotenv');
const Question = require('../models/Question');

//dotenv.config({ path: '../../.env' });
require('dotenv').config();

// ── 30 Questions — 10 per level ───────────────────────────
const questions = [

  // ── EASY (single words) ──────────────────────────────
  { hindi: 'कुत्ता',   english: 'Dog',    level: 'easy', category: 'animals',
    wrongOptions: ['Cat', 'Bird', 'Fish'] },
  { hindi: 'बिल्ली',  english: 'Cat',    level: 'easy', category: 'animals',
    wrongOptions: ['Dog', 'Rat', 'Cow'] },
  { hindi: 'सेब',     english: 'Apple',  level: 'easy', category: 'food',
    wrongOptions: ['Mango', 'Banana', 'Grape'] },
  { hindi: 'पानी',    english: 'Water',  level: 'easy', category: 'daily',
    wrongOptions: ['Milk', 'Juice', 'Tea'] },
  { hindi: 'लाल',     english: 'Red',    level: 'easy', category: 'colors',
    wrongOptions: ['Blue', 'Green', 'Yellow'] },
  { hindi: 'नीला',    english: 'Blue',   level: 'easy', category: 'colors',
    wrongOptions: ['Red', 'Pink', 'Black'] },
  { hindi: 'घर',      english: 'House',  level: 'easy', category: 'daily',
    wrongOptions: ['School', 'Shop', 'Road'] },
  { hindi: 'किताब',   english: 'Book',   level: 'easy', category: 'daily',
    wrongOptions: ['Pen', 'Bag', 'Chair'] },
  { hindi: 'दूध',     english: 'Milk',   level: 'easy', category: 'food',
    wrongOptions: ['Water', 'Curd', 'Butter'] },
  { hindi: 'एक',      english: 'One',    level: 'easy', category: 'numbers',
    wrongOptions: ['Two', 'Three', 'Four'] },

  // ── MEDIUM (phrases) ─────────────────────────────────
  { hindi: 'मेरा नाम',       english: 'My name',        level: 'medium', category: 'daily',
    wrongOptions: ['Your name', 'His name', 'Our name'] },
  { hindi: 'अच्छा दिन',     english: 'Good day',       level: 'medium', category: 'daily',
    wrongOptions: ['Bad day', 'Good night', 'Good morning'] },
  { hindi: 'थोड़ा पानी',    english: 'Some water',     level: 'medium', category: 'daily',
    wrongOptions: ['More water', 'No water', 'Cold water'] },
  { hindi: 'मेरा घर',       english: 'My house',       level: 'medium', category: 'daily',
    wrongOptions: ['Your house', 'Big house', 'Old house'] },
  { hindi: 'खाना खाना',    english: 'To eat food',    level: 'medium', category: 'food',
    wrongOptions: ['To cook food', 'To buy food', 'To see food'] },
  { hindi: 'स्कूल जाना',   english: 'Go to school',   level: 'medium', category: 'daily',
    wrongOptions: ['Come to school', 'Leave school', 'Open school'] },
  { hindi: 'बहुत अच्छा',   english: 'Very good',      level: 'medium', category: 'daily',
    wrongOptions: ['Very bad', 'Not good', 'Very nice'] },
  { hindi: 'कितना पैसा',   english: 'How much money', level: 'medium', category: 'daily',
    wrongOptions: ['Some money', 'No money', 'More money'] },
  { hindi: 'मुझे पसंद है', english: 'I like it',      level: 'medium', category: 'daily',
    wrongOptions: ['I hate it', 'I need it', 'I want it'] },
  { hindi: 'कल मिलेंगे',   english: 'See you tomorrow',level: 'medium', category: 'daily',
    wrongOptions: ['See you today', 'See you later', 'Meet me now'] },

  // ── HARD (full sentences) ─────────────────────────────
  { hindi: 'मुझे अंग्रेजी सीखनी है',
    english: 'I want to learn English',
    level: 'hard', category: 'daily',
    wrongOptions: ['I know English well', 'I teach English', 'I forgot English'] },
  { hindi: 'आज मौसम बहुत अच्छा है',
    english: 'The weather is very good today',
    level: 'hard', category: 'daily',
    wrongOptions: ['The weather is bad today', 'It will rain today', 'Today is very hot'] },
  { hindi: 'क्या आप हिंदी बोलते हैं',
    english: 'Do you speak Hindi',
    level: 'hard', category: 'daily',
    wrongOptions: ['Can you write Hindi', 'Do you know Hindi', 'Are you learning Hindi'] },
  { hindi: 'मैं हर रोज व्यायाम करता हूं',
    english: 'I exercise every day',
    level: 'hard', category: 'daily',
    wrongOptions: ['I eat every day', 'I walk every day', 'I sleep every day'] },
  { hindi: 'मुझे बाजार जाना है',
    english: 'I need to go to the market',
    level: 'hard', category: 'daily',
    wrongOptions: ['I came from the market', 'I like the market', 'I work at the market'] },
  { hindi: 'वह बहुत होशियार लड़की है',
    english: 'She is a very clever girl',
    level: 'hard', category: 'daily',
    wrongOptions: ['She is a very tall girl', 'She is a very kind girl', 'She is a very rich girl'] },
  { hindi: 'मैंने खाना बना लिया है',
    english: 'I have cooked the food',
    level: 'hard', category: 'food',
    wrongOptions: ['I will cook the food', 'I ate the food', 'I bought the food'] },
  { hindi: 'कृपया दरवाजा बंद करें',
    english: 'Please close the door',
    level: 'hard', category: 'daily',
    wrongOptions: ['Please open the door', 'Please lock the door', 'Please knock the door'] },
  { hindi: 'मेरे पास समय नहीं है',
    english: 'I do not have time',
    level: 'hard', category: 'daily',
    wrongOptions: ['I have a lot of time', 'I need more time', 'I wasted my time'] },
  { hindi: 'आपसे मिलकर खुशी हुई',
    english: 'Nice to meet you',
    level: 'hard', category: 'daily',
    wrongOptions: ['Good to see you again', 'I missed you a lot', 'How do you do'] },
];

// ── Seed function ─────────────────────────────────────────
const seed = async () => {
  try {
    await mongoose.connect(process.env.MONGO_URI);
    console.log('MongoDB connected');

    // Pehle purane questions delete karo (fresh start)
    await Question.deleteMany({});
    console.log('Old questions cleared');

    // Naye questions insert karo
    await Question.insertMany(questions);
    console.log(`✓ ${questions.length} questions seeded successfully`);

    process.exit(0);
  } catch (err) {
    console.error('Seed failed:', err.message);
    process.exit(1);
  }
};

seed();
console.log("MONGO_URI:", process.env.MONGO_URI);