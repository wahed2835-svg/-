package com.example.domain

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray

data class QuranAyah(
    val number: Int,
    val text: String,
    val page: Int,
    val juz: Int
)

data class QuranSurah(
    val id: Int,
    val name: String,
    val revelationType: String,
    val showBismillah: Boolean,
    val mushafPage: Int,
    val startJuz: Int,
    val ayahs: List<QuranAyah>
)

/**
 * Offline repository loading all 114 Surahs (6,236 authentic Uthmani ayahs)
 * in exact Mushaf order from bundled assets/quran_uthmani.json.
 */
object QuranRepository {

    @Volatile
    private var cachedSurahs: List<QuranSurah>? = null

    suspend fun loadAllSurahs(context: Context): List<QuranSurah> {
        cachedSurahs?.let { return it }
        return withContext(Dispatchers.IO) {
            cachedSurahs?.let { return@withContext it }
            val jsonText = context.assets.open("quran_uthmani.json")
                .bufferedReader(Charsets.UTF_8)
                .use { it.readText() }
            val array = JSONArray(jsonText)
            val result = ArrayList<QuranSurah>(array.length())
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val id = obj.getInt("id")
                val name = obj.getString("name")
                val rev = obj.getString("rev")
                val page = obj.getInt("page")
                val ayahsArr = obj.getJSONArray("ayahs")
                val ayahs = ArrayList<QuranAyah>(ayahsArr.length())
                for (j in 0 until ayahsArr.length()) {
                    val aObj = ayahsArr.getJSONObject(j)
                    ayahs.add(
                        QuranAyah(
                            number = aObj.getInt("n"),
                            text = aObj.getString("t"),
                            page = aObj.getInt("p"),
                            juz = aObj.getInt("j")
                        )
                    )
                }
                result.add(
                    QuranSurah(
                        id = id,
                        name = name,
                        revelationType = rev,
                        showBismillah = id != 1 && id != 9,
                        mushafPage = page,
                        startJuz = ayahs.firstOrNull()?.juz ?: 1,
                        ayahs = ayahs
                    )
                )
            }
            val ordered = result.sortedBy { it.id }
            cachedSurahs = ordered
            ordered
        }
    }

    fun getCachedSurahName(surahId: Int): String =
        cachedSurahs?.firstOrNull { it.id == surahId }?.name ?: fallbackName(surahId)

    private fun fallbackName(id: Int): String = when (id) {
        1 -> "الفاتحة"
        114 -> "الناس"
        else -> "سورة $id"
    }
}
