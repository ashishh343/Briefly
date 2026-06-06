package com.ashish.briefly.data.model

enum class VerificationLevel(val label: String, val level: Int) {
    IDENTITY("Identity Verified", 1),
    PROFESSIONAL("Professional Verified", 2),
    FEATURED("Featured Expert", 3)
}

enum class PerspectiveType(val label: String) {
    SUPPORTIVE("Supportive"),
    CRITICAL("Critical"),
    NEUTRAL("Neutral"),
    ANALYTICAL("Analytical"),
    LONG_TERM("Long-Term Impact")
}

enum class FeedCategory(val displayName: String) {
    FOR_YOU("For You"),
    TOP("Top"),
    BUSINESS("Business"),
    TECH("Tech"),
    WORLD("World"),
    POLITICS("Politics"),
    SPORTS("Sports"),
    FINANCE("Finance"),
    SCIENCE("Science"),
    INDIA("India"),
    POLICY("Policy")
}

data class Article(
    val articleId: String,
    val sourceName: String,
    val sourceUrl: String,
    val sourceLogo: String,
    val publishTime: Long,
    val category: String,
    val tags: List<String>,
    val headline: String,
    val summary: String,
    val heroImage: String,
    val readingTimeMinutes: Int,
    val importanceScore: Double,
    val relevanceScore: Double = 0.0,
    val personalizationScore: Double = 0.0,
    val perspectiveCount: Int = 0,
    val discussionCount: Int = 0
)

data class Expert(
    val expertId: String,
    val name: String,
    val designation: String,
    val organization: String,
    val photoUrl: String,
    val bio: String,
    val verificationLevel: VerificationLevel,
    val expertiseAreas: List<String>,
    val followers: Int,
    val publishedPerspectives: Int,
    val credibilityScore: Double,
    val topicsCovered: List<String>,
    val linkedinUrl: String = "",
    val verificationStatus: String = "approved"
)

data class Perspective(
    val perspectiveId: String,
    val articleId: String,
    val expertId: String,
    val expertName: String,
    val designation: String,
    val organization: String,
    val expertPhotoUrl: String,
    val verificationLevel: VerificationLevel,
    val perspectiveText: String,
    val timestamp: Long,
    val credibilityScore: Double,
    val type: PerspectiveType,
    val isFeatured: Boolean = false
)

data class Comment(
    val commentId: String,
    val articleId: String,
    val userId: String,
    val userName: String,
    val userPhotoUrl: String,
    val isExpert: Boolean,
    val expertId: String? = null,
    val text: String,
    val timestamp: Long,
    val upvotes: Int,
    val replies: List<Comment> = emptyList()
)

data class DiscussionThread(
    val articleId: String,
    val articleHeadline: String,
    val comments: List<Comment>,
    val totalCount: Int
)

data class SavedItem(
    val id: String,
    val type: SavedType,
    val title: String,
    val subtitle: String,
    val imageUrl: String?,
    val timestamp: Long
)

enum class SavedType {
    ARTICLE, PERSPECTIVE, EXPERT, TOPIC
}

data class UserProfile(
    val userId: String,
    val name: String,
    val bio: String,
    val interests: List<String>,
    val savedArticlesCount: Int,
    val savedPerspectivesCount: Int,
    val discussionsCount: Int,
    val readingHistoryCount: Int,
    val isGuest: Boolean = false,
    val email: String? = null,
    val photoUrl: String? = null
)

data class Language(
    val code: String,
    val nativeName: String,
    val englishName: String
)

data class SearchResult(
    val articles: List<Article>,
    val perspectives: List<Perspective>,
    val discussions: List<DiscussionThread>,
    val experts: List<Expert>
)

data class FeedResponse(
    val articles: List<Article>,
    val hasMore: Boolean,
    val nextPage: Int
)

data class NewsSource(
    val name: String,
    val logoUrl: String? = null
)
