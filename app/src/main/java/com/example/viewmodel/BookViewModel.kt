package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.TextToSpeechHelper
import com.example.data.BookRepository
import com.example.data.SearchResult
import com.example.data.local.AppDatabase
import com.example.data.model.BookmarkEntity
import com.example.data.model.FavoriteEntity
import com.example.data.model.HadithItem
import com.example.data.model.QuranVerse
import com.example.data.model.TasbeehRecord
import com.example.ui.theme.AppReadingTheme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class BookViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val bookDao = db.bookDao()
    val ttsHelper = TextToSpeechHelper(application)

    // Current page in reader (1 to 21)
    private val _currentPage = MutableStateFlow(1)
    val currentPage: StateFlow<Int> = _currentPage.asStateFlow()

    // Reading display settings
    private val _fontSize = MutableStateFlow(19f)
    val fontSize: StateFlow<Float> = _fontSize.asStateFlow()

    private val _readingTheme = MutableStateFlow(AppReadingTheme.PARCHMENT)
    val readingTheme: StateFlow<AppReadingTheme> = _readingTheme.asStateFlow()

    // Search
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchResults = MutableStateFlow<List<SearchResult>>(emptyList())
    val searchResults: StateFlow<List<SearchResult>> = _searchResults.asStateFlow()

    // Tasbeeh
    private val _activeDhikrId = MutableStateFlow("istighfar")
    val activeDhikrId: StateFlow<String> = _activeDhikrId.asStateFlow()

    private val _tasbeehCount = MutableStateFlow(0)
    val tasbeehCount: StateFlow<Int> = _tasbeehCount.asStateFlow()

    private val _tasbeehTarget = MutableStateFlow(100)
    val tasbeehTarget: StateFlow<Int> = _tasbeehTarget.asStateFlow()

    // Bookmarks Flow
    val bookmarks: StateFlow<List<BookmarkEntity>> = bookDao.getAllBookmarks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Favorites Flow
    val favorites: StateFlow<List<FavoriteEntity>> = bookDao.getAllFavorites()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // TTS state from helper
    val isPlayingAudio: StateFlow<Boolean> = ttsHelper.isPlaying
    val speechRate: StateFlow<Float> = ttsHelper.speechRate
    val currentAudioText = MutableStateFlow("كتاب الرزق")

    init {
        loadTasbeeh("istighfar")
    }

    fun setPage(page: Int) {
        if (page in 1..21) {
            _currentPage.value = page
        }
    }

    fun nextPage() {
        if (_currentPage.value < 21) {
            _currentPage.value += 1
        }
    }

    fun previousPage() {
        if (_currentPage.value > 1) {
            _currentPage.value -= 1
        }
    }

    fun setFontSize(size: Float) {
        _fontSize.value = size.coerceIn(14f, 32f)
    }

    fun increaseFontSize() {
        setFontSize(_fontSize.value + 2f)
    }

    fun decreaseFontSize() {
        setFontSize(_fontSize.value - 2f)
    }

    fun setReadingTheme(theme: AppReadingTheme) {
        _readingTheme.value = theme
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
        _searchResults.value = BookRepository.search(query)
    }

    fun clearSearch() {
        _searchQuery.value = ""
        _searchResults.value = emptyList()
    }

    // Bookmarks & Favorites
    fun toggleBookmark(pageNumber: Int, title: String, snippet: String) {
        viewModelScope.launch {
            val isBookmarked = bookmarks.value.any { it.pageNumber == pageNumber }
            if (isBookmarked) {
                bookDao.removeBookmark(pageNumber)
            } else {
                bookDao.addBookmark(
                    BookmarkEntity(
                        pageNumber = pageNumber,
                        pageTitle = title,
                        snippet = snippet
                    )
                )
            }
        }
    }

    fun isPageBookmarked(pageNumber: Int): Boolean {
        return bookmarks.value.any { it.pageNumber == pageNumber }
    }

    fun toggleVerseFavorite(verse: QuranVerse) {
        viewModelScope.launch {
            val id = "verse_${verse.id}"
            val isFav = favorites.value.any { it.id == id }
            if (isFav) {
                bookDao.removeFavorite(id)
            } else {
                bookDao.addFavorite(
                    FavoriteEntity(
                        id = id,
                        type = "VERSE",
                        text = verse.text,
                        reference = "${verse.surah} - ${verse.ayahNumber}",
                        pageNumber = verse.pageNumber
                    )
                )
            }
        }
    }

    fun isVerseFavorite(verseId: Int): Boolean {
        return favorites.value.any { it.id == "verse_$verseId" }
    }

    fun toggleHadithFavorite(hadith: HadithItem) {
        viewModelScope.launch {
            val id = "hadith_${hadith.id}"
            val isFav = favorites.value.any { it.id == id }
            if (isFav) {
                bookDao.removeFavorite(id)
            } else {
                bookDao.addFavorite(
                    FavoriteEntity(
                        id = id,
                        type = "HADITH",
                        text = hadith.text,
                        reference = "${hadith.source} - ${hadith.narrator}",
                        pageNumber = hadith.pageNumber
                    )
                )
            }
        }
    }

    fun isHadithFavorite(hadithId: Int): Boolean {
        return favorites.value.any { it.id == "hadith_$hadithId" }
    }

    // Tasbeeh
    fun selectDhikr(dhikrId: String, defaultTarget: Int = 100) {
        _activeDhikrId.value = dhikrId
        _tasbeehTarget.value = defaultTarget
        loadTasbeeh(dhikrId)
    }

    private fun loadTasbeeh(dhikrId: String) {
        viewModelScope.launch {
            val record = bookDao.getTasbeeh(dhikrId)
            record.collect { rec ->
                if (rec != null) {
                    _tasbeehCount.value = rec.currentCount
                    _tasbeehTarget.value = rec.targetCount
                } else {
                    _tasbeehCount.value = 0
                }
            }
        }
    }

    fun onTasbeehCountChange(newCount: Int) {
        _tasbeehCount.value = newCount
        viewModelScope.launch {
            bookDao.saveTasbeeh(
                TasbeehRecord(
                    dhikrId = _activeDhikrId.value,
                    dhikrText = getDhikrTextById(_activeDhikrId.value),
                    currentCount = newCount,
                    totalCount = newCount,
                    targetCount = _tasbeehTarget.value
                )
            )
        }
    }

    fun resetTasbeeh() {
        _tasbeehCount.value = 0
        viewModelScope.launch {
            bookDao.saveTasbeeh(
                TasbeehRecord(
                    dhikrId = _activeDhikrId.value,
                    dhikrText = getDhikrTextById(_activeDhikrId.value),
                    currentCount = 0,
                    totalCount = 0,
                    targetCount = _tasbeehTarget.value
                )
            )
        }
    }

    private fun getDhikrTextById(id: String): String {
        return when (id) {
            "istighfar" -> "أَسْتَغْفِرُ اللَّهَ الْعَظِيمَ وَأَتُوبُ إِلَيْهِ"
            "tawakkul" -> "حَسْبُنَا اللَّهُ وَنِعْمَ الْوَكِيلُ"
            "parents" -> "رَّبِّ اغْفِرْ لِي وَلِوَالِدَيَّ وَارْحَمْهُمَا كَمَا رَبَّيَانِي صَغِيرًا"
            "shukr" -> "الْحَمْدُ لِلَّهِ حَمْدًا كَثِيرًا طَيِّبًا مُبَارَكًا فِيهِ"
            else -> "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ سُبْحَانَ اللَّهِ الْعَظِيمِ"
        }
    }

    // Audio TTS Controls
    fun playAudio(text: String, title: String = "كتاب الرزق") {
        currentAudioText.value = title
        ttsHelper.speak(text)
    }

    fun readCurrentPage() {
        val page = BookRepository.pages.find { it.pageNumber == _currentPage.value } ?: return
        val fullText = buildString {
            append(page.title).append(". ")
            if (page.subtitle != null) append(page.subtitle).append(". ")
            page.blocks.forEach { block ->
                append(block.text).append(". ")
                if (block.explanation != null) append(block.explanation).append(". ")
            }
        }
        playAudio(fullText, "صفحة ${page.pageNumber}: ${page.title}")
    }

    fun stopAudio() {
        ttsHelper.stop()
    }

    fun setSpeechRate(rate: Float) {
        ttsHelper.setSpeechRate(rate)
    }

    override fun onCleared() {
        super.onCleared()
        ttsHelper.shutdown()
    }
}
