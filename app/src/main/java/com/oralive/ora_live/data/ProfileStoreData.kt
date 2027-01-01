package com.oralive.ora_live.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue

data class WealthLevelTier(
    val level: Int,
    val title: String,
    val requiredXp: Long,
    val upgradeNeed: Long? = null,
    val reward: String = ""
)

data class RechargePack(
    val id: String,
    val diamonds: Int,
    val bonusText: String,
    val priceLabel: String
)

data class VipStylePrivilege(
    val id: String,
    val title: String,
    val subtitle: String,
    val minVipLevel: Int,
    val isWide: Boolean = false
)

data class VipFeaturePrivilege(
    val id: String,
    val title: String,
    val description: String,
    val minVipLevel: Int
)

data class VipTier(
    val level: Int,
    val name: String,
    val rankTitle: String,
    val requiredNoblePoints: Long,
    val priceDiamonds: Int,
    val frameItemId: String,
    val bubbleItemId: String,
    val dailyBonusDiamonds: Int,
    val birthdayDiamonds: Int,
    val primaryColorHex: Long,
    val secondaryColorHex: Long,
    val perks: List<String>
)

data class WalletTransaction(
    val id: String,
    val title: String,
    val amountDelta: Int,
    val timeLabel: String
)

enum class ShopCategory(val label: String) {
    FRAME("Frame"),
    ENTRY("Entry"),
    ENTRY_EFFECT("Entry Effect"),
    CHAT_BUBBLE("Chat Bubble"),
    SPECIAL_UID("Special UID"),
    GIFT_PATTI("Gift Patti"),
    PROFILE_CARD("Profile Card"),
    VIP_TITLE("VIP Title"),
    PROP("Prop");

    companion object {
        val shopTabs: List<ShopCategory>
            get() = entries.filter { it != PROFILE_CARD && it != VIP_TITLE }
    }
}

data class ShopItem(
    val id: String,
    val name: String,
    val category: ShopCategory,
    val priceDiamonds: Int,
    val previewLabel: String,
    val emoji: String,
    val colorHexList: List<Long>,
    val frameAssetName: String? = null,
    val isHidden: Boolean = false
)

object ProfileStoreData {

    val wealthLevels: List<WealthLevelTier>
        get() = WealthLevelCatalog.tiers

    val rechargePacks: List<RechargePack> = listOf(
        RechargePack("pack_37500", 37_500, "Starter Tier", "INR 520.48"),
        RechargePack("pack_127500", 127_500, "Popular", "INR 1561.43"),
        RechargePack("pack_170000", 170_000, "VIP 1 Unlock", "INR 2081.91"),
        RechargePack("pack_255000", 255_000, "Bonus Pack", "INR 3122.87"),
        RechargePack("pack_475000", 475_000, "VIP 2 Unlock", "INR 5204.78"),
        RechargePack("pack_950000", 950_000, "VIP 3 Unlock", "INR 10409.56"),
        RechargePack("pack_1900000", 1_900_000, "VIP 4 Unlock", "INR 20819.12"),
        RechargePack("pack_2850000", 2_850_000, "Grand Pack", "INR 31228.68"),
        RechargePack("pack_4750000", 4_750_000, "Supreme King", "INR 52047.8")
    )

    const val NOBLE_POINTS_PER_DIAMOND = 1L

