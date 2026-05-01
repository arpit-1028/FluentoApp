const User = require('../models/User');

// ── POST /api/score/save ──────────────────────────────────
// Quiz khatam hone pe score save karo aur XP do
const saveScore = async (req, res) => {
  try {
    const { correct, total, level } = req.body;
    // req.user — auth middleware ne set kiya hai

    if (correct === undefined || !total || !level) {
      return res.status(400).json({
        success: false,
        message: 'correct, total and level are required',
      });
    }

    // XP calculation — level ke hisaab se multiply hota hai
    const xpMultiplier = { easy: 10, medium: 20, hard: 30 };
    const xpEarned = correct * (xpMultiplier[level] || 10);

    // User ka totalXP update karo
    const user = await User.findByIdAndUpdate(
      req.user._id,
      { $inc: { totalXP: xpEarned } }, // increment karo existing XP mein
      { new: true }                      // updated user return karo
    );

    return res.status(200).json({
      success: true,
      message: 'Score saved',
      data: {
        xpEarned,
        totalXP:    user.totalXP,
        correct,
        total,
        percentage: Math.round((correct / total) * 100),
      },
    });

  } catch (error) {
    console.error('saveScore error:', error);
    return res.status(500).json({ success: false, message: 'Server error' });
  }
};

module.exports = { saveScore };