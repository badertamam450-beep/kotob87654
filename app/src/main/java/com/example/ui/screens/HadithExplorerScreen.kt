package com.example.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BookRepository
import com.example.ui.components.FloatingAudioPlayerBar
import com.example.ui.components.HadithCard
import com.example.viewmodel.BookViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HadithExplorerScreen(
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

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag("hadith_explorer_screen"),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "أحاديث الرزق والعمل الشريفة",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "من السنة النبوية المطهرة",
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
                items(BookRepository.hadiths, key = { it.id }) { hadith ->
                    val isFav = favorites.any { it.id == "hadith_${hadith.id}" }

                    HadithCard(
                        hadith = hadith,
                        fontSize = fontSize.sp,
                        isFavorite = isFav,
                        onPlayAudio = { text -> viewModel.playAudio(text, "حديث شريف - ${hadith.source}") },
                        onStopAudio = { viewModel.stopAudio() },
                        onToggleFavorite = { viewModel.toggleHadithFavorite(it) },
                        onNavigateToPage = onNavigateToPage
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                }
            }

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
