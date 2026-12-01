package com.duckduckgo.app.automation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.duckduckgo.app.browser.R
import com.duckduckgo.common.ui.compose.theme.DuckDuckGoTheme
import com.duckduckgo.mobile.android.R.drawable

@Composable
fun MyScriptsScreen(
    onBack: () -> Unit,
    onScriptClick: (String) -> Unit,
) {
    var scriptToDelete by remember { mutableStateOf<String?>(null) }
    var scriptToRename by remember { mutableStateOf<String?>(null) }
    var renameInput by remember { mutableStateOf("") }
    var overflowMenuFor by remember { mutableStateOf<String?>(null) }

    // newest first: the script you just recorded is always on top
    val scripts = AutomationScriptRepository.scripts.value.sortedByDescending { it.createdAt }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DuckDuckGoTheme.colors.backgrounds.background),
    ) {
        AutomationTopBar(
            title = "My Scripts",
            subtitle = if (scripts.isEmpty()) "Nothing recorded yet" else "${scripts.size} saved · newest first",
            onBack = onBack,
        )

        if (scripts.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                AutoIconTile(iconRes = drawable.ic_automation_24, size = 72.dp)
                Spacer(Modifier.height(18.dp))
                Text(
                    text = "No scripts saved yet",
                    color = DuckDuckGoTheme.colors.text.primary,
                    fontFamily = VarelaRound,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Open any website, tap the automation icon and choose Create Automation.",
                    color = DuckDuckGoTheme.colors.text.secondary,
                    fontFamily = VarelaRound,
                    fontSize = 13.sp,
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            ) {
                scripts.forEachIndexed { index, script ->
                    ScriptRow(
                        script = script,
                        isLatest = index == 0 && scripts.size > 1,
                        isOverflowOpen = overflowMenuFor == script.id,
                        onCardClick = { onScriptClick(script.id) },
                        onOverflowClick = {
                            overflowMenuFor = if (overflowMenuFor == script.id) null else script.id
                        },
                        onRenameClick = {
                            scriptToRename = script.id
                            renameInput = script.name
                            overflowMenuFor = null
                        },
                        onDeleteClick = {
                            scriptToDelete = script.id
                            overflowMenuFor = null
                        },
                    )
                    Spacer(Modifier.height(12.dp))
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }

    scriptToDelete?.let { id ->
        InAppConfirmDialog(
            title = "Delete Script?",
            message = "Are you sure you want to delete this script?",
            confirmLabel = "Delete",
            cancelLabel = "Cancel",
            onConfirm = {
                AutomationScriptRepository.deleteScript(id)
                scriptToDelete = null
            },
            onDismiss = { scriptToDelete = null },
        )
    }

    scriptToRename?.let { id ->
        InAppInputDialog(
            title = "Rename Script",
            value = renameInput,
            onValueChange = { renameInput = it },
            confirmLabel = "Save",
            cancelLabel = "Cancel",
            onConfirm = {
                AutomationScriptRepository.renameScript(id, renameInput)
                scriptToRename = null
            },
            onDismiss = { scriptToRename = null },
        )
    }
}

@Composable
private fun ScriptRow(
    script: AutomationScript,
    isLatest: Boolean,
    isOverflowOpen: Boolean,
    onCardClick: () -> Unit,
    onOverflowClick: () -> Unit,
    onRenameClick: () -> Unit,
    onDeleteClick: () -> Unit,
) {
    val context = LocalContext.current
    val shape = RoundedCornerShape(AutoUi.cardRadius)

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(DuckDuckGoTheme.colors.backgrounds.surface, shape)
                .border(1.dp, AutoUi.hairline(), shape)
                .clickable(onClick = onCardClick)
                .padding(start = 14.dp, end = 6.dp, top = 14.dp, bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AutoLetterTile(letter = script.host.ifBlank { script.name }, size = 46.dp)
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = script.name,
                        color = DuckDuckGoTheme.colors.text.primary,
                        fontFamily = VarelaRound,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    if (isLatest) {
                        Spacer(Modifier.width(8.dp))
                        AutoChip(text = "Latest", color = AutoUi.sand)
                    }
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    text = "${script.host} · ${script.steps.size} steps",
                    color = DuckDuckGoTheme.colors.text.secondary,
                    fontFamily = VarelaRound,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                val whenText = autoRelativeTime(script.createdAt)
                if (whenText.isNotBlank()) {
                    Text(
                        text = "Created $whenText",
                        color = DuckDuckGoTheme.colors.text.secondary.copy(alpha = 0.75f),
                        fontFamily = VarelaRound,
                        fontSize = 11.sp,
                    )
                }
            }

            Spacer(Modifier.width(8.dp))

            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(AutoUi.gradient)
                    .clickable { AutomationEngine.launchScriptFromList(script, context) },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.play_arrow_24px),
                    contentDescription = "Run Script",
                    tint = Color.White,
                    modifier = Modifier.size(22.dp),
                )
            }

            IconButton(onClick = onOverflowClick) {
                Icon(
                    painter = painterResource(drawable.ic_menu_hamburger_24),
                    contentDescription = "More options",
                    tint = DuckDuckGoTheme.colors.icons.primary,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        if (isOverflowOpen) {
            Spacer(Modifier.height(6.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .background(DuckDuckGoTheme.colors.backgrounds.surface, shape)
                    .border(1.dp, AutoUi.hairline(), shape)
                    .padding(vertical = 4.dp),
            ) {
                OverflowRow(
                    icon = drawable.ic_edit_24,
                    label = "Rename",
                    onClick = onRenameClick,
                )
                OverflowRow(
                    icon = drawable.ic_fire_24,
                    label = "Delete",
                    tint = AutoUi.danger,
                    onClick = onDeleteClick,
                )
            }
        }
    }
}

@Composable
private fun OverflowRow(
    icon: Int,
    label: String,
    tint: Color? = null,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            tint = tint ?: DuckDuckGoTheme.colors.icons.primary,
            modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(16.dp))
        Text(
            text = label,
            color = tint ?: DuckDuckGoTheme.colors.text.primary,
            fontFamily = VarelaRound,
            fontSize = 14.sp,
        )
    }
}