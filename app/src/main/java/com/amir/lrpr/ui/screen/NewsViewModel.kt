package com.amir.lrpr.ui.screen

import android.util.Log
import androidx.lifecycle.ViewModel
import com.amir.lrpr.utils.APIKEY
import com.kwabenaberko.newsapilib.NewsApiClient
import com.kwabenaberko.newsapilib.models.Article
import com.kwabenaberko.newsapilib.models.request.EverythingRequest
import com.kwabenaberko.newsapilib.models.request.TopHeadlinesRequest
import com.kwabenaberko.newsapilib.models.response.ArticleResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class NewsViewModel : ViewModel() {

    private val _articles = MutableStateFlow<List<Article>>(emptyList())
    val articles: StateFlow<List<Article>> = _articles.asStateFlow()

    init {
        fetchCategoryNews("All")
    }

    fun fetchCategoryNews(category: String) {
        val newsApiClient = NewsApiClient(APIKEY.apikey)
        val lower = category.lowercase()
        val standardCategories = listOf("business", "entertainment", "general", "health", "science", "sports", "technology")

        if (lower == "all") {
            val request = TopHeadlinesRequest.Builder()
                .language("en")
                .category("general")
                .build()

            newsApiClient.getTopHeadlines(request, object : NewsApiClient.ArticlesResponseCallback {
                override fun onSuccess(response: ArticleResponse?) {
                    response?.articles?.let {
                        _articles.value = it
                    }
                }

                override fun onFailure(throwable: Throwable?) {
                    if (throwable != null) {
                        Log.i("NewsAPI Response Failed", throwable.localizedMessage ?: "Unknown error")
                    }
                }
            })
        } else if (standardCategories.contains(lower)) {
            val request = TopHeadlinesRequest.Builder()
                .language("en")
                .category(lower)
                .build()

            newsApiClient.getTopHeadlines(request, object : NewsApiClient.ArticlesResponseCallback {
                override fun onSuccess(response: ArticleResponse?) {
                    response?.articles?.let {
                        _articles.value = it
                    }
                }

                override fun onFailure(throwable: Throwable?) {
                    if (throwable != null) {
                        Log.i("NewsAPI Response Failed", throwable.localizedMessage ?: "Unknown error")
                    }
                }
            })
        } else {
            val request = EverythingRequest.Builder()
                .language("en")
                .q(category)
                .sortBy("publishedAt")
                .build()

            newsApiClient.getEverything(request, object : NewsApiClient.ArticlesResponseCallback {
                override fun onSuccess(response: ArticleResponse?) {
                    response?.articles?.let {
                        _articles.value = it
                    }
                }

                override fun onFailure(throwable: Throwable?) {
                    if (throwable != null) {
                        Log.i("NewsAPI Response Failed", throwable.localizedMessage ?: "Unknown error")
                    }
                }
            })
        }
    }

    fun fetchNewsTopHeadlines(category: String = "GENERAL") {
        fetchCategoryNews(category)
    }

    fun fetchEverythingWithQuery(query: String) {
        fetchCategoryNews(query)
    }
}
