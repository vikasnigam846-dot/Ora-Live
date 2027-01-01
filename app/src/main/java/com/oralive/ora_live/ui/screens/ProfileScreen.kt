package com.oralive.ora_live.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Backpack
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.oralive.ora_live.data.AppThemeMode
import com.oralive.ora_live.data.ProfileStoreData
import com.oralive.ora_live.data.UserProfile
import com.oralive.ora_live.data.WealthLevelCatalog
import com.oralive.ora_live.data.appStr
import com.oralive.ora_live.ui.components.WealthLevelAssetGraphic
import com.oralive.ora_live.ui.components.AuraBackground
import com.oralive.ora_live.ui.components.AuraBottomNavBar
import com.oralive.ora_live.ui.components.AuraLogo
import com.oralive.ora_live.ui.components.AvatarWithFrame
import com.oralive.ora_live.ui.components.BottomNavTab
import com.oralive.ora_live.ui.components.GlassCard
import com.oralive.ora_live.ui.theme.AuraCyan
import com.oralive.ora_live.ui.theme.AuraGradientColors
import com.oralive.ora_live.ui.theme.AuraHorizontalBrush
import com.oralive.ora_live.ui.theme.AuraOrange
import com.oralive.ora_live.ui.theme.AuraPink
import com.oralive.ora_live.ui.theme.AuraPurple
import com.oralive.ora_live.ui.theme.AuraTheme
import com.oralive.ora_live.ui.components.VerifiedBadge
import androidx.compose.foundation.basicMarquee

