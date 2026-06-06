package com.ashish.briefly.data.remote.source

import com.ashish.briefly.data.model.Article
import com.ashish.briefly.data.model.Comment
import com.ashish.briefly.data.model.DiscussionThread
import com.ashish.briefly.data.model.Expert
import com.ashish.briefly.data.model.FeedCategory
import com.ashish.briefly.data.model.FeedResponse
import com.ashish.briefly.data.model.Perspective
import com.ashish.briefly.data.model.SearchResult

interface ArticleDataSource {
    suspend fun getFeed(category: FeedCategory, page: Int, pageSize: Int): FeedResponse
    suspend fun getArticle(articleId: String): Article?
    suspend fun getRelatedArticles(articleId: String): List<Article>
    suspend fun getPerspectives(articleId: String): List<Perspective>
    suspend fun getComments(articleId: String): List<Comment>
    suspend fun getExpert(expertId: String): Expert?
    suspend fun getExperts(): List<Expert>
    suspend fun getTrendingDiscussions(): List<DiscussionThread>
    suspend fun search(query: String): SearchResult
}
