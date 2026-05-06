const User = require('../models/User');

const savePronunciationScore = async (req, res) => {
  try {
    // 🔍 Debug logs
    console.log('📥 Pronunciation save request:', req.body);
    console.log('👤 User from token:', req.user?._id, req.user?.email);

    const {
      word,
      level,
      accuracyScore,
      fluencyScore,
      completenessScore,
      transcript   // ✅ NEW FIELD
    } = req.body;

    // =============================
    // ✅ VALIDATION
    // =============================
    if (!word) {
      return res.status(400).json({
        success: false,
        message: 'word is required'
      });
    }

    if (!level) {
      return res.status(400).json({
        success: false,
        message: 'level is required'
      });
    }

    if (accuracyScore === undefined || accuracyScore === null) {
      return res.status(400).json({
        success: false,
        message: 'accuracyScore is required'
      });
    }

    // =============================
    // ✅ SAFE CONVERSIONS
    // =============================
    const safeAccuracy     = Number(accuracyScore)     || 0;
    const safeFluency      = Number(fluencyScore)      || 0;
    const safeCompleteness = Number(completenessScore) || 0;

    console.log('📊 Scores:', {
      safeAccuracy,
      safeFluency,
      safeCompleteness
    });

    // =============================
    // ✅ OVERALL SCORE CALCULATION
    // =============================
    const overallScore = Math.round(
      (safeAccuracy * 0.6) +
      (safeFluency  * 0.2) +
      (safeCompleteness * 0.2)
    );

    // =============================
    // ✅ XP CALCULATION
    // =============================
    const xpMultiplier = {
      easy: 15,
      medium: 25,
      hard: 40
    };

    const baseXP = xpMultiplier[level] || 15;

    const xpEarned =
      overallScore >= 80 ? baseXP :
      overallScore >= 50 ? Math.round(baseXP * 0.5) :
      0;

    console.log('💰 XP:', xpEarned, '| Overall:', overallScore);

    // =============================
    // 🔐 AUTH CHECK
    // =============================
    if (!req.user || !req.user._id) {
      console.error('❌ req.user missing — auth middleware issue');
      return res.status(401).json({
        success: false,
        message: 'User not authenticated'
      });
    }

    // =============================
    // 👤 UPDATE USER XP
    // =============================
    const updatedUser = await User.findByIdAndUpdate(
      req.user._id,
      { $inc: { totalXP: xpEarned } },
      { new: true }
    );

    if (!updatedUser) {
      console.error('❌ User not found:', req.user._id);
      return res.status(404).json({
        success: false,
        message: 'User not found'
      });
    }

    console.log('✅ XP updated:', updatedUser.totalXP);

    // =============================
    // 🧠 OPTIONAL FEEDBACK LOGIC
    // =============================
    let feedback = [];

    if (safeAccuracy < 70) {
      feedback.push("Improve pronunciation clarity");
    }

    if (safeFluency < 60) {
      feedback.push("Speak more smoothly and naturally");
    }

    if (!transcript || transcript.trim() === "") {
      feedback.push("We couldn't hear you clearly");
    }

    if (
      transcript &&
      !transcript.toLowerCase().includes(word.toLowerCase())
    ) {
      feedback.push("You may have spoken a different word");
    }

    if (feedback.length === 0) {
      feedback.push("Great job! Keep it up 🎉");
    }

    // =============================
    // ✅ FINAL RESPONSE
    // =============================
    return res.status(200).json({
      success: true,
      data: {
        overallScore,
        accuracyScore:     safeAccuracy,
        fluencyScore:      safeFluency,
        completenessScore: safeCompleteness,
        xpEarned,
        totalXP: updatedUser.totalXP,

        // 🔥 NEW FEATURES
        transcript: transcript || "",
        feedback    // optional but powerful
      }
    });

  } catch (error) {
    console.error('💥 Pronunciation controller crash:', error.message);
    console.error('Stack:', error.stack);

    return res.status(500).json({
      success: false,
      message: 'Server error: ' + error.message
    });
  }
};

module.exports = { savePronunciationScore };