    val vipStylePrivileges: List<VipStylePrivilege> = listOf(
        VipStylePrivilege("style_car", "Exclusive Car", "Royal luxury arrival car in room banner", 1),
        VipStylePrivilege("style_identity", "Noble identity verification", "Glowing dragon crest verification emblem", 1),
        VipStylePrivilege("style_nameplate", "Exclusive Nameplate", "Metallic VIP badge beside your name", 1),
        VipStylePrivilege("style_royal_entry", "Royal entry announcement", "Ornate full-width royal room arrival strip", 1, isWide = true),
        VipStylePrivilege("style_tiara", "Exclusive Tiara", "Animated SVGA Noble Avatar Frame (equipable)", 1),
        VipStylePrivilege("style_taillight", "Exclusive Taillight", "Golden winged tail aura trail in rooms", 1),
        VipStylePrivilege("style_entry_effect", "Exclusive Entry Effect", "Icy-gold winged room entry nameplate banner", 1, isWide = true),
        VipStylePrivilege("style_profile_bg", "Profile Background", "Mystic royal cover theme on your profile", 2),
        VipStylePrivilege("style_colorful_nick", "Exclusive Colorful Nickname", "Shimmering gold/neon display name in rooms", 3),
        VipStylePrivilege("style_chat_skin", "Exclusive Chat Skin", "Luxury Noble dark-gold room chat bubble", 4),
        VipStylePrivilege("style_card_skin", "Exclusive Card Skin", "Frosted royal crown border on user profile card", 5, isWide = true)
    )

    val vipFeaturePrivileges: List<VipFeaturePrivilege> = listOf(
        VipFeaturePrivilege("feat_daily_diamonds", "Daily Noble Allowance", "Claim free Bonus Diamonds daily in VIP Center", 1),
        VipFeaturePrivilege("feat_priority_seat", "Priority Mic Join", "Highlighted VIP ring when taking a room seat", 1),
        VipFeaturePrivilege("feat_badge_toggle", "Hide/Show Noble Badge", "Toggle VIP badge visibility in Hexagon Settings", 1),
        VipFeaturePrivilege("feat_entry_banner", "VIP Room Entry Banner", "Show Noble rank tag on room entry plate", 1),
        VipFeaturePrivilege("feat_gift_banner", "VIP Gift Broadcast Tag", "Crown VIP tag on room-wide gift announcements", 1),
        VipFeaturePrivilege("feat_birthday_pack", "Birthday Diamond Gift", "Unlock exclusive Birthday Diamond pack", 2),
        VipFeaturePrivilege("feat_family_boost", "Family Activity Bonus", "Highlighted Noble status in Family member list", 2),
        VipFeaturePrivilege("feat_extra_moments", "Priority Moments Highlight", "Higher visibility on Moments & Trends", 2),
        VipFeaturePrivilege("feat_visitor_badge", "Noble Profile Halo", "Golden Noble tier badge on your Profile Wall", 3),
        VipFeaturePrivilege("feat_room_pin", "Room Spotlight Badge", "Elevated VIP tag on Home & Ranking cards", 3),
        VipFeaturePrivilege("feat_priority_cs", "VIP Priority Support", "Faster response in Help & Feedback", 3),
        VipFeaturePrivilege("feat_anti_mute", "Anti-Mute Noble Aura", "Shows Noble protection badge on mic seat", 4),
        VipFeaturePrivilege("feat_private_room_perk", "Noble Lounge Tag", "Royal tag on owned rooms", 4),
        VipFeaturePrivilege("feat_mystery_visit", "Stealth / Mystery Visit", "Browse rooms quietly with Noble badge hidden", 5),
        VipFeaturePrivilege("feat_family_star_halo", "Noble Star Halo", "Special glow in Top Family Members", 5),
        VipFeaturePrivilege("feat_kick_shield", "Kick Protection Shield", "Shows Royal Protection crest in public rooms", 6),
        VipFeaturePrivilege("feat_sovereign_gift", "Sovereign Combo Glow", "Enhanced crown flair on combo banners", 6),
        VipFeaturePrivilege("feat_emperor_decree", "Emperor Sovereign Aura", "Unlock all 11 Style + 18 Feature privileges", 7)
    )

