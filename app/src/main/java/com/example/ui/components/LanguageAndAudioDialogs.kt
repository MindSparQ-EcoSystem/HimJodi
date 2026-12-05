package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.audio.VibrationSensitivity
import com.example.data.AppLanguage
import com.example.data.HimJodiStrings
import com.example.game.PlayerSettings
import com.example.ui.theme.AlpineJade
import com.example.ui.theme.AlpineSlate
import com.example.ui.theme.AlpineSurfaceHigh
import com.example.ui.theme.HimalayanCrimson
import com.example.ui.theme.MarigoldGold
import com.example.ui.theme.MistSilver
import com.example.ui.theme.SacredIndigo
import com.example.ui.theme.SnowWhite

/**
 * Multi-Language Selector Dialog supporting 6 authentic Nepali regional & global languages:
 * नेपाली, English, नेपाल भाषा (Newari), हिन्दी, मैथिली, तामाङ.
 */
@Composable
fun LanguagePickerDialog(
    currentLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AlpineSlate,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Language,
                    contentDescription = null,
                    tint = MarigoldGold
                )
                Text(
                    text = HimJodiStrings.chooseLanguageTitle(currentLanguage),
                    style = MaterialTheme.typography.titleLarge,
                    color = MarigoldGold
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AppLanguage.entries.forEach { lang ->
                    val selected = lang == currentLanguage
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) HimalayanCrimson.copy(alpha = 0.55f) else AlpineSurfaceHigh,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .border(
                                width = if (selected) 1.6.dp else 1.dp,
                                color = if (selected) MarigoldGold else Color(0xFF2D3E63),
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable {
                                onSelectLanguage(lang)
                                onDismiss()
                            }
                            .testTag("lang_option_${lang.wireValue.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = lang.nativeName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = SnowWhite,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = SacredIndigo.copy(alpha = 0.7f)
                                    ) {
                                        Text(
                                            text = lang.greeting,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MarigoldGold,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "${lang.englishName} • ${lang.regionTag}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MistSilver
                                )
                            }
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Selected language",
                                    tint = AlpineJade,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = if (currentLanguage == AppLanguage.ENGLISH) "Done" else "बन्द गर्नुहोस्",
                    color = MarigoldGold
                )
            }
        }
    )
}

/**
 * Complete Settings, Audio, Sound, Vibration & Sensitivity Studio Dialog.
 * Includes:
 * - Audio (Background Music) On/Off
 * - Sound Effects (SFX) On/Off
 * - Humanized Voice-Over On/Off
 * - Vibration / Haptics On/Off
 * - Sensitivity & Signals: Vibration Strength (Light / Medium / Strong),
 *   Highlight Playable Free Tiles, and Visual Warning/Combo Cues.
 */
