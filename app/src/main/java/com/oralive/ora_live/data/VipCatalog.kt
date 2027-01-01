package com.oralive.ora_live.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

enum class VipAssetSlot(val title: String, val folderLabel: String) {
    VIP_TITLE("VIP title", "vip/vip title/"),
    AVATAR_FRAME("Exclusive avatar frame", "vip/frame/"),
    CHAT_BUBBLE("Chat bubble", "vip/chat bubble/"),
    ENTRY_SHOW("Entry Show", "vip/entry show/"),
    GIFT_ANIMATION("Gift Animation", "vip/gift animation/"),
    PROFILE_CARD("Profile Card", "vip/profile card/")
}

data class VipVisualTheme(
    val level: Int,
    val crestAnimalName: String,
    val bgTopHex: Long,
    val bgMidHex: Long,
    val bgBottomHex: Long,
    val bannerTopHex: Long,
    val bannerBottomHex: Long,
    val primaryHex: Long,
    val secondaryHex: Long,
    val borderHex: Long,
    val badgeBgHex: Long,
    val goldAccentHex: Long,
    val costLabel: String,
    val unlockedPrivilegeCount: Int
)

data class VipPrivilegeSpec(
    val id: String,
    val title: String,
    val unlockVipLevel: Int,
    val iconKey: String
)

data class VipTierAssets(
    val level: Int,
    val vipTitle: R2CatalogItem? = null,
    val frame: R2CatalogItem? = null,
    val chatBubble: R2CatalogItem? = null,
    val entryShow: R2CatalogItem? = null,
    val giftAnimation: R2CatalogItem? = null,
    val profileCard: R2CatalogItem? = null
) {
    fun itemForSlot(slot: VipAssetSlot): R2CatalogItem? = when (slot) {
        VipAssetSlot.VIP_TITLE -> vipTitle
        VipAssetSlot.AVATAR_FRAME -> frame
        VipAssetSlot.CHAT_BUBBLE -> chatBubble
        VipAssetSlot.ENTRY_SHOW -> entryShow
        VipAssetSlot.GIFT_ANIMATION -> giftAnimation
        VipAssetSlot.PROFILE_CARD -> profileCard
    }
}

/**
 * Centralized VIP1..VIP7 asset registry backed by Cloudflare R2 `vip/` folders:
 * - vip/vip title/
 * - vip/frame/
 * - vip/chat bubble/
 * - vip/entry show/
 * - vip/gift animation/
 * - vip/profile card/
 *
 * All VIP items are strictly Backpack-only for the user's active VIP tier (never sold in Shop).
 */
object VipCatalog {

    const val MAX_VIP_LEVEL = 7

    var catalogRevision by mutableIntStateOf(0)
        private set

    private var remoteTitles by mutableStateOf<Map<Int, R2CatalogItem>>(emptyMap())
    private var remoteFrames by mutableStateOf<Map<Int, R2CatalogItem>>(emptyMap())
    private var remoteBubbles by mutableStateOf<Map<Int, R2CatalogItem>>(emptyMap())
    private var remoteEntryShows by mutableStateOf<Map<Int, R2CatalogItem>>(emptyMap())
    private var remoteGiftAnimations by mutableStateOf<Map<Int, R2CatalogItem>>(emptyMap())
    private var remoteProfileCards by mutableStateOf<Map<Int, R2CatalogItem>>(emptyMap())

