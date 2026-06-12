package com.example.trabill.ui.auth

import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.trabill.data.model.AppDatabase
import com.example.trabill.data.model.User
import com.example.trabill.databinding.ActivitySignUpBinding
import com.example.trabill.repository.AuthRepository

class SignUpActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySignUpBinding

    // ViewModel 초기화
    private val viewModel: AuthViewModel by viewModels {
        AuthViewModelFactory(AuthRepository(AppDatabase.getDatabase(this).userDao()))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySignUpBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener {
            finish()
        }

        setupEventListeners()
        observeViewModel()
    }

    private fun setupEventListeners() {
        binding.btnSignUp.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val nickname = binding.etNickname.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()
            val accountNumber = binding.etAccountNumber.text.toString().trim()

            // 입력 유효성 검사
            if (email.isEmpty() || nickname.isEmpty() || password.isEmpty() || accountNumber.isEmpty()) {
                Toast.makeText(this, "모든 정보를 입력해주세요.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // User 객체 생성 및 회원가입 요청
            val newUser = User(
                email = email,
                nickname = nickname,
                password = password,
                accountNumber = accountNumber
            )
            viewModel.signUp(newUser)
        }
    }

    private fun observeViewModel() {
        viewModel.authState.observe(this) { isSuccess ->
            if (isSuccess) {
                Toast.makeText(this, "회원가입 성공! 로그인해주세요.", Toast.LENGTH_SHORT).show()
                finish() // 현재 화면 종료 (로그인 화면으로 돌아감)
            } else {
                Toast.makeText(this, "이미 존재하는 이메일입니다.", Toast.LENGTH_SHORT).show()
            }
        }
    }
}