    val vipTiers: List<VipTier> = listOf(
        VipTier(
            level = 1,
            name = "VIP 1 • Blazing Stag",
            rankTitle = "Baron",
            requiredNoblePoints = 100_000L,
            priceDiamonds = 100_000,
            frameItemId = "frame_vip_1",
            bubbleItemId = "vip_1_bubble",
            dailyBonusDiamonds = 15,
            birthdayDiamonds = 500,
            primaryColorHex = 0xFFFF8A3D,
            secondaryColorHex = 0xFFB45309,
            perks = listOf(
                "VIP 1 Title & Exclusive Avatar Frame",
                "VIP 1 Chat Bubble & Entry Show",
                "VIP 1 Gift Animation & Profile Card",
                "Exclusive Privilege: Room priority display (1/15)"
            )
        ),
        VipTier(
            level = 2,
            name = "VIP 2 • Frost Wolf",
            rankTitle = "Viscount",
            requiredNoblePoints = 400_000L,
            priceDiamonds = 400_000,
            frameItemId = "frame_vip_2",
            bubbleItemId = "vip_2_bubble",
            dailyBonusDiamonds = 30,
            birthdayDiamonds = 1_000,
            primaryColorHex = 0xFF38BDF8,
            secondaryColorHex = 0xFF2563EB,
            perks = listOf(
                "VIP 2 Title & Exclusive Avatar Frame",
                "VIP 2 Chat Bubble & Entry Show",
                "VIP 2 Gift Animation & Profile Card",
                "Privileged gifts & Microphone emoji (3/15)"
            )
        ),
        VipTier(
            level = 3,
            name = "VIP 3 • Emerald Leopard",
            rankTitle = "Earl",
            requiredNoblePoints = 800_000L,
            priceDiamonds = 800_000,
            frameItemId = "frame_vip_3",
            bubbleItemId = "vip_3_bubble",
            dailyBonusDiamonds = 50,
            birthdayDiamonds = 2_000,
            primaryColorHex = 0xFF34D399,
            secondaryColorHex = 0xFFCA8A04,
            perks = listOf(
                "VIP 3 Title & Exclusive Avatar Frame",
                "VIP 3 Chat Bubble & Entry Show",
                "VIP 3 Gift Animation & Profile Card",
                "VIP birthday gift & Create Family for Free (5/15)"
            )
        ),
        VipTier(
            level = 4,
            name = "VIP 4 • Jade Lynx",
            rankTitle = "Marquis",
            requiredNoblePoints = 2_800_000L,
            priceDiamonds = 2_800_000,
            frameItemId = "frame_vip_4",
            bubbleItemId = "vip_4_bubble",
            dailyBonusDiamonds = 80,
            birthdayDiamonds = 3_500,
            primaryColorHex = 0xFF2DD4BF,
            secondaryColorHex = 0xFF0D9488,
            perks = listOf(
                "VIP 4 Title & Exclusive Avatar Frame",
                "VIP 4 Chat Bubble & Entry Show",
                "VIP 4 Gift Animation & Profile Card",
                "Discount & Refuse contact from strangers (7/15)"
            )
        ),
        VipTier(
            level = 5,
            name = "VIP 5 • Imperial Phoenix",
            rankTitle = "Duke",
            requiredNoblePoints = 6_000_000L,
            priceDiamonds = 6_000_000,
            frameItemId = "frame_vip_5",
            bubbleItemId = "vip_5_bubble",
            dailyBonusDiamonds = 120,
            birthdayDiamonds = 5_000,
            primaryColorHex = 0xFFC084FC,
            secondaryColorHex = 0xFF9333EA,
            perks = listOf(
                "VIP 5 Title & Exclusive Avatar Frame",
                "VIP 5 Chat Bubble & Entry Show",
                "VIP 5 Gift Animation & Profile Card",
                "Mysterious invisibility & Rare vehicle (9/15)"
            )
        ),
        VipTier(
            level = 6,
            name = "VIP 6 • Cosmic Dragon",
            rankTitle = "Prince",
            requiredNoblePoints = 10_000_000L,
            priceDiamonds = 10_000_000,
            frameItemId = "frame_vip_6",
            bubbleItemId = "vip_6_bubble",
            dailyBonusDiamonds = 180,
            birthdayDiamonds = 7_500,
            primaryColorHex = 0xFF60A5FA,
            secondaryColorHex = 0xFFD4AF37,
            perks = listOf(
                "VIP 6 Title & Exclusive Avatar Frame",
                "VIP 6 Chat Bubble & Entry Show",
                "VIP 6 Gift Animation & Profile Card",
                "Anti-blocking, Kicking defense & Nickname (12/15)"
            )
        ),
        VipTier(
            level = 7,
            name = "VIP 7 • Emperor Lion",
            rankTitle = "Emperor",
            requiredNoblePoints = 20_000_000L,
            priceDiamonds = 20_000_000,
            frameItemId = "frame_vip_7",
            bubbleItemId = "vip_7_bubble",
            dailyBonusDiamonds = 300,
            birthdayDiamonds = 10_000,
            primaryColorHex = 0xFFFB7185,
            secondaryColorHex = 0xFFFACC15,
            perks = listOf(
                "VIP 7 Title & Emperor Lion Avatar Frame",
                "VIP 7 Chat Bubble, Entry Show & Gift Animation",
                "VIP 7 Profile Card & All 15/15 Exclusive Privileges",
                "Gift Floating Screen, Refuse strangers' & Announcement"
            )
        )
    )

