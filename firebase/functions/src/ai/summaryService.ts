import * as admin from "firebase-admin";

/** Placeholder — wire OpenAI/Gemini via secret when ready */
export async function generateSummaryForArticle(
  db: admin.firestore.Firestore,
  articleId: string,
  data: FirebaseFirestore.DocumentData
): Promise<void> {
  const text = `${data.headline}. ${data.summary || ""}`.trim();
  const words = text.split(/\s+/);
  const summary = words.length > 150
    ? words.slice(0, 150).join(" ") + "..."
    : text;

  await db.collection("articles").doc(articleId).update({
    summary,
    summaryStatus: "ready",
    readingTimeMinutes: Math.max(1, Math.ceil(words.length / 200)),
  });
}
