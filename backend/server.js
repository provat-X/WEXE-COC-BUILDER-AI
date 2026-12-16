import express from "express";
import cors from "cors";
import multer from "multer";
import dotenv from "dotenv";
import OpenAI from "openai";

dotenv.config();

const app = express();
const upload = multer({
  storage: multer.memoryStorage(),
  limits: { fileSize: 8 * 1024 * 1024 }
});

app.use(cors({
  origin: process.env.ALLOWED_ORIGIN ? process.env.ALLOWED_ORIGIN.split(",") : false
}));

const port = Number(process.env.PORT || 8787);
const model = process.env.OPENAI_MODEL || "gpt-4.1-mini";

app.get("/health", (_req, res) => {
  res.json({ ok: true, service: "wexe-coc-builder-ai", modelConfigured: Boolean(process.env.OPENAI_API_KEY) });
});

app.post("/api/analyze", upload.single("image"), async (req, res) => {
  try {
    if (!process.env.OPENAI_API_KEY) {
      return res.status(503).json({ ok: false, error: "Cloud AI is not configured on the server." });
    }
    if (!req.file) return res.status(400).json({ ok: false, error: "Please attach a screenshot." });

    const mime = req.file.mimetype;
    if (!["image/jpeg", "image/png", "image/webp"].includes(mime)) {
      return res.status(415).json({ ok: false, error: "Use a JPG, PNG, or WebP image." });
    }

    const openai = new OpenAI({ apiKey: process.env.OPENAI_API_KEY });
    const dataUrl = `data:${mime};base64,${req.file.buffer.toString("base64")}`;
    const question = String(req.body.question || "").slice(0, 1200);

    const response = await openai.responses.create({
      model,
      instructions: [
        "You are WEXE Builder AI, a cautious game screenshot analysis assistant for Clash of Clans Builder Base 2.0.",
        "Analyze only what is visibly supported by the supplied screenshot.",
        "Do not claim certainty when an object is unclear. Mark uncertain building names, levels, or positions as unknown.",
        "Do not promise a 3-star result or claim a perfect win rate.",
        "Provide: (1) visible layout overview, (2) likely defensive structure observations, (3) possible attack-planning considerations for the human player, (4) limitations and uncertain detections.",
        "Do not automate gameplay, control the game, or instruct bypassing game protections."
      ].join(" "),
      input: [{
        role: "user",
        content: [
          { type: "input_text", text: question || "Analyze this Builder Base screenshot and give cautious, clearly qualified observations and human-reviewed strategy considerations." },
          { type: "input_image", image_url: dataUrl, detail: "high" }
        ]
      }]
    });

    res.json({ ok: true, analysis: response.output_text || "The model returned no readable analysis." });
  } catch (err) {
    console.error("Analysis request failed:", err?.message || err);
    res.status(500).json({ ok: false, error: "Analysis failed. Check backend logs and server configuration." });
  }
});

app.listen(port, "0.0.0.0", () => {
  console.log(`WEXE backend listening on port ${port}`);
});
