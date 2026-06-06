import * as admin from "firebase-admin";
import Parser from "rss-parser";
import * as crypto from "crypto";

const parser = new Parser();

const DEFAULT_FEEDS = [
  { name: "Mint", url: "https://www.livemint.com/rss/news", category: "Business" },
  { name: "TechCrunch", url: "https://techcrunch.com/feed/", category: "Tech" },
];

export async function ingestRssFeeds(db: admin.firestore.Firestore): Promise<void> {
  for (const feed of DEFAULT_FEEDS) {
    try {
      const parsed = await parser.parseURL(feed.url);
      for (const item of parsed.items.slice(0, 15)) {
        const link = item.link || item.guid;
        if (!link || !item.title) continue;
        const articleId = crypto.createHash("sha256").update(link).digest("hex").slice(0, 20);
        const ref = db.collection("articles").doc(articleId);
        const existing = await ref.get();
        if (existing.exists) continue;

        await ref.set({
          headline: item.title,
          summary: item.contentSnippet || item.summary || "",
          summaryStatus: "pending",
          sourceName: feed.name,
          sourceUrl: link,
          sourceLogo: "",
          sourceProvider: "rss",
          publishTime: admin.firestore.Timestamp.fromDate(
            item.isoDate ? new Date(item.isoDate) : new Date()
          ),
          ingestedAt: admin.firestore.FieldValue.serverTimestamp(),
          category: feed.category,
          tags: [],
          heroImage: "",
          readingTimeMinutes: 3,
          importanceScore: 6.5,
          relevanceScore: 6.5,
          language: "en",
          isActive: true,
          perspectiveCount: 0,
          discussionCount: 0,
          bookmarkCount: 0,
        });
      }
    } catch (e) {
      console.error(`RSS ingest failed for ${feed.name}`, e);
    }
  }
}
