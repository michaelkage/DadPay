package com.dadpay.telecom

import com.dadpay.models.BankType
import com.dadpay.models.TransactionMode

object UssdEngine {
    const val BUY_DATA = "*737*4#"
    const val CHECK_BALANCE = "*737*6*1#"
    const val KUDA_BANK_CODE = "416"

    fun transferToGtBank(amount: String, accountNumber: String): String {
        validateAmount(amount)
        validateAccountNumber(accountNumber)
        return "*737*1*$amount*$accountNumber#"
    }

    fun transferToOtherBank(amount: String, accountNumber: String): String {
        validateAmount(amount)
        validateAccountNumber(accountNumber)
        return "*737*2*$amount*$accountNumber#"
    }

    fun topUpKuda(amount: String): String {
        validateAmount(amount)
        return "*737*50*$amount*$KUDA_BANK_CODE#"
    }

    fun buildTransaction(
        mode: TransactionMode,
        amount: String,
        accountNumber: String? = null
    ): String = when (mode) {
        TransactionMode.GTBANK_TRANSFER -> transferToGtBank(
            amount,
            requireNotNull(accountNumber) { "GTBank account number is required." }
        )
        TransactionMode.OTHER_BANK_TRANSFER -> transferToOtherBank(
            amount,
            requireNotNull(accountNumber) { "Other-bank account number is required." }
        )
        TransactionMode.KUDA_TOPUP -> topUpKuda(amount)
    }

    fun modeForBank(bankType: BankType): TransactionMode = when (bankType) {
        BankType.GTBANK -> TransactionMode.GTBANK_TRANSFER
        BankType.OTHER_BANK -> TransactionMode.OTHER_BANK_TRANSFER
    }

    private fun validateAmount(amount: String) {
        require(amount.matches(Regex("^[0-9]{1,9}$"))) {
            "Enter an amount using digits only."
        }
        require(amount.toLongOrNull()?.let { it > 0L } == true) {
            "Amount must be greater than zero."
        }
    }

    private fun validateAccountNumber(accountNumber: String) {
        require(accountNumber.matches(Regex("^[0-9]{10}$"))) {
            "Account number must contain exactly 10 digits."
        }
    }
}
