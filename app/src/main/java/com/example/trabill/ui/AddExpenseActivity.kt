package com.example.trabill.ui

import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.trabill.data.model.AppDatabase
import com.example.trabill.data.model.Expense
import com.example.trabill.databinding.ActivityAddExpenseBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AddExpenseActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddExpenseBinding
    private var selectedImageUri: Uri? = null
    private var groupId: Int = -1

    // 이미지 선택을 위한 Launcher
    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            selectedImageUri = it
            binding.ivReceipt.setImageURI(it)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddExpenseBinding.inflate(layoutInflater)
        setContentView(binding.root)

        groupId = intent.getIntExtra("GROUP_ID", -1)

        binding.btnBack.setOnClickListener { finish() }

        // 이미지 클릭 시 갤러리 열기
        binding.btnPickImage.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        // 추가하기 버튼 클릭
        binding.btnAddExpense.setOnClickListener {
            saveExpense()
        }
    }

    private fun saveExpense() {
        val amountStr = binding.etAmount.text.toString()
        val memo = binding.etMemo.text.toString()

        if (amountStr.isEmpty() || memo.isEmpty()) {
            Toast.makeText(this, "금액과 메모를 입력해주세요.", Toast.LENGTH_SHORT).show()
            return
        }

        val expense = Expense(
            groupId = groupId,
            payerId = "user@example.com",
            amount = amountStr.toLong(),
            memo = memo,
            imageUri = selectedImageUri?.toString()
        )

        CoroutineScope(Dispatchers.IO).launch {
            AppDatabase.getDatabase(this@AddExpenseActivity).expenseDao().insert(expense)
            runOnUiThread {
                Toast.makeText(this@AddExpenseActivity, "비용이 추가되었습니다.", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }
}