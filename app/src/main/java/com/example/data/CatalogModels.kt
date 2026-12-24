package com.example.data

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R

enum class GiLevel(val labelAr: String, val subtitleAr: String, val badge: String) {
    ULTRA("جي آي ألترا", "إخراج السيناريو وتخطيط المشاهد المعقدة", "GI Ultra"),
    PRO("جي آي برو", "توازن مثالي بين الجودة وسرعة التوليد", "GI Pro"),
    FAST("جي آي فاست", "مسودات سريعة ومراجعات أولية فورية", "GI Fast")
}

enum class ProductionMode(val labelAr: String, val subtitleAr: String) {
    FREE_VIDEO("فيديو حر", "من النص إلى مشاهد متكاملة"),
    SERIES("مسلسل", "حلقات مترابطة بشخصيات ثابتة"),
    DOCUMENTARY("وثائقي", "فصول وأرشيف وتعليق رصين")
}

enum class ResolutionOption(val label: String, val shortLabel: String, val widthPx: Int, val heightPx: Int) {
    P240("240p", "240p", 426, 240),
    P360("360p", "360p", 640, 360),
    P480("480p", "480p", 854, 480),
    P720("720p HD", "HD", 1280, 720),
    P1080("1080p Full HD", "FHD", 1920, 1080),
    P2160("4K Ultra HD (2160p)", "4K", 3840, 2160)
}

enum class AspectRatioOption(val label: String, val ratioValue: Float, val descAr: String) {
    PORTRAIT_9_16("9:16", 9f / 16f, "ريلز وشورتس"),
    LANDSCAPE_16_9("16:9", 16f / 9f, "يوتيوب وسينما"),
    SQUARE_1_1("1:1", 1f, "منشورات مربعة"),
    CINEMA_21_9("21:9", 21f / 9f, "شاشة عريضة سينمائية")
}

data class GlobalProductionStyle(
    val id: String,
    val titleAr: String,
    val descriptionAr: String,
    val defaultAspect: AspectRatioOption,
    val filterName: String,
    val pacingLabel: String,
    val audioMixLabel: String,
    val tintColor: Color,
    @DrawableRes val previewRes: Int
)

data class CharacterPreset(
    val id: String,
    val name: String,
    val categoryAge: String,
    val appearance: String,
    val outfitGear: String,
    val voiceToneDialect: String,
    val bodyLanguage: String,
    val accentColor: Color,
    val roleSummary: String,
    val isCustom: Boolean = false
)

data class TemplatePreset(
    val id: String,
    val title: String,
    val category: String,
    val description: String,
    val defaultPrompt: String,
    val durationMinutes: Int,
    val aspect: AspectRatioOption,
    val styleId: String,
    val resolution: ResolutionOption,
    @DrawableRes val previewRes: Int,
    val isCustom: Boolean = false
)

data class SoundEffectItem(
    val id: String,
    val nameAr: String,
    val categoryAr: String,
    val durationMs: Int,
    val freqStartHz: Double,
    val freqEndHz: Double,
    val waveform: String // sine, noise, pulse, chord, sweep
)

data class DialectVoiceProfile(
    val id: String,
    val nameAr: String,
    val regionAr: String,
    val localeTag: String,
    val pitch: Float,
    val rate: Float,
    val sampleText: String
)

data class StoryScene(
    val index: Int,
    val title: String,
    val durationSeconds: Int,
    val narration: String,
    val visualPrompt: String,
    val cameraMove: String,
    val sfxSuggestion: String,
    val colorGrade: String
)

data class TimelineClip(
    val id: String,
    val label: String,
    val track: String, // "video", "text", "audio"
    val startSec: Int,
    val durationSec: Int,
    val colorHex: Long,
    val detail: String = ""
)

data class EditorSnapshot(
    val aspect: AspectRatioOption,
    val filterName: String,
    val brightness: Float,
    val contrast: Float,
    val saturation: Float,
    val clips: List<TimelineClip>,
    val activeCameraMove: String,
    val activeStyle: String,
    val activeVisualElement: String,
    val activeFont: String,
    val activeTextStyle: String,
    val overlayText: String
)

