
package com.example.cnnyoutubeviewer

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.widget.TextView
import androidx.fragment.app.Fragment

class VideoDetailFragment : Fragment() {

    private var webView: WebView? = null

    companion object {
        fun newInstance(video: VideoData): VideoDetailFragment {
            val fragment = VideoDetailFragment()

            val args = Bundle()
            args.putString("videoId", video.videoId)
            args.putString("title", video.title)
            args.putString("description", video.description)

            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(
            R.layout.fragment_video_detail,
            container,
            false
        )
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        val titleText =
            view.findViewById<TextView>(R.id.detailTitle)

        val descriptionText =
            view.findViewById<TextView>(R.id.detailDescription)

        val player =
            view.findViewById<WebView>(R.id.videoWebView)

        webView = player

        val videoId =
            arguments?.getString("videoId") ?: ""

        val title =
            arguments?.getString("title") ?: ""

        val description =
            arguments?.getString("description") ?: ""

        titleText.text = title
        descriptionText.text = description

        player.settings.javaScriptEnabled = true
        player.settings.domStorageEnabled = true
        player.webChromeClient = WebChromeClient()


        if (videoId.matches(Regex("[A-Za-z0-9_-]{11}"))) {

            val videoUrl =
                "https://www.youtube.com/embed/$videoId?playsinline=1"

            val headers = mapOf(
                "Referer" to "https://${requireContext().packageName}"
            )

            player.loadUrl(videoUrl, headers)
        }
    }

    override fun onDestroyView() {
        webView?.apply {
            stopLoading()
            loadUrl("about:blank")
            destroy()
        }
        webView = null
        super.onDestroyView()
    }
}
