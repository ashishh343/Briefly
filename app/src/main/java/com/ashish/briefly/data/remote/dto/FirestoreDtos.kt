package com.ashish.briefly.data.remote.dto

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.PropertyName

data class ArticleDto(
    @DocumentId val articleId: String = "",
    val headline: String = "",
    val summary: String = "",
    @get:PropertyName("summaryStatus") @set:PropertyName("summaryStatus")
    var summaryStatus: String = "ready",
    val sourceName: String = "",
    val sourceUrl: String = "",
    val sourceLogo: String = "",
    val sourceProvider: String = "mock",
    val publishTime: Timestamp? = null,
    val category: String = "",
    val tags: List<String> = emptyList(),
    val heroImage: String = "",
    val readingTimeMinutes: Int = 3,
    val importanceScore: Double = 0.0,
    val relevanceScore: Double = 0.0,
    val language: String = "en",
    @get:PropertyName("isActive") @set:PropertyName("isActive")
    var isActive: Boolean = true,
    val perspectiveCount: Int = 0,
    val discussionCount: Int = 0,
    val bookmarkCount: Int = 0
)

data class ExpertDto(
    @DocumentId val expertId: String = "",
    val userId: String = "",
    val name: String = "",
    val bio: String = "",
    val profilePictureUrl: String = "",
    val linkedinUrl: String = "",
    val designation: String = "",
    val organization: String = "",
    val expertiseCategories: List<String> = emptyList(),
    val verificationStatus: String = "pending",
    val publishedPerspectives: Int = 0,
    val followerCount: Int = 0,
    val credibilityScore: Double = 0.0
)

data class PerspectiveDto(
    @DocumentId val perspectiveId: String = "",
    val articleId: String = "",
    val expertId: String = "",
    val expertName: String = "",
    val designation: String = "",
    val organization: String = "",
    val expertPhotoUrl: String = "",
    val verificationStatus: String = "approved",
    val perspectiveText: String = "",
    val type: String = "analytical",
    val credibilityScore: Double = 0.0,
    @get:PropertyName("isFeatured") @set:PropertyName("isFeatured")
    var isFeatured: Boolean = false,
    val status: String = "published",
    val createdAt: Timestamp? = null
)

data class CommentDto(
    @DocumentId val commentId: String = "",
    val articleId: String = "",
    val userId: String = "",
    val userName: String = "",
    val userPhotoUrl: String = "",
    @get:PropertyName("isExpert") @set:PropertyName("isExpert")
    var isExpert: Boolean = false,
    val expertId: String? = null,
    val text: String = "",
    val parentCommentId: String? = null,
    val upvotes: Int = 0,
    val status: String = "published",
    val createdAt: Timestamp? = null
)

data class UserDto(
    @DocumentId val uid: String = "",
    val displayName: String = "",
    val email: String = "",
    val phone: String = "",
    val photoUrl: String = "",
    val authProviders: List<String> = emptyList(),
    val role: String = "reader",
    @get:PropertyName("isGuest") @set:PropertyName("isGuest")
    var isGuest: Boolean = true,
    val interests: List<String> = emptyList(),
    val preferredLanguage: String = "en",
    val createdAt: Timestamp? = null
)

data class BookmarkDto(
    val articleId: String = "",
    val savedAt: Timestamp? = null
)
