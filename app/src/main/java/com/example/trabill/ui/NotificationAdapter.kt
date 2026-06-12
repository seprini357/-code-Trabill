package com.example.trabill.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.trabill.data.model.Notification
import com.example.trabill.databinding.ItemNotificationBinding

class NotificationAdapter(private val onItemClick: (Notification) -> Unit) :
    RecyclerView.Adapter<NotificationAdapter.ViewHolder>() {

    private var notifications = listOf<Notification>()

    inner class ViewHolder(val binding: ItemNotificationBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemNotificationBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = notifications[position]
        holder.binding.tvMessage.text = item.message

        // 알림 클릭 시 동작
        holder.itemView.setOnClickListener { onItemClick(item) }
    }

    override fun getItemCount() = notifications.size

    fun updateData(newItems: List<Notification>) {
        notifications = newItems
        notifyDataSetChanged()
    }
}