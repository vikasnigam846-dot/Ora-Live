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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.oralive.ora_live.data.LevelEntryShowTier
import com.oralive.ora_live.data.LevelIconBracket
import com.oralive.ora_live.data.ProfileStoreData
import com.oralive.ora_live.data.UserProfile
import com.oralive.ora_live.data.WealthLevelCatalog
import com.oralive.ora_live.data.appStr
import com.oralive.ora_live.ui.components.EntryPattiBackgroundLayer
import com.oralive.ora_live.ui.components.WealthLevelAssetGraphic
import com.oralive.ora_live.ui.components.WealthLevelBadge
import com.oralive.ora_live.ui.theme.AuraGold
import com.oralive.ora_live.ui.theme.AuraHorizontalBrush
import com.oralive.ora_live.ui.theme.AuraTheme

private val AuraGoldLight = Color(0xFFF6E27A)
private val AuraGoldDark = Color(0xFFAA771C)
private val RoyalBg = Color(0xFF0B0B0F)
private val RoyalCard = Color(0xFF17171F)
private val RoyalCardAlt = Color(0xFF1F1F2A)
private val RoyalBorder = Color(0xFF2A2A35)
private val RoyalMuted = Color(0xFFA8A8B3)

private enum class LevelPrivilegeModal {
    NONE,
    LEVEL_ICON,
    ENTRY_SHOW,
    EXCLUSIVE_SERVICE
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WealthLevelScreen(
    profile: UserProfile,
    onBack: () -> Unit,
    onOpenSupport: (() -> Unit)? = null
) {
    val colors = AuraTheme.colors
    val catalogRev = WealthLevelCatalog.catalogRevision

    LaunchedEffect(Unit) {
        ProfileStoreData.ensureRemoteCatalogLoaded()
    }

    val safeXp = profile.wealthXp.coerceAtLeast(0L)
    val currentLevel = WealthLevelCatalog.levelForXp(safeXp)
    val currentTier = WealthLevelCatalog.tierForLevel(currentLevel)
    val nextTier = WealthLevelCatalog.nextTierForLevel(currentLevel)
    val remainingXp = WealthLevelCatalog.remainingXpToNextLevel(safeXp)
    val progress = WealthLevelCatalog.progressFractionForXp(safeXp)

    val activeIconUrl = remember(currentLevel, catalogRev) {
        WealthLevelCatalog.iconUrlForLevel(currentLevel)
    }
    val activeEntryUrl = remember(currentLevel, catalogRev) {
        WealthLevelCatalog.entryShowUrlForLevel(currentLevel)
    }

    val iconBrackets = WealthLevelCatalog.iconBrackets
    val entryTiers = WealthLevelCatalog.entryShowTiers
    val allTiers = WealthLevelCatalog.tiers

    var activeModal by remember { mutableStateOf(LevelPrivilegeModal.NONE) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RoyalBg)
            .statusBarsPadding()
    ) {
        // Top Header Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(RoyalCard)
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = appStr("Back", "वापस"),
                    tint = Color.White
                )
            }
            Text(
                text = appStr("Wealth level", "वेल्थ लेवल"),
                color = Color.White,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.size(48.dp))
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(bottom = 28.dp)
        ) {
            // 1. Podium Stage + Wealth Value + Progress Bar (SS2)
            item(key = "podium_header") {
                WealthLevelPodiumHeader(
                    level = currentLevel,
                    wealthXp = safeXp,
                    remainingXp = remainingXp,
                    progress = progress,
                    isMax = nextTier == null,
                    iconUrl = activeIconUrl
                )
            }

            // 2. Privileges of Levels Grid (SS2)
            item(key = "privileges_section") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 16.dp)
                ) {
                    Text(
                        text = appStr("Privileges of Levels", "लेवल के विशेषाधिकार"),
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PrivilegeCard(
                            title = appStr("Level Icon", "लेवल आइकन"),
                            subtitle = appStr("Lv.1 Unlock", "Lv.1 पर खुलेगा"),
                            unlocked = currentLevel >= 1,
                            modifier = Modifier.weight(1f),
                            onClick = { activeModal = LevelPrivilegeModal.LEVEL_ICON }
                        ) {
                            WealthLevelBadge(level = currentLevel)
                        }

                        PrivilegeCard(
                            title = appStr("Entry Show", "एंट्री शो"),
                            subtitle = appStr("Lv.1 Unlock", "Lv.1 पर खुलेगा"),
                            unlocked = currentLevel >= 1,
                            modifier = Modifier.weight(1f),
                            onClick = { activeModal = LevelPrivilegeModal.ENTRY_SHOW }
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(26.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(
                                                Color(0xFF473714),
                                                AuraGold.copy(alpha = 0.55f),
                                                Color(0xFF1F1F2A)
                                            )
                                        )
                                    )
                                    .border(0.7.dp, AuraGold.copy(alpha = 0.6f), RoundedCornerShape(8.dp)),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                if (!activeEntryUrl.isNullOrBlank()) {
                                    EntryPattiBackgroundLayer(
                                        pattiUrl = activeEntryUrl,
                                        contentDescription = "Entry Show Preview",
                                        modifier = Modifier.matchParentSize()
                                    )
                                }
                                Row(
                                    modifier = Modifier.padding(horizontal = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.WorkspacePremium,
                                        contentDescription = null,
                                        tint = AuraGoldLight,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = if (currentLevel >= 1) "Lv.$currentLevel Show" else "Entry Patti",
                                        color = Color.White,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        PrivilegeCard(
                            title = appStr("Exclusive service", "एक्सक्लूसिव सेवा"),
                            subtitle = appStr("Lv.30 Unlock", "Lv.30 पर खुलेगा"),
                            unlocked = currentLevel >= WealthLevelCatalog.EXCLUSIVE_SERVICE_UNLOCK_LEVEL,
                            modifier = Modifier.weight(1f),
                            onClick = { activeModal = LevelPrivilegeModal.EXCLUSIVE_SERVICE }
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(AuraHorizontalBrush),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SupportAgent,
                                    contentDescription = "Exclusive Service",
                                    tint = colors.onGold,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PrivilegeCard(
                            title = appStr("Stay tuned", "जल्द आ रहा है"),
                            subtitle = appStr("More perks soon", "नए फीचर्स जल्द"),
                            unlocked = false,
                            modifier = Modifier.weight(1f),
                            onClick = {}
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MoreHoriz,
                                contentDescription = null,
                                tint = AuraGoldLight,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }

            // 3. Description of Levels (SS2)
            item(key = "description_section") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp)
                ) {
                    Text(
                        text = appStr("Description of Levels", "लेवल का विवरण"),
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = appStr(
                            "There are currently a total of 200 wealth levels. The behavior of consuming coins in the app will increase the wealth value, and the accumulated wealth value will increase the level to unlock the level privileges.",
                            "कुल 200 वेल्थ लेवल हैं। ऐप में कॉइन/डायमंड खर्च करने पर वेल्थ वैल्यू बढ़ती है, और संचित वेल्थ वैल्यू बढ़ने से आपका लेवल बढ़ता है और नए विशेषाधिकार अनलॉक होते हैं।"
                        ),
                        color = RoyalMuted,
                        fontSize = 13.sp,
                        lineHeight = 19.sp
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                }
            }

            // 4. Table Header Row (SS3)
            item(key = "table_header") {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp),
                    shape = RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp),
                    color = RoyalCardAlt,
                    border = BorderStroke(1.dp, RoyalBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = appStr("Wealth level", "वेल्थ लेवल"),
                            color = AuraGoldLight,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = appStr("Wealth value", "वेल्थ वैल्यू"),
                            color = AuraGoldLight,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1.25f),
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = appStr("Upgrading needs", "अपग्रेड के लिए"),
                            color = AuraGoldLight,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1.1f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // 5. Full Lv.0 to Lv.200 Progression Table (SS3–SS8, SS15–SS20)
            itemsIndexed(
                items = allTiers,
                key = { _, tier -> "tier_row_${tier.level}" }
            ) { index, tier ->
                val isCurrent = tier.level == currentTier.level
                val isLast = index == allTiers.lastIndex
                val rowBg = when {
                    isCurrent -> Color(0xFF282010)
                    index % 2 == 0 -> RoyalCard
                    else -> Color(0xFF13131A)
                }
                val bottomCorner = if (isLast) 14.dp else 0.dp

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp)
                        .clip(
                            RoundedCornerShape(
                                bottomStart = bottomCorner,
                                bottomEnd = bottomCorner
                            )
                        )
                        .background(rowBg)
                        .then(
                            if (isCurrent) {
                                Modifier.border(
                                    width = 1.dp,
                                    color = AuraGold.copy(alpha = 0.7f),
                                    shape = RoundedCornerShape(
                                        bottomStart = bottomCorner,
                                        bottomEnd = bottomCorner
                                    )
                                )
                            } else {
                                Modifier
                            }
                        )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (isCurrent) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(AuraGoldLight)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                            }
                            Text(
                                text = "Lv.${tier.level}",
                                color = if (isCurrent) AuraGoldLight else Color.White,
                                fontSize = 13.sp,
                                fontWeight = if (isCurrent) FontWeight.ExtraBold else FontWeight.Medium
                            )
                        }

                        Text(
                            text = tier.requiredXp.toString(),
                            color = if (isCurrent) Color.White else RoyalMuted,
                            fontSize = 13.sp,
                            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                            modifier = Modifier.weight(1.25f),
                            textAlign = TextAlign.Center
                        )

                        Text(
                            text = tier.upgradeNeed?.toString() ?: "—",
                            color = if (isCurrent) AuraGold else RoyalMuted,
                            fontSize = 13.sp,
                            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                            modifier = Modifier.weight(1.1f),
                            textAlign = TextAlign.Center
                        )
                    }
                    if (!isLast) {
                        HorizontalDivider(color = RoyalBorder.copy(alpha = 0.55f), thickness = 0.6.dp)
                    }
                }
            }
        }
    }

    // Privilege Modals (Level Icon, Entry Show, Exclusive Service)
    if (activeModal != LevelPrivilegeModal.NONE) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { activeModal = LevelPrivilegeModal.NONE },
            sheetState = sheetState,
            containerColor = RoyalCard,
            contentColor = Color.White,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            when (activeModal) {
                LevelPrivilegeModal.LEVEL_ICON -> LevelIconModalContent(
                    currentLevel = currentLevel,
                    brackets = iconBrackets,
                    onClose = { activeModal = LevelPrivilegeModal.NONE }
                )

                LevelPrivilegeModal.ENTRY_SHOW -> EntryShowModalContent(
                    currentLevel = currentLevel,
                    userName = profile.name.ifBlank { "Ora User" },
                    entryTiers = entryTiers,
                    onClose = { activeModal = LevelPrivilegeModal.NONE }
                )

                LevelPrivilegeModal.EXCLUSIVE_SERVICE -> ExclusiveServiceModalContent(
                    currentLevel = currentLevel,
                    onContactService = {
                        activeModal = LevelPrivilegeModal.NONE
                        onOpenSupport?.invoke()
                    },
                    onClose = { activeModal = LevelPrivilegeModal.NONE }
                )

                LevelPrivilegeModal.NONE -> Unit
            }
        }
    }
}

