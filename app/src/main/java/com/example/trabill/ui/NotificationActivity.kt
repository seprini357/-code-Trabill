package com.example.trabill.ui

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.trabill.MainActivity
import com.example.trabill.data.model.AppDatabase
import com.example.trabill.data.model.GroupMember
import com.example.trabill.data.model.PendingInvitation
import com.example.trabill.databinding.ActivityNotificationBinding
import com.example.trabill.databinding.DialogEnterCodeBinding // 레이아웃 이름 확인 필요
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
class NotificationActivity : AppCompatActivity() {
    private lateinit var binding: ActivityNotificationBinding
    private val currentUserEmail = "invited_user@test.com" // 실제 세션 이메일로 교체 필요

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNotificationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()

        // 하단바: 홈 아이콘 클릭 시
        binding.navHome.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            startActivity(intent)
            finish()
        }

        // 하단바: 알림 아이콘 클릭 시 (현재 페이지이므로 상단 이동 등 처리)
        binding.navNotification.setOnClickListener {
            binding.rvNotificationList.smoothScrollToPosition(0)
        }
    }

    private fun setupRecyclerView() {
        val adapter = NotificationAdapter { notification ->
            if (notification.type == "INVITE") {
                showCodeInputDialog()
            }
        }
        binding.rvNotificationList.layoutManager = LinearLayoutManager(this)
        binding.rvNotificationList.adapter = adapter

        loadNotifications(adapter)
    }

    // 데이터베이스에서 알림 데이터를 가져오는 함수 구현
    private fun loadNotifications(adapter: NotificationAdapter) {
        CoroutineScope(Dispatchers.IO).launch {
            val db = AppDatabase.getDatabase(this@NotificationActivity)
            val notifications = db.notificationDao().getNotificationsForUser(currentUserEmail)

            withContext(Dispatchers.Main) {
                adapter.updateData(notifications)
            }
        }
    }

    private fun showCodeInputDialog() {
        val dialogBinding = DialogEnterCodeBinding.inflate(layoutInflater)
        val dialog = AlertDialog.Builder(this)
            .setView(dialogBinding.root)
            .create()
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        dialogBinding.btnConfirm.setOnClickListener {
            val code = dialogBinding.etInviteCode.text.toString().trim().uppercase()
            if (code.length == 6) {
                verifyCodeAndJoin(code, dialog)
            } else {
                Toast.makeText(this, "6자리 코드를 입력해주세요.", Toast.LENGTH_SHORT).show()
            }
        }
        dialog.show()
    }

    private fun verifyCodeAndJoin(code: String, dialog: AlertDialog) {
        CoroutineScope(Dispatchers.IO).launch {
            val db = AppDatabase.getDatabase(this@NotificationActivity)
            val invitation = db.pendingInvitationDao().getInvitation(currentUserEmail, code)

            withContext(Dispatchers.Main) {
                if (invitation != null) {
                    joinGroupInDb(db, invitation)
                    dialog.dismiss()

                    // 가계부 페이지(GroupLedgerActivity)로 이동
                    val intent = Intent(this@NotificationActivity, AccountBookActivity::class.java)
                    intent.putExtra("GROUP_ID", invitation.groupId)
                    startActivity(intent)
                } else {
                    Toast.makeText(this@NotificationActivity, "유효하지 않은 코드입니다.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private suspend fun joinGroupInDb(db: AppDatabase, invitation: PendingInvitation) {
        withContext(Dispatchers.IO) {
            db.groupMemberDao().insert(GroupMember(invitation.groupId, currentUserEmail))
            db.pendingInvitationDao().delete(invitation)
        }
    }
}