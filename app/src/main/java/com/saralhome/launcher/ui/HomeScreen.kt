package com.saralhome.launcher.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.saralhome.launcher.R
import com.saralhome.launcher.data.BuiltInIcon
import com.saralhome.launcher.data.EmergencyConfig
import com.saralhome.launcher.data.FastDialContact
import com.saralhome.launcher.data.TileSlot
import com.saralhome.launcher.data.TileType
import com.saralhome.launcher.ui.theme.AccentAmber
import com.saralhome.launcher.ui.theme.AccentGreen
import com.saralhome.launcher.ui.theme.AccentRed
import com.saralhome.launcher.ui.theme.BgDark
import com.saralhome.launcher.ui.theme.BorderSubtle
import com.saralhome.launcher.ui.theme.SurfaceDark
import com.saralhome.launcher.ui.theme.SurfaceElevated
import com.saralhome.launcher.ui.theme.TextMuted
import com.saralhome.launcher.ui.theme.TextPrimary
import com.saralhome.launcher.ui.theme.TextSecondary
import com.saralhome.launcher.util.AppHelper
import com.saralhome.launcher.util.BatteryInfo
import com.saralhome.launcher.util.ClockInfo
import com.saralhome.launcher.util.ContactHelper
import com.saralhome.launcher.util.VoiceGuide
import com.saralhome.launcher.util.rememberBatteryInfo
import com.saralhome.launcher.util.rememberClockInfo

@Composable
fun HomeScreen(
    bottomSlots: List<TileSlot>,
    fastDials: List<FastDialContact>,
    emergency: EmergencyConfig,
    maxFastDials: Int,
    voiceGuideEnabled: Boolean,
    isDefaultLauncher: Boolean,
    onSettingsClick: () -> Unit,
    onToggleVoiceGuide: (Boolean) -> Unit,
    onRequestDefaultLauncher: () -> Unit,
    onLaunchApp: (TileSlot) -> Unit,
    onCallNumber: (String) -> Unit
) {
    val context = LocalContext.current
    val clock = rememberClockInfo().value
    val battery = rememberBatteryInfo().value
    val safeSlots = remember(bottomSlots) { bottomSlots.take(2) }

    // Read the Home screen aloud once whenever Voice Guide is active
    LaunchedEffect(Unit) {
        VoiceGuide.speak(context, buildHomeAnnouncement(clock, battery, fastDials.take(maxFastDials), emergency))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 14.dp)
    ) {
        // Top bar: subtle Settings button (left, PIN-protected) + Voice Guide toggle + Emergency shortcut (right)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                color = SurfaceDark,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, BorderSubtle),
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable(
                        role = Role.Button,
                        onClickLabel = "Open Family Settings, PIN required",
                        onClick = onSettingsClick
                    )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_settings),
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Settings",
                        color = TextSecondary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = if (voiceGuideEnabled) AccentGreen.copy(alpha = 0.2f) else SurfaceDark,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, if (voiceGuideEnabled) AccentGreen else BorderSubtle),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable(
                            role = Role.Button,
                            onClickLabel = if (voiceGuideEnabled) {
                                "Turn voice guide off"
                            } else {
                                "Turn voice guide on"
                            },
                            onClick = { onToggleVoiceGuide(!voiceGuideEnabled) }
                        )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_volume),
                            contentDescription = null,
                            tint = if (voiceGuideEnabled) AccentGreen else TextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = if (voiceGuideEnabled) "VOICE ON" else "VOICE OFF",
                            color = if (voiceGuideEnabled) AccentGreen else TextSecondary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                if (emergency.phoneNumber.isNotBlank()) {
                    Surface(
                        color = Color(emergency.colorPreset.background),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, Color(emergency.colorPreset.border)),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable(
                                role = Role.Button,
                                onClickLabel = "Call emergency number ${emergency.phoneNumber}",
                                onClick = {
                                    VoiceGuide.speak(
                                        context,
                                        "Calling emergency number ${emergency.phoneNumber}."
                                    )
                                    onCallNumber(emergency.phoneNumber)
                                }
                            )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_phone),
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = emergency.label.ifBlank { "SOS" }.uppercase(),
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        if (!isDefaultLauncher) {
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                color = AccentAmber.copy(alpha = 0.16f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, AccentAmber),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(
                        role = Role.Button,
                        onClickLabel = "Set Saral Home as default Home screen",
                        onClick = {
                            VoiceGuide.speak(context, "Opening the default Home screen picker.")
                            onRequestDefaultLauncher()
                        }
                    )
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)) {
                    Text(
                        text = "Make Saral Home always open",
                        color = AccentAmber,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Tap to set as default Home so this screen opens every time the phone is switched on.",
                        color = TextSecondary,
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Oversized Clock + Extra-Large Battery Readout
        ClockAndBatteryHeader(clock = clock, battery = battery)

        Spacer(modifier = Modifier.height(14.dp))

        // Simple Divider with Brand Title
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HorizontalDivider(modifier = Modifier.weight(1f), color = BorderSubtle, thickness = 1.dp)
            Text(
                text = "SARAL HOME",
                color = TextMuted,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 2.sp,
                modifier = Modifier.padding(horizontal = 12.dp)
            )
            HorizontalDivider(modifier = Modifier.weight(1f), color = BorderSubtle, thickness = 1.dp)
        }

        Spacer(modifier = Modifier.height(14.dp))

        // HUGE full-width Fast Dials panel (easy one-tap calling)
        FastDialsPanel(
            contacts = fastDials,
            maxContacts = maxFastDials,
            onCallNumber = onCallNumber,
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.66f)
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Bottom row: 2 huge solid buttons (default: WhatsApp + Phone)
        if (safeSlots.size >= 2) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.34f),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                BottomTile(
                    slot = safeSlots[0],
                    onLaunchApp = onLaunchApp,
                    onCallNumber = onCallNumber,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
                BottomTile(
                    slot = safeSlots[1],
                    onLaunchApp = onLaunchApp,
                    onCallNumber = onCallNumber,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
            }
        }
    }
}

