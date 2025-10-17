package com.example.donationapp.ui.chat

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.donationapp.R
import com.example.donationapp.databinding.ItemContactBinding
import com.example.donationapp.model.User

class ContactAdapter(
    private val users: List<User>,
    private val onClick: (User) -> Unit
) : RecyclerView.Adapter<ContactAdapter.ContactViewHolder>() {

    inner class ContactViewHolder(val binding: ItemContactBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ContactViewHolder {
        val binding = ItemContactBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ContactViewHolder(binding)
    }

    override fun getItemCount() = users.size

    override fun onBindViewHolder(holder: ContactViewHolder, position: Int) {
        val user = users[position]

        // Прикажи име
        holder.binding.textName.text = user.name

        // Прикажи статус ако постои, инаку default
        holder.binding.textStatus.text = user.status.ifEmpty { "Online" }

        // Прикажи слика ако постои, инаку placeholder
        Glide.with(holder.itemView.context)
            .load(user.imageUrl.ifEmpty { R.drawable.ic_default_profile })
            .circleCrop()
            .into(holder.binding.imageProfile)

        holder.itemView.setOnClickListener { onClick(user) }
    }
}
