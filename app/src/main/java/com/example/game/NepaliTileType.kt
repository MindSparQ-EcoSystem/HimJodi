package com.example.game

import androidx.compose.ui.graphics.Color

enum class NepaliTileSuit(
    val titleNe: String,
    val titleEn: String,
    val badgeColor: Color
) {
    HIMAL_RASTRA("हिमाल र राष्ट्र", "Peaks & Nation", Color(0xFFB91C1C)),
    POSHAK_PARIVAR("पोशाक र परिवार", "Attire & Family", Color(0xFFD97706)),
    VANYAJANTU_MITHAK("वन्यजन्तु र मिथक", "Wildlife & Myth", Color(0xFF0F766E)),
    SANSKRITI_KALA("संस्कृति र कला", "Heritage & Arts", Color(0xFF1D4ED8)),
    PARVA_SWAD("पर्व र स्वाद", "Festivals & Taste", Color(0xFF9333EA))
}

enum class NepaliTileType(
    val suit: NepaliTileSuit,
    val nameNe: String,
    val nameEn: String,
    val descNe: String,
    val descEn: String,
    val accentColor: Color
) {
    HIMAL(
        suit = NepaliTileSuit.HIMAL_RASTRA,
        nameNe = "सगरमाथा हिमाल",
        nameEn = "Mt. Everest",
        descNe = "विश्वको सर्वोच्च शिखर सगरमाथा र हिमश्रृङ्खलाको गौरव।",
        descEn = "The mighty snow-crowned peaks of Mount Everest and Machhapuchhre.",
        accentColor = Color(0xFF1D4E89)
    ),
    NEPAL_FLAG(
        suit = NepaliTileSuit.HIMAL_RASTRA,
        nameNe = "नेपालको झन्डा",
        nameEn = "Nepal Flag",
        descNe = "विश्वकै अनौठो दुई त्रिकोण आकारको सिम्रिक रातो र नीलो नेपाली झन्डा।",
        descEn = "The world's unique crimson-and-blue double-pennant national flag.",
        accentColor = Color(0xFFDC143C)
    ),
    CHANDRA_SURYA(
        suit = NepaliTileSuit.HIMAL_RASTRA,
        nameNe = "चन्द्र सूर्य",
        nameEn = "Chandra Surya",
        descNe = "जबसम्म चन्द्र र सूर्य रहन्छन्, नेपाल अमर रहोस् भन्ने प्रतीक।",
        descEn = "Radiant lunar crescent and twelve-rayed sun symbolizing timeless Nepal.",
        accentColor = Color(0xFFE08E00)
    ),
    PRAYER_FLAGS(
        suit = NepaliTileSuit.HIMAL_RASTRA,
        nameNe = "लुङ्दार झन्डा",
        nameEn = "Prayer Flags",
        descNe = "हिमाली बतासमा शान्ति र सद्भाव फैलाउने पञ्चरङ्गी ध्वजा।",
        descEn = "Five-colored Himalayan prayer flags carrying peace across mountain passes.",
        accentColor = Color(0xFF2563EB)
    ),
    DHAKA_TOPI(
        suit = NepaliTileSuit.POSHAK_PARIVAR,
        nameNe = "ढाका टोपी",
        nameEn = "Dhaka Topi",
        descNe = "पाल्पाली ढाकाको कलात्मक बुट्टाले सजिएको नेपाली पहिचान।",
        descEn = "Iconic Palpali handwoven geometric Nepali national cap.",
        accentColor = Color(0xFFBE123C)
    ),
    BHADGAUNLE_TOPI(
        suit = NepaliTileSuit.POSHAK_PARIVAR,
        nameNe = "भादगाउँले टोपी",
        nameEn = "Bhadgaunle Topi",
        descNe = "भक्तपुरको ऐतिहासिक कालो भादगाउँले टोपी र सुनौलो खुकुरी पिन।",
        descEn = "Classic royal black Bhadgaunle cap adorned with a golden Khukuri pin.",
        accentColor = Color(0xFF334155)
    ),
    NEPALI_MOTHER_CHILD(
        suit = NepaliTileSuit.POSHAK_PARIVAR,
        nameNe = "आमा र सानो बच्चा",
        nameEn = "Mother & Child",
        descNe = "नेपाली गुन्यु चोली र ढाका मजेत्रोमा आमा र काखको सानो नानीको ममता।",
        descEn = "Nepali mother in traditional Gunyo Cholo cradling a smiling child in Nepali dress.",
        accentColor = Color(0xFFC026D3)
    ),
    NEPALI_CHILDREN(
        suit = NepaliTileSuit.POSHAK_PARIVAR,
        nameNe = "नेपाली बच्चाबच्ची",
        nameEn = "Nepali Children",
        descNe = "दौरा सुरुवाल, ढाका टोपी र गुन्यु चोलीमा मुस्कुराउँदै गरेका नानीबाबुहरू।",
        descEn = "Joyful Nepali boy and girl in festive Daura Suruwal and Gunyo Cholo.",
        accentColor = Color(0xFFEA580C)
    ),
    TIGER(
        suit = NepaliTileSuit.VANYAJANTU_MITHAK,
        nameNe = "पाटे बाघ",
        nameEn = "Bengal Tiger",
        descNe = "चितवन र बर्दियाको जङ्गलको गौरवशाली र पराक्रमी पाटे बाघ।",
        descEn = "Majestic Royal Bengal Tiger guarding Nepal's Chitwan and Bardiya forests.",
        accentColor = Color(0xFFD97706)
    ),
    YETI(
        suit = NepaliTileSuit.VANYAJANTU_MITHAK,
        nameNe = "हिममानव यती",
        nameEn = "Himalayan Yeti",
        descNe = "उच्च हिमाली क्षेत्रको रहस्यमय र रमाइलो लोककथाको हिममानव यती।",
        descEn = "Legendary snowy Himalayan Yeti wrapped in a warm crimson scarf.",
        accentColor = Color(0xFF0284C7)
    ),
    DANPHE(
        suit = NepaliTileSuit.VANYAJANTU_MITHAK,
        nameNe = "डाँफे चरा",
        nameEn = "Danphe Monal",
        descNe = "नौ रङ्गी प्वाँख भएको नेपालको राष्ट्रिय पक्षी डाँफे।",
        descEn = "Iridescent nine-colored Himalayan Monal, national bird of Nepal.",
        accentColor = Color(0xFF0D9488)
    ),
    RHINO(
        suit = NepaliTileSuit.VANYAJANTU_MITHAK,
        nameNe = "एक सिङ्गे गैंडा",
        nameEn = "One-Horned Rhino",
        descNe = "नेपालको तराईमा पाइने दुर्लभ एक सिङ्गे गैंडा।",
        descEn = "Rare Greater One-Horned Rhinoceros of Chitwan National Park.",
        accentColor = Color(0xFF475569)
    ),
    YAK(
        suit = NepaliTileSuit.VANYAJANTU_MITHAK,
        nameNe = "चौँरी याक",
        nameEn = "Himalayan Yak",
        descNe = "मुस्ताङ र खुम्बुको हिमाली बाटोको साहसी चौँरी याक।",
        descEn = "Sturdy high-altitude Himalayan Yak with festive crimson tassels.",
        accentColor = Color(0xFF78350F)
    ),
    LALI_GURANS(
        suit = NepaliTileSuit.VANYAJANTU_MITHAK,
        nameNe = "लालीगुराँस",
        nameEn = "Lali Gurans",
        descNe = "वसन्त ऋतुमा पहाड राताम्मे पार्ने नेपालको राष्ट्रिय फूल लालीगुराँस।",
        descEn = "Vibrant crimson Rhododendron blossom, national flower of Nepal.",
        accentColor = Color(0xFFE11D48)
    ),
    KHUKURI(
        suit = NepaliTileSuit.SANSKRITI_KALA,
        nameNe = "गोर्खाली खुकुरी",
        nameEn = "Khukuri",
        descNe = "वीरता र आत्मरक्षाको ऐतिहासिक प्रतीक क्रस गोर्खाली खुकुरी।",
        descEn = "Traditional curved Nepali Khukuri symbolizing courage and craftsmanship.",
        accentColor = Color(0xFF64748B)
    ),
    MADAL(
        suit = NepaliTileSuit.SANSKRITI_KALA,
        nameNe = "नेपाली मादल",
        nameEn = "Madal Drum",
        descNe = "लोकगीत र चाडपर्वको तालमा गुञ्जिने नेपालको प्रमुख लोकबाजा मादल।",
        descEn = "Rhythmic hand drum at the heartbeat of Nepali folk songs and festivals.",
        accentColor = Color(0xFF9A3412)
    ),
    SARANGI(
        suit = NepaliTileSuit.SANSKRITI_KALA,
        nameNe = "सारङ्गी",
        nameEn = "Sarangi",
        descNe = "नेपाली लोककथा र मधुर धुन सुनाउने परम्परागत सारङ्गी बाजा।",
        descEn = "Hand-carved bowed lute echoing timeless Nepali mountain melodies.",
        accentColor = Color(0xFF92400E)
    ),
    STUPA(
        suit = NepaliTileSuit.SANSKRITI_KALA,
        nameNe = "बौद्ध स्तूप",
        nameEn = "Boudha Stupa",
        descNe = "शान्ति र करुणाका आँखासहितको विशाल बौद्धनाथ स्तूप।",
        descEn = "Sacred white dome and all-seeing Wisdom Eyes of Boudhanath Stupa.",
        accentColor = Color(0xFFB45309)
    ),
    PAGODA(
        suit = NepaliTileSuit.SANSKRITI_KALA,
        nameNe = "प्यागोडा मन्दिर",
        nameEn = "Pagoda Temple",
        descNe = "नेपाली काष्ठकला र सुनौलो गजुरले चम्किएको प्यागोडा शैलीको मन्दिर।",
        descEn = "Multi-tiered carved brick-and-gold Nepali pagoda architecture.",
        accentColor = Color(0xFF991B1B)
    ),
    KALASH(
        suit = NepaliTileSuit.PARVA_SWAD,
        nameNe = "मङ्गल कलश",
        nameEn = "Mangal Kalash",
        descNe = "शुभकार्य र स्वागतको प्रतीक सुनौलो कलश र आँपको पात।",
        descEn = "Auspicious brass vessel crowned with green leaves for blessings.",
        accentColor = Color(0xFFCA8A04)
    ),
    DIYO(
        suit = NepaliTileSuit.PARVA_SWAD,
        nameNe = "पाला दियो",
        nameEn = "Clay Diyo",
        descNe = "तिहार र उत्सवमा उज्यालो छर्ने माटोको पाला दियो।",
        descEn = "Warm glowing clay oil lamp illuminating Tihar nights.",
        accentColor = Color(0xFFEA580C)
    ),
    MOMO(
        suit = NepaliTileSuit.PARVA_SWAD,
        nameNe = "नेपाली म:म:",
        nameEn = "Nepali Momo",
        descNe = "तात्तातो बाफिलो स्वादिष्ट नेपाली म:म: र अचार।",
        descEn = "Steaming pleated Himalayan Momo dumplings loved across Nepal.",
        accentColor = Color(0xFF15803D)
    );

    fun localizedName(isNepali: Boolean): String = if (isNepali) nameNe else nameEn
    fun localizedDesc(isNepali: Boolean): String = if (isNepali) descNe else descEn

    companion object {
        // Core signature Nepali tiles always prioritized in early and featured stages
        val featuredShowcase: List<NepaliTileType> = listOf(
            HIMAL,
            NEPAL_FLAG,
            DHAKA_TOPI,
            NEPALI_MOTHER_CHILD,
            NEPALI_CHILDREN,
            CHANDRA_SURYA,
            TIGER,
            YETI
        )
    }
}
