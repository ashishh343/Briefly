import * as admin from "firebase-admin";
import { onRequest } from "firebase-functions/v2/https";
import { onSchedule } from "firebase-functions/v2/scheduler";
import { ingestNewsApi } from "./news/newsApiProvider";
import { ingestRssFeeds } from "./news/rssProvider";
import { generateSummaryForArticle } from "./ai/summaryService";
import { seedMockData } from "./seed/seedMockData";

admin.initializeApp();
const db = admin.firestore();

/** REST-style feed endpoint for future client migration */
export const api = onRequest({ cors: true, region: "asia-south1" }, async (req, res) => {
  try {
    const path = req.path.replace(/^\/api\/v1/, "") || "/";
    if (req.method === "GET" && path === "/feed") {
      const category = String(req.query.category || "for_you");
      const limit = Math.min(Number(req.query.limit || 20), 50);
      let query = db.collection("articles").where("isActive", "==", true);
      if (category !== "for_you" && category !== "top") {
        query = query.where("category", "==", category.charAt(0).toUpperCase() + category.slice(1));
      }
      const snap = await query.orderBy("publishTime", "desc").limit(limit).get();
      const articles = snap.docs.map((d) => ({ articleId: d.id, ...d.data() }));
      res.json({ articles, pagination: { hasMore: articles.length === limit } });
      return;
    }
    if (req.method === "GET" && path.startsWith("/articles/")) {
      const articleId = path.split("/")[2];
      const doc = await db.collection("articles").doc(articleId).get();
      if (!doc.exists) {
        res.status(404).json({ error: "Not found" });
        return;
      }
      res.json({ articleId: doc.id, ...doc.data() });
      return;
    }
    if (req.method === "POST" && path === "/admin/seed") {
      await seedMockData(db);
      res.json({ ok: true });
      return;
    }
    res.status(404).json({ error: "Route not found" });
  } catch (e) {
    res.status(500).json({ error: String(e) });
  }
});

export const scheduledNewsApiIngest = onSchedule(
  { schedule: "every 30 minutes", region: "asia-south1" },
  async () => { await ingestNewsApi(db); }
);

export const scheduledRssIngest = onSchedule(
  { schedule: "every 45 minutes", region: "asia-south1" },
  async () => { await ingestRssFeeds(db); }
);

export const summarizePendingArticles = onSchedule(
  { schedule: "every 15 minutes", region: "asia-south1" },
  async () => {
    const snap = await db.collection("articles")
      .where("summaryStatus", "==", "pending")
      .limit(10)
      .get();
    for (const doc of snap.docs) {
      await generateSummaryForArticle(db, doc.id, doc.data());
    }
  }
);
