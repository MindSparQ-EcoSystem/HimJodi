package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class BoardViewMode(val wireValue: String) {
    ISO_3D("3D_ISO"),
    CLASSIC_2D("CLASSIC_2D");

    companion object {
        fun fromWire(raw: String?): BoardViewMode =
            entries.firstOrNull { it.wireValue == raw } ?: ISO_3D
    }
}

enum class AppLanguage(
    val wireValue: String,
    val nativeName: String,
    val englishName: String,
    val regionTag: String,
    val greeting: String,
    val ttsLocaleTag: String,
    val isDevanagari: Boolean
) {
    NEPALI(
        wireValue = "NE",
        nativeName = "नेपाली",
        englishName = "Nepali",
        regionTag = "राष्ट्रिय भाषा • नेपाल",
        greeting = "नमस्ते!",
        ttsLocaleTag = "ne-NP",
        isDevanagari = true
    ),
    ENGLISH(
        wireValue = "EN",
        nativeName = "English",
        englishName = "English",
        regionTag = "International",
        greeting = "Namaste!",
        ttsLocaleTag = "en-US",
        isDevanagari = false
    ),
    NEWARI(
        wireValue = "NEW",
        nativeName = "नेपाल भाषा",
        englishName = "Newari (Nepal Bhasa)",
        regionTag = "काठमाडौं उपत्यका",
        greeting = "ज्वजलपा!",
        ttsLocaleTag = "ne-NP",
        isDevanagari = true
    ),
    HINDI(
        wireValue = "HI",
        nativeName = "हिन्दी",
        englishName = "Hindi",
        regionTag = "दक्षिण एसिया",
        greeting = "नमस्कार!",
        ttsLocaleTag = "hi-IN",
        isDevanagari = true
    ),
    MAITHILI(
        wireValue = "MAI",
        nativeName = "मैथिली",
        englishName = "Maithili",
        regionTag = "मधेश / जनकपुर",
        greeting = "प्रणाम!",
        ttsLocaleTag = "hi-IN",
        isDevanagari = true
    ),
    TAMANG(
        wireValue = "TAM",
        nativeName = "तामाङ",
        englishName = "Tamang",
        regionTag = "हिमाली भेग",
        greeting = "ल्हास्सो फ्याफुल्ला!",
        ttsLocaleTag = "ne-NP",
        isDevanagari = true
    );

    /** Keeps Firestore security rules 100% compatible while full language is persisted locally. */
    val cloudWireValue: String
        get() = if (this == ENGLISH) "EN" else "NE"

    companion object {
        fun fromWire(raw: String?): AppLanguage =
            entries.firstOrNull { it.wireValue == raw } ?: NEPALI
    }
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class PlayerProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "हिमाली खेलाडी",
    val highestUnlockedStage: Long = 1L,
    val totalStars: Long = 0L,
    val totalScore: Long = 0L,
    val stagesCompleted: Long = 0L,
    val bestCombo: Long = 0L,
    val preferredViewMode: String = BoardViewMode.ISO_3D.wireValue,
    val preferredLanguage: String = AppLanguage.NEPALI.wireValue,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val viewMode: BoardViewMode get() = BoardViewMode.fromWire(preferredViewMode)
    val language: AppLanguage get() = AppLanguage.fromWire(preferredLanguage)
}

@Keep
@IgnoreExtraProperties
data class StageRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val stageNumber: Long = 1L,
    val stars: Long = 1L,
    val bestScore: Long = 0L,
    val bestTimeSeconds: Long = 60L,
    val playsCount: Long = 1L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class GlobalStageRecord(
    @DocumentId val id: String = "",
    val stageNumber: Long = 1L,
    val recordHolderUid: String = "",
    val recordHolderName: String = "हिमाली विजेता",
    val fastestTimeSeconds: Long = 60L,
    val bestScore: Long = 0L,
    val speedPairsPerMin: Long = 10L,
    val previousHolderName: String = "",
    val previousFastestSeconds: Long = 0L,
    val recordBreakCount: Long = 1L,
    val totalClearCount: Long = 1L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

enum class GlobalRecordOutcome {
    FIRST_GLOBAL_RECORD,
    BROKE_OTHER_GLOBAL_RECORD,
    IMPROVED_OWN_GLOBAL_RECORD,
    STILL_GLOBAL_HOLDER,
    BEHIND_GLOBAL_RECORD
}

data class StageRecordComparison(
    val elapsedSeconds: Int,
    val speedPairsPerMin: Int,
    val isPersonalBest: Boolean,
    val previousPersonalBestSeconds: Int?,
    val outcome: GlobalRecordOutcome,
    val globalHolderName: String,
    val globalFastestSeconds: Int,
    val globalSpeedPairsPerMin: Int,
    val previousGlobalHolderName: String,
    val previousGlobalFastestSeconds: Int,
    val recordBreakCount: Int,
    val totalClearCount: Int
)

data class PlayerProgressBundle(
    val profile: PlayerProfile,
    val stageRecords: Map<Int, StageRecord>,
    val globalStageRecords: Map<Int, GlobalStageRecord> = emptyMap()
)
