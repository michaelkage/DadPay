package com.dadpay.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dadpay.models.TransactionMode
import com.dadpay.ui.components.BackHeader
import com.dadpay.ui.components.BigActionButton
import com.dadpay.ui.components.BigOutlinedButton
import com.dadpay.ui.theme.DadPayCharcoal
import com.dadpay.ui.theme.DadPayEmerald
import java.text.NumberFormat
import java.util.Locale

@Composable
fun AmountScreen(
    mode: TransactionMode,
    accountNumber: String?,
    recipientName: String?,
    bankLabel: String?,
    onBack: () -> Unit,
    onDial: (String) -> Unit
) {
    var amountDigits by rememberSaveable { mutableStateOf("") }
    val formattedAmount = amountDigits.toLongOrNull()?.let {
        NumberFormat.getIntegerInstance(Locale.US).format(it)
    }.orEmpty()
    val header = if (mode == TransactionMode.KUDA_TOPUP) {
        "Top Up Kuda Account"
    } else {
        "Sending to " + (recipientName?.takeIf { it.isNotBlank() } ?: "new account")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        BackHeader(title = "Amount", onBack = onBack)

        Text(
            text = header,
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold,
            color = DadPayCharcoal
        )
        if (mode != TransactionMode.KUDA_TOPUP) {
            Text(
                text = (bankLabel ?: "Bank") + "  •  " + (accountNumber ?: ""),
                fontSize = 19.sp,
                color = DadPayCharcoal
            )
        }

        Text(
            text = "AMOUNT",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = DadPayCharcoal
        )
        OutlinedTextField(
            value = formattedAmount,
            onValueChange = { input ->
                amountDigits = input.filter(Char::isDigit).take(9)
            },
            modifier = Modifier.fillMaxWidth().heightIn(min = 88.dp),
            textStyle = androidx.compose.ui.text.TextStyle(
                fontSize = 42.sp,
                fontWeight = FontWeight.ExtraBold,
                color = DadPayCharcoal
            ),
            singleLine = true,
            prefix = {
                Text("₦", fontSize = 36.sp, fontWeight = FontWeight.Bold)
            },
            placeholder = { Text("0", fontSize = 42.sp) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )

        Text(
            text = "QUICK AMOUNTS",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = DadPayCharcoal
        )

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickAmountButton("₦1,000", "1000", Modifier.weight(1f)) { amountDigits = it }
                QuickAmountButton("₦2,000", "2000", Modifier.weight(1f)) { amountDigits = it }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickAmountButton("₦5,000", "5000", Modifier.weight(1f)) { amountDigits = it }
                QuickAmountButton("₦10,000", "10000", Modifier.weight(1f)) { amountDigits = it }
            }
        }

        BigActionButton(
            text = "DIAL NOW",
            onClick = { onDial(amountDigits) },
            modifier = Modifier.padding(top = 4.dp),
            color = DadPayEmerald,
            height = 88,
            enabled = amountDigits.toLongOrNull()?.let { it > 0L } == true
        )
    }
}

@Composable
private fun QuickAmountButton(
    label: String,
    value: String,
    modifier: Modifier,
    onSelect: (String) -> Unit
) {
    BigOutlinedButton(
        text = label,
        onClick = { onSelect(value) },
        modifier = modifier,
        height = 64
    )
}
