package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.BookViewModel
import com.example.ui.theme.Brass
import com.example.ui.theme.Burgundy

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MainAppContainer(viewModel: BookViewModel) {
    val activeScreen by viewModel.activeScreen.collectAsState()

    // Immersive Reading mode: Hide bottom bars if reading book or playing narration
    val isImmersive = activeScreen == "reader" || activeScreen == "player"

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (!isImmersive) {
                NavigationBar(
                    modifier = Modifier
                        .testTag("app_navigation_bar")
                        .windowInsetsPadding(WindowInsets.navigationBars),
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.primary
                ) {
                    val items = listOf(
                        Triple("home", "Home", Icons.Default.Home),
                        Triple("bookstore", "Bookstore", Icons.Default.Storefront),
                        Triple("library", "Library", Icons.Default.LibraryBooks),
                        Triple("journal", "Editorial", Icons.Default.FilterFrames),
                        Triple("community", "Clubs & AI", Icons.Default.Groups)
                    )

                    items.forEach { (id, label, icon) ->
                        // Determine if item is active (home screen mappings)
                        val isSelected = when (id) {
                            "home" -> activeScreen == "home"
                            "bookstore" -> activeScreen == "bookstore" || activeScreen == "book_detail"
                            "library" -> activeScreen == "library"
                            "journal" -> activeScreen == "journal" || activeScreen == "article_detail"
                            "community" -> activeScreen == "community"
                            else -> false
                        }

                        NavigationBarItem(
                            selected = isSelected,
                            onClick = { viewModel.navigateTo(id) },
                            icon = { Icon(icon, contentDescription = label) },
                            label = {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp
                                )
                            },
                            alwaysShowLabel = true,
                            modifier = Modifier.testTag("nav_item_$id")
                        )
                    }
                }
            }
        },
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        // Animated fade transitions between scholarly screen modules
        AnimatedContent(
            targetState = activeScreen,
            modifier = Modifier.padding(innerPadding),
            transitionSpec = {
                fadeIn() togetherWith fadeOut()
            },
            label = "screen_navigation_anim"
        ) { screenState ->
            when (screenState) {
                "home" -> HomeScreen(viewModel)
                "bookstore" -> BookstoreScreen(viewModel)
                "book_detail" -> BookDetailScreen(viewModel)
                "library" -> MyLibraryScreen(viewModel)
                "reader" -> EbookReaderScreen(viewModel)
                "player" -> AudioPlayerScreen(viewModel)
                "journal" -> JournalScreen(viewModel)
                "article_detail" -> ArticleDetailView(viewModel)
                "community" -> CommunityScreen(viewModel)
                else -> HomeScreen(viewModel)
            }
        }
    }
}

@Composable
fun ArticleDetailView(viewModel: BookViewModel) {
    val article by viewModel.selectedArticle.collectAsState()

    if (article == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No essay loaded")
        }
        return
    }

    val art = article!!

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("article_detail_view")
            .padding(16.dp)
    ) {
        // Back Header
        IconButton(
            onClick = { viewModel.navigateTo("journal") },
            modifier = Modifier.testTag("back_button_article")
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "THE QUARTERLY LITERARY JOURNAL",
                        style = MaterialTheme.typography.labelSmall,
                        color = Burgundy,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = art.title,
                        style = MaterialTheme.typography.displayMedium,
                        fontFamily = FontFamily.Serif,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "BY ${art.authorName.uppercase()}",
                            style = MaterialTheme.typography.labelMedium,
                            color = Brass,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = art.publishedDate,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant, thickness = 2.dp)
            }

            item {
                // Large styled body transcript text (elegant scholarly editorial layouts)
                Text(
                    text = art.fullContent,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = 17.sp,
                        lineHeight = 26.sp,
                        fontFamily = FontFamily.Serif
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            item {
                Spacer(modifier = Modifier.height(20.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "AUTHOR DISCOURSE PROTOCAL",
                            style = MaterialTheme.typography.labelSmall,
                            color = Brass,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Atlas Society members receive advanced transcripts and live Q&A participation tokens directly within chapters.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}
