package com.saralhome.launcher.data

import androidx.annotation.ColorLong

enum class TileType {
    APP,
    CONTACT
}

enum class BuiltInIcon {
    AUTO,
    PHONE,
    CHAT,
    VIDEO,
    PERSON,
    APPS
}

enum class TileColorPreset(
    val displayName: String,
    @ColorLong val background: Long,
    @ColorLong val border: Long
) {
    TEAL("Teal", 0xFF177A62, 0xFF2FA386),
    GREEN("Green", 0xFF1F9D55, 0xFF42C77A),
    BLUE("Blue", 0xFF1E63B8, 0xFF4A8EE0),
    RED("Red", 0xFFB82E2E, 0xFFE05555),
    ORANGE("Orange", 0xFFC46A1A, 0xFFE88F3C),
    SLATE("Slate", 0xFF1A2538, 0xFF334461);

    companion object {
        fun fromName(name: String?): TileColorPreset =
            entries.firstOrNull { it.name == name } ?: TEAL
    }
}

data class TileSlot(
    val index: Int,
    val type: TileType,
    val label: String,
    val subtitle: String = "",
    val packageName: String = "",
    val phoneNumber: String = "",
    val photoPath: String = "",
    val colorPreset: TileColorPreset = TileColorPreset.TEAL,
    val builtInIcon: BuiltInIcon = BuiltInIcon.AUTO
)

data class FastDialContact(
    val id: String,
    val name: String,
    val phoneNumber: String,
    val photoPath: String = ""
)

data class EmergencyConfig(
    val label: String = "SOS",
    val phoneNumber: String = "112",
    val colorPreset: TileColorPreset = TileColorPreset.RED
)

data class LauncherConfig(
    val bottomSlots: List<TileSlot>,
    val fastDials: List<FastDialContact>,
    val setupTipShown: Boolean,
    val autoReturnAfterCall: Boolean,
    val voiceGuideEnabled: Boolean = false,
    val emergency: EmergencyConfig = EmergencyConfig(),
    val maxFastDials: Int = DEFAULT_MAX_FAST_DIALS
)

const val DEFAULT_MAX_FAST_DIALS = 5
const val MIN_FAST_DIALS = 1
const val MAX_FAST_DIALS_LIMIT = 8
