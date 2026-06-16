package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.BookViewModel
import com.example.ui.theme.Brass
import com.example.ui.theme.Burgundy

@Composable
fun EbookReaderScreen(viewModel: BookViewModel, modifier: Modifier = Modifier) {
    val book by viewModel.currentReaderBook.collectAsState()
    val fontSize by viewModel.readerFontSize.collectAsState()
    val themeColor by viewModel.readerTheme.collectAsState()

    var noteText by remember { mutableStateOf("") }
    var annotationHighlight by remember { mutableStateOf("") }
    var isAddingNote by remember { mutableStateOf(false) }

    if (book == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No active reading license loaded")
        }
        return
    }

    val activeBook = book!!

    val backgroundColor = when (themeColor) {
        "sepia" -> Color(0xFFF4ECD8)
        "dark" -> Color(0xFF1C1917)
        else -> Color(0xFFFCF6EB) // standard Cream
    }

    val textColor = when (themeColor) {
        "dark" -> Color(0xFFE7E5E4)
        else -> Color(0xFF1C1917)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundColor)
            .testTag("ebook_reader_screen")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // --- Top Controls Bar ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
                    .background(backgroundColor),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = { viewModel.navigateTo("library") },
                    modifier = Modifier.testTag("back_button_reader")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Close Reader", tint = textColor)
                }

                // Title info
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                    Text(
                        text = activeBook.title.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = Brass,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                    Text(
                        text = "Aurelian Library digital edition",
                        style = MaterialTheme.typography.labelSmall,
                        color = textColor.copy(alpha = 0.6f),
                        fontSize = 8.sp
                    )
                }

                // Controls: Fonth scaling, themes, notes trigger
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { viewModel.setReaderFontSize(fontSize - 2) }) {
                        Text("A-", color = textColor, fontWeight = FontWeight.Bold)
                    }
                    IconButton(onClick = { viewModel.setReaderFontSize(fontSize + 2) }) {
                        Text("A+", color = textColor, fontWeight = FontWeight.Bold)
                    }
                    IconButton(onClick = { isAddingNote = !isAddingNote }) {
                        Icon(Icons.Default.BorderColor, contentDescription = "Highlight note", tint = textColor)
                    }
                }
            }

            // --- Theme Selectors Panel ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val themes = listOf("cream" to "Cream", "sepia" to "Sepia", "dark" to "Ink Dark")
                themes.forEach { (key, label) ->
                    val isSel = themeColor == key
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(4.dp))
                            .background(
                                if (isSel) textColor.copy(alpha = 0.15f) else Color.Transparent
                            )
                            .border(
                                width = 1.dp,
                                color = textColor.copy(alpha = 0.3f),
                                shape = RoundedCornerShape(4.dp)
                            )
                            .clickable { viewModel.setReaderTheme(key) }
                            .padding(vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            color = textColor,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            HorizontalDivider(color = textColor.copy(alpha = 0.1f))

            // --- Note input panel (if active) ---
            AnimatedVisibility(visible = isAddingNote) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    colors = CardDefaults.cardColors(containerColor = if (themeColor == "dark") Color(0xFF292524) else Color.White),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "HIGHLIGHT PRESERVED CHANNELS",
                            style = MaterialTheme.typography.labelSmall,
                            color = Brass,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = annotationHighlight,
                            onValueChange = { annotationHighlight = it },
                            placeholder = { Text("Verbatim quotation to highlight (e.g. Discard your books)...") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("highlight_quote_input"),
                            shape = RoundedCornerShape(6.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = noteText,
                            onValueChange = { noteText = it },
                            placeholder = { Text("Your reflection annotation text...") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("annotation_reflection_input"),
                            shape = RoundedCornerShape(6.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(onClick = { isAddingNote = false }) {
                                Text("CANCEL", color = Color.Gray)
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Button(
                                onClick = {
                                    if (noteText.isNotBlank()) {
                                        viewModel.saveReaderNote(
                                            chapterTitle = "Book II, Chapter 1",
                                            noteContent = noteText,
                                            highlight = if (annotationHighlight.isNotBlank()) annotationHighlight else null
                                        )
                                        noteText = ""
                                        annotationHighlight = ""
                                        isAddingNote = false
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Burgundy),
                                modifier = Modifier.testTag("save_note_reader")
                            ) {
                                Text("SAVE TO LIBRARY")
                            }
                        }
                    }
                }
            }

            // --- Scrollable Book Pages content ---
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp)
            ) {
                item {
                    Text(
                        text = "CHAPTER SAMPLE",
                        style = MaterialTheme.typography.labelSmall,
                        color = Brass,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = activeBook.title,
                        style = MaterialTheme.typography.displayMedium,
                        fontFamily = FontFamily.Serif,
                        color = textColor
                    )
                    Text(
                        text = "Written by ${activeBook.author}",
                        style = MaterialTheme.typography.bodySmall,
                        color = textColor.copy(alpha = 0.7f)
                    )
                    Spacer(modifier = Modifier.height(24.dp))

                    // Dynamic text styled with chosen font size
                    Text(
                        text = "Whatever this is that I am, it is a little flesh and breath, and the ruling part.\n\n" +
                               "Discard your books; no longer distract yourself; it is not allowed. But as if you were now dying, despise the flesh; it is naught but pooling blood and small bones and a network of nerves, veins, and arteries.\n\n" +
                               "Do not wander any longer, for you are not likely to read your own memoirs, or the stories of the ancient Romans and Greeks, or the passages from books that you were laying up for your old age.\n\n" +
                               "Haste then to the end, and dismiss vain hopes, and come to your own aid, if you care at all for yourself.",
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = fontSize.sp,
                            lineHeight = (fontSize * 1.5).sp,
                            fontFamily = FontFamily.Serif
                        ),
                        color = textColor
                    )
                    Spacer(modifier = Modifier.height(30.dp))
                }
            }
        }
    }
}
