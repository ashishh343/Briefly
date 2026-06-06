import * as admin from "firebase-admin";

/** Seeds MVP content into Firestore for first-run experience */
export async function seedMockData(db: admin.firestore.Firestore): Promise<void> {
  const articles = [
    {
      articleId: "art_1",
      headline: "RBI holds repo rate steady, maintains neutral stance",
      summary: "The Reserve Bank of India kept the repo rate unchanged at 6.50%, as widely expected, while retaining its neutral policy stance. Governor Das emphasized balancing growth support with inflation control.",
      sourceName: "Reuters",
      sourceUrl: "https://www.reuters.com/world/india/",
      category: "India",
      importanceScore: 9.2,
      heroImage: "https://images.unsplash.com/photo-1526304640581-d334cdbbf45e?w=800",
    },
    {
      articleId: "art_2",
      headline: "India AI Summit draws $2B in commitments from global tech giants",
      summary: "Major technology companies pledged over $2 billion in AI infrastructure investments at India's inaugural AI Summit in New Delhi.",
      sourceName: "Bloomberg",
      sourceUrl: "https://www.bloomberg.com/",
      category: "Tech",
      importanceScore: 8.5,
      heroImage: "https://images.unsplash.com/photo-1677442136019-21780ecad995?w=800",
    },
  ];

  const batch = db.batch();
  const now = admin.firestore.Timestamp.now();

  for (const article of articles) {
    batch.set(db.collection("articles").doc(article.articleId), {
      ...article,
      summaryStatus: "ready",
      sourceLogo: "",
      sourceProvider: "seed",
      publishTime: now,
      ingestedAt: now,
      tags: [],
      readingTimeMinutes: 3,
      relevanceScore: 8.0,
      language: "en",
      isActive: true,
      perspectiveCount: 1,
      discussionCount: 0,
      bookmarkCount: 0,
    }, { merge: true });
  }

  batch.set(db.collection("experts").doc("exp_1"), {
    userId: "seed_expert",
    name: "Dr. Ananya Sharma",
    bio: "Macroeconomist specializing in monetary policy.",
    profilePictureUrl: "https://images.unsplash.com/photo-1573496359142-b8d87734a5a2?w=200",
    linkedinUrl: "https://linkedin.com/in/example",
    designation: "Economist",
    organization: "IIM Bangalore",
    expertiseCategories: ["Economics", "Policy"],
    verificationStatus: "approved",
    publishedPerspectives: 1,
    followerCount: 12400,
    credibilityScore: 9.4,
  }, { merge: true });

  batch.set(db.collection("perspectives").doc("pers_1"), {
    articleId: "art_1",
    expertId: "exp_1",
    expertName: "Dr. Ananya Sharma",
    designation: "Economist",
    organization: "IIM Bangalore",
    expertPhotoUrl: "https://images.unsplash.com/photo-1573496359142-b8d87734a5a2?w=200",
    verificationStatus: "approved",
    perspectiveText: "This decision supports stability while leaving room for growth.",
    type: "analytical",
    credibilityScore: 9.4,
    isFeatured: true,
    status: "published",
    createdAt: now,
  }, { merge: true });

  await batch.commit();
}