private fun buildHomeAnnouncement(
    clock: ClockInfo,
    battery: BatteryInfo,
    fastDials: List<FastDialContact>,
    emergency: EmergencyConfig
): String {
    val time = listOf(clock.timeText, clock.amPmText, clock.dateText)
        .filter { it.isNotBlank() }
        .joinToString(" ")
    val batteryText = if (battery.isCharging) {
        "Battery ${battery.percent} percent, charging."
    } else {
        "Battery ${battery.percent} percent."
    }
    val dialsText = when {
        fastDials.isEmpty() -> "No fast dials yet."
        fastDials.size == 1 -> "1 fast dial: ${fastDials.first().name}."
        else -> "${fastDials.size} fast dials: ${fastDials.joinToString(", ") { it.name }}."
    }
    val emergencyText = if (emergency.phoneNumber.isBlank()) {
        ""
    } else {
        " Emergency button ${emergency.label.ifBlank { "SOS" }} dials ${emergency.phoneNumber}."
    }
    return "Saral Home. $time. $batteryText $dialsText$emergencyText"
}

@Composable
private fun ClockAndBatteryHeader(
    clock: ClockInfo,
    battery: BatteryInfo
) {
    val batteryColor = when {
        battery.isCharging -> AccentGreen
        battery.percent <= 15 -> AccentRed
        battery.percent <= 30 -> AccentAmber
        else -> AccentGreen
    }

    val clockDescription = listOf(clock.timeText, clock.amPmText, clock.dateText)
        .filter { it.isNotBlank() }
        .joinToString(" ")
    val batteryDescription = if (battery.isCharging) {
        "Battery ${battery.percent} percent, charging"
    } else {
        "Battery ${battery.percent} percent"
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .clearAndSetSemantics { contentDescription = clockDescription }
        ) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = clock.timeText,
                    style = TextStyle(
                        color = TextPrimary,
                        fontSize = 54.sp,
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum",
                        lineHeight = 56.sp
                    ),
                    maxLines = 1
                )
                if (clock.amPmText.isNotEmpty()) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = clock.amPmText,
                        color = TextPrimary,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = clock.dateText,
                color = TextSecondary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Column(
            modifier = Modifier.clearAndSetSemantics { contentDescription = batteryDescription },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .width(68.dp)
                        .height(34.dp)
                        .border(2.dp, TextSecondary, RoundedCornerShape(7.dp))
                        .padding(4.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    val fillFraction = (battery.percent / 100f).coerceIn(0.06f, 1f)
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(fillFraction)
                            .clip(RoundedCornerShape(4.dp))
                            .background(batteryColor)
                    )
                    if (battery.isCharging) {
                        Icon(
                            painter = painterResource(R.drawable.ic_bolt),
                            contentDescription = "Charging",
                            tint = Color.Black,
                            modifier = Modifier
                                .size(18.dp)
                                .align(Alignment.Center)
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .padding(start = 2.dp)
                        .width(4.dp)
                        .height(14.dp)
                        .clip(RoundedCornerShape(topEnd = 3.dp, bottomEnd = 3.dp))
                        .background(TextSecondary)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${battery.percent}%",
                style = TextStyle(
                    color = if (battery.percent <= 15 && !battery.isCharging) AccentRed else TextPrimary,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum",
                    lineHeight = 38.sp
                )
            )
            Text(
                text = if (battery.isCharging) "CHARGING" else "BATTERY",
                color = TextMuted,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.sp
            )
        }
    }
}

