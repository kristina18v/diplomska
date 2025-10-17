package com.example.donationapp.ui.users

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.donationapp.R
import com.example.donationapp.model.User

class UsersAdapter(
    private val users: List<User>,
    private val onUserClick: (User) -> Unit
) : RecyclerView.Adapter<UsersAdapter.UserViewHolder>() {

    inner class UserViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val imageUser: ImageView = itemView.findViewById(R.id.imageUser)
        private val textUserName: TextView = itemView.findViewById(R.id.textUserName)
        private val textUserStatus: TextView = itemView.findViewById(R.id.textUserStatus)

        fun bind(user: User) {
            textUserName.text = user.name
            textUserStatus.text = if (user.status.isNotEmpty()) user.status else "Offline"

            // Слика (ако има URL)
            if (user.imageUrl.isNotEmpty()) {
                Glide.with(itemView.context)
                    .load(user.imageUrl)
                    .placeholder(R.drawable.ic_user_placeholder)
                    .circleCrop()
                    .into(imageUser)
            } else {
                imageUser.setImageResource(R.drawable.ic_user_placeholder)
            }

            itemView.setOnClickListener { onUserClick(user) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_user, parent, false)
        return UserViewHolder(view)
    }

    override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
        holder.bind(users[position])
    }

    override fun getItemCount(): Int = users.size
}
