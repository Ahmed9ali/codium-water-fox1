package com.duckduckgo.app.automation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.duckduckgo.common.ui.compose.theme.DuckDuckGoTheme
import com.duckduckgo.mobile.android.R.drawable

@Composable
fun AutomationHomeScreen(
    onBack: () -> Unit,
    onMyDataClick: () -> Unit,
    onAddDataClick: () -> Unit,
    onMyScriptsClick: () -> Unit,
    onGroupClick: (String) -> Unit,
    onViewLogsClick: () -> Unit,
) {
    val groups = VaultRepository.groups.value
    val scripts = AutomationScriptRepository.allScripts()
    val latestScripts = AutomationScriptRepository.scripts.value.sortedByDescending { it.createdAt }.take(3)

    val totalUnused = groups.sumOf { it.unusedCount }
    val totalUsed = groups.sumOf { it.usedCount }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DuckDuckGoTheme.colors.backgrounds.background),
    ) {
        AutomationTopBar(
            title = "Automation",
            subtitle = "Fill forms in one tap",
            onBack = onBack,
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
            // ---- hero ----
            val heroShape = RoundedCornerShape(28.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(heroShape)
                    .background(AutoUi.gradient, heroShape)
                    .padding(22.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.22f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = painterResource(drawable.ic_automation_24),
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(26.dp),
                        )
                    }
                    Spacer(Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Fill Forms Automatically",
                            color = Color.White,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = VarelaRound,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Record once, then run with fresh data every time.",
                            color = Color.White.copy(alpha = 0.88f),
                            fontSize = 13.sp,
                            fontFamily = VarelaRound,
                        )
                    }
                }
                Spacer(Modifier.height(20.dp))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color.White)
                        .clickable(onClick = onAddDataClick)
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        painter = painterResource(drawable.ic_add_24),
                        contentDescription = null,
                        tint = AutoUi.accentDeep,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Add Data",
                        color = AutoUi.accentDeep,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = VarelaRound,
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            // ---- stats ----
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                StatCard("${groups.size}", "Groups", AutoUi.accent, Modifier.weight(1f))
                StatCard("$totalUnused", "Unused", AutoUi.sky, Modifier.weight(1f))
                StatCard("$totalUsed", "Used", AutoUi.sand, Modifier.weight(1f))
            }

            Spacer(Modifier.height(26.dp))

            SectionTitle("Quick Actions", "Manage your saved data and scripts")
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                QuickActionCard(
                    title = "My Data",
                    subtitle = "${groups.size} saved groups",
                    iconRes = drawable.ic_bookmarks_24,
                    tint = AutoUi.accent,
                    modifier = Modifier.weight(1f),
                    onClick = onMyDataClick,
                )
                QuickActionCard(
                    title = "My Scripts",
                    subtitle = "${scripts.size} saved",
                    iconRes = drawable.ic_automation_24,
                    tint = AutoUi.sky,
                    modifier = Modifier.weight(1f),
                    onClick = onMyScriptsClick,
                )
            }

            // ---- latest scripts ----
            if (latestScripts.isNotEmpty()) {
                Spacer(Modifier.height(26.dp))
                SectionTitle("Latest Scripts", "Your newest recordings")
                Spacer(Modifier.height(12.dp))
                latestScripts.forEach { script ->
                    ListCard(onClick = onMyScriptsClick) {
                        AutoLetterTile(letter = script.host.ifBlank { script.name }, size = 40.dp)
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = script.name,
                                color = DuckDuckGoTheme.colors.text.primary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = VarelaRound,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${script.host} · ${script.steps.size} steps",
                                color = DuckDuckGoTheme.colors.text.secondary,
                                fontSize = 12.sp,
                                fontFamily = VarelaRound,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }
            }

            // ---- groups ----
            if (groups.isNotEmpty()) {
                Spacer(Modifier.height(26.dp))
                SectionTitle("Pinned & Recent Groups", "Tap a group to inspect entries or launch automation")
                Spacer(Modifier.height(12.dp))

                groups.take(5).forEach { group ->
                    ListCard(onClick = { onGroupClick(group.name) }) {
                        AutoIconTile(iconRes = drawable.ic_bookmarks_24, size = 40.dp)
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = group.name,
                                color = DuckDuckGoTheme.colors.text.primary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = VarelaRound,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${group.unusedCount} available · ${group.usedCount} used",
                                color = DuckDuckGoTheme.colors.text.secondary,
                                fontSize = 12.sp,
                                fontFamily = VarelaRound,
                            )
                        }
                        DdgStatusBadge(
                            text = if (group.unusedCount > 0) "Ready" else "Empty",
                            isPositive = group.unusedCount > 0,
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                }
            }
            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
private fun SectionTitle(title: String, subtitle: String) {
    Text(
        text = title,
        color = DuckDuckGoTheme.colors.text.primary,
        fontSize = 17.sp,
        fontWeight = FontWeight.Bold,
        fontFamily = VarelaRound,
    )
    Spacer(Modifier.height(2.dp))
    Text(
        text = subtitle,
        color = DuckDuckGoTheme.colors.text.secondary,
        fontSize = 12.sp,
        fontFamily = VarelaRound,
    )
}

@Composable
private fun ListCard(onClick: () -> Unit, content: @Composable RowScope.() -> Unit) {
    val shape = RoundedCornerShape(AutoUi.cardRadius)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(DuckDuckGoTheme.colors.backgrounds.surface, shape)
            .border(1.dp, AutoUi.hairline(), shape)
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

@Composable
private fun StatCard(value: String, label: String, tint: Color, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(AutoUi.cardRadius)
    Column(
        modifier = modifier
            .clip(shape)
            .background(DuckDuckGoTheme.colors.backgrounds.surface, shape)
            .border(1.dp, AutoUi.hairline(), shape)
            .padding(vertical = 16.dp, horizontal = 14.dp),
    ) {
        AutoDot(color = tint, size = 10.dp)
        Spacer(Modifier.height(10.dp))
        Text(
            text = value,
            color = DuckDuckGoTheme.colors.text.primary,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = VarelaRound,
        )
        Text(
            text = label,
            color = DuckDuckGoTheme.colors.text.secondary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            fontFamily = VarelaRound,
        )
    }
}

@Composable
private fun QuickActionCard(
    title: String,
    subtitle: String,
    iconRes: Int,
    tint: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(AutoUi.cardRadius)
    Column(
        modifier = modifier
            .clip(shape)
            .background(DuckDuckGoTheme.colors.backgrounds.surface, shape)
            .border(1.dp, AutoUi.hairline(), shape)
            .clickable(onClick = onClick)
            .padding(16.dp),
    ) {
        AutoIconTile(iconRes = iconRes, size = 44.dp, tint = tint)
        Spacer(Modifier.height(14.dp))
        Text(
            text = title,
            color = DuckDuckGoTheme.colors.text.primary,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = VarelaRound,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = subtitle,
            color = DuckDuckGoTheme.colors.text.secondary,
            fontSize = 12.sp,
            fontFamily = VarelaRound,
        )
    }
}