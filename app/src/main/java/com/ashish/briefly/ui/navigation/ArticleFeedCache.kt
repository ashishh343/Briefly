package com.ashish.briefly.ui.navigation

import com.ashish.briefly.data.model.Article

object ArticleFeedCache {
    var articles: List<Article> = emptyList()
    var startIndex: Int = 0

    fun set(articles: List<Article>, startIndex: Int = 0) {
        this.articles = articles
        this.startIndex = startIndex
    }

    fun clear() {
        articles = emptyList()
        startIndex = 0
    }
}