    fun highestVipLevelForNoblePoints(noblePoints: Long): Int {
        return vipTiers.filter { noblePoints >= it.requiredNoblePoints }.maxOfOrNull { it.level } ?: 0
    }

    private val builtInFrames: List<FrameItem> = listOf(
        FrameItem(
            id = "frame_sample_aura",
            name = "Gift Star Halo",
            svgaUrl = "giftstar_frame.svga",
            previewImageUrl = "giftstar_frame.svga",
            vipLevel = 0,
            priceDiamonds = 50,
            isHidden = false,
            colorHexList = listOf(0xFF9333EA, 0xFFEC4899, 0xFFF97316)
        ),
        FrameItem(
            id = "frame_vip_1",
            name = "VIP 1 • Blazing Stag",
            svgaUrl = "vip1_frame.svga",
            previewImageUrl = "vip1_frame.svga",
            vipLevel = 1,
            priceDiamonds = 80,
            isHidden = true,
            colorHexList = listOf(0xFFFF8A3D, 0xFFB45309)
        ),
        FrameItem(
            id = "frame_vip_2",
            name = "VIP 2 • Frost Wolf",
            svgaUrl = "vip2_frame.svga",
            previewImageUrl = "vip2_frame.svga",
            vipLevel = 2,
            priceDiamonds = 140,
            isHidden = true,
            colorHexList = listOf(0xFF38BDF8, 0xFF2563EB)
        ),
        FrameItem(
            id = "frame_vip_3",
            name = "VIP 3 • Emerald Leopard",
            svgaUrl = "vip3_frame.svga",
            previewImageUrl = "vip3_frame.svga",
            vipLevel = 3,
            priceDiamonds = 220,
            isHidden = true,
            colorHexList = listOf(0xFF34D399, 0xFFCA8A04)
        ),
        FrameItem(
            id = "frame_vip_4",
            name = "VIP 4 • Jade Lynx",
            svgaUrl = "vip4_frame.svga",
            previewImageUrl = "vip4_frame.svga",
            vipLevel = 4,
            priceDiamonds = 320,
            isHidden = true,
            colorHexList = listOf(0xFF2DD4BF, 0xFF0D9488)
        ),
        FrameItem(
            id = "frame_vip_5",
            name = "VIP 5 • Imperial Phoenix",
            svgaUrl = "vip5_frame.svga",
            previewImageUrl = "vip5_frame.svga",
            vipLevel = 5,
            priceDiamonds = 480,
            isHidden = true,
            colorHexList = listOf(0xFFC084FC, 0xFF9333EA)
        ),
        FrameItem(
            id = "frame_vip_6",
            name = "VIP 6 • Cosmic Dragon",
            svgaUrl = "vip6_frame.svga",
            previewImageUrl = "vip6_frame.svga",
            vipLevel = 6,
            priceDiamonds = 700,
            isHidden = true,
            colorHexList = listOf(0xFF60A5FA, 0xFFD4AF37)
        ),
        FrameItem(
            id = "frame_vip_7",
            name = "VIP 7 • Emperor Lion",
            svgaUrl = "vip7_frame.svga",
            previewImageUrl = "vip7_frame.svga",
            vipLevel = 7,
            priceDiamonds = 1000,
            isHidden = true,
            colorHexList = listOf(0xFFFB7185, 0xFFFACC15)
        ),
        FrameItem(
            id = "frame_admin_secret",
            name = "Admin Sovereign Halo",
            svgaUrl = "vip7_frame.svga",
            previewImageUrl = "vip7_frame.svga",
            vipLevel = 0,
            priceDiamonds = 0,
            isHidden = true,
            colorHexList = listOf(0xFFF43F5E, 0xFF9333EA)
        )
    )

