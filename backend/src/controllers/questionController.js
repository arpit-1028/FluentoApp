const Question = require('../models/Question');

// ── GET /api/questions?level=easy ─────────────────────────
// Level ke hisaab se questions fetch karo
// Shuffle karo taaki har baar alag order mile
const getQuestions = async (req, res) => {
  try {
    const { level = 'easy', limit = 10 } = req.query;

    // Valid level check
    if (!['easy', 'medium', 'hard'].includes(level)) {
      return res.status(400).json({
        success: false,
        message: 'Level must be easy, medium, or hard',
      });
    }

    // DB se questions lo aur randomly shuffle karo
    const questions = await Question.aggregate([
      { $match: { level } },          // sirf is level ke questions
      { $sample: { size: Number(limit) } }, // random pick karo
    ]);

    // Har question ke liye options shuffle karo
    // (correct answer hamesha same position pe na ho)
    const formatted = questions.map((q) => {
      const options = [...q.wrongOptions, q.english];
      const shuffled = options.sort(() => Math.random() - 0.5);

      return {
        id:           q._id,
        hindi:        q.hindi,
        options:      shuffled,       // 4 options — ek correct, teen wrong
        correctAnswer: q.english,    // frontend scoring ke liye
        category:     q.category,
        level:        q.level,
      };
    });

    return res.status(200).json({
      success: true,
      data:    { questions: formatted, total: formatted.length },
    });

  } catch (error) {
    console.error('getQuestions error:', error);
    return res.status(500).json({ success: false, message: 'Server error' });
  }
};

module.exports = { getQuestions };