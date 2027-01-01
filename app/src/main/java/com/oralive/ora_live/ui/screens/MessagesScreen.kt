package com.oralive.ora_live.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.oralive.ora_live.data.ChatThread
import com.oralive.ora_live.data.ProfileStoreData
import com.oralive.ora_live.data.appStr
import com.oralive.ora_live.ui.components.AuraBackground
import com.oralive.ora_live.ui.components.AuraBottomNavBar
import com.oralive.ora_live.ui.components.AuraGradientButton
import com.oralive.ora_live.ui.components.BottomNavTab
import com.oralive.ora_live.ui.components.GradientRingAvatar
import com.oralive.ora_live.ui.theme.AuraGradientColors
import com.oralive.ora_live.ui.theme.AuraPink
import com.oralive.ora_live.ui.theme.AuraPrimaryBrush
import com.oralive.ora_live.ui.theme.AuraPurple
import com.oralive.ora_live.ui.theme.AuraTheme
import com.oralive.ora_live.ui.components.VerifiedBadge
import androidx.compose.foundation.basicMarquee

data class FollowedLiveContact(
    val userId: String,
    val name: String,
    val avatarUrl: String = "",
    val avatarIndex: Int = 0,
    val roomId: String = "",
    val isOnline: Boolean = true
)

@Composable
fun MessagesScreen(
    threads: List<ChatThread>,
    listState: LazyListState,
    unreadMessagesCount: Int,
    followedLiveContacts: List<FollowedLiveContact> = emptyList(),
    onFollowedContactClick: (FollowedLiveContact) -> Unit = {},
    onChatClick: (ChatThread) -> Unit,
    onDeleteChat: (String) -> Unit,
    onHomeClick: () -> Unit,
    onDiscoverClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    val colors = AuraTheme.colors
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var threadPendingDelete by remember { mutableStateOf<ChatThread?>(null) }

    val query = searchQuery.trim().lowercase()
    val filteredThreads = remember(threads, query) {
        if (query.isEmpty()) {
            threads
        } else {
            threads.filter { thread ->
                thread.userName.lowercase().contains(query) ||
                    thread.uid.lowercase().contains(query) ||
                    thread.messages.lastOrNull()?.text?.lowercase()?.contains(query) == true
            }
        }
    }

    Scaffold(
        containerColor = Color.Transparent,
        bottomBar = {
            AuraBottomNavBar(
                selectedTab = BottomNavTab.MESSAGES,
                unreadMessagesCount = unreadMessagesCount,
                onHomeClick = onHomeClick,
                onDiscoverClick = onDiscoverClick,
                onMessagesClick = {},
                onProfileClick = onProfileClick
            )
        }
    ) { innerPadding ->
        AuraBackground {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(bottom = innerPadding.calculateBottomPadding())
            ) {
                // Header + Search Bar
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = appStr("Messages", "संदेश"),
                            style = MaterialTheme.typography.headlineMedium.merge(
                                TextStyle(brush = Brush.horizontalGradient(AuraGradientColors))
                            )
                        )
                        if (threads.isNotEmpty()) {
                            Text(
                                text = appStr("Long press to delete", "हटाने के लिए दबाए रखें"),
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.textMuted
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = {
                            Text(
                                text = appStr("Search chats or friends", "चैट या दोस्त खोजें"),
                                color = colors.textMuted
                            )
                        },
                        leadingIcon = {
                            com.oralive.ora_live.ui.components.DynamicAppIcon(
                                slot = com.oralive.ora_live.data.AppIconSlot.MESSAGES_SEARCH,
                                fallbackIcon = Icons.Rounded.Search,
                                contentDescription = null,
                                tint = colors.accentPink,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Clear Search",
                                        tint = colors.textSecondary
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = colors.inputBackground,
                            unfocusedContainerColor = colors.inputBackground,
                            focusedBorderColor = colors.accentPink,
                            unfocusedBorderColor = colors.cardBorder,
                            focusedTextColor = colors.textPrimary,
                            unfocusedTextColor = colors.textPrimary,
                            cursorColor = colors.accentOrange
                        )
                    )
                }

                if (followedLiveContacts.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = appStr("Following", "फॉलोइंग"),
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.textPrimary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(followedLiveContacts, key = { it.userId }) { contact ->
                            FollowedLiveContactItem(
                                contact = contact,
                                onClick = { onFollowedContactClick(contact) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                if (threads.isEmpty()) {
                    // Clean empty space when no real chats exist
                    Spacer(modifier = Modifier.fillMaxSize())
                } else if (filteredThreads.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = appStr("No chats found", "कोई चैट नहीं मिली"),
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.textSecondary
                        )
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 4.dp,
                            bottom = 24.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(filteredThreads, key = { it.userId }) { thread ->
                            ChatThreadCard(
                                thread = thread,
                                onClick = { onChatClick(thread) },
                                onLongClick = { threadPendingDelete = thread }
                            )
                        }
                    }
                }
            }
        }
    }

    val pending = threadPendingDelete
    if (pending != null) {
        AlertDialog(
            onDismissRequest = { threadPendingDelete = null },
            containerColor = colors.surface,
            titleContentColor = colors.textPrimary,
            textContentColor = colors.textSecondary,
            icon = {
                com.oralive.ora_live.ui.components.DynamicAppIcon(
                    slot = com.oralive.ora_live.data.AppIconSlot.MESSAGES_DELETE,
                    fallbackIcon = Icons.Rounded.DeleteOutline,
                    contentDescription = null,
                    tint = colors.error,
                    modifier = Modifier.size(24.dp)
                )
            },
            title = {
                Text(
                    text = appStr("Delete Chat", "चैट हटाएं"),
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    appStr(
                        "Are you sure you want to delete your chat with ${pending.userName}?",
                        "क्या आप ${pending.userName} के साथ चैट हटाना चाहते हैं?"
                    )
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteChat(pending.userId)
                        threadPendingDelete = null
                    }
                ) {
                    Text(
                        text = appStr("Delete", "हटाएं"),
                        color = colors.error,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { threadPendingDelete = null }) {
                    Text(
                        text = appStr("Cancel", "रद्द करें"),
                        color = colors.textSecondary
                    )
                }
            }
        )
    }
}

@Composable
private fun FollowedLiveContactItem(
    contact: FollowedLiveContact,
    onClick: () -> Unit
) {
    val colors = AuraTheme.colors
    val transition = rememberInfiniteTransition(label = "followedMusic")
    val bar1 by transition.animateFloat(
        initialValue = 4f, targetValue = 14f,
        animationSpec = infiniteRepeatable(tween(420), RepeatMode.Reverse),
        label = "bar1"
    )
    val bar2 by transition.animateFloat(
        initialValue = 10f, targetValue = 4f,
        animationSpec = infiniteRepeatable(tween(520), RepeatMode.Reverse),
        label = "bar2"
    )
    val bar3 by transition.animateFloat(
        initialValue = 6f, targetValue = 16f,
        animationSpec = infiniteRepeatable(tween(360), RepeatMode.Reverse),
        label = "bar3"
    )

    Column(
        modifier = Modifier
            .width(72.dp)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(64.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF8B5CF6), Color(0xFFEC4899), Color(0xFFF59E0B))
                        )
                    )
                    .padding(2.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .background(colors.surfaceElevated),
                    contentAlignment = Alignment.Center
                ) {
                    val avatarUrl = contact.avatarUrl.trim()
                    if (avatarUrl.isNotBlank()) {
                        AsyncImage(
                            model = avatarUrl,
                            contentDescription = contact.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Text(
                            text = contact.name.take(1).uppercase().ifBlank { "U" },
                            color = colors.textPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )
                    }
                }
            }

            // Music bars at bottom of circle
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.Black.copy(alpha = 0.55f))
                    .padding(horizontal = 6.dp, vertical = 3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    modifier = Modifier.height(16.dp)
                ) {
                    Box(modifier = Modifier.width(3.dp).height(bar1.dp).clip(RoundedCornerShape(2.dp)).background(Color(0xFF34D399)))
                    Box(modifier = Modifier.width(3.dp).height(bar2.dp).clip(RoundedCornerShape(2.dp)).background(Color(0xFF60A5FA)))
                    Box(modifier = Modifier.width(3.dp).height(bar3.dp).clip(RoundedCornerShape(2.dp)).background(Color(0xFFF472B6)))
                }
            }

            // Online / offline dot
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(14.dp)
                    .clip(CircleShape)
                    .background(colors.surface)
                    .padding(2.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .background(if (contact.isOnline) Color(0xFF22C55E) else Color(0xFF9CA3AF))
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = contact.name.ifBlank { "User" },
                color = colors.textPrimary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .weight(1f, fill = false)
                    .basicMarquee(iterations = Int.MAX_VALUE, initialDelayMillis = 700, velocity = 20.dp)
            )
            VerifiedBadge(
                uid = contact.userId,
                size = 11.dp,
                modifier = Modifier.padding(start = 2.dp)
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ChatThreadCard(
    thread: ChatThread,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val colors = AuraTheme.colors
    val shape = RoundedCornerShape(18.dp)
    val lastMessage = thread.lastMessageText.ifBlank {
        thread.messages.lastOrNull()?.text ?: "Say hi to ${thread.userName}!"
    }

    val borderBrush = if (colors.isDark) {
        Brush.linearGradient(
            listOf(
                AuraPurple.copy(alpha = 0.42f),
                AuraPink.copy(alpha = 0.35f)
            )
        )
    } else {
        SolidColor(colors.cardBorder)
    }

    val shadowMod = if (colors.cardShadowElevation > 0.dp) {
        Modifier.shadow(
            elevation = 5.dp,
            shape = shape,
            ambientColor = AuraPurple.copy(alpha = 0.12f),
            spotColor = AuraPurple.copy(alpha = 0.14f)
        )
    } else {
        Modifier
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .then(shadowMod)
            .clip(shape)
            .border(1.dp, borderBrush, shape)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            ),
        shape = shape,
        color = colors.cardBackground
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            GradientRingAvatar(
                name = thread.userName,
                avatarIndex = thread.avatarIndex,
                avatarUrl = thread.avatarUrl,
                frameAssetName = ProfileStoreData.frameAssetForId(thread.equippedFrameId),
                size = 54.dp,
                showOnlineDot = thread.isOnline
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = thread.userName,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .basicMarquee(iterations = Int.MAX_VALUE, initialDelayMillis = 700, velocity = 26.dp)
                    )
                    VerifiedBadge(
                        uid = thread.uid,
                        size = 16.dp,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = lastMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (thread.unreadCount > 0) colors.textPrimary else colors.textSecondary,
                    fontWeight = if (thread.unreadCount > 0) FontWeight.SemiBold else FontWeight.Normal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = thread.lastTimeLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (thread.unreadCount > 0) colors.accentPink else colors.textMuted
                )
                if (thread.unreadCount > 0) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .background(AuraPrimaryBrush, RoundedCornerShape(50))
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = thread.unreadCount.toString(),
                            color = colors.onGradient,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    }
}
