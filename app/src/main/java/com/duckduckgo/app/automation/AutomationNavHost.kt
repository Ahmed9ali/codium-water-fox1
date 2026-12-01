package com.duckduckgo.app.automation

import android.app.Activity
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.duckduckgo.app.browser.BrowserActivity
import com.duckduckgo.app.browser.R
import com.duckduckgo.app.browser.mode.InAppNavigation
import com.duckduckgo.common.ui.compose.theme.DuckDuckGoTheme
import com.duckduckgo.mobile.android.R.drawable
import com.duckduckgo.fonts.R as FontsR

val VarelaRound = FontFamily(
    Font(FontsR.font.ducksansdisplay_regular, FontWeight.Normal)
)

sealed interface AutomationScreen {
    object Home : AutomationScreen
    object MyData : AutomationScreen
    
    data class AddData(val type: DataGroupType) : AutomationScreen
    data class PasteData(val type: DataGroupType) : AutomationScreen
    data class GenerateData(val type: DataGroupType) : AutomationScreen
    
    data class GroupDetail(val groupName: String) : AutomationScreen
    
    object MyScripts : AutomationScreen
    data class ScriptDetail(val scriptId: String) : AutomationScreen
    
    object CreateAutomation : AutomationScreen
    data class Running(val config: AutomationConfig) : AutomationScreen
    data class Completed(val groupName: String, val mode: String, val count: Int) : AutomationScreen
}

@Composable
fun AutomationNavHost(
    initialScreen: AutomationScreen = AutomationScreen.Home,
    onBack: () -> Unit,
) {
    val context = LocalContext.current

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = DuckDuckGoTheme.colors.backgrounds.background,
    ) {
        var current by remember { mutableStateOf<AutomationScreen>(initialScreen) }

        BackHandler {
            when (current) {
                AutomationScreen.Home -> onBack()
                AutomationScreen.MyData -> current = AutomationScreen.Home
                is AutomationScreen.GroupDetail -> current = AutomationScreen.MyData
                
                is AutomationScreen.AddData -> current = AutomationScreen.MyData
                is AutomationScreen.PasteData -> current = AutomationScreen.AddData((current as AutomationScreen.PasteData).type)
                is AutomationScreen.GenerateData -> current = AutomationScreen.AddData((current as AutomationScreen.GenerateData).type)
                
                AutomationScreen.MyScripts -> current = AutomationScreen.Home
                is AutomationScreen.ScriptDetail -> current = AutomationScreen.MyScripts
                
                AutomationScreen.CreateAutomation -> current = AutomationScreen.Home
                is AutomationScreen.Running -> {
                    AutomationEngine.stopAutomation()
                    current = AutomationScreen.Home
                }
                is AutomationScreen.Completed -> current = AutomationScreen.Home
            }
        }

        val screen = current

        when (screen) {
            AutomationScreen.Home -> AutomationHomeScreen(
                onBack = onBack,
                onMyDataClick = { current = AutomationScreen.MyData },
                onAddDataClick = { current = AutomationScreen.AddData(DataGroupType.RECURRING) },
                onMyScriptsClick = { current = AutomationScreen.MyScripts },
                onGroupClick = { name -> current = AutomationScreen.GroupDetail(name) },
                onViewLogsClick = { current = AutomationScreen.MyData },
            )

            AutomationScreen.MyData -> MyDataScreen(
                onBack = { current = AutomationScreen.Home },
                onAddClick = { type -> current = AutomationScreen.AddData(type) },
                onGroupClick = { name -> current = AutomationScreen.GroupDetail(name) },
            )

            is AutomationScreen.AddData -> AddDataChoiceScreen(
                type = screen.type,
                onBack = { current = AutomationScreen.MyData },
                onPasteClick = { current = AutomationScreen.PasteData(screen.type) },
                onFileLoaded = { filename, text ->
                    val parsed = SmartParser.parse(text)
                    val lines = parsed.all.joinToString("\n") { (k, v) -> "$k: $v" }
                    VaultRepository.addGroup(filename, lines.ifBlank { text }, screen.type)
                    current = AutomationScreen.MyData
                },
                onGenerateClick = { current = AutomationScreen.GenerateData(screen.type) },
            )

            is AutomationScreen.PasteData -> PasteDataScreen(
                type = screen.type,
                onBack = { current = AutomationScreen.AddData(screen.type) },
                onSaved = { current = AutomationScreen.MyData },
            )

            is AutomationScreen.GenerateData -> GenerateDataScreen(
                type = screen.type,
                onBack = { current = AutomationScreen.AddData(screen.type) },
                onSaved = { current = AutomationScreen.MyData },
            )

            is AutomationScreen.GroupDetail -> GroupDetailScreen(
                groupName = screen.groupName,
                onBack = { current = AutomationScreen.MyData },
            )

            AutomationScreen.MyScripts -> MyScriptsScreen(
                onBack = { current = AutomationScreen.Home },
                onScriptClick = { current = AutomationScreen.ScriptDetail(it) }
            )
            
            is AutomationScreen.ScriptDetail -> ScriptDetailScreen(
                scriptId = screen.scriptId,
                onBack = { current = AutomationScreen.MyScripts }
            )

            AutomationScreen.CreateAutomation -> CreateAutomationScreen(
                onBack = { current = AutomationScreen.Home },
                onAddDataClick = { current = AutomationScreen.AddData(DataGroupType.RECURRING) },
                onStartConfig = { config ->
                    val formattedUrl = if (config.targetUrl.startsWith("http://") || config.targetUrl.startsWith("https://")) {
                        config.targetUrl
                    } else {
                        "https://${config.targetUrl}"
                    }

                    AutomationEngine.queueAutomationInBrowserTab(config.copy(targetUrl = formattedUrl))

                    val browserIntent = BrowserActivity.intent(
                        context = context,
                        launchSource = InAppNavigation,
                        queryExtra = formattedUrl,
                    ).apply {
                        addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                    }
                    context.startActivity(browserIntent)
                    (context as? Activity)?.finish()
                },
            )

            is AutomationScreen.Running -> AutomationRunningScreen(
                config = screen.config,
                onFinished = { count ->
                    // FIXED: using groupNames (plural)
                    current = AutomationScreen.Completed(screen.config.groupNames.joinToString(", "), screen.config.mode, count)
                },
                onAddNewDataRequested = {
                    current = AutomationScreen.PasteData(DataGroupType.RECURRING)
                },
                onCancel = {
                    AutomationEngine.stopAutomation()
                    current = AutomationScreen.Home
                },
            )

            is AutomationScreen.Completed -> AutomationCompletedScreen(
                groupName = screen.groupName,
                mode = screen.mode,
                totalFilled = screen.count,
                onViewLogs = { current = AutomationScreen.GroupDetail(screen.groupName) },
                onRunAgain = { current = AutomationScreen.CreateAutomation },
                onBack = { current = AutomationScreen.Home },
            )
        }
    }
}

