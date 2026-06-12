package com.example.trabill.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.trabill.data.model.AppDatabase
import com.example.trabill.databinding.ActivityAccountBookBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter

class AccountBookActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAccountBookBinding
    private lateinit var expenseAdapter: ExpenseAdapter
    private var groupId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAccountBookBinding.inflate(layoutInflater)
        setContentView(binding.root)

        groupId = intent.getIntExtra("GROUP_ID", -1)
        val groupName = intent.getStringExtra("GROUP_NAME") ?: "가계부"
        binding.tvTitle.text = groupName

        setupRecyclerView()

        binding.btnBack.setOnClickListener { finish() }

        binding.btnAddExpense.setOnClickListener {
            val intent = Intent(this, AddExpenseActivity::class.java)
            intent.putExtra("GROUP_ID", groupId)
            startActivity(intent)
        }
        binding.btnSettle.setOnClickListener {
            if (groupId != -1) {
                val intent = Intent(this, SettlementResultActivity::class.java)
                intent.putExtra("GROUP_ID", groupId)
                startActivity(intent)
            } else {
                Toast.makeText(this, "그룹 정보를 찾을 수 없습니다.", Toast.LENGTH_SHORT).show()
            }
        }
        binding.btnInvite.setOnClickListener {
            val intent = Intent(this, MemberManagementActivity::class.java)
            intent.putExtra("GROUP_ID", groupId)
            intent.putExtra("GROUP_NAME", groupName) // MemberManagementActivity에서 사용함
            startActivity(intent)
        }

        // 화면이 보일 때마다 데이터를 새로 고침
        loadExpenseData()
    }

    override fun onResume() {
        super.onResume()
        loadExpenseData() // 비용 추가 후 돌아왔을 때 업데이트
    }

    private fun setupRecyclerView() {
        expenseAdapter = ExpenseAdapter()
        binding.rvExpenseList.apply {
            adapter = expenseAdapter
            layoutManager = LinearLayoutManager(this@AccountBookActivity)
        }
    }

    private fun loadExpenseData() {
        CoroutineScope(Dispatchers.IO).launch {
            val db = AppDatabase.getDatabase(this@AccountBookActivity)
            val expenses = db.expenseDao().getExpensesByGroup(groupId)

            withContext(Dispatchers.Main) {
                // 1. 리스트 업데이트
                expenseAdapter.submitList(expenses)

                // 2. 그래프 및 총액 업데이트
                updateGraphView(expenses)
            }
        }
    }

    private fun updateGraphView(expenses: List<com.example.trabill.data.model.Expense>) {
        if (expenses.isEmpty()) {
            binding.barChartExpense.clear()
            binding.barChartExpense.setNoDataText("등록된 지출이 없습니다.")
            return
        }

        val payerTotalMap = expenses
            .groupBy { it.payerId }
            .mapValues { entry -> entry.value.sumOf { it.amount } }

        val labels = payerTotalMap.keys.toList()

        val entries = payerTotalMap.values.mapIndexed { index, amount ->
            BarEntry(index.toFloat(), amount.toFloat())
        }

        val dataSet = BarDataSet(entries, "지출자별 지출 금액")
        val barData = BarData(dataSet)

        binding.barChartExpense.data = barData

        binding.barChartExpense.xAxis.apply {
            valueFormatter = IndexAxisValueFormatter(labels)
            position = XAxis.XAxisPosition.BOTTOM
            granularity = 1f
            setDrawGridLines(false)
        }

        binding.barChartExpense.axisRight.isEnabled = false
        binding.barChartExpense.description.isEnabled = false
        binding.barChartExpense.invalidate()
    }
}