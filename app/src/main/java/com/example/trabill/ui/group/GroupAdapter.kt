package com.example.trabill.ui.group

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.trabill.data.model.TravelGroup
import com.example.trabill.databinding.ItemLayoutGroupBinding // 아이템 레이아웃 필요

class
GroupAdapter(private val onClick: (TravelGroup) -> Unit) :
    ListAdapter<TravelGroup, GroupAdapter.GroupViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GroupViewHolder {
        val binding = ItemLayoutGroupBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return GroupViewHolder(binding)
    }

    override fun onBindViewHolder(holder: GroupViewHolder, position: Int) {
        val group = getItem(position)
        holder.bind(group)
    }

    inner class GroupViewHolder(private val binding: ItemLayoutGroupBinding) :
        RecyclerView.ViewHolder(binding.root) {
            fun bind(group: TravelGroup) {
            binding.tvGroupName.text = group.groupName
            binding.root.setOnClickListener { onClick(group) }
        }
    }

    companion object DiffCallback : DiffUtil.ItemCallback<TravelGroup>() {
        override fun areItemsTheSame(oldItem: TravelGroup, newItem: TravelGroup) = oldItem.groupId == newItem.groupId
        override fun areContentsTheSame(oldItem: TravelGroup, newItem: TravelGroup) = oldItem == newItem
    }
}