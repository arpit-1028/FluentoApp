const express = require('express');
const router  = express.Router();
const { savePronunciationScore } = require('../controllers/pronunciationController');
const { protect } = require('../middleware/auth');

router.post('/save', protect, savePronunciationScore);

module.exports = router;