    val tierThemes: List<VipVisualTheme> = listOf(
        VipVisualTheme(
            level = 1,
            crestAnimalName = "Blazing Stag",
            bgTopHex = 0xFF2B0B08,
            bgMidHex = 0xFF1F0706,
            bgBottomHex = 0xFF160404,
            bannerTopHex = 0xFF43160E,
            bannerBottomHex = 0xFF230A07,
            primaryHex = 0xFFFF8A3D,
            secondaryHex = 0xFFB45309,
            borderHex = 0xFFD97736,
            badgeBgHex = 0xFF4A180E,
            goldAccentHex = 0xFFF6E27A,
            costLabel = "100000/30 Day",
            unlockedPrivilegeCount = 1
        ),
        VipVisualTheme(
            level = 2,
            crestAnimalName = "Frost Wolf",
            bgTopHex = 0xFF0B183B,
            bgMidHex = 0xFF08122E,
            bgBottomHex = 0xFF050B1E,
            bannerTopHex = 0xFF162A5C,
            bannerBottomHex = 0xFF0A1636,
            primaryHex = 0xFF38BDF8,
            secondaryHex = 0xFF2563EB,
            borderHex = 0xFF4F8FF7,
            badgeBgHex = 0xFF102454,
            goldAccentHex = 0xFFF6E27A,
            costLabel = "400000/30 Day",
            unlockedPrivilegeCount = 3
        ),
        VipVisualTheme(
            level = 3,
            crestAnimalName = "Emerald Leopard",
            bgTopHex = 0xFF162E09,
            bgMidHex = 0xFF102307,
            bgBottomHex = 0xFF0A1704,
            bannerTopHex = 0xFF274A10,
            bannerBottomHex = 0xFF142A08,
            primaryHex = 0xFF34D399,
            secondaryHex = 0xFFCA8A04,
            borderHex = 0xFF65C439,
            badgeBgHex = 0xFF1A380B,
            goldAccentHex = 0xFFF6E27A,
            costLabel = "800000/30 Day",
            unlockedPrivilegeCount = 5
        ),
        VipVisualTheme(
            level = 4,
            crestAnimalName = "Jade Lynx",
            bgTopHex = 0xFF092A2F,
            bgMidHex = 0xFF061E22,
            bgBottomHex = 0xFF041417,
            bannerTopHex = 0xFF12464D,
            bannerBottomHex = 0xFF082428,
            primaryHex = 0xFF2DD4BF,
            secondaryHex = 0xFF0D9488,
            borderHex = 0xFF38D4C2,
            badgeBgHex = 0xFF0D373D,
            goldAccentHex = 0xFFF6E27A,
            costLabel = "2800000/30 Day",
            unlockedPrivilegeCount = 7
        ),
        VipVisualTheme(
            level = 5,
            crestAnimalName = "Imperial Phoenix",
            bgTopHex = 0xFF240D3B,
            bgMidHex = 0xFF19082B,
            bgBottomHex = 0xFF10041C,
            bannerTopHex = 0xFF3E1863,
            bannerBottomHex = 0xFF1F0B36,
            primaryHex = 0xFFC084FC,
            secondaryHex = 0xFF9333EA,
            borderHex = 0xFFB87BFF,
            badgeBgHex = 0xFF2F124F,
            goldAccentHex = 0xFFF6E27A,
            costLabel = "6000000/30 Day",
            unlockedPrivilegeCount = 9
        ),
        VipVisualTheme(
            level = 6,
            crestAnimalName = "Cosmic Dragon",
            bgTopHex = 0xFF0D1F44,
            bgMidHex = 0xFF081430,
            bgBottomHex = 0xFF050D20,
            bannerTopHex = 0xFF18366F,
            bannerBottomHex = 0xFF0B1C3E,
            primaryHex = 0xFF60A5FA,
            secondaryHex = 0xFFD4AF37,
            borderHex = 0xFF6FA8FF,
            badgeBgHex = 0xFF112957,
            goldAccentHex = 0xFFF6E27A,
            costLabel = "10000000/30 Day",
            unlockedPrivilegeCount = 12
        ),
        VipVisualTheme(
            level = 7,
            crestAnimalName = "Emperor Lion",
            bgTopHex = 0xFF350914,
            bgMidHex = 0xFF24050D,
            bgBottomHex = 0xFF170308,
            bannerTopHex = 0xFF561021,
            bannerBottomHex = 0xFF2A0710,
            primaryHex = 0xFFFB7185,
            secondaryHex = 0xFFFACC15,
            borderHex = 0xFFF5B041,
            badgeBgHex = 0xFF450B1A,
            goldAccentHex = 0xFFFDE047,
            costLabel = "Special event",
            unlockedPrivilegeCount = 15
        )
    )

