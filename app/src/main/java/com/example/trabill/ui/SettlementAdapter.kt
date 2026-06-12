package com.example.trabill.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.trabill.databinding.ItemLayoutSettlementBinding // 레이아웃 필요
import com.example.trabill.domain.SettlementResult

class SettlementAdapter(
    private var items: List<SettlementResult>,
    private val type: String, // "보냄" 또는 "받음"
    private val onActionClick: (SettlementResult) -> Unit
) : RecyclerView.Adapter<SettlementAdapter.ViewHolder>() {

    // 데이터 업데이트 함수
    fun updateData(newItems: List<SettlementResult>) {
        this.items = newItems
        notifyDataSetChanged()
    }
    inner class ViewHolder(val binding: ItemLayoutSettlementBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemLayoutSettlementBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        with(holder.binding) {
            tvName.text = if (type == "보냄") item.receiverName else item.senderName
            tvAmount.text = "${item.amount}원"
            tvAccount.text = item.receiverAccount

            // 완료 상태에 따라 버튼 숨기기 또는 텍스트 변경
            if (item.isCompleted) {
                btnAction.visibility = android.view.View.GONE // 완료되면 버튼 숨김
            } else {
                btnAction.visibility = android.view.View.VISIBLE
                btnAction.text = type
                btnAction.setOnClickListener { onActionClick(item) }
            }
        }
    }

    override fun getItemCount() = items.size
}