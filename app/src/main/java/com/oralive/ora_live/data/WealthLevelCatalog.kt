package com.oralive.ora_live.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

data class LevelIconBracket(
    val minLevel: Int,
    val maxLevel: Int,
    val label: String,
    val remoteAsset: R2CatalogItem? = null
)

data class LevelEntryShowTier(
    val unlockLevel: Int,
    val title: String,
    val remoteAsset: R2CatalogItem? = null
)

/**
 * Complete 201-tier Wealth Level progression (Lv.0 through Lv.200) and Cloudflare R2 asset registry
 * backed by `level/level icon/` and `level/entry show/`.
 */
object WealthLevelCatalog {

    const val MAX_LEVEL: Int = 200
    const val EXCLUSIVE_SERVICE_UNLOCK_LEVEL: Int = 30

    private val bracketRanges: List<IntRange> = buildList {
        add(1..9)
        var start = 10
        while (start < 200) {
            add(start..(start + 9).coerceAtMost(199))
            start += 10
        }
        add(200..200)
    }

    private val entryThresholds: List<Int> = listOf(
        1, 10, 20, 30, 40, 50, 60, 70, 80, 90,
        100, 110, 120, 130, 140, 150, 160, 170, 180, 190, 200
    )

    fun upgradeNeedFor(level: Int): Long? = when {
        level == 0 -> 3_000L
        level == 1 -> 9_600L
        level == 2 -> 29_400L
        level == 3 -> 62_400L
        level == 4 -> 108_600L
        level == 5 -> 168_000L
        level == 6 -> 240_600L
        level == 7 -> 326_400L
        level in 8..9 -> 360_000L
        level in 10..11 -> 420_000L
        level in 12..13 -> 480_000L
        level in 14..15 -> 540_000L
        level in 16..17 -> 600_000L
        level in 18..19 -> 900_000L
        level in 20..21 -> 1_200_000L
        level in 22..23 -> 1_500_000L
        level in 24..25 -> 1_800_000L
        level in 26..27 -> 2_100_000L
        level in 28..29 -> 2_400_000L
        level in 30..31 -> 3_000_000L
        level in 32..33 -> 3_600_000L
        level in 34..35 -> 4_200_000L
        level in 36..38 -> 4_800_000L
        level in 39..40 -> 6_000_000L
        level in 41..42 -> 7_200_000L
        level in 43..44 -> 8_400_000L
        level in 45..46 -> 9_600_000L
        level in 47..48 -> 10_800_000L
        level in 49..50 -> 12_000_000L
        level in 51..52 -> 13_800_000L
        level in 53..54 -> 15_600_000L
        level in 55..56 -> 18_000_000L
        level in 57..58 -> 20_400_000L
        level in 59..60 -> 22_800_000L
        level in 61..62 -> 25_200_000L
        level in 63..64 -> 27_600_000L
        level in 65..66 -> 30_000_000L
        level in 67..68 -> 33_000_000L
        level in 69..73 -> 36_000_000L
        level in 74..78 -> 42_000_000L
        level in 79..83 -> 48_000_000L
        level in 84..88 -> 54_000_000L
        level in 89..93 -> 60_000_000L
        level in 94..98 -> 66_000_000L
        level in 99..108 -> 72_000_000L
        level in 109..118 -> 78_000_000L
        level in 119..128 -> 84_000_000L
        level in 129..138 -> 90_000_000L
        level in 139..148 -> 102_000_000L
        level in 149..158 -> 120_000_000L
        level in 159..168 -> 150_000_000L
        level in 169..178 -> 198_000_000L
        level in 179..188 -> 258_000_000L
        level in 189..198 -> 330_000_000L
        level == 199 -> 336_000_000L
        else -> null
    }

    val tiers: List<WealthLevelTier> = buildList {
        var cumulative = 0L
        for (lv in 0..MAX_LEVEL) {
            val need = upgradeNeedFor(lv)
            val title = when {
                lv == 0 -> "Starter"
                lv < 10 -> "Silver Noble"
                lv < 30 -> "Royal Bronze"
                lv < 60 -> "Emerald Baron"
                lv < 100 -> "Sapphire Earl"
                lv < 150 -> "Crimson Duke"
                lv < 200 -> "Imperial Crown"
                else -> "Supreme Emperor"
            }
            val reward = when {
                lv == 0 -> "Wealth Journey Starts"
                lv == 1 -> "Level Icon & Lv.1 Entry Show"
                lv == EXCLUSIVE_SERVICE_UNLOCK_LEVEL -> "Exclusive VIP Service + Lv.30 Entry Show"
                lv % 10 == 0 -> "New Level Icon Tier & Lv.$lv Entry Show"
                else -> "Wealth Prestige Tier Lv.$lv"
            }
            add(
                WealthLevelTier(
                    level = lv,
                    title = title,
                    requiredXp = cumulative,
                    upgradeNeed = need,
                    reward = reward
                )
            )
            if (need != null) {
                cumulative += need
            }
        }
    }

