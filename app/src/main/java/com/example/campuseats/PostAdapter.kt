package com.example.campuseats

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RatingBar
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PostAdapter(private var posts: List<PlacePost>) : RecyclerView.Adapter<PostAdapter.PostViewHolder>() {

    class PostViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvPlaceName: TextView = itemView.findViewById(R.id.tvPlaceName)
        val itemRatingBar: RatingBar = itemView.findViewById(R.id.itemRatingBar)
        val tvDateEaten: TextView = itemView.findViewById(R.id.tvDateEaten)
        val tvPersonalNotes: TextView = itemView.findViewById(R.id.tvPersonalNotes)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_post, parent, false)
        return PostViewHolder(view)
    }

    override fun onBindViewHolder(holder: PostViewHolder, position: Int) {
        val post = posts[position]
        holder.tvPlaceName.text = post.name
        holder.itemRatingBar.rating = post.rating

        val sdf = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
        val dateStr = sdf.format(Date(post.dateInMillis))
        holder.tvDateEaten.text = "Ate on: $dateStr"

        if (post.personalNotes.isNotBlank()) {
            holder.tvPersonalNotes.visibility = View.VISIBLE
            holder.tvPersonalNotes.text = "Personal Notes (Private): ${post.personalNotes}"
        } else {
            holder.tvPersonalNotes.visibility = View.GONE
        }
    }

    override fun getItemCount(): Int = posts.size

    fun updatePosts(newPosts: List<PlacePost>) {
        posts = newPosts
        notifyDataSetChanged()
    }
}