    val exclusivePrivileges: List<VipPrivilegeSpec> = listOf(
        VipPrivilegeSpec("priv_priority_display", "Room priority display", 1, "priority"),
        VipPrivilegeSpec("priv_gifts", "Privileged gifts", 2, "gift"),
        VipPrivilegeSpec("priv_mic_emoji", "Microphone emoji", 2, "emoji"),
        VipPrivilegeSpec("priv_birthday_gift", "VIP birthday gift", 3, "cake"),
        VipPrivilegeSpec("priv_free_family", "Create Family for Free", 3, "family"),
        VipPrivilegeSpec("priv_discount", "Discount", 4, "discount"),
        VipPrivilegeSpec("priv_refuse_strangers_contact", "Refuse contact from strangers", 4, "contact_block"),
        VipPrivilegeSpec("priv_invisibility", "Mysterious invisibility", 5, "incognito"),
        VipPrivilegeSpec("priv_rare_vehicle", "Rare vehicle", 5, "vehicle"),
        VipPrivilegeSpec("priv_anti_blocking", "Anti-blocking", 6, "shield_ban"),
        VipPrivilegeSpec("priv_kicking_defense", "Kicking defense", 6, "shield_kick"),
        VipPrivilegeSpec("priv_nickname", "Nickname", 6, "nickname"),
        VipPrivilegeSpec("priv_floating_screen", "Gift Floating Screen", 7, "floating"),
        VipPrivilegeSpec("priv_refuse_strangers", "Refuse strangers'", 7, "stranger_halo"),
        VipPrivilegeSpec("priv_announcement", "Announcement", 7, "announce")
    )

    fun themeForLevel(level: Int): VipVisualTheme =
        tierThemes.firstOrNull { it.level == level.coerceIn(1, MAX_VIP_LEVEL) } ?: tierThemes.first()

    fun assetsForLevel(level: Int): VipTierAssets {
        val v = level.coerceIn(1, MAX_VIP_LEVEL)
        return VipTierAssets(
            level = v,
            vipTitle = remoteTitles[v],
            frame = remoteFrames[v],
            chatBubble = remoteBubbles[v],
            entryShow = remoteEntryShows[v],
            giftAnimation = remoteGiftAnimations[v],
            profileCard = remoteProfileCards[v]
        )
    }

    fun frameUrlForLevel(level: Int): String =
        remoteFrames[level]?.url?.takeIf { it.isNotBlank() } ?: "vip${level.coerceIn(1, MAX_VIP_LEVEL)}_frame.svga"

    fun vipTitleUrlForLevel(level: Int): String? = remoteTitles[level]?.url?.takeIf { it.isNotBlank() }

    fun bubbleUrlForLevel(level: Int): String? = remoteBubbles[level]?.url?.takeIf { it.isNotBlank() }

    fun entryShowUrlForLevel(level: Int): String? = remoteEntryShows[level]?.url?.takeIf { it.isNotBlank() }

    fun giftAnimationUrlForLevel(level: Int): String? = remoteGiftAnimations[level]?.url?.takeIf { it.isNotBlank() }

    fun profileCardUrlForLevel(level: Int): String? = remoteProfileCards[level]?.url?.takeIf { it.isNotBlank() }

    /** ID helpers matching synthetic Backpack IDs for tier 1..7. */
    fun titleId(level: Int) = "vip_${level}_title"
    fun frameId(level: Int) = "frame_vip_$level"
    fun bubbleId(level: Int) = "vip_${level}_bubble"
    fun entryShowId(level: Int) = "vip_${level}_entry_show"
    fun giftAnimationId(level: Int) = "vip_${level}_gift_anim"
    fun profileCardId(level: Int) = "vip_${level}_profile_card"

