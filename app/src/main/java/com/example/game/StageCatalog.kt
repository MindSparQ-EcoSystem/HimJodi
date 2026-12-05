package com.example.game

import androidx.compose.ui.graphics.Color

enum class BoardFormation(
    val titleNe: String,
    val titleEn: String
) {
    PAGODA_TEMPLE("प्यागोडा मन्दिर", "Pagoda Temple"),
    PHEWA_TWIN("फेवा प्रतिबिम्ब", "Phewa Mirror"),
    LOTUS_MANDALA("कमल मण्डला", "Lotus Mandala"),
    TIGER_FORTRESS("बाघ गुफा", "Tiger Den"),
    DHAKA_DIAMOND("ढाका बुट्टा", "Dhaka Diamond"),
    KHUKURI_CROSS("खुकुरी क्रस", "Khukuri Cross"),
    MUSTANG_CITADEL("मुस्ताङ गढी", "Mustang Citadel"),
    YETI_SUMMIT("यती शिखर", "Yeti Ridge"),
    NEPAL_FLAG_PYRAMID("चन्द्र-सूर्य स्तूप", "Chandra-Surya Pyramid"),
    EVEREST_CROWN("सगरमाथा मुकुट", "Everest Crown")
}

data class JourneyChapter(
    val index: Int, // 1..10
    val startStage: Int,
    val endStage: Int,
    val titleNe: String,
    val titleEn: String,
    val subtitleNe: String,
    val subtitleEn: String,
    val planFocusNe: String,
    val planFocusEn: String,
    val accentColor: Color,
    val formation: BoardFormation,
    val featuredTiles: List<NepaliTileType>
)

data class StageConfig(
    val stageNumber: Int, // 1..100
    val chapter: JourneyChapter,
    val formation: BoardFormation,
    val targetPairCount: Int,
    val maxLayers: Int,
    val distinctTileCount: Int,
    val coveredRatio: Float, // 0.0f (Stage 1-2) ramping smoothly up to 0.72f (Stage 100)
    val threeStarSeconds: Int,
    val twoStarSeconds: Int
)

object StageCatalog {

