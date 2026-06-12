package com.example.trabill.ui.group

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.trabill.data.model.AppDatabase
import com.example.trabill.data.model.TravelGroup
import com.example.trabill.databinding.ActivityGroupListBinding
import com.example.trabill.ui.AccountBookActivity
import com.example.trabill.ui.CreateGroupActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class GroupListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityGroupListBinding
    private lateinit var groupAdapter: GroupAdapter
    private val db by lazy { AppDatabase.getDatabase(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityGroupListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupClickListeners()
        binding.btnAddGroup.setOnClickListener {
            startActivity(Intent(this, CreateGroupActivity::class.java))
        }
        binding.btnBack.setOnClickListener { finish() }
    }

    override fun onResume() {
        super.onResume()
        loadGroups()
    }
    private fun setupRecyclerView() {
        // 어댑터 초기화 및 클릭 리스너 구현
        groupAdapter = GroupAdapter { selectedGroup ->
            // 그룹 클릭 시 가계부 화면으로 이동
            val intent = Intent(this, AccountBookActivity::class.java).apply {
                putExtra("GROUP_ID", selectedGroup.groupId)
                putExtra("GROUP_NAME", selectedGroup.groupName)
            }
            startActivity(intent)
        }

        binding.rvGroupList.apply {
            adapter = groupAdapter
            layoutManager = LinearLayoutManager(this@GroupListActivity)
        }
    }

    private fun setupClickListeners() {
        // + 버튼 클릭 시 그룹 추가 (우선 테스트용으로 임의 생성)
        binding.btnAddGroup.setOnClickListener {
            val intent = Intent(this, CreateGroupActivity::class.java)
            startActivity(intent)
        }



        // 뒤로가기 버튼
        binding.btnBack.setOnClickListener {
            finish()
        }
    }

    private fun loadGroups() {
        // DB에서 데이터 읽기 (코루틴 사용)
        CoroutineScope(Dispatchers.IO).launch {
            val groups = db.travelGroupDao().getGroupsByEmail("test@test.com")
            withContext(Dispatchers.Main) {
                groupAdapter.submitList(groups)
            }
        }
    }

    private fun saveGroup(name: String) {
        CoroutineScope(Dispatchers.IO).launch {
            val newGroup = TravelGroup(
                groupName = name,
                creatorId = "user_id_123",
                inviteCode = "")
            db.travelGroupDao().insert(newGroup)
            loadGroups() // 저장 후 리스트 새로고침
        }
    }
}