@Composable
fun ProfileScreen(
    profile: UserProfile,
    themeMode: AppThemeMode,
    unreadMessagesCount: Int,
    onThemeModeChange: (AppThemeMode) -> Unit,
    onHomeClick: () -> Unit,
    onDiscoverClick: () -> Unit,
    onMessagesClick: () -> Unit,
    onEditProfile: () -> Unit,
    onOpenWealthLevel: () -> Unit,
    onOpenWallet: () -> Unit,
    onOpenVip: () -> Unit,
    onOpenShop: () -> Unit,
    onOpenBackpack: () -> Unit,
    onOpenDataCenter: () -> Unit,
    onOpenFamily: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenCpPartner: () -> Unit = {},
    onOpenMyProfileWall: () -> Unit = {},
    cpPartnerName: String = "",
    cpPartnerAvatarUrl: String = ""
) {
    val colors = AuraTheme.colors
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    val equippedFrameItem = remember(profile.equippedFrameId) {
        ProfileStoreData.svgaFrameById(profile.equippedFrameId)
    }
    val equippedFrameColors = remember(equippedFrameItem) {
        equippedFrameItem?.colorHexList?.map { Color(it) }
    }
    val equippedFrameSvga = equippedFrameItem?.svgaUrl

    Scaffold(
        containerColor = Color.Transparent,
        bottomBar = {
            AuraBottomNavBar(
                selectedTab = BottomNavTab.PROFILE,
                unreadMessagesCount = unreadMessagesCount,
                onHomeClick = onHomeClick,
                onDiscoverClick = onDiscoverClick,
                onMessagesClick = onMessagesClick,
                onProfileClick = {}
            )
        }
    ) { innerPadding ->
        AuraBackground {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(bottom = innerPadding.calculateBottomPadding())
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top Header Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AuraLogo(size = 34.dp, includeWordmark = false, animate = false)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Ora Live",
                            style = MaterialTheme.typography.titleLarge.merge(
                                TextStyle(brush = Brush.horizontalGradient(AuraGradientColors))
                            )
                        )
                    }

                    ThemeModeButton(
                        currentMode = themeMode,
                        onSelectMode = onThemeModeChange
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Profile Header Card (Edit Profile at top-right corner, clickable Lv badge -> Wealth Level)
                GlassCard(contentPadding = PaddingValues(16.dp)) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(end = 36.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable(onClick = onOpenMyProfileWall)
                            ) {
                                AvatarWithFrame(
                                    name = profile.name.ifBlank { "Ora User" },
                                    avatarIndex = profile.avatarIndex,
                                    svgaSource = equippedFrameSvga,
                                    size = 104.dp,
                                    frameColors = equippedFrameColors,
                                    avatarUrl = profile.avatarUrl
                                )
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = profile.name.ifBlank { "Ora User" },
                                        style = MaterialTheme.typography.titleLarge,
                                        color = colors.textPrimary,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier
                                            .weight(1f, fill = false)
                                            .basicMarquee(
                                                iterations = Int.MAX_VALUE,
                                                initialDelayMillis = 700,
                                                velocity = 28.dp
                                            )
                                    )
                                    VerifiedBadge(
                                        uid = profile.uid,
                                        size = 20.dp,
                                        animated = true,
                                        modifier = Modifier.padding(start = 6.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.height(6.dp))

                                Surface(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .clickable {
                                            clipboardManager.setText(AnnotatedString(profile.uid))
                                            Toast
                                                .makeText(
                                                    context,
                                                    "UID copied: ${profile.uid}",
                                                    Toast.LENGTH_SHORT
                                                )
                                                .show()
                                        },
                                    shape = RoundedCornerShape(50),
                                    color = colors.statContainerBackground,
                                    border = BorderStroke(1.dp, colors.accentPurple.copy(alpha = 0.45f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "UID: ${profile.uid}",
                                            color = colors.textPrimary,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Icon(
                                            imageVector = Icons.Rounded.ContentCopy,
                                            contentDescription = "Copy UID",
                                            tint = colors.accentPink,
                                            modifier = Modifier.size(13.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(6.dp))

                                // Clean standalone Wealth Level Badge (no gold pill bar behind it)
                                Box(
                                    modifier = Modifier.clickable(onClick = onOpenWealthLevel)
                                ) {
                                    com.oralive.ora_live.ui.components.WealthLevelBadge(level = profile.level)
                                }

                                if (profile.bio.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = profile.bio,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colors.textSecondary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        val hasCustomEdit = com.oralive.ora_live.data.AppIconPackManager.resolveInstalledIcon(
                            com.oralive.ora_live.data.AppIconSlot.PROFILE_EDIT
                        ) != null
                        IconButton(
                            onClick = onEditProfile,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(34.dp)
                                .then(
                                    if (hasCustomEdit) {
                                        Modifier
                                    } else {
                                        Modifier
                                            .background(colors.statContainerBackground, CircleShape)
                                            .border(1.dp, colors.cardBorder, CircleShape)
                                    }
                                )
                        ) {
                            com.oralive.ora_live.ui.components.DynamicAppIcon(
                                slot = com.oralive.ora_live.data.AppIconSlot.PROFILE_EDIT,
                                fallbackIcon = Icons.Rounded.Edit,
                                contentDescription = "Edit Profile",
                                tint = colors.accentPink,
                                modifier = Modifier.size(if (hasCustomEdit) 26.dp else 17.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = colors.divider)
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        SocialStatItem(label = "Followers", count = profile.followers)
                        SocialStatItem(label = "Following", count = profile.following)
                        SocialStatItem(label = "Friends", count = profile.friends)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Compact Wallet + VIP in ONE equal 50/50 row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CompactWalletCard(
                        modifier = Modifier.weight(1f),
                        diamonds = profile.diamonds,
                        onClick = onOpenWallet
                    )
                    CompactVipCard(
                        modifier = Modifier.weight(1f),
                        vipLevel = profile.vipLevel,
                        onClick = onOpenVip
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Shortcut Grid Card: Shop, Backpack, Data Center, Family + Settings
                GlassCard(
                    cornerRadius = 20.dp,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        ProfileShortcutItem(
                            slot = com.oralive.ora_live.data.AppIconSlot.PROFILE_SHOP,
                            icon = Icons.Rounded.ShoppingBag,
                            label = appStr("Shop", "शॉप"),
                            accentColor = colors.accentGold,
                            onClick = onOpenShop
                        )
                        ProfileShortcutItem(
                            slot = com.oralive.ora_live.data.AppIconSlot.PROFILE_BACKPACK,
                            icon = Icons.Rounded.Backpack,
                            label = appStr("Backpack", "बैकपैक"),
                            accentColor = colors.accentPink,
                            onClick = onOpenBackpack
                        )
                        ProfileShortcutItem(
                            slot = com.oralive.ora_live.data.AppIconSlot.PROFILE_DATA_CENTER,
                            icon = Icons.Rounded.Insights,
                            label = appStr("Data Center", "डेटा सेंटर"),
                            accentColor = colors.accentGold,
                            onClick = onOpenDataCenter
                        )
                        ProfileShortcutItem(
                            slot = com.oralive.ora_live.data.AppIconSlot.PROFILE_FAMILY,
                            icon = Icons.Rounded.Groups,
                            label = appStr("Family", "फैमिली"),
                            accentColor = colors.accentPink,
                            onClick = onOpenFamily
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        ProfileShortcutItem(
                            slot = com.oralive.ora_live.data.AppIconSlot.PROFILE_SETTINGS,
                            icon = Icons.Rounded.Settings,
                            label = appStr("Settings", "सेटिंग्स"),
                            accentColor = colors.accentGold,
                            onClick = onOpenSettings
                        )
                        ProfileShortcutItem(
                            slot = com.oralive.ora_live.data.AppIconSlot.PROFILE_CP,
                            icon = Icons.Rounded.Favorite,
                            label = appStr("CP", "CP"),
                            accentColor = colors.accentPink,
                            onClick = onOpenCpPartner
                        )
                        Spacer(modifier = Modifier.width(74.dp))
                        Spacer(modifier = Modifier.width(74.dp))
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                RelationshipCpCard(
                    ownName = profile.name,
                    ownAvatarIndex = profile.avatarIndex,
                    ownAvatarUrl = profile.avatarUrl,
                    partnerName = cpPartnerName,
                    partnerAvatarUrl = cpPartnerAvatarUrl,
                    onClick = onOpenCpPartner
                )

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun RelationshipCpCard(
    ownName: String,
    ownAvatarIndex: Int,
    ownAvatarUrl: String,
    partnerName: String,
    partnerAvatarUrl: String,
    onClick: () -> Unit
) {
    val colors = AuraTheme.colors
    val shape = RoundedCornerShape(22.dp)
    val bgBrush = if (colors.isDark) {
        Brush.linearGradient(
            listOf(
                Color(0xFF1E2240),
                Color(0xFF281F44),
                Color(0xFF182A44)
            )
        )
    } else {
        Brush.linearGradient(
            listOf(
                Color(0xFFE0E7FF),
                Color(0xFFEDE9FE),
                Color(0xFFDBEAFE)
            )
        )
    }
    val hasPartner = partnerName.isNotBlank()

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(onClick = onClick),
        shape = shape,
        color = Color.Transparent,
        border = BorderStroke(
            1.dp,
            if (colors.isDark) Color(0xFF3A3F66) else Color(0xFFD9DEFA)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(bgBrush)
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = appStr("Relationship", "रिलेशनशिप"),
                    color = if (colors.isDark) Color(0xFFE0E7FF) else Color(0xFF1E1B4B),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black
                )
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = if (colors.isDark) Color(0xFFA5B4FC) else Color(0xFF6366F1),
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                // Couple Double Seat (Your Photo + Heart + Partner Photo / +)
                Column(
                    modifier = Modifier
                        .weight(1.45f)
                        .clickable(onClick = onClick),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        AvatarWithFrame(
                            name = ownName,
                            avatarIndex = ownAvatarIndex,
                            svgaSource = null,
                            size = 46.dp,
                            frameColors = null,
                            photoBorderWidth = 2.dp,
                            photoBorderColor = Color.White,
                            avatarUrl = ownAvatarUrl
                        )
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 1.dp)
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                                .border(1.dp, Color(0xFFF3D5EA), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Favorite,
                                contentDescription = "CP",
                                tint = Color(0xFFEF4444),
                                modifier = Modifier.size(13.dp)
                            )
                        }
                        if (hasPartner) {
                            AvatarWithFrame(
                                name = partnerName,
                                avatarIndex = 1,
                                svgaSource = null,
                                size = 46.dp,
                                frameColors = null,
                                photoBorderWidth = 2.dp,
                                photoBorderColor = Color.White,
                                avatarUrl = partnerAvatarUrl
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(if (colors.isDark) Color(0xFF1F243C) else Color.White)
                                    .border(2.dp, Color.White.copy(alpha = 0.9f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = "Add Couple",
                                    tint = Color(0xFF6366F1),
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xFF9333EA), Color(0xFFEC4899))
                                )
                            )
                            .padding(horizontal = 12.dp, vertical = 2.5.dp)
                    ) {
                        Text(
                            text = if (hasPartner) partnerName else "Couple",
                            color = Color.White,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1
                        )
                    }
                }

                // Friend
                RelCircleSlot(
                    label = "Friend",
                    grad = listOf(Color(0xFF3B82F6), Color(0xFF06B6D4)),
                    isDark = colors.isDark,
                    onClick = onClick,
                    modifier = Modifier.weight(1f)
                )
                // Sister
                RelCircleSlot(
                    label = "Sister",
                    grad = listOf(Color(0xFFF59E0B), Color(0xFFF97316)),
                    isDark = colors.isDark,
                    onClick = onClick,
                    modifier = Modifier.weight(1f)
                )
                // Bro
                RelCircleSlot(
                    label = "Bro",
                    grad = listOf(Color(0xFF10B981), Color(0xFF14B8A6)),
                    isDark = colors.isDark,
                    onClick = onClick,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun RelCircleSlot(
    label: String,
    grad: List<Color>,
    isDark: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(if (isDark) Color(0xFF1F243C) else Color.White)
                .border(2.dp, Color.White.copy(alpha = 0.9f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = label,
                tint = Color(0xFF6366F1),
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(Brush.horizontalGradient(grad))
                .padding(horizontal = 10.dp, vertical = 2.5.dp)
        ) {
            Text(
                text = label,
                color = Color.White,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun CompactWalletCard(
    modifier: Modifier = Modifier,
    diamonds: Int,
    onClick: () -> Unit
) {
    val colors = AuraTheme.colors
    val shape = RoundedCornerShape(18.dp)
    val rev = com.oralive.ora_live.data.AppIconPackManager.revision
    val customCard = remember(rev) {
        com.oralive.ora_live.data.AppIconPackManager.resolveInstalledIcon(
            com.oralive.ora_live.data.AppIconSlot.PROFILE_WALLET
        )
    }
    val textShadow = remember {
        androidx.compose.ui.graphics.Shadow(
            color = Color(0xCC000000),
            offset = androidx.compose.ui.geometry.Offset(0f, 1.5f),
            blurRadius = 4f
        )
    }

    if (customCard != null) {
        Box(
            modifier = modifier
                .aspectRatio(2.35f)
                .clip(shape)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.CenterStart
        ) {
            coil.compose.AsyncImage(
                model = java.io.File(customCard.filePath),
                imageLoader = remember(androidx.compose.ui.platform.LocalContext.current) {
                    com.oralive.ora_live.ui.components.AuraFrameImageLoader.get(
                        androidx.compose.ui.platform.LocalContext.current
                    )
                },
                contentDescription = appStr("Wallet", "वॉलेट"),
                contentScale = ContentScale.FillBounds,
                modifier = Modifier.matchParentSize()
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 13.dp, end = 64.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = appStr("Wallet", "वॉलेट"),
                    style = androidx.compose.ui.text.TextStyle(
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        shadow = textShadow
                    ),
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(3.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "💎",
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = diamonds.toString(),
                        style = androidx.compose.ui.text.TextStyle(
                            color = Color(0xFFF6E27A),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            shadow = textShadow
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        return
    }

    Surface(
        modifier = modifier
            .clip(shape)
            .clickable(onClick = onClick),
        shape = shape,
        color = Color.Transparent
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(AuraHorizontalBrush)
                .padding(horizontal = 14.dp, vertical = 14.dp)
        ) {
            Text(
                text = appStr("Wallet", "वॉलेट"),
                color = colors.onGold.copy(alpha = 0.82f),
                style = MaterialTheme.typography.labelLarge
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Diamond,
                    contentDescription = "Diamonds",
                    tint = colors.onGold,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = diamonds.toString(),
                    color = colors.onGold,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun CompactVipCard(
    modifier: Modifier = Modifier,
    vipLevel: Int,
    onClick: () -> Unit
) {
    val colors = AuraTheme.colors
    val shape = RoundedCornerShape(18.dp)
    val rev = com.oralive.ora_live.data.AppIconPackManager.revision
    val customCard = remember(rev) {
        com.oralive.ora_live.data.AppIconPackManager.resolveInstalledIcon(
            com.oralive.ora_live.data.AppIconSlot.PROFILE_VIP
        )
    }
    val textShadow = remember {
        androidx.compose.ui.graphics.Shadow(
            color = Color(0xCC000000),
            offset = androidx.compose.ui.geometry.Offset(0f, 1.5f),
            blurRadius = 4f
        )
    }

    if (customCard != null) {
        Box(
            modifier = modifier
                .aspectRatio(2.35f)
                .clip(shape)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.CenterStart
        ) {
            coil.compose.AsyncImage(
                model = java.io.File(customCard.filePath),
                imageLoader = remember(androidx.compose.ui.platform.LocalContext.current) {
                    com.oralive.ora_live.ui.components.AuraFrameImageLoader.get(
                        androidx.compose.ui.platform.LocalContext.current
                    )
                },
                contentDescription = "VIP",
                contentScale = ContentScale.FillBounds,
                modifier = Modifier.matchParentSize()
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 13.dp, end = 64.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "VIP",
                    style = androidx.compose.ui.text.TextStyle(
                        color = Color(0xFFF6E27A),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        shadow = textShadow
                    ),
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = if (vipLevel > 0) "VIP $vipLevel" else appStr("Not obtained", "प्राप्त नहीं"),
                    style = androidx.compose.ui.text.TextStyle(
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        shadow = textShadow
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        return
    }

    Surface(
        modifier = modifier
            .clip(shape)
            .clickable(onClick = onClick),
        shape = shape,
        color = Color.Transparent
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(AuraHorizontalBrush)
                .padding(horizontal = 14.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "VIP",
                    color = colors.onGold.copy(alpha = 0.82f),
                    style = MaterialTheme.typography.labelLarge
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (vipLevel > 0) "VIP $vipLevel" else appStr("Not obtained", "प्राप्त नहीं"),
                    color = colors.onGold,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .background(colors.onGold.copy(alpha = 0.14f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.WorkspacePremium,
                    contentDescription = "VIP",
                    tint = colors.onGold,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }
}

@Composable
private fun ProfileShortcutItem(
    slot: String,
    icon: ImageVector,
    label: String,
    accentColor: Color,
    onClick: () -> Unit
) {
    val colors = AuraTheme.colors
    val rev = com.oralive.ora_live.data.AppIconPackManager.revision
    val hasCustom = remember(slot, rev) {
        com.oralive.ora_live.data.AppIconPackManager.resolveInstalledIcon(slot) != null
    }
    Column(
        modifier = Modifier
            .width(74.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (hasCustom) {
            Box(
                modifier = Modifier.size(46.dp),
                contentAlignment = Alignment.Center
            ) {
                com.oralive.ora_live.ui.components.DynamicAppIcon(
                    slot = slot,
                    fallbackIcon = icon,
                    contentDescription = label,
                    tint = accentColor,
                    modifier = Modifier.size(42.dp)
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .background(
                        color = accentColor.copy(alpha = if (colors.isDark) 0.18f else 0.12f),
                        shape = RoundedCornerShape(14.dp)
                    )
                    .border(
                        width = 1.dp,
                        color = accentColor.copy(alpha = 0.38f),
                        shape = RoundedCornerShape(14.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = accentColor,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = colors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun ThemeModeButton(
    currentMode: AppThemeMode,
    onSelectMode: (AppThemeMode) -> Unit
) {
    val colors = AuraTheme.colors
    var expanded by remember { mutableStateOf(false) }

    fun iconFor(mode: AppThemeMode): ImageVector = when (mode) {
        AppThemeMode.DARK -> Icons.Rounded.DarkMode
        AppThemeMode.LIGHT -> Icons.Rounded.LightMode
        AppThemeMode.SYSTEM -> Icons.Rounded.BrightnessAuto
    }

    Box {
        Surface(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .clickable { expanded = true },
            shape = RoundedCornerShape(50),
            color = colors.cardBackground,
            shadowElevation = if (colors.isDark) 0.dp else 4.dp,
            border = BorderStroke(1.dp, colors.cardBorder)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                com.oralive.ora_live.ui.components.DynamicAppIcon(
                    slot = com.oralive.ora_live.data.AppIconSlot.PROFILE_THEME,
                    fallbackIcon = iconFor(currentMode),
                    contentDescription = "Theme Mode",
                    tint = colors.accentPink,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = currentMode.label,
                    color = colors.textPrimary,
                    style = MaterialTheme.typography.labelMedium
                )
                Spacer(modifier = Modifier.width(2.dp))
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = null,
                    tint = colors.textSecondary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = colors.surface
        ) {
            AppThemeMode.entries.forEach { mode ->
                val isSelected = mode == currentMode
                DropdownMenuItem(
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = mode.label,
                                color = if (isSelected) colors.accentPink else colors.textPrimary,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                modifier = Modifier.weight(1f)
                            )
                            if (isSelected) {
                                Spacer(modifier = Modifier.width(12.dp))
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = colors.accentPink,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = iconFor(mode),
                            contentDescription = null,
                            tint = if (isSelected) colors.accentPink else colors.textSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    onClick = {
                        expanded = false
                        onSelectMode(mode)
                    }
                )
            }
        }
    }
}

@Composable
private fun SocialStatItem(label: String, count: Int) {
    val colors = AuraTheme.colors
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.titleLarge,
            color = colors.textPrimary,
            fontWeight = FontWeight.ExtraBold
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textSecondary
        )
    }
}