@Composable
fun AutomationTopBar(
    title: String,
    subtitle: String? = null,
    onBack: () -> Unit,
    trailingContent: (@Composable () -> Unit)? = null,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(DuckDuckGoTheme.colors.backgrounds.background)
            .statusBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(DuckDuckGoTheme.colors.backgrounds.surface)
                    .border(1.dp, AutoUi.hairline(), CircleShape)
                    .clickable(onClick = onBack),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(drawable.ic_arrow_left_24),
                    contentDescription = stringResource(R.string.automation_back),
                    tint = DuckDuckGoTheme.colors.icons.primary,
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = DuckDuckGoTheme.colors.text.primary,
                    fontFamily = VarelaRound,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        color = DuckDuckGoTheme.colors.text.secondary,
                        fontFamily = VarelaRound,
                        fontSize = 12.sp,
                    )
                }
            }
            if (trailingContent != null) {
                trailingContent()
            }
        }
    }
}

@Composable
fun DdgCard(
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(AutoUi.cardRadius)
    val base = DuckDuckGoTheme.colors.backgrounds.surface

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(base, shape)
            .let { if (selected) it.background(AutoUi.softGradient, shape) else it }
            .let {
                if (selected) it.border(1.5.dp, AutoUi.borderGradient, shape)
                else it.border(1.dp, AutoUi.hairline(), shape)
            }
            .let { if (onClick != null) it.clickable(onClick = onClick) else it }
            .padding(18.dp),
        content = content,
    )
}