object PixoCatalog {
    // 6 Global Production Styles (zero third-party trademarks or logos)
    val productionStyles = listOf(
        GlobalProductionStyle(
            id = "family_adventure",
            titleAr = "مغامرات وخيال عائلي",
            descriptionAr = "إضاءة دافئة وسرد مليء بالدهشة والأمل",
            defaultAspect = AspectRatioOption.LANDSCAPE_16_9,
            filterName = "ذهبي دافئ",
            pacingLabel = "إيقاع متصاعد مريح",
            audioMixLabel = "أوركسترا عائلية ناعمة",
            tintColor = Color(0xFFF59E0B),
            previewRes = R.drawable.img_preview_family
        ),
        GlobalProductionStyle(
            id = "scifi_cyber",
            titleAr = "خيال علمي وسايبربانك",
            descriptionAr = "تباين نيون وأجواء مستقبلية حادة",
            defaultAspect = AspectRatioOption.CINEMA_21_9,
            filterName = "نيون أزرق",
            pacingLabel = "مونتاج ديناميكي سريع",
            audioMixLabel = "سينث مستقبلي عميق",
            tintColor = Color(0xFF22D3EE),
            previewRes = R.drawable.img_preview_scifi
        ),
        GlobalProductionStyle(
            id = "cinematic_drama",
            titleAr = "دراما سينمائية",
            descriptionAr = "ظلال متوازنة وعمق ميداني مؤثر",
            defaultAspect = AspectRatioOption.CINEMA_21_9,
            filterName = "تباين سينمائي",
            pacingLabel = "لقطات طويلة معبّرة",
            audioMixLabel = "بيانو وأوتار هادئة",
            tintColor = Color(0xFF8B5CF6),
            previewRes = R.drawable.img_studio_hero
        ),
        GlobalProductionStyle(
            id = "investigative_doc",
            titleAr = "وثائقيات استقصائية وطبيعية",
            descriptionAr = "واقعية بصرية عالية وتعليق رصين",
            defaultAspect = AspectRatioOption.LANDSCAPE_16_9,
            filterName = "طبيعي موثق",
            pacingLabel = "إيقاع متزن تحليلي",
            audioMixLabel = "سرد صوتي + أصوات محيطية",
            tintColor = Color(0xFF10B981),
            previewRes = R.drawable.img_preview_doc
        ),
        GlobalProductionStyle(
            id = "anime_animation",
            titleAr = "أنمي ورسوم متحركة",
            descriptionAr = "ألوان مشبعة وحركات كاميرا تعبيرية",
            defaultAspect = AspectRatioOption.LANDSCAPE_16_9,
            filterName = "إشراق أنمي",
            pacingLabel = "إيقاع حيوي متجدد",
            audioMixLabel = "مؤثرات حركية وإيقاعات مشرقة",
            tintColor = Color(0xFFEC4899),
            previewRes = R.drawable.img_preview_family
        ),
        GlobalProductionStyle(
            id = "promo_teaser",
            titleAr = "إعلانات وتشويق",
            descriptionAr = "انتقالات خاطفة وضربات بصرية قوية",
            defaultAspect = AspectRatioOption.PORTRAIT_9_16,
            filterName = "توهج تشويقي",
            pacingLabel = "قطع إيقاعي سريع جداً",
            audioMixLabel = "ضربات جهيرة ورايزر",
            tintColor = Color(0xFFF97316),
            previewRes = R.drawable.img_preview_scifi
        )
    )