    private val builtInNonFrameItems: List<ShopItem> = listOf(

        // Entry items come ONLY from Cloudflare R2 entry/ folder (no built-in dummy entries).

        // Chat Bubbles (6)
        ShopItem("bubble_sunset", "Sunset Glow", ShopCategory.CHAT_BUBBLE, 50, "Orange-Pink", "🌅", listOf(0xFFF97316, 0xFFEC4899)),
        ShopItem("bubble_ocean", "Ocean Wave", ShopCategory.CHAT_BUBBLE, 70, "Deep Aqua", "🌊", listOf(0xFF0284C7, 0xFF06B6D4)),
        ShopItem("bubble_royal", "Royal Purple", ShopCategory.CHAT_BUBBLE, 90, "Velvet Tone", "💜", listOf(0xFF6D28D9, 0xFFA855F7)),
        ShopItem("bubble_gold", "Gold Ribbon", ShopCategory.CHAT_BUBBLE, 130, "Lux Gold", "🏅", listOf(0xFFD97706, 0xFFFACC15)),
        ShopItem("bubble_cherry", "Cherry Neon", ShopCategory.CHAT_BUBBLE, 85, "Berry Pop", "🍒", listOf(0xFFBE123C, 0xFFEC4899)),
        ShopItem("bubble_mint", "Mint Breeze", ShopCategory.CHAT_BUBBLE, 65, "Fresh Mint", "🍃", listOf(0xFF059669, 0xFF34D399)),

        // Special UIDs (6)
        ShopItem("uid_777", "UID: 777", ShopCategory.SPECIAL_UID, 500, "777", "🎰", listOf(0xFFF59E0B, 0xFFEF4444)),
        ShopItem("uid_8888", "UID: 8888", ShopCategory.SPECIAL_UID, 400, "8888", "💎", listOf(0xFF06B6D4, 0xFF8B5CF6)),
        ShopItem("uid_12345", "UID: 12345", ShopCategory.SPECIAL_UID, 250, "12345", "🔢", listOf(0xFF8B5CF6, 0xFFEC4899)),
        ShopItem("uid_999", "UID: 999", ShopCategory.SPECIAL_UID, 450, "999", "🔥", listOf(0xFFEA580C, 0xFFEC4899)),
        ShopItem("uid_1111", "UID: 1111", ShopCategory.SPECIAL_UID, 350, "1111", "⭐", listOf(0xFF10B981, 0xFF06B6D4)),
        ShopItem("uid_2026", "UID: 2026", ShopCategory.SPECIAL_UID, 180, "2026", "🎉", listOf(0xFF6366F1, 0xFFF97316)),

        // Props / Room Gifts (6)
        ShopItem("prop_rose", "Red Rose", ShopCategory.PROP, 10, "Sweet Gift", "🌹", listOf(0xFFE11D48, 0xFFFB7185)),
        ShopItem("prop_heart", "Glowing Heart", ShopCategory.PROP, 25, "Dil Se", "💖", listOf(0xFFEC4899, 0xFFF43F5E)),
        ShopItem("prop_crown", "King Crown", ShopCategory.PROP, 80, "Royal Gift", "👑", listOf(0xFFFACC15, 0xFFF97316)),
        ShopItem("prop_mic", "Golden Mic", ShopCategory.PROP, 60, "Singer Boost", "🎤", listOf(0xFF8B5CF6, 0xFFF59E0B)),
        ShopItem("prop_rocket", "Space Rocket", ShopCategory.PROP, 150, "Mega Hype", "🚀", listOf(0xFF2563EB, 0xFFEC4899)),
        ShopItem("prop_castle", "Dream Castle", ShopCategory.PROP, 300, "Grand Gift", "🏰", listOf(0xFF7C3AED, 0xFFF97316))
    )