@Composable
fun DdgPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    iconRes: Int? = null,
) {
    val shape = RoundedCornerShape(AutoUi.buttonRadius)
    val fill: Brush = if (enabled) AutoUi.gradient else SolidColor(DuckDuckGoTheme.colors.text.disabled.copy(alpha = 0.30f))
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(shape)
            .background(fill, shape),
        shape = shape,
        contentPadding = PaddingValues(horizontal = 18.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = Color.White,
            disabledContainerColor = Color.Transparent,
            disabledContentColor = Color.White.copy(alpha = 0.7f),
        ),
        elevation = null,
    ) {
        if (iconRes != null) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = text,
            color = Color.White,
            fontFamily = VarelaRound,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
        )
    }
}

@Composable
fun DdgSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    iconRes: Int? = null,
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp),
        shape = RoundedCornerShape(AutoUi.buttonRadius),
        border = BorderStroke(1.dp, AutoUi.accent.copy(alpha = 0.55f)),
        contentPadding = PaddingValues(horizontal = 18.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = AutoUi.accent.copy(alpha = 0.07f),
            contentColor = AutoUi.accent,
            disabledContainerColor = Color.Transparent,
            disabledContentColor = DuckDuckGoTheme.colors.text.disabled,
        ),
    ) {
        if (iconRes != null) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = AutoUi.accent,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = text,
            color = AutoUi.accent,
            fontFamily = VarelaRound,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
        )
    }
}

@Composable
fun DdgTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    singleLine: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        textStyle = TextStyle(
            color = DuckDuckGoTheme.colors.text.primary,
            fontFamily = VarelaRound,
            fontSize = 15.sp,
        ),
        label = if (label != null) {
            {
                Text(
                    text = label,
                    color = DuckDuckGoTheme.colors.text.secondary,
                    fontFamily = VarelaRound,
                    fontSize = 12.sp,
                )
            }
        } else {
            null
        },
        placeholder = if (placeholder != null) {
            {
                Text(
                    text = placeholder,
                    color = DuckDuckGoTheme.colors.text.secondary.copy(alpha = 0.7f),
                    fontFamily = VarelaRound,
                    fontSize = 14.sp,
                )
            }
        } else {
            null
        },
        singleLine = singleLine,
        keyboardOptions = keyboardOptions,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(AutoUi.buttonRadius),
        colors = TextFieldDefaults.colors(
            focusedTextColor = DuckDuckGoTheme.colors.text.primary,
            unfocusedTextColor = DuckDuckGoTheme.colors.text.primary,
            focusedLabelColor = AutoUi.accent,
            unfocusedLabelColor = DuckDuckGoTheme.colors.text.secondary,
            cursorColor = AutoUi.accent,
            focusedContainerColor = DuckDuckGoTheme.colors.backgrounds.surface,
            unfocusedContainerColor = DuckDuckGoTheme.colors.backgrounds.surface,
            focusedIndicatorColor = AutoUi.accent,
            unfocusedIndicatorColor = DuckDuckGoTheme.colors.text.secondary.copy(alpha = 0.28f),
        ),
    )
}

@Composable
fun DdgSectionHeader(
    title: String,
    subtitle: String? = null,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            color = DuckDuckGoTheme.colors.text.primary,
            fontFamily = VarelaRound,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
        )
        if (!subtitle.isNullOrBlank()) {
            Spacer(Modifier.height(3.dp))
            Text(
                text = subtitle,
                color = DuckDuckGoTheme.colors.text.secondary,
                fontFamily = VarelaRound,
                fontSize = 12.sp,
            )
        }
    }
}

@Composable
fun DdgSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    DdgCard(onClick = { onCheckedChange(!checked) }) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = DuckDuckGoTheme.colors.text.primary,
                    fontFamily = VarelaRound,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = subtitle,
                    color = DuckDuckGoTheme.colors.text.secondary,
                    fontFamily = VarelaRound,
                    fontSize = 12.sp,
                )
            }
            Spacer(Modifier.width(12.dp))
            Switch(
                checked = checked,
                onCheckedChange = null,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = AutoUi.accent,
                    checkedBorderColor = AutoUi.accent,
                    uncheckedThumbColor = DuckDuckGoTheme.colors.text.secondary,
                    uncheckedTrackColor = DuckDuckGoTheme.colors.backgrounds.background,
                    uncheckedBorderColor = DuckDuckGoTheme.colors.text.secondary.copy(alpha = 0.5f),
                ),
            )
        }
    }
}

@Composable
fun DdgStatusBadge(
    text: String,
    isPositive: Boolean,
) {
    AutoChip(
        text = text,
        color = if (isPositive) AutoUi.accent else DuckDuckGoTheme.colors.text.secondary,
    )
}