    // 15 Preset Characters
    val presetCharacters = listOf(
        CharacterPreset("c1", "طارق المنصور", "رجل • 34 سنة", "ملامح حادة، لحية خفيفة، عيون عسلية", "معطف كحلي تقني وجهاز مسح ضوئي", "هادئ وواثق • فصحى معاصرة", "وقفات ثابتة وحركات يد محسوبة", Color(0xFF3B82F6), "محقق ومحلل مستقبلي"),
        CharacterPreset("c2", "ليلى الشهابي", "امرأة • 28 سنة", "شعر أسود طويل، نظرة ذكية وحيوية", "سترة استكشاف رملية وكاميرا ميدانية", "حماسية ومقنعة • لهجة شامية ناعمة", "تفاعل سريع وتعبير وجه غني", Color(0xFF8B5CF6), "مراسلة وثائقيات ميدانية"),
        CharacterPreset("c3", "عمر الفارسي", "شاب • 22 سنة", "ملامح عصرية، ابتسامة ودودة", "هودي رمادي وسماعة رأس مستقبلية", "عصري وسريع • لهجة خليجية شبابية", "حركة مرنة وإشارات ديناميكية", Color(0xFF22D3EE), "صانع محتوى تقني"),
        CharacterPreset("c4", "سلمى الناصر", "امرأة • 41 سنة", "حضور قيادي وقور ونظارة أنيقة", "بدلة داكنة رسمية ووشاح حريري", "رزينة وعميقة • فصحى وثائقية", "هدوء تام وتواصل بصري مباشر", Color(0xFF10B981), "راوية وباحثة تاريخية"),
        CharacterPreset("c5", "ماجد القحطاني", "رجل • 48 سنة", "بشرة سمراء، ملامح صحراوية أصيلة", "عباءة داكنة وبوصلة نحاسية قديمة", "حكيم ودافئ • لهجة سعودية أصيلة", "خطوات متزنة وإيماءات وقورة", Color(0xFFEAB308), "حكواتي الصحراء والتراث"),
        CharacterPreset("c6", "نور الهدى", "طفلة • 10 سنوات", "عيون واسعة لامعة وضحكة بريئة", "معطف أصفر ملوّن وحقيبة مغامرات", "مرحة وفضولية • عربية مبسطة", "قفزات خفيفة وتعبير دهشة مستمر", Color(0xFFF97316), "بطلة مغامرات عائلية"),
        CharacterPreset("c7", "زياد كمال", "رجل • 31 سنة", "بنية رياضية وندبة خفيفة فوق الحاجب", "درع خفيف أسود بأطراف نيون زرقاء", "حاسم ومقتضب • لهجة مصرية سينمائية", "استعداد حركي وحضور قوي", Color(0xFF0EA5E9), "قائد فرقة خيال علمي"),
        CharacterPreset("c8", "مريم التونسي", "امرأة • 26 سنة", "ملامح متوسطية ناعمة وابتسامة هادئة", "ملابس فنية ملونة وفرشاة رسم رقمية", "شاعرية وعذبة • لهجة مغاربية خفيفة", "حركات انسيابية معبرة", Color(0xFFEC4899), "رسامة ومصممة عوالم"),
        CharacterPreset("c9", "د. كريم حداد", "رجل • 55 سنة", "شعر فضي مرتب وملامح عالم مخضرم", "معطف مختبر أبيض وقرص بيانات مضيء", "دقيق وموضوعي • فصحى أكاديمية", "يشرح بهدوء مع إشارات توضيحية", Color(0xFF6366F1), "عالم فيزياء وفضاء"),
        CharacterPreset("c10", "رنا العبيدي", "امرأة • 29 سنة", "ملامح قوية وعيون حادة", "سترة جلدية بنية ومصباح كشاف", "جريئة ومباشرة • لهجة عراقية واضحة", "ثقة عالية وحضور كاميرا لافت", Color(0xFFF43F5E), "مستكشفة آثار قديمة"),
        CharacterPreset("c11", "آدم الروبوت GI-7", "كيان آلي • بلا عمر", "هيكل أبيض ميتاليك وعينان مضيئتان سماويتان", "دروع خفيفة مضاءة بحلقات طاقة", "صوت رقمي لطيف ومحايد • فصحى", "انحناءات آلية متزنة ولطيفة", Color(0xFF06B6D4), "مساعد ذكي في عالم سايبربانك"),
        CharacterPreset("c12", "يوسف العلي", "رجل • 38 سنة", "ملامح هادئة ولحية مشذبة", "قميص كتان أبيض وكوب قهوة", "بسيط ومريح • لهجة أردنية دافئة", "إيماءات طبيعية قريبة من المشاهد", Color(0xFF14B8A6), "مقدّم قصص إنسانية"),
        CharacterPreset("c13", "هبة الجبالي", "امرأة • 35 سنة", "ملامح أنيقة وإضاءة ناعمة", "فستان سهرة داكن بتفاصيل ذهبية", "أنيقة وجذابة • لهجة لبنانية سلسة", "حركات ناعمة وإيقاع حديث موزون", Color(0xFFD97706), "مذيعة ومقدمة إعلانات فاخرة"),
        CharacterPreset("c14", "فيصل البدر", "شاب • 25 سنة", "طاقة عالية ونظرة مغامرة", "سترة تسلق حمراء وخوذة تصوير", "حماسي ومشوق • لهجة كويتية حيوية", "حركة سريعة وزوايا تصوير قريبة", Color(0xFFEF4444), "مغامر طبيعة وتحديات"),
        CharacterPreset("c15", "أبو سامي", "مسن • 68 سنة", "وجه مليء بالتجاعيد الحكيمة وعينان ضاحكتان", "ثوب تقليدي ونظارة دائرية قديمة", "حنون وقصصي • لهجة سورية تراثية", "يتكلم ببطء مع وقفات درامية", Color(0xFFA855F7), "الراوي الحكيم للختام")
    )

