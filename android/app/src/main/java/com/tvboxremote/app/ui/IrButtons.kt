package com.tvboxremote.app.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Input
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.VolumeDown
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.KeyboardDoubleArrowDown
import androidx.compose.material.icons.filled.KeyboardDoubleArrowUp
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Looks3
import androidx.compose.material.icons.filled.LooksOne
import androidx.compose.material.icons.filled.LooksTwo
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tvboxremote.app.R
import com.tvboxremote.app.ir.IrCatalog
import com.tvboxremote.app.ir.IrCode
import com.tvboxremote.app.ir.IrEncoder
import com.tvboxremote.app.ir.IrIcon
import com.tvboxremote.app.ir.IrKey
import com.tvboxremote.app.ir.IrProtocol
import com.tvboxremote.app.ir.IrSlot

// ---------------------------------------------------------------- icons

val IrIcon.vector: ImageVector
    get() = when (this) {
        IrIcon.ONE -> Icons.Filled.LooksOne
        IrIcon.TWO -> Icons.Filled.LooksTwo
        IrIcon.THREE -> Icons.Filled.Looks3
        IrIcon.POWER -> Icons.Filled.PowerSettingsNew
        IrIcon.PLAY_PAUSE -> Icons.Filled.PlayArrow
        IrIcon.STOP -> Icons.Filled.Stop
        IrIcon.UP -> Icons.Filled.KeyboardArrowUp
        IrIcon.DOWN -> Icons.Filled.KeyboardArrowDown
        IrIcon.LEFT -> Icons.AutoMirrored.Filled.KeyboardArrowLeft
        IrIcon.RIGHT -> Icons.AutoMirrored.Filled.KeyboardArrowRight
        IrIcon.VOLUME_UP -> Icons.AutoMirrored.Filled.VolumeUp
        IrIcon.VOLUME_DOWN -> Icons.AutoMirrored.Filled.VolumeDown
        IrIcon.MUTE -> Icons.AutoMirrored.Filled.VolumeOff
        IrIcon.CHANNEL_UP -> Icons.Filled.KeyboardDoubleArrowUp
        IrIcon.CHANNEL_DOWN -> Icons.Filled.KeyboardDoubleArrowDown
        IrIcon.INPUT -> Icons.AutoMirrored.Filled.Input
        IrIcon.MENU -> Icons.Filled.Menu
        IrIcon.HOME -> Icons.Filled.Home
        IrIcon.FAN -> Icons.Filled.Air
        IrIcon.LIGHT -> Icons.Filled.Lightbulb
        IrIcon.STAR -> Icons.Filled.Star
    }

@get:StringRes
val IrIcon.label: Int
    get() = when (this) {
        IrIcon.ONE -> R.string.ir_icon_one
        IrIcon.TWO -> R.string.ir_icon_two
        IrIcon.THREE -> R.string.ir_icon_three
        IrIcon.POWER -> R.string.ir_icon_power
        IrIcon.PLAY_PAUSE -> R.string.ir_icon_play_pause
        IrIcon.STOP -> R.string.ir_icon_stop
        IrIcon.UP -> R.string.key_up
        IrIcon.DOWN -> R.string.key_down
        IrIcon.LEFT -> R.string.key_left
        IrIcon.RIGHT -> R.string.key_right
        IrIcon.VOLUME_UP -> R.string.key_volume_up
        IrIcon.VOLUME_DOWN -> R.string.key_volume_down
        IrIcon.MUTE -> R.string.key_mute
        IrIcon.CHANNEL_UP -> R.string.ir_key_channel_up
        IrIcon.CHANNEL_DOWN -> R.string.ir_key_channel_down
        IrIcon.INPUT -> R.string.ir_key_input
        IrIcon.MENU -> R.string.key_menu
        IrIcon.HOME -> R.string.key_home
        IrIcon.FAN -> R.string.ir_icon_fan
        IrIcon.LIGHT -> R.string.ir_icon_light
        IrIcon.STAR -> R.string.ir_icon_star
    }