@Composable
fun AudioMixerDialog(
    language: AppLanguage,
    settings: PlayerSettings,
    onUpdateSettings: ((PlayerSettings) -> PlayerSettings) -> Unit,
    onTestVibration: (VibrationSensitivity) -> Unit,
    onTestVoiceOver: () -> Unit,
    onOpenLanguagePicker: () -> Unit,
    onDismiss: () -> Unit
) {
    val isEnglish = language == AppLanguage.ENGLISH

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AlpineSlate,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = null,
                    tint = MarigoldGold
                )
                Text(
                    text = if (isEnglish) "Settings & Sensitivity" else "सेटिङ, अडियो र सेन्सिटिभिटी",
                    style = MaterialTheme.typography.titleLarge,
                    color = MarigoldGold
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Text(
                    text = if (isEnglish) "AUDIO, SOUND & VIBRATION" else "अडियो, साउन्ड र भाइब्रेसन",
                    style = MaterialTheme.typography.labelSmall,
                    color = MarigoldGold,
                    fontWeight = FontWeight.Bold
                )

                SettingsToggleRow(
                    icon = Icons.Rounded.MusicNote,
                    title = if (isEnglish) "Audio (Music)" else "अडियो / हिमाली म्युजिक",
                    subtitle = if (isEnglish) "44.1kHz Bansuri, Tungna & Madal" else "मधुर बाँसुरी, टुङ्ना र मादल धुन",
                    checked = settings.musicEnabled,
                    onCheckedChange = { enabled -> onUpdateSettings { it.copy(musicEnabled = enabled) } },
                    tag = "toggle_music_switch"
                )
                SettingsToggleRow(
                    icon = Icons.Rounded.VolumeUp,
                    title = if (isEnglish) "Sound Effects (SFX)" else "साउन्ड इफेक्ट (SFX)",
                    subtitle = if (isEnglish) "Carved tile clicks & temple chimes" else "गोटी ट्याप र मन्दिरको घण्टी साउन्ड",
                    checked = settings.sfxEnabled,
                    onCheckedChange = { enabled -> onUpdateSettings { it.copy(sfxEnabled = enabled) } },
                    tag = "toggle_sfx_switch"
                )
                SettingsToggleRow(
                    icon = Icons.Rounded.RecordVoiceOver,
                    title = if (isEnglish) "Humanized Voice-Over" else "ह्युमनाइज्ड भ्वाइस ओभर",
                    subtitle = if (isEnglish) "Warm stage narration & cheers" else "नेपाली स्वागत, स्टेज कथा र उत्साह",
                    checked = settings.voiceOverEnabled,
                    onCheckedChange = { enabled -> onUpdateSettings { it.copy(voiceOverEnabled = enabled) } },
                    tag = "toggle_voiceover_switch"
                )
                SettingsToggleRow(
                    icon = Icons.Rounded.Vibration,
                    title = if (isEnglish) "Vibration (Haptics)" else "भाइब्रेसन (Vibration)",
                    subtitle = if (isEnglish) "Tactile feedback on match & alerts" else "ट्याप, जोडी र चेतावनीमा भाइब्रेसन",
                    checked = settings.vibrationEnabled,
                    onCheckedChange = { enabled ->
                        onUpdateSettings { it.copy(vibrationEnabled = enabled) }
                        if (enabled) onTestVibration(settings.vibrationSensitivity)
                    },
                    tag = "toggle_vibration_switch"
                )

                HorizontalDivider(
                    color = MistSilver.copy(alpha = 0.18f),
                    modifier = Modifier.padding(vertical = 2.dp)
                )

                Text(
                    text = if (isEnglish) "SENSITIVITY & SIGNAL CUES" else "सेन्सिटिभिटी र अन्य संकेतहरू",
                    style = MaterialTheme.typography.labelSmall,
                    color = AlpineJade,
                    fontWeight = FontWeight.Bold
                )

                // Vibration Sensitivity 3-level selector (Light / Medium / Strong)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = AlpineSurfaceHigh,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = if (isEnglish) "Vibration Sensitivity" else "भाइब्रेसन सेन्सिटिभिटी (तीव्रता)",
                            style = MaterialTheme.typography.labelLarge,
                            color = SnowWhite,
                            fontWeight = FontWeight.SemiBold
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            VibrationSensitivity.entries.forEach { level ->
                                val selected = settings.vibrationSensitivity == level
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) AlpineJade else SacredIndigo,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(40.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .border(
                                            1.dp,
                                            if (selected) MarigoldGold else Color(0xFF2D3E63),
                                            RoundedCornerShape(10.dp)
                                        )
                                        .clickable {
                                            onUpdateSettings {
                                                it.copy(vibrationEnabled = true, vibrationSensitivity = level)
                                            }
                                            onTestVibration(level)
                                        }
                                        .testTag("vib_sensitivity_${level.wireValue.lowercase()}")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = if (isEnglish) level.labelEn else level.labelNe,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (selected) SacredIndigo else SnowWhite,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                SettingsToggleRow(
                    icon = Icons.Rounded.Lightbulb,
                    title = if (isEnglish) "Highlight Free Tiles" else "खुला गोटी संकेत (Highlight)",
                    subtitle = if (isEnglish) "Brighten playable open tiles on board" else "खेल्न मिल्ने गोटी स्पष्ट र उज्यालो देखाउने",
                    checked = settings.highlightFreeTiles,
                    onCheckedChange = { enabled -> onUpdateSettings { it.copy(highlightFreeTiles = enabled) } },
                    tag = "toggle_highlight_free_switch"
                )

                SettingsToggleRow(
                    icon = Icons.Rounded.NotificationsActive,
                    title = if (isEnglish) "Visual Signals & Warnings" else "दृश्य संकेत र चेतावनी",
                    subtitle = if (isEnglish) "3/4 tray warning glow & combo bursts" else "ट्रे चेतावनी झिलिमिली र कम्बो संकेत",
                    checked = settings.visualCuesEnabled,
                    onCheckedChange = { enabled -> onUpdateSettings { it.copy(visualCuesEnabled = enabled) } },
                    tag = "toggle_visual_cues_switch"
                )

                Spacer(modifier = Modifier.height(2.dp))

                Button(
                    onClick = onTestVoiceOver,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AlpineJade,
                        contentColor = SacredIndigo
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("test_voiceover_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.GraphicEq,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (isEnglish) "Preview Humanized Voice-Over" else "भ्वाइस ओभर सुन्नुहोस्",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = AlpineSurfaceHigh,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .border(1.dp, MarigoldGold.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                        .clickable {
                            onDismiss()
                            onOpenLanguagePicker()
                        }
                        .testTag("audio_dialog_language_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Language, contentDescription = null, tint = MarigoldGold)
                            Text(
                                text = if (isEnglish) "Voice & App Language" else "भाषा (६ भाषाहरू उपलब्ध)",
                                style = MaterialTheme.typography.labelLarge,
                                color = SnowWhite
                            )
                        }
                        Text(
                            text = language.nativeName,
                            style = MaterialTheme.typography.labelLarge,
                            color = MarigoldGold,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = if (isEnglish) "Done" else "ठीक छ",
                    color = MarigoldGold
                )
            }
        }
    )
}

