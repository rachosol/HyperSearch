package com.example.ui.components

import android.text.format.Formatter
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Message
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Cast
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DataUsage
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.FileCopy
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.Gesture
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Nfc
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PhonelinkLock
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.ScreenLockPortrait
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VideoFile
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.VpnKey
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiTethering
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.AppEntry
import com.example.model.CalcResult
import com.example.model.ContactEntry
import com.example.model.FileEntry
import com.example.model.SystemIconKey
import com.example.model.SystemSettingEntry
import com.example.ui.theme.AccentApps
import com.example.ui.theme.AccentCalc
import com.example.ui.theme.AccentContacts
import com.example.ui.theme.AccentFiles
import com.example.ui.theme.AccentSystem
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.frostedBorderStroke
import com.example.ui.theme.frostedSurfaceColor
import kotlinx.coroutines.delay

@Composable
fun CalculatorResultCard(
    calcResult: CalcResult,
    onCopyResult: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var copied by remember(calcResult.formattedResult) { mutableStateOf(false) }
    LaunchedEffect(copied) {
        if (copied) {
            delay(1500)
            copied = false
        }
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable {
                onCopyResult(calcResult.formattedResult)
                copied = true
            }
            .testTag("calculator_result_card"),
        shape = RoundedCornerShape(20.dp),
        color = frostedSurfaceColor(elevated = true),
        border = frostedBorderStroke(accent = AccentCalc),
        tonalElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(AccentCalc.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Calculate,
                    contentDescription = null,
                    tint = AccentCalc,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = calcResult.expression,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "= ${calcResult.formattedResult}",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = JetBrainsMono,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            FilledTonalIconButton(
                onClick = {
                    onCopyResult(calcResult.formattedResult)
                    copied = true
                },
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("copy_calc_result_button"),
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = AccentCalc.copy(alpha = 0.18f),
                    contentColor = AccentCalc
                )
            ) {
                Icon(
                    imageVector = if (copied) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                    contentDescription = stringResource(R.string.cd_copy_result),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun DialNumberCard(
    phoneNumber: String,
    onDial: () -> Unit,
    onSms: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("dial_number_card"),
        shape = RoundedCornerShape(20.dp),
        color = frostedSurfaceColor(elevated = false),
        border = frostedBorderStroke(accent = AccentContacts)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(AccentContacts.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Call,
                    contentDescription = null,
                    tint = AccentContacts
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = phoneNumber,
                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMono),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stringResource(R.string.dial_card_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            FilledTonalIconButton(
                onClick = onSms,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Message,
                    contentDescription = stringResource(R.string.cd_send_sms_to, phoneNumber),
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(4.dp))
            FilledTonalIconButton(
                onClick = onDial,
                modifier = Modifier.minimumInteractiveComponentSize(),
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = AccentContacts.copy(alpha = 0.2f),
                    contentColor = AccentContacts
                )
            ) {
                Icon(
                    imageVector = Icons.Rounded.Call,
                    contentDescription = stringResource(R.string.cd_call_to, phoneNumber),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun SuggestedAppTile(
    app: AppEntry,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 4.dp)
            .testTag("suggested_app_${app.packageName}"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AppIconImage(
            packageName = app.packageName,
            contentDescription = app.label,
            size = 48.dp
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = app.label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun AppResultRow(
    app: AppEntry,
    query: String,
    onLaunch: () -> Unit,
    onOpenInfo: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onLaunch)
            .testTag("app_result_${app.packageName}"),
        shape = RoundedCornerShape(18.dp),
        color = frostedSurfaceColor(elevated = false),
        border = frostedBorderStroke()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppIconImage(
                packageName = app.packageName,
                contentDescription = app.label,
                size = 44.dp
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                HighlightedText(
                    text = app.label,
                    query = query,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = app.packageName,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(
                onClick = onOpenInfo,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Icon(
                    imageVector = Icons.Rounded.Info,
                    contentDescription = stringResource(R.string.cd_app_info, app.label),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun ContactResultRow(
    contact: ContactEntry,
    query: String,
    onViewContact: () -> Unit,
    onDial: (String) -> Unit,
    onSms: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val initials = remember(contact.displayName) {
        contact.displayName.split(' ')
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifEmpty { "?" }
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onViewContact)
            .testTag("contact_result_${contact.id}"),
        shape = RoundedCornerShape(18.dp),
        color = frostedSurfaceColor(elevated = false),
        border = frostedBorderStroke()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (contact.photoUri != null) {
                AsyncImage(
                    model = contact.photoUri,
                    contentDescription = contact.displayName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(AccentContacts.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = initials,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = AccentContacts
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                HighlightedText(
                    text = contact.displayName,
                    query = query,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = contact.phoneNumber ?: stringResource(R.string.contact_no_phone),
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = if (contact.phoneNumber != null) JetBrainsMono else MaterialTheme.typography.bodySmall.fontFamily
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (!contact.phoneNumber.isNullOrBlank()) {
                IconButton(
                    onClick = { onSms(contact.phoneNumber) },
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Message,
                        contentDescription = stringResource(R.string.cd_send_sms_contact, contact.displayName),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
                FilledTonalIconButton(
                    onClick = { onDial(contact.phoneNumber) },
                    modifier = Modifier.minimumInteractiveComponentSize(),
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = AccentContacts.copy(alpha = 0.18f),
                        contentColor = AccentContacts
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Call,
                        contentDescription = stringResource(R.string.cd_call_contact, contact.displayName),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun FileResultRow(
    file: FileEntry,
    query: String,
    onOpenFile: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val sizeText = remember(file.sizeBytes) {
        if (file.sizeBytes > 0) Formatter.formatShortFileSize(context, file.sizeBytes) else "—"
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onOpenFile)
            .testTag("file_result_${file.name}"),
        shape = RoundedCornerShape(18.dp),
        color = frostedSurfaceColor(elevated = false),
        border = frostedBorderStroke()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (file.isImage) {
                AsyncImage(
                    model = file.uri,
                    contentDescription = file.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
            } else {
                val fileIcon = when {
                    file.isPdf -> Icons.Rounded.PictureAsPdf
                    file.isVideo -> Icons.Rounded.VideoFile
                    file.isAudio -> Icons.Rounded.AudioFile
                    else -> Icons.Rounded.Description
                }
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(AccentFiles.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = fileIcon,
                        contentDescription = null,
                        tint = AccentFiles,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                HighlightedText(
                    text = file.name,
                    query = query,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = AccentFiles.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = if (file.extensionLabel == "FILE" || file.extensionLabel == "ARCH") {
                                stringResource(R.string.file_ext_fallback)
                            } else {
                                file.extensionLabel
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = AccentFiles,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                        )
                    }
                    Text(
                        text = "$sizeText · ${file.folderName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
fun SystemSettingRow(
    entry: SystemSettingEntry,
    query: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("system_result_${entry.id}"),
        shape = RoundedCornerShape(18.dp),
        color = frostedSurfaceColor(elevated = false),
        border = frostedBorderStroke()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(AccentSystem.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = systemIconFor(entry.iconKey),
                    contentDescription = null,
                    tint = AccentSystem,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                HighlightedText(
                    text = entry.title,
                    query = query,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = entry.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh
            ) {
                Text(
                    text = entry.categoryTag,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                )
            }
        }
    }
}

fun systemIconFor(key: SystemIconKey): ImageVector = when (key) {
    SystemIconKey.WIFI -> Icons.Rounded.Wifi
    SystemIconKey.BLUETOOTH -> Icons.Rounded.Bluetooth
    SystemIconKey.CELLULAR -> Icons.Rounded.SignalCellularAlt
    SystemIconKey.HOTSPOT -> Icons.Rounded.WifiTethering
    SystemIconKey.VPN -> Icons.Rounded.VpnKey
    SystemIconKey.DNS -> Icons.Rounded.Dns
    SystemIconKey.PRINT -> Icons.Rounded.Print
    SystemIconKey.DATA_USAGE -> Icons.Rounded.DataUsage
    SystemIconKey.AIRPLANE -> Icons.Rounded.AirplanemodeActive
    SystemIconKey.ANDROID_AUTO -> Icons.Rounded.DirectionsCar
    SystemIconKey.DISPLAY -> Icons.Rounded.LightMode
    SystemIconKey.DARK_MODE -> Icons.Rounded.DarkMode
    SystemIconKey.REFRESH_RATE -> Icons.Rounded.Speed
    SystemIconKey.COLOR_SCHEME -> Icons.Rounded.Palette
    SystemIconKey.READING_MODE -> Icons.Rounded.AutoStories
    SystemIconKey.AOD -> Icons.Rounded.AutoAwesome
    SystemIconKey.TEXT_SIZE -> Icons.Rounded.FormatSize
    SystemIconKey.ROTATE -> Icons.Rounded.ScreenRotation
    SystemIconKey.BRIGHTNESS -> Icons.Rounded.Settings
    SystemIconKey.SOUND -> Icons.Rounded.VolumeUp
    SystemIconKey.DND -> Icons.Rounded.DoNotDisturbOn
    SystemIconKey.HAPTICS -> Icons.Rounded.Vibration
    SystemIconKey.RINGTONE -> Icons.Rounded.MusicNote
    SystemIconKey.NOTIFICATIONS -> Icons.Rounded.NotificationsActive
    SystemIconKey.STATUS_BAR -> Icons.Rounded.Tune
    SystemIconKey.HOME -> Icons.Rounded.Home
    SystemIconKey.NAVIGATION -> Icons.Rounded.Gesture
    SystemIconKey.WALLPAPER -> Icons.Rounded.Wallpaper
    SystemIconKey.LOCK_SCREEN -> Icons.Rounded.ScreenLockPortrait
    SystemIconKey.APPS -> Icons.Rounded.Apps
    SystemIconKey.DEFAULT_APPS -> Icons.Rounded.Apps
    SystemIconKey.DUAL_APPS -> Icons.Rounded.FileCopy
    SystemIconKey.PERMISSIONS -> Icons.Rounded.AdminPanelSettings
    SystemIconKey.AUTOSTART -> Icons.Rounded.PowerSettingsNew
    SystemIconKey.APP_LOCK -> Icons.Rounded.PhonelinkLock
    SystemIconKey.BATTERY -> Icons.Rounded.BatteryChargingFull
    SystemIconKey.BATTERY_SAVER -> Icons.Rounded.BatterySaver
    SystemIconKey.PERFORMANCE -> Icons.Rounded.Speed
    SystemIconKey.STORAGE -> Icons.Rounded.Storage
    SystemIconKey.CLEANER -> Icons.Rounded.CleaningServices
    SystemIconKey.RAM -> Icons.Rounded.Memory
    SystemIconKey.BACKUP -> Icons.Rounded.Backup
    SystemIconKey.RESET -> Icons.Rounded.RestartAlt
    SystemIconKey.SECURITY -> Icons.Rounded.Security
    SystemIconKey.BIOMETRIC -> Icons.Rounded.Fingerprint
    SystemIconKey.FACE_UNLOCK -> Icons.Rounded.Face
    SystemIconKey.PRIVACY -> Icons.Rounded.Lock
    SystemIconKey.LOCATION -> Icons.Rounded.LocationOn
    SystemIconKey.ACCOUNTS -> Icons.Rounded.AccountCircle
    SystemIconKey.LANGUAGE -> Icons.Rounded.Language
    SystemIconKey.KEYBOARD -> Icons.Rounded.Keyboard
    SystemIconKey.REGION -> Icons.Rounded.Public
    SystemIconKey.DATE -> Icons.Rounded.Schedule
    SystemIconKey.ACCESSIBILITY -> Icons.Rounded.AccessibilityNew
    SystemIconKey.ONE_HAND -> Icons.Rounded.TouchApp
    SystemIconKey.FLOATING -> Icons.Rounded.PictureInPictureAlt
    SystemIconKey.DEVELOPER -> Icons.Rounded.Code
    SystemIconKey.ABOUT -> Icons.Rounded.PhoneAndroid
    SystemIconKey.NFC -> Icons.Rounded.Nfc
    SystemIconKey.CAST -> Icons.Rounded.Cast
    SystemIconKey.UPDATE -> Icons.Rounded.SystemUpdate
}
