package com.oralive.ora_live.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.security.MessageDigest
import java.util.concurrent.atomic.AtomicBoolean

object AppIconSlot {
    // Bottom Navigation Bar
    const val NAV_HOME = "nav_home"
    const val NAV_HOME_ACTIVE = "nav_home_active"
    const val NAV_DISCOVER = "nav_discover"
    const val NAV_DISCOVER_ACTIVE = "nav_discover_active"
    const val NAV_MESSAGES = "nav_messages"
    const val NAV_MESSAGES_ACTIVE = "nav_messages_active"
    const val NAV_PROFILE = "nav_profile"
    const val NAV_PROFILE_ACTIVE = "nav_profile_active"

    // Home Page
    const val HOME_MY_ROOM = "home_my_room"
    const val HOME_CREATE_ROOM = "home_create_room"
    const val HOME_SEARCH = "home_search"
    const val HOME_NOTIFICATIONS = "home_notifications"
    const val HOME_MIC = "home_mic"

    // Discover Page
    const val DISCOVER_WALLET = "discover_wallet"
    const val DISCOVER_RANKING = "discover_ranking"
    const val DISCOVER_MOMENTS = "discover_moments"
    const val DISCOVER_ADD_MOMENT = "discover_add_moment"
    const val DISCOVER_LIKE = "discover_like"
    const val DISCOVER_LIKE_ACTIVE = "discover_like_active"
    const val DISCOVER_COMMENT = "discover_comment"
    const val DISCOVER_GIFT = "discover_gift"
    const val DISCOVER_SHARE = "discover_share"

    // Messages / Chat Page
    const val MESSAGES_SEARCH = "messages_search"
    const val MESSAGES_DELETE = "messages_delete"

    // Room Page
    const val ROOM_MIC_ON = "room_mic_on"
    const val ROOM_MIC_OFF = "room_mic_off"
    const val ROOM_SPEAKER_ON = "room_speaker_on"
    const val ROOM_SPEAKER_OFF = "room_speaker_off"
    const val ROOM_EMOJI = "room_emoji"
    const val ROOM_CHAT = "room_chat"
    const val ROOM_GIFT = "room_gift"
    const val ROOM_MENU = "room_menu"
    const val ROOM_MUSIC = "room_music"
    const val ROOM_YOUTUBE = "room_youtube"
    const val ROOM_SHARE = "room_share"
    const val ROOM_CLEAR_CHAT = "room_clear_chat"
    const val ROOM_WALLPAPER = "room_wallpaper"
    const val ROOM_SEAT = "room_seat"
    const val ROOM_SEAT_LOCKED = "room_seat_locked"
    const val ROOM_MEMBERS = "room_members"
    const val ROOM_EDIT = "room_edit"
    const val ROOM_SETTING = "room_setting"
    const val ROOM_REPORT = "room_report"
    const val ROOM_EXIT = "room_exit"
    const val ROOM_MINIMIZE = "room_minimize"
    const val ROOM_SEND = "room_send"

    // Profile Page
    const val PROFILE_EDIT = "profile_edit"
    const val PROFILE_COPY = "profile_copy"
    const val PROFILE_WALLET = "profile_wallet"
    const val PROFILE_VIP = "profile_vip"
    const val PROFILE_SHOP = "profile_shop"
    const val PROFILE_BACKPACK = "profile_backpack"
    const val PROFILE_DATA_CENTER = "profile_data_center"
    const val PROFILE_FAMILY = "profile_family"
    const val PROFILE_SETTINGS = "profile_settings"
    const val PROFILE_CP = "profile_cp"
    const val PROFILE_THEME = "profile_theme"

    // Profile Wall Page
    const val WALL_BACK = "wall_back"
    const val WALL_EDIT = "wall_edit"
    const val WALL_CAMERA = "wall_camera"
    const val WALL_SET_WALL = "wall_set_wall"
    const val WALL_FOLLOW = "wall_follow"
    const val WALL_FOLLOWED = "wall_followed"
    const val WALL_CHAT = "wall_chat"
    const val WALL_HONORS = "wall_honors"
    const val WALL_FAMILY = "wall_family"
    const val WALL_GIFT = "wall_gift"
    const val WALL_DIAMOND = "wall_diamond"
}

