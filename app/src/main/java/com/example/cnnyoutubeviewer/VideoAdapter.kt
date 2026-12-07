
package com.example.cnnyoutubeviewer

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class VideoAdapter(
    private val onVideoClick: (VideoData) -> Unit
) : RecyclerView.Adapter<VideoAdapter.VideoViewHolder>() {

    private val videos = mutableListOf<VideoData>()

    class VideoViewHolder(view: View) :
        RecyclerView.ViewHolder(view) {

        val leftThumbnail: ImageView =
            view.findViewById(R.id.thumbnailLeft)

        val rightThumbnail: ImageView =
            view.findViewById(R.id.thumbnailRight)

        val title: TextView =
            view.findViewById(R.id.titleText)

        val description: TextView =
            view.findViewById(R.id.descriptionText)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): VideoViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_video, parent, false)

        return VideoViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: VideoViewHolder,
        position: Int
    ) {
        val video = videos[position]

        holder.title.text = video.title
        holder.description.text = video.description

        val leftSide = position % 2 == 0

        holder.leftThumbnail.visibility =
            if (leftSide) View.VISIBLE else View.GONE

        holder.rightThumbnail.visibility =
            if (leftSide) View.GONE else View.VISIBLE

        val image = if (leftSide) {
            holder.leftThumbnail
        } else {
            holder.rightThumbnail
        }

        val thumbnailUrl =
            "https://img.youtube.com/vi/${video.videoId}/hqdefault.jpg"

        Glide.with(holder.itemView)
            .load(thumbnailUrl)
            .into(image)

        Glide.with(holder.itemView)
            .clear(
                if (leftSide) holder.rightThumbnail
                else holder.leftThumbnail
            )

        // NEW: Make the whole video item clickable
        holder.itemView.setOnClickListener {
            onVideoClick(video)
        }
    }

    override fun getItemCount(): Int = videos.size

    fun updateVideos(newVideos: List<VideoData>) {
        videos.clear()
        videos.addAll(newVideos)
        notifyDataSetChanged()
    }
}
