package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.graphics.Brush
import com.example.ui.theme.OxfordBlue
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Face
import androidx.compose.material.icons.outlined.SmartToy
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
import com.example.data.BookClubMessageEntity
import com.example.ui.BookViewModel
import com.example.ui.theme.Brass
import com.example.ui.theme.Burgundy

@Composable
fun CommunityScreen(viewModel: BookViewModel, modifier: Modifier = Modifier) {
    var activeTab by remember { mutableStateOf("clubs") } // clubs, society, librarian

    val messages by viewModel.clubMessages.collectAsState()
    val activeClubId by viewModel.selectedClubId.collectAsState()
    val membershipLevel by viewModel.atlasMembershipLevel.collectAsState()

    // AI states
    val aiResponse by viewModel.aiResponse.collectAsState()
    val aiLoading by viewModel.aiLoading.collectAsState()
    val aiQueryInput by viewModel.aiQueryInput.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("community_screen")
            .padding(16.dp)
    ) {
        // --- Page Header ---
        Text(
            text = "Literary Circle & Society",
            style = MaterialTheme.typography.displayMedium,
            fontFamily = FontFamily.Serif,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "Discuss with scholars, join the Atlas Society, or consult the AI Librarian.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(16.dp))

        // --- Custom Menu ---
        val tabs = listOf("clubs" to "BOOK CLUBS", "society" to "ATLAS SOCIETY", "librarian" to "AI LIBRARIAN")
        TabRow(
            selectedTabIndex = tabs.indexOfFirst { it.first == activeTab },
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            tabs.forEachIndexed { index, (id, title) ->
                Tab(
                    selected = activeTab == id,
                    onClick = { activeTab = id },
                    text = {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    }
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        when (activeTab) {
            "clubs" -> {
                // Book club discussion threads
                BookClubsSection(
                    activeClubId = activeClubId,
                    messages = messages,
                    onClubSelect = { viewModel.setClub(it) },
                    onPostMessage = { txt -> viewModel.postClubChat("Scholar Tom", txt) },
                    modifier = Modifier.weight(1f)
                )
            }
            "society" -> {
                // Atlas Society Membership & Gifting
                SocietyMembershipSection(
                    membershipLevel = membershipLevel,
                    onUpgrade = { viewModel.upgradeMembership() },
                    modifier = Modifier.weight(1f)
                )
            }
            "librarian" -> {
                // AI Librarian recommendation console
                AiLibrarianSection(
                    queryInput = aiQueryInput,
                    onQueryChange = { viewModel.updateAiQuery(it) },
                    aiResponse = aiResponse,
                    isLoading = aiLoading,
                    onSubmitQuery = { viewModel.askAiLibrarian() },
                    onSelectDefaultSuggestion = { sugg -> viewModel.askAiLibrarian(sugg) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun BookClubsSection(
    activeClubId: String,
    messages: List<BookClubMessageEntity>,
    onClubSelect: (String) -> Unit,
    onPostMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val clubs = listOf(
        "philosophy" to "Platonic Dialogues Circle",
        "classics" to "Classical World Studies",
        "tech" to "Future Technologies Society",
        "economics" to "Modern Wealth & Ethics forum"
    )

    var chatText by remember { mutableStateOf("") }

    Column(modifier = modifier.fillMaxSize()) {
        // Circle selection chip row
        Box(modifier = Modifier.fillMaxWidth().height(36.dp)) {
            androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(clubs) { (id, title) ->
                    val isSelected = activeClubId == id
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(
                                if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                            )
                            .clickable { onClubSelect(id) }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = title.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        // Message board area
        Box(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(6.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, Color.LightGray.copy(alpha = 0.3f), RoundedCornerShape(6.dp))
                .padding(12.dp)
        ) {
            if (messages.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No scholar conversation logs available. Start the panel!", color = Color.Gray, style = MaterialTheme.typography.bodyMedium)
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize(),
                    reverseLayout = false
                ) {
                    items(messages) { msg ->
                        Row(verticalAlignment = Alignment.Top, modifier = Modifier.fillMaxWidth()) {
                            // Avatar Placeholder
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Burgundy),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Outlined.Face, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = msg.senderName,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Scholar Member",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Brass,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = msg.messageContent,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        // Chat compose box
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = chatText,
                onValueChange = { chatText = it },
                modifier = Modifier
                    .weight(1f)
                    .testTag("club_chat_input"),
                placeholder = { Text("Share notes or discuss thesis within circle...") },
                singleLine = true,
                shape = RoundedCornerShape(8.dp)
            )
            IconButton(
                onClick = {
                    onPostMessage(chatText)
                    chatText = ""
                },
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.primary)
                    .size(48.dp)
                    .testTag("send_chat_button")
            ) {
                Icon(Icons.Default.Send, contentDescription = "Send", tint = Color.White)
            }
        }
    }
}

@Composable
fun SocietyMembershipSection(
    membershipLevel: String,
    onUpgrade: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Society Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(OxfordBlue, Burgundy)
                        )
                    )
                    .padding(24.dp)
            ) {
                Column {
                    Text(
                        text = "THE ATLAS SOCIETY",
                        style = MaterialTheme.typography.labelSmall,
                        color = Brass,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Scholars Guild Fellowship",
                        style = MaterialTheme.typography.displaySmall,
                        fontFamily = FontFamily.Serif,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Assemble within the ultimate high-fidelity digital literary fraternity. Elevate your learning through ancient preservation, physical book benefits, and custom-compiled annotations.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.LightGray
                    )
                }
            }
        }

        // Benefits Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 1.dp,
                        color = OxfordBlue.copy(alpha = 0.08f),
                        shape = RoundedCornerShape(28.dp)
                    ),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "SOCIETY COMPASS BENEFITS",
                        style = MaterialTheme.typography.labelSmall,
                        color = Brass,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    val benefits = listOf(
                        "30% discount on physical First Edition collectors hardbacks.",
                        "Invitations to private discussions & lectures in local branches.",
                        "Exclusive advanced reading copies of Oxford academic publications.",
                        "Unlimited consulting access to our AI scholarly Librarian."
                    )
                    
                    benefits.forEach { benefit ->
                        Row(
                            verticalAlignment = Alignment.Top,
                            modifier = Modifier.padding(vertical = 4.dp)
                        ) {
                            Icon(Icons.Default.Check, contentDescription = null, tint = Brass, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(text = benefit, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }
        }

        // Upgrade / Status Action Box
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 1.dp,
                        color = OxfordBlue.copy(alpha = 0.08f),
                        shape = RoundedCornerShape(28.dp)
                    ),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(0.7f)) {
                        Text(
                            text = "CURRENT MEMBERSHIP",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = membershipLevel,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    if (!membershipLevel.contains("Scholar")) {
                        Button(
                            onClick = onUpgrade,
                            colors = ButtonDefaults.buttonColors(containerColor = Burgundy),
                            modifier = Modifier.testTag("upgrade_society_button")
                        ) {
                            Text("JOIN SOCIETY", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Icon(
                            imageVector = Icons.Outlined.AccountBalance,
                            contentDescription = "Active society badge",
                            tint = Brass,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
            }
        }
        
        // Gifting Platform Options
        item {
            Text(
                text = "GIFTING & SACREMENTS",
                style = MaterialTheme.typography.labelMedium,
                color = Brass,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Icon(Icons.Default.CardGiftcard, contentDescription = null, tint = Burgundy)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Gift Card Registry", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("Send academic credits to colleagues.", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                    }
                }
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Icon(Icons.Default.Stars, contentDescription = null, tint = Brass)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Fellowship Tier", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("Provide lifetime library library code.", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                    }
                }
            }
        }
    }
}

@Composable
fun AiLibrarianSection(
    queryInput: String,
    onQueryChange: (String) -> Unit,
    aiResponse: String?,
    isLoading: Boolean,
    onSubmitQuery: () -> Unit,
    onSelectDefaultSuggestion: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val suggestions = listOf(
        "You enjoyed Churchill biographies. Consider books on British political history.",
        "Based on my general interests, recommend classic volumes of philosophy.",
        "A list of upcoming 2026 science and future technology masterpieces."
    )

    Column(modifier = modifier.fillMaxSize()) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.SmartToy,
                    contentDescription = "Librarian robot",
                    tint = Brass,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "THE SCRIPTORIUM CONSULTANT",
                        style = MaterialTheme.typography.labelSmall,
                        color = Brass,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "Interrogate our automated scholar about lineages of ideas, theme recommendations, and historic treaties.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Large Output console
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(6.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, Color.LightGray.copy(alpha = 0.3f), RoundedCornerShape(6.dp))
                .padding(12.dp)
        ) {
            if (aiResponse == null && !isLoading) {
                // Welcome / Preset suggestion board
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.MenuBook,
                        contentDescription = "Search manual",
                        tint = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(40.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Consultation Desk Open",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Text(
                        text = "Select an academic prompt query below:",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.Gray,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    
                    suggestions.forEach { sugg ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clickable { onSelectDefaultSuggestion(sugg) },
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            elevation = CardDefaults.cardElevation(1.dp)
                        ) {
                            Text(
                                text = "“$sugg”",
                                style = MaterialTheme.typography.bodySmall,
                                fontStyle = FontStyle.Italic,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            } else if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Librarian scouring the Scriptorium vaults...",
                            style = MaterialTheme.typography.labelSmall,
                            color = Brass,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            } else {
                // Render custom prompt response with scroll support
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    item {
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(bottom = 12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(Brass)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "SCHOLARLY RESPONSE VERBATIM",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Brass
                                )
                            }
                            Text(
                                text = aiResponse ?: "",
                                style = MaterialTheme.typography.bodyMedium,
                                fontFamily = FontFamily.Serif,
                                lineHeight = 20.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        // Conversation input box
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = queryInput,
                onValueChange = onQueryChange,
                modifier = Modifier
                    .weight(1f)
                    .testTag("ai_librarian_input"),
                placeholder = { Text("Search academic catalog connections...") },
                singleLine = true,
                shape = RoundedCornerShape(8.dp)
            )
            IconButton(
                onClick = onSubmitQuery,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.primary)
                    .size(48.dp)
                    .testTag("submit_ai_button")
            ) {
                Icon(Icons.Default.Send, contentDescription = "Submit Query", tint = Color.White)
            }
        }
    }
}