    /** Returns VIP tier 1..7 if [itemId] is a VIP-exclusive asset (frame/title/bubble/entry/gift/card), else null. */
    fun vipLevelForId(itemId: String?): Int? {
        val clean = itemId?.trim()?.lowercase()?.takeIf { it.isNotBlank() } ?: return null
        Regex("""^frame_vip_([1-7])$""").find(clean)?.groupValues?.getOrNull(1)?.toIntOrNull()?.let { return it }
        Regex("""^vip_([1-7])_(title|bubble|entry_show|gift_anim|profile_card)$""").find(clean)
            ?.groupValues?.getOrNull(1)?.toIntOrNull()?.let { return it }
        // Legacy or remote key variants (e.g. vip_frame_vip3_svga)
        Regex("""(?:^|[_/-])vip[_-]?([1-7])(?:$|[_/.-])""").find(clean)
            ?.groupValues?.getOrNull(1)?.toIntOrNull()?.let { return it }
        return null
    }

    fun isVipAssetId(itemId: String?): Boolean {
        val clean = itemId?.trim()?.lowercase().orEmpty()
        if (clean.isBlank()) return false
        return vipLevelForId(clean) != null ||
            clean.startsWith("vip_") ||
            clean.startsWith("frame_vip_") ||
            clean == "frame_admin_secret"
    }

    /** Builds Backpack-only items strictly for [vipLevel]. Lower VIP tiers are never included. */
    fun activeTierFrameItem(vipLevel: Int): FrameItem? {
        val v = vipLevel.coerceIn(0, MAX_VIP_LEVEL)
        if (v <= 0) return null
        val theme = themeForLevel(v)
        val r2Url = frameUrlForLevel(v)
        return FrameItem(
            id = frameId(v),
            name = remoteFrames[v]?.name?.ifBlank { null } ?: "VIP $v • ${theme.crestAnimalName}",
            svgaUrl = r2Url,
            previewImageUrl = r2Url,
            vipLevel = v,
            priceDiamonds = 0,
            isHidden = true,
            colorHexList = listOf(theme.primaryHex, theme.secondaryHex)
        )
    }

    fun activeTierBackpackItems(vipLevel: Int): List<ShopItem> {
        val v = vipLevel.coerceIn(0, MAX_VIP_LEVEL)
        if (v <= 0) return emptyList()
        val theme = themeForLevel(v)
        val colors = listOf(theme.primaryHex, theme.secondaryHex)
        val assets = assetsForLevel(v)
        return listOf(
            ShopItem(
                id = titleId(v),
                name = assets.vipTitle?.name?.ifBlank { null } ?: "VIP $v Title",
                category = ShopCategory.VIP_TITLE,
                priceDiamonds = 0,
                previewLabel = "VIP$v",
                emoji = "👑",
                colorHexList = colors,
                frameAssetName = assets.vipTitle?.url,
                isHidden = true
            ),
            ShopItem(
                id = bubbleId(v),
                name = assets.chatBubble?.name?.ifBlank { null } ?: "VIP $v Chat Bubble",
                category = ShopCategory.CHAT_BUBBLE,
                priceDiamonds = 0,
                previewLabel = "VIP $v Chat",
                emoji = "💬",
                colorHexList = colors,
                frameAssetName = assets.chatBubble?.url,
                isHidden = true
            ),
            ShopItem(
                id = entryShowId(v),
                name = assets.entryShow?.name?.ifBlank { null } ?: "VIP $v Entry Show",
                category = ShopCategory.ENTRY_EFFECT,
                priceDiamonds = 0,
                previewLabel = "VIP $v Entry Show",
                emoji = "🚪",
                colorHexList = colors,
                frameAssetName = assets.entryShow?.url,
                isHidden = true
            ),
            ShopItem(
                id = giftAnimationId(v),
                name = assets.giftAnimation?.name?.ifBlank { null } ?: "VIP $v Gift Animation",
                category = ShopCategory.GIFT_PATTI,
                priceDiamonds = 0,
                previewLabel = "VIP $v Gift Anim",
                emoji = "🎁",
                colorHexList = colors,
                frameAssetName = assets.giftAnimation?.url,
                isHidden = true
            ),
            ShopItem(
                id = profileCardId(v),
                name = assets.profileCard?.name?.ifBlank { null } ?: "VIP $v Profile Card",
                category = ShopCategory.PROFILE_CARD,
                priceDiamonds = 0,
                previewLabel = "VIP $v Card",
                emoji = "🪪",
                colorHexList = colors,
                frameAssetName = assets.profileCard?.url,
                isHidden = true
            )
        )
    }

