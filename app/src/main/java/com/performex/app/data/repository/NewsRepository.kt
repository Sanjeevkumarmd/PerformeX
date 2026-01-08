package com.performex.app.data.repository

import com.performex.app.data.NewsArticle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.net.HttpURLConnection
import java.net.URL

class NewsRepository {

    suspend fun fetchTechNews(): List<NewsArticle> = withContext(Dispatchers.IO) {
        val newsList = mutableListOf<NewsArticle>()
        // Using multiple sources for variety
        val feeds = listOf(
            "https://hbr.org/feed/rss/visual-library" to "HBR",
            "https://www.forbes.com/leadership/feed/" to "Forbes",
            "https://www.ted.com/themes/rss/id/6" to "TED Talks", // Business
            "https://www.mckinsey.com/insights/rss" to "McKinsey"
        )

        val deferredResults = feeds.map { (urlStr, source) ->
            async {
                try {
                    val url = URL(urlStr)
                    val connection = url.openConnection() as HttpURLConnection
                    connection.connectTimeout = 3000
                    connection.readTimeout = 3000
                    connection.requestMethod = "GET"
                    connection.connect()

                    val fetchedNews = mutableListOf<NewsArticle>()

                    if (connection.responseCode == HttpURLConnection.HTTP_OK) {
                        val factory = XmlPullParserFactory.newInstance()
                        factory.isNamespaceAware = false
                        val parser = factory.newPullParser()
                        parser.setInput(connection.inputStream, "UTF-8")

                        var eventType = parser.eventType
                        var currentTitle = ""
                        var currentDescription = ""
                        var currentLink = ""
                        var currentPubDate = ""
                        var insideItem = false

                        while (eventType != XmlPullParser.END_DOCUMENT) {
                            if (eventType == XmlPullParser.START_TAG) {
                                if (parser.name.equals("item", ignoreCase = true) || parser.name.equals("entry", ignoreCase = true)) {
                                    insideItem = true
                                    currentTitle = ""
                                    currentDescription = ""
                                    currentLink = ""
                                    currentPubDate = ""
                                } else if (insideItem) {
                                    when (parser.name.lowercase()) {
                                        "title" -> currentTitle = parser.nextText()
                                        "description", "summary", "content" -> {
                                            if (currentDescription.isEmpty()) currentDescription = parser.nextText()
                                        }
                                        "link" -> {
                                            val href = parser.getAttributeValue(null, "href")
                                            currentLink = if (href != null) href else parser.nextText()
                                        }
                                        "pubdate", "published", "updated" -> currentPubDate = parser.nextText()
                                    }
                                }
                            } else if (eventType == XmlPullParser.END_TAG && (parser.name.equals("item", ignoreCase = true) || parser.name.equals("entry", ignoreCase = true))) {
                                if (insideItem) {
                                    val cleanDesc = currentDescription.replace(Regex("<.*?>"), "").trim().take(100) + "..."
                                    fetchedNews.add(NewsArticle(currentTitle, cleanDesc, currentLink, source, currentPubDate))
                                    insideItem = false
                                }
                            }
                            eventType = parser.next()
                        }
                    }
                    fetchedNews
                } catch (e: Exception) {
                    e.printStackTrace()
                    emptyList<NewsArticle>()
                }
            }
        }

        val results = deferredResults.awaitAll()
        newsList.addAll(results.flatten())
        
        // Fallback data if fetch fails or returns empty
        if (newsList.isEmpty()) {
            return@withContext getFallbackNews().shuffled()
        }

        newsList.shuffled().take(10)
    }

    fun getFallbackNews(): List<NewsArticle> {
        return listOf(
            NewsArticle("How to Lead in a Crisis", "Strategies for resilient leadership.", "https://hbr.org", "HBR", ""),
            NewsArticle("The Future of Hybrid Work", "Balancing flexibility and collaboration.", "https://forbes.com", "Forbes", ""),
            NewsArticle("AI in Performance Management", "Using data to improve employee growth.", "https://mckinsey.com", "McKinsey", ""),
            NewsArticle("Building a Culture of Trust", "Why trust is the currency of leadership.", "https://ted.com", "TED Talks", ""),
            NewsArticle("Employee Wellbeing Guide", "PDF: Best practices for mental health.", "https://shrm.org", "SHRM Doc", ""),
            NewsArticle("Effective Feedback Loops", "Video: How to give constructive feedback.", "https://youtube.com", "YouTube", ""),
            NewsArticle("Strategic HR Planning", "Aligning HR goals with business strategy.", "https://deloitte.com", "Deloitte", ""),
            NewsArticle("Diversity & Inclusion 2026", "Trends shaping the inclusive workplace.", "https://hbr.org", "HBR", "")
        )
    }
}