@Composable
private fun SettingsToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    tag: String
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = AlpineSurfaceHigh,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(if (checked) MarigoldGold.copy(alpha = 0.2f) else SacredIndigo),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (checked) MarigoldGold else MistSilver,
                        modifier = Modifier.size(19.dp)
                    )
                }
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelLarge,
                        color = SnowWhite,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MistSilver
                    )
                }
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = SacredIndigo,
                    checkedTrackColor = AlpineJade,
                    uncheckedThumbColor = MistSilver,
                    uncheckedTrackColor = SacredIndigo
                ),
                modifier = Modifier.testTag(tag)
            )
        }
    }
}

/**
 * Animated Voice-Over Narrator Wave Subtitle Pill.
 * Appears smoothly whenever the Humanized Voice-Over Coach speaks during gameplay.
 */
@Composable
fun VoiceOverWavePill(
    caption: String?,
    isSpeaking: Boolean,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "vo_wave")
    val waveA by infinite.animateFloat(
        initialValue = 0.40f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(360, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "waveA"
    )
    val waveB by infinite.animateFloat(
        initialValue = 1.0f,
        targetValue = 0.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(440, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "waveB"
    )

    AnimatedVisibility(
        visible = !caption.isNullOrBlank(),
        enter = fadeIn(tween(180)) + slideInVertically { -it / 3 },
        exit = fadeOut(tween(240)) + slideOutVertically { -it / 3 },
        modifier = modifier
    ) {
        Surface(
            shape = RoundedCornerShape(50),
            color = Color(0xE612213D),
            modifier = Modifier
                .border(1.dp, AlpineJade.copy(alpha = 0.7f), RoundedCornerShape(50))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.height(14.dp)
                ) {
                    val bars = listOf(waveA, waveB, (waveA + waveB) * 0.5f)
                    bars.forEach { level ->
                        Box(
                            modifier = Modifier
                                .width(3.dp)
                                .height((if (isSpeaking) 13f * level else 5f).dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(AlpineJade)
                        )
                    }
                }
                Text(
                    text = caption.orEmpty(),
                    style = MaterialTheme.typography.labelSmall,
                    color = SnowWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
