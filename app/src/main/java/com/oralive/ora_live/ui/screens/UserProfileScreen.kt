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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.PersonAddAlt1
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import java.util.Locale
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.oralive.ora_live.data.DiscoverUser
import com.oralive.ora_live.data.FirebaseRoomRepository
import com.oralive.ora_live.data.RelationshipRequest
import com.oralive.ora_live.data.MomentPost
import com.oralive.ora_live.data.ProfileStoreData
import com.oralive.ora_live.data.RoomCatalog
import com.oralive.ora_live.data.RoomGift
import com.oralive.ora_live.data.RoomGiftCatalog
import com.oralive.ora_live.data.TopGifterEntry
import com.oralive.ora_live.data.UserProfileWallData
import com.oralive.ora_live.data.appStr
import com.oralive.ora_live.ui.components.AuraGlassButton
import com.oralive.ora_live.ui.components.AuraGradientButton
import com.oralive.ora_live.ui.components.AvatarWithFrame
import com.oralive.ora_live.ui.components.GiftThumbIcon
import com.oralive.ora_live.ui.theme.AuraPink
import com.oralive.ora_live.ui.theme.AuraTheme
import com.oralive.ora_live.ui.components.VerifiedBadge
import androidx.compose.foundation.basicMarquee

private val WallGold = Color(0xFFD4AF37)
private val WallBrightGold = Color(0xFFFACC15)
private val WallOliveTop = Color(0xFF282412)
private val WallOliveMid = Color(0xFF19170B)
private val WallOliveBottom = Color(0xFF0E0D06)
private val WallGlassFill = Color(0x14FFFFFF)
private val WallCardFill = Color(0xFF201D0F)
private val WallBorderSoft = Color(0x33D4AF37)

