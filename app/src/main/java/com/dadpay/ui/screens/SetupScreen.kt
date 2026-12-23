package com.dadpay.ui.screens

import androidx.compose.foundation.clickable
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
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dadpay.models.BankType
import com.dadpay.models.Beneficiary
import com.dadpay.models.SimInfo
import com.dadpay.ui.components.BackHeader
import com.dadpay.ui.components.BigActionButton
import com.dadpay.ui.components.BigOutlinedButton
import com.dadpay.ui.theme.DadPayCharcoal
import com.dadpay.ui.theme.DadPaySuccess

@Composable
fun SetupScreen(
    callPermissionGranted: Boolean,
    phoneStatePermissionGranted: Boolean,
    sims: List<SimInfo>,
    preferredSimId: Int?,
    beneficiaries: List<Beneficiary>,
    onBack: () -> Unit,
    onRequestPermissions: () -> Unit,
    onSelectSim: (Int) -> Unit,
    onAddBeneficiary: (String, String, BankType) -> Unit,
    onDeleteBeneficiary: (String) -> Unit
) {
    var newName by rememberSaveable { mutableStateOf("") }
    var newAccount by rememberSaveable { mutableStateOf("") }
    var newBank by rememberSaveable { mutableStateOf(BankType.GTBANK) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        BackHeader(title = "Setup", onBack = onBack)

        Text("PHONE PERMISSIONS", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text(
            text = "Make calls: " + if (callPermissionGranted) "Allowed" else "Not allowed",
            fontSize = 20.sp,
            color = if (callPermissionGranted) DadPaySuccess else DadPayCharcoal
        )
        Text(
            text = "Read SIM details: " + if (phoneStatePermissionGranted) "Allowed" else "Not allowed",
            fontSize = 20.sp,
            color = if (phoneStatePermissionGranted) DadPaySuccess else DadPayCharcoal
        )
        BigActionButton(
            text = "REQUEST PHONE PERMISSIONS",
            onClick = onRequestPermissions,
            height = 76
        )

        Text("CHOOSE GTBANK SIM", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        if (sims.isEmpty()) {
            Text("Grant SIM permission to display active SIM cards.", fontSize = 19.sp)
        } else {
            sims.forEach { sim ->
                val isSelected = preferredSimId == sim.subscriptionId
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 76.dp)
                        .semantics {
                            contentDescription = sim.displayName
                            selected = isSelected
                            role = Role.RadioButton
                        }
                        .clickable { onSelectSim(sim.subscriptionId) }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = isSelected,
                        onClick = null
                    )
                    Text(
                        text = sim.displayName,
                        modifier = Modifier.weight(1f),
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            BigOutlinedButton(
                text = "USE PHONE DEFAULT",
                onClick = { onSelectSim(-1) },
                height = 76,
                selected = preferredSimId == null
            )
        }

        Text("ADD A SAVED PERSON", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        OutlinedTextField(
            value = newName,
            onValueChange = { newName = it.take(40) },
            modifier = Modifier.fillMaxWidth().heightIn(min = 76.dp),
            singleLine = true,
            textStyle = androidx.compose.ui.text.TextStyle(fontSize = 21.sp),
            placeholder = { Text("Name", fontSize = 20.sp) }
        )
        OutlinedTextField(
            value = newAccount,
            onValueChange = { newAccount = it.filter(Char::isDigit).take(10) },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 76.dp)
                .semantics { contentDescription = "Saved person's 10 digit bank account number" },
            singleLine = true,
            textStyle = androidx.compose.ui.text.TextStyle(fontSize = 24.sp),
            placeholder = { Text("10-digit account number", fontSize = 20.sp) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            BigOutlinedButton(
                text = "GTBANK",
                onClick = { newBank = BankType.GTBANK },
                modifier = Modifier.weight(1f),
                height = 76,
                selected = newBank == BankType.GTBANK
            )
            BigOutlinedButton(
                text = "OTHER BANK",
                onClick = { newBank = BankType.OTHER_BANK },
                modifier = Modifier.weight(1f),
                height = 76,
                selected = newBank == BankType.OTHER_BANK
            )
        }
        BigActionButton(
            text = "SAVE PERSON",
            onClick = {
                onAddBeneficiary(newName.trim(), newAccount, newBank)
                newName = ""
                newAccount = ""
            },
            height = 76,
            enabled = newName.isNotBlank() && newAccount.length == 10
        )

        Text("SAVED PEOPLE", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        if (beneficiaries.isEmpty()) {
            Text("No saved people.", fontSize = 19.sp)
        } else {
            beneficiaries.forEach { person ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(person.name, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                        Text(person.accountNumber, fontSize = 18.sp)
                    }
                    BigOutlinedButton(
                        text = "DELETE",
                        onClick = { onDeleteBeneficiary(person.id) },
                        modifier = Modifier.weight(0.8f),
                        height = 76
                    )
                }
            }
        }
    }
}
