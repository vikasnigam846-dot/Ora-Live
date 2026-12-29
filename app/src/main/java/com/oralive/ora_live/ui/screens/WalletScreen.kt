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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.oralive.ora_live.data.ProfileStoreData
import com.oralive.ora_live.data.RechargePack
import com.oralive.ora_live.data.UserProfile
import com.oralive.ora_live.data.WalletTransaction
import com.oralive.ora_live.data.appStr
import com.oralive.ora_live.data.runtimeStr
import java.text.NumberFormat
import java.util.Locale

private val WalletBgBlack = Color(0xFF0B0B0F)
private val WalletCardDark = Color(0xFF17171F)
private val WalletSecondCard = Color(0xFF1F1F2A)
private val WalletBorder = Color(0xFF2A2A35)
private val WalletGoldLight = Color(0xFFF6E27A)
private val WalletGold = Color(0xFFD4AF37)
private val WalletGoldDark = Color(0xFFAA771C)
private val WalletOnGold = Color(0xFF140D02)
private val WalletTextGrey = Color(0xFFA8A8B3)
private val WalletGoldBrush = Brush.horizontalGradient(listOf(WalletGoldLight, WalletGold, WalletGoldDark))

private fun fmtWalletNum(value: Long): String = NumberFormat.getNumberInstance(Locale.US).format(value)