    // 11 Preset Templates
    val presetTemplates = listOf(
        TemplatePreset("t1", "إعلان منتج فاخر", "إعلانات", "لقطات ماكرو مضيئة مع حركة بطيئة وشعار ختامي", "أنتج إعلاناً فاخراً لمنتج تقني أنيق مع إضاءة ذهبية على خلفية سوداء وحركة كاميرا مدارية", 1, AspectRatioOption.PORTRAIT_9_16, "promo_teaser", ResolutionOption.P1080, R.drawable.img_studio_hero),
        TemplatePreset("t2", "ملخص وثائقي تاريخي", "وثائقي", "فصول زمنية مع لقطات أرشيفية وتعليق رصين", "قدّم وثائقياً تاريخياً مشوقاً عن طريق الحرير والمدن الصحراوية القديمة بأسلوب بصري مهيب", 5, AspectRatioOption.LANDSCAPE_16_9, "investigative_doc", ResolutionOption.P2160, R.drawable.img_preview_doc),
        TemplatePreset("t3", "حلقة مسلسل خيال علمي", "مسلسل", "بناء عالم مستقبلي مع حوار بين شخصيتين ثابتتين", "اكتب الحلقة الأولى من مسلسل خيال علمي حول مدينة نيون تحتضن أول بوابة زمنية عربية", 8, AspectRatioOption.CINEMA_21_9, "scifi_cyber", ResolutionOption.P1080, R.drawable.img_preview_scifi),
        TemplatePreset("t4", "قصة أطفال قبل النوم", "عائلي", "مغامرة هادئة بألوان ليلية وفوانيس سحرية", "احكِ قصة عائلية ساحرة عن طفلة تطارد فانوساً مضيئاً فوق قرية جبلية هادئة", 4, AspectRatioOption.LANDSCAPE_16_9, "family_adventure", ResolutionOption.P1080, R.drawable.img_preview_family),
        TemplatePreset("t5", "ريلز معرفي سريع", "سوشيال", "معلومة مكثفة في 60 ثانية بإيقاع بصري خاطف", "لخّص 5 حقائق مذهلة عن استكشاف الفضاء العميق بأسلوب جذاب وسريع مع ترجمة متحركة", 1, AspectRatioOption.PORTRAIT_9_16, "promo_teaser", ResolutionOption.P1080, R.drawable.img_preview_scifi),
        TemplatePreset("t6", "مشهد درامي حواري", "دراما", "تبادل زوايا Close-Up مع موسيقى بيانو خافتة", "مشهد درامي ليلي في محطة قطار هادئة حيث يلتقي صديقان بعد عشر سنوات من الغياب", 3, AspectRatioOption.CINEMA_21_9, "cinematic_drama", ResolutionOption.P1080, R.drawable.img_studio_hero),
        TemplatePreset("t7", "مقدمة قناة تقنية", "تقنية", "استعراض جرافيكي ثلاثي الأبعاد مع إيقاع حديث", "أنشئ مقدمة سينمائية سريعة لاستوديو صناعة فيديو بالذكاء الاصطناعي بألوان زرقاء وسماوية", 1, AspectRatioOption.LANDSCAPE_16_9, "scifi_cyber", ResolutionOption.P1080, R.drawable.img_studio_hero),
        TemplatePreset("t8", "فيلم أنمي قصير", "أنمي", "لقطات تعبيرية حركية ومؤثرات بصرية متوهجة", "اصنع بداية فيلم أنمي حماسي عن حارس الغيوم الذي يكتشف خريطة السماء المفقودة", 6, AspectRatioOption.LANDSCAPE_16_9, "anime_animation", ResolutionOption.P1080, R.drawable.img_preview_family),
        TemplatePreset("t9", "رحلة طبيعة برية", "وثائقي", "تصوير جوي بانورامي للأودية والجبال وقت الشروق", "رحلة بصرية هادئة عبر أعمق الأودية الحمراء في العالم مع تعليق صوتي متأمل وموسيقى طبيعية", 7, AspectRatioOption.LANDSCAPE_16_9, "investigative_doc", ResolutionOption.P2160, R.drawable.img_preview_doc),
        TemplatePreset("t10", "تشويقية فيلم (Teaser)", "تشويق", "قطع سريع، صمت درامي مفاجئ، وضربة ختامية", "اصنع إعلاناً تشويقياً مدته دقيقة واحدة لفيلم غموض يدور داخل مرصد فلكي مهجور", 1, AspectRatioOption.CINEMA_21_9, "promo_teaser", ResolutionOption.P1080, R.drawable.img_studio_hero),
        TemplatePreset("t11", "بطاقة قصة مربعة", "سوشيال", "تصميم 1:1 متوازن للشرح والاقتباسات المصورة", "اعرض اقتباساً ملهماً عن الإبداع والمثابرة على خلفية سينمائية متحركة مع موسيقى دافئة", 2, AspectRatioOption.SQUARE_1_1, "cinematic_drama", ResolutionOption.P720, R.drawable.img_preview_doc)
    )