data class InstalledAppIcon(
    val slot: String,
    val filePath: String,
    val ext: String,
    val remoteUrl: String,
    val size: Long,
    val uploaded: String
)

/**
 * Installs dynamic app UI icons from Cloudflare R2 (`app icon/`) once into private hidden app
 * internal storage (`filesDir/.ora_sys_ui/`), never exposing them to public storage/gallery and
 * never re-downloading unchanged files from Cloudflare.
 */
object AppIconPackManager {

    private const val HIDDEN_DIR_NAME = ".ora_sys_ui"
    private const val MANIFEST_NAME = ".manifest.json"
    private const val PACK_FORMAT_VERSION = 2
    private const val GENTLE_DOWNLOAD_STEP_MS = 90L

    private val fullCardBannerSlots = setOf(
        AppIconSlot.PROFILE_WALLET,
        AppIconSlot.PROFILE_VIP
    )

    private val syncInProgress = AtomicBoolean(false)
    private val manifestLock = Any()

    var revision by mutableIntStateOf(0)
        private set

    private val installedMap = mutableStateMapOf<String, InstalledAppIcon>()

    private val aliasToCanonical: Map<String, String> = mapOf(
        // Bottom Nav
        "nav_home" to AppIconSlot.NAV_HOME,
        "nav_home_active" to AppIconSlot.NAV_HOME_ACTIVE,
        "bottom_home" to AppIconSlot.NAV_HOME,
        "tab_home" to AppIconSlot.NAV_HOME,
        "home" to AppIconSlot.NAV_HOME,
        "home_tab" to AppIconSlot.NAV_HOME,

        "nav_discover" to AppIconSlot.NAV_DISCOVER,
        "nav_discover_active" to AppIconSlot.NAV_DISCOVER_ACTIVE,
        "bottom_discover" to AppIconSlot.NAV_DISCOVER,
        "tab_discover" to AppIconSlot.NAV_DISCOVER,
        "discover" to AppIconSlot.NAV_DISCOVER,
        "discover_tab" to AppIconSlot.NAV_DISCOVER,

        "nav_messages" to AppIconSlot.NAV_MESSAGES,
        "nav_messages_active" to AppIconSlot.NAV_MESSAGES_ACTIVE,
        "nav_chat" to AppIconSlot.NAV_MESSAGES,
        "bottom_messages" to AppIconSlot.NAV_MESSAGES,
        "bottom_chat" to AppIconSlot.NAV_MESSAGES,
        "tab_messages" to AppIconSlot.NAV_MESSAGES,
        "tab_chat" to AppIconSlot.NAV_MESSAGES,
        "messages" to AppIconSlot.NAV_MESSAGES,
        "chat" to AppIconSlot.NAV_MESSAGES,

        "nav_profile" to AppIconSlot.NAV_PROFILE,
        "nav_profile_active" to AppIconSlot.NAV_PROFILE_ACTIVE,
        "bottom_profile" to AppIconSlot.NAV_PROFILE,
        "tab_profile" to AppIconSlot.NAV_PROFILE,
        "profile" to AppIconSlot.NAV_PROFILE,
        "profile_tab" to AppIconSlot.NAV_PROFILE,

        // Home Page
        "home_my_room" to AppIconSlot.HOME_MY_ROOM,
        "home_room" to AppIconSlot.HOME_MY_ROOM,
        "my_room" to AppIconSlot.HOME_MY_ROOM,
        "home_create_room" to AppIconSlot.HOME_CREATE_ROOM,
        "home_add_room" to AppIconSlot.HOME_CREATE_ROOM,
        "create_room" to AppIconSlot.HOME_CREATE_ROOM,
        "home_search" to AppIconSlot.HOME_SEARCH,
        "search" to AppIconSlot.HOME_SEARCH,
        "home_notifications" to AppIconSlot.HOME_NOTIFICATIONS,
        "home_notification" to AppIconSlot.HOME_NOTIFICATIONS,
        "home_bell" to AppIconSlot.HOME_NOTIFICATIONS,
        "notifications" to AppIconSlot.HOME_NOTIFICATIONS,
        "notification" to AppIconSlot.HOME_NOTIFICATIONS,
        "home_mic" to AppIconSlot.HOME_MIC,
        "home_room_mic" to AppIconSlot.HOME_MIC,
        "home_live_mic" to AppIconSlot.HOME_MIC,

        // Discover Page
        "discover_wallet" to AppIconSlot.DISCOVER_WALLET,
        "discover_diamond" to AppIconSlot.DISCOVER_WALLET,
        "discover_diamonds" to AppIconSlot.DISCOVER_WALLET,
        "discover_ranking" to AppIconSlot.DISCOVER_RANKING,
        "discover_trophy" to AppIconSlot.DISCOVER_RANKING,
        "ranking" to AppIconSlot.DISCOVER_RANKING,
        "discover_moments" to AppIconSlot.DISCOVER_MOMENTS,
        "discover_feed" to AppIconSlot.DISCOVER_MOMENTS,
        "moments" to AppIconSlot.DISCOVER_MOMENTS,
        "discover_add_moment" to AppIconSlot.DISCOVER_ADD_MOMENT,
        "discover_create_moment" to AppIconSlot.DISCOVER_ADD_MOMENT,
        "discover_create_post" to AppIconSlot.DISCOVER_ADD_MOMENT,
        "add_moment" to AppIconSlot.DISCOVER_ADD_MOMENT,
        "discover_like" to AppIconSlot.DISCOVER_LIKE,
        "discover_like_active" to AppIconSlot.DISCOVER_LIKE_ACTIVE,
        "discover_heart" to AppIconSlot.DISCOVER_LIKE,
        "moment_like" to AppIconSlot.DISCOVER_LIKE,
        "discover_comment" to AppIconSlot.DISCOVER_COMMENT,
        "moment_comment" to AppIconSlot.DISCOVER_COMMENT,
        "discover_gift" to AppIconSlot.DISCOVER_GIFT,
        "moment_gift" to AppIconSlot.DISCOVER_GIFT,
        "discover_share" to AppIconSlot.DISCOVER_SHARE,
        "moment_share" to AppIconSlot.DISCOVER_SHARE,

        // Messages Page
        "messages_search" to AppIconSlot.MESSAGES_SEARCH,
        "chat_search" to AppIconSlot.MESSAGES_SEARCH,
        "messages_delete" to AppIconSlot.MESSAGES_DELETE,
        "messages_clear" to AppIconSlot.MESSAGES_DELETE,
        "chat_delete" to AppIconSlot.MESSAGES_DELETE,
        "chat_clear" to AppIconSlot.MESSAGES_DELETE,

        // Room Page
        "room_mic_on" to AppIconSlot.ROOM_MIC_ON,
        "room_mic" to AppIconSlot.ROOM_MIC_ON,
        "mic_on" to AppIconSlot.ROOM_MIC_ON,
        "mic" to AppIconSlot.ROOM_MIC_ON,
        "room_mic_off" to AppIconSlot.ROOM_MIC_OFF,
        "mic_off" to AppIconSlot.ROOM_MIC_OFF,
        "room_speaker_on" to AppIconSlot.ROOM_SPEAKER_ON,
        "room_speaker" to AppIconSlot.ROOM_SPEAKER_ON,
        "speaker_on" to AppIconSlot.ROOM_SPEAKER_ON,
        "speaker" to AppIconSlot.ROOM_SPEAKER_ON,
        "room_speaker_off" to AppIconSlot.ROOM_SPEAKER_OFF,
        "speaker_off" to AppIconSlot.ROOM_SPEAKER_OFF,
        "room_emoji" to AppIconSlot.ROOM_EMOJI,
        "emoji" to AppIconSlot.ROOM_EMOJI,
        "room_chat" to AppIconSlot.ROOM_CHAT,
        "room_message" to AppIconSlot.ROOM_CHAT,
        "room_comment" to AppIconSlot.ROOM_CHAT,
        "room_gift" to AppIconSlot.ROOM_GIFT,
        "gift" to AppIconSlot.ROOM_GIFT,
        "room_menu" to AppIconSlot.ROOM_MENU,
        "room_more" to AppIconSlot.ROOM_MENU,
        "room_grid" to AppIconSlot.ROOM_MENU,
        "room_music" to AppIconSlot.ROOM_MUSIC,
        "music" to AppIconSlot.ROOM_MUSIC,
        "room_youtube" to AppIconSlot.ROOM_YOUTUBE,
        "room_video" to AppIconSlot.ROOM_YOUTUBE,
        "youtube" to AppIconSlot.ROOM_YOUTUBE,
        "room_share" to AppIconSlot.ROOM_SHARE,
        "room_clear_chat" to AppIconSlot.ROOM_CLEAR_CHAT,
        "room_clean" to AppIconSlot.ROOM_CLEAR_CHAT,
        "clear_chat" to AppIconSlot.ROOM_CLEAR_CHAT,
        "room_wallpaper" to AppIconSlot.ROOM_WALLPAPER,
        "room_theme" to AppIconSlot.ROOM_WALLPAPER,
        "wallpaper" to AppIconSlot.ROOM_WALLPAPER,
        "room_seat" to AppIconSlot.ROOM_SEAT,
        "room_seat_empty" to AppIconSlot.ROOM_SEAT,
        "room_sofa" to AppIconSlot.ROOM_SEAT,
        "sofa" to AppIconSlot.ROOM_SEAT,
        "seat" to AppIconSlot.ROOM_SEAT,
        "room_seat_locked" to AppIconSlot.ROOM_SEAT_LOCKED,
        "room_lock" to AppIconSlot.ROOM_SEAT_LOCKED,
        "seat_lock" to AppIconSlot.ROOM_SEAT_LOCKED,
        "room_members" to AppIconSlot.ROOM_MEMBERS,
        "room_users" to AppIconSlot.ROOM_MEMBERS,
        "members" to AppIconSlot.ROOM_MEMBERS,
        "room_edit" to AppIconSlot.ROOM_EDIT,
        "room_setting" to AppIconSlot.ROOM_SETTING,
        "room_settings" to AppIconSlot.ROOM_SETTING,
        "room_report_room" to AppIconSlot.ROOM_REPORT,
        "room_report" to AppIconSlot.ROOM_REPORT,
        "room_exit" to AppIconSlot.ROOM_EXIT,
        "room_close" to AppIconSlot.ROOM_EXIT,
        "room_leave" to AppIconSlot.ROOM_EXIT,
        "room_minimize" to AppIconSlot.ROOM_MINIMIZE,
        "minimize" to AppIconSlot.ROOM_MINIMIZE,
        "room_send" to AppIconSlot.ROOM_SEND,
        "send" to AppIconSlot.ROOM_SEND,

        // Profile Page
        "profile_edit" to AppIconSlot.PROFILE_EDIT,
        "edit_profile" to AppIconSlot.PROFILE_EDIT,
        "profile_copy" to AppIconSlot.PROFILE_COPY,
        "copy_uid" to AppIconSlot.PROFILE_COPY,
        "profile_wallet" to AppIconSlot.PROFILE_WALLET,
        "profile_diamonds" to AppIconSlot.PROFILE_WALLET,
        "wallet" to AppIconSlot.PROFILE_WALLET,
        "profile_vip" to AppIconSlot.PROFILE_VIP,
        "vip" to AppIconSlot.PROFILE_VIP,
        "profile_shop" to AppIconSlot.PROFILE_SHOP,
        "profile_store" to AppIconSlot.PROFILE_SHOP,
        "shop" to AppIconSlot.PROFILE_SHOP,
        "store" to AppIconSlot.PROFILE_SHOP,
        "profile_backpack" to AppIconSlot.PROFILE_BACKPACK,
        "profile_bag" to AppIconSlot.PROFILE_BACKPACK,
        "backpack" to AppIconSlot.PROFILE_BACKPACK,
        "profile_data_center" to AppIconSlot.PROFILE_DATA_CENTER,
        "profile_insights" to AppIconSlot.PROFILE_DATA_CENTER,
        "profile_level" to AppIconSlot.PROFILE_DATA_CENTER,
        "data_center" to AppIconSlot.PROFILE_DATA_CENTER,
        "profile_family" to AppIconSlot.PROFILE_FAMILY,
        "family" to AppIconSlot.PROFILE_FAMILY,
        "profile_settings" to AppIconSlot.PROFILE_SETTINGS,
        "settings" to AppIconSlot.PROFILE_SETTINGS,
        "profile_cp" to AppIconSlot.PROFILE_CP,
        "cp" to AppIconSlot.PROFILE_CP,
        "profile_theme" to AppIconSlot.PROFILE_THEME,
        "theme_switch" to AppIconSlot.PROFILE_THEME,
        "dark_mode" to AppIconSlot.PROFILE_THEME,

        // Wall Page
        "wall_back" to AppIconSlot.WALL_BACK,
        "wall_edit" to AppIconSlot.WALL_EDIT,
        "wall_camera" to AppIconSlot.WALL_CAMERA,
        "wall_cover" to AppIconSlot.WALL_CAMERA,
        "wall_set_wall" to AppIconSlot.WALL_SET_WALL,
        "wall_follow" to AppIconSlot.WALL_FOLLOW,
        "wall_followed" to AppIconSlot.WALL_FOLLOWED,
        "wall_add_friend" to AppIconSlot.WALL_FOLLOW,
        "wall_chat" to AppIconSlot.WALL_CHAT,
        "wall_message" to AppIconSlot.WALL_CHAT,
        "wall_honors" to AppIconSlot.WALL_HONORS,
        "wall_trophy" to AppIconSlot.WALL_HONORS,
        "wall_ranking" to AppIconSlot.WALL_HONORS,
        "wall_family" to AppIconSlot.WALL_FAMILY,
        "wall_gift" to AppIconSlot.WALL_GIFT,
        "wall_gift_wall" to AppIconSlot.WALL_GIFT,
        "wall_diamond" to AppIconSlot.WALL_DIAMOND,
        "wall_top_gifter" to AppIconSlot.WALL_DIAMOND
    )

