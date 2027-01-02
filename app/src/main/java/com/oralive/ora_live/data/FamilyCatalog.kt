package com.oralive.ora_live.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * Remote Family assets from Cloudflare R2 family folders.
 * Lets admin change family profile visuals from Cloudflare without app update.
 *
 * Supported folders (R2):
 * - family/background/  (or family/bg/)          -> family header/banner background
 * - family/frame/       (or family/frames/)       -> frame overlay on family photo/logo
 * - family/logo/                                   -> default logo/avatar options
 * - family/badge/                                  -> badge icons
 * - family/profile card/                           -> profile card assets
 */
object FamilyCatalog {

    var catalogRevision by mutableIntStateOf(0)
        private set

    var backgrounds by mutableStateOf<List<R2CatalogItem>>(emptyList())
        private set
    var frames by mutableStateOf<List<R2CatalogItem>>(emptyList())
        private set
    var logos by mutableStateOf<List<R2CatalogItem>>(emptyList())
        private set
    var badges by mutableStateOf<List<R2CatalogItem>>(emptyList())
        private set
    var profileCards by mutableStateOf<List<R2CatalogItem>>(emptyList())
        private set
    var charmStars by mutableStateOf<List<R2CatalogItem>>(emptyList())
        private set
    var wealthStars by mutableStateOf<List<R2CatalogItem>>(emptyList())
        private set
    var activeStars by mutableStateOf<List<R2CatalogItem>>(emptyList())
        private set

    fun backgroundUrl(): String? = backgrounds.firstOrNull()?.url?.takeIf { it.isNotBlank() }
    fun frameUrl(): String? = frames.firstOrNull()?.url?.takeIf { it.isNotBlank() }
    fun logoUrl(): String? = logos.firstOrNull()?.url?.takeIf { it.isNotBlank() }
    fun badgeUrl(): String? = badges.firstOrNull()?.url?.takeIf { it.isNotBlank() }
    fun profileCardUrl(): String? = profileCards.firstOrNull()?.url?.takeIf { it.isNotBlank() }
    fun charmStarUrl(): String? = charmStars.firstOrNull()?.url?.takeIf { it.isNotBlank() }
    fun wealthStarUrl(): String? = wealthStars.firstOrNull()?.url?.takeIf { it.isNotBlank() }
    fun activeStarUrl(): String? = activeStars.firstOrNull()?.url?.takeIf { it.isNotBlank() }

    fun mergeRemoteItems(items: List<R2CatalogItem>) {
        val nextBg = mutableListOf<R2CatalogItem>()
        val nextFrame = mutableListOf<R2CatalogItem>()
        val nextLogo = mutableListOf<R2CatalogItem>()
        val nextBadge = mutableListOf<R2CatalogItem>()
        val nextCard = mutableListOf<R2CatalogItem>()
        val nextCharm = mutableListOf<R2CatalogItem>()
        val nextWealth = mutableListOf<R2CatalogItem>()
        val nextActive = mutableListOf<R2CatalogItem>()

        items.forEach { item ->
            when (item.category.trim().lowercase()) {
                "family_background", "family_bg", "family-banner" -> nextBg += item
                "family_frame", "family_frames" -> nextFrame += item
                "family_logo", "family_logos" -> nextLogo += item
                "family_badge", "family_badges" -> nextBadge += item
                "family_profile_card", "family_profilecard" -> nextCard += item
                "family_charm_star" -> nextCharm += item
                "family_wealth_star" -> nextWealth += item
                "family_active_star" -> nextActive += item
            }
        }

        val changed = nextBg != backgrounds || nextFrame != frames || nextLogo != logos ||
            nextBadge != badges || nextCard != profileCards ||
            nextCharm != charmStars || nextWealth != wealthStars || nextActive != activeStars
        backgrounds = nextBg
        frames = nextFrame
        logos = nextLogo
        badges = nextBadge
        profileCards = nextCard
        charmStars = nextCharm
        wealthStars = nextWealth
        activeStars = nextActive
        if (changed) catalogRevision++
    }
}
