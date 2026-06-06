package com.ashish.briefly.data.remote.firebase

import com.ashish.briefly.BuildConfig
import com.ashish.briefly.data.remote.dto.BookmarkDto
import com.ashish.briefly.domain.result.AppResult
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirestoreBookmarkService @Inject constructor() {
    private val firestore: FirebaseFirestore?
        get() = if (BuildConfig.USE_FIREBASE) FirebaseFirestore.getInstance() else null

    suspend fun getBookmarkedArticleIds(userId: String): Set<String> {
        if (!BuildConfig.USE_FIREBASE) return emptySet()
        val db = firestore ?: return emptySet()
        return try {
            db.collection(USERS).document(userId)
                .collection(BOOKMARKS)
                .get()
                .await()
                .documents
                .mapNotNull { it.id }
                .toSet()
        } catch (_: Exception) {
            emptySet()
        }
    }

    suspend fun toggleBookmark(userId: String, articleId: String, currentlySaved: Boolean): AppResult<Boolean> {
        if (!BuildConfig.USE_FIREBASE) return AppResult.Success(!currentlySaved)
        val db = firestore ?: return AppResult.Success(!currentlySaved)
        return try {
            val ref = db.collection(USERS).document(userId)
                .collection(BOOKMARKS).document(articleId)
            if (currentlySaved) {
                ref.delete().await()
                AppResult.Success(false)
            } else {
                ref.set(BookmarkDto(articleId = articleId, savedAt = Timestamp.now())).await()
                AppResult.Success(true)
            }
        } catch (e: Exception) {
            AppResult.Error(e.message ?: "Bookmark failed", e)
        }
    }

    companion object {
        const val USERS = "users"
        const val BOOKMARKS = "bookmarks"
    }
}
