package com.example.domain

enum class AdhkarCategory(val id: String, val arabicName: String) {
    MORNING("morning", "الصباح"),
    EVENING("evening", "المساء"),
    AFTER_PRAYER("after_prayer", "بعد الصلاة"),
    TASBIH("tasbih", "المسبحة")
}

data class DhikrItem(
    val id: String,
    val category: AdhkarCategory,
    val text: String,
    val virtue: String,
    val targetCount: Int
)

object AdhkarCatalog {
    val morningAdhkar = listOf(
        DhikrItem(
            id = "m_kursi",
            category = AdhkarCategory.MORNING,
            text = "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ ۚ لَّهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ ۗ مَن ذَا الَّذِي يَشْفَعُ عِندَهُ إِلَّا بِإِذْنِهِ ۚ يَعْلَمُ مَا بَيْنَ أَيْدِيهِمْ وَمَا خَلْفَهُمْ ۖ وَلَا يُحِيطُونَ بِشَيْءٍ مِّنْ عِلْمِهِ إِلَّا بِمَا شَاءَ ۚ وَسِعَ كُرْسِيُّهُ السَّمَاوَاتِ وَالْأَرْضَ ۖ وَلَا يَئُودُهُ حِفْظُهُمَا ۚ وَهُوَ الْعَلِيُّ الْعَظِيمُ.",
            virtue = "من قالها حين يصبح أجير من الجن حتى يمسي.",
            targetCount = 1
        ),
        DhikrItem(
            id = "m_asbahna",
            category = AdhkarCategory.MORNING,
            text = "أَصْبَحْنَا وَأَصْبَحَ الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ.",
            virtue = "ذكر الصباح المأثور في حفظ اليوم وبركته.",
            targetCount = 1
        ),
        DhikrItem(
            id = "m_sayyid",
            category = AdhkarCategory.MORNING,
            text = "اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَهَ إِلَّا أَنْتَ، خَلَقْتَنِي وَأَنَا عَبْدُكَ، وَأَنَا عَلَى عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ، أَعُوذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ، أَبُوءُ لَكَ بِنِعْمَتِكَ عَلَيَّ، وَأَبُوءُ بِذَنْبِي فَاغْفِرْ لِي فَإِنَّهُ لَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ.",
            virtue = "سيد الاستغفار.",
            targetCount = 1
        ),
        DhikrItem(
            id = "m_bismillah",
            category = AdhkarCategory.MORNING,
            text = "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ.",
            virtue = "لم يضره شيء بإذن الله.",
            targetCount = 3
        ),
        DhikrItem(
            id = "m_radheet",
            category = AdhkarCategory.MORNING,
            text = "رَضِيتُ بِاللَّهِ رَبًّا، وَبِالْإِسْلَامِ دِينًا، وَبِمُحَمَّدٍ صَلَّى اللَّهُ عَلَيْهِ وَسَلَّمَ نَبِيًّا.",
            virtue = "كان حقاً على الله أن يرضيه يوم القيامة.",
            targetCount = 3
        ),
        DhikrItem(
            id = "m_subhan",
            category = AdhkarCategory.MORNING,
            text = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ.",
            virtue = "حُطَّت خطاياه وإن كانت مثل زبد البحر.",
            targetCount = 100
        )
    )