    val chapters: List<JourneyChapter> = listOf(
        JourneyChapter(
            index = 1,
            startStage = 1,
            endStage = 10,
            titleNe = "अध्याय १: काठमाडौं उपत्यका",
            titleEn = "Ch 1: Kathmandu Valley",
            subtitleNe = "सुरुवाती ३डी प्यागोडा र नेपाली आधारभूत गोटीहरू",
            subtitleEn = "Foundational 3D Pagoda layouts & signature Nepali tiles",
            planFocusNe = "२ तहको ३डी संरचना, १२–२४ गोटी, ट्युटोरियल र सहज गति।",
            planFocusEn = "2-layer 3D pyramids, 12–24 tiles, intuitive pair-matching flow.",
            accentColor = Color(0xFFB91C1C),
            formation = BoardFormation.PAGODA_TEMPLE,
            featuredTiles = listOf(
                NepaliTileType.HIMAL, NepaliTileType.NEPAL_FLAG, NepaliTileType.DHAKA_TOPI,
                NepaliTileType.NEPALI_MOTHER_CHILD, NepaliTileType.NEPALI_CHILDREN,
                NepaliTileType.CHANDRA_SURYA, NepaliTileType.TIGER, NepaliTileType.YETI
            )
        ),
        JourneyChapter(
            index = 2,
            startStage = 11,
            endStage = 20,
            titleNe = "अध्याय २: पोखरा र फेवा ताल",
            titleEn = "Ch 2: Pokhara & Phewa Lake",
            subtitleNe = "माछापुच्छ्रे छाया र जुम्ल्याहा ३डी मिरर बोर्ड",
            subtitleEn = "Machhapuchhre reflection & twin 3D mirror stacks",
            planFocusNe = "२–३ तहको जुम्ल्याहा संरचना, २४–३२ गोटी, कम्बो बोनस अभ्यास।",
            planFocusEn = "2–3 layer twin layouts, 24–32 tiles, combo streak mastery.",
            accentColor = Color(0xFF0284C7),
            formation = BoardFormation.PHEWA_TWIN,
            featuredTiles = listOf(
                NepaliTileType.HIMAL, NepaliTileType.LALI_GURANS, NepaliTileType.DANPHE,
                NepaliTileType.NEPALI_CHILDREN, NepaliTileType.MADAL, NepaliTileType.MOMO
            )
        ),
        JourneyChapter(
            index = 3,
            startStage = 21,
            endStage = 30,
            titleNe = "अध्याय ३: लुम्बिनी शान्ति भूमि",
            titleEn = "Ch 3: Lumbini Peace Garden",
            subtitleNe = "कमल मण्डला र बौद्ध स्तूपको ३-तले कलात्मक आकार",
            subtitleEn = "Lotus Mandala & 3-tier Stupa symmetry",
            planFocusNe = "३ तहको मण्डला पिरामिड, ३२–३८ गोटी, शान्त रणनीति।",
            planFocusEn = "3-layer radial mandala, 32–38 tiles, layered planning.",
            accentColor = Color(0xFFD97706),
            formation = BoardFormation.LOTUS_MANDALA,
            featuredTiles = listOf(
                NepaliTileType.STUPA, NepaliTileType.PRAYER_FLAGS, NepaliTileType.KALASH,
                NepaliTileType.DIYO, NepaliTileType.CHANDRA_SURYA, NepaliTileType.NEPALI_MOTHER_CHILD
            )
        ),
        JourneyChapter(
            index = 4,
            startStage = 31,
            endStage = 40,
            titleNe = "अध्याय ४: चितवन वन्यजन्तु निकुञ्ज",
            titleEn = "Ch 4: Chitwan Wildlife Safari",
            subtitleNe = "पाटे बाघ, एक सिङ्गे गैंडा र डाँफेको रोमाञ्चक जङ्गल",
            subtitleEn = "Royal Bengal Tiger, One-Horned Rhino & jungle cascades",
            planFocusNe = "३ तहको चौडा बाघ-पञ्जा आकार, ३८–४४ गोटी, रणनीतिक अनलक।",
            planFocusEn = "3-layer jungle fortresses, 38–44 tiles, side-edge clearing.",
            accentColor = Color(0xFF15803D),
            formation = BoardFormation.TIGER_FORTRESS,
            featuredTiles = listOf(
                NepaliTileType.TIGER, NepaliTileType.RHINO, NepaliTileType.DANPHE,
                NepaliTileType.LALI_GURANS, NepaliTileType.MADAL, NepaliTileType.NEPAL_FLAG
            )
        ),
        JourneyChapter(
            index = 5,
            startStage = 41,
            endStage = 50,
            titleNe = "अध्याय ५: पाल्पा र ढाका नगरी",
            titleEn = "Ch 5: Palpa Dhaka Heritage",
            subtitleNe = "ढाका बुट्टा र भादगाउँले टोपीको ज्यामितीय ३डी डिजाइन",
            subtitleEn = "Geometric Palpali Dhaka Diamond & heritage attire",
            planFocusNe = "३–४ तहको ढाका हीरा संरचना, ४४–५० गोटी, मिड-गेम चुनौती।",
            planFocusEn = "3–4 layer diamond weaves, 44–50 tiles, mid-game milestone.",
            accentColor = Color(0xFFBE123C),
            formation = BoardFormation.DHAKA_DIAMOND,
            featuredTiles = listOf(
                NepaliTileType.DHAKA_TOPI, NepaliTileType.BHADGAUNLE_TOPI,
                NepaliTileType.NEPALI_MOTHER_CHILD, NepaliTileType.NEPALI_CHILDREN,
                NepaliTileType.SARANGI, NepaliTileType.KALASH
            )
        ),
        JourneyChapter(
            index = 6,
            startStage = 51,
            endStage = 60,
            titleNe = "अध्याय ६: गोर्खा र खुकुरी विरासत",
            titleEn = "Ch 6: Gorkha Khukuri Legacy",
            subtitleNe = "क्रस खुकुरी र पहाडी गढीको गहिरो ४-तले रणभूमि",
            subtitleEn = "Crossed Khukuri & hill citadel 4-layer challenges",
            planFocusNe = "४ तहको क्रस खुकुरी बोर्ड, ५०–५६ गोटी, तीव्र सोच र योजना।",
            planFocusEn = "4-layer Khukuri crosses, 50–56 tiles, deep stack awareness.",
            accentColor = Color(0xFF475569),
            formation = BoardFormation.KHUKURI_CROSS,
            featuredTiles = listOf(
                NepaliTileType.KHUKURI, NepaliTileType.NEPAL_FLAG, NepaliTileType.BHADGAUNLE_TOPI,
                NepaliTileType.PAGODA, NepaliTileType.TIGER, NepaliTileType.CHANDRA_SURYA
            )
        ),
        JourneyChapter(
            index = 7,
            startStage = 61,
            endStage = 70,
            titleNe = "अध्याय ७: मुस्ताङ हिमालपारि",
            titleEn = "Ch 7: Upper Mustang Citadel",
            subtitleNe = "चौँरी याक, लुङ्दार र प्राचीन मुस्ताङ दरबार",
            subtitleEn = "Himalayan Yak caravans & walled Mustang fortress",
            planFocusNe = "४ तहको मुस्ताङ गढी, ५६–६४ गोटी, १८+ गोटी विविधता।",
            planFocusEn = "4-layer walled citadels, 56–64 tiles, 18+ cultural tile variety.",
            accentColor = Color(0xFF9A3412),
            formation = BoardFormation.MUSTANG_CITADEL,
            featuredTiles = listOf(
                NepaliTileType.YAK, NepaliTileType.PRAYER_FLAGS, NepaliTileType.STUPA,
                NepaliTileType.HIMAL, NepaliTileType.YETI, NepaliTileType.MOMO
            )
        ),
        JourneyChapter(
            index = 8,
            startStage = 71,
            endStage = 80,
            titleNe = "अध्याय ८: लाङटाङ र यती शिखर",
            titleEn = "Ch 8: Langtang Yeti Ridge",
            subtitleNe = "हिममानव यतीको पाइला र हिमाली गुराँस भञ्ज्याङ",
            subtitleEn = "Yeti snow ridge & high-altitude alpine passes",
            planFocusNe = "४–५ तहको यती शिखर, ६४–७० गोटी, उच्च एकाग्रता परीक्षण।",
            planFocusEn = "4–5 layer snow ridges, 64–70 tiles, precision tile order.",
            accentColor = Color(0xFF0F766E),
            formation = BoardFormation.YETI_SUMMIT,
            featuredTiles = listOf(
                NepaliTileType.YETI, NepaliTileType.HIMAL, NepaliTileType.LALI_GURANS,
                NepaliTileType.YAK, NepaliTileType.DANPHE, NepaliTileType.NEPALI_CHILDREN
            )
        ),
        JourneyChapter(
            index = 9,
            startStage = 81,
            endStage = 90,
            titleNe = "अध्याय ९: रारा र अन्नपूर्ण महाशिखर",
            titleEn = "Ch 9: Rara & Annapurna Peaks",
            subtitleNe = "चन्द्र-सूर्य पिरामिड र ५-तले हिमाली महासंरचना",
            subtitleEn = "Chandra-Surya 5-tier pyramids & royal Nepali artistry",
            planFocusNe = "५ तहको विशाल पिरामिड, ७०–७८ गोटी, सबै २२ गोटी सक्रिय।",
            planFocusEn = "5-layer grand pyramids, 70–78 tiles, all 22 Nepali tiles active.",
            accentColor = Color(0xFF7C3AED),
            formation = BoardFormation.NEPAL_FLAG_PYRAMID,
            featuredTiles = listOf(
                NepaliTileType.CHANDRA_SURYA, NepaliTileType.NEPAL_FLAG, NepaliTileType.PAGODA,
                NepaliTileType.DHAKA_TOPI, NepaliTileType.NEPALI_MOTHER_CHILD, NepaliTileType.TIGER
            )
        ),
        JourneyChapter(
            index = 10,
            startStage = 91,
            endStage = 100,
            titleNe = "अध्याय १०: सगरमाथा महाविजय",
            titleEn = "Ch 10: Mt. Everest Finale",
            subtitleNe = "८८४८ मिटरको अन्तिम ५-तले मुकुट — स्टेज १०० महाचुनौती!",
            subtitleEn = "The 5-tier Everest Crown — Stage 100 Grandmaster Finale!",
            planFocusNe = "५ तहको सर्वोच्च मुकुट, ७८–८८ गोटी, १००औँ स्टेज महाविजय सम्मान।",
            planFocusEn = "5-layer Everest Crown, 78–88 tiles, ultimate Stage 100 mastery.",
            accentColor = Color(0xFFEAB308),
            formation = BoardFormation.EVEREST_CROWN,
            featuredTiles = NepaliTileType.featuredShowcase
        )
    )

