const express           = require('express');
const mongoose = require("mongoose");
const cors              = require('cors');
const dotenv            = require('dotenv');
const connectDB         = require('./src/config/db');
const dns = require('dns');
dns.setServers(["1.1.1.1", "8.8.8.8"]);

dotenv.config();
connectDB();

const app = express();

// ─── MIDDLEWARE — routes se PEHLE hona zaroori hai ────────
// express.json() body parse karta hai
// Agar yeh routes ke baad aaye toh req.body = undefined
app.use(cors());
app.use(express.json());              // ← yeh line sabse pehle
app.use(express.urlencoded({ extended: true })); // extra safety

// ─── ROUTES — middleware ke BAAD ──────────────────────────
const authRoutes          = require('./src/routes/authRoutes');
const questionRoutes      = require('./src/routes/questionRoutes');
const scoreRoutes         = require('./src/routes/scoreRoutes');
const pronunciationRoutes = require('./src/routes/pronunciationRoutes');

app.use('/api/auth',          authRoutes);
app.use('/api/questions',     questionRoutes);
app.use('/api/score',         scoreRoutes);
app.use('/api/pronunciation', pronunciationRoutes);

// ─── HEALTH CHECK ──────────────────────────────────────────
app.get('/health', (req, res) => {
  res.json({ status: 'Server is running', timestamp: new Date() });
});

// ─── 404 ───────────────────────────────────────────────────
app.use((req, res) => {
  res.status(404).json({ success: false, message: 'Route not found' });
});

const PORT = process.env.PORT || 5000;
app.listen(PORT, "0.0.0.0", () => {
  console.log(`Server running on port ${PORT}`);
});