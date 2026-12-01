package com.duckduckgo.app.automation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.duckduckgo.common.ui.compose.theme.DuckDuckGoTheme

@Composable
fun AutomationRunningScreen(
    config: AutomationConfig,
    onFinished: (Int) -> Unit,
    onAddNewDataRequested: () -> Unit,
    onCancel: () -> Unit,
) {
    val displayGroup = config.groupNames.joinToString(", ")
    val fraction = if (config.targetRepeatCount <= 0) 0f
    else (AutomationEngine.hudCompleted.toFloat() / config.targetRepeatCount.toFloat()).coerceIn(0f, 1f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DuckDuckGoTheme.colors.backgrounds.background)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(28.dp))

        Text(
            text = "Running Automation",
            color = DuckDuckGoTheme.colors.text.primary,
            fontFamily = VarelaRound,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Sit back, your forms are being filled",
            color = DuckDuckGoTheme.colors.text.secondary,
            fontFamily = VarelaRound,
            fontSize = 13.sp,
        )

        Spacer(Modifier.height(32.dp))

        // ---- progress ring ----
        Box(modifier = Modifier.size(196.dp), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(
                progress = { 1f },
                modifier = Modifier.fillMaxSize(),
                color = AutoUi.accent.copy(alpha = 0.14f),
                strokeWidth = 14.dp,
                trackColor = Color.Transparent,
                strokeCap = StrokeCap.Round,
            )
            CircularProgressIndicator(
                progress = { fraction },
                modifier = Modifier.fillMaxSize(),
                color = AutoUi.accent,
                strokeWidth = 14.dp,
                trackColor = Color.Transparent,
                strokeCap = StrokeCap.Round,
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "${AutomationEngine.hudCompleted} / ${config.targetRepeatCount}",
                    color = DuckDuckGoTheme.colors.text.primary,
                    fontFamily = VarelaRound,
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "completed",
                    color = DuckDuckGoTheme.colors.text.secondary,
                    fontFamily = VarelaRound,
                    fontSize = 13.sp,
                )
            }
        }

        Spacer(Modifier.height(32.dp))

        // ---- details ----
        val cardShape = RoundedCornerShape(AutoUi.cardRadius)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(cardShape)
                .background(DuckDuckGoTheme.colors.backgrounds.surface, cardShape)
                .border(1.dp, AutoUi.hairline(), cardShape)
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            DetailRow("Target", config.targetUrl)
            DetailRow("Data pools", displayGroup)
            val status = AutomationEngine.hudStatus
            if (status.isNotBlank()) DetailRow("Status", status)
        }

        if (AutomationEngine.hudState == AutomationState.WAITING_DATA_EXHAUSTED) {
            Spacer(Modifier.height(16.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(cardShape)
                    .background(AutoUi.danger.copy(alpha = 0.12f), cardShape)
                    .border(1.dp, AutoUi.danger.copy(alpha = 0.35f), cardShape)
                    .padding(18.dp),
            ) {
                Text(
                    text = "Data exhausted",
                    color = AutoUi.danger,
                    fontFamily = VarelaRound,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "All selected recurring groups are empty. Add more data to continue.",
                    color = DuckDuckGoTheme.colors.text.primary,
                    fontFamily = VarelaRound,
                    fontSize = 14.sp,
                )
            }
            Spacer(Modifier.height(16.dp))
            DdgPrimaryButton(text = "Add New Data", onClick = onAddNewDataRequested)
        }

        Spacer(Modifier.weight(1f))
        Spacer(Modifier.height(32.dp))

        DdgSecondaryButton(text = "Stop Automation", onClick = onCancel)
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            text = label,
            color = DuckDuckGoTheme.colors.text.secondary,
            fontFamily = VarelaRound,
            fontSize = 13.sp,
        )
        Spacer(Modifier.width(16.dp))
        Text(
            text = value,
            color = DuckDuckGoTheme.colors.text.primary,
            fontFamily = VarelaRound,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.End,
            maxLines = 4,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
    }
}