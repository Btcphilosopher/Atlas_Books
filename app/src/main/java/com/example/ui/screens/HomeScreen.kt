package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BookEntity
import com.example.ui.BookViewModel
import com.example.ui.theme.Brass
import com.example.ui.theme.Burgundy
import com.example.ui.theme.OxfordBlue
import com.example.ui.theme.Cream
import com.example.ui.theme.MutedInk
import com.example.ui.theme.ReadableText

@Composable
fun HomeScreen(viewModel: BookViewModel, modifier: Modifier = Modifier) {
    val books by viewModel.books.collectAsState()
    val articles by viewModel.articles.collectAsState()
    val events by viewModel.events.collectAsState()
    val membership by viewModel.atlasMembershipLevel.collectAsState()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("home_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // --- Header Editorial Style ---
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Atlas Books",
                                style = MaterialTheme.typography.displayMedium,
                                fontFamily = FontFamily.Serif,
                                color = OxfordBlue,
                                fontWeight = FontWeight.Bold,
                                fontStyle = FontStyle.Italic
                            )
                            
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Burgundy)
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = membership.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.sp
                                )
                            }
                        }
                        Text(
                            text = "THE LITERARY INSTITUTION",
                            style = MaterialTheme.typography.labelSmall,
                            color = OxfordBlue.copy(alpha = 0.7f),
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(androidx.compose.foundation.shape.CircleShape)
                            .background(Color.White)
                            .border(1.dp, Brass.copy(alpha = 0.3f), androidx.compose.foundation.shape.CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "◈",
                            style = MaterialTheme.typography.titleMedium,
                            color = Brass,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(
                    thickness = 1.dp,
                    color = OxfordBlue.copy(alpha = 0.1f)
                )
            }
        }

        // --- Featured Hero Card (Large Bento Box) ---
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(Burgundy)
                    .padding(24.dp)
            ) {
                // Background decoration ornament "❦"
                Text(
                    text = "❦",
                    style = MaterialTheme.typography.displayLarge.copy(fontSize = 72.sp),
                    fontFamily = FontFamily.Serif,
                    color = Color.White.copy(alpha = 0.15f),
                    modifier = Modifier.align(Alignment.TopEnd)
                )

                Column(modifier = Modifier.fillMaxWidth(0.85f)) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Brass)
                            .padding(horizontal = 10.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "EDITOR'S CHOICE",
                            style = MaterialTheme.typography.labelSmall,
                            color = Cream,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "The Shadow of the Archive",
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 22.sp),
                        fontFamily = FontFamily.Serif,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "A journey through the lost manuscripts of the British Library & Daily Literary Inspiration. Complete with rich, timeless essays.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.8f),
                        lineHeight = 20.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "— ATLAS SOCIETY ARCHIVIST",
                        style = MaterialTheme.typography.labelSmall,
                        color = Brass,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // --- Curated Collections / Discovery Engine Bento Box ---
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(Color.White)
                    .border(
                        width = 1.dp,
                        color = OxfordBlue.copy(alpha = 0.08f),
                        shape = RoundedCornerShape(28.dp)
                    )
                    .padding(20.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "The Literary Hall",
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            fontStyle = FontStyle.Italic,
                            color = OxfordBlue
                        )
                        Text(
                            text = "BROWSE ALL",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Brass,
                            modifier = Modifier.clickable { viewModel.navigateTo("bookstore") }
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))

                    val curations = listOf(
                        "Philosophy Essentials" to Icons.Default.MenuBook,
                        "History Civilisation" to Icons.Default.AccountBalance,
                        "Future Tech" to Icons.Default.Cloud,
                        "Modern Economics" to Icons.Default.TrendingUp,
                        "Classical World" to Icons.Default.Architecture,
                        "Great Railways" to Icons.Default.Train
                    )

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(curations.size) { index ->
                            val curation = curations[index]
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(24.dp))
                                    .background(Cream)
                                    .border(
                                        width = 1.dp,
                                        color = OxfordBlue.copy(alpha = 0.08f),
                                        shape = RoundedCornerShape(24.dp)
                                    )
                                    .clickable { viewModel.navigateTo("bookstore") }
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = curation.second,
                                    contentDescription = curation.first,
                                    tint = OxfordBlue,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = curation.first,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = OxfordBlue
                                )
                            }
                        }
                    }
                }
            }
        }

        // --- Editor's Picks (Stunning Custom Covers Slider) ---
        item {
            Column {
                Text(
                    text = "Preserved Releases",
                    style = MaterialTheme.typography.headlineLarge,
                    color = OxfordBlue
                )
                Text(
                    text = "Classic hardbacks & literary prize nominees",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedInk
                )
                Spacer(modifier = Modifier.height(12.dp))

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(books.take(5).size) { index ->
                        val book = books[index]
                        BookShelfCard(book = book, onClick = { viewModel.selectBook(book.id) })
                    }
                }
            }
        }

        // --- Literary Journal Editorial Preview (Bento Card) ---
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(Color.White)
                    .border(
                        width = 1.dp,
                        color = OxfordBlue.copy(alpha = 0.08f),
                        shape = RoundedCornerShape(28.dp)
                    )
                    .padding(20.dp)
            ) {
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.RateReview,
                            contentDescription = "Journal",
                            tint = Burgundy,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "THE QUARTERLY REVIEW",
                            style = MaterialTheme.typography.labelMedium,
                            color = Burgundy,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    val featuredArticle = articles.firstOrNull()
                    if (featuredArticle != null) {
                        Text(
                            text = featuredArticle.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            color = OxfordBlue
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = featuredArticle.summary,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedInk,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Read Essay",
                            style = MaterialTheme.typography.labelLarge,
                            color = OxfordBlue,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clickable { viewModel.selectArticle(featuredArticle.id) }
                        )
                    }
                }
            }
        }

        // --- Upcoming Literary Talks & Lectures (Bento Cards Group) ---
        item {
            Column {
                Text(
                    text = "Gatherings & Lectures",
                    style = MaterialTheme.typography.headlineLarge,
                    color = OxfordBlue
                )
                Spacer(modifier = Modifier.height(12.dp))

                events.take(2).forEach { event ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .clip(RoundedCornerShape(28.dp))
                            .background(Color.White)
                            .border(
                                width = 1.dp,
                                color = OxfordBlue.copy(alpha = 0.08f),
                                shape = RoundedCornerShape(28.dp)
                            )
                            .padding(20.dp)
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Burgundy.copy(alpha = 0.08f))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = event.eventType.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Burgundy,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = event.date,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MutedInk
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = event.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontFamily = FontFamily.Serif,
                                color = OxfordBlue,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Hosted by ${event.authorName} • Location: ${event.location}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedInk
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(
                                    onClick = { viewModel.navigateTo("journal") },
                                    modifier = Modifier.testTag("reserve_home_button")
                                ) {
                                    Text(
                                        text = if (event.isReserved) "RESERVED 🏛️" else "RESERVE SEAT",
                                        fontWeight = FontWeight.Bold,
                                        color = if (event.isReserved) Brass else OxfordBlue
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BookShelfCard(book: BookEntity, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .width(140.dp)
            .clickable(onClick = onClick)
            .testTag("shelf_card_${book.id}"),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Column {
            // Simulated elegant leather/fabric book spine card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = when (book.genre) {
                                "Philosophy Essentials" -> listOf(Burgundy, OxfordBlue)
                                "History of Civilisation" -> listOf(OxfordBlue, Color.Black)
                                "Future Technology" -> listOf(Color(0xFF0F2C59), Color(0xFF1E242C))
                                "Modern Economics" -> listOf(Burgundy, Color(0xFF451920))
                                else -> listOf(OxfordBlue, Color(0xFF03001C))
                            }
                        )
                    )
                    .padding(12.dp)
            ) {
                // Diagonal stripes for library binding feel
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(2.dp)
                        .background(Color.White.copy(alpha = 0.02f))
                )
                
                // Spine text/details
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = book.genre.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = Brass,
                            fontWeight = FontWeight.Bold,
                            fontSize = 8.sp,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = book.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = FontFamily.Serif,
                            color = Color.White,
                            lineHeight = 18.sp,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Text(
                        text = book.author,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = book.title,
                style = MaterialTheme.typography.titleSmall,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = book.author,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
