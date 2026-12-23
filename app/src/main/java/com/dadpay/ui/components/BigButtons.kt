package com.dadpay.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dadpay.ui.theme.DadPayBorder
import com.dadpay.ui.theme.DadPayCharcoal
import com.dadpay.ui.theme.DadPayEmerald
import com.dadpay.ui.theme.DadPayOrange
import com.dadpay.ui.theme.DadPayPurple
import com.dadpay.ui.theme.DadPayWhite

@Composable
fun BigActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = DadPayOrange,
    height: Int = 88,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.fillMaxWidth().heightIn(min = height.dp),
        shape = RoundedCornerShape(18.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = color,
            contentColor = DadPayWhite,
            disabledContainerColor = Color(0xFFBDBDBD),
            disabledContentColor = Color(0xFF444444)
        ),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            horizontal = 20.dp,
            vertical = 18.dp
        )
    ) {
        Text(
            text = text,
            fontSize = 25.sp,
            lineHeight = 31.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun BigOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    height: Int = 88,
    selected: Boolean = false
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().heightIn(min = height.dp),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(
            width = if (selected) 3.dp else 2.dp,
            color = if (selected) DadPayOrange else DadPayBorder
        ),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (selected) Color(0xFFFFF0E8) else DadPayWhite,
            contentColor = DadPayCharcoal
        ),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp)
    ) {
        Text(
            text = text,
            fontSize = 23.sp,
            lineHeight = 28.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun DashboardActionCard(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color,
    height: Int = 88,
    outlined: Boolean = false
) {
    if (outlined) {
        OutlinedButton(
            onClick = onClick,
            modifier = modifier.fillMaxWidth().heightIn(min = height.dp),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(2.dp, DadPayBorder),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = DadPayWhite,
                contentColor = DadPayCharcoal
            ),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                horizontal = 22.dp,
                vertical = 14.dp
            )
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.Center
            ) {
                Text(title, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text(subtitle, fontSize = 18.sp, lineHeight = 23.sp)
            }
        }
    } else {
        Button(
            onClick = onClick,
            modifier = modifier.fillMaxWidth().heightIn(min = height.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = color,
                contentColor = DadPayWhite
            ),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                horizontal = 22.dp,
                vertical = 14.dp
            )
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.Center
            ) {
                Text(title, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                Text(subtitle, fontSize = 18.sp, lineHeight = 23.sp)
            }
        }
    }
}

@Composable
fun BackHeader(
    title: String,
    onBack: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        BigOutlinedButton(
            text = "← BACK",
            onClick = onBack,
            modifier = Modifier.weight(1f),
            height = 76
        )
        Text(
            text = title,
            modifier = Modifier.weight(1.4f),
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = DadPayCharcoal
        )
    }
}