    /** Synthetic lookup table for all 1..7 VIP items so ProfileStoreData.shopItemById resolves equipped URLs. */
    fun allSyntheticVipShopItems(): List<ShopItem> =
        (1..MAX_VIP_LEVEL).flatMap { activeTierBackpackItems(it) }

    fun mergeRemoteItems(items: List<R2CatalogItem>) {
        val nextTitles = mutableMapOf<Int, R2CatalogItem>()
        val nextFrames = mutableMapOf<Int, R2CatalogItem>()
        val nextBubbles = mutableMapOf<Int, R2CatalogItem>()
        val nextEntries = mutableMapOf<Int, R2CatalogItem>()
        val nextGifts = mutableMapOf<Int, R2CatalogItem>()
        val nextCards = mutableMapOf<Int, R2CatalogItem>()

        fun putByLevel(target: MutableMap<Int, R2CatalogItem>, item: R2CatalogItem) {
            val lv = parseVipLevel(item) ?: return
            val existing = target[lv]
            // Prefer exact `vip<n>` or svga/png over generic fallback
            if (existing == null || scoreSpecificity(item, lv) > scoreSpecificity(existing, lv)) {
                target[lv] = item
            }
        }

        items.forEach { item ->
            when (item.category.trim().lowercase()) {
                "vip_title", "vip title", "vip-title" -> putByLevel(nextTitles, item)
                "vip_frame", "vip frame", "vip-frame" -> putByLevel(nextFrames, item)
                "vip_bubble", "vip chat bubble", "vip_chat_bubble" -> putByLevel(nextBubbles, item)
                "vip_entry_show", "vip entry show", "vip_entry" -> putByLevel(nextEntries, item)
                "vip_gift_animation", "vip gift animation", "vip_gift_anim" -> putByLevel(nextGifts, item)
                "vip_profile_card", "vip profile card", "vip_card" -> putByLevel(nextCards, item)
            }
        }

        val changed = nextTitles != remoteTitles ||
            nextFrames != remoteFrames ||
            nextBubbles != remoteBubbles ||
            nextEntries != remoteEntryShows ||
            nextGifts != remoteGiftAnimations ||
            nextCards != remoteProfileCards

        remoteTitles = nextTitles
        remoteFrames = nextFrames
        remoteBubbles = nextBubbles
        remoteEntryShows = nextEntries
        remoteGiftAnimations = nextGifts
        remoteProfileCards = nextCards

        if (changed) {
            catalogRevision++
        }
    }

    private fun parseVipLevel(item: R2CatalogItem): Int? {
        val rawStem = (item.key.substringAfterLast('/').ifBlank { item.name })
            .substringBeforeLast('.')
            .lowercase()
        // First priority: explicit `vip1`..`vip7`
        Regex("""vip\s*[-_]*\s*([1-7])(?!\d)""").find(rawStem)
            ?.groupValues?.getOrNull(1)?.toIntOrNull()?.let { return it }
        // Second priority: standalone digit 1..7 at start/end of stem
        Regex("""(?:^|[^0-9])([1-7])(?:$|[^0-9])""").find(rawStem)
            ?.groupValues?.getOrNull(1)?.toIntOrNull()?.let { return it }
        return null
    }

    private fun scoreSpecificity(item: R2CatalogItem, lv: Int): Int {
        val key = item.key.lowercase()
        var score = 0
        if (key.contains("vip$lv") || key.contains("vip_$lv") || key.contains("vip-$lv")) score += 10
        if (key.endsWith(".svga")) score += 3
        if (key.endsWith(".png")) score += 2
        return score
    }
}
