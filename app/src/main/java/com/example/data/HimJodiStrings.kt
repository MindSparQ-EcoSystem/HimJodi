package com.example.data

import com.example.game.NepaliTileType
import com.example.game.StageConfig

/**
 * Rich standard cultural lore & localized UI + humanized voice-over scripts across all 6 languages:
 * Nepali, English, Newari (Nepal Bhasa), Hindi, Maithili, and Tamang.
 */
data class CulturalInsight(
    val chapterIndex: Int,
    val titleNe: String,
    val titleEn: String,
    val factNe: String,
    val factEn: String,
    val proverbNe: String,
    val proverbEn: String
)

object HimJodiStrings {

    val chapterInsights: List<CulturalInsight> = listOf(
        CulturalInsight(
            chapterIndex = 1,
            titleNe = "काठमाडौं उपत्यकाको काष्ठकला",
            titleEn = "Kathmandu Valley Woodcraft",
            factNe = "नेपालको प्यागोडा शैलीको मन्दिर वास्तुकला विश्वभर प्रसिद्ध छ र उपत्यकामा ७ वटा युनेस्को विश्व सम्पदा क्षेत्र छन्।",
            factEn = "Nepal's multi-tiered Pagoda architecture inspired temples across Asia, with 7 UNESCO heritage monuments in the Valley.",
            proverbNe = "“धैर्य र एकाग्रताले हरेक शिखर चुम्न सकिन्छ।”",
            proverbEn = "“With patience and focus, every summit can be reached.”"
        ),
        CulturalInsight(
            chapterIndex = 2,
            titleNe = "फेवा ताल र माछापुच्छ्रे प्रतिबिम्ब",
            titleEn = "Phewa Lake & Machhapuchhre",
            factNe = "पोखराको फेवा तालमा पवित्र माछापुच्छ्रे हिमालको सुन्दर प्रतिबिम्ब देखिन्छ र तालको बीचमा ताल बाराही मन्दिर अवस्थित छ।",
            factEn = "Pokhara's tranquil Phewa Lake mirrors the sacred Fishtail peak (Machhapuchhre) around the island shrine of Tal Barahi.",
            proverbNe = "“शान्त मनले नै सही जोडी पहिचान गर्छ।”",
            proverbEn = "“A calm mind discovers the truest match.”"
        ),
        CulturalInsight(
            chapterIndex = 3,
            titleNe = "लुम्बिनी — शान्तिको उद्गम स्थल",
            titleEn = "Lumbini — Birthplace of Peace",
            factNe = "भगवान् गौतम बुद्धको जन्मस्थल लुम्बिनी विश्व शान्ति, करुणा र आध्यात्मिक सद्भावको अनुपम प्रतीक हो।",
            factEn = "Lumbini, the birthplace of Siddhartha Gautama Buddha, stands as a timeless global sanctuary of peace and mindfulness.",
            proverbNe = "“शान्ति भित्रैबाट सुरु हुन्छ, प्रत्येक चाल सोचविचार गरी चाल्नुहोस्।”",
            proverbEn = "“Peace begins within; let every move be mindful.”"
        ),
        CulturalInsight(
            chapterIndex = 4,
            titleNe = "चितवन — पाटे बाघ र एकसिङ्गे गैंडाको घर",
            titleEn = "Chitwan — Realm of Tiger & Rhino",
            factNe = "चितवन राष्ट्रिय निकुञ्ज नेपालको पहिलो राष्ट्रिय निकुञ्ज हो, जहाँ दुर्लभ एकसिङ्गे गैंडा र शाही पाटे बाघ संरक्षित छन्।",
            factEn = "Chitwan National Park, Nepal's first national park, protects the Greater One-Horned Rhino and the Royal Bengal Tiger.",
            proverbNe = "“बाघको जस्तै तेज दृष्टिले ढाकिएका गोटी चिन्नुहोस्!”",
            proverbEn = "“Spot hidden tiles with the sharp gaze of a Bengal Tiger!”"
        ),
        CulturalInsight(
            chapterIndex = 5,
            titleNe = "पाल्पाली ढाका र नेपाली टोपीको शान",
            titleEn = "Palpali Dhaka & Heritage Topi",
            factNe = "हातले बुनिएको पाल्पाली ढाका टोपी नेपालको गौरवशाली सांस्कृतिक पहिचान, कला र परिश्रमको प्रतीक हो।",
            factEn = "Hand-loomed Palpali Dhaka geometric weaves are treasured emblems of Nepali craftsmanship and national pride.",
            proverbNe = "“एउटा एउटा धागो मिलेर सुन्दर ढाका बुनिन्छ।”",
            proverbEn = "“Thread by thread, patience weaves a masterpiece.”"
        ),
        CulturalInsight(
            chapterIndex = 6,
            titleNe = "गोर्खा विरासत र खुकुरी कला",
            titleEn = "Gorkha Legacy & Khukuri Craft",
            factNe = "नेपाली खुकुरी साहस, स्वाभिमान र ऐतिहासिक बीरताको विश्वप्रसिद्ध प्रतीक मानिन्छ।",
            factEn = "The curved Nepali Khukuri represents courage, craftsmanship, and centuries of Himalayan heritage.",
            proverbNe = "“रणनीति र साहसले कठिन तह पनि सहजै खुल्छ!”",
            proverbEn = "“Strategy and courage unlock even the deepest stack!”"
        ),
        CulturalInsight(
            chapterIndex = 7,
            titleNe = "हिमालपारिको मुस्ताङ र याक संस्कृति",
            titleEn = "Upper Mustang & Yak Caravans",
            factNe = "लोमान्थाङ र मुस्ताङका प्राचीन गुफाहरू तथा हिमाली चौँरी याकहरू उच्च हिमाली जीवनशैलीका जीवन्त धरोहर हुन्।",
            factEn = "The walled kingdom of Lo Manthang and hardy Himalayan Yaks preserve centuries-old trans-Himalayan heritage.",
            proverbNe = "“उच्च मार्ग कठिन हुन्छ, तर दृश्य अनुपम हुन्छ।”",
            proverbEn = "“High trails demand resolve, yet reward with wonder.”"
        ),
        CulturalInsight(
            chapterIndex = 8,
            titleNe = "लाङटाङ र हिममानव यतीको लोककथा",
            titleEn = "Langtang & Folklore of the Yeti",
            factNe = "हिमाली लोककथामा हिममानव यतीलाई हिमालको रहस्यमय रक्षकका रूपमा शताब्दियौंदेखि सम्झने गरिन्छ।",
            factEn = "Across Himalayan folklore, the mysterious Yeti symbolizes the untouched wonder of Nepal's snowy peaks.",
            proverbNe = "“स्मरणशक्ति नै रहस्यमय ढाकिएका गोटीको साँचो हो!”",
            proverbEn = "“Sharp memory is the key to mastering mystery tiles!”"
        ),
        CulturalInsight(
            chapterIndex = 9,
            titleNe = "रारा ताल र अन्नपूर्ण हिमशृङ्खला",
            titleEn = "Rara Lake & Annapurna Peaks",
            factNe = "कर्णालीको रारा ताल नेपालको सबैभन्दा ठूलो ताल हो जसको रङ दिनभरि सूर्यको किरणसँगै बदलिइरहन्छ।",
            factEn = "Rara Lake, Nepal's largest alpine lake, shimmers with changing sapphire hues beneath the western Himalayas.",
            proverbNe = "“लगातार जोडी मिलाउँदै शिखरको नजिक पुग्नुहोस्!”",
            proverbEn = "“Chain your matches and ascend toward the crown!”"
        ),
        CulturalInsight(
            chapterIndex = 10,
            titleNe = "सगरमाथा — विश्वको सर्वोच्च शिखर",
            titleEn = "Mt. Everest — Crown of the World",
            factNe = "८,८४८.८६ मिटर अग्लो सगरमाथा (चोमोलुङ्मा) नेपालको अद्वितीय गौरव र अटल मानवीय अठोटको प्रतीक हो।",
            factEn = "Standing at 8,848.86 meters, Sagarmatha (Mt. Everest) is Nepal's crowning beacon of human determination.",
            proverbNe = "“अन्तिम शिखर तपाईंको प्रतीक्षामा छ — महाविजय हासिल गर्नुहोस्!”",
            proverbEn = "“The ultimate summit awaits — claim your grand mastery!”"
        )
    )

