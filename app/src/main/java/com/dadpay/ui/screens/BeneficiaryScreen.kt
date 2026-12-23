package com.dadpay.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dadpay.models.BankType
import com.dadpay.models.Beneficiary
import com.dadpay.ui.components.BackHeader
import com.dadpay.ui.components.BigActionButton
import com.dadpay.ui.theme.DadPayCharcoal
import com.dadpay.ui.theme.DadPayWhite

@Composable
fun BeneficiaryScreen(
    beneficiaries: List<Beneficiary>,
    onBack: () -> Unit,
    onNewRecipient: () -> Unit,
    onSelect: (Beneficiary) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        BackHeader(title = "Send Money", onBack = onBack)
        BigActionButton(
            text = "+ NEW PERSON / ACCOUNT",
            onClick = onNewRecipient,
            height = 80
        )

        if (beneficiaries.isEmpty()) {
            Text(
                text = "No saved people yet. Add a person or account to continue.",
                fontSize = 21.sp,
                color = DadPayCharcoal,
                modifier = Modifier.padding(top = 12.dp)
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.weight(1f).fillMaxWidth()
            ) {
                items(beneficiaries, key = { it.id }) { beneficiary ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 84.dp)
                            .clickable { onSelect(beneficiary) },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = DadPayWhite),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(
                                horizontal = 18.dp,
                                vertical = 16.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = beneficiary.name,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = DadPayCharcoal
                            )
                            val bankLabel = if (beneficiary.bankType == BankType.GTBANK) {
                                "GTBank"
                            } else {
                                "Other Bank"
                            }
                            Text(
                                text = bankLabel + "  •  " + formatAccountNumber(beneficiary.accountNumber),
                                fontSize = 18.sp,
                                color = DadPayCharcoal
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun formatAccountNumber(accountNumber: String): String {
    if (accountNumber.length != 10) return accountNumber
    return accountNumber.substring(0, 4) + " " +
        accountNumber.substring(4, 7) + " " +
        accountNumber.substring(7, 10)
}
