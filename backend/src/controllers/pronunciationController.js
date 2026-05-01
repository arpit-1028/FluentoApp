const User = require('../models/User');

const savePronunciationScore = async (req, res) => {
  try {
    // Pehle dekho kya aa raha hai request mein
    console.log('📥 Pronunciation save request:', req.body);
    console.log('👤 User from token:', req.user?._id, req.user?.email);

    const { word, level, accuracyScore, fluencyScore, completenessScore } = req.body;

    // Validation — koi field missing toh clearly batao
    if (!word) return res.status(400).json({ success: false, message: 'word is required' });
    if (!level) return res.status(400).json({ success: false, message: 'level is required' });
    if (accuracyScore === undefined || accuracyScore === null) {
      return res.status(400).json({ success: false, message: 'accuracyScore is required' });
    }

    // Safe defaults — agar fluency/completeness na aaye
    const safeAccuracy     = Number(accuracyScore)     || 0;
    const safeFluency      = Number(fluencyScore)      || 0;
    const safeCompleteness = Number(completenessScore) || 0;

    console.log('📊 Scores:', { safeAccuracy, safeFluency, safeCompleteness });

    // Overall score
    const overallScore = Math.round(
      (safeAccuracy * 0.6) +
      (safeFluency  * 0.2) +
      (safeCompleteness * 0.2)
    );

    // XP calculation
    const xpMultiplier = { easy: 15, medium: 25, hard: 40 };
    const baseXP = xpMultiplier[level] || 15;
    const xpEarned = overallScore >= 80 ? baseXP
                   : overallScore >= 50 ? Math.round(baseXP * 0.5)
                   : 0;

    console.log('💰 XP to award:', xpEarned, '| Overall:', overallScore);

    // User update — req.user auth middleware se aata hai
    if (!req.user || !req.user._id) {
      console.error('❌ req.user missing — auth middleware issue');
      return res.status(401).json({ success: false, message: 'User not authenticated' });
    }

    const updatedUser = await User.findByIdAndUpdate(
      req.user._id,
      { $inc: { totalXP: xpEarned } },
      { new: true }
    );

    if (!updatedUser) {
      console.error('❌ User not found in DB:', req.user._id);
      return res.status(404).json({ success: false, message: 'User not found' });
    }

    console.log('✅ Score saved! User XP now:', updatedUser.totalXP);

    return res.status(200).json({
      success: true,
      data: {
        overallScore,
        accuracyScore:     safeAccuracy,
        fluencyScore:      safeFluency,
        completenessScore: safeCompleteness,
        xpEarned,
        totalXP: updatedUser.totalXP
      }
    });

  } catch (error) {
    // Full error print karo — isse pata chalega kya crash hua
    console.error('💥 Pronunciation controller crash:', error.message);
    console.error('Stack:', error.stack);
    return res.status(500).json({ success: false, message: 'Server error: ' + error.message });
  }
};

module.exports = { savePronunciationScore };