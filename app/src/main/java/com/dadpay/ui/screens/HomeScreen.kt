package com.dadpay.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dadpay.telecom.UssdEngine
import com.dadpay.models.SimInfo
import com.dadpay.ui.components.BigOutlinedButton
import com.dadpay.ui.components.DashboardActionCard
import com.dadpay.ui.components.ServiceStatusCard
import com.dadpay.ui.components.DataBalanceShortcutsCard
import com.dadpay.ui.theme.DadPayCharcoal
import com.dadpay.ui.theme.DadPayOrange
import com.dadpay.ui.theme.DadPayPurple

@Composable
fun HomeScreen(
    onSetup: () -> Unit,
    onSendMoney: () -> Unit,
    onTopUpKuda: () -> Unit,
    sims: List<SimInfo>,
    preferredSimId: Int?,
    onDial: (String) -> Unit,
    onDialOnSim: (String, Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Hello, Dad",
                modifier = Modifier.weight(1f),
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = DadPayCharcoal
            )
            BigOutlinedButton(
                text = "⚙ SETUP",
                onClick = onSetup,
                modifier = Modifier.width(132.dp),
                height = 56
            )
        }

        ServiceStatusCard(
            preferredSimId = preferredSimId,
            onCheckGtBank = { onDial("*737#") }
        )

        DataBalanceShortcutsCard(
            sims = sims,
            onDialOnSim = onDialOnSim
        )

        DashboardActionCard(
            title = "SEND MONEY",
            subtitle = "Transfer to a saved person or new account",
            onClick = onSendMoney,
            color = DadPayOrange,
            height = 110
        )

        DashboardActionCard(
            title = "BUY DATA",
            subtitle = "Open GTBank data menu",
            onClick = { onDial(UssdEngine.BUY_DATA) },
            color = DadPayCharcoal,
            height = 88,
            outlined = true
        )

        DashboardActionCard(
            title = "TOP UP KUDA",
            subtitle = "Add money to your Kuda account",
            onClick = onTopUpKuda,
            color = DadPayPurple,
            height = 88
        )

        DashboardActionCard(
            title = "CHECK BALANCE",
            subtitle = "Check your GTBank account balance",
            onClick = { onDial(UssdEngine.CHECK_BALANCE) },
            color = DadPayCharcoal,
            height = 88,
            outlined = true
        )
    }
}
