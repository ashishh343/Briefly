package com.ashish.briefly.data.remote.source

import com.ashish.briefly.BuildConfig
import com.ashish.briefly.data.MockData
import com.ashish.briefly.data.model.Article
import com.ashish.briefly.data.model.Comment
import com.ashish.briefly.data.model.DiscussionThread
import com.ashish.briefly.data.model.Expert
import com.ashish.briefly.data.model.FeedCategory
import com.ashish.briefly.data.model.FeedResponse
import com.ashish.briefly.data.model.Perspective
import com.ashish.briefly.data.model.SearchResult
import com.ashish.briefly.data.remote.dto.ArticleDto
import com.ashish.briefly.data.remote.dto.CommentDto
import com.ashish.briefly.data.remote.dto.ExpertDto
import com.ashish.briefly.data.remote.dto.PerspectiveDto
import com.ashish.briefly.data.remote.mapper.toDomain
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirestoreArticleDataSource @Inject constructor() : ArticleDataSource {

    private val firestore: FirebaseFirestore?
        get() = if (BuildConfig.USE_FIREBASE) FirebaseFirestore.getInstance() else null

    override suspend fun getFeed(category: FeedCategory, page: Int, pageSize: Int): FeedResponse {
        val db = firestore ?: return MockArticleDataSource().getFeed(category, page, pageSize)
        return try {
            val snapshot = db.collection(COLLECTION_ARTICLES)
                .whereEqualTo("isActive", true)
                .orderBy("publishTime", Query.Direction.DESCENDING)
                .limit((page + 1) * pageSize.toLong())
                .get()
                .await()

            val articles = snapshot.documents.mapNotNull { doc ->
                doc.toObject(ArticleDto::class.java)?.copy(articleId = doc.id)?.toDomain()
            }

            val filtered = filterByCategory(articles, category)
            val paged = filtered.drop(page * pageSize).take(pageSize)

            if (paged.isEmpty()) {
                MockArticleDataSource().getFeed(category, page, pageSize)
            } else {
                FeedResponse(
                    articles = paged,
                    hasMore = filtered.size > (page + 1) * pageSize,
                    nextPage = page + 1
                )
            }
        } catch (_: Exception) {
            MockArticleDataSource().getFeed(category, page, pageSize)
        }
    }

    override suspend fun getArticle(articleId: String): Article? {
        val db = firestore ?: return MockData.getArticle(articleId)
        return try {
            val doc = db.collection(COLLECTION_ARTICLES).document(articleId).get().await()
            doc.toObject(ArticleDto::class.java)?.copy(articleId = doc.id)?.toDomain()
                ?: MockData.getArticle(articleId)
        } catch (_: Exception) {
            MockData.getArticle(articleId)
        }
    }

    override suspend fun getRelatedArticles(articleId: String): List<Article> {
        val article = getArticle(articleId) ?: return emptyList()
        val db = firestore ?: return MockData.getRelatedArticles(articleId)
        return try {
            val snapshot = db.collection(COLLECTION_ARTICLES)
                .whereEqualTo("category", article.category)
                .whereEqualTo("isActive", true)
                .limit(4)
                .get()
                .await()
            snapshot.documents.mapNotNull { doc ->
                doc.toObject(ArticleDto::class.java)?.copy(articleId = doc.id)?.toDomain()
            }.filter { it.articleId != articleId }.take(3)
        } catch (_: Exception) {
            MockData.getRelatedArticles(articleId)
        }
    }

    override suspend fun getPerspectives(articleId: String): List<Perspective> {
        val db = firestore ?: return MockData.getPerspectivesForArticle(articleId)
        return try {
            val snapshot = db.collection(COLLECTION_PERSPECTIVES)
                .whereEqualTo("articleId", articleId)
                .whereEqualTo("status", "published")
                .get()
                .await()
            val results = snapshot.documents.mapNotNull { doc ->
                doc.toObject(PerspectiveDto::class.java)?.copy(perspectiveId = doc.id)?.toDomain()
            }
            results.ifEmpty { MockData.getPerspectivesForArticle(articleId) }
        } catch (_: Exception) {
            MockData.getPerspectivesForArticle(articleId)
        }
    }

    override suspend fun getComments(articleId: String): List<Comment> {
        val db = firestore ?: return MockData.getCommentsForArticle(articleId)
        return try {
            val snapshot = db.collection(COLLECTION_COMMENTS)
                .whereEqualTo("articleId", articleId)
                .whereEqualTo("status", "published")
                .get()
                .await()
            val topLevel = snapshot.documents.mapNotNull { doc ->
                doc.toObject(CommentDto::class.java)?.copy(commentId = doc.id)
            }.filter { it.parentCommentId.isNullOrBlank() }

            topLevel.map { dto ->
                val replies = snapshot.documents.mapNotNull { doc ->
                    doc.toObject(CommentDto::class.java)?.copy(commentId = doc.id)
                }.filter { it.parentCommentId == dto.commentId }
                    .map { it.toDomain() }
                dto.toDomain(replies)
            }.ifEmpty { MockData.getCommentsForArticle(articleId) }
        } catch (_: Exception) {
            MockData.getCommentsForArticle(articleId)
        }
    }

    override suspend fun getExpert(expertId: String): Expert? {
        val db = firestore ?: return MockData.getExpert(expertId)
        return try {
            val doc = db.collection(COLLECTION_EXPERTS).document(expertId).get().await()
            doc.toObject(ExpertDto::class.java)?.copy(expertId = doc.id)?.toDomain()
                ?: MockData.getExpert(expertId)
        } catch (_: Exception) {
            MockData.getExpert(expertId)
        }
    }

    override suspend fun getExperts(): List<Expert> {
        val db = firestore ?: return MockData.experts
        return try {
            val snapshot = db.collection(COLLECTION_EXPERTS)
                .whereEqualTo("verificationStatus", "approved")
                .get()
                .await()
            snapshot.documents.mapNotNull { doc ->
                doc.toObject(ExpertDto::class.java)?.copy(expertId = doc.id)?.toDomain()
            }.ifEmpty { MockData.experts }
        } catch (_: Exception) {
            MockData.experts
        }
    }

    override suspend fun getTrendingDiscussions(): List<DiscussionThread> {
        return try {
            val articles = getFeed(FeedCategory.TOP, 0, 5).articles
            articles.map { article ->
                DiscussionThread(
                    articleId = article.articleId,
                    articleHeadline = article.headline,
                    comments = getComments(article.articleId),
                    totalCount = article.discussionCount
                )
            }
        } catch (_: Exception) {
            MockData.getTrendingDiscussions()
        }
    }

    override suspend fun search(query: String): SearchResult {
        if (query.isBlank()) return SearchResult(emptyList(), emptyList(), emptyList(), emptyList())
        return try {
            val articles = getFeed(FeedCategory.FOR_YOU, 0, 50).articles.filter {
                it.headline.contains(query, ignoreCase = true) ||
                    it.summary.contains(query, ignoreCase = true)
            }
            val experts = getExperts().filter {
                it.name.contains(query, ignoreCase = true) ||
                    it.expertiseAreas.any { area -> area.contains(query, ignoreCase = true) }
            }
            SearchResult(
                articles = articles,
                perspectives = emptyList(),
                discussions = emptyList(),
                experts = experts
            ).let { if (it.articles.isEmpty() && it.experts.isEmpty()) MockData.search(query) else it }
        } catch (_: Exception) {
            MockData.search(query)
        }
    }

    private fun filterByCategory(articles: List<Article>, category: FeedCategory): List<Article> {
        return when (category) {
            FeedCategory.FOR_YOU -> articles.sortedByDescending {
                it.personalizationScore * 0.4 + it.importanceScore * 0.35 + it.relevanceScore * 0.25
            }
            FeedCategory.TOP -> articles.sortedByDescending { it.importanceScore }
            FeedCategory.BUSINESS -> articles.filter { it.category == "Business" }
            FeedCategory.TECH -> articles.filter { it.category == "Tech" }
            FeedCategory.WORLD -> articles.filter { it.category == "World" }
            FeedCategory.POLITICS, FeedCategory.POLICY -> articles.filter {
                it.category == "Policy" || it.category == "India" ||
                    it.tags.any { tag -> tag.contains("Policy", ignoreCase = true) }
            }
            FeedCategory.SPORTS -> articles.filter {
                it.tags.any { tag -> tag.contains("Sport", ignoreCase = true) }
            }
            FeedCategory.FINANCE -> articles.filter {
                it.category == "Business" ||
                    it.tags.any { tag ->
                        tag.contains("Market", ignoreCase = true) ||
                            tag.contains("RBI", ignoreCase = true)
                    }
            }
            FeedCategory.SCIENCE -> articles.filter {
                it.tags.any { tag ->
                    tag.contains("Climate", ignoreCase = true) ||
                        tag.contains("AI", ignoreCase = true) ||
                        tag.contains("Renewable", ignoreCase = true)
                }
            }
            FeedCategory.INDIA -> articles.filter { it.category == "India" }
            else -> articles.filter {
                it.category.equals(category.displayName, ignoreCase = true)
            }.sortedByDescending { it.importanceScore }
        }
    }

    companion object {
        const val COLLECTION_ARTICLES = "articles"
        const val COLLECTION_PERSPECTIVES = "perspectives"
        const val COLLECTION_COMMENTS = "comments"
        const val COLLECTION_EXPERTS = "experts"
    }
}

