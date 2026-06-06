package com.ashish.briefly.data.repository

import com.ashish.briefly.data.MockData
import com.ashish.briefly.data.auth.AuthRepository
import com.ashish.briefly.data.model.Article
import com.ashish.briefly.data.model.Comment
import com.ashish.briefly.data.model.DiscussionThread
import com.ashish.briefly.data.model.Expert
import com.ashish.briefly.data.model.FeedCategory
import com.ashish.briefly.data.model.FeedResponse
import com.ashish.briefly.data.model.Language
import com.ashish.briefly.data.model.Perspective
import com.ashish.briefly.data.model.SearchResult
import com.ashish.briefly.data.model.UserProfile
import com.ashish.briefly.data.remote.firebase.FirestoreBookmarkService
import com.ashish.briefly.data.remote.mapper.toProfile
import com.ashish.briefly.data.remote.source.ArticleDataSource
import com.ashish.briefly.domain.auth.AuthState
import com.ashish.briefly.domain.result.AppResult
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BrieflyRepository @Inject constructor(
    private val articleDataSource: ArticleDataSource,
    private val authRepository: AuthRepository,
    private val bookmarkService: FirestoreBookmarkService
) {
    val authState: StateFlow<AuthState> = authRepository.authState

    private val localSavedArticleIds = mutableSetOf<String>()
    private val localSavedPerspectiveIds = mutableSetOf<String>()
    private val followedExpertIds = mutableSetOf<String>()
    private val likedPerspectiveIds = mutableSetOf<String>()

    suspend fun initialize(): AppResult<Unit> {
        authRepository.initializeAuth()
        syncBookmarksFromRemote()
        return AppResult.Success(Unit)
    }

    private suspend fun syncBookmarksFromRemote() {
        val uid = authRepository.currentUser()?.uid ?: return
        if (uid == "local_guest") return
        localSavedArticleIds.clear()
        localSavedArticleIds.addAll(bookmarkService.getBookmarkedArticleIds(uid))
    }

    suspend fun getFeed(category: FeedCategory, page: Int): FeedResponse {
        return articleDataSource.getFeed(category, page, pageSize = 5)
    }

    suspend fun getArticle(articleId: String): Article? = articleDataSource.getArticle(articleId)
    suspend fun getPerspectives(articleId: String): List<Perspective> = articleDataSource.getPerspectives(articleId)
    suspend fun getComments(articleId: String): List<Comment> = articleDataSource.getComments(articleId)
    suspend fun getRelatedArticles(articleId: String): List<Article> = articleDataSource.getRelatedArticles(articleId)
    suspend fun getExpert(expertId: String): Expert? = articleDataSource.getExpert(expertId)
    suspend fun getExperts(): List<Expert> = articleDataSource.getExperts()
    suspend fun getTrendingDiscussions(): List<DiscussionThread> = articleDataSource.getTrendingDiscussions()
    suspend fun search(query: String): SearchResult = articleDataSource.search(query)

    fun getTrendingTopics(): List<String> = MockData.trendingTopics

    fun getNewsSources(): List<com.ashish.briefly.data.model.NewsSource> = MockData.getNewsSources()

    suspend fun getArticlesForCategory(category: FeedCategory): List<Article> {
        val response = articleDataSource.getFeed(category, page = 0, pageSize = 50)
        return response.articles
    }

    suspend fun getArticlesForSource(sourceName: String): List<Article> =
        MockData.articles.filter { it.sourceName.equals(sourceName, ignoreCase = true) }

    fun getLanguages(): List<Language> = MockData.languages
    fun getInterests(): List<String> = MockData.interests

    fun getUserProfile(): UserProfile {
        val authUser = authRepository.currentUser()
        return authUser?.toProfile() ?: MockData.userProfile.copy(isGuest = true)
    }

    fun isArticleSaved(articleId: String): Boolean = articleId in localSavedArticleIds

    suspend fun toggleSaveArticle(articleId: String): AppResult<Boolean> {
        if (!authRepository.canPerformAuthenticatedAction()) {
            return AppResult.AuthRequired
        }
        val currentlySaved = articleId in localSavedArticleIds
        if (!com.ashish.briefly.BuildConfig.USE_FIREBASE) {
            if (currentlySaved) localSavedArticleIds.remove(articleId)
            else localSavedArticleIds.add(articleId)
            return AppResult.Success(!currentlySaved)
        }
        val uid = authRepository.currentUser()?.uid ?: return AppResult.AuthRequired
        val result = bookmarkService.toggleBookmark(uid, articleId, currentlySaved)
        return when (result) {
            is AppResult.Success -> {
                if (result.data) localSavedArticleIds.add(articleId)
                else localSavedArticleIds.remove(articleId)
                result
            }
            else -> result
        }
    }

    fun isPerspectiveSaved(perspectiveId: String): Boolean = perspectiveId in localSavedPerspectiveIds

    suspend fun toggleSavePerspective(perspectiveId: String): AppResult<Boolean> {
        if (!authRepository.canPerformAuthenticatedAction()) return AppResult.AuthRequired
        return AppResult.Success(
            if (perspectiveId in localSavedPerspectiveIds) {
                localSavedPerspectiveIds.remove(perspectiveId)
                false
            } else {
                localSavedPerspectiveIds.add(perspectiveId)
                true
            }
        )
    }

    fun isExpertFollowed(expertId: String): Boolean = expertId in followedExpertIds

    suspend fun toggleFollowExpert(expertId: String): AppResult<Boolean> {
        if (!authRepository.canPerformAuthenticatedAction()) return AppResult.AuthRequired
        return AppResult.Success(
            if (expertId in followedExpertIds) {
                followedExpertIds.remove(expertId)
                false
            } else {
                followedExpertIds.add(expertId)
                true
            }
        )
    }

    fun getSavedArticles(): List<Article> {
        val allArticles = MockData.articles
        return allArticles.filter { it.articleId in localSavedArticleIds }
    }

    fun getSavedPerspectives(): List<Perspective> =
        MockData.perspectives.filter { it.perspectiveId in localSavedPerspectiveIds }

    fun getSavedExperts(): List<Expert> =
        MockData.experts.filter { it.expertId in followedExpertIds }

    fun isPerspectiveLiked(perspectiveId: String): Boolean = perspectiveId in likedPerspectiveIds

    suspend fun toggleLikePerspective(perspectiveId: String): AppResult<Boolean> {
        if (!authRepository.canPerformAuthenticatedAction()) return AppResult.AuthRequired
        return AppResult.Success(
            if (perspectiveId in likedPerspectiveIds) {
                likedPerspectiveIds.remove(perspectiveId)
                false
            } else {
                likedPerspectiveIds.add(perspectiveId)
                true
            }
        )
    }

    fun requiresAuth(): Boolean = !authRepository.canPerformAuthenticatedAction()
}
