package com.example.trabill.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.trabill.data.model.AppDatabase
import com.example.trabill.databinding.ActivitySettlementResultBinding
import com.example.trabill.domain.SettlementCalculator
import com.example.trabill.domain.SettlementResult
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
class SettlementResultActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySettlementResultBinding

    // 전체 데이터를 담을 리스트
    private var allSettlements = mutableListOf<SettlementResult>()
    private val calculator = SettlementCalculator()
    private lateinit var sendAdapter: SettlementAdapter
    private lateinit var receiveAdapter: SettlementAdapter
    private lateinit var completedAdapter: SettlementAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettlementResultBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerViews()
        // 그룹 ID를 받는다 (기본값 -1)
        val groupId = intent.getIntExtra("GROUP_ID", -1)
        loadData(groupId)

        binding.btnBack.setOnClickListener { finish() }
    }

    private fun setupRecyclerViews() {
        // 보낼 사람 어댑터
        sendAdapter = SettlementAdapter(emptyList(), "보냄") { item ->
            moveItemToCompleted(item)
        }
        // 받을 사람 어댑터
        receiveAdapter = SettlementAdapter(emptyList(), "받음") { item ->
            moveItemToCompleted(item)
        }
        // 완료된 항목 어댑터 (버튼 클릭 필요 없음)
        completedAdapter = SettlementAdapter(emptyList(), "완료") { }

        binding.rvSendList.layoutManager = LinearLayoutManager(this)
        binding.rvSendList.adapter = sendAdapter

        binding.rvReceiveList.layoutManager = LinearLayoutManager(this)
        binding.rvReceiveList.adapter = receiveAdapter

        binding.rvCompletedList.layoutManager = LinearLayoutManager(this)
        binding.rvCompletedList.adapter = completedAdapter
    }

    private fun moveItemToCompleted(item: SettlementResult) {
        // 상태 변경
        item.isCompleted = true
        // UI 갱신
        updateLists()
    }

    private fun updateLists() {
        val myNickname = "나" // 실제 유저 닉네임

        // 1. 아직 완료되지 않은 보낼 내역
        val toSend = allSettlements.filter { it.senderName == myNickname && !it.isCompleted }
        // 2. 아직 완료되지 않은 받을 내역
        val toReceive = allSettlements.filter { it.receiverName == myNickname && !it.isCompleted }
        // 3. 내가 관련된 내역 중 완료된 것들
        val completed = allSettlements.filter {
            (it.senderName == myNickname || it.receiverName == myNickname) && it.isCompleted
        }

        sendAdapter.updateData(toSend)
        receiveAdapter.updateData(toReceive)
        completedAdapter.updateData(completed)
    }

    private fun loadData(groupId: Int) {
        if (groupId == -1){
            android.util.Log.e("Settlement", "Invalid Group ID")
            return
        }

        CoroutineScope(Dispatchers.IO).launch {
            val db = AppDatabase.getDatabase(this@SettlementResultActivity)

            // 1. 해당 그룹의 모든 지출 내역 가져오기
            val expenses = db.expenseDao().getExpensesByGroup(groupId)

            // 2. 모든 사용자 정보 가져오기 (정산을 위해)
            val members = db.userDao().getAllUsers()

            // 3. 계산기를 통해 결과 도출
            val results = calculator.calculate(expenses, members)

            withContext(Dispatchers.Main) {
                allSettlements = results.toMutableList()
                updateLists()
            }
        }
    }
}