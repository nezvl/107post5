package com.neva107.a107post5

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class PostAdapter {
    private val postList: MutableList<Post>,
    private val onEditClick: (Post) -> Unit,
    private val onDeleteClick: (Post) -> Unit
    ) : RecyclerView.Adapter<PostAdapter.ViewHolder>() {

        inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val imgProfile: ImageView = view.findViewById(R.id.imgProfile)
            val tvUsername: TextView = view.findViewById(R.id.tvUsername)
            val imgPost: ImageView = view.findViewById(R.id.imgPost)
            val tvCaption: TextView = view.findViewById(R.id.tvCaption)
            val btnMenu: ImageButton = view.findViewById(R.id.btnMenu)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_post, parent, false)
            return ViewHolder(view)
        }

        override fun getItemCount(): Int = postList.size

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val post = postList[position]
            holder.tvUsername.text = post.username
            holder.tvCaption.text = post.caption

            if (post.imageUri.startsWith("content")) {
                holder.imgPost.setImageURI(Uri.parse(post.imageUri))
            } else {
                val resId = holder.itemView.context.resources.getIdentifier(
                    post.imageUri,
                    "drawable",
                    holder.itemView.context.packageName
                )
                holder.imgPost.setImageResource(resId)
            }

            val avatarRes = holder.itemView.context.resources.getIdentifier(
                "avatar_${(position % 5) + 1}",
                "drawable",
                holder.itemView.context.packageName
            )
            holder.imgProfile.setImageResource(avatarRes)

            holder.btnMenu.setOnClickListener { view ->
                val popup = PopupMenu(holder.itemView.context, view)
                popup.menuInflater.inflate(R.menu.menu_post, popup.menu)
                popup.setOnMenuItemClickListener { item ->
                    when (item.itemId) {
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

        fun updateData(newList: List<Post>) {
            postList.clear()
            postList.addAll(newList)
            notifyDataSetChanged()
        }
    }

}