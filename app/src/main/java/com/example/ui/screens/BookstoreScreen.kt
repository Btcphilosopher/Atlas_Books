package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BookEntity
import com.example.ui.BookViewModel
import com.example.ui.theme.Brass
import com.example.ui.theme.Burgundy
import com.example.ui.theme.OxfordBlue

@Composable
fun BookstoreScreen(viewModel: BookViewModel, modifier: Modifier = Modifier) {
    val books by viewModel.books.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedGenre by remember { mutableStateOf("All") }
    var selectedFormatFilter by remember { mutableStateOf("All") } // All, PHYSICAL, EBOOK, AUDIOBOOK

    val genres = listOf("All", "Philosophy Essentials", "History of Civilisation", "Future Technology", "Modern Economics", "The Classical World", "Great Railways")
    val formats = listOf("All" to "All", "Physical" to "PHYSICAL", "E-Book" to "EBOOK", "Audio" to "AUDIOBOOK")

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("bookstore_screen")
            .padding(16.dp)
    ) {
        // --- Page Header ---
        Text(
            text = "Digital Library Scriptorium",
            style = MaterialTheme.typography.displayMedium,
            fontFamily = FontFamily.Serif,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "Browse physical editions, elegant e-books, and narrations.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(16.dp))

        // --- Search bar ---
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("search_books_input"),
            placeholder = { Text("Search title, author, or keywords...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Default.Clear, contentDescription = "Clear")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(8.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline
            )
        )
        Spacer(modifier = Modifier.height(12.dp))

        // --- Filter Tabs: Genres (Scrollable Row) ---
        Text(
            text = "GENRES",
            style = MaterialTheme.typography.labelSmall,
            color = Brass,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )
        Spacer(modifier = Modifier.height(6.dp))
        Box(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // We'll show top genres filterable
                // Scrollable helper inside Box
                Box(modifier = Modifier.fillMaxWidth().height(38.dp)) {
                    androidx.compose.foundation.lazy.LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(genres.size) { index ->
                            val gName = genres[index]
                            val isSelected = selectedGenre == gName
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedGenre = gName },
                                label = { Text(gName) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = Color.White,
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(10.dp))

        // --- Filter Tabs: Formats ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            formats.forEach { (label, value) ->
                val isSelected = selectedFormatFilter == value
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(6.dp))
                        .background(
                            if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceVariant
                        )
                        .clickable { selectedFormatFilter = value }
                        .padding(vertical = 6.dp, horizontal = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        // --- Filter logic ---
        val filteredBooks = books.filter { book ->
            val matchQuery = book.title.contains(searchQuery, ignoreCase = true) || 
                             book.author.contains(searchQuery, ignoreCase = true) ||
                             book.genre.contains(searchQuery, ignoreCase = true)
            val matchGenre = selectedGenre == "All" || book.genre == selectedGenre
            val matchFormat = selectedFormatFilter == "All" || book.format == selectedFormatFilter
            matchQuery && matchGenre && matchFormat
        }

        if (filteredBooks.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.MenuBook,
                        contentDescription = "Empty",
                        tint = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(50.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "No scholarly works found matching criteria.",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            // --- Book Grid ---
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(filteredBooks) { book ->
                    GridBookCard(book = book, onClick = { viewModel.selectBook(book.id) })
                }
            }
        }
    }
}

@Composable
fun GridBookCard(book: BookEntity, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .border(
                width = 1.dp,
                color = OxfordBlue.copy(alpha = 0.08f),
                shape = RoundedCornerShape(24.dp)
            )
            .testTag("book_card_${book.id}"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column {
            // Book Cover
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = when (book.genre) {
                                "Philosophy Essentials" -> listOf(Burgundy, OxfordBlue)
                                "History of Civilisation" -> listOf(OxfordBlue, Color.Black)
                                "Future Technology" -> listOf(Color(0xFF0F2C59), Color(0xFF1E242C))
                                "Modern Economics" -> listOf(Burgundy, Color(0xFF4D0E17))
                                else -> listOf(OxfordBlue, Color(0xFF07111E))
                            }
                        )
                    )
                    .padding(12.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                // Spine lines on left
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(4.dp)
                        .background(Color.White.copy(alpha = 0.15f))
                )
                
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 12.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = book.genre.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = Brass,
                            fontWeight = FontWeight.Bold,
                            fontSize = 7.sp,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = book.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontFamily = FontFamily.Serif,
                            color = Color.White,
                            lineHeight = 15.sp,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = book.author,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 9.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Info Details
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = book.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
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
                Spacer(modifier = Modifier.height(6.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Rating
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Rating",
                            tint = Brass,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = book.rating.toString(),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    // Price Tag
                    Text(
                        text = "£${"%.2f".format(book.price)}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))
                // Format indicator icon
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val formatIcon = when (book.format) {
                        "EBOOK" -> Icons.Default.MenuBook
                        "AUDIOBOOK" -> Icons.Default.Headphones
                        else -> Icons.Default.BookmarkBorder
                    }
                    val formatLabel = when (book.format) {
                        "EBOOK" -> "E-Book"
                        "AUDIOBOOK" -> "Audio Edition"
                        else -> "Physical Edition"
                    }
                    Icon(
                        imageVector = formatIcon,
                        contentDescription = formatLabel,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = formatLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 10.sp
                    )
                }
            }
        }
    }
}
