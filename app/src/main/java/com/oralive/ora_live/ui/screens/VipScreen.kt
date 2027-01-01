package com.oralive.ora_live.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.FeaturedPlayList
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mood
import androidx.compose.material.icons.rounded.NoAccounts
import androidx.compose.material.icons.rounded.PersonOff
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Slideshow
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.oralive.ora_live.data.ProfileStoreData
import com.oralive.ora_live.data.R2CatalogItem
import com.oralive.ora_live.data.UserProfile
import com.oralive.ora_live.data.VipAssetSlot
import com.oralive.ora_live.data.VipCatalog
import com.oralive.ora_live.data.VipPrivilegeSpec
import com.oralive.ora_live.data.VipVisualTheme
import com.oralive.ora_live.data.appStr
import com.oralive.ora_live.ui.components.AuraFrameImageLoader
import com.oralive.ora_live.ui.components.AvatarWithFrame
import com.oralive.ora_live.ui.components.Mp4GiftTexturePlayer
import com.oralive.ora_live.ui.components.SvgaFrameView
import com.oralive.ora_live.ui.components.SvgaStaticIcon
import kotlinx.coroutines.launch

@Composable
fun VipScreen(
    profile: UserProfile,
    onBack: () -> Unit,
    onOpenWallet: () -> Unit,
    onEquipFrame: (String) -> Unit,
    onEquipBubble: (String) -> Unit,
    onUpdateVipSettings: (hideBadge: Boolean?, showEntryAnnouncement: Boolean?) -> Unit,
    onClaimDailyBonus: (Int) -> Unit,
    onOpenBackpack: () -> Unit = {}
) {
    val activeVip = profile.vipLevel.coerceIn(0, VipCatalog.MAX_VIP_LEVEL)
    var selectedLevel by remember { mutableIntStateOf(activeVip.coerceIn(1, VipCatalog.MAX_VIP_LEVEL)) }
    val catalogRev = ProfileStoreData.catalogRevision + VipCatalog.catalogRevision

    LaunchedEffect(Unit) {
        ProfileStoreData.ensureRemoteCatalogLoaded(forceRefresh = true)
    }

    val theme = remember(selectedLevel) { VipCatalog.themeForLevel(selectedLevel) }
    val tierAssets = remember(selectedLevel, catalogRev) { VipCatalog.assetsForLevel(selectedLevel) }
    val selectedTier = remember(selectedLevel) {
        ProfileStoreData.vipTiers.firstOrNull { it.level == selectedLevel } ?: ProfileStoreData.vipTiers.first()
    }

    var previewSlot by remember { mutableStateOf<VipAssetSlot?>(null) }
    var previewPrivilege by remember { mutableStateOf<VipPrivilegeSpec?>(null) }
    var showHelpDialog by remember { mutableStateOf(false) }

    val bgPrimary = Color(theme.bgTopHex)
    val bgMid = Color(theme.bgMidHex)
    val bgBottom = Color(theme.bgBottomHex)
    val accentPrimary = Color(theme.primaryHex)
    val accentSecondary = Color(theme.secondaryHex)
    val borderColor = Color(theme.borderHex)
    val goldAccent = Color(theme.goldAccentHex)

    val goldPillBrush = remember {
        Brush.horizontalGradient(
            listOf(Color(0xFFF6E27A), Color(0xFFD4AF37), Color(0xFFAA771C))
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(bgPrimary, bgMid, bgBottom)))
    ) {
        // Subtle geometric lattice texture across the full screen matching VIP reference
        VipLatticePatternCanvas(
            lineColor = accentPrimary.copy(alpha = 0.08f),
            modifier = Modifier.fillMaxSize()
        )

        Column(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(bottom = 22.dp)
            ) {
                // 1. Palace Hero Stage + Curved VIP1..VIP7 Timeline + Winged Crest
                item {
                    VipHeroStageBanner(
                        theme = theme,
                        activeVip = activeVip,
                        selectedLevel = selectedLevel,
                        onSelectLevel = { selectedLevel = it },
                        onBack = onBack,
                        onOpenHelp = { showHelpDialog = true }
                    )
                }

                // 2. Identification 6/6 Header
                item {
                    Spacer(modifier = Modifier.height(6.dp))
                    VipSectionHeader(
                        title = "Identification 6/6",
                        goldColor = goldAccent,
                        borderColor = borderColor
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                }

                // 3. Identification 2x3 Grid (fetched from R2 vip/* folders)
                item {
                    val slots = listOf(
                        VipAssetSlot.VIP_TITLE,
                        VipAssetSlot.AVATAR_FRAME,
                        VipAssetSlot.CHAT_BUBBLE,
                        VipAssetSlot.ENTRY_SHOW,
                        VipAssetSlot.GIFT_ANIMATION,
                        VipAssetSlot.PROFILE_CARD
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        slots.chunked(3).forEach { rowSlots ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                rowSlots.forEach { slot ->
                                    VipIdentificationCard(
                                        slot = slot,
                                        level = selectedLevel,
                                        theme = theme,
                                        remoteItem = tierAssets.itemForSlot(slot),
                                        profile = profile,
                                        modifier = Modifier.weight(1f),
                                        onClick = { previewSlot = slot }
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(22.dp))
                }

                // 4. Exclusive Privileges X/15 Header
                item {
                    VipSectionHeader(
                        title = "Exclusive Privileges ${theme.unlockedPrivilegeCount}/15",
                        goldColor = goldAccent,
                        borderColor = borderColor
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }

                // 5. Exclusive Privileges 3x5 Grid (1/15..15/15)
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        VipCatalog.exclusivePrivileges.chunked(3).forEach { rowSpecs ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowSpecs.forEach { spec ->
                                    val unlocked = selectedLevel >= spec.unlockVipLevel
                                    VipPrivilegeGridCell(
                                        spec = spec,
                                        unlocked = unlocked,
                                        theme = theme,
                                        modifier = Modifier.weight(1f),
                                        onClick = { previewPrivilege = spec }
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }

            // 6. Fixed Bottom Price / Status Bar (100000/30 Day .. Special event)
            Surface(
                color = Color(theme.bannerBottomHex).copy(alpha = 0.96f),
                border = BorderStroke(0.8.dp, goldAccent.copy(alpha = 0.35f)),
                shadowElevation = 10.dp
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    VipLatticePatternCanvas(
                        lineColor = accentPrimary.copy(alpha = 0.09f),
                        modifier = Modifier.matchParentSize()
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 18.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.radialGradient(
                                            listOf(Color(0xFFFFF59D), Color(0xFFF59E0B), Color(0xFFB45309))
                                        )
                                    )
                                    .border(1.dp, Color(0xFFFEF08A), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Stars,
                                    contentDescription = null,
                                    tint = Color(0xFF78350F),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = theme.costLabel,
                                    color = Color(0xFFFACC15),
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                if (activeVip > 0 && selectedLevel < activeVip) {
                                    Text(
                                        text = appStr(
                                            "VIP $activeVip active • Lower tier locked",
                                            "VIP $activeVip सक्रिय • पुराना स्तर लॉक है"
                                        ),
                                        color = Color.White.copy(alpha = 0.65f),
                                        fontSize = 10.sp
                                    )
                                } else if (activeVip == selectedLevel) {
                                    Text(
                                        text = appStr(
                                            "Your Active VIP Tier • Available in Bag",
                                            "आपका सक्रिय VIP • बैग में उपलब्ध"
                                        ),
                                        color = Color(0xFF86EFAC),
                                        fontSize = 10.sp
                                    )
                                } else {
                                    val needed = (selectedTier.requiredNoblePoints - profile.noblePoints).coerceAtLeast(0L)
                                    Text(
                                        text = if (selectedLevel == 7) {
                                            appStr("Official Top-Up Event Tier", "ऑफिशियल टॉप-अप इवेंट स्तर")
                                        } else {
                                            appStr("Need ${formatCompactPts(needed)} more pts", "${formatCompactPts(needed)} पॉइंट्स बाकी")
                                        },
                                        color = Color.White.copy(alpha = 0.68f),
                                        fontSize = 10.sp
                                    )
                                }
                            }
                        }

                        when {
                            activeVip == selectedLevel -> {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(goldPillBrush)
                                        .clickable { onOpenBackpack() }
                                        .padding(horizontal = 16.dp, vertical = 9.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = appStr("Open Bag", "बैग खोलें"),
                                        color = Color(0xFF2B1A04),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                            activeVip > selectedLevel -> {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = Color.White.copy(alpha = 0.08f),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Lock,
                                            contentDescription = null,
                                            tint = Color.White.copy(alpha = 0.72f),
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = "VIP $activeVip",
                                            color = Color.White.copy(alpha = 0.75f),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                            else -> {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(goldPillBrush)
                                        .clickable { onOpenWallet() }
                                        .padding(horizontal = 16.dp, vertical = 9.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = appStr("Recharge", "रिचार्ज"),
                                        color = Color(0xFF2B1A04),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Identification Item Preview Dialog (strictly blocks equipping lower VIP tiers!)
    val openSlot = previewSlot
    if (openSlot != null) {
        val remote = tierAssets.itemForSlot(openSlot)
        val isActiveTier = activeVip == selectedLevel
        val isLowerLocked = activeVip > selectedLevel
        Dialog(onDismissRequest = { previewSlot = null }) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Color(theme.bgMidHex),
                border = BorderStroke(1.2.dp, borderColor.copy(alpha = 0.8f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "VIP$selectedLevel • ${openSlot.title}",
                            color = goldAccent,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        IconButton(
                            onClick = { previewSlot = null },
                            modifier = Modifier.size(30.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close",
                                tint = Color.White.copy(alpha = 0.8f)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(176.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.Black.copy(alpha = 0.35f))
                            .border(1.dp, borderColor.copy(alpha = 0.35f), RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        VipSlotAssetVisual(
                            slot = openSlot,
                            level = selectedLevel,
                            theme = theme,
                            remoteItem = remote,
                            profile = profile,
                            large = true
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = when {
                            isActiveTier -> appStr(
                                "This VIP $selectedLevel item is in your Bag. Open Bag to equip or remove it.",
                                "यह VIP $selectedLevel आइटम आपके बैग में है। इसे लगाने के लिए बैग खोलें।"
                            )
                            isLowerLocked -> appStr(
                                "You hold VIP $activeVip. Older VIP $selectedLevel items are replaced and cannot be equipped.",
                                "आपके पास VIP $activeVip है। पुराने VIP $selectedLevel आइटम लॉक हैं और इक्विप नहीं हो सकते।"
                            )
                            else -> appStr(
                                "Unlock VIP $selectedLevel via recharge to automatically add this to your Bag (not sold in Shop).",
                                "VIP $selectedLevel अनलॉक होते ही यह आइटम सीधे आपके बैग में मिलेगा (शॉप में उपलब्ध नहीं है)।"
                            )
                        },
                        color = Color.White.copy(alpha = 0.82f),
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    when {
                        isActiveTier -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(50))
                                    .background(goldPillBrush)
                                    .clickable {
                                        previewSlot = null
                                        onOpenBackpack()
                                    }
                                    .padding(vertical = 11.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = appStr("Open Bag to Equip", "बैग में जाकर लगाएं"),
                                    color = Color(0xFF2B1A04),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                        isLowerLocked -> {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(50),
                                color = Color.White.copy(alpha = 0.08f)
                            ) {
                                Text(
                                    text = appStr("Lower Tier Disabled (VIP $activeVip)", "VIP $activeVip पर पुराना स्तर बंद है"),
                                    color = Color.White.copy(alpha = 0.65f),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 11.dp)
                                )
                            }
                        }
                        else -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(50))
                                    .background(goldPillBrush)
                                    .clickable {
                                        previewSlot = null
                                        onOpenWallet()
                                    }
                                    .padding(vertical = 11.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = appStr("Recharge to Unlock VIP $selectedLevel", "VIP $selectedLevel के लिए रिचार्ज करें"),
                                    color = Color(0xFF2B1A04),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Privilege detail dialog
    val openPriv = previewPrivilege
    if (openPriv != null) {
        val unlocked = selectedLevel >= openPriv.unlockVipLevel
        AlertDialog(
            onDismissRequest = { previewPrivilege = null },
            containerColor = Color(theme.bgMidHex),
            titleContentColor = goldAccent,
            textContentColor = Color.White.copy(alpha = 0.88f),
            title = {
                Text(text = openPriv.title, fontWeight = FontWeight.ExtraBold)
            },
            text = {
                Text(
                    text = if (unlocked) {
                        appStr(
                            "Included in VIP $selectedLevel (unlocked at VIP ${openPriv.unlockVipLevel}).",
                            "VIP $selectedLevel में शामिल है (VIP ${openPriv.unlockVipLevel} से अनलॉक)।"
                        )
                    } else {
                        appStr(
                            "Unlocks at VIP ${openPriv.unlockVipLevel} and above.",
                            "VIP ${openPriv.unlockVipLevel} और उससे ऊपर के स्तर पर अनलॉक होता है।"
                        )
                    }
                )
            },
            confirmButton = {
                TextButton(onClick = { previewPrivilege = null }) {
                    Text("OK", color = goldAccent, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    // Rules + VIP Badge / Entry Settings Help Dialog
    if (showHelpDialog) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            containerColor = Color(theme.bgMidHex),
            titleContentColor = goldAccent,
            textContentColor = Color.White.copy(alpha = 0.88f),
            title = {
                Text(appStr("Privileges VIP Guide", "VIP नियम व सेटिंग्स"), fontWeight = FontWeight.ExtraBold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = appStr(
                            "1. VIP items (Title, Avatar Frame, Chat Bubble, Entry Show, Gift Animation, Profile Card) are exclusive rewards shown only in your Bag—never sold in Shop.\n" +
                                "2. Only your current active VIP tier's items are kept and equippable in Bag (lower tiers cannot be equipped once upgraded).\n" +
                                "3. Unlock thresholds: VIP1 (100K), VIP2 (400K), VIP3 (800K), VIP4 (2.8M), VIP5 (6M), VIP6 (10M), VIP7 (Special Event).",
                            "1. सभी 6 VIP आइटम केवल आपके बैग में मिलते हैं (शॉप में नहीं बिकते)।\n" +
                                "2. जिस VIP स्तर पर आप हैं (जैसे VIP7), केवल उसी के आइटम बैग में दिखेंगे और इक्विप होंगे; पुराने VIP स्तर लॉक रहते हैं।\n" +
                                "3. VIP1 (100K), VIP2 (400K), VIP3 (800K), VIP4 (2.8M), VIP5 (6M), VIP6 (10M), VIP7 (Special Event)।"
                        ),
                        fontSize = 12.sp
                    )
                    if (activeVip > 0) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = appStr("Hide VIP badge in rooms", "रूम में VIP बैज छिपाएं"),
                                fontSize = 12.sp,
                                color = Color.White
                            )
                            Switch(
                                checked = profile.vipHideBadge,
                                onCheckedChange = { onUpdateVipSettings(it, null) },
                                colors = SwitchDefaults.colors(checkedTrackColor = accentPrimary)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showHelpDialog = false }) {
                    Text("Close", color = goldAccent, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun VipHeroStageBanner(
    theme: VipVisualTheme,
    activeVip: Int,
    selectedLevel: Int,
    onSelectLevel: (Int) -> Unit,
    onBack: () -> Unit,
    onOpenHelp: () -> Unit
) {
    val bannerTop = Color(theme.bannerTopHex)
    val bannerBottom = Color(theme.bannerBottomHex)
    val primary = Color(theme.primaryHex)
    val secondary = Color(theme.secondaryHex)
    val border = Color(theme.borderHex)
    val gold = Color(theme.goldAccentHex)

    val rowState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    LaunchedEffect(selectedLevel) {
        scope.launch {
            rowState.animateScrollToItem((selectedLevel - 1).coerceIn(0, 6))
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    listOf(bannerTop, bannerBottom, Color(theme.bgTopHex))
                )
            )
    ) {
        // Palace spotlight & architectural rays behind central VIP crest
        Canvas(modifier = Modifier.matchParentSize()) {
            val cx = size.width / 2f
            val cy = size.height * 0.42f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        primary.copy(alpha = 0.42f),
                        secondary.copy(alpha = 0.16f),
                        Color.Transparent
                    ),
                    center = Offset(cx, cy),
                    radius = size.width * 0.56f
                ),
                center = Offset(cx, cy),
                radius = size.width * 0.56f
            )
            // Grand palace archway lines
            drawCircle(
                color = gold.copy(alpha = 0.16f),
                radius = size.width * 0.36f,
                center = Offset(cx, cy),
                style = Stroke(width = 2.dp.toPx())
            )
            drawCircle(
                color = primary.copy(alpha = 0.22f),
                radius = size.width * 0.28f,
                center = Offset(cx, cy),
                style = Stroke(width = 1.dp.toPx())
            )
            // Curved horizontal tier arc
            val arcY = size.height * 0.72f
            val path = Path().apply {
                moveTo(0f, arcY + 12.dp.toPx())
                quadraticTo(cx, arcY - 22.dp.toPx(), size.width, arcY + 12.dp.toPx())
            }
            drawPath(
                path = path,
                brush = Brush.horizontalGradient(
                    listOf(Color.Transparent, gold.copy(alpha = 0.7f), Color.Transparent)
                ),
                style = Stroke(width = 1.6.dp.toPx())
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar: <   Privileges VIP   ?
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Text(
                    text = "Privileges VIP",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onOpenHelp) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                        contentDescription = "VIP Help",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Central Ornate Shield + Wings Emblem for VIP1..VIP7
            Box(
                modifier = Modifier
                    .size(width = 210.dp, height = 104.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    // Left & Right stylized metallic wings
                    listOf(-1f, 1f).forEach { dir ->
                        val wingPath = Path().apply {
                            moveTo(cx + dir * 32.dp.toPx(), cy + 6.dp.toPx())
                            cubicTo(
                                cx + dir * 74.dp.toPx(), cy - 42.dp.toPx(),
                                cx + dir * 102.dp.toPx(), cy - 16.dp.toPx(),
                                cx + dir * 92.dp.toPx(), cy + 12.dp.toPx()
                            )
                            cubicTo(
                                cx + dir * 76.dp.toPx(), cy + 28.dp.toPx(),
                                cx + dir * 48.dp.toPx(), cy + 24.dp.toPx(),
                                cx + dir * 24.dp.toPx(), cy + 20.dp.toPx()
                            )
                            close()
                        }
                        drawPath(
                            path = wingPath,
                            brush = Brush.linearGradient(listOf(gold, primary, secondary))
                        )
                        drawPath(
                            path = wingPath,
                            color = Color.White.copy(alpha = 0.45f),
                            style = Stroke(width = 1.dp.toPx())
                        )
                    }
                    // Diamond shield crest behind VIP pill
                    val shield = Path().apply {
                        moveTo(cx, 6.dp.toPx())
                        lineTo(cx + 42.dp.toPx(), cy - 8.dp.toPx())
                        lineTo(cx + 26.dp.toPx(), cy + 38.dp.toPx())
                        lineTo(cx, size.height - 6.dp.toPx())
                        lineTo(cx - 26.dp.toPx(), cy + 38.dp.toPx())
                        lineTo(cx - 42.dp.toPx(), cy - 8.dp.toPx())
                        close()
                    }
                    drawPath(
                        path = shield,
                        brush = Brush.verticalGradient(listOf(primary, bannerBottom, secondary))
                    )
                    drawPath(
                        path = shield,
                        color = gold,
                        style = Stroke(width = 1.8.dp.toPx())
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    val vipTitleUrl = VipCatalog.vipTitleUrlForLevel(selectedLevel)
                    if (!vipTitleUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = vipTitleUrl,
                            contentDescription = "VIP$selectedLevel",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .widthIn(max = 210.dp)
                                .height(82.dp)
                        )
                    } else {
                        Text(
                            text = "♛",
                            color = gold,
                            fontSize = 18.sp
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = bannerBottom.copy(alpha = 0.85f),
                            border = BorderStroke(1.2.dp, gold)
                        ) {
                            Text(
                                text = "VIP$selectedLevel",
                                color = Color.White,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Black,
                                fontStyle = FontStyle.Italic,
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Horizontal Selectable VIP1..VIP7 Node Row sitting along the curved track
            LazyRow(
                state = rowState,
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(26.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                itemsIndexed(VipCatalog.tierThemes) { _, t ->
                    val selected = t.level == selectedLevel
                    val owned = activeVip == t.level
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelectLevel(t.level) }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        if (selected) {
                            Text(
                                text = "▾",
                                color = gold,
                                fontSize = 14.sp,
                                lineHeight = 14.sp
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(gold.copy(alpha = 0.72f))
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "VIP${t.level}",
                            color = if (selected) Color.White else gold.copy(alpha = 0.65f),
                            fontSize = if (selected) 16.sp else 13.sp,
                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                            fontStyle = FontStyle.Italic
                        )
                        if (owned) {
                            Text(
                                text = "ACTIVE",
                                color = Color(0xFF86EFAC),
                                fontSize = 8.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Ornate V-shaped Metallic Divider + Crest Animal Badge sitting on top of Identification section
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(62.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val ridge = Path().apply {
                        moveTo(0f, size.height * 0.45f)
                        lineTo(cx - 56.dp.toPx(), size.height * 0.45f)
                        lineTo(cx, size.height * 0.85f)
                        lineTo(cx + 56.dp.toPx(), size.height * 0.45f)
                        lineTo(size.width, size.height * 0.45f)
                    }
                    drawPath(
                        path = ridge,
                        brush = Brush.horizontalGradient(listOf(primary, gold, primary)),
                        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(theme.badgeBgHex),
                    border = BorderStroke(1.4.dp, gold)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "♛", color = gold, fontSize = 13.sp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${theme.crestAnimalName} • VIP$selectedLevel",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VipSectionHeader(
    title: String,
    goldColor: Color,
    borderColor: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = "♛", color = goldColor, fontSize = 15.sp)
        Spacer(modifier = Modifier.width(10.dp))
        Box(
            modifier = Modifier
                .background(
                    Brush.horizontalGradient(
                        listOf(Color.Transparent, borderColor.copy(alpha = 0.25f), Color.Transparent)
                    ),
                    RoundedCornerShape(50)
                )
                .padding(horizontal = 14.dp, vertical = 4.dp)
        ) {
            Text(
                text = title,
                color = goldColor,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.3.sp
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Text(text = "♛", color = goldColor, fontSize = 15.sp)
    }
}

@Composable
private fun VipIdentificationCard(
    slot: VipAssetSlot,
    level: Int,
    theme: VipVisualTheme,
    remoteItem: R2CatalogItem?,
    profile: UserProfile,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(74.dp),
            contentAlignment = Alignment.Center
        ) {
            VipSlotAssetVisual(
                slot = slot,
                level = level,
                theme = theme,
                remoteItem = remoteItem,
                profile = profile,
                large = false
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = slot.title,
            color = Color.White.copy(alpha = 0.90f),
            fontSize = 11.sp,
            lineHeight = 14.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun VipSlotAssetVisual(
    slot: VipAssetSlot,
    level: Int,
    theme: VipVisualTheme,
    remoteItem: R2CatalogItem?,
    profile: UserProfile,
    large: Boolean
) {
    val context = LocalContext.current
    val remoteUrl = remoteItem?.url?.trim().orEmpty()
    val primary = Color(theme.primaryHex)
    val secondary = Color(theme.secondaryHex)
    val gold = Color(theme.goldAccentHex)

    if (remoteUrl.startsWith("http", ignoreCase = true)) {
        val isMp4 = remoteUrl.endsWith(".mp4", true) || remoteUrl.endsWith(".webm", true)
        val isSvga = remoteUrl.endsWith(".svga", true)
        when {
            slot == VipAssetSlot.AVATAR_FRAME -> {
                AvatarWithFrame(
                    name = profile.name.ifBlank { "VIP" },
                    avatarIndex = profile.avatarIndex,
                    svgaSource = remoteUrl,
                    size = if (large) 120.dp else 66.dp,
                    frameColors = listOf(primary, secondary),
                    avatarUrl = profile.avatarUrl
                )
            }
            isMp4 && large -> {
                Mp4GiftTexturePlayer(
                    mp4Source = remoteUrl,
                    fallbackEmoji = "👑",
                    modifier = Modifier.fillMaxSize(),
                    onFinished = {}
                )
            }
            isSvga -> {
                if (large) {
                    SvgaFrameView(
                        svgaSource = remoteUrl,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    SvgaStaticIcon(
                        svgaSource = remoteUrl,
                        fallbackEmoji = "👑",
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
            else -> {
                AsyncImage(
                    model = remoteUrl,
                    imageLoader = AuraFrameImageLoader.get(context),
                    contentDescription = slot.title,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(if (large) 10.dp else 2.dp)
                )
            }
        }
        return
    }

    // Crisp fallback visuals matching the 6 VIP slots when R2 subfolder doesn't have a file uploaded yet
    when (slot) {
        VipAssetSlot.VIP_TITLE -> {
            Surface(
                shape = RoundedCornerShape(50),
                color = Color(theme.badgeBgHex),
                border = BorderStroke(if (large) 1.8.dp else 1.2.dp, gold)
            ) {
                Box(
                    modifier = Modifier
                        .background(Brush.horizontalGradient(listOf(secondary, primary, secondary)))
                        .padding(
                            horizontal = if (large) 26.dp else 14.dp,
                            vertical = if (large) 9.dp else 4.dp
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "VIP$level",
                        color = Color.White,
                        fontSize = if (large) 20.sp else 12.sp,
                        fontWeight = FontWeight.Black,
                        fontStyle = FontStyle.Italic
                    )
                }
            }
        }
        VipAssetSlot.AVATAR_FRAME -> {
            AvatarWithFrame(
                name = profile.name.ifBlank { "VIP" },
                avatarIndex = profile.avatarIndex,
                svgaSource = VipCatalog.frameUrlForLevel(level),
                size = if (large) 122.dp else 66.dp,
                frameColors = listOf(primary, secondary),
                avatarUrl = profile.avatarUrl
            )
        }
        VipAssetSlot.CHAT_BUBBLE -> {
            Box(
                modifier = Modifier
                    .size(width = if (large) 170.dp else 78.dp, height = if (large) 78.dp else 44.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Brush.verticalGradient(listOf(primary.copy(alpha = 0.72f), secondary.copy(alpha = 0.90f))))
                    .border(1.4.dp, gold, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "VIP$level",
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = if (large) 15.sp else 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        VipAssetSlot.ENTRY_SHOW -> {
            Row(
                modifier = Modifier
                    .size(width = if (large) 210.dp else 88.dp, height = if (large) 50.dp else 28.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Brush.horizontalGradient(listOf(secondary, primary, Color.Transparent)))
                    .border(1.dp, gold, RoundedCornerShape(50))
                    .padding(horizontal = if (large) 14.dp else 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "♛", color = gold, fontSize = if (large) 15.sp else 10.sp)
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = if (large) "VIP$level Entry Show" else "Entry",
                    color = Color.White,
                    fontSize = if (large) 12.sp else 9.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }
        }
        VipAssetSlot.GIFT_ANIMATION -> {
            Row(
                modifier = Modifier
                    .size(width = if (large) 210.dp else 88.dp, height = if (large) 56.dp else 32.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Brush.horizontalGradient(listOf(primary, secondary.copy(alpha = 0.85f))))
                    .border(1.2.dp, gold, RoundedCornerShape(50))
                    .padding(horizontal = if (large) 10.dp else 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(if (large) 36.dp else 22.dp)
                        .clip(CircleShape)
                        .background(Color(theme.badgeBgHex))
                        .border(1.dp, gold, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "🎁", fontSize = if (large) 16.sp else 11.sp)
                }
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = if (large) "VIP$level Gift Anim" else "Gift",
                    color = Color.White,
                    fontSize = if (large) 12.sp else 9.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }
        }
        VipAssetSlot.PROFILE_CARD -> {
            Box(
                modifier = Modifier
                    .size(width = if (large) 140.dp else 56.dp, height = if (large) 145.dp else 62.dp)
                    .clip(RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp, bottomStart = 6.dp, bottomEnd = 6.dp))
                    .background(Brush.verticalGradient(listOf(Color(theme.bannerTopHex), Color(theme.bgBottomHex))))
                    .border(1.4.dp, gold, RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp, bottomStart = 6.dp, bottomEnd = 6.dp)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "♛", color = gold, fontSize = if (large) 20.sp else 12.sp)
                    Text(
                        text = "VIP$level",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = if (large) 13.sp else 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun VipPrivilegeGridCell(
    spec: VipPrivilegeSpec,
    unlocked: Boolean,
    theme: VipVisualTheme,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val gold = Color(theme.goldAccentHex)
    val iconVec = privilegeIconFor(spec.iconKey)

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 2.dp, vertical = 4.dp)
            .alpha(if (unlocked) 1f else 0.72f),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(
                    if (unlocked) {
                        Color(theme.badgeBgHex).copy(alpha = 0.92f)
                    } else {
                        Color.White.copy(alpha = 0.06f)
                    }
                )
                .border(
                    width = if (unlocked) 2.2.dp else 1.8.dp,
                    color = if (unlocked) Color(0xFFFACC15) else Color(0xFFA1A1AA).copy(alpha = 0.65f),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = iconVec,
                contentDescription = spec.title,
                tint = if (unlocked) gold else Color(0xFFD4D4D8).copy(alpha = 0.72f),
                modifier = Modifier.size(30.dp)
            )
        }
        Spacer(modifier = Modifier.height(7.dp))
        Text(
            text = spec.title,
            color = if (unlocked) Color.White else Color.White.copy(alpha = 0.72f),
            fontSize = 11.sp,
            lineHeight = 14.sp,
            fontWeight = if (unlocked) FontWeight.Medium else FontWeight.Normal,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private fun privilegeIconFor(key: String): ImageVector = when (key) {
    "priority" -> Icons.Rounded.FeaturedPlayList
    "gift" -> Icons.Rounded.CardGiftcard
    "emoji" -> Icons.Rounded.Mood
    "cake" -> Icons.Rounded.Cake
    "family" -> Icons.Rounded.Groups
    "discount" -> Icons.Rounded.LocalOffer
    "contact_block" -> Icons.Rounded.NoAccounts
    "incognito" -> Icons.Rounded.VisibilityOff
    "vehicle" -> Icons.Rounded.DirectionsCar
    "shield_ban" -> Icons.Rounded.Shield
    "shield_kick" -> Icons.Rounded.Security
    "nickname" -> Icons.Rounded.Badge
    "floating" -> Icons.Rounded.Slideshow
    "stranger_halo" -> Icons.Rounded.PersonOff
    "announce" -> Icons.Rounded.Campaign
    else -> Icons.Rounded.AutoAwesome
}

@Composable
private fun VipLatticePatternCanvas(
    lineColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val step = 28.dp.toPx()
        val half = step / 2f
        var y = 0f
        while (y < size.height + step) {
            var x = 0f
            while (x < size.width + step) {
                drawCircle(
                    color = lineColor,
                    radius = half * 0.48f,
                    center = Offset(x, y),
                    style = Stroke(width = 0.8.dp.toPx())
                )
                x += step
            }
            y += step
        }
    }
}

private fun formatCompactPts(pts: Long): String = when {
    pts >= 1_000_000L -> String.format(java.util.Locale.US, "%.1fM", pts / 1_000_000f)
    pts >= 1_000L -> String.format(java.util.Locale.US, "%.0fK", pts / 1_000f)
    else -> pts.toString()
}
