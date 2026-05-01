const express    = require('express');
const router     = express.Router();
const { getQuestions } = require('../controllers/questionController');
const { protect }      = require('../middleware/auth');

// protect — sirf logged in users questions dekh sakte hain
router.get('/', protect, getQuestions);

module.exports = router;