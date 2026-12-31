package com.oralive.ora_live.ui.components

import android.content.Context
import com.oralive.ora_live.data.CloudflareR2Uploader
import com.oralive.ora_live.data.ProfileStoreData
import com.oralive.ora_live.data.RoomEmojiCatalog
import com.oralive.ora_live.data.RoomGiftCatalog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext

/**
 * Warms room catalogs and downloads all gift/emoji media in parallel with a bounded
 * concurrency limit so the gift and emoji sheets show every item immediately on open.
 */
object RoomCatalogPrefetcher {
    private val downloadSemaphore = Semaphore(6)

    suspend fun warmRoomCatalogs(context: Context) = withContext(Dispatchers.IO) {
        runCatching {
            RoomEmojiCatalog.mergeRemote(CloudflareR2Uploader.fetchEmojiCatalog())
            CloudflareR2Uploader.fetchR2Catalog()?.let { catalog ->
                ProfileStoreData.mergeRemoteCatalog(catalog)
                RoomGiftCatalog.mergeRemoteGifts(catalog.publicItems + catalog.hiddenItems)
            }
        }
        val urls = (RoomGiftCatalog.allGifts.mapNotNull { it.mediaUrl } +
            RoomEmojiCatalog.emojis.mapNotNull { it.url })
            .map { it.trim() }
            .distinct()
        warmMedia(context, urls)
    }

    suspend fun warmMedia(context: Context, rawUrls: List<String>) = withContext(Dispatchers.IO) {
        val urls = rawUrls.map { it.trim() }
            .distinct()
            .filter { it.startsWith("http://", true) || it.startsWith("https://", true) }
        if (urls.isEmpty()) return@withContext
        coroutineScope {
            urls.map { url ->
                async(Dispatchers.IO) {
                    downloadSemaphore.withPermit {
                        runCatching {
                            RoomEntryVideoPrefetcher.downloadNow(context, url)
                            if (url.contains(".svga", ignoreCase = true)) {
                                AuraSvgaParser.getOrLoadIconBitmap(context, url)
                            }
                        }
                    }
                }
            }.awaitAll()
        }
        Unit
    }
}