private data class WallBadgeItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accent: Color,
    val unlocked: Boolean
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserProfileScreen(
    user: DiscoverUser,
    wallData: UserProfileWallData?,
    isMe: Boolean,
    isFollowing: Boolean,
    isUploadingCover: Boolean = false,
    userMoments: List<MomentPost> = emptyList(),
    hasRoom: Boolean = false,
    onBack: () -> Unit,
    onToggleFollow: () -> Unit,
    onMessageClick: () -> Unit,
    onChangeCoverPhoto: () -> Unit = {},
    onOpenFamily: (String?) -> Unit = {},
    onOpenGifterProfile: (String) -> Unit = {},
    myDiamondBalance: Int = 0,
    pendingRelationshipRequests: List<RelationshipRequest> = emptyList(),
    demoPartners: Map<String, com.oralive.ora_live.data.RelationshipDemoStore.DemoPartner> = emptyMap(),
    autoOpenCoupleSheet: Boolean = false,
    onAutoOpenCoupleSheetConsumed: () -> Unit = {},
    onResolveUser: suspend (String) -> FirebaseRoomRepository.PartnerChatMeta? = { null },
    onSendRelationshipRequest: suspend (String, String) -> String = { _, _ -> "ERROR" },
    onRespondRelationshipRequest: suspend (String, Boolean) -> Boolean = { _, _ -> false },
    onRemoveCp: suspend () -> Boolean = { false },
    onClearDemoCp: () -> Unit = {},
    onStartDemo: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val colors = AuraTheme.colors
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = About me, 1 = Trends
    var showAllGiftersSheet by remember { mutableStateOf(false) }
    val relScope = rememberCoroutineScope()
    var relSheetType by remember { mutableStateOf<String?>(null) }
    var respondingRequestId by remember { mutableStateOf<String?>(null) }
    var showRemoveCpConfirm by remember { mutableStateOf(false) }
    var isRemovingCp by remember { mutableStateOf(false) }
    LaunchedEffect(autoOpenCoupleSheet, isMe) {
        if (autoOpenCoupleSheet && isMe) {
            relSheetType = "COUPLE"
            onAutoOpenCoupleSheetConsumed()
        }
    }
    val relationshipConfirmedMessage =
        appStr("Relationship confirmed!", "रिलेशनशिप कन्फर्म हो गया!")
    val relationshipConfirmFailureMessage =
        appStr("Could not confirm. Try again.", "कन्फर्म नहीं हो सका। फिर कोशिश करें।")
    val demoRequestDeclinedMessage =
        appStr("Demo request declined.", "Demo रिक्वेस्ट रिजेक्ट हो गई।")
    val requestDeclinedMessage =
        appStr("Request declined.", "रिक्वेस्ट रिजेक्ट हो गई।")
    val relationshipDeclineFailureMessage =
        appStr("Could not decline. Try again.", "रिजेक्ट नहीं हो सका। फिर कोशिश करें।")

    val displayName = wallData?.name?.ifBlank { null } ?: user.name.ifBlank { "Ora User" }
    val displayUid = wallData?.uid?.ifBlank { null } ?: user.uid
    val displayAvatarUrl = wallData?.avatarUrl?.ifBlank { null } ?: user.avatarUrl
    val displayCoverUrl = wallData?.coverUrl.orEmpty()
    val displayBio = wallData?.bio?.ifBlank { null }
        ?: user.bio.takeIf { it.isNotBlank() && !it.startsWith("UID:") }
        ?: appStr("This user has not written a bio yet.", "इस यूज़र ने अभी बायो नहीं लिखा है।")
    val displayFrameId = wallData?.equippedFrameId ?: user.equippedFrameId
    val displayFrameSvga = remember(displayFrameId) {
        ProfileStoreData.frameAssetForId(displayFrameId)
    }
    fun demoPartnerFor(type: String): Triple<String, String, String> {
        val d = demoPartners[type]
        return Triple(d?.name.orEmpty(), d?.avatarUrl.orEmpty(), d?.uid.orEmpty())
    }
    val coupleName = wallData?.cpPartnerName.orEmpty().ifBlank { demoPartnerFor("COUPLE").first }
    val coupleAvatarUrl = wallData?.cpPartnerAvatarUrl.orEmpty().ifBlank { demoPartnerFor("COUPLE").second }
    val coupleUid = wallData?.cpPartnerUid.orEmpty().ifBlank { demoPartnerFor("COUPLE").third }
    val hasCp = wallData?.cpPartnerUid.orEmpty().isNotBlank() ||
        wallData?.cpPartnerName.orEmpty().isNotBlank() ||
        demoPartners.containsKey("COUPLE") ||
        pendingRelationshipRequests.any { it.type.trim().uppercase() == "COUPLE" }
    val cpRemovedMessage = appStr("CP removed.", "CP हटा दिया गया।")
    val cpRemoveFailedMessage = appStr(
        "Could not remove CP. Try again.",
        "CP नहीं हटा सका। फिर कोशिश करें।"
    )
    fun requestRemoveCp() {
        if (isRemovingCp) return
        relScope.launch {
            isRemovingCp = true
            val hadDemoCp = demoPartners.containsKey("COUPLE") ||
                pendingRelationshipRequests.any {
                    it.id.startsWith("demo_") && it.type.trim().uppercase() == "COUPLE"
                }
            val removedRemote = onRemoveCp()
            onClearDemoCp()
            isRemovingCp = false
            showRemoveCpConfirm = false
            relSheetType = null
            Toast.makeText(
                context,
                if (removedRemote || hadDemoCp) {
                    cpRemovedMessage
                } else {
                    cpRemoveFailedMessage
                },
                Toast.LENGTH_SHORT
            ).show()
        }
    }
    val friendName = wallData?.friendPartnerName.orEmpty().ifBlank { demoPartnerFor("FRIEND").first }
    val friendAvatarUrl = wallData?.friendPartnerAvatarUrl.orEmpty().ifBlank { demoPartnerFor("FRIEND").second }
    val friendUid = wallData?.friendPartnerUid.orEmpty().ifBlank { demoPartnerFor("FRIEND").third }
    val brotherName = wallData?.brotherPartnerName.orEmpty().ifBlank { demoPartnerFor("BROTHER").first }
    val brotherAvatarUrl = wallData?.brotherPartnerAvatarUrl.orEmpty().ifBlank { demoPartnerFor("BROTHER").second }
    val brotherUid = wallData?.brotherPartnerUid.orEmpty().ifBlank { demoPartnerFor("BROTHER").third }
    val sisterName = wallData?.sisterPartnerName.orEmpty().ifBlank { demoPartnerFor("SISTER").first }
    val sisterAvatarUrl = wallData?.sisterPartnerAvatarUrl.orEmpty().ifBlank { demoPartnerFor("SISTER").second }
    val sisterUid = wallData?.sisterPartnerUid.orEmpty().ifBlank { demoPartnerFor("SISTER").third }
    val displayCountry = wallData?.country.orEmpty()
    val displayLevel = (wallData?.level ?: 1).coerceAtLeast(1)
    val displayVipLevel = wallData?.vipLevel ?: 0
    val followCount = wallData?.followCount ?: user.followingCount
    val fansCount = (wallData?.fansCount ?: user.followersCount) + if (!isMe && isFollowing) 1 else 0
    val wealthCount = wallData?.wealthXp ?: 0L
    val charmCount = wallData?.charmTotal ?: 0L
    val receivedGifts = wallData?.receivedGifts ?: emptyMap()
    val topGifters = wallData?.topGifters ?: emptyList()

    val catalogGifts = remember(RoomGiftCatalog.catalogRevision) {
        RoomGiftCatalog.visibleGifts()
    }
    val collectedCount = remember(catalogGifts, receivedGifts) {
        catalogGifts.count { (receivedGifts[it.id] ?: 0) > 0 }
    }

    val badges = remember(
        displayLevel,
        displayVipLevel,
        charmCount,
        collectedCount,
        wallData?.familyName,
        hasRoom,
        topGifters.size
    ) {
        listOf(
            WallBadgeItem(
                id = "badge_wealth",
                title = "Wealth Lv.$displayLevel",
                subtitle = "Level Progress",
                icon = Icons.Rounded.Star,
                accent = WallBrightGold,
                unlocked = displayLevel >= 1
            ),
            WallBadgeItem(
                id = "badge_vip",
                title = if (displayVipLevel > 0) "VIP $displayVipLevel" else "Royal VIP",
                subtitle = if (displayVipLevel > 0) "Active Tier" else "Get VIP",
                icon = Icons.Rounded.AutoAwesome,
                accent = Color(0xFFF59E0B),
                unlocked = displayVipLevel > 0
            ),
            WallBadgeItem(
                id = "badge_charm",
                title = "Charm Star",
                subtitle = if (charmCount > 0) "${RoomCatalog.formatCompactCount(charmCount)} Charm" else "Receive Gifts",
                icon = Icons.Rounded.Favorite,
                accent = Color(0xFFEC4899),
                unlocked = charmCount > 0L
            ),
            WallBadgeItem(
                id = "badge_collector",
                title = "Gift Collector",
                subtitle = "$collectedCount Gifts",
                icon = Icons.Rounded.CardGiftcard,
                accent = Color(0xFFA855F7),
                unlocked = collectedCount > 0
            ),
            WallBadgeItem(
                id = "badge_family",
                title = "Family Honor",
                subtitle = wallData?.familyName?.ifBlank { "Join Family" } ?: "Join Family",
                icon = Icons.Rounded.Groups,
                accent = Color(0xFF38BDF8),
                unlocked = !wallData?.familyName.isNullOrBlank()
            ),
            WallBadgeItem(
                id = "badge_host",
                title = "Room Host",
                subtitle = if (hasRoom) "Room Owner" else "Create Room",
                icon = Icons.Rounded.Home,
                accent = Color(0xFF22C55E),
                unlocked = hasRoom || topGifters.isNotEmpty()
            )
        )
    }

    Scaffold(
        containerColor = WallOliveBottom,
        bottomBar = {
            if (!isMe) {
                Surface(
                    color = Color(0xEE141208),
                    border = BorderStroke(0.6.dp, WallBorderSoft)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (isFollowing) {
                            AuraGlassButton(
                                text = "Following",
                                onClick = onToggleFollow,
                                modifier = Modifier.weight(1f),
                                borderColor = WallGold.copy(alpha = 0.5f),
                                contentColor = Color.White,
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = WallBrightGold,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            )
                        } else {
                            AuraGradientButton(
                                text = "Follow",
                                onClick = onToggleFollow,
                                modifier = Modifier.weight(1f),
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.PersonAddAlt1,
                                        contentDescription = null,
                                        tint = colors.onGradient,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            )
                        }

                        AuraGradientButton(
                            text = "Message",
                            onClick = onMessageClick,
                            modifier = Modifier.weight(1f),
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.ChatBubbleOutline,
                                    contentDescription = null,
                                    tint = colors.onGradient,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(WallOliveTop, WallOliveMid, WallOliveBottom)
                    )
                )
                .padding(bottom = innerPadding.calculateBottomPadding())
                .verticalScroll(rememberScrollState())
        ) {
            // 1. Top Wall / Cover Photo Section
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
            ) {
                if (displayCoverUrl.isNotBlank()) {
                    AsyncImage(
                        model = displayCoverUrl,
                        contentDescription = "Profile Wall",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        Color(0xFF450A0A),
                                        Color(0xFF7F1D1D),
                                        Color(0xFF1E1B0C)
                                    )
                                )
                            )
                    ) {
                        Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PhotoCamera,
                                contentDescription = null,
                                tint = WallBrightGold.copy(alpha = 0.45f),
                                modifier = Modifier.size(34.dp)
                            )
                            if (isMe) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = appStr("Tap top-right to set Wall photo", "वॉल फोटो सेट करने के लिए ऊपर दाईं ओर टैप करें"),
                                    color = Color.White.copy(alpha = 0.72f),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }

                // Bottom fade into the curved dark-olive profile sheet
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(90.dp)
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color(0xCC19170B))
                            )
                        )
                )

                // Top Bar inside Cover
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.45f))
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (isMe) {
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable(enabled = !isUploadingCover, onClick = onChangeCoverPhoto),
                                shape = RoundedCornerShape(50),
                                color = Color.Black.copy(alpha = 0.56f),
                                border = BorderStroke(0.9.dp, WallGold.copy(alpha = 0.65f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (isUploadingCover) {
                                        CircularProgressIndicator(
                                            color = WallBrightGold,
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Rounded.Edit,
                                            contentDescription = "Set Wall",
                                            tint = WallBrightGold,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = if (isUploadingCover) "Uploading..." else appStr("Set Wall", "वॉल सेट करें"),
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.Black.copy(alpha = 0.48f)
                        ) {
                            Text(
                                text = if (displayCoverUrl.isNotBlank()) "1/1" else "0/1",
                                color = Color.White.copy(alpha = 0.88f),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            // 2. Curved Overlapping Dark-Gold Profile Sheet
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(y = (-24).dp),
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                color = WallOliveMid,
                border = BorderStroke(1.dp, WallGold.copy(alpha = 0.45f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(WallOliveTop, WallOliveMid, WallOliveBottom)
                            )
                        )
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Centered Avatar with Frame
                    AvatarWithFrame(
                        name = displayName,
                        avatarIndex = user.avatarIndex,
                        svgaSource = displayFrameSvga,
                        size = 86.dp,
                        avatarUrl = displayAvatarUrl
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Name + VIP + Country Flag
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = displayName,
                            color = WallBrightGold,
                            fontSize = 18.sp,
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
                            uid = displayUid,
                            size = 20.dp,
                            animated = true,
                            modifier = Modifier.padding(start = 5.dp)
                        )
                        if (displayVipLevel > 0) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color(0xFFF59E0B).copy(alpha = 0.22f),
                                border = BorderStroke(0.8.dp, WallBrightGold)
                            ) {
                                Text(
                                    text = "VIP$displayVipLevel",
                                    color = WallBrightGold,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        if (displayCountry.isNotBlank()) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = countryFlagEmoji(displayCountry),
                                fontSize = 15.sp
                            )
                        }
                    }

                    // Pending incoming relationship requests (notification): confirm / decline
                    if (isMe && pendingRelationshipRequests.isNotEmpty()) {
                        pendingRelationshipRequests.forEach { req ->
                            RelationshipRequestBanner(
                                request = req,
                                isResponding = respondingRequestId == req.id,
                                onAccept = {
                                    respondingRequestId = req.id
                                    relScope.launch {
                                        val ok = onRespondRelationshipRequest(req.id, true)
                                        respondingRequestId = null
                                        Toast.makeText(
                                            context,
                                            if (ok) {
                                                relationshipConfirmedMessage
                                            } else {
                                                relationshipConfirmFailureMessage
                                            },
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                },
                                onDecline = {
                                    respondingRequestId = req.id
                                    relScope.launch {
                                        val ok = onRespondRelationshipRequest(req.id, false)
                                        respondingRequestId = null
                                        Toast.makeText(
                                            context,
                                            if (ok) {
                                                if (req.id.startsWith("demo_")) {
                                                    demoRequestDeclinedMessage
                                                } else {
                                                    requestDeclinedMessage
                                                }
                                            } else {
                                                relationshipDeclineFailureMessage
                                            },
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                        }
                    }

                    // First-page long Relationship Couple box:
                    // You (CP photo) + partner photo | Brother / Sister / Friend quick request tiles
                    Spacer(modifier = Modifier.height(4.dp))
                    RelationshipCoupleBanner(
                        isMe = isMe,
                        myName = displayName,
                        myAvatarUrl = displayAvatarUrl,
                        coupleName = coupleName,
                        coupleAvatarUrl = coupleAvatarUrl,
                        coupleUid = coupleUid,
                        friendName = friendName,
                        friendAvatarUrl = friendAvatarUrl,
                        friendUid = friendUid,
                        brotherName = brotherName,
                        brotherAvatarUrl = brotherAvatarUrl,
                        brotherUid = brotherUid,
                        sisterName = sisterName,
                        sisterAvatarUrl = sisterAvatarUrl,
                        sisterUid = sisterUid,
                        onOpenProfile = onOpenGifterProfile,
                        onAddSlot = { relSheetType = it },
                        hasCp = hasCp,
                        onRemoveCp = { showRemoveCpConfirm = true }
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    // Wealth Level Badge + UID + Copy icon
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xFF334155).copy(alpha = 0.85f),
                            border = BorderStroke(0.7.dp, Color(0xFF94A3B8).copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = WallBrightGold,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = "Lv.$displayLevel",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    clipboard.setText(AnnotatedString(displayUid))
                                    Toast.makeText(context, "UID copied: $displayUid", Toast.LENGTH_SHORT).show()
                                }
                                .padding(horizontal = 4.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "UID:$displayUid",
                                color = Color.White.copy(alpha = 0.88f),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Rounded.ContentCopy,
                                contentDescription = "Copy UID",
                                tint = Color.White.copy(alpha = 0.72f),
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }

                    // Family Crest Pill if in a Family
                    val famName = wallData?.familyName.orEmpty()
                    if (famName.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xFF7C2D12).copy(alpha = 0.55f),
                            border = BorderStroke(0.8.dp, WallGold.copy(alpha = 0.65f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MilitaryTech,
                                    contentDescription = null,
                                    tint = WallBrightGold,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = famName,
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // 3. 4-Column Stats Pill Box: Follow | Fans | Wealth | Charm
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = WallGlassFill,
                        border = BorderStroke(0.7.dp, WallBorderSoft)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 13.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            WallStatColumn(
                                value = RoomCatalog.formatCompactCount(followCount),
                                label = "Follow"
                            )
                            WallStatColumn(
                                value = RoomCatalog.formatCompactCount(fansCount),
                                label = "Fans"
                            )
                            WallStatColumn(
                                value = RoomCatalog.formatCompactCount(wealthCount),
                                label = "Wealth"
                            )
                            WallStatColumn(
                                value = RoomCatalog.formatCompactCount(charmCount),
                                label = "Charm"
                            )
                        }
                    }


                    // Bio Line
                    Text(
                        text = displayBio,
                        color = Color.White.copy(alpha = 0.78f),
                        fontSize = 13.sp,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Start
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // 4. Tabs Row: About me | Trends
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(26.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOf("About me", "Trends").forEachIndexed { idx, tabLabel ->
                            val isSelected = selectedTab == idx
                            Column(
                                modifier = Modifier
                                    .clickable { selectedTab = idx }
                                    .padding(vertical = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = tabLabel,
                                    color = if (isSelected) WallBrightGold else Color.White.copy(alpha = 0.65f),
                                    fontSize = 15.sp,
                                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Box(
                                    modifier = Modifier
                                        .width(24.dp)
                                        .height(3.dp)
                                        .background(
                                            color = if (isSelected) WallBrightGold else Color.Transparent,
                                            shape = RoundedCornerShape(50)
                                        )
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    if (selectedTab == 0) {
                        // === ABOUT ME TAB ===

                        // A. Top 3 Gifters Ranking
                        WallSectionHeader(
                            title = appStr("Top 3 Gifters", "टॉप 3 गिफ्ट भेजने वाले"),
                            trailing = if (topGifters.isNotEmpty()) "${topGifters.size} Gifters" else "0 Gifters",
                            onTrailingClick = if (topGifters.size > 3) {
                                { showAllGiftersSheet = true }
                            } else null
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = WallCardFill,
                            border = BorderStroke(0.9.dp, WallBorderSoft)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val top3 = topGifters.take(3)
                                val rankColors = listOf(
                                    Color(0xFFFACC15), // Gold #1
                                    Color(0xFFE2E8F0), // Silver #2
                                    Color(0xFFF59E0B)  // Bronze #3
                                )
                                for (rankIdx in 0..2) {
                                    val gifter = top3.getOrNull(rankIdx)
                                    val rankTint = rankColors[rankIdx]
                                    TopGifterRankRow(
                                        rank = rankIdx + 1,
                                        rankColor = rankTint,
                                        gifter = gifter,
                                        onClick = {
                                            if (gifter != null && gifter.userId.isNotBlank()) {
                                                onOpenGifterProfile(gifter.userId)
                                            }
                                        }
                                    )
                                    if (rankIdx < 2) {
                                        HorizontalDivider(color = Color.White.copy(alpha = 0.06f))
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // B. My Family Banner
                        val targetFamilyIdForClick = wallData?.familyId?.ifBlank { null }
                        val canOpenFamilyCard = isMe || !targetFamilyIdForClick.isNullOrBlank()
                        WallSectionHeader(
                            title = "My family",
                            trailing = null,
                            onTrailingClick = if (canOpenFamilyCard) {
                                { onOpenFamily(targetFamilyIdForClick) }
                            } else null
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .then(
                                    if (canOpenFamilyCard) {
                                        Modifier.clickable { onOpenFamily(targetFamilyIdForClick) }
                                    } else {
                                        Modifier
                                    }
                                ),
                            shape = RoundedCornerShape(16.dp),
                            color = Color.Transparent,
                            border = BorderStroke(1.3.dp, WallGold.copy(alpha = 0.8f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(
                                                Color(0xFF9A3412).copy(alpha = 0.72f),
                                                Color(0xFFEA580C).copy(alpha = 0.45f),
                                                Color(0xFF78350F).copy(alpha = 0.72f)
                                            )
                                        )
                                    )
                                    .padding(horizontal = 14.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(CircleShape)
                                        .background(Color.Black.copy(alpha = 0.45f))
                                        .border(1.2.dp, WallBrightGold, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    val famLogoUrl = wallData?.familyLogoUrl.orEmpty()
                                    if (famLogoUrl.isNotBlank()) {
                                        AsyncImage(
                                            model = famLogoUrl,
                                            contentDescription = famName,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Rounded.EmojiEvents,
                                            contentDescription = null,
                                            tint = WallBrightGold,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (famName.isNotBlank()) famName else appStr("No Family Joined", "कोई फैमिली नहीं जुड़ी"),
                                        color = Color.White,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Rounded.Groups,
                                            contentDescription = null,
                                            tint = WallBrightGold.copy(alpha = 0.85f),
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = if (famName.isNotBlank()) {
                                                "${(wallData?.familyMembersCount ?: 1).coerceAtLeast(1)}/140"
                                            } else if (isMe) {
                                                appStr("Tap to create or join a family", "फैमिली बनाने या जुड़ने के लिए टैप करें")
                                            } else {
                                                "0/140"
                                            },
                                            color = Color.White.copy(alpha = 0.8f),
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                                if (canOpenFamilyCard) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                        contentDescription = null,
                                        tint = WallBrightGold
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // C. Gift Wall
                        WallSectionHeader(
                            title = appStr("Gift Wall", "गिफ्ट वॉल"),
                            trailing = "$collectedCount/${catalogGifts.size}"
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = WallCardFill,
                            border = BorderStroke(0.9.dp, WallBorderSoft)
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                catalogGifts.chunked(4).forEach { rowGifts ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        rowGifts.forEach { gift ->
                                            val count = receivedGifts[gift.id] ?: 0
                                            GiftWallCell(
                                                gift = gift,
                                                receivedCount = count,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        repeat(4 - rowGifts.size) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // D. Badge Wall
                        WallSectionHeader(
                            title = appStr("Badge Wall", "बैज वॉल"),
                            trailing = "${badges.count { it.unlocked }}/${badges.size}"
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = WallCardFill,
                            border = BorderStroke(0.9.dp, WallBorderSoft)
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                badges.chunked(3).forEach { rowBadges ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        rowBadges.forEach { badge ->
                                            BadgeWallCell(
                                                badge = badge,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        repeat(3 - rowBadges.size) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        // === TRENDS TAB ===
                        if (userMoments.isEmpty()) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                color = WallCardFill,
                                border = BorderStroke(0.8.dp, WallBorderSoft)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 32.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Verified,
                                        contentDescription = null,
                                        tint = WallBrightGold.copy(alpha = 0.45f),
                                        modifier = Modifier.size(32.dp)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = appStr("No trends posted yet", "अभी कोई पोस्ट नहीं है"),
                                        color = Color.White.copy(alpha = 0.65f),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                userMoments.forEach { post ->
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(14.dp),
                                        color = WallCardFill,
                                        border = BorderStroke(0.8.dp, WallBorderSoft)
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Text(
                                                text = post.timeLabel,
                                                color = Color.White.copy(alpha = 0.55f),
                                                fontSize = 10.sp
                                            )
                                            if (post.caption.isNotBlank()) {
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(
                                                    text = post.caption,
                                                    color = Color.White,
                                                    fontSize = 13.sp
                                                )
                                            }
                                            val momentPhoto = post.photoFilePath?.trim().orEmpty()
                                            if (momentPhoto.isNotBlank()) {
                                                Spacer(modifier = Modifier.height(8.dp))
                                                AsyncImage(
                                                    model = momentPhoto,
                                                    contentDescription = null,
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(170.dp)
                                                        .clip(RoundedCornerShape(10.dp))
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }

    if (showAllGiftersSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAllGiftersSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = WallOliveMid,
            contentColor = Color.White
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = appStr("All Gifters (${topGifters.size})", "सभी गिफ्ट भेजने वाले (${topGifters.size})"),
                    color = WallBrightGold,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                HorizontalDivider(color = WallBorderSoft)
                topGifters.forEachIndexed { idx, gifter ->
                    TopGifterRankRow(
                        rank = idx + 1,
                        rankColor = when (idx) {
                            0 -> Color(0xFFFACC15)
                            1 -> Color(0xFFE2E8F0)
                            2 -> Color(0xFFF59E0B)
                            else -> Color(0xFF94A3B8)
                        },
                        gifter = gifter,
                        onClick = {
                            showAllGiftersSheet = false
                            if (gifter.userId.isNotBlank()) {
                                onOpenGifterProfile(gifter.userId)
                            }
                        }
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }

    val relTypeForSheet = relSheetType
    if (relTypeForSheet != null) {
        ModalBottomSheet(
            onDismissRequest = { relSheetType = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = WallOliveMid,
            contentColor = Color.White
        ) {
            RelationshipApplySheetContent(
                type = relTypeForSheet,
                myUserId = wallData?.userId.orEmpty(),
                myBalance = myDiamondBalance,
                hasCp = hasCp,
                onRemoveCpClick = { showRemoveCpConfirm = true },
                isRemovingCp = isRemovingCp,
                onDismiss = { relSheetType = null },
                onResolveUser = onResolveUser,
                onSend = onSendRelationshipRequest,
                onDemo = { onStartDemo(it); relSheetType = null }
            )
        }
    }
    if (showRemoveCpConfirm) {
        AlertDialog(
            onDismissRequest = { if (!isRemovingCp) showRemoveCpConfirm = false },
            title = {
                Text(
                    text = appStr("Remove CP?", "CP हटाएँ?"),
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = appStr(
                        "This will remove your current CP/Couple relationship for both of you. You can set a new CP anytime.",
                        "इससे आपका और आपके पार्टनर का CP/Couple रिलेशनशिप हट जाएगा। आप कभी भी नया CP लगा सकते हैं।"
                    )
                )
            },
            confirmButton = {
                TextButton(onClick = { requestRemoveCp() }, enabled = !isRemovingCp) {
                    Text(
                        text = if (isRemovingCp) {
                            appStr("Removing…", "हटा रहे हैं…")
                        } else {
                            appStr("Remove", "हटाएँ")
                        },
                        color = Color(0xFFEF4444),
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showRemoveCpConfirm = false }, enabled = !isRemovingCp) {
                    Text(
                        text = appStr("Cancel", "कैंसल"),
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
            },
            containerColor = WallCardFill,
            titleContentColor = Color.White,
            textContentColor = Color.White.copy(alpha = 0.85f)
        )
    }
}

private fun relationshipTypeLabel(type: String): String = when (type.trim().uppercase()) {
    "COUPLE", "CP" -> "CP / Couple"
    "FRIEND" -> "Friend"
    "BROTHER", "BRO" -> "Brother"
    "SISTER" -> "Sister"
    else -> "Relationship"
}

private fun formatCoinsAmount(amount: Long): String =
    String.format(Locale.US, "%,d", amount)

@Composable
private fun RelationshipRequestBanner(
    request: RelationshipRequest,
    isResponding: Boolean,
    onAccept: () -> Unit,
    onDecline: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = WallCardFill,
        border = BorderStroke(1.dp, WallBrightGold.copy(alpha = 0.6f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AvatarWithFrame(
                    name = request.fromName,
                    avatarIndex = 0,
                    svgaSource = null,
                    size = 44.dp,
                    avatarUrl = request.fromAvatarUrl
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = request.fromName,
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (request.price <= 0L) {
                            appStr(
                                "${request.fromName} sent ${relationshipTypeLabel(request.type)} relationship request (FREE)",
                                "${request.fromName} ne ${relationshipTypeLabel(request.type)} relationship request bheji hai (फ्री)"
                            )
                        } else {
                            appStr(
                                "${request.fromName} sent ${relationshipTypeLabel(request.type)} relationship request (${formatCoinsAmount(request.price)} coins)",
                                "${request.fromName} ne ${relationshipTypeLabel(request.type)} relationship request bheji hai (${formatCoinsAmount(request.price)} coins)"
                            )
                        },
                        color = Color.White.copy(alpha = 0.72f),
                        fontSize = 11.sp
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onAccept,
                    enabled = !isResponding,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = if (isResponding) {
                            appStr("Please wait…", "रुकें…")
                        } else {
                            appStr("Confirm", "कन्फर्म करें")
                        },
                        fontWeight = FontWeight.Bold
                    )
                }
                TextButton(
                    onClick = onDecline,
                    enabled = !isResponding
                ) {
                    Text(
                        text = appStr("Decline", "रिजेक्ट करें"),
                        color = Color.White.copy(alpha = 0.85f),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun RelationshipApplySheetContent(
    type: String,
    myUserId: String,
    myBalance: Int,
    hasCp: Boolean,
    onRemoveCpClick: () -> Unit,
    isRemovingCp: Boolean,
    onDismiss: () -> Unit,
    onResolveUser: suspend (String) -> FirebaseRoomRepository.PartnerChatMeta?,
    onSend: suspend (String, String) -> String,
    onDemo: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var uidInput by remember(type) { mutableStateOf("") }
    var isSearching by remember(type) { mutableStateOf(false) }
    var hasSearched by remember(type) { mutableStateOf(false) }
    var foundUser by remember(type) {
        mutableStateOf<FirebaseRoomRepository.PartnerChatMeta?>(null)
    }
    var isSending by remember(type) { mutableStateOf(false) }
    val price = FirebaseRoomRepository.relationshipPriceForType(type)
    val typeLabel = relationshipTypeLabel(type)
    val isSelfFound = foundUser != null &&
        myUserId.isNotBlank() && foundUser?.userId == myUserId

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Text(
            text = appStr("Set $typeLabel Relationship", "$typeLabel relationship लगाएँ"),
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = if (price <= 0L) {
                appStr("FREE • No coins needed", "फ्री • कोई कॉइन नहीं चाहिए")
            } else {
                appStr(
                    "Price: ${formatCoinsAmount(price)} coins • Your balance: ${formatCoinsAmount(myBalance.toLong())} coins",
                    "कीमत: ${formatCoinsAmount(price)} कॉइन्स • आपका बैलेंस: ${formatCoinsAmount(myBalance.toLong())} कॉइन्स"
                )
            },
            color = WallBrightGold,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = appStr(
                "Request will go to that user as notification + message. Relationship will be set only when they Confirm from their profile.",
                "रिक्वेस्ट उस यूज़र को नोटिफिकेशन + मैसेज के साथ जाएगी। जब वो अपनी प्रोफाइल से Confirm करेगा, तभी relationship लगेगा।"
            ),
            color = Color.White.copy(alpha = 0.72f),
            fontSize = 12.sp
        )
        if (type.trim().uppercase() in setOf("COUPLE", "CP") && hasCp) {
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedButton(
                onClick = onRemoveCpClick,
                enabled = !isRemovingCp,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFEF4444)),
                border = BorderStroke(1.dp, Color(0xFFEF4444).copy(alpha = 0.8f))
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isRemovingCp) {
                        appStr("Removing CP…", "CP हटा रहे हैं…")
                    } else {
                        appStr("Remove CP", "CP हटाएँ")
                    },
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Spacer(modifier = Modifier.height(14.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = uidInput,
                onValueChange = { uidInput = it },
                label = { Text(appStr("Enter UID", "UID डालें")) },
                placeholder = { Text("e.g. 10025") },
                singleLine = true,
                modifier = Modifier.weight(1f),
                keyboardOptions = KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Text)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Button(
                onClick = {
                    val q = uidInput.trim()
                    if (q.isBlank() || isSearching) return@Button
                    isSearching = true
                    scope.launch {
                        val meta = onResolveUser(q)
                        foundUser = meta
                        hasSearched = true
                        isSearching = false
                    }
                },
                enabled = !isSearching && uidInput.trim().isNotBlank()
            ) {
                Text(
                    text = if (isSearching) appStr("Searching…", "ढूँढ रहे हैं…") else appStr("Search", "ढूँढें"),
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        TextButton(
            onClick = { onDemo(type) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = appStr(
                    "DEMO: Show request + confirm flow now (no UID / no rules)",
                    "DEMO: अभी request + confirm flow देखें (बिना UID / rules)"
                ),
                color = WallBrightGold,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }

        if (hasSearched && foundUser == null && !isSearching) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = appStr("User not found. Please check the UID.", "यूज़र नहीं मिला। UID चेक करें।"),
                color = Color(0xFFFCA5A5),
                fontSize = 12.sp
            )
        }

        val found = foundUser
        if (found != null) {
            val requestSentMessage = appStr(
                "Request sent! Relationship will be set when ${found.name} confirms.",
                "रिक्वेस्ट भेज दी गई! ${found.name} के confirm करने पर relationship लगेगा।"
            )
            val insufficientCoinsMessage = if (price <= 0L) {
                appStr("Could not send request.", "रिक्वेस्ट नहीं भेजी जा सकी।")
            } else {
                appStr(
                    "Not enough coins. This needs ${formatCoinsAmount(price)} coins.",
                    "कॉइन्स कम हैं। इसके लिए ${formatCoinsAmount(price)} कॉइन्स चाहिए।"
                )
            }
            val duplicateRequestMessage = appStr(
                "Request already sent, or relationship already exists.",
                "रिक्वेस्ट पहले से भेजी हुई है, या relationship पहले से है।"
            )
            val selfRequestMessage =
                appStr("You cannot add yourself.", "आप खुद को relationship में नहीं जोड़ सकते।")
            val targetNotFoundMessage =
                appStr("User not found. Please check the UID.", "यूज़र नहीं मिला। UID चेक करें।")
            val blockedRequestMessage =
                appStr("Cannot send request to this user.", "इस यूज़र को रिक्वेस्ट नहीं भेज सकते।")
            val permissionDeniedMessage = appStr(
                "Firestore rules need to be published (firestore.rules). Use the DEMO button to test now.",
                "Firestore rules publish करना ज़रूरी है (firestore.rules). अभी DEMO बटन से टेस्ट करें।"
            )
            val sendRequestFailureMessage =
                appStr("Could not send request. Try again.", "रिक्वेस्ट नहीं भेजी जा सकी। फिर कोशिश करें।")
            Spacer(modifier = Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                AvatarWithFrame(
                    name = found.name,
                    avatarIndex = 0,
                    svgaSource = null,
                    size = 46.dp,
                    avatarUrl = found.avatarUrl
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = found.name,
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (found.uid.isNotBlank()) {
                        Text(
                            text = "UID:${found.uid}",
                            color = Color.White.copy(alpha = 0.62f),
                            fontSize = 11.sp
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            if (isSelfFound) {
                Text(
                    text = appStr("You cannot add yourself.", "आप खुद को relationship में नहीं जोड़ सकते।"),
                    color = Color(0xFFFCA5A5),
                    fontSize = 12.sp
                )
            } else {
                Button(
                    onClick = {
                        if (isSending) return@Button
                        isSending = true
                        scope.launch {
                            val code = onSend(found.userId, type)
                            isSending = false
                            val msg = when (code) {
                                "OK" -> requestSentMessage
                                "LOW_BALANCE" -> insufficientCoinsMessage
                                "DUPLICATE" -> duplicateRequestMessage
                                "SELF" -> selfRequestMessage
                                "TARGET_NOT_FOUND" -> targetNotFoundMessage
                                "BLOCKED" -> blockedRequestMessage
                                "PERMISSION_DENIED" -> permissionDeniedMessage
                                else -> sendRequestFailureMessage
                            }
                            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                            if (code == "OK") onDismiss()
                        }
                    },
                    enabled = !isSending,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (isSending) {
                            appStr("Sending…", "भेज रहे हैं…")
                        } else if (price <= 0L) {
                            appStr("Send request • FREE", "रिक्वेस्ट भेजें • फ्री")
                        } else {
                            appStr(
                                "Send request • ${formatCoinsAmount(price)} coins",
                                "रिक्वेस्ट भेजें • ${formatCoinsAmount(price)} कॉइन्स"
                            )
                        },
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
    }
}

@Composable
private fun WallStatColumn(
    value: String,
    label: String
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            color = WallBrightGold,
            fontSize = 17.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.78f),
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun RelationshipCoupleBanner(
    isMe: Boolean,
    myName: String,
    myAvatarUrl: String,
    coupleName: String,
    coupleAvatarUrl: String,
    coupleUid: String,
    friendName: String,
    friendAvatarUrl: String,
    friendUid: String,
    brotherName: String,
    brotherAvatarUrl: String,
    brotherUid: String,
    sisterName: String,
    sisterAvatarUrl: String,
    sisterUid: String,
    onOpenProfile: (String) -> Unit,
    onAddSlot: (String) -> Unit,
    hasCp: Boolean = false,
    onRemoveCp: () -> Unit = {}
) {
    val lavender = Color(0xFFB9A7F2)
    val darkInk = Color(0xFF1E1B2E)
    val couplePriceLabel = formatCoinsAmount(
        FirebaseRoomRepository.relationshipPriceForType("COUPLE")
    )
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, lavender.copy(alpha = 0.75f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(
                            Color(0xFFE6E0FF),
                            Color(0xFFD3E6FF),
                            Color(0xFFE2D8FF)
                        )
                    )
                )
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // LEFT: Couple / CP — own profile photo + partner photo side by side
            Column(modifier = Modifier.weight(1.15f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Couple",
                        color = darkInk,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(shape = RoundedCornerShape(50), color = Color(0xFFEC4899)) {
                            Text(
                                text = if (FirebaseRoomRepository.relationshipPriceForType("COUPLE") <= 0L) {
                                    appStr("FREE", "फ्री")
                                } else "$couplePriceLabel 💎",
                                color = Color.White,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                        if (isMe && hasCp) {
                            Spacer(modifier = Modifier.width(4.dp))
                            IconButton(
                                onClick = onRemoveCp,
                                modifier = Modifier.size(22.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = appStr("Remove CP", "CP हटाएँ"),
                                    tint = Color(0xFFDC2626),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    // Own profile photo in CP
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        AvatarWithFrame(
                            name = myName,
                            avatarIndex = 0,
                            svgaSource = null,
                            size = 50.dp,
                            avatarUrl = myAvatarUrl,
                            photoBorderWidth = 2.dp,
                            photoBorderColor = Color(0xFFEC4899),
                            photoScale = 1f
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = if (isMe) "You" else "User",
                            color = darkInk,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Rounded.Favorite,
                        contentDescription = "Couple",
                        tint = Color(0xFFEC4899),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    // Partner photo once set, otherwise + to send a Couple request
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        if (coupleName.isNotBlank()) {
                            AvatarWithFrame(
                                name = coupleName,
                                avatarIndex = 0,
                                svgaSource = null,
                                size = 50.dp,
                                avatarUrl = coupleAvatarUrl,
                                photoBorderWidth = 2.dp,
                                photoBorderColor = Color(0xFFEC4899),
                                photoScale = 1f,
                                onClick = if (coupleUid.isNotBlank()) {
                                    { onOpenProfile(coupleUid) }
                                } else null
                            )
                        } else {
                            RelationshipEmptyAvatar(
                                size = 50.dp,
                                onClick = if (isMe) {
                                    { onAddSlot("COUPLE") }
                                } else null
                            )
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = coupleName.ifBlank {
                                if (isMe) appStr("Set CP", "CP लगाएँ") else "Single"
                            },
                            color = darkInk,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(10.dp))
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(84.dp)
                    .background(lavender.copy(alpha = 0.65f))
            )
            Spacer(modifier = Modifier.width(10.dp))

            // RIGHT: Brother / Sister / Friend quick request tiles (photo once set)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                RelationshipMiniSlot(
                    label = "Brother",
                    name = brotherName,
                    avatarUrl = brotherAvatarUrl,
                    partnerUid = brotherUid,
                    accent = Color(0xFF2DD4BF),
                    canAdd = isMe,
                    onAdd = { onAddSlot("BROTHER") },
                    onOpenProfile = onOpenProfile
                )
                RelationshipMiniSlot(
                    label = "Sister",
                    name = sisterName,
                    avatarUrl = sisterAvatarUrl,
                    partnerUid = sisterUid,
                    accent = Color(0xFFFB923C),
                    canAdd = isMe,
                    onAdd = { onAddSlot("SISTER") },
                    onOpenProfile = onOpenProfile
                )
                RelationshipMiniSlot(
                    label = "Friend",
                    name = friendName,
                    avatarUrl = friendAvatarUrl,
                    partnerUid = friendUid,
                    accent = Color(0xFF38BDF8),
                    canAdd = isMe,
                    onAdd = { onAddSlot("FRIEND") },
                    onOpenProfile = onOpenProfile
                )
            }
        }
    }
}

@Composable
private fun RelationshipMiniSlot(
    label: String,
    name: String,
    avatarUrl: String,
    partnerUid: String,
    accent: Color,
    canAdd: Boolean,
    onAdd: () -> Unit,
    onOpenProfile: (String) -> Unit
) {
    val darkInk = Color(0xFF1E1B2E)
    val clickAction: (() -> Unit)? = when {
        partnerUid.isNotBlank() -> { { onOpenProfile(partnerUid) } }
        name.isBlank() && canAdd -> onAdd
        else -> null
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.72f))
            .then(if (clickAction != null) Modifier.clickable(onClick = clickAction) else Modifier)
            .padding(horizontal = 6.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (name.isNotBlank()) {
            AvatarWithFrame(
                name = name,
                avatarIndex = 0,
                svgaSource = null,
                size = 32.dp,
                avatarUrl = avatarUrl,
                photoBorderWidth = 1.5.dp,
                photoBorderColor = accent,
                photoScale = 1f
            )
        } else {
            RelationshipEmptyAvatar(size = 32.dp, iconSize = 16.dp, onClick = null)
        }
        Spacer(modifier = Modifier.width(6.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                color = accent,
                fontSize = 9.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1
            )
            Text(
                text = name.ifBlank { if (canAdd) "Tap to add" else "—" },
                color = darkInk,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun RelationshipEmptyAvatar(
    size: Dp = 54.dp,
    iconSize: Dp = 24.dp,
    onClick: (() -> Unit)? = null
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .background(Color.White.copy(alpha = 0.75f))
            .border(2.dp, Color.White, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.PersonAddAlt1,
            contentDescription = "Add relationship",
            tint = Color(0xFF7C6BB0),
            modifier = Modifier.size(iconSize)
        )
    }
}

@Composable
private fun WallSectionHeader(
    title: String,
    trailing: String?,
    onTrailingClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onTrailingClick != null) Modifier.clickable(onClick = onTrailingClick) else Modifier),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            color = WallBrightGold,
            fontSize = 14.sp,
            fontWeight = FontWeight.ExtraBold
        )
        if (!trailing.isNullOrBlank()) {
            Surface(
                shape = RoundedCornerShape(50),
                color = WallGlassFill,
                border = BorderStroke(0.6.dp, WallBorderSoft)
            ) {
                Text(
                    text = trailing,
                    color = Color.White.copy(alpha = 0.88f),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        } else if (onTrailingClick != null) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.75f),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun TopGifterRankRow(
    rank: Int,
    rankColor: Color,
    gifter: TopGifterEntry?,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .then(if (gifter != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 6.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(CircleShape)
                .background(rankColor.copy(alpha = if (gifter != null) 0.22f else 0.08f))
                .border(1.dp, rankColor.copy(alpha = if (gifter != null) 0.8f else 0.3f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "#$rank",
                color = if (gifter != null) rankColor else Color.White.copy(alpha = 0.4f),
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        if (gifter != null) {
            AvatarWithFrame(
                name = gifter.name,
                avatarIndex = 0,
                svgaSource = ProfileStoreData.frameAssetForId(gifter.frameId),
                size = 38.dp,
                avatarUrl = gifter.avatarUrl
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = gifter.name,
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (gifter.uid.isNotBlank()) {
                    Text(
                        text = "UID:${gifter.uid}",
                        color = Color.White.copy(alpha = 0.62f),
                        fontSize = 10.sp
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Diamond,
                    contentDescription = null,
                    tint = Color(0xFF38BDF8),
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = RoomCatalog.formatCompactCount(gifter.totalDiamonds),
                    color = WallBrightGold,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        } else {
            Text(
                text = appStr("No gifter yet", "अभी कोई गिफ्टर नहीं"),
                color = Color.White.copy(alpha = 0.42f),
                fontSize = 12.sp,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun GiftWallCell(
    gift: RoomGift,
    receivedCount: Int,
    modifier: Modifier = Modifier
) {
    val isReceived = receivedCount > 0
    Surface(
        modifier = modifier.alpha(if (isReceived) 1f else 0.42f),
        shape = RoundedCornerShape(12.dp),
        color = if (isReceived) WallGlassFill else Color.Black.copy(alpha = 0.22f),
        border = BorderStroke(
            0.8.dp,
            if (isReceived) WallBrightGold.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.08f)
        )
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier.size(40.dp),
                contentAlignment = Alignment.Center
            ) {
                GiftThumbIcon(
                    mediaType = gift.mediaType,
                    mediaUrl = gift.mediaUrl,
                    fallbackEmoji = gift.emoji,
                    cornerRadius = 8.dp,
                    fallbackFontSize = 22.sp,
                    modifier = Modifier.size(38.dp)
                )
            }
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = gift.name,
                color = Color.White,
                fontSize = 9.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(2.dp))
            Surface(
                shape = RoundedCornerShape(50),
                color = if (isReceived) WallBrightGold.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.08f)
            ) {
                Text(
                    text = "x$receivedCount",
                    color = if (isReceived) WallBrightGold else Color.White.copy(alpha = 0.6f),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                )
            }
        }
    }
}

@Composable
private fun BadgeWallCell(
    badge: WallBadgeItem,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.alpha(if (badge.unlocked) 1f else 0.45f),
        shape = RoundedCornerShape(12.dp),
        color = if (badge.unlocked) badge.accent.copy(alpha = 0.14f) else Color.Black.copy(alpha = 0.22f),
        border = BorderStroke(
            0.8.dp,
            if (badge.unlocked) badge.accent.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.1f)
        )
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 9.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(badge.accent.copy(alpha = if (badge.unlocked) 0.22f else 0.08f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (badge.unlocked) badge.icon else Icons.Rounded.Lock,
                    contentDescription = badge.title,
                    tint = if (badge.unlocked) badge.accent else Color.White.copy(alpha = 0.5f),
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = badge.title,
                color = Color.White,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            Text(
                text = badge.subtitle,
                color = Color.White.copy(alpha = 0.68f),
                fontSize = 9.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

private fun countryFlagEmoji(country: String): String {
    return when (country.trim().lowercase()) {
        "india", "in" -> "🇮🇳"
        "pakistan", "pk" -> "🇵🇰"
        "bangladesh", "bd" -> "🇧🇩"
        "nepal", "np" -> "🇳🇵"
        "united arab emirates", "uae", "ae" -> "🇦🇪"
        "saudi arabia", "sa" -> "🇸🇦"
        "united states", "usa", "us" -> "🇺🇸"
        "united kingdom", "uk", "gb" -> "🇬🇧"
        "indonesia", "id" -> "🇮🇩"
        "malaysia", "my" -> "🇲🇾"
        else -> "🌍"
    }
}
