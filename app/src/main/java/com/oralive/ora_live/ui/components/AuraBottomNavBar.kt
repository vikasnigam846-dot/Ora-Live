package com.oralive.ora_live.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.oralive.ora_live.data.AppIconSlot
import com.oralive.ora_live.data.appStr
import com.oralive.ora_live.ui.theme.AuraOrange
import com.oralive.ora_live.ui.theme.AuraPink
import com.oralive.ora_live.ui.theme.AuraPrimaryBrush
import com.oralive.ora_live.ui.theme.AuraPurple
import com.oralive.ora_live.ui.theme.AuraTheme

enum class BottomNavTab {
    HOME,
    DISCOVER,
    MESSAGES,
    PROFILE
}

@Composable
fun AuraBottomNavBar(
    selectedTab: BottomNavTab,
    unreadMessagesCount: Int = 0,
    onHomeClick: () -> Unit,
    onDiscoverClick: () -> Unit,
    onMessagesClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    val colors = AuraTheme.colors
    val navShape = RoundedCornerShape(24.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .shadow(
                    elevation = if (colors.isDark) 12.dp else 10.dp,
                    shape = navShape,
                    ambientColor = AuraPurple.copy(alpha = 0.22f),
                    spotColor = AuraOrange.copy(alpha = 0.22f)
                )
                .border(
                    width = 1.dp,
                    brush = Brush.horizontalGradient(
                        listOf(
                            AuraPurple.copy(alpha = 0.45f),
                            colors.cardBorder,
                            AuraOrange.copy(alpha = 0.40f)
                        )
                    ),
                    shape = navShape
                ),
            shape = navShape,
            color = Color.Transparent
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .background(colors.navBarBackground),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BottomNavItem(
                    slot = AppIconSlot.NAV_HOME,
                    activeSlot = AppIconSlot.NAV_HOME_ACTIVE,
                    icon = Icons.Rounded.Home,
                    label = appStr("Home", "होम"),
                    selected = selectedTab == BottomNavTab.HOME,
                    onClick = onHomeClick
                )
                BottomNavItem(
                    slot = AppIconSlot.NAV_DISCOVER,
                    activeSlot = AppIconSlot.NAV_DISCOVER_ACTIVE,
                    icon = Icons.Rounded.Explore,
                    label = appStr("Discover", "डिस्कवर"),
                    selected = selectedTab == BottomNavTab.DISCOVER,
                    onClick = onDiscoverClick
                )
                BottomNavItem(
                    slot = AppIconSlot.NAV_MESSAGES,
                    activeSlot = AppIconSlot.NAV_MESSAGES_ACTIVE,
                    icon = Icons.Rounded.ChatBubbleOutline,
                    label = appStr("Messages", "मैसेज"),
                    selected = selectedTab == BottomNavTab.MESSAGES,
                    badgeCount = unreadMessagesCount,
                    onClick = onMessagesClick
                )
                BottomNavItem(
                    slot = AppIconSlot.NAV_PROFILE,
                    activeSlot = AppIconSlot.NAV_PROFILE_ACTIVE,
                    icon = Icons.Rounded.Person,
                    label = appStr("Profile", "प्रोफ़ाइल"),
                    selected = selectedTab == BottomNavTab.PROFILE,
                    onClick = onProfileClick
                )
            }
        }
    }
}

@Composable
private fun BottomNavItem(
    slot: String,
    activeSlot: String,
    icon: ImageVector,
    label: String,
    selected: Boolean,
    badgeCount: Int = 0,
    onClick: () -> Unit
) {
    val colors = AuraTheme.colors
    val rev = com.oralive.ora_live.data.AppIconPackManager.revision
    val hasCustomIcon = remember(slot, activeSlot, rev) {
        com.oralive.ora_live.data.AppIconPackManager.resolveInstalledIcon(slot) != null ||
            com.oralive.ora_live.data.AppIconPackManager.resolveInstalledIcon(activeSlot) != null
    }
    val resolvedSlot = remember(slot, activeSlot, selected, rev) {
        if (selected && com.oralive.ora_live.data.AppIconPackManager.resolveInstalledIcon(activeSlot) != null) {
            activeSlot
        } else {
            slot
        }
    }
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(contentAlignment = Alignment.TopEnd) {
            DynamicAppIcon(
                slot = resolvedSlot,
                fallbackIcon = icon,
                contentDescription = label,
                tint = if (selected) colors.accentGold else colors.textSecondary,
                modifier = if (hasCustomIcon) {
                    Modifier.size(28.dp)
                } else {
                    Modifier
                        .padding(horizontal = 4.dp)
                        .size(22.dp)
                }
            )
            if (badgeCount > 0) {
                Box(
                    modifier = Modifier
                        .offset(x = 2.dp, y = (-4).dp)
                        .background(AuraPrimaryBrush, RoundedCornerShape(50))
                        .border(1.dp, colors.background, RoundedCornerShape(50))
                        .padding(horizontal = 5.dp, vertical = 1.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (badgeCount > 99) "99+" else badgeCount.toString(),
                        color = colors.onGold,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) colors.accentGold else colors.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