    var catalogRevision by mutableIntStateOf(0)
        private set

    var zeroLevelIconUrl by mutableStateOf<String?>(null)
        private set

    var iconBrackets by mutableStateOf(
        bracketRanges.map { range ->
            LevelIconBracket(
                minLevel = range.first,
                maxLevel = range.last,
                label = if (range.first == range.last) "Lv.${range.first}" else "Lv.${range.first}~${range.last}",
                remoteAsset = null
            )
        }
    )
        private set

    var entryShowTiers by mutableStateOf(
        entryThresholds.map { lv ->
            LevelEntryShowTier(
                unlockLevel = lv,
                title = "Reach Lv.$lv",
                remoteAsset = null
            )
        }
    )
        private set

    fun levelForXp(wealthXp: Long): Int {
        val safeXp = wealthXp.coerceAtLeast(0L)
        var lo = 0
        var hi = tiers.lastIndex
        var ans = 0
        while (lo <= hi) {
            val mid = (lo + hi) ushr 1
            if (tiers[mid].requiredXp <= safeXp) {
                ans = tiers[mid].level
                lo = mid + 1
            } else {
                hi = mid - 1
            }
        }
        return ans.coerceIn(0, MAX_LEVEL)
    }

    fun tierForLevel(level: Int): WealthLevelTier =
        tiers[level.coerceIn(0, MAX_LEVEL)]

    fun tierForXp(wealthXp: Long): WealthLevelTier =
        tierForLevel(levelForXp(wealthXp))

    fun nextTierForLevel(level: Int): WealthLevelTier? {
        val safe = level.coerceIn(0, MAX_LEVEL)
        return if (safe >= MAX_LEVEL) null else tiers[safe + 1]
    }

    fun remainingXpToNextLevel(wealthXp: Long): Long {
        val safeXp = wealthXp.coerceAtLeast(0L)
        val lv = levelForXp(safeXp)
        val next = nextTierForLevel(lv) ?: return 0L
        return (next.requiredXp - safeXp).coerceAtLeast(0L)
    }

    fun progressFractionForXp(wealthXp: Long): Float {
        val safeXp = wealthXp.coerceAtLeast(0L)
        val cur = tierForXp(safeXp)
        val next = nextTierForLevel(cur.level) ?: return 1f
        val span = (next.requiredXp - cur.requiredXp).coerceAtLeast(1L)
        val gained = (safeXp - cur.requiredXp).coerceAtLeast(0L)
        return (gained.toDouble() / span.toDouble()).toFloat().coerceIn(0f, 1f)
    }

    fun iconUrlForLevel(level: Int): String? {
        val safeLevel = level.coerceIn(0, MAX_LEVEL)
        if (safeLevel == 0) {
            return zeroLevelIconUrl
        }
        val exactBracket = iconBrackets.firstOrNull { safeLevel in it.minLevel..it.maxLevel }
        if (exactBracket?.remoteAsset != null) {
            return exactBracket.remoteAsset.url
        }
        return iconBrackets
            .filter { it.minLevel <= safeLevel && it.remoteAsset != null }
            .maxByOrNull { it.minLevel }
            ?.remoteAsset
            ?.url
    }

    fun entryShowUrlForLevel(level: Int): String? {
        val safeLevel = level.coerceIn(0, MAX_LEVEL)
        if (safeLevel < 1) return null
        return entryShowTiers
            .filter { it.unlockLevel <= safeLevel && it.remoteAsset != null }
            .maxByOrNull { it.unlockLevel }
            ?.remoteAsset
            ?.url
    }

