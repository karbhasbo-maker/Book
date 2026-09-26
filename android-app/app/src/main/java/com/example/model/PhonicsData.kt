package com.example.model

import androidx.compose.ui.graphics.Color

enum class LanguageMode(val code: String, val labelEn: String, val labelHi: String) {
    ENGLISH("en", "EN", "EN"),
    HINDI("hi", "हिं", "हिं"),
    BOTH("both", "EN+हिं", "EN+हिं")
}

data class PhonicsItem(
    val id: String,
    val text: String,
    val pronounce: String,
    val hi: String,
    val exampleWordEn: String = "",
    val exampleWordHi: String = ""
)

data class PhonicsCategoryTheme(
    val solid: Color,
    val tint: Color,
    val text: Color,
    val borderAccent: Color
)

data class PhonicsCategory(
    val titleEn: String,
    val titleHi: String,
    val descriptionEn: String,
    val descriptionHi: String,
    val themeKey: String,
    val items: List<PhonicsItem>
)

object PhonicsRepository {

    val colorThemes = mapOf(
        "emerald" to PhonicsCategoryTheme(
            solid = Color(0xFF5A5A40),
            tint = Color(0xFFF2F1E8),
            text = Color(0xFF3F3F2C),
            borderAccent = Color(0xFF8C8C6B)
        ),
        "blue" to PhonicsCategoryTheme(
            solid = Color(0xFF7DA5B3),
            tint = Color(0xFFEBF3F6),
            text = Color(0xFF3B5E6B),
            borderAccent = Color(0xFFA2C4D1)
        ),
        "rose" to PhonicsCategoryTheme(
            solid = Color(0xFFC36A4D),
            tint = Color(0xFFFCEAE5),
            text = Color(0xFF8B3A21),
            borderAccent = Color(0xFFE0937A)
        ),
        "purple" to PhonicsCategoryTheme(
            solid = Color(0xFF8B7DA5),
            tint = Color(0xFFF3F0F8),
            text = Color(0xFF55486E),
            borderAccent = Color(0xFFB3A7CB)
        ),
        "amber" to PhonicsCategoryTheme(
            solid = Color(0xFFA59E7D),
            tint = Color(0xFFF7F5EB),
            text = Color(0xFF635E43),
            borderAccent = Color(0xFFC4BE9E)
        ),
        "cyan" to PhonicsCategoryTheme(
            solid = Color(0xFF538D9E),
            tint = Color(0xFFE8F2F5),
            text = Color(0xFF275563),
            borderAccent = Color(0xFF7CB3C2)
        )
    )