    // 31 Sound Effects
    val soundEffects = listOf(
        SoundEffectItem("sx1", "ضربة سينمائية عميقة", "سينما", 1200, 140.0, 38.0, "chord"),
        SoundEffectItem("sx2", "انتقال هوائي سريع (Whoosh)", "انتقالات", 550, 260.0, 1100.0, "sweep"),
        SoundEffectItem("sx3", "رايزر تشويقي صاعد", "تشويق", 1600, 180.0, 920.0, "sweep"),
        SoundEffectItem("sx4", "نبضة قلب درامية", "دراما", 900, 95.0, 52.0, "pulse"),
        SoundEffectItem("sx5", "شرارة ذكاء GI", "تقنية", 600, 620.0, 1480.0, "sine"),
        SoundEffectItem("sx6", "وميض كاميرا رقمي", "أدوات", 260, 1400.0, 420.0, "noise"),
        SoundEffectItem("sx7", "تشويش إشارة (Glitch)", "خيال علمي", 480, 980.0, 190.0, "noise"),
        SoundEffectItem("sx8", "انخفاض جهير (Sub Drop)", "سينما", 1100, 110.0, 32.0, "sweep"),
        SoundEffectItem("sx9", "رنين جرس افتتاحي", "مقدمات", 950, 880.0, 880.0, "chord"),
        SoundEffectItem("sx10", "نقرة واجهة ناعمة", "أدوات", 180, 740.0, 510.0, "sine"),
        SoundEffectItem("sx11", "خطوات على رمل", "طبيعة", 700, 280.0, 200.0, "noise"),
        SoundEffectItem("sx12", "ريح صحراوية هادئة", "طبيعة", 1800, 190.0, 310.0, "noise"),
        SoundEffectItem("sx13", "رعد بعيد مهيب", "طبيعة", 1700, 120.0, 44.0, "noise"),
        SoundEffectItem("sx14", "مطر خفيف ليلي", "طبيعة", 1800, 520.0, 480.0, "noise"),
        SoundEffectItem("sx15", "أمواج بحر متتابعة", "طبيعة", 1800, 160.0, 260.0, "noise"),
        SoundEffectItem("sx16", "إشعار تقني مزدوج", "تقنية", 420, 660.0, 990.0, "chord"),
        SoundEffectItem("sx17", "فتح باب آلي", "خيال علمي", 750, 220.0, 460.0, "sweep"),
        SoundEffectItem("sx18", "مسح ضوئي (Scanner)", "خيال علمي", 850, 520.0, 1320.0, "sine"),
        SoundEffectItem("sx19", "إغلاق عدسة سينما", "أدوات", 320, 480.0, 150.0, "pulse"),
        SoundEffectItem("sx20", "انفجار طاقة خفيف", "أكشن", 950, 300.0, 48.0, "noise"),
        SoundEffectItem("sx21", "صفير هواء خاطف", "انتقالات", 400, 1250.0, 340.0, "sweep"),
        SoundEffectItem("sx22", "نغمة بيانو معلّقة", "دراما", 1300, 440.0, 440.0, "chord"),
        SoundEffectItem("sx23", "وتر كمان حزين", "دراما", 1400, 392.0, 392.0, "chord"),
        SoundEffectItem("sx24", "طقطقة آلة كاتبة", "وثائقي", 650, 900.0, 600.0, "pulse"),
        SoundEffectItem("sx25", "تحول مشهد (Warp)", "انتقالات", 900, 240.0, 880.0, "sweep"),
        SoundEffectItem("sx26", "نغمة نجاح التصدير", "أدوات", 750, 523.0, 784.0, "chord"),
        SoundEffectItem("sx27", "صوت عدّ تنازلي", "تشويق", 900, 800.0, 800.0, "pulse"),
        SoundEffectItem("sx28", "رنين سيف ضوئي", "خيال علمي", 800, 320.0, 510.0, "sine"),
        SoundEffectItem("sx29", "زقزقة فجر خفيفة", "طبيعة", 900, 1600.0, 2100.0, "sine"),
        SoundEffectItem("sx30", "قرع طبول متصاعد", "تشويق", 1200, 130.0, 95.0, "pulse"),
        SoundEffectItem("sx31", "تلاشي ختامي ناعم", "مقدمات", 1350, 440.0, 220.0, "chord")
    )

