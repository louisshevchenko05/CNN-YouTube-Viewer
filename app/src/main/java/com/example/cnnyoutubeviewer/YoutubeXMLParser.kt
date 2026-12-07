
package com.example.cnnyoutubeviewer

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.net.HttpURLConnection
import java.net.URL

class YoutubeXMLParser {

    suspend fun parseURL(url: String): List<VideoData> =
        withContext(Dispatchers.IO) {

            val videoList = mutableListOf<VideoData>()

            val factory = XmlPullParserFactory.newInstance()
            factory.isNamespaceAware = true
            val parser = factory.newPullParser()

            var videoId = ""
            var title = ""
            var description = ""
            var thumbnailUrl = ""
            var insideEntry = false

            var connection: HttpURLConnection? = null

            try {
                connection = URL(url).openConnection() as HttpURLConnection
                connection.setRequestProperty("User-Agent", "Mozilla/5.0")

                val responseCode = connection.responseCode
                Log.i("CNN_HTTP", "Response code: $responseCode")

                if (responseCode == HttpURLConnection.HTTP_OK) {

                    connection.inputStream.use { inputStream ->
                        parser.setInput(inputStream, null)

                        var eventType = parser.eventType

                        while (eventType != XmlPullParser.END_DOCUMENT) {

                            when (eventType) {

                                XmlPullParser.START_TAG -> {
                                    when (parser.name.substringAfter(':')) {

                                        "entry" -> {
                                            insideEntry = true
                                            videoId = ""
                                            title = ""
                                            description = ""
                                            thumbnailUrl = ""
                                        }

                                        "videoId" -> {
                                            if (insideEntry) {
                                                videoId = parser.nextText()
                                            }
                                        }

                                        "title" -> {
                                            if (insideEntry) {
                                                title = parser.nextText()
                                            }
                                        }

                                        "description" -> {
                                            if (insideEntry) {
                                                description = parser.nextText()
                                            }
                                        }

                                        "thumbnail" -> {
                                            if (insideEntry) {
                                                thumbnailUrl =
                                                    parser.getAttributeValue(null, "url") ?: ""
                                            }
                                        }
                                    }
                                }

                                XmlPullParser.END_TAG -> {
                                    if (parser.name.substringAfter(':') == "entry") {

                                        if (videoId.isNotBlank()) {

                                            if (thumbnailUrl.isBlank()) {
                                                thumbnailUrl =
                                                    "https://img.youtube.com/vi/$videoId/hqdefault.jpg"
                                            }

                                            videoList.add(
                                                VideoData(
                                                    videoId,
                                                    title,
                                                    description,
                                                    thumbnailUrl
                                                )
                                            )

                                            Log.i("CNN_VIDEO_ID", "ID: $videoId")
                                            Log.i("CNN_THUMBNAIL", thumbnailUrl)
                                        }

                                        insideEntry = false
                                    }
                                }
                            }

                            eventType = parser.next()
                        }
                    }

                } else {
                    Log.e("CNN_XML", "HTTP error: $responseCode")
                }

            } catch (e: Exception) {
                Log.e("CNN_XML", "Parsing error", e)
            } finally {
                connection?.disconnect()
            }

            videoList
        }
}