    val categories = listOf(
        PhonicsCategory(
            titleEn = "Vowels",
            titleHi = "स्वर",
            descriptionEn = "The five core vowel letters.",
            descriptionHi = "पांच मूल स्वर अक्षर।",
            themeKey = "emerald",
            items = listOf(
                PhonicsItem("cat0-0", "a", "a", "अ", exampleWordEn = "Apple", exampleWordHi = "सेब"),
                PhonicsItem("cat0-1", "e", "e", "ए", exampleWordEn = "Elephant", exampleWordHi = "हाथी"),
                PhonicsItem("cat0-2", "i", "i", "इ", exampleWordEn = "Igloo", exampleWordHi = "इग्लू"),
                PhonicsItem("cat0-3", "o", "o", "ओ", exampleWordEn = "Octopus", exampleWordHi = "अष्टबाहु"),
                PhonicsItem("cat0-4", "u", "u", "उ", exampleWordEn = "Umbrella", exampleWordHi = "छतरी")
            )
        ),
        PhonicsCategory(
            titleEn = "Consonants",
            titleHi = "व्यंजन",
            descriptionEn = "Basic consonant sounds.",
            descriptionHi = "मूल व्यंजन ध्वनियाँ।",
            themeKey = "blue",
            items = listOf(
                PhonicsItem("cat1-0", "b", "buh", "ब", exampleWordEn = "Ball", exampleWordHi = "गेंद"),
                PhonicsItem("cat1-1", "c", "kuh", "क", exampleWordEn = "Cat", exampleWordHi = "बिल्ली"),
                PhonicsItem("cat1-2", "d", "duh", "ड", exampleWordEn = "Dog", exampleWordHi = "कुत्ता"),
                PhonicsItem("cat1-3", "f", "fuh", "फ़", exampleWordEn = "Fish", exampleWordHi = "मछली"),
                PhonicsItem("cat1-4", "g", "guh", "ग", exampleWordEn = "Goat", exampleWordHi = "बकरी"),
                PhonicsItem("cat1-5", "h", "huh", "ह", exampleWordEn = "Hat", exampleWordHi = "टोपी"),
                PhonicsItem("cat1-6", "j", "juh", "ज", exampleWordEn = "Jug", exampleWordHi = "जग"),
                PhonicsItem("cat1-7", "k", "kuh", "क", exampleWordEn = "Kite", exampleWordHi = "पतंग"),
                PhonicsItem("cat1-8", "l", "ull", "ल", exampleWordEn = "Lion", exampleWordHi = "शेर"),
                PhonicsItem("cat1-9", "m", "mm", "म", exampleWordEn = "Monkey", exampleWordHi = "बंदर"),
                PhonicsItem("cat1-10", "n", "nn", "न", exampleWordEn = "Nest", exampleWordHi = "घोंसला"),
                PhonicsItem("cat1-11", "p", "puh", "प", exampleWordEn = "Parrot", exampleWordHi = "तोता"),
                PhonicsItem("cat1-12", "qu", "kwuh", "क्व", exampleWordEn = "Queen", exampleWordHi = "रानी"),
                PhonicsItem("cat1-13", "r", "err", "र", exampleWordEn = "Rabbit", exampleWordHi = "खरगोश"),
                PhonicsItem("cat1-14", "s", "sss", "स", exampleWordEn = "Sun", exampleWordHi = "सूरज"),
                PhonicsItem("cat1-15", "t", "tuh", "ट", exampleWordEn = "Tiger", exampleWordHi = "बाघ"),
                PhonicsItem("cat1-16", "v", "vuh", "व", exampleWordEn = "Van", exampleWordHi = "गाड़ी"),
                PhonicsItem("cat1-17", "w", "wuh", "व", exampleWordEn = "Watch", exampleWordHi = "घड़ी"),
                PhonicsItem("cat1-18", "x", "ks", "क्स", exampleWordEn = "Xylophone", exampleWordHi = "जाइलोफोन"),
                PhonicsItem("cat1-19", "y", "yuh", "य", exampleWordEn = "Yak", exampleWordHi = "याक"),
                PhonicsItem("cat1-20", "z", "zzz", "ज़", exampleWordEn = "Zebra", exampleWordHi = "जेब्रा")
            )
        ),
        PhonicsCategory(
            titleEn = "Short Vowels",
            titleHi = "ह्रस्व स्वर",
            descriptionEn = "Crisp, short vowel sounds.",
            descriptionHi = "छोटी, स्पष्ट स्वर ध्वनियाँ।",
            themeKey = "rose",
            items = listOf(
                PhonicsItem("cat2-0", "a", "ah", "अ (ह्रस्व)", exampleWordEn = "Apple", exampleWordHi = "अपर"),
                PhonicsItem("cat2-1", "e", "eh", "ए (ह्रस्व)", exampleWordEn = "Egg", exampleWordHi = "अंडा"),
                PhonicsItem("cat2-2", "i", "ih", "इ (ह्रस्व)", exampleWordEn = "Ink", exampleWordHi = "स्याही"),
                PhonicsItem("cat2-3", "o", "aw", "ऑ (ह्रस्व)", exampleWordEn = "Owl", exampleWordHi = "उल्लू"),
                PhonicsItem("cat2-4", "u", "uh", "अ (ह्रस्व)", exampleWordEn = "Up", exampleWordHi = "ऊपर")
            )
        ),
        PhonicsCategory(
            titleEn = "Long Vowels",
            titleHi = "दीर्घ स्वर",
            descriptionEn = "Vowels that say their own name.",
            descriptionHi = "स्वर जो अपना ही नाम बोलते हैं।",
            themeKey = "purple",
            items = listOf(
                PhonicsItem("cat3-0", "ai", "ay", "ऐ", exampleWordEn = "Rain", exampleWordHi = "बारिश"),
                PhonicsItem("cat3-1", "ee", "ee", "ई", exampleWordEn = "Bee", exampleWordHi = "मधुमक्खी"),
                PhonicsItem("cat3-2", "ie", "eye", "आई", exampleWordEn = "Pie", exampleWordHi = "पाई"),
                PhonicsItem("cat3-3", "oa", "oh", "ओ", exampleWordEn = "Boat", exampleWordHi = "नाव"),
                PhonicsItem("cat3-4", "ue", "you", "यू", exampleWordEn = "Cube", exampleWordHi = "घन")
            )
        ),
        PhonicsCategory(
            titleEn = "R-controlled",
            titleHi = "र-नियंत्रित स्वर",
            descriptionEn = "Vowels followed by 'r'.",
            descriptionHi = "'r' के बाद आने वाले स्वर।",
            themeKey = "amber",
            items = listOf(
                PhonicsItem("cat4-0", "ar", "ar", "आर", exampleWordEn = "Star", exampleWordHi = "तारा"),
                PhonicsItem("cat4-1", "er", "er", "अर", exampleWordEn = "Teacher", exampleWordHi = "शिक्षक"),
                PhonicsItem("cat4-2", "ir", "er", "इर", exampleWordEn = "Bird", exampleWordHi = "पक्षी"),
                PhonicsItem("cat4-3", "or", "or", "और", exampleWordEn = "Fork", exampleWordHi = "कांटा"),
                PhonicsItem("cat4-4", "ur", "er", "उर", exampleWordEn = "Surf", exampleWordHi = "सर्फ")
            )
        ),
        PhonicsCategory(
            titleEn = "Alternatives",
            titleHi = "वैकल्पिक रूप",
            descriptionEn = "Different letter combos, same sounds.",
            descriptionHi = "अलग अक्षर संयोजन, एक जैसी ध्वनियाँ।",
            themeKey = "cyan",
            items = listOf(
                PhonicsItem("cat5-0", "oi / oy", "oy", "ऑय", exampleWordEn = "Coin / Boy", exampleWordHi = "सिक्का / लड़का"),
                PhonicsItem("cat5-1", "ou / ow", "ow", "औ", exampleWordEn = "Cloud / Cow", exampleWordHi = "बादल / गाय"),
                PhonicsItem("cat5-2", "ai / ay", "ay", "ऐ", exampleWordEn = "Train / Day", exampleWordHi = "रेलगाड़ी / दिन"),
                PhonicsItem("cat5-3", "au / aw", "aw", "ऑ", exampleWordEn = "August / Saw", exampleWordHi = "अगस्त / आरी")
            )
        )
    )
}