/** What the button does, for the user: "Samsung TV, Power", "NEC 04 08", or "Not programmed". */
@Composable
fun irSlotSummary(slot: IrSlot): String {
    val code = slot.code ?: return stringResource(R.string.ir_not_programmed)
    val brand = IrCatalog.brand(slot.brand)
    val key = slot.key
    return if (brand != null && key != null) "${brand.name}, ${stringResource(key.label)}" else code.summary()
}

// ---------------------------------------------------------------- main screen

/**
 * The three IR buttons above the D-pad (docs/UI_SPEC.md, "IR buttons"). A programmed button sends its code.
 * A button with no code shows a small plus badge, and a press opens the training sheet.
 */
@Composable
fun IrButtonRow(slots: List<IrSlot>, onSend: (IrCode) -> Unit, onProgram: (Int) -> Unit, size: Dp = 52.dp) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
        slots.forEachIndexed { i, slot ->
            val code = slot.code
            val label = if (code != null) {
                stringResource(R.string.ir_button_label, i + 1, irSlotSummary(slot))
            } else {
                stringResource(R.string.ir_program_title, i + 1)
            }
            Box {
                RemoteButton(
                    slot.icon.vector, label, size = size,
                    tint = if (code != null) Palette.onSurface else Palette.muted,
                    repeats = code != null && slot.repeats,
                ) { if (code != null) onSend(code) else onProgram(i) }
                if (code == null) {
                    Box(
                        Modifier
                            .align(Alignment.BottomEnd)
                            .offset(x = 2.dp, y = 2.dp)
                            .size(18.dp)
                            .background(Palette.accent, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, tint = Palette.onAccent, modifier = Modifier.size(14.dp))
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------- training sheet

private enum class IrSource { LIST, MANUAL }

/** The protocol choices of the hand-entry form. Null is Pronto hex. */
private val manualChoices: List<IrProtocol?> = IrProtocol.entries + listOf(null)

/**
 * Programs one IR button: pick a key from the built-in code list, or enter a code by hand
 * (a protocol with an address and a command, or a Pronto hex code). "Send test" sends the code at once,
 * so the user can try it on the device before saving.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun IrProgramSheet(
    index: Int,
    slot: IrSlot,
    hasEmitter: Boolean,
    onTest: (IrCode) -> Unit,
    onSave: (IrSlot) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val start = slot.code
    var source by rememberSaveable { mutableStateOf(if (start == null || slot.brand != null) IrSource.LIST else IrSource.MANUAL) }
    var brandId by rememberSaveable { mutableStateOf(slot.brand ?: IrCatalog.brands.first().id) }
    var key by rememberSaveable { mutableStateOf(slot.key) }
    val startProtocol = (start as? IrCode.Protocol)?.protocol
    var protocolIndex by rememberSaveable {
        mutableStateOf(if (start is IrCode.Pronto) manualChoices.lastIndex else manualChoices.indexOf(startProtocol ?: IrProtocol.NEC))
    }
    var address by rememberSaveable {
        mutableStateOf((start as? IrCode.Protocol)?.let { IrCode.hex(it.address, it.protocol.addressDigits) }.orEmpty())
    }
    var command by rememberSaveable {
        mutableStateOf((start as? IrCode.Protocol)?.let { IrCode.hex(it.command, it.protocol.commandDigits) }.orEmpty())
    }
    var pronto by rememberSaveable { mutableStateOf((start as? IrCode.Pronto)?.encode()?.substringAfter(':').orEmpty()) }

    val brand = IrCatalog.brand(brandId) ?: IrCatalog.brands.first()
    val protocol = manualChoices[protocolIndex]

    // The code that the form describes now, or the reason why it is not valid.
    val errorTooLong = stringResource(R.string.ir_error_too_long)
    val errorRange = stringResource(R.string.ir_error_range)
    val errorPronto = stringResource(R.string.ir_error_pronto)
    val (code, error) = when (source) {
        IrSource.LIST -> brand.codes[key] to null
        IrSource.MANUAL -> manualCode(protocol, address, command, pronto, errorRange, errorPronto)
    }.let { (c, e) ->
        // ConsumerIrManager refuses a signal longer than 2 seconds.
        if (c != null && IrEncoder.encode(c).durationMicros >= 2_000_000) null to errorTooLong else c to e
    }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState, containerColor = Palette.surface) {
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 16.dp)
                .imePadding()
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(stringResource(R.string.ir_program_title, index + 1), fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            Text(
                stringResource(if (hasEmitter) R.string.ir_program_hint else R.string.ir_no_emitter),
                color = if (hasEmitter) Palette.muted else Palette.power, fontSize = 13.sp,
            )

            Row(Modifier.selectableGroup(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Choice(stringResource(R.string.ir_source_list), source == IrSource.LIST) { source = IrSource.LIST }
                Choice(stringResource(R.string.ir_source_manual), source == IrSource.MANUAL) { source = IrSource.MANUAL }
            }

            when (source) {
                IrSource.LIST -> {
                    SmallTitle(R.string.ir_device)
                    FlowRow(Modifier.selectableGroup(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IrCatalog.brands.forEach { b ->
                            Choice(b.name, b.id == brand.id) {
                                brandId = b.id
                                if (key != null && key !in b.codes) key = null
                            }
                        }
                    }
                    SmallTitle(R.string.ir_key)
                    FlowRow(Modifier.selectableGroup(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        brand.codes.keys.forEach { k -> Choice(stringResource(k.label), k == key) { key = k } }
                    }
                    Text(stringResource(R.string.ir_list_note), color = Palette.muted, fontSize = 13.sp)
                }
                IrSource.MANUAL -> {
                    SmallTitle(R.string.ir_protocol)
                    FlowRow(Modifier.selectableGroup(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        manualChoices.forEachIndexed { i, p ->
                            Choice(p?.label ?: stringResource(R.string.ir_pronto), i == protocolIndex) {
                                protocolIndex = i
                                // Keep only the digits that the new protocol takes.
                                if (p != null) {
                                    address = address.takeLast(p.addressDigits)
                                    command = command.takeLast(p.commandDigits)
                                }
                            }
                        }
                    }
                    if (protocol == null) {
                        OutlinedTextField(
                            value = pronto,
                            onValueChange = { pronto = it.uppercase() },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 120.dp),
                            label = { Text(stringResource(R.string.ir_pronto)) },
                            placeholder = { Text("0000 006D 0022 0002 0157 00AC …") },
                            textStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 14.sp),
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters, autoCorrectEnabled = false),
                        )
                    } else {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            HexField(R.string.ir_address, address, protocol.addressDigits, Modifier.weight(1f)) { address = it }
                            HexField(R.string.ir_command, command, protocol.commandDigits, Modifier.weight(1f)) { command = it }
                        }
                        Text(stringResource(R.string.ir_hex_note), color = Palette.muted, fontSize = 13.sp)
                        if (protocol == IrProtocol.PANASONIC) {
                            Text(stringResource(R.string.ir_panasonic_note), color = Palette.muted, fontSize = 13.sp)
                        }
                    }
                    if (error != null) Text(error, color = Palette.power, fontSize = 13.sp)
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedButton(enabled = code != null && hasEmitter, onClick = { code?.let(onTest) }) {
                    Text(stringResource(R.string.ir_test))
                }
                Spacer(Modifier.weight(1f))
                if (slot.code != null) {
                    TextButton(onClick = { onSave(IrSlot(slot.icon)) }) {
                        Text(stringResource(R.string.ir_clear), color = Palette.power)
                    }
                }
                Button(
                    enabled = code != null,
                    colors = ButtonDefaults.buttonColors(containerColor = Palette.accent, contentColor = Palette.onAccent),
                    onClick = {
                        val c = code ?: return@Button
                        val fromList = source == IrSource.LIST
                        // A new button takes the icon of its key from the list, while it still has its number icon.
                        val numberIcon = slot.icon in setOf(IrIcon.ONE, IrIcon.TWO, IrIcon.THREE)
                        val icon = if (fromList && numberIcon && slot.code == null) key?.icon ?: slot.icon else slot.icon
                        onSave(IrSlot(icon, c, brand = if (fromList) brand.id else null, key = if (fromList) key else null))
                    },
                ) { Text(stringResource(R.string.ir_save)) }
            }
        }
    }
}

/** Reads the hand-entry form. Returns the code, or null with the reason (null reason: the form is not complete). */
private fun manualCode(
    protocol: IrProtocol?, address: String, command: String, pronto: String, rangeError: String, prontoError: String,
): Pair<IrCode?, String?> {
    if (protocol == null) {
        if (pronto.isBlank()) return null to null
        return try {
            IrCode.parsePronto(pronto) to null
        } catch (e: IllegalArgumentException) {
            null to prontoError
        }
    }
    if (address.isEmpty() || command.isEmpty()) return null to null
    val a = address.toIntOrNull(16)
    val c = command.toIntOrNull(16)
    if (a == null || c == null || a > protocol.maxAddress || c > protocol.maxCommand) return null to rangeError
    return IrCode.Protocol(protocol, a, c) to null
}

@Composable
private fun HexField(@StringRes label: Int, value: String, digits: Int, modifier: Modifier, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = { v -> onChange(v.removePrefix("0x").removePrefix("0X").filter { it.isDigit() || it.uppercaseChar() in 'A'..'F' }.uppercase().take(digits)) },
        modifier = modifier,
        singleLine = true,
        label = { Text(stringResource(label)) },
        textStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 18.sp),
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Ascii,
            capitalization = KeyboardCapitalization.Characters,
            autoCorrectEnabled = false,
        ),
    )
}

@Composable
private fun SmallTitle(@StringRes text: Int) {
    Text(stringResource(text), fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Palette.onSurface)
}

/** A selectable chip in the accent color, for a choice of one. */
@Composable
private fun Choice(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = Palette.accent.copy(alpha = 0.18f),
            selectedLabelColor = Palette.onSurface,
            labelColor = Palette.muted,
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true, selected = selected,
            borderColor = Palette.onSurface.copy(alpha = 0.16f),
            selectedBorderColor = Palette.accent,
            selectedBorderWidth = 1.5.dp,
        ),
    )
}

