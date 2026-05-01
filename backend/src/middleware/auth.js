const { verifyToken } = require('../config/jwt');
const User = require('../models/User');

const protect = async (req, res, next) => {
  try {
    // Token header se lo
    const authHeader = req.headers.authorization;
    
    if (!authHeader || !authHeader.startsWith('Bearer ')) {
      return res.status(401).json({ 
        success: false, 
        message: 'Not authorized — no token' 
      });
    }

    const token = authHeader.split(' ')[1];
    const decoded = verifyToken(token);

    // User DB se fetch karo (fresh data)
    const user = await User.findById(decoded.id);
    if (!user) {
      return res.status(401).json({ 
        success: false, 
        message: 'User not found' 
      });
    }

    req.user = user; // agle middleware/controller mein available hoga
    next();
    
  } catch (error) {
    return res.status(401).json({ 
      success: false, 
      message: 'Token invalid or expired' 
    });
  }
};

module.exports = { protect };