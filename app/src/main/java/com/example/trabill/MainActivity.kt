package com.example.trabill

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.trabill.databinding.ActivityMainBinding
import com.example.trabill.ui.NotificationActivity
import com.example.trabill.ui.group.GroupListActivity // 이 경로는 실제 만드실 패키지명에 맞게 조정하세요
import kotlin.jvm.java

class MainActivity : AppCompatActivity() {

    // 1. ViewBinding 선언으로 findViewById 에러 방지
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // 2. 바인딩 초기화
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 시스템 바 패딩 설정 (기존 에러 방지용)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // 3. 버튼 클릭 리스너 설정
        setupClickListeners()
    }

    private fun setupClickListeners() {
        // '다같이 여행해요' 버튼 클릭 시 (이미지의 두 번째 화면인 그룹 리스트로 이동)
        binding.btnTogether.setOnClickListener {
            val intent = Intent(this, GroupListActivity::class.java)
            startActivity(intent)
        }

        binding.navHome.setOnClickListener {
        }

        // 3. 하단 네비게이션: 알림 아이콘 클릭 시 (알림 화면으로 이동)
        binding.navNotification.setOnClickListener {
            val intent = Intent(this, NotificationActivity::class.java)
            // 화면 스택이 쌓이지 않도록 기존 화면을 앞으로 가져오는 플래그 추가
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            startActivity(intent)
        }

        // '나혼자 여행해요' 버튼 클릭 시
        binding.btnAlone.setOnClickListener {
        }
    }
}