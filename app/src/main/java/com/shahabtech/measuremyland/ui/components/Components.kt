package com.shahabtech.measuremyland.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.shahabtech.measuremyland.theme.AppTheme
import kotlinx.coroutines.delay

/** Button kinds follow the locked action colors: blue primary, green confirm, magenta danger. */
enum class BtnKind { Primary, Confirm, Danger, Ghost }

@Composable
fun AppButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    kind: BtnKind = BtnKind.Primary,
    enabled: Boolean = true,
    loading: Boolean = false
) {
    val c = AppTheme.colors
    val bg = when (kind) {
        BtnKind.Primary -> c.blue
        BtnKind.Confirm -> c.green
        BtnKind.Danger -> c.magenta
        BtnKind.Ghost -> c.surface
    }
    val fg = if (kind == BtnKind.Ghost) c.blueDark else c.onPrimary
    Button(
        onClick = onClick,
        enabled = enabled && !loading,
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = bg, contentColor = fg),
        // Ghost sits on the surface color, so without a border it vanishes inside cards.
        border = if (kind == BtnKind.Ghost) androidx.compose.foundation.BorderStroke(1.dp, c.border) else null,
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp, pressedElevation = 0.dp),
        contentPadding = PaddingValues(horizontal = 14.dp)
    ) {
        if (loading) {
            CircularProgressIndicator(color = fg, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
            Spacer(Modifier.width(8.dp))
        }
        // Button labels never wrap to a second line, anywhere in the app.
        Text(text, fontWeight = FontWeight.SemiBold, fontSize = 14.5.sp, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun AppTextField(
    value: String,
    onChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    numeric: Boolean = false,
    multiline: Boolean = false,
    enabled: Boolean = true
) {
    val c = AppTheme.colors
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        modifier = modifier.fillMaxWidth(),
        enabled = enabled,
        singleLine = !multiline,
        minLines = if (multiline) 3 else 1,
        shape = RoundedCornerShape(12.dp),
        keyboardOptions = KeyboardOptions(keyboardType = if (numeric) KeyboardType.Decimal else KeyboardType.Text),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = c.blue, unfocusedBorderColor = c.border,
            focusedLabelColor = c.blueDark, unfocusedLabelColor = c.inkSoft,
            focusedContainerColor = c.surface, unfocusedContainerColor = c.surface,
            cursorColor = c.blue
        )
    )
}

/** Custom dropdown (spinner): palette styled, never the plain native look. */
@Composable
fun AppDropdown(
    label: String,
    value: String,
    options: List<String>,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val c = AppTheme.colors
    var open by remember { mutableStateOf(false) }
    Column(modifier = modifier.fillMaxWidth()) {
        Text(label, fontSize = 11.5.sp, color = c.inkSoft, modifier = Modifier.padding(start = 4.dp, bottom = 3.dp))
        Box(
            modifier = Modifier.fillMaxWidth().height(52.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(c.surface)
                .border(1.dp, if (open) c.blue else c.border, RoundedCornerShape(12.dp))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(color = c.blueSoft)
                ) { open = true }
                .padding(horizontal = 14.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(value.ifBlank { "Select" }, fontSize = 14.5.sp, color = c.ink)
                Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null, tint = c.blueDark)
            }
            DropdownMenu(expanded = open, onDismissRequest = { open = false }, modifier = Modifier.background(c.surface)) {
                options.forEachIndexed { i, opt ->
                    DropdownMenuItem(
                        text = { Text(opt, color = c.ink) },
                        onClick = { open = false; onSelect(i) }
                    )
                }
            }
        }
    }
}

@Composable
fun AppCard(modifier: Modifier = Modifier, content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit) {
    val c = AppTheme.colors
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = c.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, c.border)
    ) {
        // Children stack vertically in a Column. (A Box here stacked card rows
        // on top of each other, which is what overlapped the list cards.)
        Column(Modifier.padding(14.dp)) { content() }
    }
}

/** Small outlined action button for card rows: clearly a button, never a bare text or a heavy block. */
@Composable
fun AppOutlineButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    kind: BtnKind = BtnKind.Primary,
    enabled: Boolean = true
) {
    val c = AppTheme.colors
    val (accent, fg) = when (kind) {
        BtnKind.Danger -> c.magenta to c.magentaDark
        BtnKind.Confirm -> c.green to c.greenDark
        else -> c.blue to c.blueDark
    }
    Box(
        modifier.height(40.dp).clip(RoundedCornerShape(10.dp)).background(c.surfaceAlt)
            .border(1.dp, accent, RoundedCornerShape(10.dp))
            .clickable(
                enabled = enabled,
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = c.blueSoft)
            ) { onClick() }
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, color = fg, maxLines = 1, softWrap = false)
    }
}