@Composable
private fun WealthLevelPodiumHeader(
    level: Int,
    wealthXp: Long,
    remainingXp: Long,
    progress: Float,
    isMax: Boolean,
    iconUrl: String?
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF1A140B),
                        Color(0xFF111118),
                        RoyalBg
                    )
                )
            )
            .padding(top = 12.dp, bottom = 14.dp)
    ) {
        // Spotlight beams + glowing podium pedestal
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(176.dp)
        ) {
            val w = size.width
            val h = size.height
            val cx = w / 2f

            // Subtle side stage spotlight cones
            val leftBeam = Path().apply {
                moveTo(w * 0.14f, 0f)
                lineTo(cx - w * 0.12f, h * 0.72f)
                lineTo(cx + w * 0.04f, h * 0.72f)
                lineTo(w * 0.28f, 0f)
                close()
            }
            val rightBeam = Path().apply {
                moveTo(w * 0.86f, 0f)
                lineTo(cx + w * 0.12f, h * 0.72f)
                lineTo(cx - w * 0.04f, h * 0.72f)
                lineTo(w * 0.72f, 0f)
                close()
            }
            drawPath(
                path = leftBeam,
                brush = Brush.verticalGradient(
                    listOf(AuraGold.copy(alpha = 0.16f), Color.Transparent)
                )
            )
            drawPath(
                path = rightBeam,
                brush = Brush.verticalGradient(
                    listOf(AuraGold.copy(alpha = 0.16f), Color.Transparent)
                )
            )

            // 3D stepped pedestal rings at bottom of emblem
            val ovalWidth = w * 0.56f
            val ovalLeft = (w - ovalWidth) / 2f
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(
                        AuraGold.copy(alpha = 0.28f),
                        Color(0xFF231D12),
                        Color.Transparent
                    ),
                    center = Offset(cx, h * 0.77f),
                    radius = ovalWidth * 0.55f
                ),
                topLeft = Offset(ovalLeft - 18f, h * 0.62f),
                size = Size(ovalWidth + 36f, h * 0.30f)
            )
            drawOval(
                brush = Brush.horizontalGradient(
                    listOf(AuraGoldDark, AuraGoldLight, AuraGoldDark)
                ),
                topLeft = Offset(ovalLeft, h * 0.67f),
                size = Size(ovalWidth, h * 0.18f),
                style = Stroke(width = 2.5f)
            )
            drawOval(
                brush = Brush.horizontalGradient(
                    listOf(AuraGoldDark.copy(alpha = 0.6f), AuraGoldLight.copy(alpha = 0.85f), AuraGoldDark.copy(alpha = 0.6f))
                ),
                topLeft = Offset(ovalLeft + 26f, h * 0.70f),
                size = Size(ovalWidth - 52f, h * 0.12f),
                style = Stroke(width = 1.6f)
            )
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier.size(92.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(86.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(
                                    AuraGoldLight.copy(alpha = 0.28f),
                                    Color(0xFF1D1810),
                                    Color.Transparent
                                )
                            )
                        )
                        .border(1.4.dp, AuraGold.copy(alpha = 0.65f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (!iconUrl.isNullOrBlank()) {
                        coil.compose.AsyncImage(
                            model = iconUrl,
                            imageLoader = remember(androidx.compose.ui.platform.LocalContext.current) {
                                com.oralive.ora_live.ui.components.AuraFrameImageLoader.get(
                                    androidx.compose.ui.platform.LocalContext.current
                                )
                            },
                            contentDescription = "Lv.$level Emblem",
                            contentScale = androidx.compose.ui.layout.ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxWidth(0.92f)
                                .height(34.dp)
                        )
                    } else {
                        Icon(
                            imageVector = if (level >= 1) Icons.Rounded.WorkspacePremium else Icons.Rounded.Shield,
                            contentDescription = "Lv.$level Crest",
                            tint = if (level >= 1) AuraGoldLight else Color(0xFFCBD5E1),
                            modifier = Modifier.size(48.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            WealthLevelBadge(level = level)
            Spacer(modifier = Modifier.height(14.dp))

            // Wealth value + Still need X to upgrade row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = appStr("Wealth value $wealthXp", "वेल्थ वैल्यू $wealthXp"),
                    color = Color.White,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (isMax) {
                        appStr("Max Level Unlocked!", "मैक्स लेवल अनलॉक!")
                    } else {
                        appStr("Still need $remainingXp to upgrade", "अपग्रेड के लिए $remainingXp बाकी")
                    },
                    color = RoyalMuted,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Progress bar with Gold Gradient & indicator dot
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(50))
                        .background(RoyalBorder)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress.coerceIn(0.02f, 1f))
                            .height(7.dp)
                            .clip(RoundedCornerShape(50))
                            .background(AuraHorizontalBrush)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(11.dp)
                        .clip(CircleShape)
                        .background(AuraGoldLight)
                        .border(1.5.dp, Color.White, CircleShape)
                )
            }
        }
    }
}

