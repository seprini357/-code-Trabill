package com.example.trabill.ui

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.trabill.data.model.AppDatabase
import com.example.trabill.data.model.User
import com.example.trabill.databinding.ActivityMemberManagementBinding
import com.example.trabill.databinding.DialogInviteMemberBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MemberManagementActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMemberManagementBinding
    private val members = mutableListOf<User>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMemberManagementBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 가계부 페이지에서 전달받은 그룹 이름 설정
        val groupName = intent.getStringExtra("GROUP_NAME") ?: "그룹 이름"
        binding.tvGroupName.text = groupName

        binding.btnBack.setOnClickListener { finish() }

        // 초대하기 버튼 클릭 시 팝업 띄우기
        binding.btnInvite.setOnClickListener {
            showInviteDialog()
        }
        binding.btnEdit.setOnClickListener {
            showDeleteMemberDialog()
        }
    }

    private fun showInviteDialog() {
        val dialogBinding = DialogInviteMemberBinding.inflate(LayoutInflater.from(this))
        val dialog = AlertDialog.Builder(this)
            .setView(dialogBinding.root)
            .create()

        // 팝업 배경을 투명하게 해서 커스텀 디자인(둥근 모서리 등)이 잘 보이게 함
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        dialogBinding.btnCancel.setOnClickListener { dialog.dismiss() }

        dialogBinding.btnConfirm.setOnClickListener {
            val email = dialogBinding.etInviteEmail.text.toString()
            if (email.isNotEmpty()) {
                inviteMember(email)
                dialog.dismiss()
            } else {
                Toast.makeText(this, "이메일을 입력해주세요.", Toast.LENGTH_SHORT).show()
            }
        }

        dialog.show()
    }

    private fun inviteMember(email: String) {
        CoroutineScope(Dispatchers.IO).launch {
            val db = AppDatabase.getDatabase(this@MemberManagementActivity)
            // 1. DB에서 해당 이메일을 가진 유저가 있는지 검색
            val user = db.userDao().getUserByEmail(email)

            withContext(Dispatchers.Main) {
                if (user != null) {
                    // 2. 리스트에 추가 (실제로는 서버/DB의 그룹-유저 매핑 테이블에 저장해야 함)
                    members.add(user)
                    updateMemberListUI()
                    Toast.makeText(this@MemberManagementActivity, "${user.nickname}님을 초대했습니다.", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this@MemberManagementActivity, "존재하지 않는 사용자입니다.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
    private fun showDeleteMemberDialog() {
        if (members.isEmpty()) {
            Toast.makeText(this, "삭제할 멤버가 없습니다.", Toast.LENGTH_SHORT).show()
            return
        }

        val memberNames = members.map { "${it.nickname} (${it.email})" }.toTypedArray()

        AlertDialog.Builder(this)
            .setTitle("삭제할 멤버 선택")
            .setItems(memberNames) { _, which ->
                val selectedMember = members[which]

                AlertDialog.Builder(this)
                    .setTitle("멤버 삭제")
                    .setMessage("${selectedMember.nickname}님을 삭제하시겠습니까?")
                    .setPositiveButton("삭제") { _, _ ->
                        members.removeAt(which)
                        updateMemberListUI()
                        Toast.makeText(this, "${selectedMember.nickname}님이 삭제되었습니다.", Toast.LENGTH_SHORT).show()
                    }
                    .setNegativeButton("취소", null)
                    .show()
            }
            .show()
    }

    private fun updateMemberListUI() {
        binding.tvMemberCount.text = "멤버 ${members.size}명"

    }
}