/** Custom confirm dialog in the app palette, used for every delete and destructive action. */
@Composable
fun AppConfirmDialog(
    show: Boolean,
    title: String,
    body: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    if (!show) return
    val c = AppTheme.colors
    Dialog(onDismissRequest = onDismiss) {
        Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = c.surface)) {
            Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    Modifier.size(46.dp).clip(RoundedCornerShape(50)).background(c.magentaSoft),
                    contentAlignment = Alignment.Center
                ) { Text("!", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = c.magentaDark) }
                Spacer(Modifier.height(10.dp))
                Text(title, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = c.ink)
                Spacer(Modifier.height(6.dp))
                Text(body, fontSize = 13.5.sp, color = c.inkSoft)
                Spacer(Modifier.height(16.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f).height(46.dp), shape = RoundedCornerShape(12.dp)) {
                        Text("Cancel", color = c.inkSoft)
                    }
                    AppButton(confirmText, onConfirm, Modifier.weight(1f), kind = BtnKind.Danger)
                }
            }
        }
    }
}

data class ToastMsg(val text: String, val ok: Boolean, val id: Long = System.nanoTime())

/** Custom toast host: slides up from the bottom, palette colored, auto dismisses. */
@Composable
fun AppToastHost(toast: ToastMsg?, onDone: () -> Unit) {
    val c = AppTheme.colors
    var visible by remember(toast) { mutableStateOf(toast != null) }
    LaunchedEffect(toast) {
        if (toast != null) {
            visible = true
            delay(3200)
            visible = false
            delay(250)
            onDone()
        }
    }
    Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.BottomCenter) {
        AnimatedVisibility(visible && toast != null, enter = slideInVertically { it } + fadeIn(), exit = slideOutVertically { it } + fadeOut()) {
            if (toast != null) {
                Row(
                    Modifier.clip(RoundedCornerShape(14.dp))
                        .background(if (toast.ok) c.greenDark else c.magentaDark)
                        .padding(horizontal = 14.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        if (toast.ok) Icons.Filled.CheckCircle else Icons.Filled.Error,
                        contentDescription = null, tint = c.onPrimary, modifier = Modifier.size(19.dp)
                    )
                    Spacer(Modifier.width(9.dp))
                    Text(toast.text, color = c.onPrimary, fontSize = 13.5.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}

@Composable
fun LoadingBox() {
    val c = AppTheme.colors
    Box(Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = c.blue)
    }
}

@Composable
fun EmptyText(text: String) {
    val c = AppTheme.colors
    Text(text, color = c.inkSoft, fontSize = 13.5.sp, modifier = Modifier.padding(24.dp))
}

/** Proper empty state for list screens: soft icon badge, a title and one short line. */
@Composable
fun AppEmptyState(icon: ImageVector, title: String, subtitle: String = "", modifier: Modifier = Modifier) {
    val c = AppTheme.colors
    Column(
        modifier.fillMaxWidth().padding(vertical = 38.dp, horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier.clip(CircleShape).background(c.blueSoft).padding(18.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = c.blueDark, modifier = Modifier.height(30.dp))
        }
        Spacer(Modifier.height(14.dp))
        Text(title, fontSize = 15.5.sp, fontWeight = FontWeight.Bold, color = c.ink, textAlign = TextAlign.Center, maxLines = 1)
        if (subtitle.isNotBlank()) {
            Spacer(Modifier.height(5.dp))
            Text(subtitle, fontSize = 12.5.sp, color = c.inkSoft, textAlign = TextAlign.Center, maxLines = 2)
        }
    }
}

@Composable
fun KpiCard(label: String, value: String, modifier: Modifier = Modifier, accent: Color? = null) {
    val c = AppTheme.colors
    AppCard(modifier) {
        Column {
            Box(Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(4.dp)).background(accent ?: c.gold))
            Spacer(Modifier.height(8.dp))
            Text(label.uppercase(), fontSize = 10.5.sp, color = c.inkSoft, fontWeight = FontWeight.SemiBold)
            Text(value, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = c.ink, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
        }
    }
}
