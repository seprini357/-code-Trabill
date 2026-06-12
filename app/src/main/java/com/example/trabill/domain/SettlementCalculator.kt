package com.example.trabill.domain

import com.example.trabill.data.model.Expense
import com.example.trabill.data.model.User
import kotlin.math.min

class SettlementCalculator {
    fun calculate(expenses: List<Expense>, members: List<User>): List<SettlementResult> {
        if (expenses.isEmpty() || members.isEmpty()) return emptyList()

        val totalAmount = expenses.sumOf { it.amount }
        val amountPerPerson = totalAmount / members.size

        // 각 멤버별 잔액 계산 (낸 돈 - 써야할 돈)
        // 결과가 (+)면 받을 돈이 있는 사람, (-)면 보낼 돈이 있는 사람
        val balanceMap = members.associate { it.nickname to 0L }.toMutableMap()

        // 낸 돈 합산
        expenses.forEach { expense ->
            val payer = members.find { it.email == expense.payerId }?.nickname ?: "알 수 없음"
            balanceMap[payer] = (balanceMap[payer] ?: 0L) + expense.amount
        }

        // 잔액 계산 (낸 돈 - 평균)
        val debtors = mutableListOf<Pair<String, Long>>()   // 보낼 사람
        val creditors = mutableListOf<Pair<String, Long>>() // 받을 사람

        balanceMap.forEach { (name, totalPaid) ->
            val balance = totalPaid - amountPerPerson
            if (balance < 0) debtors.add(name to -balance)
            else if (balance > 0) creditors.add(name to balance)
        }

        val results = mutableListOf<SettlementResult>()
        var dIdx = 0
        var cIdx = 0

        val mutableDebtors = debtors.map { it.first to it.second }.toMutableList()
        val mutableCreditors = creditors.map { it.first to it.second }.toMutableList()

        // 매칭 알고리즘
        while (dIdx < mutableDebtors.size && cIdx < mutableCreditors.size) {
            val d = mutableDebtors[dIdx]
            val c = mutableCreditors[cIdx]
            val amount = min(d.second, c.second)

            val receiverUser = members.find { it.nickname == c.first }
            results.add(SettlementResult(
                senderName = d.first,
                receiverName = c.first,
                amount = amount,
                receiverAccount = receiverUser?.accountNumber ?: "계좌 정보 없음"
            ))

            mutableDebtors[dIdx] = d.first to d.second - amount
            mutableCreditors[cIdx] = c.first to c.second - amount

            if (mutableDebtors[dIdx].second == 0L) dIdx++
            if (mutableCreditors[cIdx].second == 0L) cIdx++
        }
        return results
    }
}
