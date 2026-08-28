package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BookRepository
import com.example.ui.components.FloatingAudioPlayerBar
import com.example.ui.components.QuranVerseCard
import com.example.viewmodel.BookViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VersesExplorerScreen(
    viewModel: BookViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToPage: (Int) -> Unit,
    onOpenSearch: () -> Unit,
    modifier: Modifier = Modifier
) {
    val fontSize by viewModel.fontSize.collectAsState()
    val isPlayingAudio by viewModel.isPlayingAudio.collectAsState()
    val speechRate by viewModel.speechRate.collectAsState()
    val currentAudioText by viewModel.currentAudioText.collectAsState()
    val favorites by viewModel.favorites.collectAsState()

    val categories = listOf("الكل", "تكفل الأرزاق", "أسباب الرزق", "أشكال الرزق", "الحث على العمل", "قصص الأنبياء")
    var selectedCategory by remember { mutableStateOf("الكل") }

    val filteredVerses = remember(selectedCategory) {
        if (selectedCategory == "الكل") {
            BookRepository.quranVerses
        } else {
            BookRepository.quranVerses.filter { it.topic.contains(selectedCategory) }
        }
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag("verses_explorer_screen"),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "آيات الرزق في القرآن الكريم",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${filteredVerses.size} آية قرآنية كريمة",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "العودة"
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onOpenSearch) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "بحث"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(top = 12.dp, bottom = 90.dp)
            ) {
                // Category Filter Chips
                item {
                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(categories) { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat },
                                label = { Text(cat, fontWeight = FontWeight.SemiBold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                        }
                    }
                }

                // Verses List
                items(filteredVerses, key = { it.id }) { verse ->
                    val isFav = favorites.any { it.id == "verse_${verse.id}" }

                    QuranVerseCard(
                        verse = verse,
                        fontSize = (fontSize + 1f).sp,
                        isFavorite = isFav,
                        onPlayAudio = { text -> viewModel.playAudio(text, "${verse.surah} - ${verse.ayahNumber}") },
                        onStopAudio = { viewModel.stopAudio() },
                        onToggleFavorite = { viewModel.toggleVerseFavorite(it) },
                        onNavigateToPage = onNavigateToPage
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                }
            }

            // Audio Player Bar
            FloatingAudioPlayerBar(
                isPlaying = isPlayingAudio,
                onStop = { viewModel.stopAudio() },
                speechRate = speechRate,
                onSpeechRateChange = { viewModel.setSpeechRate(it) },
                currentTitle = currentAudioText,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }
    }
}
