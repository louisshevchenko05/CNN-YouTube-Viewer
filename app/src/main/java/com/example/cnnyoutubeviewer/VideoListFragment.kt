
package com.example.cnnyoutubeviewer

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import kotlinx.coroutines.launch

class VideoListFragment : Fragment() {

    private lateinit var swipeRefresh: SwipeRefreshLayout
    private lateinit var videoAdapter: VideoAdapter

    private val feedUrl =
        "https://www.youtube.com/feeds/videos.xml?channel_id=UCupvZG-5ko_eiXAupbDfxWw"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(
            R.layout.fragment_video_list,
            container,
            false
        )
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        swipeRefresh = view.findViewById(R.id.swipeRefresh)

        val recyclerView =
            view.findViewById<RecyclerView>(R.id.videoRecyclerView)



        videoAdapter = VideoAdapter { selectedVideo ->

            val detailFragment =
                VideoDetailFragment.newInstance(selectedVideo)

            val detailContainer =
                requireActivity().findViewById<View>(
                    R.id.detailContainer
                )

            if (detailContainer != null) {

                // TABLET: Update the right side
                parentFragmentManager.beginTransaction()
                    .replace(
                        R.id.detailContainer,
                        detailFragment
                    )
                    .commit()

            } else {

                // PHONE: Switch to the detail screen
                parentFragmentManager.beginTransaction()
                    .replace(
                        R.id.fragmentContainer,
                        detailFragment
                    )
                    .addToBackStack(null)
                    .commit()
            }
        }



        recyclerView.layoutManager =
            LinearLayoutManager(requireContext())

        recyclerView.adapter = videoAdapter

        swipeRefresh.setOnRefreshListener {
            loadVideos()
        }

        loadVideos()
    }

    private fun loadVideos() {
        swipeRefresh.isRefreshing = true

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val videos =
                    YoutubeXMLParser().parseURL(feedUrl)

                if (videos.isNotEmpty()) {
                    videoAdapter.updateVideos(videos)
                } else {
                    Toast.makeText(
                        requireContext(),
                        "No videos found. Check your connection.",
                        Toast.LENGTH_SHORT
                    ).show()
                }

            } catch (e: Exception) {
                Log.e(
                    "CNN_REFRESH",
                    "Could not refresh videos",
                    e
                )

                Toast.makeText(
                    requireContext(),
                    "Refresh failed",
                    Toast.LENGTH_SHORT
                ).show()

            } finally {
                swipeRefresh.isRefreshing = false
            }
        }
    }
}
