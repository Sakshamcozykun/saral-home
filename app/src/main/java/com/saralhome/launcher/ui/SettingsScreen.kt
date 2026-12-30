package com.saralhome.launcher.ui

import android.app.Activity
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.saralhome.launcher.R
import com.saralhome.launcher.data.BuiltInIcon
import com.saralhome.launcher.data.EmergencyConfig
import com.saralhome.launcher.data.FastDialContact
import com.saralhome.launcher.data.LauncherPrefs
import com.saralhome.launcher.data.MAX_FAST_DIALS_LIMIT
import com.saralhome.launcher.data.MIN_FAST_DIALS
import com.saralhome.launcher.data.TileColorPreset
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
import com.saralhome.launcher.util.ContactHelper
import com.saralhome.launcher.util.InstalledApp
import com.saralhome.launcher.util.VoiceGuide
import java.util.UUID

@Composable
fun SettingsScreen(
    bottomSlots: List<TileSlot>,
    fastDials: List<FastDialContact>,
    emergency: EmergencyConfig,
    maxFastDials: Int,
    hasCallPermission: Boolean,
    hasPhoneStatePermission: Boolean,
    hasOverlayPermission: Boolean,
    autoReturnAfterCall: Boolean,
    isDefaultLauncher: Boolean,
    voiceGuideEnabled: Boolean,
    onBack: () -> Unit,
    onUpdateBottomSlot: (TileSlot) -> Unit,
    onUpdateFastDials: (List<FastDialContact>) -> Unit,
    onUpdateEmergency: (EmergencyConfig) -> Unit,
    onChangeMaxFastDials: (Int) -> Unit,
    onToggleAutoReturnAfterCall: (Boolean) -> Unit,
    onToggleVoiceGuide: (Boolean) -> Unit,
    onRequestCallAndPhonePermissions: () -> Unit,
    onRequestDefaultLauncher: () -> Unit,
    onChangePin: (String) -> Unit,
    onShowSetupTip: () -> Unit
) {
    val context = LocalContext.current
    val installedApps = remember { AppHelper.getInstalledApps(context) }
    val otherLaunchers = remember { AppHelper.getOtherLaunchers(context) }

    var editingSlot by remember { mutableStateOf<TileSlot?>(null) }
    var showAllAppsDialog by remember { mutableStateOf(false) }
    var showLauncherChooser by remember { mutableStateOf(false) }
    var showManualContactDialog by remember { mutableStateOf(false) }
    var showChangePinDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        VoiceGuide.speak(context, "Family Settings.")
    }

    val addFastDialPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val uri = result.data?.data ?: return@rememberLauncherForActivityResult
            val picked = ContactHelper.readPickedContact(context, uri) ?: return@rememberLauncherForActivityResult
            if (fastDials.size >= maxFastDials) {
                Toast.makeText(
                    context,
                    "Maximum $maxFastDials contacts in Fast Dials.",
                    Toast.LENGTH_SHORT
                ).show()
                return@rememberLauncherForActivityResult
            }
            val updated = fastDials + FastDialContact(
                id = UUID.randomUUID().toString(),
                name = picked.name,
                phoneNumber = picked.phoneNumber,
                photoPath = picked.photoPath
            )
            onUpdateFastDials(updated)
            Toast.makeText(context, "Added ${picked.name} to Fast Dials", Toast.LENGTH_SHORT).show()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(SurfaceDark)
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    painter = painterResource(R.drawable.ic_back),
                    contentDescription = "Back",
                    tint = TextPrimary
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Column {
                Text(
                    text = "Family Settings",
                    color = TextPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "PIN protected • 100% offline",
                    color = TextMuted,
                    fontSize = 12.sp
                )
            }
        }

        HorizontalDivider(color = BorderSubtle, thickness = 1.dp)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Section 0: In-app Voice Guide (read-aloud) switch
            SettingsSection(
                title = "Voice Guide (Read Aloud)",
                subtitle = "Built into Saral Home. No Android settings, no extra permissions — works offline with the phone's own voice."
            ) {
                Surface(
                    color = SurfaceElevated,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, BorderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (voiceGuideEnabled) "Voice Guide: ON" else "Voice Guide: OFF",
                                color = if (voiceGuideEnabled) AccentGreen else TextPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Reads the Home screen, fast dials, PIN keys and buttons aloud.",
                                color = TextMuted,
                                fontSize = 12.sp,
                                lineHeight = 16.sp
                            )
                        }
                        Switch(
                            checked = voiceGuideEnabled,
                            onCheckedChange = onToggleVoiceGuide,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.Black,
                                checkedTrackColor = AccentGreen
                            ),
                            modifier = Modifier.semantics {
                                contentDescription = "Voice Guide read aloud"
                            }
                        )
                    }
                }
                Text(
                    text = "The same switch is on the Home screen: VOICE ON / VOICE OFF.",
                    color = TextMuted,
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )
                ActionRowButton(
                    title = "Phone-wide Voice (TalkBack)",
                    subtitle = "To read other apps and the whole phone aloud too, open Android Accessibility settings and turn on TalkBack. Voice Guide pauses automatically while TalkBack is on.",
                    onClick = { AppHelper.openAccessibilitySettings(context) }
                )
            }

            // Section 1: Fast Dials Contacts (Main Home Screen Card)
            SettingsSection(
                title = "Fast Dials Contacts (${fastDials.size}/$maxFastDials)",
                subtitle = "Big one-tap direct-call buttons shown at the center of the home screen."
            ) {
                if (fastDials.isEmpty()) {
                    Text(
                        text = "No contacts added yet. Tap 'Pick Contact' to add family members.",
                        color = TextMuted,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(vertical = 6.dp)
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        fastDials.forEachIndexed { index, contact ->
                            FastDialManageRow(
                                contact = contact,
                                canMoveUp = index > 0,
                                canMoveDown = index < fastDials.lastIndex,
                                onMoveUp = {
                                    val mutable = fastDials.toMutableList()
                                    val tmp = mutable[index - 1]
                                    mutable[index - 1] = mutable[index]
                                    mutable[index] = tmp
                                    onUpdateFastDials(mutable)
                                },
                                onMoveDown = {
                                    val mutable = fastDials.toMutableList()
                                    val tmp = mutable[index + 1]
                                    mutable[index + 1] = mutable[index]
                                    mutable[index] = tmp
                                    onUpdateFastDials(mutable)
                                },
                                onDelete = {
                                    ContactHelper.deleteSavedPhoto(contact.photoPath)
                                    onUpdateFastDials(fastDials.filterNot { it.id == contact.id })
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Increase or decrease how many contacts can be pinned to Fast Dials
                val canDecreaseLimit = maxFastDials > maxOf(MIN_FAST_DIALS, fastDials.size)
                val canIncreaseLimit = maxFastDials < MAX_FAST_DIALS_LIMIT
                Surface(
                    color = SurfaceElevated,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, BorderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Maximum Fast Dial contacts",
                                color = TextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Currently $maxFastDials (allowed $MIN_FAST_DIALS–$MAX_FAST_DIALS_LIMIT). Cannot be set below the number of saved contacts.",
                                color = TextMuted,
                                fontSize = 12.sp,
                                lineHeight = 17.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SmallStepButton(
                                text = "−",
                                enabled = canDecreaseLimit,
                                onClick = { onChangeMaxFastDials(maxFastDials - 1) }
                            )
                            Text(
                                text = maxFastDials.toString(),
                                color = TextPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            SmallStepButton(
                                text = "+",
                                enabled = canIncreaseLimit,
                                onClick = { onChangeMaxFastDials(maxFastDials + 1) }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                val canAddMore = fastDials.size < maxFastDials
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            try {
                                addFastDialPicker.launch(ContactHelper.createContactPickerIntent())
                            } catch (_: Exception) {
                                Toast.makeText(context, "Contact picker not available.", Toast.LENGTH_SHORT).show()
                            }
                        },
                        enabled = canAddMore,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AccentGreen,
                            contentColor = Color.Black
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_add),
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Pick Contact", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = { showManualContactDialog = true },
                        enabled = canAddMore,
                        border = BorderStroke(1.dp, BorderSubtle),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Type Manually", color = TextPrimary, fontSize = 13.sp)
                    }
                }
            }

            // Section 1b: Emergency Services shortcut (small colored button on Home)
            SettingsSection(
                title = "Emergency Services",
                subtitle = "Small button at the top-right of the Home screen. Program it to 112, 100, 108, 101 or any custom number, and pick its color."
            ) {
                EmergencySettingsEditor(
                    emergency = emergency,
                    onSave = onUpdateEmergency
                )
            }

            // Section 2: Direct Call & Auto-Return after Call
            SettingsSection(
                title = "Direct Call & Auto-Return",
                subtitle = "Calls connect immediately (no keypad) and automatically return to Saral Home when the call ends."
            ) {
                if (!hasCallPermission || !hasPhoneStatePermission) {
                    Surface(
                        color = AccentAmber.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, AccentAmber),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "Phone permissions needed",
                                color = TextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "• Direct Calling: ${if (hasCallPermission) "ON ✓" else "OFF"}\n• Call-End Detection: ${if (hasPhoneStatePermission) "ON ✓" else "OFF"}",
                                color = TextSecondary,
                                fontSize = 12.sp,
                                lineHeight = 18.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = onRequestCallAndPhonePermissions,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AccentAmber,
                                    contentColor = Color.Black
                                ),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Enable Direct Call & Auto-Return", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                } else {
                    Text(
                        text = "Direct Calling: ON ✓   •   Call-End Detection: ON ✓",
                        color = AccentGreen,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                // Toggle for Auto-Return after call
                Surface(
                    color = SurfaceElevated,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, BorderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Auto-return Home after call ends",
                                color = TextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "No need to press Back after hanging up.",
                                color = TextMuted,
                                fontSize = 12.sp
                            )
                        }
                        Switch(
                            checked = autoReturnAfterCall,
                            onCheckedChange = onToggleAutoReturnAfterCall,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.Black,
                                checkedTrackColor = AccentGreen
                            ),
                            modifier = Modifier.semantics {
                                contentDescription = "Auto-return Home after call ends"
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                ActionRowButton(
                    title = if (hasOverlayPermission) {
                        "Display Over Other Apps (Allowed ✓)"
                    } else {
                        "Allow Display Over Other Apps (Recommended)"
                    },
                    subtitle = if (hasOverlayPermission) {
                        "Guaranteed auto-return to Home after a call ends."
                    } else {
                        "Important on Samsung / Xiaomi / Vivo / Oppo / OnePlus so Saral Home always pops back after calls."
                    },
                    accent = if (hasOverlayPermission) AccentGreen else AccentAmber,
                    onClick = { ContactHelper.openOverlaySettings(context) }
                )
            }

            // Section 3: Bottom 2 Buttons
            SettingsSection(
                title = "Bottom Buttons (2 Buttons)",
                subtitle = "Tap either button to change the pinned app, speed-dial contact, label, or color."
            ) {
                if (bottomSlots.size >= 2) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SlotPreviewCard(
                            slot = bottomSlots[0],
                            onClick = { editingSlot = bottomSlots[0] },
                            modifier = Modifier.weight(1f)
                        )
                        SlotPreviewCard(
                            slot = bottomSlots[1],
                            onClick = { editingSlot = bottomSlots[1] },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Section 4: Full App Drawer (PIN-protected)
            SettingsSection(
                title = "All Apps",
                subtitle = "Open any installed app on this phone (hidden from the main home screen)."
            ) {
                Button(
                    onClick = { showAllAppsDialog = true },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SurfaceElevated,
                        contentColor = TextPrimary
                    ),
                    border = BorderStroke(1.dp, BorderSubtle),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_apps),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Open Full App List (${installedApps.size})", fontWeight = FontWeight.SemiBold)
                }
            }

            // Section 5: Launcher & Safety Setup
            SettingsSection(
                title = "Launcher & Phone Setup",
                subtitle = "Switch between Saral Home and your normal home screen, updates, and safety settings."
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ActionRowButton(
                        title = if (isDefaultLauncher) "Default Home Screen (Active ✓)" else "Set as Default Home Screen",
                        subtitle = if (isDefaultLauncher) "Saral Home opens when Home is pressed." else "Tap to make Saral Home your launcher.",
                        accent = if (isDefaultLauncher) AccentGreen else AccentAmber,
                        onClick = onRequestDefaultLauncher
                    )
                    ActionRowButton(
                        title = "Switch Back to Normal Home Screen",
                        subtitle = "Opens Default Home App settings so you can pick your phone's original launcher.",
                        accent = AccentRed,
                        onClick = { AppHelper.openHomeSettings(context) }
                    )
                    if (otherLaunchers.isNotEmpty()) {
                        ActionRowButton(
                            title = "Open Normal Home (Temporarily)",
                            subtitle = if (otherLaunchers.size == 1) {
                                "Launch ${otherLaunchers.first().label} right now without changing default."
                            } else {
                                "Choose another installed launcher to open right now."
                            },
                            onClick = {
                                if (otherLaunchers.size == 1) {
                                    AppHelper.launchHomeApp(context, otherLaunchers.first().packageName)
                                } else {
                                    showLauncherChooser = true
                                }
                            }
                        )
                    }
                    ActionRowButton(
                        title = "Check for Updates (GitHub Releases)",
                        subtitle = "Opens GitHub Releases in browser to download the latest APK (keeps Saral Home offline).",
                        onClick = {
                            AppHelper.openExternalUrl(
                                context,
                                "https://github.com/Harsimran-singh-7765/saral-home/releases"
                            )
                        }
                    )
                    ActionRowButton(
                        title = "Private DNS (Ad Blocking)",
                        subtitle = "Copy $PRIVATE_DNS_HOST and open Network settings.",
                        onClick = {
                            AppHelper.copyToClipboard(context, "Private DNS", PRIVATE_DNS_HOST)
                            AppHelper.openNetworkSettings(context)
                        }
                    )
                    ActionRowButton(
                        title = "App Pinning (Stop Accidental Exits)",
                        subtitle = "Open Security settings to turn on App / Screen pinning.",
                        onClick = { AppHelper.openSecuritySettings(context) }
                    )
                    ActionRowButton(
                        title = "Open Android Settings",
                        subtitle = "Wi-Fi, Display, Volume, Apps, and more.",
                        onClick = { AppHelper.openSystemSettings(context) }
                    )
                    ActionRowButton(
                        title = "Change 4-Digit PIN",
                        subtitle = "Update the PIN used to open Family Settings.",
                        onClick = { showChangePinDialog = true }
                    )
                    ActionRowButton(
                        title = "Show One-Time Setup Guide",
                        subtitle = "View the setup checklist again.",
                        onClick = onShowSetupTip
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    editingSlot?.let { slot ->
        EditSlotDialog(
            slot = slot,
            installedApps = installedApps,
            onSave = { updated ->
                onUpdateBottomSlot(updated)
                editingSlot = null
            },
            onDismiss = { editingSlot = null }
        )
    }

    if (showAllAppsDialog) {
        AppPickerDialog(
            title = "All Installed Apps",
            apps = installedApps,
            onSelect = { app ->
                showAllAppsDialog = false
                AppHelper.launchApp(context, app.packageName)
            },
            onDismiss = { showAllAppsDialog = false }
        )
    }

    if (showLauncherChooser) {
        AppPickerDialog(
            title = "Choose Home Launcher",
            apps = otherLaunchers,
            onSelect = { launcher ->
                showLauncherChooser = false
                AppHelper.launchHomeApp(context, launcher.packageName)
            },
            onDismiss = { showLauncherChooser = false }
        )
    }

    if (showManualContactDialog) {
        ManualContactDialog(
            onSave = { name, number ->
                val updated = fastDials + FastDialContact(
                    id = UUID.randomUUID().toString(),
                    name = name,
                    phoneNumber = number
                )
                onUpdateFastDials(updated)
                showManualContactDialog = false
                Toast.makeText(context, "Added $name to Fast Dials", Toast.LENGTH_SHORT).show()
            },
            onDismiss = { showManualContactDialog = false }
        )
    }

    if (showChangePinDialog) {
        ChangePinDialog(
            onSavePin = { newPin ->
                onChangePin(newPin)
                showChangePinDialog = false
                Toast.makeText(context, "PIN updated successfully.", Toast.LENGTH_SHORT).show()
            },
            onDismiss = { showChangePinDialog = false }
        )
    }
}

@Composable
private fun SettingsSection(
    title: String,
    subtitle: String,
    content: @Composable () -> Unit
) {
    Surface(
        color = SurfaceDark,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, BorderSubtle),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                color = TextPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = subtitle,
                color = TextMuted,
                fontSize = 12.sp,
                lineHeight = 17.sp
            )
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun SlotPreviewCard(
    slot: TileSlot,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val typeLabel = if (slot.type == TileType.APP) "App" else "Speed Dial"
    val positionLabel = if (slot.index == 0) "LEFT" else "RIGHT"

    Surface(
        color = Color(slot.colorPreset.background),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.5.dp, Color(slot.colorPreset.border)),
        modifier = modifier
            .height(92.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(
                role = Role.Button,
                onClickLabel = "Edit ${slot.label} button",
                onClick = onClick
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "$positionLabel • $typeLabel",
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
            Column {
                Text(
                    text = slot.label,
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Tap to edit",
                    color = Color.White.copy(alpha = 0.78f),
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
private fun FastDialManageRow(
    contact: FastDialContact,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onDelete: () -> Unit
) {
    val photoBitmap = remember(contact.photoPath) {
        ContactHelper.loadSavedPhoto(contact.photoPath)
    }
    val initial = contact.name.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "?"

    Surface(
        color = SurfaceElevated,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, BorderSubtle),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(AccentGreen.copy(alpha = 0.25f))
                    .border(1.dp, AccentGreen, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (photoBitmap != null) {
                    Image(
                        bitmap = photoBitmap,
                        contentDescription = contact.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Text(
                        text = initial,
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = contact.name,
                    color = TextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = contact.phoneNumber,
                    color = TextMuted,
                    fontSize = 12.sp,
                    maxLines = 1
                )
            }
            IconButton(
                onClick = onMoveUp,
                enabled = canMoveUp,
                modifier = Modifier.size(34.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_arrow_up),
                    contentDescription = "Move ${contact.name} up",
                    tint = if (canMoveUp) TextSecondary else TextMuted.copy(alpha = 0.35f)
                )
            }
            IconButton(
                onClick = onMoveDown,
                enabled = canMoveDown,
                modifier = Modifier.size(34.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_arrow_down),
                    contentDescription = "Move ${contact.name} down",
                    tint = if (canMoveDown) TextSecondary else TextMuted.copy(alpha = 0.35f)
                )
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(34.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_delete),
                    contentDescription = "Remove ${contact.name} from fast dials",
                    tint = AccentRed
                )
            }
        }
    }
}

@Composable
private fun ActionRowButton(
    title: String,
    subtitle: String,
    accent: Color = TextPrimary,
    onClick: () -> Unit
) {
    Surface(
        color = SurfaceElevated,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, BorderSubtle),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(role = Role.Button, onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            Text(
                text = title,
                color = accent,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                color = TextMuted,
                fontSize = 12.sp,
                lineHeight = 17.sp
            )
        }
    }
}

@Composable
private fun EditSlotDialog(
    slot: TileSlot,
    installedApps: List<InstalledApp>,
    onSave: (TileSlot) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var type by remember { mutableStateOf(slot.type) }
    var label by remember { mutableStateOf(slot.label) }
    var subtitle by remember { mutableStateOf(slot.subtitle) }
    var packageName by remember { mutableStateOf(slot.packageName) }
    var phoneNumber by remember { mutableStateOf(slot.phoneNumber) }
    var photoPath by remember { mutableStateOf(slot.photoPath) }
    var colorPreset by remember { mutableStateOf(slot.colorPreset) }
    var builtInIcon by remember { mutableStateOf(slot.builtInIcon) }
    var showAppPicker by remember { mutableStateOf(false) }

    val contactPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val uri = result.data?.data ?: return@rememberLauncherForActivityResult
            val picked = ContactHelper.readPickedContact(context, uri) ?: return@rememberLauncherForActivityResult
            label = picked.name
            phoneNumber = picked.phoneNumber
            subtitle = "TAP TO CALL"
            if (picked.photoPath.isNotBlank()) {
                photoPath = picked.photoPath
            }
        }
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary,
        focusedBorderColor = AccentGreen,
        unfocusedBorderColor = BorderSubtle,
        focusedLabelColor = AccentGreen,
        unfocusedLabelColor = TextMuted
    )

    val titleName = if (slot.index == 0) "Edit Left Button" else "Edit Right Button"

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = SurfaceDark,
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.dp, BorderSubtle),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .heightIn(max = 680.dp)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = titleName,
                    color = TextPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )

                // Type Selector
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        TileType.APP to "App",
                        TileType.CONTACT to "Speed Dial"
                    ).forEach { (option, title) ->
                        val selected = type == option
                        Surface(
                            color = if (selected) AccentGreen else SurfaceElevated,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, if (selected) AccentGreen else BorderSubtle),
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .selectable(
                                    selected = selected,
                                    role = Role.RadioButton,
                                    onClick = {
                                        type = option
                                        if (option == TileType.CONTACT && subtitle.isBlank()) {
                                            subtitle = "TAP TO CALL"
                                        }
                                    }
                                )
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = title,
                                    color = if (selected) Color.Black else TextPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                when (type) {
                    TileType.APP -> {
                        val selectedAppName = installedApps.firstOrNull { it.packageName == packageName }?.label
                        Button(
                            onClick = { showAppPicker = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SurfaceElevated,
                                contentColor = TextPrimary
                            ),
                            border = BorderStroke(1.dp, AccentGreen),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (selectedAppName != null) "App: $selectedAppName (Change)" else "Choose Installed App",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    TileType.CONTACT -> {
                        Button(
                            onClick = {
                                try {
                                    contactPicker.launch(ContactHelper.createContactPickerIntent())
                                } catch (_: Exception) {
                                    Toast.makeText(context, "Contact picker not available.", Toast.LENGTH_SHORT).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AccentGreen,
                                contentColor = Color.Black
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Pick Contact from Phone", fontWeight = FontWeight.Bold)
                        }

                        OutlinedTextField(
                            value = phoneNumber,
                            onValueChange = { phoneNumber = it },
                            label = { Text("Phone Number") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = { Text("Button Label") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = subtitle,
                    onValueChange = { subtitle = it },
                    label = { Text("Small Subtitle (Optional)") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "Button Color",
                    color = TextSecondary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TileColorPreset.entries.forEach { preset ->
                        val selected = colorPreset == preset
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color(preset.background))
                                .border(
                                    width = if (selected) 3.dp else 1.dp,
                                    color = if (selected) Color.White else Color(preset.border),
                                    shape = CircleShape
                                )
                                .semantics { contentDescription = "${preset.displayName} color" }
                                .selectable(
                                    selected = selected,
                                    role = Role.RadioButton,
                                    onClick = { colorPreset = preset }
                                )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        border = BorderStroke(1.dp, BorderSubtle),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text("Cancel", color = TextPrimary)
                    }
                    Button(
                        onClick = {
                            if (type == TileType.CONTACT && phoneNumber.isBlank()) {
                                Toast.makeText(context, "Please pick or type a phone number.", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            if (type == TileType.APP && packageName.isBlank()) {
                                Toast.makeText(context, "Please choose an app first.", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            val finalLabel = label.trim().ifEmpty {
                                if (type == TileType.CONTACT) phoneNumber.trim() else "APP"
                            }
                            onSave(
                                slot.copy(
                                    type = type,
                                    label = finalLabel,
                                    subtitle = subtitle.trim(),
                                    packageName = if (type == TileType.APP) packageName else "",
                                    phoneNumber = if (type == TileType.CONTACT) phoneNumber.trim() else "",
                                    photoPath = if (type == TileType.CONTACT) photoPath else "",
                                    colorPreset = colorPreset,
                                    builtInIcon = builtInIcon
                                )
                            )
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AccentGreen,
                            contentColor = Color.Black
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text("Save", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    if (showAppPicker) {
        AppPickerDialog(
            title = "Select App",
            apps = installedApps,
            onSelect = { app ->
                packageName = app.packageName
                label = app.label.uppercase()
                subtitle = ""
                builtInIcon = guessBuiltInIcon(app.packageName)
                showAppPicker = false
            },
            onDismiss = { showAppPicker = false }
        )
    }
}

private fun guessBuiltInIcon(packageName: String): BuiltInIcon {
    val pkg = packageName.lowercase()
    return when {
        pkg.contains("dialer") || pkg.contains("telecom") -> BuiltInIcon.PHONE
        pkg.contains("whatsapp") -> BuiltInIcon.CHAT
        pkg.contains("youtube") -> BuiltInIcon.VIDEO
        else -> BuiltInIcon.AUTO
    }
}

@Composable
private fun AppPickerDialog(
    title: String,
    apps: List<InstalledApp>,
    onSelect: (InstalledApp) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    val filtered = remember(apps, query) {
        if (query.isBlank()) apps else apps.filter {
            it.label.contains(query, ignoreCase = true)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = SurfaceDark,
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.dp, BorderSubtle),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 32.dp)
                .heightIn(min = 320.dp, max = 680.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = title,
                    color = TextPrimary,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search apps...", color = TextMuted) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = AccentGreen,
                        unfocusedBorderColor = BorderSubtle
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(filtered, key = { it.packageName }) { app ->
                        val icon = remember(app.packageName) {
                            AppHelper.getAppIcon(context, app.packageName)
                        }
                        Surface(
                            color = SurfaceElevated,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(
                                    role = Role.Button,
                                    onClickLabel = "Select ${app.label}",
                                    onClick = { onSelect(app) }
                                )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (icon != null) {
                                    Image(
                                        bitmap = icon,
                                        contentDescription = null,
                                        modifier = Modifier.size(36.dp)
                                    )
                                } else {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_apps),
                                        contentDescription = null,
                                        tint = TextSecondary,
                                        modifier = Modifier.size(32.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = app.label,
                                    color = TextPrimary,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onDismiss,
                    border = BorderStroke(1.dp, BorderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Close", color = TextPrimary)
                }
            }
        }
    }
}

@Composable
private fun ManualContactDialog(
    onSave: (name: String, phoneNumber: String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var name by remember { mutableStateOf("") }
    var number by remember { mutableStateOf("") }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary,
        focusedBorderColor = AccentGreen,
        unfocusedBorderColor = BorderSubtle,
        focusedLabelColor = AccentGreen,
        unfocusedLabelColor = TextMuted
    )

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = SurfaceDark,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, BorderSubtle),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Add Speed-Dial Contact",
                    color = TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name (e.g., Beta, Mummy)") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = number,
                    onValueChange = { number = it },
                    label = { Text("Phone Number") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        border = BorderStroke(1.dp, BorderSubtle),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Cancel", color = TextPrimary)
                    }
                    Button(
                        onClick = {
                            if (name.isBlank() || number.isBlank()) {
                                Toast.makeText(context, "Enter both name and number.", Toast.LENGTH_SHORT).show()
                            } else {
                                onSave(name.trim(), number.trim())
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AccentGreen,
                            contentColor = Color.Black
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Add", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun ChangePinDialog(
    onSavePin: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var pin1 by remember { mutableStateOf("") }
    var pin2 by remember { mutableStateOf("") }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary,
        focusedBorderColor = AccentGreen,
        unfocusedBorderColor = BorderSubtle,
        focusedLabelColor = AccentGreen,
        unfocusedLabelColor = TextMuted
    )

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = SurfaceDark,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, BorderSubtle),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Change 4-Digit PIN",
                    color = TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                OutlinedTextField(
                    value = pin1,
                    onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) pin1 = it },
                    label = { Text("New 4-digit PIN") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = pin2,
                    onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) pin2 = it },
                    label = { Text("Confirm new PIN") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        border = BorderStroke(1.dp, BorderSubtle),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Cancel", color = TextPrimary)
                    }
                    Button(
                        onClick = {
                            when {
                                pin1.length != 4 -> Toast.makeText(context, "PIN must be exactly 4 digits.", Toast.LENGTH_SHORT).show()
                                pin1 != pin2 -> Toast.makeText(context, "PINs do not match.", Toast.LENGTH_SHORT).show()
                                else -> onSavePin(pin1)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AccentGreen,
                            contentColor = Color.Black
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Save PIN", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun SmallStepButton(
    text: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Surface(
        color = if (enabled) AccentGreen else SurfaceDark,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, BorderSubtle),
        modifier = Modifier
            .size(38.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(enabled = enabled, onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = text,
                color = if (enabled) Color.Black else TextMuted,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun EmergencySettingsEditor(
    emergency: EmergencyConfig,
    onSave: (EmergencyConfig) -> Unit
) {
    val context = LocalContext.current
    var label by remember(emergency) { mutableStateOf(emergency.label) }
    var phoneNumber by remember(emergency) { mutableStateOf(emergency.phoneNumber) }
    var colorPreset by remember(emergency) { mutableStateOf(emergency.colorPreset) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary,
        focusedBorderColor = AccentGreen,
        unfocusedBorderColor = BorderSubtle,
        focusedLabelColor = AccentGreen,
        unfocusedLabelColor = TextMuted
    )

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Quick number presets",
            color = TextSecondary,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                "112" to "All-in-one",
                "100" to "Police",
                "108" to "Ambulance",
                "101" to "Fire"
            ).forEach { (number, service) ->
                val selected = phoneNumber.trim() == number
                Surface(
                    color = if (selected) AccentRed else SurfaceElevated,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, if (selected) AccentRed else BorderSubtle),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .semantics(mergeDescendants = true) {
                            contentDescription = "$number $service${if (selected) ", selected" else ""}"
                        }
                        .clickable(
                            role = Role.RadioButton,
                            onClickLabel = "Use $number $service"
                        ) { phoneNumber = number }
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = number,
                            color = if (selected) Color.White else TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = service,
                            color = if (selected) Color.White.copy(alpha = 0.9f) else TextMuted,
                            fontSize = 10.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        OutlinedTextField(
            value = label,
            onValueChange = { label = it },
            label = { Text("Button Label") },
            singleLine = true,
            colors = fieldColors,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = phoneNumber,
            onValueChange = { phoneNumber = it },
            label = { Text("Emergency Phone Number") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            colors = fieldColors,
            modifier = Modifier.fillMaxWidth()
        )

        Text(
            text = "Button Color",
            color = TextSecondary,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TileColorPreset.entries.forEach { preset ->
                val selected = colorPreset == preset
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color(preset.background))
                        .border(
                            width = if (selected) 3.dp else 1.dp,
                            color = if (selected) Color.White else Color(preset.border),
                            shape = CircleShape
                        )
                        .semantics { contentDescription = "${preset.displayName} color" }
                        .clickable(
                            role = Role.RadioButton,
                            onClickLabel = "Use ${preset.displayName} color"
                        ) { colorPreset = preset }
                )
            }
        }

        Button(
            onClick = {
                val cleanNumber = phoneNumber.trim()
                if (cleanNumber.isEmpty()) {
                    Toast.makeText(context, "Enter an emergency phone number.", Toast.LENGTH_SHORT).show()
                    return@Button
                }
                onSave(
                    EmergencyConfig(
                        label = label.trim().ifEmpty { "SOS" },
                        phoneNumber = cleanNumber,
                        colorPreset = colorPreset
                    )
                )
                Toast.makeText(context, "Emergency button saved.", Toast.LENGTH_SHORT).show()
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = AccentRed,
                contentColor = Color.White
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save Emergency Button", fontWeight = FontWeight.Bold)
        }
    }
}
