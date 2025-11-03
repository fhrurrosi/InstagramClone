package com.fhrurrosi.posttest5.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.PopupMenu
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.fhrurrosi.posttest5.R
import com.fhrurrosi.posttest5.data.Post
import com.fhrurrosi.posttest5.databinding.ItemPostBinding
import java.text.SimpleDateFormat
import java.util.*

class PostAdapter(
    private val onEditClick: (Post) -> Unit,
    private val onDeleteClick: (Post) -> Unit
) : ListAdapter<Post, PostAdapter.PostViewHolder>(PostDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostViewHolder {
        val binding = ItemPostBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return PostViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PostViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class PostViewHolder(private val binding: ItemPostBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(post: Post) {
            binding.apply {
                tvUsername.text = post.username
                tvCaption.text = post.caption
                tvUsernameHeader.text = post.username

                val sdf = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
                tvTimestamp.text = sdf.format(Date(post.timestamp))

                Glide.with(ivPost.context)
                    .load(post.imageUri)
                    .placeholder(R.drawable.placeholder_image)
                    .error(R.drawable.placeholder_image)
                    .centerCrop()
                    .into(ivPost)


                tvProfileInitial.text = post.username.firstOrNull()?.uppercase() ?: "U"

                ivMore.setOnClickListener {
                    showPopupMenu(it, post)
                }
            }
        }

        private fun showPopupMenu(view: View, post: Post) {
            val popup = PopupMenu(view.context, view)
            popup.inflate(R.menu.menu_post_options)
            popup.setOnMenuItemClickListener { menuItem ->
                when (menuItem.itemId) {
                    R.id.action_edit -> {
                        onEditClick(post)
                        true
                    }
                    R.id.action_delete -> {
                        onDeleteClick(post)
                        true
                    }
                    else -> false
                }
            }
            popup.show()
        }
    }

    class PostDiffCallback : DiffUtil.ItemCallback<Post>() {
        override fun areItemsTheSame(oldItem: Post, newItem: Post): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Post, newItem: Post): Boolean {
            return oldItem == newItem
        }
    }
}