    private fun hiddenDir(context: Context): File {
        val dir = File(context.applicationContext.filesDir, HIDDEN_DIR_NAME)
        if (!dir.exists()) {
            dir.mkdirs()
        }
        val noMedia = File(dir, ".nomedia")
        if (!noMedia.exists()) {
            runCatching { noMedia.createNewFile() }
        }
        return dir
    }

    private fun hashedLocalFilename(slot: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(slot.toByteArray(Charsets.UTF_8))
        val hex = digest.take(10).joinToString("") { "%02x".format(it) }
        return "i_$hex.dat"
    }

    fun resolveInstalledIcon(slot: String): InstalledAppIcon? {
        val direct = installedMap[slot]
        if (direct != null && File(direct.filePath).let { it.exists() && it.length() > 0L }) {
            return direct
        }
        return null
    }

    suspend fun loadCachedManifest(context: Context) = withContext(Dispatchers.IO) {
        val dir = hiddenDir(context)
        val manifestFile = File(dir, MANIFEST_NAME)
        if (!manifestFile.exists()) return@withContext
        val parsed = synchronized(manifestLock) {
            runCatching {
                val arr = JSONArray(manifestFile.readText())
                val out = mutableMapOf<String, InstalledAppIcon>()
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val slot = o.optString("slot")
                    val localName = o.optString("localName")
                    val f = File(dir, localName)
                    val ver = o.optInt("v", 1)
                    if (slot.isNotBlank() && localName.isNotBlank() && f.exists() && f.length() > 0L) {
                        out[slot] = InstalledAppIcon(
                            slot = slot,
                            filePath = f.absolutePath,
                            ext = o.optString("ext", "png"),
                            remoteUrl = o.optString("url"),
                            size = o.optLong("size", 0L),
                            uploaded = "${o.optString("uploaded")}|v$ver"
                        )
                    }
                }
                out
            }.getOrDefault(emptyMap())
        }
        withContext(Dispatchers.Main) {
            installedMap.clear()
            installedMap.putAll(parsed)
            revision++
        }
    }

    /**
     * Checks Cloudflare R2 `app icon/` manifest once on launch and gradually downloads only
     * new or changed icons into hidden private storage (`filesDir/.ora_sys_ui/`).
     */
    suspend fun syncAndInstallGradually(context: Context) = withContext(Dispatchers.IO) {
        loadCachedManifest(context)
        if (!syncInProgress.compareAndSet(false, true)) return@withContext
        try {
            val remoteList = CloudflareR2Uploader.fetchRemoteAppIcons(forceRefresh = true) ?: return@withContext
            val dir = hiddenDir(context)
            val resolvedEntries = linkedMapOf<String, AppIconRemoteEntry>()
            for (item in remoteList) {
                val slot = resolveSlotForRemoteKey(item)
                if (slot.isNotBlank() && !resolvedEntries.containsKey(slot)) {
                    resolvedEntries[slot] = item
                }
            }

            // Read current manifest map
            val currentBySlot = readManifestMapSync(dir).toMutableMap()

            // Remove deleted icons from disk and manifest
            val activeLocalNames = mutableSetOf<String>()
            val removedSlots = currentBySlot.keys.filter { !resolvedEntries.containsKey(it) }
            removedSlots.forEach { currentBySlot.remove(it) }

            // Collect only icons that aren't installed yet or changed on Cloudflare
            val pendingDownloads = mutableListOf<Pair<String, AppIconRemoteEntry>>()
            for ((slot, remote) in resolvedEntries) {
                val existing = currentBySlot[slot]
                val existingFile = existing?.let { File(it.filePath) }
                val versionedUploaded = "${remote.uploaded}|v$PACK_FORMAT_VERSION"
                val isUnchanged = existing != null &&
                    existingFile != null &&
                    existingFile.exists() &&
                    existingFile.length() > 0L &&
                    existing.remoteUrl == remote.url &&
                    existing.size == remote.size &&
                    existing.uploaded == versionedUploaded
                if (isUnchanged && existing != null) {
                    activeLocalNames += existingFile!!.name
                } else {
                    pendingDownloads += slot to remote
                }
            }

            // Delete orphan files so hidden storage stays tiny & clean
            dir.listFiles()?.forEach { f ->
                if (f.name != MANIFEST_NAME && f.name != ".nomedia" &&
                    f.name.startsWith("i_") && f.name.endsWith(".dat") &&
                    !activeLocalNames.contains(f.name) &&
                    pendingDownloads.none { hashedLocalFilename(it.first) == f.name }
                ) {
                    runCatching { f.delete() }
                }
            }
            if (removedSlots.isNotEmpty()) {
                writeManifestMapSync(dir, currentBySlot)
                withContext(Dispatchers.Main) {
                    installedMap.clear()
                    installedMap.putAll(currentBySlot)
                    revision++
                }
            }

            // Install missing/updated icons gradually, 1 by 1, without stressing UI or audio
            for ((slot, remote) in pendingDownloads) {
                val rawBytes = CloudflareR2Uploader.downloadBytesBlocking(remote.url)
                if (rawBytes != null && rawBytes.isNotEmpty()) {
                    val ext = remote.url
                        .substringBefore('?')
                        .substringBefore('#')
                        .substringAfterLast('.', "png")
                        .lowercase()
                    val finalBytes = processIconBytes(rawBytes, slot, ext)
                    val localName = hashedLocalFilename(slot)
                    val targetFile = File(dir, localName)
                    val tmpFile = File(dir, "$localName.tmp")
                    runCatching {
                        tmpFile.writeBytes(finalBytes)
                        if (targetFile.exists()) targetFile.delete()
                        if (!tmpFile.renameTo(targetFile)) {
                            targetFile.writeBytes(finalBytes)
                            tmpFile.delete()
                        }
                    }.onSuccess {
                        val installed = InstalledAppIcon(
                            slot = slot,
                            filePath = targetFile.absolutePath,
                            ext = ext,
                            remoteUrl = remote.url,
                            size = remote.size,
                            uploaded = "${remote.uploaded}|v$PACK_FORMAT_VERSION"
                        )
                        currentBySlot[slot] = installed
                        writeManifestMapSync(dir, currentBySlot)
                        withContext(Dispatchers.Main) {
                            installedMap[slot] = installed
                            revision++
                        }
                    }
                }
                delay(GENTLE_DOWNLOAD_STEP_MS)
            }
        } finally {
            syncInProgress.set(false)
        }
    }

    private fun resolveSlotForRemoteKey(item: AppIconRemoteEntry): String {
        val rawRel = item.key
            .removePrefix("app icon/")
            .removePrefix("app_icon/")
            .removePrefix("app-icon/")
            .substringBeforeLast('.')
        val normalizedPath = rawRel
            .lowercase()
            .replace(Regex("[^a-z0-9]+"), "_")
            .trim('_')
        val normalizedLeaf = rawRel
            .substringAfterLast('/')
            .lowercase()
            .replace(Regex("[^a-z0-9]+"), "_")
            .trim('_')

        return aliasToCanonical[normalizedPath]
            ?: aliasToCanonical[normalizedLeaf]
            ?: normalizedPath
    }

    private fun readManifestMapSync(dir: File): Map<String, InstalledAppIcon> {
        val manifestFile = File(dir, MANIFEST_NAME)
        if (!manifestFile.exists()) return emptyMap()
        return synchronized(manifestLock) {
            runCatching {
                val arr = JSONArray(manifestFile.readText())
                buildMap {
                    for (i in 0 until arr.length()) {
                        val o = arr.optJSONObject(i) ?: continue
                        val slot = o.optString("slot")
                        val localName = o.optString("localName")
                        val f = File(dir, localName)
                        if (slot.isNotBlank() && localName.isNotBlank()) {
                            put(
                                slot,
                                InstalledAppIcon(
                                    slot = slot,
                                    filePath = f.absolutePath,
                                    ext = o.optString("ext", "png"),
                                    remoteUrl = o.optString("url"),
                                    size = o.optLong("size", 0L),
                                    uploaded = "${o.optString("uploaded")}|v${o.optInt("v", 1)}"
                                )
                            )
                        }
                    }
                }
            }.getOrDefault(emptyMap())
        }
    }

    private fun writeManifestMapSync(dir: File, map: Map<String, InstalledAppIcon>) {
        val manifestFile = File(dir, MANIFEST_NAME)
        synchronized(manifestLock) {
            val arr = JSONArray()
            map.values.forEach { entry ->
                arr.put(
                    JSONObject().apply {
                        put("slot", entry.slot)
                        put("localName", File(entry.filePath).name)
                        put("ext", entry.ext)
                        put("url", entry.remoteUrl)
                        put("size", entry.size)
                        put("uploaded", entry.uploaded.substringBefore("|v"))
                        put("v", PACK_FORMAT_VERSION)
                    }
                )
            }
            manifestFile.writeText(arr.toString())
        }
    }

    /**
     * Crops empty transparent outer borders from raster app icons so the artwork fills 100% of its
     * UI size naturally (full card banners like profile_wallet / profile_vip are kept untrimmed).
     */
    private fun processIconBytes(rawBytes: ByteArray, slot: String, ext: String): ByteArray {
        if (slot in fullCardBannerSlots || ext in setOf("svg", "svga", "gif")) {
            return rawBytes
        }
        return runCatching {
            val bmp = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size) ?: return rawBytes
            val w = bmp.width
            val h = bmp.height
            if (w <= 8 || h <= 8 || !bmp.hasAlpha()) {
                bmp.recycle()
                return rawBytes
            }
            val pixels = IntArray(w * h)
            bmp.getPixels(pixels, 0, w, 0, 0, w, h)
            var minX = w
            var minY = h
            var maxX = -1
            var maxY = -1
            for (y in 0 until h) {
                val rowOffset = y * w
                for (x in 0 until w) {
                    val alpha = (pixels[rowOffset + x] ushr 24) and 0xFF
                    if (alpha >= 18) {
                        if (x < minX) minX = x
                        if (x > maxX) maxX = x
                        if (y < minY) minY = y
                        if (y > maxY) maxY = y
                    }
                }
            }
            if (maxX < minX || maxY < minY) {
                bmp.recycle()
                return rawBytes
            }
            val pad = 2
            val cropL = (minX - pad).coerceAtLeast(0)
            val cropT = (minY - pad).coerceAtLeast(0)
            val cropR = (maxX + pad).coerceAtMost(w - 1)
            val cropB = (maxY + pad).coerceAtMost(h - 1)
            val cropW = (cropR - cropL + 1).coerceAtLeast(1)
            val cropH = (cropB - cropT + 1).coerceAtLeast(1)
            if (cropW >= w - 4 && cropH >= h - 4) {
                bmp.recycle()
                return rawBytes
            }
            val cropped = Bitmap.createBitmap(bmp, cropL, cropT, cropW, cropH)
            bmp.recycle()
            val out = ByteArrayOutputStream()
            cropped.compress(Bitmap.CompressFormat.PNG, 100, out)
            cropped.recycle()
            out.toByteArray().takeIf { it.isNotEmpty() } ?: rawBytes
        }.getOrDefault(rawBytes)
    }
}