@Composable
private fun FastDialsPanel(
    contacts: List<FastDialContact>,
    maxContacts: Int,
    onCallNumber: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val visibleContacts = remember(contacts, maxContacts) {
        contacts.take(maxContacts.coerceAtLeast(1))
    }
    Surface(
        color = Color(0xFF162133),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(2.dp, BorderSubtle),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 14.dp)
        ) {
            Text(
                text = "FAST DIALS",
                color = TextSecondary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp,
                modifier = Modifier
                    .padding(horizontal = 6.dp)
                    .semantics { heading() }
            )

            Spacer(modifier = Modifier.height(10.dp))

            if (visibleContacts.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(AccentGreen.copy(alpha = 0.2f))
                            .border(2.dp, AccentGreen, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_phone),
                            contentDescription = null,
                            tint = AccentGreen,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "No fast dials yet",
                        color = TextPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Tap Settings (PIN: 1234) → Pick Contact",
                        color = TextMuted,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    visibleContacts.forEachIndexed { index, contact ->
                        BigFastDialRow(
                            position = index + 1,
                            contact = contact,
                            onClick = {
                                VoiceGuide.speak(context, "Calling ${contact.name}.")
                                onCallNumber(contact.phoneNumber)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BigFastDialRow(
    position: Int,
    contact: FastDialContact,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val photoBitmap = remember(contact.photoPath) {
        ContactHelper.loadSavedPhoto(contact.photoPath)
    }
    val initial = remember(contact.name) {
        contact.name.trim().firstOrNull()?.uppercaseChar()?.toString() ?: position.toString()
    }

    Surface(
        color = SurfaceElevated,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.5.dp, BorderSubtle),
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .semantics(mergeDescendants = true) {
                contentDescription = "Fast dial $position, call ${contact.name}"
            }
            .clickable(role = Role.Button, onClickLabel = "Call ${contact.name}", onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = position.toString(),
                color = TextMuted,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.width(24.dp)
            )

            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(AccentGreen.copy(alpha = 0.25f))
                    .border(2.dp, AccentGreen, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (photoBitmap != null) {
                    Image(
                        bitmap = photoBitmap,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Text(
                        text = initial,
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Text(
                text = contact.name,
                color = TextPrimary,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )

            Spacer(modifier = Modifier.width(10.dp))

            Icon(
                painter = painterResource(R.drawable.ic_phone),
                contentDescription = null,
                tint = AccentGreen,
                modifier = Modifier.size(30.dp)
            )
        }
    }
}

@Composable
private fun BottomTile(
    slot: TileSlot,
    onLaunchApp: (TileSlot) -> Unit,
    onCallNumber: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    when (slot.type) {
        TileType.APP -> AppTile(
            slot = slot,
            onClick = { onLaunchApp(slot) },
            modifier = modifier
        )
        TileType.CONTACT -> SingleContactTile(
            slot = slot,
            onClick = { onCallNumber(slot.phoneNumber) },
            modifier = modifier
        )
    }
}

@Composable
private fun AppTile(
    slot: TileSlot,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val bgColor = Color(slot.colorPreset.background)
    val borderColor = Color(slot.colorPreset.border)

    val vectorRes = when (slot.builtInIcon) {
        BuiltInIcon.PHONE -> R.drawable.ic_phone
        BuiltInIcon.CHAT -> R.drawable.ic_chat
        BuiltInIcon.VIDEO -> R.drawable.ic_video
        BuiltInIcon.PERSON -> R.drawable.ic_person
        BuiltInIcon.APPS -> R.drawable.ic_apps
        BuiltInIcon.AUTO -> null
    }

    val appBitmap = remember(slot.packageName, vectorRes) {
        if (vectorRes == null && slot.packageName.isNotBlank()) {
            AppHelper.getAppIcon(context, slot.packageName)
        } else {
            null
        }
    }

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(2.dp, borderColor),
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .clickable(
                role = Role.Button,
                onClickLabel = "Open ${slot.label}",
                onClick = onClick
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (vectorRes != null) {
                Icon(
                    painter = painterResource(vectorRes),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(66.dp)
                )
            } else if (appBitmap != null) {
                Box(
                    modifier = Modifier
                        .size(70.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color.White)
                        .padding(6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        bitmap = appBitmap,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            } else {
                Icon(
                    painter = painterResource(R.drawable.ic_apps),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(66.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = slot.label.uppercase(),
                color = Color.White,
                fontSize = 21.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            if (slot.subtitle.isNotBlank()) {
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = slot.subtitle,
                    color = Color.White.copy(alpha = 0.88f),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun SingleContactTile(
    slot: TileSlot,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val bgColor = Color(slot.colorPreset.background)
    val borderColor = Color(slot.colorPreset.border)
    val photoBitmap = remember(slot.photoPath) {
        ContactHelper.loadSavedPhoto(slot.photoPath)
    }
    val initial = remember(slot.label) {
        slot.label.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "?"
    }

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(2.dp, borderColor),
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .clickable(
                role = Role.Button,
                onClickLabel = "Call ${slot.label}",
                onClick = {
                    VoiceGuide.speak(context, "Calling ${slot.label}.")
                    onClick()
                }
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.22f))
                    .border(3.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (photoBitmap != null) {
                    Image(
                        bitmap = photoBitmap,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Text(
                        text = initial,
                        color = Color.White,
                        fontSize = 34.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = slot.label.uppercase(),
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(4.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(R.drawable.ic_phone),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = if (slot.subtitle.isNotBlank()) slot.subtitle else "TAP TO CALL",
                    color = Color.White.copy(alpha = 0.92f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }
        }
    }
}