    // 16 Dialects / Voice Profiles + TTS
    val dialectProfiles = listOf(
        DialectVoiceProfile("d1", "العربية الفصحى الوثائقية", "رسمي عالمي", "ar", 0.92f, 0.92f, "في قلب الصحراء الصامتة، تبدأ حكاية لا تُنسى."),
        DialectVoiceProfile("d2", "الفصحى السينمائية العميقة", "إخباري/دراما", "ar", 0.80f, 0.88f, "كل مشهد يحمل سراً ينتظر من يكتشفه."),
        DialectVoiceProfile("d3", "اللهجة السعودية", "الخليج", "ar-SA", 0.96f, 0.98f, "يا هلا بكم في استوديو بكسو جي لصناعة الفيديو."),
        DialectVoiceProfile("d4", "اللهجة المصرية", "مصر", "ar-EG", 1.02f, 1.05f, "أهلاً بيكم، يلا نبدأ نعمل فيلمنا الجديد بالذكاء الاصطناعي."),
        DialectVoiceProfile("d5", "اللهجة الشامية", "بلاد الشام", "ar-JO", 1.04f, 0.96f, "مرحبا فيكم، اليوم رح نحوّل فكرتكم لمشهد سينمائي رائع."),
        DialectVoiceProfile("d6", "اللهجة الإماراتية", "الخليج", "ar-AE", 0.98f, 1.00f, "حياكم الله في تجربة إخراج مستقبلية وسهلة."),
        DialectVoiceProfile("d7", "اللهجة الكويتية", "الخليج", "ar-KW", 1.00f, 1.02f, "خلونا نصنع قصة قصيرة بإخراج عالمي اليوم."),
        DialectVoiceProfile("d8", "اللهجة العراقية", "الرافدين", "ar-IQ", 0.94f, 0.95f, "أهلاً وسهلاً، هسه نبدأ بتجهيز المشهد الأول."),
        DialectVoiceProfile("d9", "اللهجة المغربية", "المغرب العربي", "ar-MA", 1.00f, 1.04f, "مرحباً بكم، غادي نصاوبو فيديو زوين بزاف."),
        DialectVoiceProfile("d10", "اللهجة التونسية", "المغرب العربي", "ar-TN", 1.03f, 1.00f, "عسلامة، اليوم نعملو مونتاج سينمائي سريع."),
        DialectVoiceProfile("d11", "اللهجة الجزائرية", "المغرب العربي", "ar-DZ", 0.97f, 1.00f, "مرحباً بيكم، يلا نخدمو محتوى مميز مع بكسو جي."),
        DialectVoiceProfile("d12", "اللهجة اللبنانية", "بلاد الشام", "ar-LB", 1.06f, 0.97f, "هاي، خلينا نبدع سوا بمشهد أنيق ورايق."),
        DialectVoiceProfile("d13", "اللهجة السودانية", "وادي النيل", "ar-SD", 0.92f, 0.94f, "حبابكم عشرة، اليوم نحكي قصة جميلة سوا."),
        DialectVoiceProfile("d14", "راوي الأطفال اللطيف", "عائلي/قصص", "ar", 1.18f, 0.92f, "كان يا ما كان، في قرية مضاءة بالفوانيس السحرية!"),
        DialectVoiceProfile("d15", "الإنجليزية العالمية (US)", "English", "en-US", 1.0f, 1.0f, "Welcome to Pixo GI, your private AI cinema studio."),
        DialectVoiceProfile("d16", "الفرنسية السينمائية", "Français", "fr-FR", 0.98f, 0.95f, "Bienvenue dans Pixo GI, votre studio de création local.")
    )