    val allStages: List<StageConfig> = (1..100).map { stage ->
        val chapterIndex = (stage - 1) / 10
        val stageInChapter = (stage - 1) % 10 // 0..9
        val chapter = chapters[chapterIndex]

        // Smooth pair count ramp: Stage 1 = 6 pairs (12 tiles) -> Stage 100 = 44 pairs (88 tiles)
        val pairCount = when {
            stage == 1 -> 6
            stage == 2 -> 8
            stage <= 5 -> 9 + (stage - 3)
            stage <= 10 -> 12 + (stage - 6)
            else -> (14 + ((stage - 10) * 30) / 90).coerceIn(14, 44)
        }

        val maxLayers = when {
            stage <= 8 -> 2
            stage <= 35 -> 3
            stage <= 72 -> 4
            else -> 5
        }

        val distinctTiles = when {
            stage <= 3 -> 6
            stage <= 10 -> 8
            stage <= 25 -> 12
            stage <= 45 -> 15
            stage <= 70 -> 18
            else -> NepaliTileType.entries.size
        }.coerceAtMost(pairCount)

        // Mix formations slightly within later stages of each chapter for variety
        val formation = if (stageInChapter == 4 || stageInChapter == 8) {
            BoardFormation.entries[(chapterIndex + stageInChapter) % BoardFormation.entries.size]
        } else {
            chapter.formation
        }

        val coveredRatio = when {
            stage <= 2 -> 0.0f
            stage <= 5 -> 0.18f + (stage - 3) * 0.04f
            stage <= 15 -> 0.28f + (stage - 5) * 0.012f
            stage <= 40 -> 0.40f + (stage - 15) * 0.006f
            stage <= 75 -> 0.55f + (stage - 40) * 0.0035f
            else -> (0.67f + (stage - 75) * 0.002f).coerceAtMost(0.72f)
        }

        val threeStarSec = (pairCount * 6 + maxLayers * 12 + (pairCount * coveredRatio * 3).toInt()).coerceAtLeast(40)
        val twoStarSec = (threeStarSec * 1.7f).toInt()

        StageConfig(
            stageNumber = stage,
            chapter = chapter,
            formation = formation,
            targetPairCount = pairCount,
            maxLayers = maxLayers,
            distinctTileCount = distinctTiles,
            coveredRatio = coveredRatio,
            threeStarSeconds = threeStarSec,
            twoStarSeconds = twoStarSec
        )
    }

    fun getStage(stageNumber: Int): StageConfig =
        allStages[(stageNumber - 1).coerceIn(0, 99)]
}