    @Volatile
    private var dynamicFrames: List<FrameItem> = emptyList()

    @Volatile
    private var dynamicNonFrameItems: List<ShopItem> = emptyList()

    @Volatile
    var isRemoteCatalogLoaded: Boolean = false
        private set

    var catalogRevision by mutableIntStateOf(0)
        private set

    val frames: List<FrameItem>
        get() {
            val dynamicVipFrames = (1..VipCatalog.MAX_VIP_LEVEL).mapNotNull { VipCatalog.activeTierFrameItem(it) }
            return (dynamicVipFrames + builtInFrames + dynamicFrames).distinctBy { it.id }
        }

    val shopItems: List<ShopItem>
        get() = frames.map { frame ->
            ShopItem(
                id = frame.id,
                name = frame.name,
                category = ShopCategory.FRAME,
                priceDiamonds = frame.priceDiamonds,
                previewLabel = if (frame.vipLevel > 0) "VIP ${frame.vipLevel} Frame" else "Ora Frame",
                emoji = "✨",
                colorHexList = frame.colorHexList,
                frameAssetName = frame.svgaUrl,
                isHidden = frame.isHidden || frame.vipLevel > 0
            )
        } + (VipCatalog.allSyntheticVipShopItems() + builtInNonFrameItems + dynamicNonFrameItems).distinctBy { it.id }

    suspend fun ensureRemoteCatalogLoaded(forceRefresh: Boolean = false): Boolean {
        if (isRemoteCatalogLoaded && !forceRefresh) return true
        val catalog = CloudflareR2Uploader.fetchR2Catalog(forceRefresh = forceRefresh) ?: return isRemoteCatalogLoaded
        mergeRemoteCatalog(catalog)
        RoomGiftCatalog.mergeRemoteGifts(catalog.publicItems + catalog.hiddenItems)
        return true
    }

    fun mergeRemoteCatalog(result: R2CatalogResult) {
        val allRemote = result.publicItems + result.hiddenItems
        val nextFrames = allRemote
            .filter {
                val c = it.category.trim().lowercase()
                c == "frame" || c == "frames"
            }
            .map { item ->
                FrameItem(
                    id = item.id,
                    name = item.name,
                    svgaUrl = item.url,
                    previewImageUrl = item.url,
                    vipLevel = 0,
                    priceDiamonds = item.priceDiamonds,
                    isHidden = item.isHidden,
                    colorHexList = if (item.isHidden) listOf(0xFFF59E0B, 0xFFEC4899) else listOf(0xFF9333EA, 0xFFEC4899)
                )
            }

        val nextNonFrameItems = allRemote.mapNotNull { item ->
            val cat = when (item.category.trim().lowercase()) {
                "entry", "entries" -> ShopCategory.ENTRY
                "entry_effect", "entryeffect", "entry-effects", "entry_effects" -> ShopCategory.ENTRY_EFFECT
                "chat_bubble", "bubble", "bubbles" -> ShopCategory.CHAT_BUBBLE
                "special_uid", "special_uids", "special_sid" -> ShopCategory.SPECIAL_UID
                "gift_patti" -> ShopCategory.GIFT_PATTI
                else -> return@mapNotNull null
            }
            val (emoji, colors, label) = when (cat) {
                ShopCategory.ENTRY -> Triple("✨", listOf(0xFF6366F1, 0xFFEC4899), item.name)
                ShopCategory.ENTRY_EFFECT -> Triple("🚪", listOf(0xFFEC4899, 0xFFF97316), item.name)
                ShopCategory.CHAT_BUBBLE -> Triple("💬", listOf(0xFF6D28D9, 0xFFA855F7), item.name)
                ShopCategory.SPECIAL_UID -> Triple("👑", listOf(0xFFF59E0B, 0xFFEF4444), item.name.removePrefix("UID").removePrefix("SID").trim(':',' ').ifBlank { item.name })
                ShopCategory.GIFT_PATTI -> Triple("🎀", listOf(0xFFD97706, 0xFFFACC15), item.name)
                else -> Triple("✨", listOf(0xFF9333EA, 0xFFEC4899), item.name)
            }
            ShopItem(
                id = item.id,
                name = item.name,
                category = cat,
                priceDiamonds = item.priceDiamonds,
                previewLabel = label,
                emoji = emoji,
                colorHexList = colors,
                frameAssetName = item.url,
                isHidden = item.isHidden
            )
        }
        val prevVipRev = VipCatalog.catalogRevision
        val prevFamilyRev = FamilyCatalog.catalogRevision
        VipCatalog.mergeRemoteItems(allRemote)
        WealthLevelCatalog.mergeRemoteItems(allRemote)
        FamilyCatalog.mergeRemoteItems(allRemote)
        val changed = !isRemoteCatalogLoaded ||
            nextFrames != dynamicFrames ||
            nextNonFrameItems != dynamicNonFrameItems ||
            VipCatalog.catalogRevision != prevVipRev ||
            FamilyCatalog.catalogRevision != prevFamilyRev
        dynamicFrames = nextFrames
        dynamicNonFrameItems = nextNonFrameItems
        isRemoteCatalogLoaded = true
        if (changed) {
            catalogRevision++
        }
    }

