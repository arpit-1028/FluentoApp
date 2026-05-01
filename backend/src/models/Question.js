const mongoose = require('mongoose');

const questionSchema = new mongoose.Schema(
  {
    // Hindi word/phrase jo user ko dikhayenge
    hindi: {
      type:     String,
      required: true,
      trim:     true,
    },

    // Correct English answer
    english: {
      type:     String,
      required: true,
      trim:     true,
    },

    // Easy = single words, Medium = phrases, Hard = sentences
    level: {
      type:     String,
      enum:     ['easy', 'medium', 'hard'],
      required: true,
    },

    // Topic grouping — future filtering ke liye
    category: {
      type:    String,
      enum:    ['animals', 'food', 'colors', 'numbers', 'daily', 'travel', 'body'],
      default: 'daily',
    },

    // 3 wrong options + 1 correct = 4 MCQ options
    wrongOptions: {
      type:     [String],
      validate: {
        validator: (arr) => arr.length === 3,
        message:   'Exactly 3 wrong options required',
      },
    },
  },
  { timestamps: true }
);

module.exports = mongoose.model('Question', questionSchema);