@Singleton
class MockArticleDataSource @Inject constructor() : ArticleDataSource {
    override suspend fun getFeed(category: FeedCategory, page: Int, pageSize: Int): FeedResponse {
        val articles = MockData.getFeed(category, page, pageSize)
        return FeedResponse(
            articles = articles,
            hasMore = (page + 1) * pageSize < MockData.articles.size,
            nextPage = page + 1
        )
    }

    override suspend fun getArticle(articleId: String): Article? = MockData.getArticle(articleId)
    override suspend fun getRelatedArticles(articleId: String): List<Article> = MockData.getRelatedArticles(articleId)
    override suspend fun getPerspectives(articleId: String): List<Perspective> = MockData.getPerspectivesForArticle(articleId)
    override suspend fun getComments(articleId: String): List<Comment> = MockData.getCommentsForArticle(articleId)
    override suspend fun getExpert(expertId: String): Expert? = MockData.getExpert(expertId)
    override suspend fun getExperts(): List<Expert> = MockData.experts
    override suspend fun getTrendingDiscussions(): List<DiscussionThread> = MockData.getTrendingDiscussions()
    override suspend fun search(query: String): SearchResult = MockData.search(query)
}

@Singleton
class CompositeArticleDataSource @Inject constructor(
    private val firestoreSource: FirestoreArticleDataSource,
    private val mockSource: MockArticleDataSource
) : ArticleDataSource {
    private val activeSource: ArticleDataSource
        get() = if (BuildConfig.USE_FIREBASE) firestoreSource else mockSource

    override suspend fun getFeed(category: FeedCategory, page: Int, pageSize: Int) =
        activeSource.getFeed(category, page, pageSize)

    override suspend fun getArticle(articleId: String) = activeSource.getArticle(articleId)
    override suspend fun getRelatedArticles(articleId: String) = activeSource.getRelatedArticles(articleId)
    override suspend fun getPerspectives(articleId: String) = activeSource.getPerspectives(articleId)
    override suspend fun getComments(articleId: String) = activeSource.getComments(articleId)
    override suspend fun getExpert(expertId: String) = activeSource.getExpert(expertId)
    override suspend fun getExperts() = activeSource.getExperts()
    override suspend fun getTrendingDiscussions() = activeSource.getTrendingDiscussions()
    override suspend fun search(query: String) = activeSource.search(query)
}
