const express  = require('express');
const router   = express.Router();
const { saveScore } = require('../controllers/scoreController');
const { protect }   = require('../middleware/auth');

router.post('/save', protect, saveScore);

module.exports = router;