@Composable
private fun PrivilegeCard(
    title: String,
    subtitle: String,
    unlocked: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    previewContent: @Composable () -> Unit
) {
    Surface(
        modifier = modifier
            .height(132.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = RoyalCard,
        border = BorderStroke(
            width = 1.dp,
            color = if (unlocked) AuraGold.copy(alpha = 0.55f) else RoyalBorder
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                contentAlignment = Alignment.Center
            ) {
                previewContent()
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = title,
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    color = if (unlocked) AuraGoldLight else RoyalMuted,
                    fontSize = 10.5.sp,
                    fontWeight = if (unlocked) FontWeight.Bold else FontWeight.Normal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun LevelIconModalContent(
    currentLevel: Int,
    brackets: List<LevelIconBracket>,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp)
            .padding(bottom = 20.dp)
    ) {
        ModalHeader(
            title = appStr("Level Icon", "लेवल आइकन"),
            subtitle = appStr("Lv.1 Unlock", "Lv.1 से अनलॉक"),
            onClose = onClose
        )
        Spacer(modifier = Modifier.height(12.dp))
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .fillMaxWidth()
                .height(430.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(brackets, key = { it.label }) { bracket ->
                val isUnlocked = currentLevel >= bracket.minLevel
                val isCurrent = currentLevel in bracket.minLevel..bracket.maxLevel
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isCurrent) Color(0xFF282010) else RoyalCardAlt,
                    border = BorderStroke(
                        1.dp,
                        when {
                            isCurrent -> AuraGold
                            isUnlocked -> AuraGold.copy(alpha = 0.4f)
                            else -> RoyalBorder
                        }
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp, horizontal = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(40.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            val url = bracket.remoteAsset?.url
                            if (!url.isNullOrBlank()) {
                                Box(
                                    modifier = Modifier
                                        .width(108.dp)
                                        .height(34.dp),
                                    contentAlignment = Alignment.CenterEnd
                                ) {
                                    coil.compose.AsyncImage(
                                        model = url,
                                        imageLoader = remember(androidx.compose.ui.platform.LocalContext.current) {
                                            com.oralive.ora_live.ui.components.AuraFrameImageLoader.get(
                                                androidx.compose.ui.platform.LocalContext.current
                                            )
                                        },
                                        contentDescription = bracket.label,
                                        contentScale = androidx.compose.ui.layout.ContentScale.FillBounds,
                                        modifier = Modifier.matchParentSize()
                                    )
                                    Text(
                                        text = bracket.label,
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        modifier = Modifier.padding(start = 30.dp, end = 8.dp)
                                    )
                                }
                            } else {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = Color(0xFF262634),
                                    border = BorderStroke(
                                        1.dp,
                                        if (isUnlocked) AuraGold.copy(alpha = 0.7f) else RoyalBorder
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.WorkspacePremium,
                                            contentDescription = null,
                                            tint = if (isUnlocked) AuraGoldLight else RoyalMuted,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = bracket.label,
                                            color = if (isUnlocked) AuraGoldLight else Color.White,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = if (isUnlocked) Icons.Rounded.CheckCircle else Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = if (isUnlocked) Color(0xFF22C55E) else RoyalMuted,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = when {
                                    isCurrent -> appStr("Active Tier", "सक्रिय")
                                    isUnlocked -> appStr("Unlocked", "अनलॉक")
                                    else -> bracket.label
                                },
                                color = if (isUnlocked) Color(0xFF22C55E) else RoyalMuted,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EntryShowModalContent(
    currentLevel: Int,
    userName: String,
    entryTiers: List<LevelEntryShowTier>,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp)
            .padding(bottom = 20.dp)
    ) {
        ModalHeader(
            title = appStr("Entry Show", "एंट्री शो"),
            subtitle = appStr("Lv.1 Unlock • Auto upgrades by level", "Lv.1 से अनलॉक • लेवल के साथ अपग्रेड"),
            onClose = onClose
        )
        Spacer(modifier = Modifier.height(12.dp))
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .height(450.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(entryTiers.size, key = { entryTiers[it].unlockLevel }) { idx ->
                val tier = entryTiers[idx]
                val isUnlocked = currentLevel >= tier.unlockLevel
                val url = tier.remoteAsset?.url
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = RoyalCardAlt,
                    border = BorderStroke(
                        1.dp,
                        if (isUnlocked) AuraGold.copy(alpha = 0.65f) else RoyalBorder
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = tier.title,
                                color = if (isUnlocked) AuraGoldLight else Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (isUnlocked) Color(0xFF143523) else Color(0xFF272733)
                            ) {
                                Text(
                                    text = if (isUnlocked) appStr("Unlocked ✓", "अनलॉक ✓") else appStr("Locked", "लॉक"),
                                    color = if (isUnlocked) Color(0xFF22C55E) else RoyalMuted,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            Color(0xFF261D0D),
                                            Color(0xFF1B1B26),
                                            Color(0xFF14141B)
                                        )
                                    )
                                )
                                .border(0.8.dp, AuraGold.copy(alpha = 0.45f), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (!url.isNullOrBlank()) {
                                EntryPattiBackgroundLayer(
                                    pattiUrl = url,
                                    contentDescription = tier.title,
                                    modifier = Modifier.matchParentSize()
                                )
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                WealthLevelBadge(level = tier.unlockLevel, compact = true)
                                Text(
                                    text = userName,
                                    color = Color.White,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                Text(
                                    text = appStr("enters the room", "रूम में आए"),
                                    color = AuraGoldLight,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExclusiveServiceModalContent(
    currentLevel: Int,
    onContactService: () -> Unit,
    onClose: () -> Unit
) {
    val unlocked = currentLevel >= WealthLevelCatalog.EXCLUSIVE_SERVICE_UNLOCK_LEVEL
    val colors = AuraTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp)
            .padding(bottom = 26.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        ModalHeader(
            title = appStr("Exclusive service", "एक्सक्लूसिव सेवा"),
            subtitle = appStr("Lv.30 Unlock", "Lv.30 पर अनलॉक"),
            onClose = onClose
        )
        Spacer(modifier = Modifier.height(22.dp))
        Box(
            modifier = Modifier
                .size(74.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(AuraHorizontalBrush),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = colors.onGold,
                modifier = Modifier.size(38.dp)
            )
        }
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = if (unlocked) {
                appStr("VIP Priority Support Unlocked", "VIP प्राथमिकता सहायता अनलॉक है")
            } else {
                appStr(
                    "Reach Lv.30 to unlock dedicated customer care",
                    "समर्पित कस्टमर केयर के लिए Lv.30 तक पहुँचें"
                )
            },
            color = Color.White,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = appStr(
                "Personal concierge assistance for account security, top-up support, and special requests.",
                "अकाउंट सुरक्षा, टॉप-अप सहायता और विशेष अनुरोधों के लिए व्यक्तिगत सहायता।"
            ),
            color = RoyalMuted,
            fontSize = 12.5.sp,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(20.dp))
        Button(
            onClick = onContactService,
            enabled = unlocked,
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(
                containerColor = AuraGold,
                contentColor = Color(0xFF140D02),
                disabledContainerColor = RoyalBorder,
                disabledContentColor = RoyalMuted
            ),
            modifier = Modifier
                .fillMaxWidth(0.76f)
                .height(46.dp)
        ) {
            Text(
                text = if (unlocked) {
                    appStr("Contact service", "संपर्क करें")
                } else {
                    appStr("Unlock at Lv.30 (Current Lv.$currentLevel)", "Lv.30 पर खुलेगा")
                },
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun ModalHeader(
    title: String,
    subtitle: String,
    onClose: () -> Unit
) {
    Box(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                color = Color.White,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                color = AuraGoldLight,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }
        IconButton(
            onClick = onClose,
            modifier = Modifier.align(Alignment.CenterEnd)
        ) {
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = appStr("Close", "बंद करें"),
                tint = RoyalMuted
            )
        }
    }
}