// ---------------------------------------------------------------- preferences dialog

/**
 * One IR button in Preferences: the icon grid, the code that it sends, and Program.
 * The icon changes at once. Program opens the training sheet.
 */
@Composable
fun IrSlotDialog(index: Int, slot: IrSlot, onIcon: (IrIcon) -> Unit, onProgram: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Palette.surface,
        title = { Text(stringResource(R.string.ir_button_title, index + 1)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(stringResource(R.string.ir_code_now, irSlotSummary(slot)), fontSize = 14.sp, color = Palette.muted)
                SmallTitle(R.string.ir_icon)
                IconGrid(slot.icon, onIcon)
            }
        },
        confirmButton = {
            TextButton(onClick = onProgram) {
                Text(stringResource(if (slot.code == null) R.string.ir_program else R.string.ir_reprogram), color = Palette.accent)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_done), color = Palette.accent) }
        },
    )
}

private val IconCell = RoundedCornerShape(12.dp)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun IconGrid(selected: IrIcon, onSelect: (IrIcon) -> Unit) {
    FlowRow(
        Modifier.fillMaxWidth().selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        IrIcon.entries.forEach { icon ->
            val name = stringResource(icon.label)
            val on = icon == selected
            Box(
                Modifier
                    .size(44.dp)
                    .clip(IconCell)
                    .background(if (on) Palette.accent.copy(alpha = 0.18f) else Palette.onSurface.copy(alpha = 0.05f))
                    .then(if (on) Modifier.border(1.5.dp, Palette.accent, IconCell) else Modifier)
                    .selectable(selected = on, role = Role.RadioButton) { onSelect(icon) }
                    .semantics { contentDescription = name },
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon.vector, contentDescription = null, tint = if (on) Palette.accent else Palette.onSurface, modifier = Modifier.size(22.dp))
            }
        }
    }
}

/** The leading tile of an IR row in Preferences: the button icon in the 36 dp accent square. */
@Composable
fun IrIconTile(icon: IrIcon) {
    Box(
        Modifier
            .size(36.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(Palette.accent.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon.vector, contentDescription = null, tint = Palette.accent, modifier = Modifier.size(20.dp))
    }
}
