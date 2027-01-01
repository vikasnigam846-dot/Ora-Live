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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Backpack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.oralive.ora_live.data.ProfileStoreData
import com.oralive.ora_live.data.ShopCategory
import com.oralive.ora_live.data.ShopItem
import com.oralive.ora_live.data.UserProfile
import com.oralive.ora_live.data.VipCatalog
import com.oralive.ora_live.data.appStr
import com.oralive.ora_live.data.runtimeStr
import com.oralive.ora_live.ui.components.AuraBackground
import com.oralive.ora_live.ui.components.AuraGradientButton
import com.oralive.ora_live.ui.components.AvatarWithFrame
import com.oralive.ora_live.ui.components.GlassCard
import com.oralive.ora_live.ui.components.ShopItemVisualPreview
import com.oralive.ora_live.ui.theme.AuraHorizontalBrush
import com.oralive.ora_live.ui.theme.AuraTheme

@Composable
fun BackpackScreen(
    profile: UserProfile,
    ownedItemIds: Set<String>,
    onBack: () -> Unit,
    onEquipItem: (ShopItem) -> Unit,
    onEquipFrame: (String) -> Unit = {},
    onOpenShop: () -> Unit
) {
    val colors = AuraTheme.colors
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        ProfileStoreData.ensureRemoteCatalogLoaded()
    }
    var selectedCategory by remember { mutableStateOf(ShopCategory.FRAME) }
    val activeVip = profile.vipLevel.coerceIn(0, VipCatalog.MAX_VIP_LEVEL)
    val catalogRev = ProfileStoreData.catalogRevision + VipCatalog.catalogRevision

    LaunchedEffect(Unit) {
        ProfileStoreData.ensureRemoteCatalogLoaded()
    }

    val ownedFrames = remember(ownedItemIds, selectedCategory, catalogRev, activeVip) {
        if (selectedCategory == ShopCategory.FRAME) {
            val nonVipOwned = ProfileStoreData.frames.filter {
                ownedItemIds.contains(it.id) && it.vipLevel == 0 && !VipCatalog.isVipAssetId(it.id)
            }
            val activeVipFrame = VipCatalog.activeTierFrameItem(activeVip)
            listOfNotNull(activeVipFrame) + nonVipOwned
        } else {
            emptyList()
        }
    }
    val ownedInCategory = remember(ownedItemIds, selectedCategory, catalogRev, activeVip) {
        val nonVipOwned = ProfileStoreData.shopItems.filter {
            it.category == selectedCategory &&
                ownedItemIds.contains(it.id) &&
                !VipCatalog.isVipAssetId(it.id)
        }
        val activeVipItems = VipCatalog.activeTierBackpackItems(activeVip)
            .filter { it.category == selectedCategory }
        (activeVipItems + nonVipOwned).distinctBy { it.id }
    }
    val isEmptyCategory = if (selectedCategory == ShopCategory.FRAME) {
        ownedFrames.isEmpty()
    } else {
        ownedInCategory.isEmpty()
    }

    AuraBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(42.dp)
                        .background(colors.cardBackground, CircleShape)
                        .border(1.dp, colors.cardBorder, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = colors.textPrimary
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Backpack",
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.textPrimary
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Same 5 Tabs
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ShopCategory.entries) { category ->
                    val isSelected = category == selectedCategory
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { selectedCategory = category },
                        shape = RoundedCornerShape(50),
                        color = if (isSelected) Color.Transparent else colors.statContainerBackground,
                        border = if (isSelected) null else BorderStroke(1.dp, colors.cardBorder)
                    ) {
                        Box(
                            modifier = if (isSelected) {
                                Modifier.background(AuraHorizontalBrush, RoundedCornerShape(50))
                            } else {
                                Modifier
                            }
                        ) {
                            Text(
                                text = category.label,
                                color = if (isSelected) colors.onGold else colors.textSecondary,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 15.dp, vertical = 9.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (isEmptyCategory) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(86.dp)
                            .background(colors.statContainerBackground, CircleShape)
                            .border(1.dp, colors.cardBorder, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Backpack,
                            contentDescription = null,
                            tint = colors.accentPurple,
                            modifier = Modifier.size(40.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = if (selectedCategory == ShopCategory.PROFILE_CARD || selectedCategory == ShopCategory.VIP_TITLE) {
                            appStr(
                                "Unlock an active VIP tier to receive your exclusive ${selectedCategory.label} here.",
                                "सक्रिय VIP स्तर होने पर ${selectedCategory.label} सीधे यहां बैग में दिखेगा।"
                            )
                        } else {
                            appStr(
                                "Your backpack is empty. Get items from the Shop!",
                                "बैकपैक खाली है, शॉप से कुछ खरीदें"
                            )
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary,
                        textAlign = TextAlign.Center
                    )
                    if (selectedCategory != ShopCategory.PROFILE_CARD && selectedCategory != ShopCategory.VIP_TITLE) {
                        Spacer(modifier = Modifier.height(18.dp))
                        AuraGradientButton(
                            text = appStr("Go to Shop", "शॉप पर जाएं"),
                            onClick = onOpenShop,
                            modifier = Modifier.width(200.dp)
                        )
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 18.dp)
                ) {
                    if (selectedCategory == ShopCategory.FRAME) {
                        items(ownedFrames, key = { it.id }) { frame ->
                            val isEquipped = profile.equippedFrameId == frame.id
                            val frameColors = frame.colorHexList.map { Color(it) }
                            val toggleFrame = {
                                onEquipFrame(frame.id)
                                Toast.makeText(
                                    context,
                                    if (isEquipped) {
                                        runtimeStr(
                                            "${frame.name} unequipped",
                                            "${frame.name} हटा दिया गया"
                                        )
                                    } else {
                                        runtimeStr(
                                            "${frame.name} equipped on your profile!",
                                            "${frame.name} प्रोफ़ाइल पर लग गया!"
                                        )
                                    },
                                    Toast.LENGTH_SHORT
                                ).show()
                            }

                            GlassCard(
                                modifier = Modifier.clickable { toggleFrame() },
                                cornerRadius = 18.dp,
                                contentPadding = PaddingValues(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(126.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    AvatarWithFrame(
                                        name = profile.name.ifBlank { "Aura" },
                                        avatarIndex = profile.avatarIndex,
                                        svgaSource = frame.svgaUrl,
                                        size = 110.dp,
                                        frameColors = frameColors,
                                        showRadialGlow = true,
                                        avatarUrl = profile.avatarUrl
                                    )
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                Text(
                                    text = frame.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.textPrimary,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                if (isEquipped) {
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(50))
                                            .clickable { toggleFrame() },
                                        shape = RoundedCornerShape(50),
                                        color = colors.statContainerBackground,
                                        border = BorderStroke(1.dp, colors.accentPink)
                                    ) {
                                        Text(
                                            text = appStr("Equipped ✓", "लगा हुआ ✓"),
                                            color = colors.accentPink,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(vertical = 8.dp)
                                        )
                                    }
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(50))
                                            .background(AuraHorizontalBrush)
                                            .clickable { toggleFrame() }
                                            .padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = appStr("Equip", "लगाएं"),
                                            color = colors.onGold,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        items(ownedInCategory, key = { it.id }) { item ->
                        val isEquipped = when (item.category) {
                            ShopCategory.FRAME -> profile.equippedFrameId == item.id
                            ShopCategory.ENTRY -> profile.equippedEntryId == item.id
                            ShopCategory.ENTRY_EFFECT -> profile.equippedEntryEffectId == item.id
                            ShopCategory.CHAT_BUBBLE -> profile.equippedBubbleId == item.id
                            ShopCategory.SPECIAL_UID -> profile.uid == item.previewLabel
                            ShopCategory.GIFT_PATTI -> profile.equippedGiftPattiId == item.id
                            ShopCategory.PROFILE_CARD -> profile.equippedProfileCardId == item.id
                            ShopCategory.VIP_TITLE -> profile.equippedVipTitleId == item.id
                            ShopCategory.PROP -> false
                        }
                        val itemColors = item.colorHexList.map { Color(it) }

                        GlassCard(
                            cornerRadius = 18.dp,
                            contentPadding = PaddingValues(12.dp)
                        ) {
                            ShopItemVisualPreview(
                                category = item.category,
                                emoji = item.emoji,
                                previewLabel = item.previewLabel,
                                itemColors = itemColors,
                                userName = profile.name.ifBlank { "Aura" },
                                avatarIndex = profile.avatarIndex,
                                frameAssetName = item.frameAssetName
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = item.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.textPrimary,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            if (item.category == ShopCategory.PROP) {
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(50))
                                        .clickable {
                                            Toast.makeText(
                                                context,
                                                runtimeStr(
                                                    "${item.name} is ready to send in a room!",
                                                    "${item.name} रूम में भेजने के लिए तैयार है!"
                                                ),
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        },
                                    shape = RoundedCornerShape(50),
                                    color = colors.statContainerBackground,
                                    border = BorderStroke(1.dp, colors.cardBorder)
                                ) {
                                    Text(
                                        text = appStr("Ready in Room", "रूम में तैयार"),
                                        color = colors.accentPink,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(vertical = 8.dp)
                                    )
                                }
                            } else if (isEquipped) {
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(50))
                                        .clickable {
                                            onEquipItem(item)
                                            Toast.makeText(
                                                context,
                                                runtimeStr(
                                                    "${item.name} unequipped",
                                                    "${item.name} हटा दिया गया"
                                                ),
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        },
                                    shape = RoundedCornerShape(50),
                                    color = colors.statContainerBackground,
                                    border = BorderStroke(1.dp, colors.accentPink)
                                ) {
                                    Text(
                                        text = appStr("Equipped ✓", "लगा हुआ ✓"),
                                        color = colors.accentPink,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(vertical = 8.dp)
                                    )
                                }
                            } else {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(50))
                                        .background(AuraHorizontalBrush)
                                        .clickable {
                                            onEquipItem(item)
                                            Toast.makeText(
                                                context,
                                                runtimeStr(
                                                    "${item.name} equipped!",
                                                    "${item.name} लग गया!"
                                                ),
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = appStr("Equip", "लगाएं"),
                                        color = colors.onGold,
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
    }
}
