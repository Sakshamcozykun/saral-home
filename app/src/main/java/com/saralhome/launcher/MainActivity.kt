package com.saralhome.launcher

import android.Manifest
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.saralhome.launcher.data.LauncherPrefs
import com.saralhome.launcher.ui.HomeScreen
import com.saralhome.launcher.ui.PinDialog
import com.saralhome.launcher.ui.SettingsScreen
import com.saralhome.launcher.ui.SetupTipDialog
import com.saralhome.launcher.ui.theme.BgDark
import com.saralhome.launcher.ui.theme.SaralHomeTheme
import com.saralhome.launcher.util.AppHelper
import com.saralhome.launcher.util.ContactHelper
import com.saralhome.launcher.util.VoiceGuide

class MainActivity : ComponentActivity() {

    private lateinit var prefs: LauncherPrefs

    override fun onDestroy() {
        super.onDestroy()
        if (isFinishing) {
            VoiceGuide.stop()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = LauncherPrefs(this)

        val darkBar = BgDark.toArgb()
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(darkBar),
            navigationBarStyle = SystemBarStyle.dark(darkBar)
        )

        setContent {
            SaralHomeTheme {
                val context = LocalContext.current
                val lifecycleOwner = LocalLifecycleOwner.current

                var config by remember { mutableStateOf(prefs.loadConfig()) }
                var showPinDialog by remember { mutableStateOf(false) }
                var showSettings by remember { mutableStateOf(false) }
                var showSetupTip by remember { mutableStateOf(!config.setupTipShown) }
                var pendingCallNumber by remember { mutableStateOf<String?>(null) }

                var hasCallPermission by remember { mutableStateOf(ContactHelper.hasCallPermission(context)) }
                var hasPhoneStatePermission by remember { mutableStateOf(ContactHelper.hasPhoneStatePermission(context)) }
                var hasOverlayPermission by remember { mutableStateOf(ContactHelper.hasOverlayPermission(context)) }
                var isDefaultLauncher by remember { mutableStateOf(AppHelper.isDefaultLauncher(context)) }

                // Refresh live permission states whenever returning to Saral Home
                DisposableEffect(lifecycleOwner) {
                    val observer = LifecycleEventObserver { _, event ->
                        if (event == Lifecycle.Event.ON_RESUME) {
                            hasCallPermission = ContactHelper.hasCallPermission(context)
                            hasPhoneStatePermission = ContactHelper.hasPhoneStatePermission(context)
                            hasOverlayPermission = ContactHelper.hasOverlayPermission(context)
                            isDefaultLauncher = AppHelper.isDefaultLauncher(context)
                        }
                    }
                    lifecycleOwner.lifecycle.addObserver(observer)
                    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
                }

                val phonePermissionsLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestMultiplePermissions()
                ) { results ->
                    val callGranted = results[Manifest.permission.CALL_PHONE]
                        ?: ContactHelper.hasCallPermission(context)
                    val stateGranted = results[Manifest.permission.READ_PHONE_STATE]
                        ?: ContactHelper.hasPhoneStatePermission(context)
                    hasCallPermission = callGranted
                    hasPhoneStatePermission = stateGranted

                    val pending = pendingCallNumber
                    pendingCallNumber = null
                    if (callGranted && !pending.isNullOrBlank()) {
                        // Place the call immediately right after the user taps Allow!
                        ContactHelper.placeDirectCall(context, pending)
                    } else if (!callGranted && !pending.isNullOrBlank()) {
                        Toast.makeText(
                            context,
                            "Please allow Phone permission in App Info to place direct calls.",
                            Toast.LENGTH_LONG
                        ).show()
                        AppHelper.openAppDetails(context)
                    } else if (callGranted && stateGranted) {
                        Toast.makeText(context, "Direct calling & auto-return enabled!", Toast.LENGTH_SHORT).show()
                    }
                }

                fun requestPhonePermissions() {
                    phonePermissionsLauncher.launch(
                        arrayOf(
                            Manifest.permission.CALL_PHONE,
                            Manifest.permission.READ_PHONE_STATE
                        )
                    )
                }

                fun handleDirectCall(number: String) {
                    val cleaned = number.trim()
                    if (cleaned.isEmpty()) {
                        VoiceGuide.speak(context, "No phone number saved.")
                        Toast.makeText(context, "No phone number saved.", Toast.LENGTH_SHORT).show()
                        return
                    }
                    if (!ContactHelper.placeDirectCall(context, cleaned)) {
                        // Remember the number and request CALL_PHONE + READ_PHONE_STATE right away
                        pendingCallNumber = cleaned
                        VoiceGuide.speak(context, "Phone permission is needed to call. Please allow it.")
                        requestPhonePermissions()
                    }
                }

                fun setVoiceGuide(enabled: Boolean) {
                    if (enabled == config.voiceGuideEnabled) return
                    if (enabled) {
                        prefs.setVoiceGuideEnabled(true)
                        config = config.copy(voiceGuideEnabled = true)
                        VoiceGuide.speak(
                            context,
                            "Voice guide on. Tap any button and I will read it aloud."
                        )
                    } else {
                        VoiceGuide.speakForce(context, "Voice guide off.")
                        prefs.setVoiceGuideEnabled(false)
                        config = config.copy(voiceGuideEnabled = false)
                    }
                }

                val defaultRoleLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.StartActivityForResult()
                ) {
                    isDefaultLauncher = AppHelper.isDefaultLauncher(context)
                }

                fun requestDefaultLauncher() {
                    val roleIntent = AppHelper.createDefaultLauncherRequestIntent(context)
                    if (roleIntent != null) {
                        defaultRoleLauncher.launch(roleIntent)
                    } else {
                        AppHelper.openHomeSettings(context)
                    }
                }

                // Back button on the Home screen does nothing (standard launcher safety)
                BackHandler(enabled = true) {
                    if (showSettings) {
                        showSettings = false
                    } else if (showPinDialog) {
                        showPinDialog = false
                    }
                }

                if (showSettings) {
                    SettingsScreen(
                        bottomSlots = config.bottomSlots,
                        fastDials = config.fastDials,
                        emergency = config.emergency,
                        maxFastDials = config.maxFastDials,
                        hasCallPermission = hasCallPermission,
                        hasPhoneStatePermission = hasPhoneStatePermission,
                        hasOverlayPermission = hasOverlayPermission,
                        autoReturnAfterCall = config.autoReturnAfterCall,
                        isDefaultLauncher = isDefaultLauncher,
                        voiceGuideEnabled = config.voiceGuideEnabled,
                        onBack = { showSettings = false },
                        onUpdateBottomSlot = { updatedSlot ->
                            val newSlots = config.bottomSlots.map {
                                if (it.index == updatedSlot.index) updatedSlot else it
                            }.sortedBy { it.index }
                            prefs.saveBottomSlots(newSlots)
                            config = config.copy(bottomSlots = newSlots)
                            VoiceGuide.speak(context, "Saved.")
                        },
                        onUpdateFastDials = { newList ->
                            prefs.saveFastDials(newList)
                            config = config.copy(fastDials = newList)
                            VoiceGuide.speak(context, "Saved.")
                        },
                        onUpdateEmergency = { updated ->
                            prefs.saveEmergency(updated)
                            config = config.copy(emergency = updated)
                            VoiceGuide.speak(
                                context,
                                "Emergency button saved. ${updated.label}, number ${updated.phoneNumber}."
                            )
                        },
                        onChangeMaxFastDials = { count ->
                            prefs.setMaxFastDials(count)
                            config = config.copy(maxFastDials = prefs.maxFastDials())
                            VoiceGuide.speak(context, "Maximum fast dials, ${prefs.maxFastDials()}.")
                        },
                        onToggleAutoReturnAfterCall = { enabled ->
                            prefs.setAutoReturnAfterCallEnabled(enabled)
                            config = config.copy(autoReturnAfterCall = enabled)
                            VoiceGuide.speak(
                                context,
                                if (enabled) "Auto return after call, on." else "Auto return after call, off."
                            )
                        },
                        onToggleVoiceGuide = { enabled -> setVoiceGuide(enabled) },
                        onRequestCallAndPhonePermissions = { requestPhonePermissions() },
                        onRequestDefaultLauncher = { requestDefaultLauncher() },
                        onChangePin = { newPin ->
                            prefs.setPin(newPin)
                            VoiceGuide.speak(context, "PIN updated.")
                        },
                        onShowSetupTip = { showSetupTip = true }
                    )
                } else {
                    HomeScreen(
                        bottomSlots = config.bottomSlots,
                        fastDials = config.fastDials,
                        emergency = config.emergency,
                        maxFastDials = config.maxFastDials,
                        voiceGuideEnabled = config.voiceGuideEnabled,
                        isDefaultLauncher = isDefaultLauncher,
                        onSettingsClick = { showPinDialog = true },
                        onToggleVoiceGuide = { enabled -> setVoiceGuide(enabled) },
                        onRequestDefaultLauncher = { requestDefaultLauncher() },
                        onLaunchApp = { slot ->
                            VoiceGuide.speak(context, "Opening ${slot.label}.")
                            AppHelper.launchApp(context, slot.packageName, slot.builtInIcon)
                        },
                        onCallNumber = { number -> handleDirectCall(number) }
                    )
                }

                if (showPinDialog) {
                    PinDialog(
                        verifyPin = { prefs.verifyPin(it) },
                        onSuccess = {
                            showPinDialog = false
                            showSettings = true
                        },
                        onDismiss = { showPinDialog = false }
                    )
                }

                if (showSetupTip) {
                    SetupTipDialog(
                        hasCallPermission = hasCallPermission,
                        hasPhoneStatePermission = hasPhoneStatePermission,
                        hasOverlayPermission = hasOverlayPermission,
                        onRequestCallAndPhonePermissions = { requestPhonePermissions() },
                        onRequestDefaultLauncher = { requestDefaultLauncher() },
                        onDismiss = {
                            prefs.markSetupTipShown()
                            config = config.copy(setupTipShown = true)
                            showSetupTip = false
                        }
                    )
                }
            }
        }
    }
}