    // 32 Camera Movements
    val cameraMovements = listOf(
        "ثابتة سينمائية", "تقدم بطيء (Dolly In)", "تراجع كاشف (Dolly Out)", "بانوراما يمين",
        "بانوراما يسار", "إمالة للأعلى (Tilt Up)", "إمالة للأسفل (Tilt Down)", "مدارية 360°",
        "درون صاعد (Crane Up)", "درون هابط (Crane Down)", "تتبع جانبي (Truck Left)", "تتبع معاكس (Truck Right)",
        "تأثير هيتشكوك (Dolly Zoom)", "محمولة طبيعية (Handheld)", "انزلاق سلس (Gimbal Glide)", "زاوية هولندية مائلة",
        "انقضاض سريع (FPV Dive)", "تركيز متبدل (Rack Focus)", "تتبع من الخلف (Over Shoulder)", "عين الطائر (Top Down)",
        "زاوية منخفضة مهيبة", "زاوية مرتفعة درامية", "تقريب خاطف (Crash Zoom)", "التفاف حلزوني (Spiral)",
        "قوس سينمائي (Arc Shot)", "عبور بوابة (Through Object)", "منظور الشخص الأول (POV)", "ماكرو منزلق",
        "انجراف فضائي حر", "انتقال ضبابي (Whip Pan)", "تثبيت على الوجه (Face Lock)", "مسح أفقي واسع"
    )

    // 14 Cinematic Styles
    val cinematicStyles = listOf(
        "نيون سايبربانك", "سينما نوار أبيض وأسود", "ذهبي غروب كلاسيكي", "وثائقي طبيعي نقي",
        "خيال عائلي متوهج", "أنمي مرسوم يدوياً", "ألوان فيلم 35mm", "واقعية فائقة HDR",
        "ضبابي شاعري", "صحراوي دافئ", "أزرق قطبي بارد", "تباين تشويقي حاد",
        "باستيل حالم", "ملحمي تاريخي"
    )

    // 10 Visual Elements
    val visualElements = listOf(
        "جزيئات غبار ذهبي", "مطر سينمائي خفيف", "وهج عدسة أنامورفيك", "ضباب أرضي متحرك",
        "شرارات طاقة متطايرة", "خطوط سرعة نيون", "حبوب فيلم كلاسيكي", "أشعة شمس مخترقة",
        "انعكاسات زجاجية", "إطار حدود سينما 21:9"
    )

    // 14 Fonts
    val fontNames = listOf(
        "Cairo Bold", "IBM Plex Sans Arabic", "Cairo Light", "IBM Plex Medium",
        "نسخ حديث", "رقعة معاصر", "كوفي هندسي", "سينمائي عريض",
        "أخباري متوازن", "تشويقي سميك", "شاعري ناعم", "وثائقي واضح",
        "رقمي مستقبلي", "عناوين فاخرة"
    )

    // 12 Text Display Styles
    val textDisplayStyles = listOf(
        "ترجمة سينمائية سفلية", "كلمة بكلمة متوهجة", "شريط أخبار سفلي", "عنوان عريض بالمنتصف",
        "كتابة آلة كاتبة", "ظهور تدريجي ناعم", "بطاقة خلفية ضبابية", "إطار نيون متحرك",
        "تباين أصفر وثائقي", "انزلاق جانبي أنيق", "عنوان ذهبي فاخر", "تظليل درامي شفاف"
    )
}