    /** Shop strictly hides all VIP frames, VIP bubbles, VIP titles, VIP profile cards & VIP assets. */
    fun shopVisibleFrames(): List<FrameItem> =
        frames.filter { !it.isHidden && it.vipLevel <= 0 && !VipCatalog.isVipAssetId(it.id) }

    fun shopVisibleItems(category: ShopCategory): List<ShopItem> {
        if (category == ShopCategory.PROFILE_CARD || category == ShopCategory.VIP_TITLE) {
            return emptyList()
        }
        return shopItems.filter {
            it.category == category && !it.isHidden && !VipCatalog.isVipAssetId(it.id)
        }
    }

    fun shopItemById(id: String?): ShopItem? {
        val clean = id?.trim()
        if (clean.isNullOrBlank()) return null
        return shopItems.firstOrNull { it.id == clean }
            ?: shopItems.firstOrNull { it.id.equals(clean, ignoreCase = true) }
    }

    fun entryUrlForId(id: String?): String? {
        if (id.isNullOrBlank()) return null
        return shopItemById(id)?.frameAssetName?.trim()?.takeIf { it.isNotBlank() }
    }

    fun svgaFrameById(id: String?): FrameItem? {
        if (id.isNullOrBlank()) return null
        val mappedId = when (id) {
            "frame_neon", "frame_1" -> "frame_vip_1"
            "frame_emerald", "frame_2" -> "frame_vip_2"
            "frame_gold", "frame_3" -> "frame_vip_3"
            "frame_galaxy", "frame_4" -> "frame_vip_4"
            "frame_rose", "frame_5" -> "frame_vip_5"
            "frame_cyber", "frame_6" -> "frame_vip_6"
            else -> id
        }
        return frames.firstOrNull { it.id == mappedId }
    }

    fun frameSvgaForId(id: String?): String? = svgaFrameById(id)?.svgaUrl

    fun frameItemById(id: String?): ShopItem? {
        val frame = svgaFrameById(id) ?: return null
        return ShopItem(
            id = frame.id,
            name = frame.name,
            category = ShopCategory.FRAME,
            priceDiamonds = frame.priceDiamonds,
            previewLabel = if (frame.vipLevel > 0) "VIP ${frame.vipLevel} Frame" else "Ora Frame",
            emoji = "✨",
            colorHexList = frame.colorHexList,
            frameAssetName = frame.svgaUrl
        )
    }

    fun frameAssetForId(id: String?): String? = svgaFrameById(id)?.svgaUrl

    fun frameColorsForId(id: String?): List<Long>? = svgaFrameById(id)?.colorHexList
}