    val eveningAdhkar = listOf(
        DhikrItem(
            id = "e_amsayna",
            category = AdhkarCategory.EVENING,
            text = "أَمْسَيْنَا وَأَمْسَى الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ.",
            virtue = "ذكر المساء المأثور في حفظ الليل وسكينته.",
            targetCount = 1
        ),
        DhikrItem(
            id = "e_kalimat",
            category = AdhkarCategory.EVENING,
            text = "أَعُوذُ بِكَلِمَاتِ اللَّهِ التَّامَّاتِ مِنْ شَرِّ مَا خَلَقَ.",
            virtue = "حفظ من كل سوء في الليل.",
            targetCount = 3
        ),
        DhikrItem(
            id = "e_hasbi",
            category = AdhkarCategory.EVENING,
            text = "حَسْبِيَ اللَّهُ لَا إِلَهَ إِلَّا هُوَ عَلَيْهِ تَوَكَّلْتُ وَهُوَ رَبُّ الْعَرْشِ الْعَظِيمِ.",
            virtue = "كفاه الله ما أهمه من أمر الدنيا والآخرة.",
            targetCount = 7
        ),
        DhikrItem(
            id = "e_bismillah",
            category = AdhkarCategory.EVENING,
            text = "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ.",
            virtue = "لم يضره شيء بإذن الله.",
            targetCount = 3
        ),
        DhikrItem(
            id = "e_afiyah",
            category = AdhkarCategory.EVENING,
            text = "اللَّهُمَّ عَافِنِي فِي بَدَنِي، اللَّهُمَّ عَافِنِي فِي سَمْعِي، اللَّهُمَّ عَافِنِي فِي بَصَرِي، لَا إِلَهَ إِلَّا أَنْتَ.",
            virtue = "طلب العافية في الجسد والسمع والبصر.",
            targetCount = 3
        )
    )

    val afterPrayerAdhkar = listOf(
        DhikrItem(
            id = "p_istighfar",
            category = AdhkarCategory.AFTER_PRAYER,
            text = "أَسْتَغْفِرُ اللَّهَ (ثلاثاً)، اللَّهُمَّ أَنْتَ السَّلَامُ وَمِنْكَ السَّلَامُ، تَبَارَكْتَ يَا ذَا الْجَلَالِ وَالْإِكْرَامِ.",
            virtue = "أول ما يُقال دبر كل صلاة مكتوبة.",
            targetCount = 1
        ),
        DhikrItem(
            id = "p_subhan",
            category = AdhkarCategory.AFTER_PRAYER,
            text = "سُبْحَانَ اللَّهِ.",
            virtue = "ثلاثاً وثلاثين دبر كل صلاة.",
            targetCount = 33
        ),
        DhikrItem(
            id = "p_hamd",
            category = AdhkarCategory.AFTER_PRAYER,
            text = "الْحَمْدُ لِلَّهِ.",
            virtue = "ثلاثاً وثلاثين دبر كل صلاة.",
            targetCount = 33
        ),
        DhikrItem(
            id = "p_akbar",
            category = AdhkarCategory.AFTER_PRAYER,
            text = "اللَّهُ أَكْبَرُ.",
            virtue = "ثلاثاً وثلاثين دبر كل صلاة.",
            targetCount = 33
        ),
        DhikrItem(
            id = "p_tahlil",
            category = AdhkarCategory.AFTER_PRAYER,
            text = "لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ.",
            virtue = "تمام المائة؛ غُفرت خطاياه وإن كانت مثل زبد البحر.",
            targetCount = 1
        ),
        DhikrItem(
            id = "p_aenni",
            category = AdhkarCategory.AFTER_PRAYER,
            text = "اللَّهُمَّ أَعِنِّي عَلَى ذِكْرِكَ وَشُكْرِكَ وَحُسْنِ عِبَادَتِكَ.",
            virtue = "وصية النبي صلى الله عليه وسلم لمعاذ رضي الله عنه.",
            targetCount = 1
        )
    )

    val tasbihPhrases = listOf(
        "سُبْحَانَ اللَّهِ",
        "الْحَمْدُ لِلَّهِ",
        "اللَّهُ أَكْبَرُ",
        "لَا إِلَهَ إِلَّا اللَّهُ",
        "أَسْتَغْفِرُ اللَّهَ الْعَظِيمَ",
        "اللَّهُمَّ صَلِّ وَسَلِّمْ عَلَى نَبِيِّنَا مُحَمَّدٍ"
    )

    fun byCategory(category: AdhkarCategory): List<DhikrItem> = when (category) {
        AdhkarCategory.MORNING -> morningAdhkar
        AdhkarCategory.EVENING -> eveningAdhkar
        AdhkarCategory.AFTER_PRAYER -> afterPrayerAdhkar
        AdhkarCategory.TASBIH -> emptyList()
    }
}
