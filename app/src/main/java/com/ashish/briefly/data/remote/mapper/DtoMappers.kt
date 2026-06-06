package com.ashish.briefly.data.remote.mapper

import com.ashish.briefly.data.model.Article
import com.ashish.briefly.data.model.Comment
import com.ashish.briefly.data.model.Expert
import com.ashish.briefly.data.model.Perspective
import com.ashish.briefly.data.model.PerspectiveType
import com.ashish.briefly.data.model.UserProfile
import com.ashish.briefly.data.model.VerificationLevel
import com.ashish.briefly.data.remote.dto.ArticleDto
import com.ashish.briefly.data.remote.dto.CommentDto
import com.ashish.briefly.data.remote.dto.ExpertDto
import com.ashish.briefly.data.remote.dto.PerspectiveDto
import com.ashish.briefly.data.remote.dto.UserDto
import com.ashish.briefly.domain.auth.AuthUser

fun ArticleDto.toDomain(personalizationScore: Double = relevanceScore): Article = Article(
    articleId = articleId,
    sourceName = sourceName,
    sourceUrl = sourceUrl,
    sourceLogo = sourceLogo,
    publishTime = publishTime?.toDate()?.time ?: System.currentTimeMillis(),
    category = category,
    tags = tags,
    headline = headline,
    summary = summary,
    heroImage = heroImage,
    readingTimeMinutes = readingTimeMinutes,
    importanceScore = importanceScore,
    relevanceScore = relevanceScore,
    personalizationScore = personalizationScore,
    perspectiveCount = perspectiveCount,
    discussionCount = discussionCount
)

fun ExpertDto.toDomain(): Expert {
    val verificationLevel = when (verificationStatus) {
        "approved" -> VerificationLevel.PROFESSIONAL
        "featured" -> VerificationLevel.FEATURED
        else -> VerificationLevel.IDENTITY
    }
    return Expert(
        expertId = expertId,
        name = name,
        designation = designation.ifBlank { expertiseCategories.firstOrNull() ?: "Expert" },
        organization = organization,
        photoUrl = profilePictureUrl,
        bio = bio,
        verificationLevel = verificationLevel,
        expertiseAreas = expertiseCategories,
        followers = followerCount,
        publishedPerspectives = publishedPerspectives,
        credibilityScore = credibilityScore,
        topicsCovered = expertiseCategories,
        linkedinUrl = linkedinUrl,
        verificationStatus = verificationStatus
    )
}

fun PerspectiveDto.toDomain(): Perspective {
    val verificationLevel = when (verificationStatus) {
        "featured" -> VerificationLevel.FEATURED
        "approved" -> VerificationLevel.PROFESSIONAL
        else -> VerificationLevel.IDENTITY
    }
    return Perspective(
        perspectiveId = perspectiveId,
        articleId = articleId,
        expertId = expertId,
        expertName = expertName,
        designation = designation,
        organization = organization,
        expertPhotoUrl = expertPhotoUrl,
        verificationLevel = verificationLevel,
        perspectiveText = perspectiveText,
        timestamp = createdAt?.toDate()?.time ?: System.currentTimeMillis(),
        credibilityScore = credibilityScore,
        type = perspectiveTypeFromString(type),
        isFeatured = isFeatured
    )
}

fun CommentDto.toDomain(replies: List<Comment> = emptyList()): Comment = Comment(
    commentId = commentId,
    articleId = articleId,
    userId = userId,
    userName = userName,
    userPhotoUrl = userPhotoUrl,
    isExpert = isExpert,
    expertId = expertId,
    text = text,
    timestamp = createdAt?.toDate()?.time ?: System.currentTimeMillis(),
    upvotes = upvotes,
    replies = replies
)

fun UserDto.toProfile(): UserProfile = UserProfile(
    userId = uid,
    name = displayName.ifBlank { "Reader" },
    bio = "Curious reader on Briefly.",
    interests = interests,
    savedArticlesCount = 0,
    savedPerspectivesCount = 0,
    discussionsCount = 0,
    readingHistoryCount = 0
)

fun AuthUser.toProfile(interests: List<String> = emptyList()): UserProfile = UserProfile(
    userId = uid,
    name = displayName ?: if (isGuest) "Guest Reader" else "Briefly User",
    bio = if (isGuest) "Browsing as guest. Sign in to save and discuss." else "Briefly reader.",
    interests = interests,
    savedArticlesCount = 0,
    savedPerspectivesCount = 0,
    discussionsCount = 0,
    readingHistoryCount = 0,
    isGuest = isGuest,
    email = email,
    photoUrl = photoUrl
)

private fun perspectiveTypeFromString(value: String): PerspectiveType = when (value.lowercase()) {
    "supportive" -> PerspectiveType.SUPPORTIVE
    "critical" -> PerspectiveType.CRITICAL
    "neutral" -> PerspectiveType.NEUTRAL
    "long_term", "long-term" -> PerspectiveType.LONG_TERM
    else -> PerspectiveType.ANALYTICAL
}
