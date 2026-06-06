import * as admin from "firebase-admin";
import * as crypto from "crypto";

interface NewsApiArticle {
  title: string;
  description: string;
  url: string;
  urlToImage?: string;
  publishedAt: string;
  source: { name: string };
}

export async function ingestNewsApi(db: admin.firestore.Firestore): Promise<void> {
  const apiKey = process.env.NEWSAPI_KEY;
  if (!apiKey) {
    console.log("NEWSAPI_KEY not configured, skipping NewsAPI ingest");
    return;
  }

  const url = `https://newsapi.org/v2/top-headlines?country=in&pageSize=20&apiKey=${apiKey}`;
  const response = await fetch(url);
  if (!response.ok) throw new Error(`NewsAPI error: ${response.status}`);
  const payload = await response.json() as { articles: NewsApiArticle[] };

  for (const item of payload.articles) {
    if (!item.url || !item.title) continue;
    const articleId = crypto.createHash("sha256").update(item.url).digest("hex").slice(0, 20);
    const ref = db.collection("articles").doc(articleId);
    const existing = await ref.get();
    if (existing.exists) continue;

    await ref.set({
      headline: item.title,
      summary: item.description || "",
      summaryStatus: "pending",
      sourceName: item.source.name,
      sourceUrl: item.url,
      sourceLogo: "",
      sourceProvider: "newsapi",
      publishTime: admin.firestore.Timestamp.fromDate(new Date(item.publishedAt)),
      ingestedAt: admin.firestore.FieldValue.serverTimestamp(),
      category: "India",
      tags: [],
      heroImage: item.urlToImage || "",
      readingTimeMinutes: 3,
      importanceScore: 7.0,
      relevanceScore: 7.0,
      language: "en",
      isActive: true,
      perspectiveCount: 0,
      discussionCount: 0,
      bookmarkCount: 0,
    });
  }
}
