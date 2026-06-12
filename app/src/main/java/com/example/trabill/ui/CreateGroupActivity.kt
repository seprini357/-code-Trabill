package com.example.trabill.ui

import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import android.view.LayoutInflater
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.trabill.data.model.*
import com.example.trabill.databinding.ActivityCreateGroupBinding
import com.example.trabill.databinding.DialogInviteMemberBinding
import kotlinx.coroutines.*
import java.util.*

class CreateGroupActivity : AppCompatActivity() {
    private lateinit var binding: ActivityCreateGroupBinding
    private lateinit var memberAdapter: MemberAdapter

    private val invitedMembers = mutableListOf<User>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreateGroupBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()

        binding.btnBack.setOnClickListener { finish() }
        binding.btnInviteMember.setOnClickListener { showInviteDialog() }
        binding.btnCreateGroup.setOnClickListener { createGroup() }
    }

    private fun setupRecyclerView() {
        memberAdapter = MemberAdapter(emptyList())
        binding.rvInvitedList.apply {
            layoutManager = LinearLayoutManager(this@CreateGroupActivity)
            adapter = memberAdapter
        }
    }

    private fun showInviteDialog() {
        val dialogBinding = DialogInviteMemberBinding.inflate(LayoutInflater.from(this))
        val dialog = AlertDialog.Builder(this).setView(dialogBinding.root).create()
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        dialogBinding.btnConfirm.setOnClickListener {
            val email = dialogBinding.etInviteEmail.text.toString().trim()
            if (email.isNotEmpty()) {
                searchAndInviteUser(email)
                dialog.dismiss()
            } else {
                Toast.makeText(this, "이메일을 입력해주세요.", Toast.LENGTH_SHORT).show()
            }
        }
        dialogBinding.btnCancel.setOnClickListener { dialog.dismiss() }
        dialog.show()
    }

    private fun searchAndInviteUser(email: String) {
        CoroutineScope(Dispatchers.IO).launch {
            val db = AppDatabase.getDatabase(this@CreateGroupActivity)
            val user = db.userDao().getUserByEmail(email)

            withContext(Dispatchers.Main) {
                if (user != null) {
                    if (!invitedMembers.any { it.email == user.email }) {
                        invitedMembers.add(user)
                        memberAdapter.updateMembers(invitedMembers)
                        Toast.makeText(this@CreateGroupActivity, "${user.nickname}님을 초대 리스트에 추가했습니다.", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(this@CreateGroupActivity, "이미 추가된 유저입니다.", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(this@CreateGroupActivity, "가입되지 않은 이메일입니다.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun createGroup() {
        val groupName = binding.etGroupName.text.toString().trim()
        if (groupName.isEmpty()) {
            Toast.makeText(this, "그룹 이름을 입력해주세요.", Toast.LENGTH_SHORT).show()
            return
        }

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = AppDatabase.getDatabase(this@CreateGroupActivity)

                // [중요] 테스트를 위해 GroupListActivity의 loadGroups와 동일한 이메일을 사용합니다.
                val currentUserId = "test@test.com"

                // A. 그룹 생성
                val groupInviteCode = UUID.randomUUID().toString().substring(0, 6).uppercase()
                val newGroup = TravelGroup(
                    groupName = groupName,
                    creatorId = currentUserId,
                    inviteCode = groupInviteCode
                )
                // insert 후 생성된 ID를 가져옵니다.
                val groupIdLong = db.travelGroupDao().insert(newGroup)
                val groupId = groupIdLong.toInt()

                // B. 방장 본인을 멤버 테이블에 즉시 추가 (이게 있어야 리스트에 뜹니다)
                db.groupMemberDao().insert(GroupMember(groupId, currentUserId))

                // C. 초대된 멤버들에게 알림 및 초대 코드 생성
                invitedMembers.forEach { user ->
                    val personalCode = UUID.randomUUID().toString().substring(0, 6).uppercase()

                    // 1. 초대장 저장
                    val invitation = PendingInvitation(
                        groupId = groupId,
                        inviteeEmail = user.email,
                        inviteCode = personalCode
                    )
                    db.pendingInvitationDao().insert(invitation)

                    // 2. 알림 저장 (NotificationActivity에서 보여주기 위함)
                    val notification = Notification(
                        userEmail = user.email,
                        message = "${groupName} 그룹에 초대되었습니다. 코드: ${personalCode}",
                        type = "INVITE"
                    )
                    db.notificationDao().insert(notification)
                }

                withContext(Dispatchers.Main) {
                    Toast.makeText(this@CreateGroupActivity, "그룹이 생성되었습니다!", Toast.LENGTH_SHORT).show()
                    finish() // GroupListActivity로 돌아가면 onResume()에서 새로고침됨
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@CreateGroupActivity, "오류 발생: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}