@Composable
fun WalletScreen(
    profile: UserProfile,
    transactions: List<WalletTransaction>,
    onBack: () -> Unit,
    onRechargePack: (RechargePack) -> Unit
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Recharge Diamonds, 1 = Details
    var selectedPack by remember {
        mutableStateOf(ProfileStoreData.rechargePacks.first())
    }
    var confirmDialogPack by remember { mutableStateOf<RechargePack?>(null) }
    var showRulesDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WalletBgBlack)
            .statusBarsPadding()
    ) {
        // Top Header: X   My Wallet
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(WalletCardDark)
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Close",
                    tint = Color.White
                )
            }
            Text(
                text = "My Wallet",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.size(48.dp))
        }

        // Balance Cards + Recharge Event Promo Banner
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(WalletBgBlack)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Diamond / Coin Balance Pill (Gold Gradient)
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { selectedTab = 1 },
                    shape = RoundedCornerShape(14.dp),
                    color = Color.Transparent,
                    border = BorderStroke(1.dp, WalletGoldLight.copy(alpha = 0.6f))
                ) {
                    Row(
                        modifier = Modifier
                            .background(WalletGoldBrush)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Diamond Details >",
                                color = WalletOnGold.copy(alpha = 0.82f),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "💎 ${fmtWalletNum(profile.diamonds.toLong())}",
                                color = WalletOnGold,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Noble Points Pill (Second Card + Gold Accent)
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { showRulesDialog = true },
                    shape = RoundedCornerShape(14.dp),
                    color = WalletSecondCard,
                    border = BorderStroke(1.dp, WalletGold.copy(alpha = 0.55f))
                ) {
                    Row(
                        modifier = Modifier
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Noble Points >",
                                color = WalletTextGrey,
                                fontSize = 10.sp
                            )
                            Text(
                                text = "👑 ${fmtWalletNum(profile.noblePoints)}",
                                color = WalletGoldLight,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Royal Black & Gold Recharge Event Banner
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = Color.Transparent,
                border = BorderStroke(1.dp, WalletGold.copy(alpha = 0.65f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(WalletCardDark, Color(0xFF28200D), WalletSecondCard)
                            )
                        )
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = WalletGoldLight,
                        modifier = Modifier.size(34.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Recharge Event • Noble VIP",
                            color = WalletGoldLight,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp
                        )
                        Text(
                            text = "Every Diamond recharged gives 1 Noble Point to unlock VIP1–VIP7!",
                            color = WalletTextGrey,
                            fontSize = 11.sp,
                            maxLines = 2
                        )
                    }
                }
            }
        }

        // Tabs Row: Recharge Diamonds  |  Transaction History   (?)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(WalletBgBlack)
                .padding(horizontal = 18.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable { selectedTab = 0 },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Recharge Diamonds",
                    color = if (selectedTab == 0) WalletGoldLight else WalletTextGrey,
                    fontWeight = if (selectedTab == 0) FontWeight.ExtraBold else FontWeight.Medium,
                    fontSize = 15.sp
                )
                if (selectedTab == 0) {
                    Spacer(modifier = Modifier.height(3.dp))
                    Box(
                        modifier = Modifier
                            .width(42.dp)
                            .height(3.dp)
                            .background(WalletGoldBrush, RoundedCornerShape(50))
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable { selectedTab = 1 },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Transaction History",
                    color = if (selectedTab == 1) WalletGoldLight else WalletTextGrey,
                    fontWeight = if (selectedTab == 1) FontWeight.ExtraBold else FontWeight.Medium,
                    fontSize = 15.sp
                )
                if (selectedTab == 1) {
                    Spacer(modifier = Modifier.height(3.dp))
                    Box(
                        modifier = Modifier
                            .width(42.dp)
                            .height(3.dp)
                            .background(WalletGoldBrush, RoundedCornerShape(50))
                    )
                }
            }

            IconButton(
                onClick = { showRulesDialog = true },
                modifier = Modifier.size(28.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                    contentDescription = "Help",
                    tint = WalletTextGrey,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // Dark Grey Packs Sheet Container (#17171F)
        Surface(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
            color = WalletCardDark,
            border = BorderStroke(1.dp, WalletBorder)
        ) {
            if (selectedTab == 0) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "GooglePay",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "The actual payment amount may fluctuate and will be based on the final amount paid",
                            color = WalletTextGrey,
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        )
                    }

                    // 3x3 Packs Grid (#1F1F2A cards + Gold Selection Border)
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(ProfileStoreData.rechargePacks, key = { it.id }) { pack ->
                            val isSelected = selectedPack.id == pack.id
                            val tierIndex = ProfileStoreData.rechargePacks.indexOf(pack)
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        selectedPack = pack
                                    },
                                shape = RoundedCornerShape(14.dp),
                                color = WalletSecondCard,
                                border = BorderStroke(
                                    width = if (isSelected) 1.8.dp else 1.dp,
                                    color = if (isSelected) WalletGoldLight else WalletBorder
                                )
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(46.dp)
                                            .clip(CircleShape)
                                            .background(
                                                Brush.radialGradient(
                                                    listOf(WalletGold.copy(alpha = 0.28f), Color.Transparent)
                                                )
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy((-6).dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            val gemCount = when {
                                                tierIndex >= 6 -> 3
                                                tierIndex >= 3 -> 2
                                                else -> 1
                                            }
                                            repeat(gemCount) { idx ->
                                                Icon(
                                                    imageVector = Icons.Rounded.Diamond,
                                                    contentDescription = null,
                                                    tint = if (idx % 2 == 0) WalletGoldLight else WalletGold,
                                                    modifier = Modifier.size(if (gemCount == 1) 28.dp else 22.dp)
                                                )
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = pack.diamonds.toString(),
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 15.sp,
                                        maxLines = 1
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .then(
                                                if (isSelected) {
                                                    Modifier.background(WalletGoldBrush)
                                                } else {
                                                    Modifier.background(Color(0xFF282834))
                                                }
                                            )
                                            .padding(vertical = 6.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = pack.priceLabel,
                                            color = if (isSelected) WalletOnGold else WalletGoldLight,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Bottom Bar: Balance + Gold Gradient Recharge Button
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(WalletCardDark)
                            .border(BorderStroke(0.8.dp, WalletBorder))
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(WalletSecondCard)
                                    .border(1.dp, WalletGold, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Diamond,
                                    contentDescription = null,
                                    tint = WalletGoldLight,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = fmtWalletNum(profile.diamonds.toLong()),
                                color = WalletGoldLight,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(WalletGoldBrush)
                                .clickable { confirmDialogPack = selectedPack }
                                .padding(horizontal = 36.dp, vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Recharge",
                                color = WalletOnGold,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            } else {
                // Transaction History Tab
                if (transactions.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .navigationBarsPadding()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ReceiptLong,
                            contentDescription = null,
                            tint = WalletTextGrey,
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = appStr("No transaction history yet", "अभी कोई इतिहास नहीं है"),
                            color = WalletTextGrey,
                            fontSize = 14.sp
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .navigationBarsPadding(),
                        contentPadding = PaddingValues(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(transactions, key = { it.id }) { tx ->
                            val isPositive = tx.amountDelta >= 0
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                color = WalletSecondCard,
                                border = BorderStroke(1.dp, WalletBorder)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = tx.title,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp
                                        )
                                        Text(
                                            text = tx.timeLabel,
                                            color = WalletTextGrey,
                                            fontSize = 11.sp
                                        )
                                    }
                                    Text(
                                        text = if (isPositive) "+${fmtWalletNum(tx.amountDelta.toLong())} 💎" else "${fmtWalletNum(tx.amountDelta.toLong())} 💎",
                                        color = if (isPositive) Color(0xFF22C55E) else Color(0xFFEF4444),
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 14.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    val confirmPack = confirmDialogPack
    if (confirmPack != null) {
        AlertDialog(
            onDismissRequest = { confirmDialogPack = null },
            containerColor = WalletCardDark,
            titleContentColor = Color.White,
            textContentColor = WalletTextGrey,
            title = {
                Text("Confirm Recharge", fontWeight = FontWeight.ExtraBold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Recharge ${fmtWalletNum(confirmPack.diamonds.toLong())} Diamonds for ${confirmPack.priceLabel}?")
                    Text(
                        text = "+${fmtWalletNum(confirmPack.diamonds.toLong() * ProfileStoreData.NOBLE_POINTS_PER_DIAMOND)} Noble Points will also be added toward VIP!",
                        color = WalletGoldLight,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onRechargePack(confirmPack)
                        confirmDialogPack = null
                        Toast.makeText(
                            context,
                            runtimeStr(
                                "${fmtWalletNum(confirmPack.diamonds.toLong())} Diamonds added!",
                                "${fmtWalletNum(confirmPack.diamonds.toLong())} डायमंड जुड़ गए!"
                            ),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                ) {
                    Text("Confirm", color = WalletGoldLight, fontWeight = FontWeight.ExtraBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDialogPack = null }) {
                    Text("Cancel", color = WalletTextGrey)
                }
            }
        )
    }

    if (showRulesDialog) {
        AlertDialog(
            onDismissRequest = { showRulesDialog = false },
            containerColor = WalletCardDark,
            titleContentColor = Color.White,
            textContentColor = WalletTextGrey,
            title = { Text("Recharge & Noble Points", fontWeight = FontWeight.ExtraBold) },
            text = {
                Text(
                    "Each Diamond recharged adds 1 Noble Point automatically. Crossing VIP thresholds (165,000 for VIP1 up to 12,000,000 for VIP7) unlocks Noble perks & frames immediately!",
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                TextButton(onClick = { showRulesDialog = false }) {
                    Text("OK", color = WalletGoldLight, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}