    fun insightForChapter(chapterIndex: Int): CulturalInsight =
        chapterInsights[(chapterIndex - 1).coerceIn(0, chapterInsights.lastIndex)]

    fun appTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "HimJodi"
        AppLanguage.HINDI -> "हिमजोडी"
        else -> "हिमजोडी"
    }

    fun subtitleTagline(lang: AppLanguage): String = when (lang) {
        AppLanguage.NEPALI -> "नेपाली ३डी टाइल जोडी खेल • १–१०० स्टेज"
        AppLanguage.ENGLISH -> "HimJodi • Nepali 3D Tile Match (1–100 Stages)"
        AppLanguage.NEWARI -> "नेपाःया ३डी टाइल म्हिगू • १–१०० स्टेज"
        AppLanguage.HINDI -> "नेपाली ३डी टाइल जोड़ी खेल • १–१०० स्टेज"
        AppLanguage.MAITHILI -> "नेपाली ३डी टाइल जोड़ी खेल • १–१०० स्टेज"
        AppLanguage.TAMANG -> "नेपाली ३डी टाइल क्लाङ्बा • १–१०० स्टेज"
    }

    fun madeInNepalBadge(lang: AppLanguage, isGuest: Boolean): String = when (lang) {
        AppLanguage.NEPALI -> if (isGuest) "डेमो मोड • नेपालकै उत्पादन" else "नेपालकै मौलिक उत्पादन"
        AppLanguage.ENGLISH -> if (isGuest) "Demo Mode • Made in Nepal" else "Proudly Made in Nepal"
        AppLanguage.NEWARI -> if (isGuest) "डेमो मोड • नेपाःया मौलिक" else "नेपाःया मौलिक उत्पादन"
        AppLanguage.HINDI -> if (isGuest) "डेमो मोड • नेपाल का उत्पादन" else "नेपाल का मौलिक उत्पादन"
        AppLanguage.MAITHILI -> if (isGuest) "डेमो मोड • नेपालक उत्पादन" else "नेपालक मौलिक उत्पादन"
        AppLanguage.TAMANG -> if (isGuest) "डेमो मोड • नेपालला उत्पादन" else "नेपालला मौलिक उत्पादन"
    }

    fun continueWithoutLogin(lang: AppLanguage): String = when (lang) {
        AppLanguage.NEPALI -> "लग-इन बिना सिधै खेल्नुहोस्"
        AppLanguage.ENGLISH -> "Continue without Login"
        AppLanguage.NEWARI -> "लग-इन मयासे सिधै म्हिते"
        AppLanguage.HINDI -> "बिना लॉग-इन सीधे खेलें"
        AppLanguage.MAITHILI -> "लॉग-इन बिना सीधे खेलू"
        AppLanguage.TAMANG -> "लग-इन बिनान क्लाङ्गे"
    }

    fun signInWithGoogle(lang: AppLanguage): String = when (lang) {
        AppLanguage.NEPALI -> "Google बाट साइन इन गर्नुहोस्"
        AppLanguage.ENGLISH -> "Sign in with Google"
        AppLanguage.NEWARI -> "Google पाखें साइन इन यानादिसँ"
        AppLanguage.HINDI -> "Google से साइन इन करें"
        AppLanguage.MAITHILI -> "Google सँ साइन इन करू"
        AppLanguage.TAMANG -> "Google ग्याम साइन इन लाउ"
    }

    fun playStageButton(lang: AppLanguage, stage: Int): String = when (lang) {
        AppLanguage.NEPALI -> "स्टेज $stage सुरु गर्नुहोस्"
        AppLanguage.ENGLISH -> "Play Stage $stage"
        AppLanguage.NEWARI -> "स्टेज $stage म्हिते न्ह्याकादिसँ"
        AppLanguage.HINDI -> "स्टेज $stage शुरू करें"
        AppLanguage.MAITHILI -> "स्टेज $stage शुरू करू"
        AppLanguage.TAMANG -> "स्टेज $stage क्लाङ्गे"
    }

    fun stageLabel(lang: AppLanguage, stage: Int): String = when (lang) {
        AppLanguage.ENGLISH -> "Stage $stage"
        else -> "स्टेज $stage"
    }

    fun trayTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.NEPALI -> "४-स्लट गोटी ट्रे"
        AppLanguage.ENGLISH -> "4-Slot Holding Tray"
        AppLanguage.NEWARI -> "४-स्लट गोटी ट्रे"
        AppLanguage.HINDI -> "४-स्लॉट होल्डिंग ट्रे"
        AppLanguage.MAITHILI -> "४-स्लॉट गोटी ट्रे"
        AppLanguage.TAMANG -> "४-स्लट गोटी ट्रे"
    }

    fun trayRuleHint(lang: AppLanguage): String = when (lang) {
        AppLanguage.NEPALI -> "२ मिल्ने गोटी हट्छ • ४ भरिए हार!"
        AppLanguage.ENGLISH -> "2 matching clear • 4 full = Loss!"
        AppLanguage.NEWARI -> "२ गू ज्वः लाःसा चिइ • ४ जाःसा हार!"
        AppLanguage.HINDI -> "२ मिलने पर हटेंगे • ४ भरने पर हार!"
        AppLanguage.MAITHILI -> "२ मिलला पर हटत • ४ भरला पर हार!"
        AppLanguage.TAMANG -> "२ गोटी मिलिम चिइ • ४ गङ्मा हार!"
    }

    fun chooseLanguageTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.NEPALI -> "भाषा छान्नुहोस्"
        AppLanguage.ENGLISH -> "Choose Language"
        AppLanguage.NEWARI -> "भाषा ल्ययादिसँ"
        AppLanguage.HINDI -> "भाषा चुनें"
        AppLanguage.MAITHILI -> "भाषा चुनू"
        AppLanguage.TAMANG -> "ग्योइ छान्नुहोस्"
    }

    fun audioStudioTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.NEPALI -> "सङ्गीत र भ्वाइस ओभर"
        AppLanguage.ENGLISH -> "Music & Voice-Over Studio"
        AppLanguage.NEWARI -> "संगीत व भ्वाइस ओभर"
        AppLanguage.HINDI -> "संगीत और वॉयस-ओवर"
        AppLanguage.MAITHILI -> "संगीत आ वॉइस-ओवर"
        AppLanguage.TAMANG -> "संगीत थेन भ्वाइस ओभर"
    }

    // ---- HUMANIZED VOICE-OVER SCRIPTS (Warm, Natural, Varied per Language) ----

    fun voiceWelcome(lang: AppLanguage): String = when (lang) {
        AppLanguage.NEPALI -> "नमस्ते! हिमजोडीमा हार्दिक स्वागत छ। आउनुहोस्, सगरमाथाको अद्भुत नेपाली यात्रा सुरु गरौँ!"
        AppLanguage.ENGLISH -> "Namaste! Welcome to HimJodi, proudly crafted in Nepal. Let's begin your Himalayan 3D tile journey!"
        AppLanguage.NEWARI -> "ज्वजलपा! हिमजोडीय् लसकुस दु। आः नेपाःया ३डी गोटी म्हिगू न्ह्याके नु!"
        AppLanguage.HINDI -> "नमस्कार! हिमजोडी में आपका हार्दिक स्वागत है। चलिए, हिमालय की अद्भुत ३डी यात्रा शुरू करते हैं!"
        AppLanguage.MAITHILI -> "प्रणाम! हिमजोडी में अहाँक स्वागत अछि। चलू, हिमालयक सुन्दर ३डी यात्रा शुरू करी!"
        AppLanguage.TAMANG -> "ल्हास्सो फ्याफुल्ला! हिमजोडीरी स्वागत मुला। आः हिमालला ३डी यात्रा सुरु लाला!"
    }

    fun voiceLanguageSwitched(lang: AppLanguage): String = when (lang) {
        AppLanguage.NEPALI -> "नमस्ते! अब नेपाली भाषा र नेपाली भ्वाइस ओभर सक्रिय भयो।"
        AppLanguage.ENGLISH -> "Hello! English language and humanized voice-over are now active."
        AppLanguage.NEWARI -> "ज्वजलपा! आः नेपाल भाषा सक्रिय जुल।"
        AppLanguage.HINDI -> "नमस्कार! अब हिन्दी भाषा और वॉयस ओवर सक्रिय है।"
        AppLanguage.MAITHILI -> "प्रणाम! आब मैथिली भाषा सक्रिय भऽ गेल अछि।"
        AppLanguage.TAMANG -> "ल्हास्सो फ्याफुल्ला! दाङ तामाङ भाषा सक्रिय जिम।"
    }

    fun voiceStageIntro(lang: AppLanguage, config: StageConfig): String {
        val stage = config.stageNumber
        val coveredPct = (config.coveredRatio * 100).toInt()
        return when (lang) {
            AppLanguage.NEPALI -> if (coveredPct > 0) {
                "स्टेज $stage, ${config.formation.titleNe}। सावधान, ढाकिएका रहस्यमय गोटीहरू छन् — पहिले हेर्नुहोस् अनि दोस्रो ट्यापमा ट्रेमा पठाउनुहोस्। शुभकामना!"
            } else {
                "स्टेज $stage, ${config.formation.titleNe}। खुला गोटी छानेर माथिको चार स्लट ट्रेमा जोडी मिलाउनुहोस्। शुभकामना!"
            }
            AppLanguage.ENGLISH -> if (coveredPct > 0) {
                "Stage $stage, ${config.formation.titleEn}. Watch out for covered mystery tiles — tap once to peek, tap again to send to the tray. Good luck!"
            } else {
                "Stage $stage, ${config.formation.titleEn}. Tap open tiles to send them to the four-slot tray and clear matching pairs. Have fun!"
            }
            AppLanguage.NEWARI -> "स्टेज $stage, ${config.formation.titleNe}। बांलाक स्वयाः ज्वः लाकादिसँ, भिंतुना!"
            AppLanguage.HINDI -> if (coveredPct > 0) {
                "स्टेज $stage, ${config.formation.titleNe}। इसमें ढके हुए रहस्यमय कार्ड हैं, पहले देखें फिर ट्रे में भेजें। शुभकामनाएँ!"
            } else {
                "स्टेज $stage, ${config.formation.titleNe}। ऊपर के चार स्लॉट ट्रे में जोड़ी मिलाएँ। शुभकामनाएँ!"
            }
            AppLanguage.MAITHILI -> "स्टेज $stage, ${config.formation.titleNe}। ध्यान सँ गोटी चुनू आ चारि स्लॉट ट्रे में जोड़ी मिलाउ। शुभकामना!"
            AppLanguage.TAMANG -> "स्टेज $stage, ${config.formation.titleNe}। सेम लासि गोटी जोड़ी मिलाउ। शुभकामना!"
        }
    }

    fun voiceMysteryPeek(lang: AppLanguage, tile: NepaliTileType): String = when (lang) {
        AppLanguage.NEPALI -> "ओहो! ${tile.nameNe} देखियो!"
        AppLanguage.ENGLISH -> "Ooh, ${tile.nameEn}!"
        AppLanguage.NEWARI -> "अहो! ${tile.nameNe} खनेदत!"
        AppLanguage.HINDI -> "अरे वाह! ${tile.nameNe} मिला!"
        AppLanguage.MAITHILI -> "ओहो! ${tile.nameNe} देखायल!"
        AppLanguage.TAMANG -> "ओहो! ${tile.nameNe} म्राङ्जी!"
    }

    fun voiceMatchCheer(lang: AppLanguage, tile: NepaliTileType, combo: Int, seed: Int): String {
        val idx = (seed and 0x7FFF) % 4
        return when (lang) {
            AppLanguage.NEPALI -> when {
                combo >= 4 -> listOf(
                    "अविश्वसनीय! लगातार $combo कम्बो! सगरमाथा झैँ अटल!",
                    "कमालै गर्नुभयो! $combo कम्बो लगातार!",
                    "महाउत्कृष्ट! $combo जोडी एकै सासमा!",
                    "शानदार खेल! $combo कम्बो पूरा!"
                )[idx]
                combo >= 2 -> listOf(
                    "वाह! गज्जबको $combo कम्बो!",
                    "स्याबास! ${tile.nameNe} जोडी मिल्यो, $combo कम्बो!",
                    "अति सुन्दर! लगातार $combo जोडी!",
                    "जमेको छ! $combo कम्बो!"
                )[idx]
                else -> listOf(
                    "वाह! ${tile.nameNe} मिल्यो!",
                    "बिल्कुल सही जोडी!",
                    "राम्रो चाल! ${tile.nameNe} हट्यो!",
                    "स्याबास! अगाडि बढ्नुहोस्!"
                )[idx]
            }
            AppLanguage.ENGLISH -> when {
                combo >= 4 -> listOf(
                    "Unbelievable! $combo times combo! Unstoppable like Everest!",
                    "Phenomenal streak! $combo combos in a row!",
                    "Pure mastery! $combo consecutive matches!",
                    "Incredible focus! $combo times combo!"
                )[idx]
                combo >= 2 -> listOf(
                    "Awesome! $combo times combo!",
                    "Brilliant! ${tile.nameEn} cleared for a $combo streak!",
                    "Nice rhythm! $combo in a row!",
                    "Keep it rolling! $combo combo!"
                )[idx]
                else -> listOf(
                    "Nice match! ${tile.nameEn}!",
                    "Spot on!",
                    "Clean pair cleared!",
                    "Well played!"
                )[idx]
            }
            AppLanguage.NEWARI -> if (combo >= 2) "वाह! बांलाःगु $combo कम्बो!" else "ज्वः लात! ${tile.nameNe}!"
            AppLanguage.HINDI -> when {
                combo >= 3 -> "अद्भुत! लगातार $combo कॉम्बो! शानदार!"
                combo == 2 -> "वाह! ग़ज़ब का दोहरा कॉम्बो!"
                else -> listOf("शाबाश! ${tile.nameNe} मिल गया!", "बहुत बढ़िया जोड़ी!", "कमाल की चाल!", "सही निशाना!")[idx]
            }
            AppLanguage.MAITHILI -> if (combo >= 2) "अद्भुत! लगातार $combo कम्बो!" else "वाह! ${tile.nameNe} के जोड़ी मिलि गेल!"
            AppLanguage.TAMANG -> if (combo >= 2) "ज्याबा! लगातार $combo कम्बो!" else "ज्याबा! ${tile.nameNe} मिलिम!"
        }
    }

    fun voiceTrayWarning(lang: AppLanguage): String = when (lang) {
        AppLanguage.NEPALI -> "सावधान है! अब ट्रेमा मात्र एउटा स्लट बाँकी छ, सोचेर गोटी छान्नुहोस्।"
        AppLanguage.ENGLISH -> "Careful now! Only one slot left in your tray — choose your next tile wisely."
        AppLanguage.NEWARI -> "होस यानादिसँ! आः छगू जक स्लट ल्यं दनि।"
        AppLanguage.HINDI -> "सावधान! अब ट्रे में सिर्फ़ एक स्लॉट बचा है, सोचकर चुनें।"
        AppLanguage.MAITHILI -> "सावधान! आब ट्रे में मात्र एकटा स्लॉट बाँकी अछि।"
        AppLanguage.TAMANG -> "सावधान है! दाङ ट्रेरी गिक स्लट जेन बाँकी मुला।"
    }

    fun voiceVictory(lang: AppLanguage, stage: Int, stars: Int): String = when (lang) {
        AppLanguage.NEPALI -> if (stars == 3) {
            "हार्दिक बधाई छ! तपाईंले स्टेज $stage मा तीनै तारासहित शानदार विजय हासिल गर्नुभयो! अब अर्को शिखरतर्फ अघि बढौँ!"
        } else {
            "बधाई छ! स्टेज $stage सफलतापूर्वक पूरा भयो! अर्को रोमाञ्चक स्टेज तपाईंको प्रतीक्षामा छ!"
        }
        AppLanguage.ENGLISH -> if (stars == 3) {
            "Congratulations! A flawless three-star victory on Stage $stage! Ready for the next Himalayan challenge?"
        } else {
            "Well done! You conquered Stage $stage! Let's climb higher to the next peak!"
        }
        AppLanguage.NEWARI -> "भिंतुना! छिं स्टेज $stage बांलाक त्याकादिल! आः मेगु स्टेजपाखे न्ह्याः वने नु!"
        AppLanguage.HINDI -> "हार्दिक बधाई! आपने स्टेज $stage शानदार तरीके से जीत लिया! चलिए अगले शिखर की ओर बढ़ते हैं!"
        AppLanguage.MAITHILI -> "बधाई! अहाँ स्टेज $stage शानदार ढंग सँ जीति लेलहुँ! आब अगला स्टेज पर चलू!"
        AppLanguage.TAMANG -> "बधाई मुला! एसे स्टेज $stage ज्याबा लासि जितजी!"
    }

    fun voiceGameOver(lang: AppLanguage): String = when (lang) {
        AppLanguage.NEPALI -> "ओहो! चारवटै स्लट नमिलेका गोटीले भरियो। चिन्ता नलिनुहोस्, एकपटक फेरि प्रयास गरौँ — यसपालि पक्कै जित्नुहुन्छ!"
        AppLanguage.ENGLISH -> "Oh! All four tray slots filled up. Don't worry — take a breath and try again, you've got this!"
        AppLanguage.NEWARI -> "अहो! प्यंगू हे स्लट जाःल। चिन्ता कायेम्वाः, हाकनं छकः कुतः यानादिसँ!"
        AppLanguage.HINDI -> "ओह! चारों स्लॉट भर गए। कोई बात नहीं, एक बार फिर कोशिश करें — इस बार ज़रूर जीतेंगे!"
        AppLanguage.MAITHILI -> "ओहो! चारू स्लॉट भरि गेल। चिन्ता नहि करू, एक बेर फेर प्रयास करू!"
        AppLanguage.TAMANG -> "ओहो! ब्लि स्लट गङ्जी। चिन्ता थालाउ, दोहोरि प्रयास लाउ!"
    }
}