    fun mergeRemoteItems(items: List<R2CatalogItem>) {
        val iconItems = items.filter {
            val c = it.category.trim().lowercase()
            c == "level_icon" || c == "level-icon" || c == "level icon"
        }
        val entryItems = items.filter {
            val c = it.category.trim().lowercase()
            c == "level_entry_show" || c == "level-entry-show" || c == "entry_show" || c == "entry show"
        }

        // Map R2 level_icon assets -> zero icon + 21 brackets (Lv.1~9 .. Lv.200)
        var resolvedZeroUrl: String? = null
        val bracketMap = mutableMapOf<Int, R2CatalogItem>()
        val unmatchedIcons = mutableListOf<R2CatalogItem>()

        for (item in iconItems.sortedBy { it.key.lowercase() }) {
            val parsedRange = extractLevelRange(item)
            if (parsedRange != null) {
                val targetStart = parsedRange.first
                if (targetStart == 0 && parsedRange.last == 0) {
                    resolvedZeroUrl = item.url
                } else {
                    val bracketIdx = bracketRanges.indexOfFirst { r ->
                        targetStart in r || r.first == targetStart
                    }
                    if (bracketIdx >= 0 && !bracketMap.containsKey(bracketIdx)) {
                        bracketMap[bracketIdx] = item
                    } else {
                        unmatchedIcons += item
                    }
                }
            } else {
                unmatchedIcons += item
            }
        }
        for (extra in unmatchedIcons) {
            val emptyIdx = bracketRanges.indices.firstOrNull { !bracketMap.containsKey(it) } ?: break
            bracketMap[emptyIdx] = extra
        }

        val nextBrackets = bracketRanges.mapIndexed { idx, range ->
            LevelIconBracket(
                minLevel = range.first,
                maxLevel = range.last,
                label = if (range.first == range.last) "Lv.${range.first}" else "Lv.${range.first}~${range.last}",
                remoteAsset = bracketMap[idx]
            )
        }

        // Map R2 level_entry_show assets -> 21 Entry Show thresholds (1, 10, 20, ..., 200)
        val entryMap = mutableMapOf<Int, R2CatalogItem>()
        val unmatchedEntries = mutableListOf<R2CatalogItem>()
        for (item in entryItems.sortedBy { it.key.lowercase() }) {
            val parsedRange = extractLevelRange(item)
            if (parsedRange != null) {
                val lv = parsedRange.first
                val idx = entryThresholds.indexOfLast { it <= lv }.takeIf { it >= 0 }
                    ?: entryThresholds.indexOfFirst { it >= lv }
                if (idx >= 0 && !entryMap.containsKey(idx)) {
                    entryMap[idx] = item
                } else {
                    unmatchedEntries += item
                }
            } else {
                unmatchedEntries += item
            }
        }
        for (extra in unmatchedEntries) {
            val emptyIdx = entryThresholds.indices.firstOrNull { !entryMap.containsKey(it) } ?: break
            entryMap[emptyIdx] = extra
        }

        val nextEntries = entryThresholds.mapIndexed { idx, lv ->
            LevelEntryShowTier(
                unlockLevel = lv,
                title = "Reach Lv.$lv",
                remoteAsset = entryMap[idx]
            )
        }

        val changed = zeroLevelIconUrl != resolvedZeroUrl ||
            iconBrackets != nextBrackets ||
            entryShowTiers != nextEntries

        zeroLevelIconUrl = resolvedZeroUrl
        iconBrackets = nextBrackets
        entryShowTiers = nextEntries
        if (changed) {
            catalogRevision++
        }
    }

    private fun extractLevelRange(item: R2CatalogItem): IntRange? {
        val rawStem = item.key.substringAfterLast('/').substringBeforeLast('.').trim()
        val candidates = listOf(rawStem, item.name.trim())

        val rangeRegex = Regex("""(?:^|\D)(\d{1,3})\s*[-_~]\s*(\d{1,3})(?:\D|$)""")
        for (text in candidates) {
            val m = rangeRegex.find(text)
            if (m != null) {
                val a = m.groupValues[1].toIntOrNull()
                val b = m.groupValues[2].toIntOrNull()
                if (a != null && b != null && a in 0..MAX_LEVEL && b in a..MAX_LEVEL) {
                    return a..b
                }
            }
        }

        val singleRegex = Regex("""(?:^|[^0-9])(?:lv|lvl|level)?\s*[-_.]?\s*(\d{1,3})(?:$|[^0-9])""", RegexOption.IGNORE_CASE)
        for (text in candidates) {
            val m = singleRegex.find(text)
            if (m != null) {
                val n = m.groupValues[1].toIntOrNull()
                if (n != null && n in 0..MAX_LEVEL) {
                    return n..n
                }
            }
        }
        return null
    }
}
