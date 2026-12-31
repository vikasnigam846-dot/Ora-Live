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
import androidx.compose.material.icons.rounded.AccountCircle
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
import com.oralive.ora_live.data.appStr
import com.oralive.ora_live.ui.components.AuraBackground
import com.oralive.ora_live.ui.components.AuraBottomNavBar
import com.oralive.ora_live.ui.components.AuraLogo
import com.oralive.ora_live.ui.components.AvatarWithFrame
import com.oralive.ora_live.ui.components.BottomNavTab
import com.oralive.ora_live.ui.components.GlassCard
import com.oralive.ora_live.ui.theme.AuraCyan
import com.oralive.ora_live.ui.theme.OraGoldDark
import com.oralive.ora_live.ui.theme.OraGoldLight
import com.oralive.ora_live.ui.theme.OraGoldPrimary
import com.oralive.ora_live.ui.theme.OraOnGold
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

                // Profile Hero: gradient cover banner + overlapping framed avatar + stats
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(26.dp))
                        .background(colors.cardBackground)
                        .border(1.dp, colors.cardBorder, RoundedCornerShape(26.dp))
                ) {
                    // Decorative royal-gold cover banner
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(116.dp)
                            .background(
                                Brush.linearGradient(
                                    listOf(OraGoldDark, OraGoldPrimary, OraGoldLight)
                                )
                            )
                    ) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 8.dp, end = 66.dp)
                                .size(76.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.10f))
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 26.dp, end = 22.dp)
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.08f))
                        )
                        IconButton(
                            onClick = onEditProfile,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(10.dp)
                                .size(34.dp)
                                .background(Color.White.copy(alpha = 0.90f), CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "Edit Profile",
                                tint = OraOnGold,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }

                    // Framed avatar overlapping the cover banner
                    AvatarWithFrame(
                        name = profile.name.ifBlank { "Ora User" },
                        avatarIndex = profile.avatarIndex,
                        svgaSource = equippedFrameSvga,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(start = 18.dp, top = 62.dp),
                        size = 104.dp,
                        frameColors = equippedFrameColors,
                        avatarUrl = profile.avatarUrl,
                        photoBorderWidth = 3.dp,
                        photoBorderColor = OraGoldLight,
                        onClick = onOpenMyProfileWall
                    )

                    // Identity, level and social stats
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 18.dp, end = 18.dp, top = 174.dp, bottom = 16.dp)
                    ) {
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

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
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
                                border = BorderStroke(1.dp, colors.accentGold.copy(alpha = 0.45f))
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

                            val currentTier = ProfileStoreData.wealthLevels.lastOrNull { it.level <= profile.level }
                                ?: ProfileStoreData.wealthLevels.first()
                            val nextTier = ProfileStoreData.wealthLevels.firstOrNull { it.level > profile.level }
                            val progressFraction = if (nextTier != null) {
                                val span = (nextTier.requiredXp - currentTier.requiredXp).coerceAtLeast(1)
                                ((profile.wealthXp - currentTier.requiredXp).toFloat() / span).coerceIn(0.08f, 1f)
                            } else {
                                1f
                            }
                            val progressText = if (nextTier != null) {
                                "${profile.wealthXp}/${nextTier.requiredXp}"
                            } else {
                                "MAX"
                            }

                            Row(
                                modifier = Modifier
                                    .height(32.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(brush = AuraHorizontalBrush, shape = RoundedCornerShape(50))
                                    .clickable(onClick = onOpenWealthLevel)
                                    .padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = "Wealth Level",
                                    tint = colors.onGold,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Lv.${profile.level}",
                                    color = colors.onGold,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    softWrap = false
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .width(28.dp)
                                        .height(5.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(colors.onGold.copy(alpha = 0.24f))
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(progressFraction)
                                            .height(5.dp)
                                            .clip(RoundedCornerShape(50))
                                            .background(colors.onGold)
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = progressText,
                                    color = colors.onGold,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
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

                        Spacer(modifier = Modifier.height(14.dp))
                        HorizontalDivider(color = colors.divider)
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SocialStatItem(label = "Followers", count = profile.followers)
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(30.dp)
                                    .background(colors.divider)
                            )
                            SocialStatItem(label = "Following", count = profile.following)
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(30.dp)
                                    .background(colors.divider)
                            )
                            SocialStatItem(label = "Friends", count = profile.friends)
                        }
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
                            icon = Icons.Rounded.ShoppingBag,
                            label = appStr("Shop", "शॉप"),
                            accentColor = colors.accentGold,
                            onClick = onOpenShop
                        )
                        ProfileShortcutItem(
                            icon = Icons.Rounded.Backpack,
                            label = appStr("Backpack", "बैकपैक"),
                            accentColor = colors.accentPink,
                            onClick = onOpenBackpack
                        )
                        ProfileShortcutItem(
                            icon = Icons.Rounded.Insights,
                            label = appStr("Data Center", "डेटा सेंटर"),
                            accentColor = colors.accentGold,
                            onClick = onOpenDataCenter
                        )
                        ProfileShortcutItem(
                            icon = Icons.Rounded.Groups,
                            label = appStr("Family", "फैमिली"),
                            accentColor = colors.accentPink,
                            onClick = onOpenFamily
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ProfileShortcutItem(
                            icon = Icons.Rounded.Settings,
                            label = appStr("Settings", "सेटिंग्स"),
                            accentColor = colors.accentGold,
                            onClick = onOpenSettings
                        )
                        Spacer(modifier = Modifier.width(40.dp))
                        ProfileShortcutItem(
                            icon = Icons.Rounded.AccountCircle,
                            label = appStr("My Wall", "मेरी वॉल"),
                            accentColor = colors.accentPink,
                            onClick = onOpenMyProfileWall
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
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

    Surface(
        modifier = modifier
            .shadow(
                elevation = if (colors.isDark) 6.dp else 5.dp,
                shape = shape,
                ambientColor = AuraPurple.copy(alpha = 0.18f),
                spotColor = AuraPurple.copy(alpha = 0.20f)
            )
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

    Surface(
        modifier = modifier
            .shadow(
                elevation = if (colors.isDark) 6.dp else 5.dp,
                shape = shape,
                ambientColor = AuraPurple.copy(alpha = 0.16f),
                spotColor = AuraPurple.copy(alpha = 0.18f)
            )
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
    icon: ImageVector,
    label: String,
    accentColor: Color,
    onClick: () -> Unit
) {
    val colors = AuraTheme.colors
    Column(
        modifier = Modifier
            .width(74.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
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
                Icon(
                    imageVector = iconFor(currentMode),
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
