package com.example.trabill.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.trabill.data.model.User
import com.example.trabill.databinding.ItemMemberBinding

class MemberAdapter(private var members: List<User>) : RecyclerView.Adapter<MemberAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemMemberBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemMemberBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val user = members[position]
        holder.binding.tvMemberName.text = user.nickname
        holder.binding.tvMemberAccount.text = user.accountNumber
    }

    override fun getItemCount() = members.size

    fun updateMembers(newMembers: List<User>) {
        this.members = newMembers
        notifyDataSetChanged()
    }
}