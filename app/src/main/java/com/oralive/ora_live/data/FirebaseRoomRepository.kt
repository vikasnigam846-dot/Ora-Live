package com.oralive.ora_live.data

import android.content.Context
import android.content.pm.ApplicationInfo
import android.telephony.TelephonyManager
import com.oralive.ora_live.auth.AuthManager
import com.oralive.ora_live.room.RoomChatMessage
import com.oralive.ora_live.room.RoomController
import com.oralive.ora_live.room.RoomEntryEvent
import com.oralive.ora_live.room.RoomGiftBannerEvent
import com.oralive.ora_live.room.RoomParticipant
import com.oralive.ora_live.room.RoomRole
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import android.os.Handler
import android.os.Looper
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.cancel
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class FirebaseRoomsSnapshot(
    val myRoomId: String = "",
    val rooms: List<LiveRoom> = emptyList(),
    val moderationMap: Map<String, RoomModerationState> = emptyMap()
)

data class FirebaseUserProfile(
    val googleUid: String = "",
    val ownerUid: String = "",
    val name: String = "",
    val username: String = "",
    val bio: String = "",
    val avatarUrl: String = "",
    val coverUrl: String = "",
    val country: String = "",
    val coin: Long = 0L,
    val diamond: Int = 100,
    val level: Int = 1,
    val wealthXp: Long = 0L,
    val noblePoints: Long = 0L,
    val isBanned: Boolean = false,
    val myRoomId: String = "",
    val equippedFrameId: String? = null,
    val equippedEntryId: String? = null,
    val equippedEntryUrl: String = "",
    val equippedEntryType: String = "",
    val equippedEntryEffectId: String? = null,
    val equippedEntryEffectUrl: String = "",
    val equippedBubbleId: String? = null,
    val equippedGiftPattiId: String? = null,
    val equippedProfileCardId: String? = null,
    val equippedProfileCardUrl: String = "",
    val equippedVipTitleId: String? = null,
    val equippedVipTitleUrl: String = "",
    val grantedItemIds: Set<String> = emptySet(),
    val grantedSpecialUid: String? = null,
    val grantedVipLevel: Int? = null,
    val backpackItemIds: Set<String> = emptySet()
)

data class RoomPresenceParticipant(
    val participant: RoomParticipant,
    val entryEffectId: String? = null,
    val entryPattiUrl: String = "",
    val vipLevel: Int = 0,
    val joinedAt: Long = 0L,
    val lastSeenAt: Long = 0L
)

data class FollowedUserProfile(
    val userId: String,
    val uid: String = "",
    val name: String = "Ora User",
    val avatarUrl: String = "",
    val isOnline: Boolean = false,
    val lastSeenAt: Long = 0L
)

data class LiveRoomRealtimeSnapshot(
    val roomId: String,
    val isLive: Boolean,
    val seatCount: Int,
    val presence: List<RoomPresenceParticipant>,
    val seatOccupants: Map<Int, RoomParticipant>,
    val seatLocks: Map<Int, Boolean>,
    val messages: List<RoomChatMessage>,
    val adminIds: Set<String>,
    val blockedUsers: List<RoomParticipant>,
    val kickedTimestamps: Map<String, Long>,
    val chatClearedAt: Long,
    val giftBanners: List<RoomGiftBannerEvent> = emptyList(),
    val entryEvents: List<RoomEntryEvent> = emptyList(),
    val savedMembers: List<RoomParticipant> = emptyList()
)

data class TopGifterEntry(
    val userId: String,
    val uid: String,
    val name: String,
    val avatarUrl: String = "",
    val frameId: String? = null,
    val totalDiamonds: Long = 0L
)

/** One pending/applied relationship request (Couple/CP, Friend, Brother, Sister). */
data class RelationshipRequest(
    val id: String = "",
    val fromUid: String = "",
    val fromName: String = "",
    val fromAvatarUrl: String = "",
    val toUid: String = "",
    val type: String = "",
    val price: Long = 0L,
    val status: String = "",
    val createdAt: Long = 0L
)

data class CpCelebrationEvent(
    val id: String = "",
    val type: String = "COUPLE",
    val fromUid: String = "",
    val fromName: String = "",
    val fromAvatarUrl: String = "",
    val toUid: String = "",
    val toName: String = "",
    val toAvatarUrl: String = "",
    val createdAt: Long = 0L
)

data class UserProfileWallData(
    val userId: String,
    val uid: String,
    val name: String,
    val bio: String = "",
    val avatarUrl: String = "",
    val coverUrl: String = "",
    val country: String = "",
    val equippedFrameId: String? = null,
    val equippedProfileCardId: String? = null,
    val equippedProfileCardUrl: String = "",
    val equippedVipTitleId: String? = null,
    val equippedVipTitleUrl: String = "",
    val vipLevel: Int = 0,
    val level: Int = 1,
    val wealthXp: Long = 0L,
    val charmTotal: Long = 0L,
    val followCount: Int = 0,
    val fansCount: Int = 0,
    val familyId: String = "",
    val familyName: String = "",
    val familyLogoUrl: String = "",
    val familyMembersCount: Int = 0,
    val cpPartnerUid: String = "",
    val cpPartnerName: String = "",
    val cpPartnerAvatarUrl: String = "",
    val cpPoints: Long = 0L,
    val friendPartnerUid: String = "",
    val friendPartnerName: String = "",
    val friendPartnerAvatarUrl: String = "",
    val brotherPartnerUid: String = "",
    val brotherPartnerName: String = "",
    val brotherPartnerAvatarUrl: String = "",
    val sisterPartnerUid: String = "",
    val sisterPartnerName: String = "",
    val sisterPartnerAvatarUrl: String = "",
    val receivedGifts: Map<String, Int> = emptyMap(),
    val topGifters: List<TopGifterEntry> = emptyList()
)

data class FirebaseUserRankRecord(
    val userId: String,
    val uid: String,
    val name: String,
    val avatarUrl: String = "",
    val country: String = "",
    val equippedFrameId: String? = null,
    val level: Int = 1,
    val wealthXp: Long = 0L,
    val wealthToday: Long = 0L,
    val wealthWeek: Long = 0L,
    val wealthMonth: Long = 0L,
    val giftToday: Long = 0L,
    val giftWeek: Long = 0L,
    val giftMonth: Long = 0L,
    val giftTotal: Long = 0L,
    val hostToday: Long = 0L,
    val hostWeek: Long = 0L,
    val hostMonth: Long = 0L,
    val hostTotal: Long = 0L,
    val followersCount: Int = 0
)

data class FirebaseFamilyRankRecord(
    val id: String,
    val name: String,
    val country: String = "",
    val leaderUid: String = "",
    val leaderName: String = "Leader",
    val leaderAvatarUrl: String = "",
    val leaderFrameId: String? = null,
    val memberCount: Int = 1,
    val pointsTotal: Long = 0L,
    val pointsToday: Long = 0L,
    val pointsWeek: Long = 0L,
    val pointsMonth: Long = 0L
)

sealed interface SeatTransactionOutcome {
    data object Success : SeatTransactionOutcome
    data object SeatFull : SeatTransactionOutcome
    data object SeatLocked : SeatTransactionOutcome
    data class Failed(val message: String) : SeatTransactionOutcome
}

class LiveRoomObserverHandle(
    val roomId: String,
    val registrations: List<ListenerRegistration>,
    val rtdbPresenceListener: ValueEventListener?,
    val emitHandler: Handler?,
    val emitRunnable: Runnable,
    val observerScope: CoroutineScope? = null
)

class LeaderboardObserverHandle(
    val registrations: List<ListenerRegistration>
)

object FirebaseRoomRepository {

    private const val COL_COUNTERS = "counters"
    private const val DOC_USER_COUNTER = "userCounter"
    private const val COL_USERS = "users"
    private const val COL_ROOMS = "rooms"
    private const val COL_ROOM_STATS = "roomStats"
    private const val COL_RANK_STATS = "rankStats"
    private const val COL_FAMILIES = "families"
    private const val COL_FOLLOWS = "follows"
    private const val COL_CHATS = "chats"
    private const val COL_USER_BLOCKS = "userBlocks"
    private const val COL_RELATIONSHIP_REQUESTS = "relationshipRequests"
    // Existing deployed Firestore rules allow signed-in reads, owner creates and updates
    // on the "moments" collection. Relationship docs live here with docKind markers so CP
    // works even before new rules are deployed. They are ignored by every moments feed.
    private const val COL_RELATIONSHIP_DOCS = "moments"
    private const val REL_DOC_KIND_REQUEST = "ora_relationship_request"
    private const val REL_DOC_KIND_CP_EVENT = "ora_cp_event"
    private const val SUB_DM_MESSAGES = "messages"

    private const val SUB_SEATS = "seats"
    private const val SUB_AUDIENCE = "audience"
    private const val SUB_CHAT = "chat"
    private const val SUB_MEMBERS = "members"
    private const val SUB_BLOCKED = "blocked"
    private const val SUB_KICKS = "kicks"
    private const val SUB_GIFT_BANNERS = "giftBanners"
    private const val SUB_ENTRY_EVENTS = "entryEvents"

    private const val RTDB_PRESENCE = "roomLivePresence"
    private const val RTDB_GRANTS = "usersByUid"
    private const val START_USER_UID = 10000L
    private const val BASE_ROOM_ID = 100000L
    // Must exceed 2x the 5-minute heartbeat so active seated users never vanish at 2 minutes.
    private const val PRESENCE_STALE_MS = 660_000L

    @Volatile
    private var isDebuggableBuild: Boolean = false

    @Volatile
    private var appContextRef: Context? = null

    private const val PREFS_DEDUPE = "aura_firestore_dedupe_cache"
    private val auraWriteTotal = java.util.concurrent.atomic.AtomicInteger(0)
    private val auraWriteByAction = java.util.concurrent.ConcurrentHashMap<String, java.util.concurrent.atomic.AtomicInteger>()

    private fun dedupePrefs(context: Context? = appContextRef) =
        (context?.applicationContext ?: context ?: appContextRef)
            ?.getSharedPreferences(PREFS_DEDUPE, Context.MODE_PRIVATE)

    private fun stableMapHash(map: Map<String, Any?>): Int {
        var h = 17
        map.entries.sortedBy { it.key }.forEach { (k, v) ->
            h = 31 * h + k.hashCode()
            h = 31 * h + v.toString().hashCode()
        }
        return h
    }

    internal fun getFirestore(context: Context): FirebaseFirestore? {
        appContextRef = context.applicationContext ?: context
        if (!AuthManager.isFirebaseConfigured(context)) return null
        isDebuggableBuild = (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
        return try {
            FirebaseFirestore.getInstance()
        } catch (_: Exception) {
            null
        }
    }

    private fun getDatabase(context: Context): FirebaseDatabase? {
        if (!AuthManager.isFirebaseConfigured(context)) return null
        return try {
            FirebaseDatabase.getInstance()
        } catch (_: Exception) {
            null
        }
    }

    fun currentAuthUid(): String {
        return try {
            FirebaseAuth.getInstance().currentUser?.uid.orEmpty()
        } catch (_: Exception) {
            ""
        }
    }

    private fun currentAuthEmail(): String {
        return try {
            FirebaseAuth.getInstance().currentUser?.email.orEmpty().trim().lowercase()
        } catch (_: Exception) {
            ""
        }
    }

    internal fun sanitizeKey(raw: String): String {
        return raw.replace(Regex("[.#$\\[\\]/]"), "_")
    }

    internal fun readStringSet(
        snap: com.google.firebase.firestore.DocumentSnapshot,
        field: String
    ): Set<String> {
        return (snap.get(field) as? List<*>)
            ?.mapNotNull { it?.toString()?.takeIf { s -> s.isNotBlank() } }
            ?.toSet()
            .orEmpty()
    }

    /** Stable @handle derived from the email local part or display name (no spaces / no real name). */
    fun deriveUsername(email: String = "", name: String = "", numericUid: String = ""): String {
        val fromEmail = email.trim().substringBefore("@")
            .replace(Regex("[^A-Za-z0-9_.]"), "")
        val fromName = name.trim().replace(Regex("\\s+"), "")
            .replace(Regex("[^A-Za-z0-9_.]"), "")
        val raw = fromEmail.ifBlank { fromName }
        return raw.ifBlank { "User${numericUid.ifBlank { "10000" }}" }.take(24)
    }

    fun computeRoomIdForUid(uid: Long): String {
        val safeUid = uid.coerceAtLeast(START_USER_UID)
        return (BASE_ROOM_ID + (safeUid - START_USER_UID)).toString()
    }

    fun computeRoomIdForUidString(uidStr: String): String {
        val num = uidStr.trim().toLongOrNull() ?: return ""
        return computeRoomIdForUid(num)
    }

    fun detectDeviceCountry(context: Context): String {
        val tm = context.getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager
        val iso = listOf(
            tm?.networkCountryIso.orEmpty(),
            tm?.simCountryIso.orEmpty(),
            Locale.getDefault().country
        ).firstOrNull { it.trim().length == 2 }.orEmpty().uppercase(Locale.US)
        if (iso.length == 2) {
            val name = Locale("", iso).getDisplayCountry(Locale.ENGLISH).trim()
            if (name.isNotBlank()) return name
        }
        return "India"
    }

    private fun indiaTimeZone(): TimeZone = TimeZone.getTimeZone("Asia/Kolkata")

    internal fun currentDayKey(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        sdf.timeZone = indiaTimeZone()
        return sdf.format(Date())
    }

    internal fun currentWeekKey(): String {
        val sdf = SimpleDateFormat("yyyy-'W'ww", Locale.US)
        sdf.timeZone = indiaTimeZone()
        return sdf.format(Date())
    }

    internal fun currentMonthKey(): String {
        val sdf = SimpleDateFormat("yyyy-MM", Locale.US)
        sdf.timeZone = indiaTimeZone()
        return sdf.format(Date())
    }

    private fun fromNetworkParticipantId(rawId: String, authUid: String): String {
        return if (authUid.isNotBlank() && rawId == authUid) RoomController.LOCAL_USER_ID else rawId
    }

    /**
     * Fetches existing Firestore user for [currentAuthUid], or atomically creates a new user
     * with sequential UID (1001, 1002, 1003...) via Firestore `counters/userCounter` transaction.
     * Existing UID, country, coin, diamond, and myRoomId are never overwritten on re-login.
     */
    internal fun logWrite(caller: String, docPath: String, writeCount: Int = 1) {
        if (!isDebuggableBuild) return
        val actionTotal = auraWriteByAction
            .getOrPut(caller) { java.util.concurrent.atomic.AtomicInteger(0) }
            .addAndGet(writeCount)
        val sessionTotal = auraWriteTotal.addAndGet(writeCount)
        val stack = Throwable().stackTrace
            .asSequence()
            .filter { frame ->
                frame.className.startsWith("com.oralive.ora_live") &&
                    frame.methodName != "logWrite"
            }
            .take(5)
            .joinToString(" <- ") { "${it.fileName}:${it.lineNumber}#${it.methodName}" }
        android.util.Log.d(
            "AURA_WRITE",
            "action=$caller +$writeCount actionTotal=$actionTotal sessionTotal=$sessionTotal docPath=$docPath"
        )
        android.util.Log.d("FirestoreWrite", "Caller: $caller docPath: $docPath stack=[$stack]")
    }

    private fun logListener(action: String, caller: String, path: String) {
        android.util.Log.d("FirestoreListener", "$action Caller: $caller path: $path")
    }

    private var cachedUserForAuthUid: String = ""
    private var cachedUserProfile: FirebaseUserProfile? = null
    private val syncedBackpackByUid = java.util.concurrent.ConcurrentHashMap<String, Set<String>>()
    private val lastUserProfilePayloadByUid = java.util.concurrent.ConcurrentHashMap<String, Map<String, Any>>()
    private val lastRankProfilePayloadHashByUid = java.util.concurrent.ConcurrentHashMap<String, Int>()
    private val lastEconomyPayloadHashByUid = java.util.concurrent.ConcurrentHashMap<String, Int>()
    private val lastRoomPayloadHashByRoom = java.util.concurrent.ConcurrentHashMap<String, Int>()
    private val lastModerationHashByRoom = java.util.concurrent.ConcurrentHashMap<String, Int>()
    private val lastBlockedIdsByRoom = java.util.concurrent.ConcurrentHashMap<String, Set<String>>()
    private val lastMemberSnapshotByRoom = java.util.concurrent.ConcurrentHashMap<String, Map<String, String>>()
    private val lastRoomLiveStateByRoom = java.util.concurrent.ConcurrentHashMap<String, Pair<Boolean, Int>>()
    private val lastSeatWriteByKey = java.util.concurrent.ConcurrentHashMap<String, Int>()

    private fun getSyncedBackpackCached(context: Context, authUid: String): Set<String> {
        syncedBackpackByUid[authUid]?.let { return it }
        val stored = dedupePrefs(context)?.getStringSet("backpack_$authUid", null)?.toSet().orEmpty()
        if (stored.isNotEmpty()) syncedBackpackByUid[authUid] = stored
        return stored
    }

    private fun saveSyncedBackpackCached(context: Context, authUid: String, items: Set<String>) {
        syncedBackpackByUid[authUid] = items
        dedupePrefs(context)?.edit()?.putStringSet("backpack_$authUid", items)?.apply()
    }

    private fun getIntHashCached(
        cache: java.util.concurrent.ConcurrentHashMap<String, Int>,
        prefKey: String,
        mapKey: String,
        context: Context
    ): Int? {
        cache[mapKey]?.let { return it }
        val prefs = dedupePrefs(context) ?: return null
        if (!prefs.contains(prefKey)) return null
        val value = prefs.getInt(prefKey, 0)
        cache[mapKey] = value
        return value
    }

    private fun putIntHashCached(
        cache: java.util.concurrent.ConcurrentHashMap<String, Int>,
        prefKey: String,
        mapKey: String,
        hash: Int,
        context: Context
    ) {
        cache[mapKey] = hash
        dedupePrefs(context)?.edit()?.putInt(prefKey, hash)?.apply()
    }

    private fun getMemberSnapshotCached(context: Context, roomId: String): Map<String, String> {
        lastMemberSnapshotByRoom[roomId]?.let { return it }
        val raw = dedupePrefs(context)?.getString("members_$roomId", null) ?: return emptyMap()
        return runCatching {
            val obj = org.json.JSONObject(raw)
            buildMap<String, String> {
                obj.keys().forEach { k -> put(k, obj.optString(k)) }
            }.also { lastMemberSnapshotByRoom[roomId] = it }
        }.getOrDefault(emptyMap())
    }

    private fun saveMemberSnapshotCached(context: Context, roomId: String, map: Map<String, String>) {
        lastMemberSnapshotByRoom[roomId] = map
        val obj = org.json.JSONObject()
        map.forEach { (k, v) -> obj.put(k, v) }
        dedupePrefs(context)?.edit()?.putString("members_$roomId", obj.toString())?.apply()
    }

    fun clearCachedUserProfile() {
        cachedUserForAuthUid = ""
        cachedUserProfile = null
        syncedBackpackByUid.clear()
        lastUserProfilePayloadByUid.clear()
        lastRankProfilePayloadHashByUid.clear()
        lastEconomyPayloadHashByUid.clear()
        lastEconomySync.clear()
        lastRoomPayloadHashByRoom.clear()
        lastModerationHashByRoom.clear()
        lastBlockedIdsByRoom.clear()
        lastMemberSnapshotByRoom.clear()
        lastRoomLiveStateByRoom.clear()
        lastSeatWriteByKey.clear()
        auraWriteTotal.set(0)
        auraWriteByAction.clear()
        dedupePrefs()?.edit()?.clear()?.apply()
    }

    suspend fun ensureOrFetchFirestoreUser(
        context: Context,
        fallbackName: String = "",
        fallbackPhotoUrl: String = "",
        email: String = ""
    ): FirebaseUserProfile? = ensureOrFetchFirestoreUserResult(
        context = context,
        fallbackName = fallbackName,
        fallbackPhotoUrl = fallbackPhotoUrl,
        email = email
    ).getOrNull()

    suspend fun ensureOrFetchFirestoreUserResult(
        context: Context,
        fallbackName: String = "",
        fallbackPhotoUrl: String = "",
        email: String = ""
    ): Result<FirebaseUserProfile> {
        val fs = getFirestore(context)
            ?: return Result.failure(
                IllegalStateException(
                    runtimeStr("Firebase is not configured", "फ़ायरबेस कॉन्फ़िगर नहीं है")
                )
            )
        val authUid = currentAuthUid()
        if (authUid.isBlank()) {
            return Result.failure(
                IllegalStateException(
                    runtimeStr("Authentication session missing. Please sign in again.", "लॉगिन सेशन नहीं मिला, दोबारा साइन इन करें।")
                )
            )
        }
        // Read profile ONCE per logged-in session; don't re-read on every login/route event.
        if (cachedUserForAuthUid == authUid) {
            cachedUserProfile?.let { return Result.success(it) }
        }

        return try {
            val profile = withTimeout(15_000L) {
                val userRef = fs.collection(COL_USERS).document(authUid)
                val existingSnap = userRef.get().await()
                if (existingSnap.exists()) {
                    val numericUid = (existingSnap.getLong("uid") ?: START_USER_UID).coerceAtLeast(START_USER_UID)
                    val uidStr = numericUid.toString()
                    val storedRoomId = existingSnap.getString("myRoomId").orEmpty()
                        .ifBlank { computeRoomIdForUid(numericUid) }
                    val storedCountry = existingSnap.getString("country").orEmpty()
                        .ifBlank { detectDeviceCountry(context) }
                    val resolvedUsername = existingSnap.getString("username").orEmpty()
                        .ifBlank { deriveUsername(existingSnap.getString("email").orEmpty(), existingSnap.getString("name").orEmpty(), uidStr) }
                    if (existingSnap.getString("username").isNullOrBlank()) {
                        logWrite("ensureOrFetchFirestoreUserResult", "$COL_USERS/$authUid")
                        runCatching { userRef.update(mapOf("username" to resolvedUsername)).await() }
                    }
                    return@withTimeout FirebaseUserProfile(
                        googleUid = authUid,
                        ownerUid = uidStr,
                        name = existingSnap.getString("name").orEmpty(),
                        username = resolvedUsername,
                        bio = existingSnap.getString("bio").orEmpty(),
                        avatarUrl = existingSnap.getString("photo").orEmpty(),
                        coverUrl = existingSnap.getString("coverUrl").orEmpty(),
                        country = storedCountry,
                        coin = existingSnap.getLong("coin") ?: 0L,
                        diamond = (existingSnap.getLong("diamond") ?: 100L).toInt(),
                        wealthXp = existingSnap.getLong("wealthXp") ?: 0L,
                        level = WealthLevelCatalog.levelForXp(existingSnap.getLong("wealthXp") ?: 0L),
                        noblePoints = existingSnap.getLong("noblePoints") ?: 0L,
                        isBanned = existingSnap.getBoolean("isBanned") ?: false,
                        myRoomId = storedRoomId,
                        equippedFrameId = existingSnap.getString("equippedFrameId")?.ifBlank { null },
                        equippedEntryId = existingSnap.getString("equippedEntryId")?.ifBlank { null },
                        equippedEntryUrl = existingSnap.getString("equippedEntryUrl").orEmpty(),
                        equippedEntryType = existingSnap.getString("equippedEntryType").orEmpty(),
                        equippedEntryEffectId = existingSnap.getString("equippedEntryEffectId")?.ifBlank { null },
                        equippedEntryEffectUrl = existingSnap.getString("equippedEntryEffectUrl").orEmpty(),
                        equippedBubbleId = existingSnap.getString("equippedBubbleId")?.ifBlank { null },
                        equippedGiftPattiId = existingSnap.getString("equippedGiftPattiId")?.ifBlank { null },
                        equippedProfileCardId = existingSnap.getString("equippedProfileCardId")?.ifBlank { null },
                        equippedProfileCardUrl = existingSnap.getString("equippedProfileCardUrl").orEmpty(),
                        equippedVipTitleId = existingSnap.getString("equippedVipTitleId")?.ifBlank { null },
                        equippedVipTitleUrl = existingSnap.getString("equippedVipTitleUrl").orEmpty(),
                        grantedSpecialUid = existingSnap.getString("grantedSpecialUid")?.ifBlank { null },
                        grantedVipLevel = existingSnap.getLong("vipLevel")?.toInt(),
                        backpackItemIds = readStringSet(existingSnap, "backpackItemIds")
                    )
                }

                val counterRef = fs.collection(COL_COUNTERS).document(DOC_USER_COUNTER)
                val deviceCountry = detectDeviceCountry(context)
                val resolvedEmail = email.trim().lowercase().ifBlank { currentAuthEmail() }
                val resolvedName = fallbackName.trim()
                    .ifBlank { resolvedEmail.substringBefore("@").ifBlank { "Ora User" } }
                val resolvedPhoto = fallbackPhotoUrl.trim()
                val resolvedUsername = deriveUsername(email, resolvedName, START_USER_UID.toString())

                logWrite("ensureOrFetchFirestoreUserResult.createUser", "$COL_USERS/$authUid")
                fs.runTransaction { tx ->
                    val userInsideTx = tx.get(userRef)
                    if (userInsideTx.exists()) {
                        val uid = userInsideTx.getLong("uid") ?: START_USER_UID
                        return@runTransaction FirebaseUserProfile(
                            googleUid = authUid,
                            ownerUid = uid.toString(),
                            name = userInsideTx.getString("name").orEmpty(),
                            username = userInsideTx.getString("username").orEmpty()
                                .ifBlank { deriveUsername(userInsideTx.getString("email").orEmpty(), userInsideTx.getString("name").orEmpty(), (userInsideTx.getLong("uid") ?: START_USER_UID).toString()) },
                            avatarUrl = userInsideTx.getString("photo").orEmpty(),
                            country = userInsideTx.getString("country").orEmpty().ifBlank { deviceCountry },
                            coin = userInsideTx.getLong("coin") ?: 0L,
                            diamond = (userInsideTx.getLong("diamond") ?: 100L).toInt(),
                            wealthXp = userInsideTx.getLong("wealthXp") ?: 0L,
                            level = WealthLevelCatalog.levelForXp(userInsideTx.getLong("wealthXp") ?: 0L),
                            noblePoints = userInsideTx.getLong("noblePoints") ?: 0L,
                            isBanned = userInsideTx.getBoolean("isBanned") ?: false,
                            myRoomId = userInsideTx.getString("myRoomId").orEmpty()
                                .ifBlank { computeRoomIdForUid(uid) },
                            equippedFrameId = userInsideTx.getString("equippedFrameId")?.ifBlank { null },
                            equippedEntryId = userInsideTx.getString("equippedEntryId")?.ifBlank { null },
                            equippedEntryUrl = userInsideTx.getString("equippedEntryUrl").orEmpty(),
                            equippedEntryType = userInsideTx.getString("equippedEntryType").orEmpty(),
                            equippedEntryEffectId = userInsideTx.getString("equippedEntryEffectId")?.ifBlank { null },
                            equippedEntryEffectUrl = userInsideTx.getString("equippedEntryEffectUrl").orEmpty(),
                            equippedBubbleId = userInsideTx.getString("equippedBubbleId")?.ifBlank { null },
                            equippedGiftPattiId = userInsideTx.getString("equippedGiftPattiId")?.ifBlank { null },
                            equippedProfileCardId = userInsideTx.getString("equippedProfileCardId")?.ifBlank { null },
                            equippedProfileCardUrl = userInsideTx.getString("equippedProfileCardUrl").orEmpty(),
                            equippedVipTitleId = userInsideTx.getString("equippedVipTitleId")?.ifBlank { null },
                            equippedVipTitleUrl = userInsideTx.getString("equippedVipTitleUrl").orEmpty(),
                            backpackItemIds = readStringSet(userInsideTx, "backpackItemIds")
                        )
                    }

                    val counterSnap = tx.get(counterRef)
                    val nextUid = (counterSnap.getLong("nextUid") ?: START_USER_UID).coerceAtLeast(START_USER_UID)
                    val derivedRoomId = computeRoomIdForUid(nextUid)
                    val now = System.currentTimeMillis()

                    tx.set(counterRef, mapOf("nextUid" to (nextUid + 1L)))
                    tx.set(
                        userRef,
                        mapOf(
                            "googleUid" to authUid,
                            "uid" to nextUid,
                            "uidString" to nextUid.toString(),
                            "email" to resolvedEmail,
                            "name" to resolvedName,
                            "username" to resolvedUsername,
                            "photo" to resolvedPhoto,
                            "country" to deviceCountry,
                            "coin" to 0L,
                            "diamond" to 100L,
                            "level" to 0,
                            "wealthXp" to 0L,
                            "noblePoints" to 0L,
                            "isBanned" to false,
                            "banStatus" to "active",
                            "myRoomId" to derivedRoomId,
                            "equippedFrameId" to "",
                            "equippedEntryId" to "",
                            "equippedBubbleId" to "",
                            "equippedGiftPattiId" to "",
                            "vipLevel" to 0,
                            "followersCount" to 0L,
                            "backpackItemIds" to emptyList<String>(),
                            "createdAt" to now
                        )
                    )

                    FirebaseUserProfile(
                        googleUid = authUid,
                        ownerUid = nextUid.toString(),
                        name = resolvedName,
                        username = resolvedUsername,
                        avatarUrl = resolvedPhoto,
                        country = deviceCountry,
                        coin = 0L,
                        diamond = 100,
                        level = 0,
                        wealthXp = 0L,
                        isBanned = false,
                        myRoomId = derivedRoomId
                    )
                }.await()
            }
            QuotaGuard.recordSuccess()
            cachedUserForAuthUid = authUid
            cachedUserProfile = profile
            saveSyncedBackpackCached(context, authUid, getSyncedBackpackCached(context, authUid) + profile.backpackItemIds)
            Result.success(profile)
        } catch (_: TimeoutCancellationException) {
            Result.failure(
                IllegalStateException(
                    runtimeStr(
                        "Server response timed out while loading profile. Please try again.",
                        "प्रोफ़ाइल लोड करने में सर्वर से जवाब नहीं मिला। कृपया दोबारा प्रयास करें।"
                    )
                )
            )
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            QuotaGuard.recordFailure(e)
            val detail = e.localizedMessage?.takeIf { it.isNotBlank() }
                ?: runtimeStr("Could not connect to Firestore", "फ़ायरस्टोर से कनेक्ट नहीं हो पाया")
            Result.failure(IllegalStateException(detail, e))
        }
    }

    suspend fun fetchUserProfile(context: Context): FirebaseUserProfile? {
        val fs = getFirestore(context) ?: return null
        val authUid = currentAuthUid()
        if (authUid.isBlank()) return null
        return try {
            val snap = fs.collection(COL_USERS).document(authUid).get().await()
            if (!snap.exists()) return null
            val numUid = (snap.getLong("uid") ?: START_USER_UID).coerceAtLeast(START_USER_UID)
            FirebaseUserProfile(
                googleUid = authUid,
                ownerUid = numUid.toString(),
                name = snap.getString("name").orEmpty(),
                username = snap.getString("username").orEmpty()
                    .ifBlank { deriveUsername(snap.getString("email").orEmpty(), snap.getString("name").orEmpty(), numUid.toString()) },
                bio = snap.getString("bio").orEmpty(),
                avatarUrl = snap.getString("photo").orEmpty(),
                coverUrl = snap.getString("coverUrl").orEmpty(),
                country = snap.getString("country").orEmpty(),
                coin = snap.getLong("coin") ?: 0L,
                diamond = (snap.getLong("diamond") ?: 100L).toInt(),
                wealthXp = snap.getLong("wealthXp") ?: 0L,
                level = WealthLevelCatalog.levelForXp(snap.getLong("wealthXp") ?: 0L),
                isBanned = snap.getBoolean("isBanned") ?: false,
                myRoomId = snap.getString("myRoomId").orEmpty().ifBlank { computeRoomIdForUid(numUid) },
                equippedFrameId = snap.getString("equippedFrameId")?.ifBlank { null },
                equippedEntryId = snap.getString("equippedEntryId")?.ifBlank { null },
                equippedEntryUrl = snap.getString("equippedEntryUrl").orEmpty(),
                equippedEntryType = snap.getString("equippedEntryType").orEmpty(),
                equippedEntryEffectId = snap.getString("equippedEntryEffectId")?.ifBlank { null },
                equippedEntryEffectUrl = snap.getString("equippedEntryEffectUrl").orEmpty(),
                equippedBubbleId = snap.getString("equippedBubbleId")?.ifBlank { null },
                equippedGiftPattiId = snap.getString("equippedGiftPattiId")?.ifBlank { null },
                equippedProfileCardId = snap.getString("equippedProfileCardId")?.ifBlank { null },
                equippedProfileCardUrl = snap.getString("equippedProfileCardUrl").orEmpty(),
                equippedVipTitleId = snap.getString("equippedVipTitleId")?.ifBlank { null },
                equippedVipTitleUrl = snap.getString("equippedVipTitleUrl").orEmpty(),
                grantedSpecialUid = snap.getString("grantedSpecialUid")?.ifBlank { null },
                grantedVipLevel = snap.getLong("vipLevel")?.toInt(),
                backpackItemIds = readStringSet(snap, "backpackItemIds")
            )
        } catch (_: Exception) {
            null
        }
    }

    /** Persists owned backpack items so a reinstall / second phone restores purchases. */
    suspend fun addBackpackItemsToFirestore(context: Context, itemIds: Set<String>) {
        val fs = getFirestore(context) ?: return
        val authUid = currentAuthUid()
        if (authUid.isBlank() || itemIds.isEmpty()) return
        val alreadySynced = getSyncedBackpackCached(context, authUid)
        val missing = itemIds.filterNot { it in alreadySynced }.toSet()
        if (missing.isEmpty()) return
        logWrite("addBackpackItemsToFirestore", "$COL_USERS/$authUid (${missing.size} new)")
        runCatching {
            fs.collection(COL_USERS).document(authUid).update(
                "backpackItemIds",
                com.google.firebase.firestore.FieldValue.arrayUnion(*missing.toTypedArray())
            ).await()
            saveSyncedBackpackCached(context, authUid, alreadySynced + missing)
            if (cachedUserForAuthUid == authUid) {
                cachedUserProfile = cachedUserProfile?.let { it.copy(backpackItemIds = it.backpackItemIds + missing) }
            }
        }
    }

    suspend fun saveUserProfile(
        context: Context,
        ownerUid: String,
        name: String,
        avatarUrl: String,
        equippedFrameId: String? = null,
        equippedEntryId: String? = null,
        equippedBubbleId: String? = null,
        equippedGiftPattiId: String? = null,
        equippedEntryUrl: String? = null,
        equippedEntryType: String? = null,
        equippedEntryEffectId: String? = null,
        equippedEntryEffectUrl: String? = null,
        equippedProfileCardId: String? = null,
        equippedProfileCardUrl: String? = null,
        equippedVipTitleId: String? = null,
        equippedVipTitleUrl: String? = null
    ) {
        val fs = getFirestore(context) ?: return
        val authUid = currentAuthUid()
        if (authUid.isBlank()) return
        try {
            val cleanName = name.trim().ifBlank { "Ora User" }
            val cleanPhoto = avatarUrl.trim()
            val cached = cachedUserProfile?.takeIf { cachedUserForAuthUid == authUid }
            val updates = mutableMapOf<String, Any>()
            if (cached == null || cached.name != cleanName) updates["name"] = cleanName
            if (cached == null || cached.avatarUrl != cleanPhoto) updates["photo"] = cleanPhoto
            if (equippedFrameId != null && (cached == null || cached.equippedFrameId.orEmpty() != equippedFrameId)) {
                updates["equippedFrameId"] = equippedFrameId
            }
            if (equippedEntryId != null && (cached == null || cached.equippedEntryId.orEmpty() != equippedEntryId)) {
                updates["equippedEntryId"] = equippedEntryId
            }
            if (equippedEntryUrl != null && (cached == null || cached.equippedEntryUrl != equippedEntryUrl)) {
                updates["equippedEntryUrl"] = equippedEntryUrl
            }
            if (equippedEntryType != null && (cached == null || cached.equippedEntryType != equippedEntryType)) {
                updates["equippedEntryType"] = equippedEntryType
            }
            if (equippedEntryEffectId != null && (cached == null || cached.equippedEntryEffectId.orEmpty() != equippedEntryEffectId)) {
                updates["equippedEntryEffectId"] = equippedEntryEffectId
            }
            if (equippedEntryEffectUrl != null && (cached == null || cached.equippedEntryEffectUrl != equippedEntryEffectUrl)) {
                updates["equippedEntryEffectUrl"] = equippedEntryEffectUrl
            }
            if (equippedBubbleId != null && (cached == null || cached.equippedBubbleId.orEmpty() != equippedBubbleId)) {
                updates["equippedBubbleId"] = equippedBubbleId
            }
            if (equippedGiftPattiId != null && (cached == null || cached.equippedGiftPattiId.orEmpty() != equippedGiftPattiId)) {
                updates["equippedGiftPattiId"] = equippedGiftPattiId
            }
            if (equippedProfileCardId != null && (cached == null || cached.equippedProfileCardId.orEmpty() != equippedProfileCardId)) {
                updates["equippedProfileCardId"] = equippedProfileCardId
            }
            if (equippedProfileCardUrl != null && (cached == null || cached.equippedProfileCardUrl != equippedProfileCardUrl)) {
                updates["equippedProfileCardUrl"] = equippedProfileCardUrl
            }
            if (equippedVipTitleId != null && (cached == null || cached.equippedVipTitleId.orEmpty() != equippedVipTitleId)) {
                updates["equippedVipTitleId"] = equippedVipTitleId
            }
            if (equippedVipTitleUrl != null && (cached == null || cached.equippedVipTitleUrl != equippedVipTitleUrl)) {
                updates["equippedVipTitleUrl"] = equippedVipTitleUrl
            }

            if (updates.isNotEmpty() && lastUserProfilePayloadByUid[authUid] != updates) {
                logWrite("saveUserProfile", "$COL_USERS/$authUid")
                fs.collection(COL_USERS).document(authUid).update(updates).await()
                lastUserProfilePayloadByUid[authUid] = updates.toMap()
            }

            if (cachedUserForAuthUid == authUid) {
                cachedUserProfile = cachedUserProfile?.let { existing ->
                    existing.copy(
                        name = cleanName,
                        avatarUrl = cleanPhoto,
                        equippedFrameId = equippedFrameId?.ifBlank { null } ?: existing.equippedFrameId,
                        equippedEntryId = if (equippedEntryId != null) equippedEntryId.ifBlank { null } else existing.equippedEntryId,
                        equippedEntryUrl = equippedEntryUrl ?: existing.equippedEntryUrl,
                        equippedEntryType = equippedEntryType ?: existing.equippedEntryType,
                        equippedEntryEffectId = if (equippedEntryEffectId != null) equippedEntryEffectId.ifBlank { null } else existing.equippedEntryEffectId,
                        equippedEntryEffectUrl = equippedEntryEffectUrl ?: existing.equippedEntryEffectUrl,
                        equippedBubbleId = equippedBubbleId?.ifBlank { null } ?: existing.equippedBubbleId,
                        equippedGiftPattiId = equippedGiftPattiId?.ifBlank { null } ?: existing.equippedGiftPattiId,
                        equippedProfileCardId = if (equippedProfileCardId != null) equippedProfileCardId.ifBlank { null } else existing.equippedProfileCardId,
                        equippedProfileCardUrl = equippedProfileCardUrl ?: existing.equippedProfileCardUrl,
                        equippedVipTitleId = if (equippedVipTitleId != null) equippedVipTitleId.ifBlank { null } else existing.equippedVipTitleId,
                        equippedVipTitleUrl = equippedVipTitleUrl ?: existing.equippedVipTitleUrl
                    )
                }
            }

            val rankPayload = mapOf<String, Any>(
                "userId" to authUid,
                "uid" to ownerUid.trim(),
                "name" to cleanName,
                "photo" to cleanPhoto,
                "equippedFrameId" to (equippedFrameId ?: cached?.equippedFrameId.orEmpty())
            )
            val rankPayloadHash = stableMapHash(rankPayload)
            if (getIntHashCached(lastRankProfilePayloadHashByUid, "rank_profile_$authUid", authUid, context) != rankPayloadHash) {
                logWrite("saveUserProfile", "$COL_RANK_STATS/$authUid")
                fs.collection(COL_RANK_STATS).document(authUid).set(rankPayload, SetOptions.merge()).await()
                putIntHashCached(lastRankProfilePayloadHashByUid, "rank_profile_$authUid", authUid, rankPayloadHash, context)
            }
        } catch (_: Exception) {
        }
    }

    /** Saves purchased backpack item IDs + equipped fields to Firestore so they restore on any device. */
    suspend fun saveUserBackpackAndEquipped(
        context: Context,
        ownerUid: String,
        backpackItemIds: Set<String>,
        equippedFrameId: String?,
        equippedEntryId: String?,
        equippedBubbleId: String?,
        equippedGiftPattiId: String?
    ) {
        val fs = getFirestore(context) ?: return
        val authUid = currentAuthUid()
        if (authUid.isBlank()) return
        try {
            val updates = mutableMapOf<String, Any>(
                "backpackItemIds" to backpackItemIds.sorted()
            )
            if (equippedFrameId != null) updates["equippedFrameId"] = equippedFrameId
            if (equippedEntryId != null) updates["equippedEntryId"] = equippedEntryId
            if (equippedBubbleId != null) updates["equippedBubbleId"] = equippedBubbleId
            if (equippedGiftPattiId != null) updates["equippedGiftPattiId"] = equippedGiftPattiId
            logWrite("saveUserBackpackAndEquipped", "$COL_USERS/$authUid")
            fs.collection(COL_USERS).document(authUid).update(updates).await()
        } catch (_: Exception) {
        }
    }

    /**
     * Settles an entire gift / combo session in ONE atomic Firestore transaction:
     * 1) Deducts total spent diamonds and advances sender wealthXp/level on users/{authUid}.
     * 2) Increments sender gift + wealth period counters on rankStats/{authUid}.
     * 3) Increments room gift score on roomStats/{roomId}.
     * 4) Increments each recipient's host ranking counters on rankStats/{recipientUid}.
     *
     * 50 combo taps = 0 intermediate Firestore writes + 1 settled transaction at combo finish.
     */
    suspend fun settleRoomGiftComboInFirestore(
        context: Context,
        roomId: String?,
        senderUid: String,
        senderName: String,
        senderAvatarUrl: String,
        senderFrameId: String?,
        senderLevel: Int,
        senderCountry: String,
        recipientNetworkIds: List<String>,
        recipientUids: List<String>,
        recipientNames: List<String>,
        totalDiamonds: Long,
        giftId: String = "",
        giftName: String = "",
        giftCount: Int = 1
    ): Boolean {
        if (totalDiamonds <= 0L) return true
        val fs = getFirestore(context) ?: return false
        val authUid = currentAuthUid()
        if (authUid.isBlank()) return false

        val dayKey = currentDayKey()
        val weekKey = currentWeekKey()
        val monthKey = currentMonthKey()

        data class RecipientInfo(val netId: String, val uid: String, val name: String)
        val normalizedRecipients = recipientNetworkIds.mapIndexedNotNull { idx, raw ->
            val netId = if (raw == RoomController.LOCAL_USER_ID) authUid else sanitizeKey(raw)
            if (netId.isBlank()) null else RecipientInfo(
                netId = netId,
                uid = recipientUids.getOrNull(idx).orEmpty(),
                name = recipientNames.getOrNull(idx).orEmpty()
            )
        }.distinctBy { it.netId }

        val perRecipientDiamonds = if (normalizedRecipients.isNotEmpty()) {
            (totalDiamonds / normalizedRecipients.size.toLong()).coerceAtLeast(1L)
        } else {
            totalDiamonds
        }
        val senderAlsoRecipient = normalizedRecipients.any { it.netId == authUid }
        // Limit rankStats fan-out on multi-recipient "All" gifts to at most 3 unique recipients
        // so one combo settlement never bursts 10+ Firestore writes.
        val otherRecipients = normalizedRecipients.filter { it.netId != authUid }.take(3)

        val userRef = fs.collection(COL_USERS).document(authUid)
        val senderRankRef = fs.collection(COL_RANK_STATS).document(authUid)
        val roomStatsRef = roomId?.takeIf { it.isNotBlank() }?.let { fs.collection(COL_ROOM_STATS).document(it) }
        val otherRefs = otherRecipients.associateWith { fs.collection(COL_RANK_STATS).document(it.netId) }

        fun applyPeriodDelta(
            data: MutableMap<String, Any>,
            totalField: String,
            todayField: String,
            weekField: String,
            monthField: String,
            dayKeyField: String,
            weekKeyField: String,
            monthKeyField: String,
            delta: Long
        ) {
            if (delta <= 0L) return
            fun readL(k: String): Long = (data[k] as? Number)?.toLong() ?: 0L
            data[totalField] = readL(totalField) + delta
            data[todayField] = (if (data[dayKeyField] == dayKey) readL(todayField) else 0L) + delta
            data[weekField] = (if (data[weekKeyField] == weekKey) readL(weekField) else 0L) + delta
            data[monthField] = (if (data[monthKeyField] == monthKey) readL(monthField) else 0L) + delta
            data[dayKeyField] = dayKey
            data[weekKeyField] = weekKey
            data[monthKeyField] = monthKey
        }

        val resolvedGiftKey = giftId.trim().ifBlank {
            RoomGiftCatalog.allGifts.firstOrNull { it.name.equals(giftName.trim(), ignoreCase = true) }?.id.orEmpty()
        }
        val cleanGiftCount = giftCount.coerceAtLeast(1)

        fun applyReceivedWallStats(
            data: MutableMap<String, Any>,
            diamondsDelta: Long
        ) {
            if (resolvedGiftKey.isNotBlank()) {
                @Suppress("UNCHECKED_CAST")
                val prevGifts = (data["receivedGifts"] as? Map<String, Any>)
                    ?.mapNotNull { (k, v) -> (v as? Number)?.toLong()?.let { k to it } }
                    ?.toMap()
                    ?.toMutableMap()
                    ?: mutableMapOf()
                prevGifts[resolvedGiftKey] = (prevGifts[resolvedGiftKey] ?: 0L) + cleanGiftCount.toLong()
                data["receivedGifts"] = prevGifts.entries
                    .sortedByDescending { it.value }
                    .take(60)
                    .associate { it.key to it.value }
            }
            if (diamondsDelta > 0L && authUid.isNotBlank()) {
                @Suppress("UNCHECKED_CAST")
                val prevList = (data["topGifters"] as? List<Map<String, Any>>).orEmpty()
                val mergedByUser = LinkedHashMap<String, MutableMap<String, Any>>()
                prevList.forEach { entry ->
                    val uidKey = entry["userId"]?.toString().orEmpty()
                    if (uidKey.isNotBlank()) {
                        mergedByUser[uidKey] = entry.toMutableMap()
                    }
                }
                val existing = mergedByUser[authUid] ?: mutableMapOf()
                val prevTotal = (existing["diamonds"] as? Number)?.toLong() ?: 0L
                existing["userId"] = authUid
                existing["uid"] = senderUid
                existing["name"] = senderName.trim().ifBlank { "Ora User" }
                existing["photo"] = senderAvatarUrl.trim()
                existing["equippedFrameId"] = senderFrameId.orEmpty()
                existing["diamonds"] = prevTotal + diamondsDelta
                mergedByUser[authUid] = existing
                data["topGifters"] = mergedByUser.values
                    .sortedByDescending { (it["diamonds"] as? Number)?.toLong() ?: 0L }
                    .take(15)
            }
        }

        return try {
            val expectedWrites = 1 + if (totalDiamonds > 0L) (1 + (if (roomStatsRef != null) 1 else 0) + otherRefs.size) else 0
            logWrite("settleRoomGiftComboInFirestore", "$COL_USERS/$authUid + $COL_RANK_STATS + ${roomId ?: "-"}", expectedWrites)
            val settled = fs.runTransaction { tx ->
                // 1) Read ALL docs before writing
                val userSnap = tx.get(userRef)
                val senderRankSnap = tx.get(senderRankRef)
                val roomStatsSnap = roomStatsRef?.let { tx.get(it) }
                val otherSnaps = otherRefs.mapValues { (_, ref) -> tx.get(ref) }

                val currentDiamonds = userSnap.getLong("diamond") ?: 0L
                val actualDeduct = totalDiamonds.coerceAtMost(currentDiamonds).coerceAtLeast(0L)
                val newDiamonds = (currentDiamonds - actualDeduct).coerceAtLeast(0L)
                val oldWealthXp = userSnap.getLong("wealthXp") ?: 0L
                val updatedWealthXp = oldWealthXp + actualDeduct
                val computedLevel = WealthLevelCatalog.levelForXp(updatedWealthXp)
                    .coerceAtLeast(senderLevel.coerceIn(0, WealthLevelCatalog.MAX_LEVEL))

                // Prepare sender rank doc
                val senderData = (senderRankSnap.data ?: emptyMap()).toMutableMap()
                senderData["userId"] = authUid
                senderData["uid"] = senderUid
                senderData["name"] = senderName.trim().ifBlank { "Ora User" }
                senderData["photo"] = senderAvatarUrl.trim()
                senderData["equippedFrameId"] = senderFrameId.orEmpty()
                senderData["level"] = computedLevel
                senderData["wealthXp"] = updatedWealthXp
                senderData["country"] = senderCountry.ifBlank { "India" }
                if (actualDeduct > 0L) {
                    applyPeriodDelta(
                        senderData, "giftTotal", "giftToday", "giftWeek", "giftMonth",
                        "giftDayKey", "giftWeekKey", "giftMonthKey", actualDeduct
                    )
                    applyPeriodDelta(
                        senderData, "wealthTotal", "wealthToday", "wealthWeek", "wealthMonth",
                        "wealthDayKey", "wealthWeekKey", "wealthMonthKey", actualDeduct
                    )
                    if (senderAlsoRecipient) {
                        val hostDelta = if (normalizedRecipients.size > 1) {
                            perRecipientDiamonds.coerceAtMost(actualDeduct)
                        } else actualDeduct
                        applyPeriodDelta(
                            senderData, "hostTotal", "hostToday", "hostWeek", "hostMonth",
                            "hostDayKey", "hostWeekKey", "hostMonthKey", hostDelta
                        )
                        applyReceivedWallStats(senderData, hostDelta)
                    }
                }

                val roomData = roomStatsSnap?.let { snap ->
                    (snap.data ?: emptyMap()).toMutableMap().apply {
                        put("roomId", roomId.orEmpty())
                        put("country", senderCountry.ifBlank { "India" })
                        if (actualDeduct > 0L) {
                            applyPeriodDelta(
                                this, "giftScoreTotal", "giftScoreToday", "giftScoreWeek", "giftScoreMonth",
                                "giftDayKey", "giftWeekKey", "giftMonthKey", actualDeduct
                            )
                        }
                    }
                }

                val otherWrites = otherSnaps.map { (rec, snap) ->
                    val data = (snap.data ?: emptyMap()).toMutableMap()
                    data.putIfAbsent("userId", rec.netId)
                    if (rec.uid.isNotBlank()) data.putIfAbsent("uid", rec.uid)
                    if (rec.name.isNotBlank()) data.putIfAbsent("name", rec.name)
                    data.putIfAbsent("country", senderCountry.ifBlank { "India" })
                    if (actualDeduct > 0L) {
                        val share = (actualDeduct / normalizedRecipients.size.toLong().coerceAtLeast(1L)).coerceAtLeast(1L)
                        applyPeriodDelta(
                            data, "hostTotal", "hostToday", "hostWeek", "hostMonth",
                            "hostDayKey", "hostWeekKey", "hostMonthKey", share
                        )
                        applyReceivedWallStats(data, share)
                    }
                    otherRefs.getValue(rec) to data
                }

                // 2) Execute all writes atomically
                tx.update(
                    userRef,
                    mapOf(
                        "diamond" to newDiamonds,
                        "level" to computedLevel,
                        "wealthXp" to updatedWealthXp
                    )
                )
                if (actualDeduct > 0L) {
                    tx.set(senderRankRef, senderData)
                    if (roomStatsRef != null && roomData != null) {
                        tx.set(roomStatsRef, roomData)
                    }
                    otherWrites.forEach { (ref, data) ->
                        tx.set(ref, data)
                    }
                }
                if (actualDeduct > 0L) computedLevel to updatedWealthXp else null
            }.await()
            if (settled != null) {
                val (syncedLevel, syncedWealth) = settled
                lastEconomySync[authUid] = System.currentTimeMillis()
                dedupePrefs(context)?.edit()
                    ?.putLong("economy_ts_$authUid", lastEconomySync[authUid] ?: 0L)
                    ?.putInt("economy_synced_lvl_$authUid", syncedLevel)
                    ?.putLong("economy_synced_xp_$authUid", syncedWealth)
                    ?.apply()
            }
            true
        } catch (_: Exception) {
            false
        }
    }

    suspend fun spendDiamondsInFirestore(
        context: Context,
        amount: Int,
        newLevel: Int,
        newWealthXp: Long
    ): Boolean {
        if (amount <= 0) return true
        val fs = getFirestore(context) ?: return true
        val authUid = currentAuthUid()
        if (authUid.isBlank()) return false
        return try {
            val userRef = fs.collection(COL_USERS).document(authUid)
            logWrite("spendDiamondsInFirestore", "$COL_USERS/$authUid")
            fs.runTransaction { tx ->
                val snap = tx.get(userRef)
                val currentDiamonds = snap.getLong("diamond") ?: 0L
                if (currentDiamonds < amount.toLong()) {
                    throw IllegalStateException("LOW_DIAMONDS")
                }
                tx.update(
                    userRef,
                    mapOf(
                        "diamond" to (currentDiamonds - amount.toLong()),
                        "level" to newLevel.coerceIn(0, WealthLevelCatalog.MAX_LEVEL),
                        "wealthXp" to newWealthXp
                    )
                )
                true
            }.await()
        } catch (_: Exception) {
            false
        }
    }

    /** Resolves a userId / numeric UID / prefixed id to the canonical users/{authUid} doc id. */
    suspend fun resolveUserDocId(context: Context, rawIdOrUid: String): String? {
        val fs = getFirestore(context) ?: return null
        val raw = rawIdOrUid.trim()
        if (raw.isBlank()) return null
        if (raw == "me" || raw == RoomController.LOCAL_USER_ID) {
            return currentAuthUid().ifBlank { null }
        }
        val candidates = listOf(
            raw,
            raw.removePrefix("owner_"),
            raw.removePrefix("uid_")
        ).map { it.trim() }.filter { it.isNotBlank() }.distinct()
        for (candidate in candidates) {
            try {
                val direct = fs.collection(COL_USERS).document(candidate).get().await()
                if (direct.exists()) return direct.id
                val numeric = candidate.toLongOrNull()
                val found = if (numeric != null) {
                    fs.collection(COL_USERS)
                        .whereEqualTo("uid", numeric).limit(1).get().await()
                        .documents.firstOrNull()
                } else {
                    fs.collection(COL_USERS)
                        .whereEqualTo("googleUid", candidate).limit(1).get().await()
                        .documents.firstOrNull()
                }
                if (found != null && found.exists()) return found.id
            } catch (_: Exception) {
            }
        }
        return null
    }

    /** Deletes a follow relation from the old alias key (numeric UID / owner_ prefix). */
    suspend fun removeFollowingAlias(context: Context, aliasUid: String) {
        val fs = getFirestore(context) ?: return
        val myUid = currentAuthUid()
        val cleanAlias = aliasUid.trim()
        if (myUid.isBlank() || cleanAlias.isBlank() || cleanAlias == myUid) return
        val docId = "${sanitizeKey(myUid)}_${sanitizeKey(cleanAlias)}"
        runCatching {
            fs.collection(COL_FOLLOWS).document(docId).delete().await()
        }
    }

    /** Creates or removes a real follow relation in Firestore. */
    suspend fun setFollowingRemote(
        context: Context,
        targetUid: String,
        targetName: String,
        follow: Boolean
    ): Boolean {
        val fs = getFirestore(context) ?: return false
        val myUid = currentAuthUid()
        if (myUid.isBlank() || targetUid.isBlank() || targetUid == myUid) return false
        val docId = "${sanitizeKey(myUid)}_${sanitizeKey(targetUid)}"
        val ref = fs.collection(COL_FOLLOWS).document(docId)
        return try {
            if (follow) {
                logWrite("setFollowingRemote.follow", "$COL_FOLLOWS/$docId")
                ref.set(
                    mapOf(
                        "followerUid" to myUid,
                        "followingUid" to targetUid,
                        "followingName" to targetName,
                        "createdAt" to System.currentTimeMillis()
                    )
                ).await()
            } else {
                logWrite("setFollowingRemote.unfollow", "$COL_FOLLOWS/$docId")
                ref.delete().await()
            }
            true
        } catch (_: Exception) {
            false
        }
    }

    suspend fun isFollowingRemote(context: Context, targetUid: String): Boolean {
        val fs = getFirestore(context) ?: return false
        val myUid = currentAuthUid()
        if (myUid.isBlank() || targetUid.isBlank()) return false
        return try {
            fs.collection(COL_FOLLOWS)
                .document("${sanitizeKey(myUid)}_${sanitizeKey(targetUid)}")
                .get().await().exists()
        } catch (_: Exception) {
            false
        }
    }

    /** Returns (followers, following) counted from the real follows collection. */
    suspend fun fetchFollowCounts(context: Context, targetUid: String): Pair<Int, Int>? {
        val fs = getFirestore(context) ?: return null
        if (targetUid.isBlank()) return null
        return try {
            val followers = fs.collection(COL_FOLLOWS)
                .whereEqualTo("followingUid", targetUid)
                .get().await().size()
            val following = fs.collection(COL_FOLLOWS)
                .whereEqualTo("followerUid", targetUid)
                .get().await().size()
            followers to following
        } catch (_: Exception) {
            null
        }
    }

    suspend fun saveUserCoverUrl(
        context: Context,
        coverUrl: String,
        bio: String? = null
    ) {
        val fs = getFirestore(context) ?: return
        val authUid = currentAuthUid()
        if (authUid.isBlank()) return
        val cleanCover = coverUrl.trim()
        val userUpdates = mutableMapOf<String, Any>("coverUrl" to cleanCover)
        if (bio != null) userUpdates["bio"] = bio.trim()
        runCatching {
            logWrite("saveUserCoverUrl", "$COL_USERS/$authUid")
            fs.collection(COL_USERS).document(authUid).update(userUpdates).await()
            if (cachedUserForAuthUid == authUid) {
                cachedUserProfile = cachedUserProfile?.let { existing ->
                    existing.copy(
                        coverUrl = cleanCover,
                        bio = bio?.trim() ?: existing.bio
                    )
                }
            }
        }
    }

    /** One-shot load of a user's full Profile Wall (Follow, Fans, Wealth, Charm, Gift Wall, Top Gifters, Family, CP). */
    suspend fun fetchUserProfileWallData(
        context: Context,
        targetUserIdOrUid: String
    ): UserProfileWallData? {
        val fs = getFirestore(context) ?: return null
        val authUid = currentAuthUid()
        val cleanTarget = targetUserIdOrUid.trim()
        if (cleanTarget.isBlank()) return null

        return try {
            val normalizedTarget = cleanTarget.removePrefix("owner_").removePrefix("uid_").trim()
            var resolvedDocId = if (cleanTarget == "me" || cleanTarget == RoomController.LOCAL_USER_ID) {
                authUid
            } else {
                resolveUserDocId(context, cleanTarget) ?: normalizedTarget
            }
            var userSnap = if (resolvedDocId.isNotBlank()) {
                fs.collection(COL_USERS).document(resolvedDocId).get().await()
            } else null

            if (userSnap == null || !userSnap.exists()) {
                val numericUid = cleanTarget.toLongOrNull()
                if (numericUid != null) {
                    val byUidSnap = fs.collection(COL_USERS)
                        .whereEqualTo("uid", numericUid)
                        .limit(1)
                        .get()
                        .await()
                        .documents
                        .firstOrNull()
                    if (byUidSnap != null) {
                        userSnap = byUidSnap
                        resolvedDocId = byUidSnap.id
                    }
                }
            }

            if (resolvedDocId.isBlank()) return null
            val rankSnap = runCatching {
                fs.collection(COL_RANK_STATS).document(resolvedDocId).get().await()
            }.getOrNull()

            val followCounts = fetchFollowCounts(context, resolvedDocId)
            val uidStr = userSnap?.getLong("uid")?.toString()
                ?: rankSnap?.getString("uid").orEmpty().ifBlank { cleanTarget }
            val name = userSnap?.getString("name").orEmpty()
                .ifBlank { rankSnap?.getString("name").orEmpty() }
                .ifBlank { "Ora User" }
            val bio = userSnap?.getString("bio").orEmpty()
            val avatarUrl = userSnap?.getString("photo").orEmpty()
                .ifBlank { rankSnap?.getString("photo").orEmpty() }
            val coverUrl = userSnap?.getString("coverUrl").orEmpty()
            val country = userSnap?.getString("country").orEmpty()
                .ifBlank { rankSnap?.getString("country").orEmpty() }
            val equippedFrameId = userSnap?.getString("equippedFrameId")?.ifBlank { null }
                ?: rankSnap?.getString("equippedFrameId")?.ifBlank { null }
            val vipLevel = (userSnap?.getLong("vipLevel") ?: 0L).toInt().coerceAtLeast(0)
            val wealthXp = maxOf(
                userSnap?.getLong("wealthXp") ?: 0L,
                rankSnap?.getLong("wealthXp") ?: 0L
            )
            val level = WealthLevelCatalog.levelForXp(wealthXp)
            val charmTotal = rankSnap?.getLong("hostTotal") ?: 0L

            @Suppress("UNCHECKED_CAST")
            val rawGifts = rankSnap?.get("receivedGifts") as? Map<String, Any>
            val receivedGifts = rawGifts?.mapNotNull { (k, v) ->
                val count = (v as? Number)?.toInt() ?: 0
                if (k.isNotBlank() && count > 0) k to count else null
            }?.toMap().orEmpty()

            @Suppress("UNCHECKED_CAST")
            val rawTopGifters = rankSnap?.get("topGifters") as? List<Map<String, Any>>
            val topGifters = rawTopGifters.orEmpty().mapNotNull { entry ->
                val gUserId = entry["userId"]?.toString().orEmpty()
                val gName = entry["name"]?.toString().orEmpty()
                val gDiamonds = (entry["diamonds"] as? Number)?.toLong() ?: 0L
                if (gUserId.isBlank() || gDiamonds <= 0L) null else TopGifterEntry(
                    userId = gUserId,
                    uid = entry["uid"]?.toString().orEmpty(),
                    name = gName.ifBlank { "User" },
                    avatarUrl = entry["photo"]?.toString().orEmpty(),
                    frameId = entry["equippedFrameId"]?.toString()?.ifBlank { null },
                    totalDiamonds = gDiamonds
                )
            }.sortedByDescending { it.totalDiamonds }

            val familyId = userSnap?.getString("familyId").orEmpty()
            var familyName = userSnap?.getString("familyName").orEmpty()
            var familyLogoUrl = ""
            var familyMembers = 0
            if (familyId.isNotBlank()) {
                val famDoc = runCatching { fs.collection(COL_FAMILIES).document(familyId).get().await() }.getOrNull()
                if (famDoc != null && famDoc.exists()) {
                    familyName = famDoc.getString("name").orEmpty().ifBlank { familyName }
                    familyLogoUrl = famDoc.getString("logoUrl").orEmpty()
                    familyMembers = (famDoc.getLong("memberCount") ?: 1L).toInt().coerceAtLeast(1)
                }
            }

            UserProfileWallData(
                userId = resolvedDocId,
                uid = uidStr,
                name = name,
                bio = bio,
                avatarUrl = avatarUrl,
                coverUrl = coverUrl,
                country = country,
                equippedFrameId = equippedFrameId,
                equippedProfileCardId = userSnap?.getString("equippedProfileCardId")?.ifBlank { null },
                equippedProfileCardUrl = userSnap?.getString("equippedProfileCardUrl").orEmpty(),
                equippedVipTitleId = userSnap?.getString("equippedVipTitleId")?.ifBlank { null },
                equippedVipTitleUrl = userSnap?.getString("equippedVipTitleUrl").orEmpty(),
                vipLevel = vipLevel,
                level = level,
                wealthXp = wealthXp,
                charmTotal = charmTotal,
                followCount = followCounts?.second ?: 0,
                fansCount = followCounts?.first ?: 0,
                familyId = familyId,
                familyName = familyName,
                familyLogoUrl = familyLogoUrl,
                familyMembersCount = familyMembers,
                cpPartnerUid = userSnap?.getString("cpPartnerUid").orEmpty(),
                cpPartnerName = userSnap?.getString("cpPartnerName").orEmpty(),
                cpPartnerAvatarUrl = userSnap?.getString("cpPartnerAvatarUrl").orEmpty(),
                cpPoints = userSnap?.getLong("cpPoints") ?: 0L,
                friendPartnerUid = userSnap?.getString("friendPartnerUid").orEmpty(),
                friendPartnerName = userSnap?.getString("friendPartnerName").orEmpty(),
                friendPartnerAvatarUrl = userSnap?.getString("friendPartnerAvatarUrl").orEmpty(),
                brotherPartnerUid = userSnap?.getString("brotherPartnerUid").orEmpty(),
                brotherPartnerName = userSnap?.getString("brotherPartnerName").orEmpty(),
                brotherPartnerAvatarUrl = userSnap?.getString("brotherPartnerAvatarUrl").orEmpty(),
                sisterPartnerUid = userSnap?.getString("sisterPartnerUid").orEmpty(),
                sisterPartnerName = userSnap?.getString("sisterPartnerName").orEmpty(),
                sisterPartnerAvatarUrl = userSnap?.getString("sisterPartnerAvatarUrl").orEmpty(),
                receivedGifts = receivedGifts,
                topGifters = topGifters
            )
        } catch (_: Exception) {
            null
        }
    }

    // ---- Direct messages (Firebase, realtime across phones) ----

    fun buildDirectChatId(uidA: String, uidB: String): String =
        listOf(uidA, uidB).filter { it.isNotBlank() }.sorted().joinToString("_")

    private fun timeLabel(ms: Long): String {
        if (ms <= 0L) return ""
        return SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(ms))
    }

    fun observeMyDirectChatThreads(
        context: Context,
        myUid: String,
        onChanged: (List<ChatThread>) -> Unit
    ): ListenerRegistration? {
        val fs = getFirestore(context) ?: return null
        if (myUid.isBlank()) return null
        return try {
            logListener("ATTACH", "observeMyDirectChatThreads", "$COL_CHATS (participants=$myUid)")
            fs.collection(COL_CHATS)
                .whereArrayContains("participants", myUid)
                .addSnapshotListener { snap, _ ->
                    if (snap == null) return@addSnapshotListener
                    @Suppress("UNCHECKED_CAST")
                    val threads = snap.documents.mapNotNull { doc ->
                        val participants = (doc.get("participants") as? List<String>).orEmpty()
                        val other = participants.firstOrNull { it != myUid } ?: return@mapNotNull null
                        val names = (doc.get("participantNames") as? Map<String, Any>)?.mapValues { it.value.toString() }.orEmpty()
                        val photos = (doc.get("participantPhotos") as? Map<String, Any>)?.mapValues { it.value.toString() }.orEmpty()
                        val frames = (doc.get("participantFrames") as? Map<String, Any>)?.mapValues { it.value.toString() }.orEmpty()
                        val bubbles = (doc.get("participantBubbles") as? Map<String, Any>)?.mapValues { it.value.toString() }.orEmpty()
                        val cachedMeta = partnerMetaCache[other]
                        val unread = (doc.get("unread") as? Map<String, Any>)?.get(myUid)?.toString()?.toIntOrNull() ?: 0
                        val lastTs = doc.getLong("lastTimestamp") ?: 0L
                        ChatThread(
                            userId = other,
                            userName = cachedMeta?.name?.ifBlank { null } ?: names[other].orEmpty().ifBlank { "User" },
                            uid = cachedMeta?.uid.orEmpty(),
                            avatarIndex = 0,
                            isOnline = true,
                            unreadCount = unread,
                            lastTimeLabel = timeLabel(lastTs),
                            messages = emptyList(),
                            avatarUrl = cachedMeta?.avatarUrl?.ifBlank { null } ?: photos[other].orEmpty(),
                            equippedFrameId = cachedMeta?.equippedFrameId ?: frames[other]?.ifBlank { null },
                            equippedBubbleId = cachedMeta?.equippedBubbleId ?: bubbles[other]?.ifBlank { null },
                            lastTimestamp = lastTs,
                            lastMessageText = doc.getString("lastMessage").orEmpty()
                        )
                    }.sortedByDescending { it.lastTimestamp }
                    onChanged(threads)

                    val needHydrate = threads.filter {
                        partnerMetaCache[it.userId] == null && (it.avatarUrl.isBlank() || it.equippedFrameId == null)
                    }
                    if (needHydrate.isNotEmpty()) {
                        CoroutineScope(Dispatchers.IO).launch {
                            var updatedAny = false
                            for (t in needHydrate) {
                                val meta = fetchPartnerChatMeta(context, t.userId)
                                if (meta != null) updatedAny = true
                            }
                            if (updatedAny) {
                                val hydrated = threads.map { t ->
                                    val meta = partnerMetaCache[t.userId]
                                    if (meta != null) {
                                        t.copy(
                                            userName = meta.name.ifBlank { t.userName },
                                            uid = meta.uid.ifBlank { t.uid },
                                            avatarUrl = meta.avatarUrl.ifBlank { t.avatarUrl },
                                            equippedFrameId = meta.equippedFrameId ?: t.equippedFrameId,
                                            equippedBubbleId = meta.equippedBubbleId ?: t.equippedBubbleId
                                        )
                                    } else {
                                        t
                                    }
                                }
                                onChanged(hydrated)
                            }
                        }
                    }
                }
        } catch (_: Exception) {
            null
        }
    }

    fun observeDirectMessages(
        context: Context,
        myUid: String,
        otherUid: String,
        clearUnread: Boolean = false,
        onChanged: (List<ChatMessage>) -> Unit
    ): ListenerRegistration? {
        val fs = getFirestore(context) ?: return null
        if (myUid.isBlank() || otherUid.isBlank()) return null
        val chatId = buildDirectChatId(myUid, otherUid)
        val chatRef = fs.collection(COL_CHATS).document(chatId)
        if (clearUnread) {
            logWrite("observeDirectMessages", "$COL_CHATS/$chatId")
            runCatching {
                chatRef.update("unread.$myUid", 0)
            }
        }
        return try {
            logListener("ATTACH", "observeDirectMessages", "$COL_CHATS/$chatId/$SUB_DM_MESSAGES")
            chatRef.collection(SUB_DM_MESSAGES)
                .orderBy("timestamp")
                .addSnapshotListener { snap, _ ->
                    if (snap == null) return@addSnapshotListener
                    onChanged(
                        snap.documents.takeLast(200).map { d ->
                            val sender = d.getString("senderUid").orEmpty()
                            ChatMessage(
                                id = d.id,
                                text = d.getString("text").orEmpty(),
                                isFromMe = sender == myUid,
                                timestampLabel = timeLabel(d.getLong("timestamp") ?: 0L),
                                bubbleId = d.getString("bubbleId")?.ifBlank { null }
                            )
                        }
                    )
                }
        } catch (_: Exception) {
            null
        }
    }

    data class PartnerChatMeta(
        val userId: String,
        val uid: String,
        val name: String,
        val avatarUrl: String,
        val equippedFrameId: String?,
        val equippedBubbleId: String?,
        val level: Int,
        val vipLevel: Int
    )

    private val partnerMetaCache = java.util.concurrent.ConcurrentHashMap<String, PartnerChatMeta>()

    suspend fun fetchPartnerChatMeta(
        context: Context,
        targetUserIdOrUid: String
    ): PartnerChatMeta? {
        val fs = getFirestore(context) ?: return null
        val clean = targetUserIdOrUid.trim()
        if (clean.isBlank()) return null
        return try {
            var doc = fs.collection(COL_USERS).document(clean).get().await()
            if (!doc.exists()) {
                val num = clean.toLongOrNull()
                if (num != null) {
                    doc = fs.collection(COL_USERS).whereEqualTo("uid", num).limit(1).get().await()
                        .documents.firstOrNull() ?: return null
                } else {
                    return null
                }
            }
            val meta = PartnerChatMeta(
                userId = doc.id,
                uid = (doc.getLong("uid")?.toString()) ?: doc.getString("uidString").orEmpty(),
                name = doc.getString("name").orEmpty().ifBlank { "Ora User" },
                avatarUrl = doc.getString("photo").orEmpty(),
                equippedFrameId = doc.getString("equippedFrameId")?.ifBlank { null },
                equippedBubbleId = doc.getString("equippedBubbleId")?.ifBlank { null },
                level = (doc.getLong("level") ?: 1L).toInt().coerceAtLeast(1),
                vipLevel = (doc.getLong("vipLevel") ?: 0L).toInt().coerceAtLeast(0)
            )
            partnerMetaCache[doc.id] = meta
            if (clean != doc.id) partnerMetaCache[clean] = meta
            meta
        } catch (_: Exception) {
            null
        }
    }

    suspend fun sendDirectMessage(
        context: Context,
        myUid: String,
        myName: String,
        myPhoto: String,
        myFrameId: String? = null,
        myBubbleId: String? = null,
        otherUid: String,
        otherName: String,
        otherPhoto: String = "",
        otherFrameId: String? = null,
        msgId: String? = null,
        text: String
    ): Boolean {
        val fs = getFirestore(context) ?: return false
        val clean = text.trim()
        if (myUid.isBlank() || otherUid.isBlank() || clean.isEmpty()) return false
        if (isEitherUserBlocked(context, myUid, otherUid)) return false
        val chatId = buildDirectChatId(myUid, otherUid)
        val chatRef = fs.collection(COL_CHATS).document(chatId)
        val now = System.currentTimeMillis()
        val resolvedMsgId = msgId?.trim()?.takeIf { it.isNotBlank() } ?: "${now}_${myUid.take(8)}"
        val msgRef = chatRef.collection(SUB_DM_MESSAGES).document(resolvedMsgId)
        val photosMap = mutableMapOf(myUid to myPhoto)
        if (otherPhoto.isNotBlank()) photosMap[otherUid] = otherPhoto
        val framesMap = mutableMapOf(myUid to myFrameId.orEmpty())
        if (!otherFrameId.isNullOrBlank()) framesMap[otherUid] = otherFrameId
        return try {
            logWrite("sendDirectMessage", "$COL_CHATS/$chatId + ${msgRef.id}")
            val batch = fs.batch()
            batch.set(
                chatRef,
                mapOf(
                    "participants" to listOf(myUid, otherUid).sorted(),
                    "participantNames" to mapOf(myUid to myName, otherUid to otherName),
                    "participantPhotos" to photosMap,
                    "participantFrames" to framesMap,
                    "participantBubbles" to mapOf(myUid to myBubbleId.orEmpty()),
                    "lastMessage" to clean,
                    "lastSenderUid" to myUid,
                    "lastTimestamp" to now,
                    "unread" to mapOf(otherUid to com.google.firebase.firestore.FieldValue.increment(1))
                ),
                SetOptions.merge()
            )
            batch.set(
                msgRef,
                mapOf(
                    "senderUid" to myUid,
                    "senderName" to myName,
                    "bubbleId" to myBubbleId.orEmpty(),
                    "text" to clean,
                    "timestamp" to now
                )
            )
            batch.commit().await()
            true
        } catch (_: Exception) {
            false
        }
    }

    // ---- Relationship requests (Couple/CP, Friend, Brother, Sister) ----
    // Flow: sender applies (free) -> request doc in the rules-safe moments-backed store +
    // confirm DM message -> recipient accepts on own profile. Each user only writes their OWN
    // partner fields (allowed by existing users rules), so no new Firestore rules are needed.

    private fun normalizeRelationshipType(type: String): String = when (type.trim().uppercase()) {
        "COUPLE", "CP" -> "COUPLE"
        "FRIEND" -> "FRIEND"
        "BROTHER", "BRO" -> "BROTHER"
        "SISTER" -> "SISTER"
        else -> ""
    }

    fun relationshipPriceForType(type: String): Long = when (normalizeRelationshipType(type)) {
        "COUPLE", "FRIEND", "BROTHER", "SISTER" -> 0L
        else -> 0L
    }

    private fun relationshipFieldPrefix(type: String): String = when (normalizeRelationshipType(type)) {
        "COUPLE" -> "cpPartner"
        "FRIEND" -> "friendPartner"
        "BROTHER" -> "brotherPartner"
        "SISTER" -> "sisterPartner"
        else -> "cpPartner"
    }

    private fun relationshipTypeLabel(type: String): String = when (normalizeRelationshipType(type)) {
        "COUPLE" -> "CP/Couple"
        "FRIEND" -> "Friend"
        "BROTHER" -> "Brother"
        "SISTER" -> "Sister"
        else -> "Relationship"
    }

    private fun relationshipRequestDocId(fromUid: String, toUid: String, type: String): String =
        "sys_rel_req_${sanitizeKey(fromUid)}_${sanitizeKey(toUid)}_$type"

    /**
     * Creates a pending relationship request.
     * Returns: OK / DUPLICATE / SELF / TARGET_NOT_FOUND / BLOCKED / PERMISSION_DENIED / ERROR.
     * On success also sends a confirm DM message to the other user.
     */
    suspend fun createRelationshipRequestInFirestore(
        context: Context,
        targetUserIdOrUid: String,
        type: String
    ): String {
        val fs = getFirestore(context) ?: return "ERROR"
        val fromUid = currentAuthUid()
        if (fromUid.isBlank()) return "ERROR"
        val cleanType = normalizeRelationshipType(type).ifBlank { return "ERROR" }
        val targetMeta = fetchPartnerChatMeta(context, targetUserIdOrUid)
            ?: return "TARGET_NOT_FOUND"
        val toUid = targetMeta.userId
        if (toUid.isBlank() || toUid == fromUid) return "SELF"
        return try {
            if (isEitherUserBlocked(context, fromUid, toUid)) return "BLOCKED"
            val prefix = relationshipFieldPrefix(cleanType)
            val fromRef = fs.collection(COL_USERS).document(fromUid)
            val requestId = relationshipRequestDocId(fromUid, toUid, cleanType)
            val requestRef = fs.collection(COL_RELATIONSHIP_DOCS).document(requestId)
            val now = System.currentTimeMillis()
            logWrite("createRelationshipRequestInFirestore", "$COL_RELATIONSHIP_DOCS/$requestId")
            val txResult = fs.runTransaction { tx ->
                val existing = tx.get(requestRef)
                if (existing.exists()) {
                    val st = existing.getString("status").orEmpty()
                    if (st == "PENDING" || st == "ACCEPTED") {
                        throw IllegalStateException("DUPLICATE")
                    }
                }
                val fromSnap = tx.get(fromRef)
                if (!fromSnap.exists()) throw IllegalStateException("ERROR")
                if (fromSnap.getString("${prefix}Uid").orEmpty().isNotBlank()) {
                    throw IllegalStateException("DUPLICATE")
                }
                val toRef = fs.collection(COL_USERS).document(toUid)
                val toSnap = tx.get(toRef)
                if (toSnap.exists() && toSnap.getString("${prefix}Uid").orEmpty().isNotBlank()) {
                    throw IllegalStateException("DUPLICATE")
                }
                val fromName = fromSnap.getString("name").orEmpty().ifBlank { "Ora User" }
                val fromAvatar = fromSnap.getString("photo").orEmpty()
                tx.set(
                    requestRef,
                    mapOf(
                        "authorGoogleUid" to fromUid,
                        "docKind" to REL_DOC_KIND_REQUEST,
                        "fromUid" to fromUid,
                        "fromName" to fromName,
                        "fromAvatarUrl" to fromAvatar,
                        "toUid" to toUid,
                        "toName" to targetMeta.name,
                        "toAvatarUrl" to targetMeta.avatarUrl,
                        "type" to cleanType,
                        "price" to 0L,
                        "status" to "PENDING",
                        "createdAt" to now
                    )
                )
                "OK"
            }.await()
            if (txResult == "OK") {
                // Confirm message (DM) so the other user knows + can confirm from own profile.
                val mySnap = runCatching {
                    fs.collection(COL_USERS).document(fromUid).get().await()
                }.getOrNull()
                val fromName = mySnap?.getString("name").orEmpty().ifBlank { "Ora User" }
                val fromAvatar = mySnap?.getString("photo").orEmpty()
                runCatching {
                    sendDirectMessage(
                        context = context,
                        myUid = fromUid,
                        myName = fromName,
                        myPhoto = fromAvatar,
                        otherUid = toUid,
                        otherName = targetMeta.name,
                        otherPhoto = targetMeta.avatarUrl,
                        text = "Hi ${targetMeta.name}! $fromName ne aapko apna " +
                            "${relationshipTypeLabel(cleanType)} relationship lagane ki request bheji hai. " +
                            "Please apni profile par Relationship card me Confirm karke relationship confirm karein."
                    )
                }
            }
            txResult
        } catch (e: Exception) {
            // Transaction exceptions may wrap the IllegalStateException cause — check whole chain.
            var msg = ""
            var cur: Throwable? = e
            var hops = 0
            while (cur != null && hops < 6) {
                msg += " " + (cur.message.orEmpty())
                cur = cur.cause
                hops++
            }
            when {
                msg.contains("LOW_BALANCE") -> "LOW_BALANCE"
                msg.contains("DUPLICATE") -> "DUPLICATE"
                msg.contains("PERMISSION_DENIED", ignoreCase = true) -> "PERMISSION_DENIED"
                else -> "ERROR"
            }
        }
    }

    /** Authoritative diamond balance of the signed-in user (for refreshing local wallet after a relationship request). */
    suspend fun fetchMyDiamondBalance(context: Context): Int? {
        val fs = getFirestore(context) ?: return null
        val myUid = currentAuthUid()
        if (myUid.isBlank()) return null
        return try {
            val snap = fs.collection(COL_USERS).document(myUid).get().await()
            if (snap.exists()) (snap.getLong("diamond") ?: 0L).coerceIn(0L, Int.MAX_VALUE.toLong()).toInt()
            else null
        } catch (_: Exception) {
            null
        }
    }

    /** Pending incoming relationship requests for the signed-in user (in-app notifications). */
    suspend fun fetchPendingRelationshipRequests(context: Context): List<RelationshipRequest> {
        val fs = getFirestore(context) ?: return emptyList()
        val myUid = currentAuthUid()
        if (myUid.isBlank()) return emptyList()
        return try {
            // Single-field filter only (no composite index); filter docKind/status on the client.
            val snap = fs.collection(COL_RELATIONSHIP_DOCS)
                .whereEqualTo("toUid", myUid)
                .get().await()
            snap.documents.mapNotNull { doc ->
                if (doc.getString("docKind").orEmpty() != REL_DOC_KIND_REQUEST) return@mapNotNull null
                if (doc.getString("status").orEmpty() != "PENDING") return@mapNotNull null
                val type = normalizeRelationshipType(doc.getString("type").orEmpty())
                if (type.isBlank()) return@mapNotNull null
                RelationshipRequest(
                    id = doc.id,
                    fromUid = doc.getString("fromUid").orEmpty(),
                    fromName = doc.getString("fromName").orEmpty().ifBlank { "Ora User" },
                    fromAvatarUrl = doc.getString("fromAvatarUrl").orEmpty(),
                    toUid = doc.getString("toUid").orEmpty(),
                    type = type,
                    price = 0L,
                    status = "PENDING",
                    createdAt = doc.getLong("createdAt") ?: 0L
                )
            }.sortedBy { it.createdAt }
        } catch (_: Exception) {
            emptyList()
        }
    }

    /**
     * Sender-side sync: when the other user accepts, update my own profile partner fields.
     * Safe to call repeatedly (e.g. periodic root sync).
     */
    suspend fun syncAcceptedRelationshipsForMe(context: Context) {
        val fs = getFirestore(context) ?: return
        val myUid = currentAuthUid()
        if (myUid.isBlank()) return
        try {
            val snap = fs.collection(COL_RELATIONSHIP_DOCS)
                .whereEqualTo("fromUid", myUid)
                .get().await()
            val accepted = snap.documents.filter { doc ->
                doc.getString("docKind").orEmpty() == REL_DOC_KIND_REQUEST &&
                    doc.getString("status").orEmpty() == "ACCEPTED"
            }
            if (accepted.isEmpty()) return
            val myRef = fs.collection(COL_USERS).document(myUid)
            val mySnap = myRef.get().await()
            if (!mySnap.exists()) return
            for (doc in accepted) {
                val type = normalizeRelationshipType(doc.getString("type").orEmpty())
                if (type.isBlank()) continue
                val prefix = relationshipFieldPrefix(type)
                val existing = mySnap.getString("${prefix}Uid").orEmpty()
                val toUid = doc.getString("toUid").orEmpty()
                if (toUid.isBlank()) continue
                if (existing.isNotBlank()) continue
                val updates = mapOf(
                    "${prefix}Uid" to toUid,
                    "${prefix}Name" to doc.getString("toName").orEmpty(),
                    "${prefix}AvatarUrl" to doc.getString("toAvatarUrl").orEmpty()
                )
                myRef.update(updates).await()
            }
        } catch (e: Exception) {
            android.util.Log.w("RelationshipSync", "syncAcceptedRelationshipsForMe failed", e)
        }
    }

    /**
     * Recipient-side confirm/decline. Accept updates the request doc, sets MY partner fields,
     * and for a COUPLE/CP creates a public celebration event shown to every signed-in user.
     */
    suspend fun respondToRelationshipRequest(
        context: Context,
        requestId: String,
        accept: Boolean
    ): Boolean {
        val fs = getFirestore(context) ?: return false
        val myUid = currentAuthUid()
        if (myUid.isBlank() || requestId.isBlank()) return false
        return try {
            val requestRef = fs.collection(COL_RELATIONSHIP_DOCS).document(requestId)
            logWrite(
                "respondToRelationshipRequest",
                "$COL_RELATIONSHIP_DOCS/$requestId accept=$accept"
            )
            val now = System.currentTimeMillis()
            val eventId = "sys_cp_evt_${sanitizeKey(myUid)}_${now}_${(Math.random() * 100000).toInt()}"
            val eventRef = fs.collection(COL_RELATIONSHIP_DOCS).document(eventId)
            fs.runTransaction { tx ->
                val req = tx.get(requestRef)
                if (!req.exists()) throw IllegalStateException("NOT_FOUND")
                if (req.getString("docKind").orEmpty() != REL_DOC_KIND_REQUEST) {
                    throw IllegalStateException("NOT_FOUND")
                }
                if (req.getString("toUid").orEmpty() != myUid) {
                    throw IllegalStateException("FORBIDDEN")
                }
                if (req.getString("status").orEmpty() != "PENDING") {
                    throw IllegalStateException("DONE")
                }
                val type = normalizeRelationshipType(req.getString("type").orEmpty()).ifBlank {
                    throw IllegalStateException("ERROR")
                }
                val prefix = relationshipFieldPrefix(type)
                val fromUid = req.getString("fromUid").orEmpty()
                val fromName = req.getString("fromName").orEmpty()
                val fromAvatar = req.getString("fromAvatarUrl").orEmpty()
                val toName = req.getString("toName").orEmpty()
                val toAvatar = req.getString("toAvatarUrl").orEmpty()
                if (fromUid.isBlank()) throw IllegalStateException("ERROR")
                val fromRef = fs.collection(COL_USERS).document(fromUid)
                val myRef = fs.collection(COL_USERS).document(myUid)
                if (accept) {
                    val fromSnap = tx.get(fromRef)
                    val mySnap = tx.get(myRef)
                    val fromExisting = fromSnap.getString("${prefix}Uid").orEmpty()
                    val myExisting = mySnap.getString("${prefix}Uid").orEmpty()
                    if (fromExisting.isNotBlank() && fromExisting != myUid) {
                        throw IllegalStateException("ALREADY_SET")
                    }
                    if (myExisting.isNotBlank() && myExisting != fromUid) {
                        throw IllegalStateException("ALREADY_SET")
                    }
                    val myName = mySnap.getString("name").orEmpty().ifBlank { toName }.ifBlank { "Ora User" }
                    val myAvatar = mySnap.getString("photo").orEmpty().ifBlank { toAvatar }
                    tx.update(
                        requestRef,
                        mapOf(
                            "status" to "ACCEPTED",
                            "acceptedAt" to now,
                            "acceptedBy" to myUid
                        )
                    )
                    tx.update(
                        myRef,
                        mapOf(
                            "${prefix}Uid" to fromUid,
                            "${prefix}Name" to fromName,
                            "${prefix}AvatarUrl" to fromAvatar
                        )
                    )
                    if (type == "COUPLE") {
                        tx.set(
                            eventRef,
                            mapOf(
                                "authorGoogleUid" to myUid,
                                "docKind" to REL_DOC_KIND_CP_EVENT,
                                "eventId" to eventId,
                                "type" to type,
                                "fromUid" to fromUid,
                                "fromName" to fromName,
                                "fromAvatarUrl" to fromAvatar,
                                "toUid" to myUid,
                                "toName" to myName,
                                "toAvatarUrl" to myAvatar,
                                "createdAt" to now
                            )
                        )
                    }
                } else {
                    tx.update(requestRef, mapOf("status" to "DECLINED"))
                }
                true
            }.await()
        } catch (e: Exception) {
            android.util.Log.w(
                "RelationshipRespond",
                "Failed requestId=$requestId accept=$accept",
                e
            )
            false
        }
    }

    /**
     * Removes the signed-in user's CP/Couple relationship: marks every active COUPLE request
     * between this user and their partner as REMOVED (so no sync can re-apply it) and clears
     * this user's own partner fields. The former partner's fields are cleared by
     * [syncRelationshipRemovalsForMe] on their next profile sync, since Firestore rules only
     * allow a user to write their own users/{uid} document.
     * Returns true if a CP or an active COUPLE request was found and cleared.
     */
    suspend fun removeCpRelationship(context: Context): Boolean {
        val fs = getFirestore(context) ?: return false
        val myUid = currentAuthUid()
        if (myUid.isBlank()) return false
        return try {
            val myRef = fs.collection(COL_USERS).document(myUid)
            val mySnap = myRef.get().await()
            val partnerUid = mySnap.getString("cpPartnerUid").orEmpty()
            val fromDocs = fs.collection(COL_RELATIONSHIP_DOCS)
                .whereEqualTo("fromUid", myUid)
                .get().await().documents
            val toDocs = fs.collection(COL_RELATIONSHIP_DOCS)
                .whereEqualTo("toUid", myUid)
                .get().await().documents
            val activeRequests = (fromDocs + toDocs).filter { doc ->
                doc.getString("docKind").orEmpty() == REL_DOC_KIND_REQUEST &&
                    normalizeRelationshipType(doc.getString("type").orEmpty()) == "COUPLE" &&
                    doc.getString("status").orEmpty() in setOf("PENDING", "ACCEPTED") &&
                    (partnerUid.isBlank() ||
                        doc.getString("fromUid").orEmpty() == partnerUid ||
                        doc.getString("toUid").orEmpty() == partnerUid)
            }
            if (partnerUid.isBlank() && activeRequests.isEmpty()) return false
            val now = System.currentTimeMillis()
            logWrite("removeCpRelationship", "users/$myUid + ${activeRequests.size} request(s)")
            val batch = fs.batch()
            for (doc in activeRequests) {
                batch.update(
                    fs.collection(COL_RELATIONSHIP_DOCS).document(doc.id),
                    mapOf(
                        "status" to "REMOVED",
                        "removedAt" to now,
                        "removedBy" to myUid
                    )
                )
            }
            batch.update(
                myRef,
                mapOf(
                    "cpPartnerUid" to "",
                    "cpPartnerName" to "",
                    "cpPartnerAvatarUrl" to ""
                )
            )
            batch.commit().await()
            true
        } catch (e: Exception) {
            android.util.Log.w("RelationshipRemove", "removeCpRelationship failed", e)
            false
        }
    }

    /**
     * Clears my own CP fields when the other side removed the relationship.
     * Safe to call repeatedly from the profile sync loop.
     */
    suspend fun syncRelationshipRemovalsForMe(context: Context) {
        val fs = getFirestore(context) ?: return
        val myUid = currentAuthUid()
        if (myUid.isBlank()) return
        try {
            val myRef = fs.collection(COL_USERS).document(myUid)
            val partnerUid = myRef.get().await().getString("cpPartnerUid").orEmpty()
            if (partnerUid.isBlank()) return
            val fromDocs = fs.collection(COL_RELATIONSHIP_DOCS)
                .whereEqualTo("fromUid", myUid)
                .get().await().documents
            val toDocs = fs.collection(COL_RELATIONSHIP_DOCS)
                .whereEqualTo("toUid", myUid)
                .get().await().documents
            val related = (fromDocs + toDocs).filter { doc ->
                doc.getString("docKind").orEmpty() == REL_DOC_KIND_REQUEST &&
                    normalizeRelationshipType(doc.getString("type").orEmpty()) == "COUPLE" &&
                    (doc.getString("fromUid").orEmpty() == partnerUid ||
                        doc.getString("toUid").orEmpty() == partnerUid)
            }
            val removed = related.any { it.getString("status").orEmpty() == "REMOVED" }
            val stillAccepted = related.any { it.getString("status").orEmpty() == "ACCEPTED" }
            if (removed && !stillAccepted) {
                logWrite("syncRelationshipRemovalsForMe", "users/$myUid")
                myRef.update(
                    mapOf(
                        "cpPartnerUid" to "",
                        "cpPartnerName" to "",
                        "cpPartnerAvatarUrl" to ""
                    )
                ).await()
            }
        } catch (e: Exception) {
            android.util.Log.w("RelationshipSync", "syncRelationshipRemovalsForMe failed", e)
        }
    }

    /** Listens for public CP celebration events so every signed-in app user sees the center SVGA. */
    fun observeCpCelebrationEvents(
        context: Context,
        onEvents: (List<CpCelebrationEvent>) -> Unit
    ): ListenerRegistration? {
        val fs = getFirestore(context) ?: return null
        if (currentAuthUid().isBlank()) return null
        return try {
            fs.collection(COL_RELATIONSHIP_DOCS)
                .whereEqualTo("docKind", REL_DOC_KIND_CP_EVENT)
                .addSnapshotListener { snap, _ ->
                    if (snap != null) {
                        val events = snap.documents.mapNotNull { d ->
                            if (d.getString("docKind").orEmpty() != REL_DOC_KIND_CP_EVENT) return@mapNotNull null
                            CpCelebrationEvent(
                                id = d.getString("eventId").orEmpty().ifBlank { d.id },
                                type = d.getString("type").orEmpty().ifBlank { "COUPLE" },
                                fromUid = d.getString("fromUid").orEmpty(),
                                fromName = d.getString("fromName").orEmpty().ifBlank { "Ora User" },
                                fromAvatarUrl = d.getString("fromAvatarUrl").orEmpty(),
                                toUid = d.getString("toUid").orEmpty(),
                                toName = d.getString("toName").orEmpty().ifBlank { "Ora User" },
                                toAvatarUrl = d.getString("toAvatarUrl").orEmpty(),
                                createdAt = d.getLong("createdAt") ?: 0L
                            )
                        }.sortedBy { it.createdAt }
                        onEvents(events)
                    }
                }
        } catch (_: Exception) {
            null
        }
    }

    fun removeCpCelebrationObserver(handle: ListenerRegistration?) {
        runCatching { handle?.remove() }
    }

    // ---- Global user blocks (used by direct messages) ----

    suspend fun setUserBlockedRemote(context: Context, targetUid: String, blocked: Boolean) {
        val fs = getFirestore(context) ?: return
        val myUid = currentAuthUid()
        if (myUid.isBlank() || targetUid.isBlank() || targetUid == myUid) return
        val ref = fs.collection(COL_USER_BLOCKS).document("${sanitizeKey(myUid)}_${sanitizeKey(targetUid)}")
        runCatching {
            if (blocked) {
                logWrite("setUserBlockedRemote.block", ref.path)
                ref.set(mapOf("blockerUid" to myUid, "blockedUid" to targetUid, "createdAt" to System.currentTimeMillis())).await()
            } else {
                logWrite("setUserBlockedRemote.unblock", ref.path)
                ref.delete().await()
            }
        }
    }

    suspend fun isEitherUserBlocked(context: Context, uidA: String, uidB: String): Boolean {
        val fs = getFirestore(context) ?: return false
        return try {
            val a = fs.collection(COL_USER_BLOCKS).document("${sanitizeKey(uidA)}_${sanitizeKey(uidB)}").get().await().exists()
            val b = fs.collection(COL_USER_BLOCKS).document("${sanitizeKey(uidB)}_${sanitizeKey(uidA)}").get().await().exists()
            a || b
        } catch (_: Exception) {
            false
        }
    }

    /** Transactional diamond top-up saving Noble Points & unlocked VIP level cleanly. */
    suspend fun rechargeDiamondsInFirestore(
        context: Context,
        amount: Int,
        newLevel: Int,
        newWealthXp: Long,
        newNoblePoints: Long = 0L,
        newVipLevel: Int = 0
    ): Boolean {
        if (amount <= 0) return true
        val fs = getFirestore(context) ?: return false
        val authUid = currentAuthUid()
        if (authUid.isBlank()) return false
        return try {
            val userRef = fs.collection(COL_USERS).document(authUid)
            logWrite("rechargeDiamondsInFirestore", "$COL_USERS/$authUid")
            fs.runTransaction { tx ->
                val snap = tx.get(userRef)
                val currentDiamonds = snap.getLong("diamond") ?: 0L
                val prevNoble = snap.getLong("noblePoints") ?: 0L
                val prevVip = (snap.getLong("vipLevel") ?: 0L).toInt()
                val updates = mutableMapOf<String, Any>(
                    "diamond" to (currentDiamonds + amount.toLong()),
                    "level" to newLevel.coerceIn(0, WealthLevelCatalog.MAX_LEVEL),
                    "wealthXp" to newWealthXp,
                    "noblePoints" to maxOf(prevNoble + amount.toLong() * ProfileStoreData.NOBLE_POINTS_PER_DIAMOND, newNoblePoints),
                    "vipLevel" to maxOf(prevVip, newVipLevel)
                )
                tx.update(userRef, updates)
                true
            }.await()
        } catch (_: Exception) {
            false
        }
    }

    suspend fun claimDailyVipBonusInFirestore(
        context: Context,
        bonusDiamonds: Int
    ): Boolean {
        if (bonusDiamonds <= 0) return true
        val fs = getFirestore(context) ?: return false
        val authUid = currentAuthUid()
        if (authUid.isBlank()) return false
        return try {
            val userRef = fs.collection(COL_USERS).document(authUid)
            logWrite("claimDailyVipBonusInFirestore", "$COL_USERS/$authUid")
            fs.runTransaction { tx ->
                val snap = tx.get(userRef)
                val currentDiamonds = snap.getLong("diamond") ?: 0L
                tx.update(userRef, "diamond", currentDiamonds + bonusDiamonds.toLong())
                true
            }.await()
        } catch (_: Exception) {
            false
        }
    }

    suspend fun syncUserEconomyStats(
        context: Context,
        ownerUid: String,
        name: String,
        avatarUrl: String,
        equippedFrameId: String?,
        level: Int,
        wealthXp: Long,
        followersCount: Int,
        country: String = ""
    ) {
        val fs = getFirestore(context) ?: return
        val authUid = currentAuthUid()
        if (authUid.isBlank()) return
        val now = System.currentTimeMillis()
        // Persist throttle across cold starts + skip if gift settlement already synced this level/wealthXp.
        val prefs = dedupePrefs(context)
        val persistedTs = lastEconomySync[authUid] ?: (prefs?.getLong("economy_ts_$authUid", 0L) ?: 0L).also {
            if (it > 0L) lastEconomySync[authUid] = it
        }
        if (now - persistedTs < 300_000L) return
        if (prefs != null &&
            prefs.getInt("economy_synced_lvl_$authUid", -1) == level.coerceIn(0, WealthLevelCatalog.MAX_LEVEL) &&
            prefs.getLong("economy_synced_xp_$authUid", -1L) == wealthXp.coerceAtLeast(0L)
        ) {
            return
        }
        try {
            val rankMap = mutableMapOf<String, Any>(
                "userId" to authUid,
                "uid" to ownerUid,
                "name" to name.trim().ifBlank { "Ora User" },
                "photo" to avatarUrl.trim(),
                "equippedFrameId" to equippedFrameId.orEmpty(),
                "level" to level.coerceIn(0, WealthLevelCatalog.MAX_LEVEL),
                "wealthXp" to wealthXp.coerceAtLeast(0L),
                "followersCount" to followersCount.toLong()
            )
            if (country.isNotBlank()) rankMap["country"] = country
            val rankHash = stableMapHash(rankMap)
            if (getIntHashCached(lastEconomyPayloadHashByUid, "economy_hash_$authUid", authUid, context) == rankHash) return
            logWrite("syncUserEconomyStats", "$COL_RANK_STATS/$authUid")
            // Single write to rankStats; user profile is only written on explicit profile changes.
            fs.collection(COL_RANK_STATS).document(authUid).set(rankMap, SetOptions.merge()).await()
            lastEconomySync[authUid] = now
            putIntHashCached(lastEconomyPayloadHashByUid, "economy_hash_$authUid", authUid, rankHash, context)
            prefs?.edit()?.putLong("economy_ts_$authUid", now)?.apply()
        } catch (_: Exception) {
            lastEconomySync.remove(authUid)
        }
    }

    private val lastEconomySync = java.util.concurrent.ConcurrentHashMap<String, Long>()

    fun observeUserGrants(
        context: Context,
        ownerUid: String,
        onGrantsChanged: (grantedIds: Set<String>, specialUid: String?, vipLevel: Int?) -> Unit
    ): ValueEventListener? {
        val db = getDatabase(context) ?: return null
        if (ownerUid.isBlank()) return null
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (!snapshot.exists()) return
                val idsNode = snapshot.child("grantedItemIds")
                val grantedIds = buildSet {
                    for (child in idsNode.children) {
                        val asStr = child.getValue(String::class.java)?.trim().orEmpty()
                        if (asStr.isNotBlank()) add(asStr)
                        else if (child.getValue(Boolean::class.java) == true && !child.key.isNullOrBlank()) {
                            add(child.key!!.trim())
                        }
                    }
                }
                val specialUid = snapshot.child("grantedSpecialUid").getValue(String::class.java)?.trim()?.ifBlank { null }
                val vipLevel = snapshot.child("vipLevel").getValue(Int::class.java)
                if (grantedIds.isNotEmpty() || specialUid != null || vipLevel != null) {
                    onGrantsChanged(grantedIds, specialUid, vipLevel)
                }
            }

            override fun onCancelled(error: DatabaseError) {}
        }
        return try {
            db.reference.child(RTDB_GRANTS).child(ownerUid.trim()).addListenerForSingleValueEvent(listener)
            listener
        } catch (_: Exception) {
            null
        }
    }

    fun removeUserGrantsObserver(context: Context, ownerUid: String, listener: ValueEventListener?) {
        if (listener == null || ownerUid.isBlank()) return
        val db = getDatabase(context) ?: return
        try {
            db.reference.child(RTDB_GRANTS).child(ownerUid.trim()).removeEventListener(listener)
        } catch (_: Exception) {
        }
    }

    suspend fun saveRoom(
        context: Context,
        room: LiveRoom,
        ownerUid: String,
        members: List<RoomParticipant>,
        moderation: RoomModerationState
    ) {
        val fs = getFirestore(context) ?: return
        val authUid = currentAuthUid()
        if (authUid.isBlank()) return
        val ownerNumUid = ownerUid.trim().toLongOrNull() ?: START_USER_UID
        val canonicalRoomId = room.id.ifBlank { computeRoomIdForUid(ownerNumUid) }

        val roomRef = fs.collection(COL_ROOMS).document(canonicalRoomId)
        val payload = mapOf<String, Any?>(
            "roomId" to canonicalRoomId,
            "name" to room.name.trim(),
            "photo" to room.photoPath.orEmpty(),
            "ownerUid" to authUid,
            "ownerNumericUid" to ownerNumUid,
            "country" to room.country.ifBlank { detectDeviceCountry(context) },
            "isLive" to room.isLive,
            "memberCount" to members.size.coerceAtLeast(1),
            "liveAudienceCount" to if (room.isLive) room.listenerCount.toIntOrNull()?.coerceAtLeast(1) ?: 1 else 0,
            "createdAt" to (if (room.createdAt > 0L) room.createdAt else System.currentTimeMillis()),
            "hostName" to room.hostName,
            "hostAvatarIndex" to room.hostAvatarIndex,
            "hostAvatarUrl" to room.hostAvatarUrl,
            "hostFrameId" to room.hostFrameId.orEmpty(),
            "category" to room.category,
            "language" to room.language,
            "emoji" to room.emoji,
            "gradientIndex" to room.gradientIndex,
            "badge" to room.badge.orEmpty(),
            "seatCount" to room.seatCount.coerceIn(8, 20),
            "hasPassword" to room.hasPassword,
            "password" to room.password,
            "announcement" to room.announcement,
            "seatPermission" to room.seatPermission,
            "micPermission" to room.micPermission,
            "isPrivateRoom" to room.isPrivateRoom,
            "activeMusicTitle" to "",
            "activeMusicArtist" to "",
            "isMusicActive" to false,
            "musicStartedBy" to "",
            "musicStartedByUid" to "",
            "wallpaperUrl" to room.wallpaperUrl,
            "adminIds" to moderation.adminIds.map { if (it == RoomController.LOCAL_USER_ID) authUid else it }.distinct()
        )
        try {
            val payloadHash = stableMapHash(payload)
            if (getIntHashCached(lastRoomPayloadHashByRoom, "room_hash_$canonicalRoomId", canonicalRoomId, context) != payloadHash) {
                logWrite("saveRoom", "$COL_ROOMS/$canonicalRoomId")
                roomRef.set(payload, SetOptions.merge()).await()
                putIntHashCached(lastRoomPayloadHashByRoom, "room_hash_$canonicalRoomId", canonicalRoomId, payloadHash, context)
            }
            val prevMembers = getMemberSnapshotCached(context, canonicalRoomId)
            val nextMembers = prevMembers.toMutableMap()
            var membersChanged = false
            members.forEach { member ->
                val netId = if (member.userId == RoomController.LOCAL_USER_ID) authUid else member.userId
                val key = sanitizeKey(netId)
                val sig = "${member.name}|${member.username}|${member.uid}|${member.avatarIndex}|${member.avatarUrl}|${member.frameId.orEmpty()}|${member.role.name}"
                if (prevMembers[key] != sig) {
                    logWrite("saveRoom.member", "$COL_ROOMS/$canonicalRoomId/$SUB_MEMBERS/$key")
                    roomRef.collection(SUB_MEMBERS).document(key).set(
                        mapOf(
                            "userId" to netId,
                            "name" to member.name,
                            "username" to member.username,
                            "uid" to member.uid,
                            "avatarIndex" to member.avatarIndex,
                            "avatarUrl" to member.avatarUrl,
                            "frameId" to member.frameId.orEmpty(),
                            "role" to member.role.name
                        ),
                        SetOptions.merge()
                    ).await()
                    nextMembers[key] = sig
                    membersChanged = true
                }
            }
            if (membersChanged || (prevMembers.isEmpty() && nextMembers.isNotEmpty())) {
                saveMemberSnapshotCached(context, canonicalRoomId, nextMembers)
            }
        } catch (_: Exception) {
        }
    }

    suspend fun fetchMyOwnedRoom(context: Context): LiveRoom? {
        val fs = getFirestore(context) ?: return null
        val authUid = currentAuthUid()
        if (authUid.isBlank()) return null
        return try {
            val snap = fs.collection(COL_ROOMS)
                .whereEqualTo("ownerUid", authUid)
                .get()
                .await()
            val doc = snap.documents.firstOrNull() ?: return null
            parseRoomDocument(doc, emptyMap(), authUid)
        } catch (_: Exception) {
            null
        }
    }

    suspend fun setRoomLiveState(
        context: Context,
        roomId: String,
        isLive: Boolean,
        listenerCount: String
    ) {
        val fs = getFirestore(context) ?: return
        val count = if (isLive) (listenerCount.toIntOrNull() ?: 1) else 0
        val targetState = isLive to count
        if (lastRoomLiveStateByRoom[roomId] == targetState) return
        try {
            logWrite("setRoomLiveState", "$COL_ROOMS/$roomId")
            fs.collection(COL_ROOMS).document(roomId).update(
                mapOf(
                    "isLive" to isLive,
                    "liveAudienceCount" to count
                )
            ).await()
            lastRoomLiveStateByRoom[roomId] = targetState
            lastRoomPayloadHashByRoom.remove(roomId)
        } catch (_: Exception) {
        }
    }

    suspend fun updateRoomAudienceCount(context: Context, roomId: String, liveAudienceCount: Int) {
        val fs = getFirestore(context) ?: return
        val clamped = liveAudienceCount.coerceAtLeast(0)
        val prev = lastRoomLiveStateByRoom[roomId]
        if (prev != null && prev.second == clamped) return
        logWrite("updateRoomAudienceCount", "$COL_ROOMS/$roomId")
        runCatching {
            fs.collection(COL_ROOMS).document(roomId).update(
                mapOf("liveAudienceCount" to clamped)
            ).await()
            lastRoomLiveStateByRoom[roomId] = (prev?.first ?: true) to clamped
        }
    }

    suspend fun clearLiveSessionData(context: Context, roomId: String) {
        val fs = getFirestore(context) ?: return
        val authUid = currentAuthUid()
        val roomRef = fs.collection(COL_ROOMS).document(roomId)
        val roomSnap = runCatching { roomRef.get().await() }.getOrNull()
        val ownerUid = roomSnap?.getString("ownerUid").orEmpty()
        val isOwner = authUid.isNotBlank() && ownerUid == authUid

        if (isOwner) {
            // Room owner cleanup: mark OFF and clear ONLY the owner's own presence/seat.
            // Never batch-delete SUB_SEATS / SUB_AUDIENCE / SUB_KICKS: other users who are
            // still seated must remain visible when the owner leaves and re-enters the room.
            logWrite("clearLiveSessionData.owner", "$COL_ROOMS/$roomId")
            runCatching {
                roomRef.update(
                    mapOf(
                        "isLive" to false,
                        "liveAudienceCount" to 0,
                        "activeMusicTitle" to "",
                        "activeMusicArtist" to "",
                        "isMusicActive" to false,
                        "musicStartedBy" to "",
                        "musicStartedByUid" to ""
                    )
                ).await()
                lastRoomLiveStateByRoom[roomId] = false to 0
                lastRoomPayloadHashByRoom.remove(roomId)
            }
            runCatching {
                roomRef.collection(SUB_AUDIENCE).document(authUid).delete().await()
            }
            val mySeats = runCatching {
                roomRef.collection(SUB_SEATS).whereEqualTo("occupantUid", authUid).get().await().documents
            }.getOrDefault(emptyList())
            mySeats.forEach { seatDoc ->
                val num = (seatDoc.getLong("seatNumber")?.toInt()) ?: seatDoc.id.toIntOrNull()
                logWrite("clearLiveSessionData.ownerSeat", seatDoc.reference.path)
                runCatching {
                    seatDoc.reference.update(
                        mapOf(
                            "occupantUid" to null,
                            "isMicOn" to false,
                            "isMutedByMod" to false,
                            "activeEmojiUrl" to null,
                            "activeEmojiType" to null,
                            "activeEmojiAt" to 0L
                        )
                    ).await()
                }
                if (num != null) lastSeatWriteByKey.remove("$roomId#$num")
            }
            runCatching {
                val db = getDatabase(context) ?: return@runCatching
                db.reference.child(RTDB_PRESENCE).child(roomId).child(sanitizeKey(authUid)).removeValue().await()
            }
        } else if (authUid.isNotBlank()) {
            // Non-owner: only delete our own audience/seat presence docs; never scan subcollections.
            logWrite("clearLiveSessionData.guest", "$COL_ROOMS/$roomId/$SUB_AUDIENCE/$authUid")
            runCatching { roomRef.collection(SUB_AUDIENCE).document(authUid).delete().await() }
            val mySeats = runCatching {
                roomRef.collection(SUB_SEATS).whereEqualTo("occupantUid", authUid).get().await().documents
            }.getOrDefault(emptyList())
            mySeats.forEach { seatDoc ->
                val num = (seatDoc.getLong("seatNumber")?.toInt()) ?: seatDoc.id.toIntOrNull()
                logWrite("clearLiveSessionData.guestSeat", seatDoc.reference.path)
                runCatching {
                    seatDoc.reference.update(
                        mapOf(
                            "occupantUid" to null,
                            "isMicOn" to false,
                            "isMutedByMod" to false,
                            "activeEmojiUrl" to null,
                            "activeEmojiType" to null,
                            "activeEmojiAt" to 0L
                        )
                    ).await()
                }
                if (num != null) lastSeatWriteByKey.remove("$roomId#$num")
            }
            runCatching {
                val db = getDatabase(context) ?: return@runCatching
                db.reference.child(RTDB_PRESENCE).child(roomId).child(sanitizeKey(authUid)).removeValue().await()
            }
        }
    }

    suspend fun saveRoomMembersAndModeration(
        context: Context,
        roomId: String,
        ownerId: String,
        members: List<RoomParticipant>,
        moderation: RoomModerationState
    ) {
        val fs = getFirestore(context) ?: return
        val authUid = currentAuthUid()
        if (authUid.isBlank()) return
        val roomRef = fs.collection(COL_ROOMS).document(roomId)
        try {
            val translatedAdmins = moderation.adminIds.map {
                if (it == RoomController.LOCAL_USER_ID) authUid else it
            }.distinct()
            val modHash = (translatedAdmins.sorted() to members.size.coerceAtLeast(1)).hashCode()
            if (lastModerationHashByRoom[roomId] != modHash) {
                logWrite("saveRoomMembersAndModeration", "$COL_ROOMS/$roomId")
                // Only owner can update room doc adminIds/memberCount per rules
                runCatching {
                    roomRef.update(
                        mapOf(
                            "adminIds" to translatedAdmins,
                            "memberCount" to members.size.coerceAtLeast(1)
                        )
                    ).await()
                    lastModerationHashByRoom[roomId] = modHash
                }
            }

            val prevMembers = getMemberSnapshotCached(context, roomId)
            val nextMembers = prevMembers.toMutableMap()
            var membersChanged = false
            val canWriteAllMembers = ownerId == RoomController.LOCAL_USER_ID ||
                moderation.adminIds.contains(RoomController.LOCAL_USER_ID)
            members.forEach { member ->
                val netId = if (member.userId == RoomController.LOCAL_USER_ID) authUid else member.userId
                val key = sanitizeKey(netId)
                val sig = "${member.name}|${member.username}|${member.uid}|${member.avatarIndex}|${member.avatarUrl}|${member.frameId.orEmpty()}|${member.role.name}"
                if (canWriteAllMembers || key == authUid) {
                    if (prevMembers[key] != sig) {
                        logWrite("saveRoomMembersAndModeration.member", "$COL_ROOMS/$roomId/$SUB_MEMBERS/$key")
                        runCatching {
                            roomRef.collection(SUB_MEMBERS).document(key).set(
                                mapOf(
                                    "userId" to netId,
                                    "name" to member.name,
                                    "username" to member.username,
                                    "uid" to member.uid,
                                    "avatarIndex" to member.avatarIndex,
                                    "avatarUrl" to member.avatarUrl,
                                    "frameId" to member.frameId.orEmpty(),
                                    "role" to member.role.name
                                ),
                                SetOptions.merge()
                            ).await()
                            nextMembers[key] = sig
                            membersChanged = true
                        }
                    }
                }
            }
            if (membersChanged) {
                saveMemberSnapshotCached(context, roomId, nextMembers)
            }

            val desiredBlockedIds = moderation.blockedUsers.map {
                if (it.userId == RoomController.LOCAL_USER_ID) authUid else it.userId
            }.toSet()
            if (lastBlockedIdsByRoom[roomId] != desiredBlockedIds) {
                val existingBlocked = roomRef.collection(SUB_BLOCKED).get().await()
                existingBlocked.documents.forEach { doc ->
                    if (!desiredBlockedIds.contains(doc.id)) {
                        logWrite("saveRoomMembersAndModeration.unblock", "$COL_ROOMS/$roomId/$SUB_BLOCKED/${doc.id}")
                        runCatching { doc.reference.delete().await() }
                    }
                }
                moderation.blockedUsers.forEach { p ->
                    val netId = if (p.userId == RoomController.LOCAL_USER_ID) authUid else p.userId
                    val key = sanitizeKey(netId)
                    logWrite("saveRoomMembersAndModeration.block", "$COL_ROOMS/$roomId/$SUB_BLOCKED/$key")
                    runCatching {
                        roomRef.collection(SUB_BLOCKED).document(key).set(
                            mapOf(
                                "userId" to netId,
                                "name" to p.name,
                                "uid" to p.uid,
                                "avatarIndex" to p.avatarIndex,
                                "avatarUrl" to p.avatarUrl
                            )
                        ).await()
                    }
                }
                lastBlockedIdsByRoom[roomId] = desiredBlockedIds
            }
        } catch (_: Exception) {
        }
    }

    suspend fun setRoomMusicState(
        context: Context,
        roomId: String,
        title: String,
        artist: String,
        isPlaying: Boolean,
        startedBy: String,
        startedByUid: String = ""
    ) {
        val fs = getFirestore(context) ?: return
        try {
            fs.collection(COL_ROOMS).document(roomId).update(
                mapOf(
                    "activeMusicTitle" to title,
                    "activeMusicArtist" to artist,
                    "isMusicActive" to isPlaying,
                    "musicStartedBy" to startedBy,
                    "musicStartedByUid" to startedByUid
                )
            ).await()
        } catch (_: Exception) {
        }
    }

    suspend fun setRoomWallpaper(
        context: Context,
        roomId: String,
        wallpaperUrl: String
    ) {
        val fs = getFirestore(context) ?: return
        try {
            fs.collection(COL_ROOMS).document(roomId).update(
                mapOf("wallpaperUrl" to wallpaperUrl)
            ).await()
        } catch (_: Exception) {
        }
    }

    suspend fun setRoomYouTubeState(
        context: Context,
        roomId: String,
        videoId: String,
        startedByUid: String = ""
    ) {
        val fs = getFirestore(context) ?: return
        if (roomId.isBlank()) return
        try {
            fs.collection(COL_ROOMS).document(roomId).update(
                mapOf(
                    "youtubeVideoId" to videoId.trim(),
                    "youtubeStartedByUid" to startedByUid.trim(),
                    "youtubeUpdatedAt" to System.currentTimeMillis()
                )
            ).await()
        } catch (_: Exception) {
        }
    }

    /** Marks the current signed-in user online/offline for followed-user presence. */
    suspend fun setMyOnlinePresence(context: Context, online: Boolean) {
        val fs = getFirestore(context) ?: return
        val authUid = currentAuthUid()
        if (authUid.isBlank()) return
        try {
            fs.collection(COL_USERS).document(authUid).update(
                mapOf(
                    "isOnline" to online,
                    "lastSeenAt" to System.currentTimeMillis()
                )
            ).await()
        } catch (_: Exception) {
        }
    }

    suspend fun fetchFollowedUserProfiles(
        context: Context,
        userIds: Collection<String>
    ): List<FollowedUserProfile> {
        val fs = getFirestore(context) ?: return emptyList()
        val cleanIds = userIds.map { it.trim() }.filter { it.isNotBlank() }.distinct()
        if (cleanIds.isEmpty()) return emptyList()
        val now = System.currentTimeMillis()
        val staleMs = 3 * 60 * 1000L
        val out = mutableListOf<FollowedUserProfile>()
        for (rawId in cleanIds) {
            try {
                val normalized = rawId.removePrefix("owner_").removePrefix("uid_").trim()
                var doc: com.google.firebase.firestore.DocumentSnapshot? = null
                val candidates = listOf(rawId, normalized).filter { it.isNotBlank() }.distinct()
                for (candidate in candidates) {
                    val direct = fs.collection(COL_USERS).document(candidate).get().await()
                    if (direct.exists()) {
                        doc = direct
                        break
                    }
                    val numeric = candidate.toLongOrNull()
                    val found = if (numeric != null) {
                        fs.collection(COL_USERS)
                            .whereEqualTo("uid", numeric).limit(1).get().await()
                            .documents.firstOrNull()
                    } else {
                        fs.collection(COL_USERS)
                            .whereEqualTo("googleUid", candidate).limit(1).get().await()
                            .documents.firstOrNull()
                    }
                    if (found != null) {
                        doc = found
                        break
                    }
                }
                if (doc == null || !doc.exists()) continue
                val name = doc.getString("name").orEmpty().ifBlank { "Ora User" }
                val photo = doc.getString("photo").orEmpty()
                val numericUid = doc.getLong("uid")?.toString()
                    ?: doc.getString("uidString").orEmpty()
                val lastSeen = doc.getLong("lastSeenAt") ?: 0L
                val isOnlineFlag = doc.getBoolean("isOnline") ?: false
                val online = isOnlineFlag && (lastSeen <= 0L || now - lastSeen <= staleMs)
                out += FollowedUserProfile(
                    userId = doc.id,
                    uid = numericUid,
                    name = name,
                    avatarUrl = photo,
                    isOnline = online,
                    lastSeenAt = lastSeen
                )
            } catch (_: Exception) {
            }
        }
        return out
    }

    suspend fun fetchSnapshot(
        context: Context,
        ownerUid: String,
        country: String = ""
    ): FirebaseRoomsSnapshot? {
        val fs = getFirestore(context) ?: return null
        val authUid = currentAuthUid()
        if (authUid.isBlank()) return null

        return try {
            val statsSnap = fs.collection(COL_ROOM_STATS).get().await()
            val statsMap = statsSnap.documents.associateBy { it.id }

            val userSnap = fs.collection(COL_USERS).document(authUid).get().await()
            var myRoomId = userSnap.getString("myRoomId").orEmpty()

            // Fetch globally (no country filter) ordered with live rooms first so every live room is visible to all users.
            val roomsDocs = fs.collection(COL_ROOMS)
                .orderBy("isLive", Query.Direction.DESCENDING)
                .limit(100)
                .get()
                .await()
                .documents
                .toMutableList()

            if (myRoomId.isNotBlank() && roomsDocs.none { it.id == myRoomId }) {
                runCatching {
                    val myDoc = fs.collection(COL_ROOMS).document(myRoomId).get().await()
                    if (myDoc.exists()) roomsDocs += myDoc
                }
            }

            val parsedRooms = roomsDocs.mapNotNull { doc ->
                parseRoomDocument(doc, statsMap, authUid)
            }
            if (myRoomId.isBlank()) {
                myRoomId = parsedRooms.firstOrNull { it.ownerId == RoomController.LOCAL_USER_ID }?.id.orEmpty()
            }

            val modMap = mutableMapOf<String, RoomModerationState>()
            for (r in parsedRooms) {
                val rDoc = roomsDocs.firstOrNull { it.id == r.id }
                @Suppress("UNCHECKED_CAST")
                val rawAdmins = (rDoc?.get("adminIds") as? List<String>).orEmpty()
                val adminIds = rawAdmins.map { fromNetworkParticipantId(it, authUid) }.toSet()
                modMap[r.id] = RoomModerationState(adminIds = adminIds)
            }

            QuotaGuard.recordSuccess()
            FirebaseRoomsSnapshot(
                myRoomId = myRoomId,
                rooms = parsedRooms,
                moderationMap = modMap
            )
        } catch (_: Exception) {
            null
        }
    }

    fun observeRooms(
        context: Context,
        country: String,
        onChanged: (List<LiveRoom>, Map<String, RoomModerationState>) -> Unit
    ): LeaderboardObserverHandle? {
        val fs = getFirestore(context) ?: return null
        val authUid = currentAuthUid()
        if (authUid.isBlank()) return null

        var latestRoomDocs = emptyList<com.google.firebase.firestore.DocumentSnapshot>()
        var latestStats = emptyMap<String, com.google.firebase.firestore.DocumentSnapshot>()

        fun emit() {
            val rooms = latestRoomDocs.mapNotNull { doc ->
                parseRoomDocument(doc, latestStats, authUid)
            }
            val modMap = latestRoomDocs.associate { doc ->
                @Suppress("UNCHECKED_CAST")
                val admins = (doc.get("adminIds") as? List<String>).orEmpty()
                    .map { fromNetworkParticipantId(it, authUid) }
                    .toSet()
                doc.id to RoomModerationState(adminIds = admins)
            }
            onChanged(rooms, modMap)
        }

        return try {
            // Single global listener sorted with live rooms first (no country filter),
            // so any user's newly live room immediately shows up for all users.
            val baseQuery = fs.collection(COL_ROOMS)
                .orderBy("isLive", Query.Direction.DESCENDING)
                .limit(100)
            logListener("ATTACH", "observeRooms", "$COL_ROOMS (ALL live-first)")
            val regRooms = baseQuery.addSnapshotListener { snap, _ ->
                if (snap != null) {
                    QuotaGuard.recordSuccess()
                    latestRoomDocs = snap.documents
                    emit()
                }
            }
            LeaderboardObserverHandle(listOf(regRooms))
        } catch (_: Exception) {
            null
        }
    }

    fun removeRoomsObserver(handle: LeaderboardObserverHandle?) {
        if (handle != null && handle.registrations.isNotEmpty()) {
            logListener("REMOVE", "removeRoomsObserver", "$COL_ROOMS (${handle.registrations.size} regs)")
        }
        handle?.registrations?.forEach { runCatching { it.remove() } }
    }

    private fun parseRoomDocument(
        doc: com.google.firebase.firestore.DocumentSnapshot,
        statsMap: Map<String, com.google.firebase.firestore.DocumentSnapshot>,
        currentAuthUid: String
    ): LiveRoom? {
        val id = doc.getString("roomId") ?: doc.id
        val name = doc.getString("name").orEmpty()
        if (name.isBlank()) return null

        val ownerGoogleUid = doc.getString("ownerUid").orEmpty()
        val ownerNumUid = (doc.getLong("ownerNumericUid") ?: START_USER_UID).toString()
        val isMine = currentAuthUid.isNotBlank() && ownerGoogleUid == currentAuthUid
        val resolvedOwnerId = if (isMine) RoomController.LOCAL_USER_ID else "owner_$ownerGoogleUid"
        val category = doc.getString("category").orEmpty().ifBlank { "Music" }
        val isLive = doc.getBoolean("isLive") ?: false
        val audienceCount = (doc.getLong("liveAudienceCount") ?: 0L).toInt()
        val memberCount = (doc.getLong("memberCount") ?: 0L).toInt()

        val statDoc = statsMap[id]
        val dayOk = statDoc?.getString("giftDayKey") == currentDayKey()
        val weekOk = statDoc?.getString("giftWeekKey") == currentWeekKey()
        val monthOk = statDoc?.getString("giftMonthKey") == currentMonthKey()

        return LiveRoom(
            id = id,
            name = name,
            hostName = doc.getString("hostName").orEmpty().ifBlank { "Ora Host" },
            category = category,
            listenerCount = if (isLive) audienceCount.coerceAtLeast(1).toString() else "0",
            emoji = doc.getString("emoji").orEmpty().ifBlank { RoomCatalog.emojiForCategory(category) },
            gradientIndex = (doc.getLong("gradientIndex") ?: 0L).toInt(),
            badge = doc.getString("badge")?.ifBlank { null },
            hostAvatarIndex = (doc.getLong("hostAvatarIndex") ?: 0L).toInt(),
            hostAvatarUrl = doc.getString("hostAvatarUrl").orEmpty(),
            isUserCreated = isMine,
            seatCount = (doc.getLong("seatCount") ?: 8L).toInt().coerceIn(8, 20),
            hasPassword = doc.getBoolean("hasPassword") ?: false,
            password = doc.getString("password").orEmpty(),
            isFull = false,
            uid = id,
            ownerId = resolvedOwnerId,
            ownerUid = ownerNumUid,
            country = doc.getString("country").orEmpty(),
            isLive = isLive,
            photoPath = doc.getString("photo")?.ifBlank { null },
            announcement = doc.getString("announcement").orEmpty(),
            language = doc.getString("language").orEmpty().ifBlank { "English" },
            seatPermission = doc.getString("seatPermission").orEmpty().ifBlank { "Everyone" },
            micPermission = doc.getString("micPermission").orEmpty().ifBlank { "Everyone" },
            isPrivateRoom = doc.getBoolean("isPrivateRoom") ?: false,
            hostFrameId = doc.getString("hostFrameId")?.ifBlank { null },
            activeMusicTitle = doc.getString("activeMusicTitle").orEmpty(),
            activeMusicArtist = doc.getString("activeMusicArtist").orEmpty(),
            isMusicActive = doc.getBoolean("isMusicActive") ?: false,
            musicStartedBy = doc.getString("musicStartedBy").orEmpty(),
            musicStartedByUid = doc.getString("musicStartedByUid").orEmpty(),
            wallpaperUrl = doc.getString("wallpaperUrl").orEmpty(),
            youtubeVideoId = doc.getString("youtubeVideoId").orEmpty(),
            youtubeStartedByUid = doc.getString("youtubeStartedByUid").orEmpty(),
            youtubeUpdatedAt = doc.getLong("youtubeUpdatedAt") ?: 0L,
            memberCount = memberCount,
            createdAt = doc.getLong("createdAt") ?: 0L,
            giftScoreTotal = statDoc?.getLong("giftScoreTotal") ?: 0L,
            giftScoreToday = if (dayOk) (statDoc?.getLong("giftScoreToday") ?: 0L) else 0L,
            giftScoreWeek = if (weekOk) (statDoc?.getLong("giftScoreWeek") ?: 0L) else 0L,
            giftScoreMonth = if (monthOk) (statDoc?.getLong("giftScoreMonth") ?: 0L) else 0L
        )
    }

    suspend fun searchUsersInFirestore(
        context: Context,
        query: String,
        myCountry: String
    ): List<DiscoverUser> {
        val fs = getFirestore(context) ?: return emptyList()
        val clean = query.trim()
        if (clean.isBlank()) return emptyList()
        return try {
            val baseQuery = if (myCountry.isNotBlank()) {
                fs.collection(COL_USERS).whereEqualTo("country", myCountry).get().await()
            } else {
                fs.collection(COL_USERS).get().await()
            }
            val numericQuery = clean.toLongOrNull()
            baseQuery.documents.mapNotNull { doc ->
                val uid = doc.getLong("uid") ?: return@mapNotNull null
                val name = doc.getString("name").orEmpty()
                val matches = (numericQuery != null && uid == numericQuery) ||
                    name.contains(clean, ignoreCase = true)
                if (!matches) return@mapNotNull null
                DiscoverUser(
                    id = doc.getString("googleUid") ?: doc.id,
                    name = name.ifBlank { "Ora User" },
                    bio = "UID: $uid • Lv.${(doc.getLong("level") ?: 1L).toInt()}",
                    uid = uid.toString(),
                    category = doc.getString("country").orEmpty(),
                    followersCount = (doc.getLong("followersCount") ?: 0L).toInt(),
                    followingCount = 0,
                    avatarIndex = 0,
                    isTrending = false,
                    isOnline = true,
                    avatarUrl = doc.getString("photo").orEmpty(),
                    equippedFrameId = doc.getString("equippedFrameId")?.ifBlank { null }
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun searchRoomInFirestore(
        context: Context,
        query: String,
        myCountry: String
    ): Pair<LiveRoom?, String?> {
        val fs = getFirestore(context) ?: return null to null
        val authUid = currentAuthUid()
        val clean = query.trim()
        if (clean.isBlank()) return null to null
        return try {
            // 1. Direct lookup by exact Room ID (100000, 100001...)
            val exactDoc = fs.collection(COL_ROOMS).document(clean).get().await()
            if (exactDoc.exists()) {
                val room = parseRoomDocument(exactDoc, emptyMap(), authUid)
                return when {
                    room == null -> null to null
                    myCountry.isNotBlank() && !room.country.equals(myCountry, ignoreCase = true) ->
                        null to "country_mismatch"
                    else -> room to null
                }
            }
            // 2. Fallback global name/uid match (no country lock)
            val q = fs.collection(COL_ROOMS).limit(100).get().await()
            val match = q.documents.mapNotNull { parseRoomDocument(it, emptyMap(), authUid) }
                .firstOrNull {
                    it.uid == clean || it.name.contains(clean, ignoreCase = true)
                }
            match to null
        } catch (_: Exception) {
            null to null
        }
    }

    suspend fun joinRoomPresence(
        context: Context,
        roomId: String,
        participant: RoomParticipant,
        networkId: String,
        entryEffectId: String?,
        vipLevel: Int,
        entryPattiUrl: String = ""
    ) {
        val fs = getFirestore(context) ?: return
        val roomRef = fs.collection(COL_ROOMS).document(roomId)
        try {
            logWrite("joinRoomPresence", "$COL_ROOMS/$roomId/$SUB_AUDIENCE/$networkId")
            roomRef.collection(SUB_AUDIENCE).document(networkId).set(
                mapOf(
                    "googleUid" to networkId,
                    "userId" to networkId,
                    "name" to participant.name,
                    "username" to participant.username,
                    "uid" to participant.uid,
                    "avatarIndex" to participant.avatarIndex,
                    "avatarUrl" to participant.avatarUrl,
                    "frameId" to participant.frameId.orEmpty(),
                    "bubbleId" to participant.bubbleId.orEmpty(),
                    "entryEffectId" to entryEffectId.orEmpty(),
                    "entryPattiUrl" to entryPattiUrl.trim(),
                    "vipLevel" to vipLevel,
                    "level" to participant.level,
                    "role" to participant.role.name,
                    "joinedAt" to System.currentTimeMillis(),
                    "lastSeenAt" to System.currentTimeMillis()
                )
            ).await()
        } catch (_: Exception) {
        }

        // Keep room marked LIVE while anyone is present (matches audience-member room rule).
        runCatching {
            val prevCount = lastRoomLiveStateByRoom[roomId]?.second ?: 0
            val liveCount = maxOf(1, prevCount)
            logWrite("joinRoomPresence.markLive", "$COL_ROOMS/$roomId")
            roomRef.update(
                mapOf(
                    "isLive" to true,
                    "liveAudienceCount" to liveCount
                )
            ).await()
            lastRoomLiveStateByRoom[roomId] = true to liveCount
            lastRoomPayloadHashByRoom.remove(roomId)
        }

        // Owner auto-seat on Seat 1 is written once by RoomController (or here without
        // an extra read when owner has no seat yet); no re-read of the whole room.
        if (participant.role == RoomRole.OWNER) {
            runCatching {
                writeSeatOccupant(
                    context = context,
                    roomId = roomId,
                    seatNumber = 1,
                    occupant = participant.copy(isMicOn = false, isMutedByMod = false),
                    networkUserId = networkId
                )
            }
        }

        // NOTE: No room/stats re-read + re-write here. That was a major quota loop.
        try {
            val db = getDatabase(context) ?: return
            val ref = db.reference.child(RTDB_PRESENCE).child(roomId).child(sanitizeKey(networkId))
            ref.setValue(
                mapOf(
                    "googleUid" to networkId,
                    "joinedAt" to System.currentTimeMillis()
                )
            ).await()
            ref.onDisconnect().removeValue()
        } catch (_: Exception) {
        }
    }

    suspend fun leaveRoomPresence(
        context: Context,
        roomId: String,
        networkId: String,
        seatedNumber: Int?
    ) {
        val fs = getFirestore(context)
        val roomRef = fs?.collection(COL_ROOMS)?.document(roomId)
        if (roomRef != null) {
            // Free our seat first (so emptiness check is accurate), but keep our audience doc
            // until after the offline mark — room rules require audience presence for that update.
            if (seatedNumber != null && seatedNumber > 0) {
                lastSeatWriteByKey.remove("$roomId#$seatedNumber")
                logWrite("leaveRoomPresence.seat", "$COL_ROOMS/$roomId/$SUB_SEATS/$seatedNumber")
                runCatching {
                    roomRef.collection(SUB_SEATS).document(seatedNumber.toString()).update(
                        mapOf(
                            "occupantUid" to null,
                            "isMicOn" to false,
                            "isMutedByMod" to false,
                            "activeEmojiUrl" to null,
                            "activeEmojiType" to null,
                            "activeEmojiAt" to 0L
                        )
                    ).await()
                }
            }

            // Mark room offline when nobody else is left (last occupant leaving).
            runCatching {
                val audienceDocs = roomRef.collection(SUB_AUDIENCE).get().await().documents
                val othersInAudience = audienceDocs.any { it.id != networkId }
                val seatsSnap = roomRef.collection(SUB_SEATS).get().await()
                val hasSeatedOccupant = seatsSnap.documents.any { doc ->
                    val occ = doc.getString("occupantUid").orEmpty()
                    occ.isNotBlank() && occ != networkId
                }
                if (!othersInAudience && !hasSeatedOccupant) {
                    logWrite("leaveRoomPresence.markOffline", "$COL_ROOMS/$roomId")
                    // Only isLive + liveAudienceCount (matches audience-member room rule).
                    roomRef.update(
                        mapOf(
                            "isLive" to false,
                            "liveAudienceCount" to 0
                        )
                    ).await()
                    lastRoomLiveStateByRoom[roomId] = false to 0
                    lastRoomPayloadHashByRoom.remove(roomId)
                }
            }

            // Now remove our own audience presence.
            logWrite("leaveRoomPresence.audience", "$COL_ROOMS/$roomId/$SUB_AUDIENCE/$networkId")
            runCatching { roomRef.collection(SUB_AUDIENCE).document(networkId).delete().await() }
        }
        try {
            val db = getDatabase(context) ?: return
            val ref = db.reference.child(RTDB_PRESENCE).child(roomId).child(sanitizeKey(networkId))
            ref.removeValue().await()
        } catch (_: Exception) {
        }
    }

    /**
     * Atomic Firestore transaction to sit or move to [seatNumber].
     * Prevents two users from claiming the same seat simultaneously ("Seat bhar gayi").
     */
    suspend fun sitOnSeatTransaction(
        context: Context,
        roomId: String,
        seatNumber: Int,
        occupant: RoomParticipant,
        networkUserId: String,
        isOwnerOrAdmin: Boolean,
        previousSeatNumber: Int?
    ): SeatTransactionOutcome {
        val fs = getFirestore(context) ?: return SeatTransactionOutcome.Success
        val roomRef = fs.collection(COL_ROOMS).document(roomId)
        val targetSeatRef = roomRef.collection(SUB_SEATS).document(seatNumber.toString())
        val prevSeatRef = previousSeatNumber?.takeIf { it > 0 && it != seatNumber }
            ?.let { roomRef.collection(SUB_SEATS).document(it.toString()) }

        return try {
            logWrite("sitOnSeatTransaction", "$COL_ROOMS/$roomId/$SUB_SEATS/$seatNumber")
            fs.runTransaction { tx ->
                val targetSnap = tx.get(targetSeatRef)
                val existingOccupant = targetSnap.getString("occupantUid")
                if (!existingOccupant.isNullOrBlank() && existingOccupant != networkUserId) {
                    throw IllegalStateException("SEAT_FULL")
                }
                val isLocked = targetSnap.getBoolean("isLocked") ?: false
                if (isLocked && !isOwnerOrAdmin) {
                    throw IllegalStateException("SEAT_LOCKED")
                }

                if (prevSeatRef != null) {
                    val prevSnap = tx.get(prevSeatRef)
                    if (prevSnap.exists() && prevSnap.getString("occupantUid") == networkUserId) {
                        tx.update(
                            prevSeatRef,
                            mapOf(
                                "occupantUid" to null,
                                "isMicOn" to false,
                                "isMutedByMod" to false,
                                "activeEmojiUrl" to null,
                                "activeEmojiType" to null,
                                "activeEmojiAt" to 0L
                            )
                        )
                    }
                }

                tx.set(
                    targetSeatRef,
                    mapOf(
                        "seatNumber" to seatNumber,
                        "occupantUid" to networkUserId,
                        "occupantNumericUid" to occupant.uid,
                        "occupantName" to occupant.name,
                        "occupantUsername" to occupant.username,
                        "occupantPhoto" to occupant.avatarUrl,
                        "occupantAvatarIndex" to occupant.avatarIndex,
                        "occupantFrameId" to occupant.frameId.orEmpty(),
                        "occupantBubbleId" to occupant.bubbleId.orEmpty(),
                        "occupantRole" to occupant.role.name,
                        "isMicOn" to occupant.isMicOn,
                        "isMutedByMod" to occupant.isMutedByMod,
                        "activeEmojiUrl" to occupant.activeEmojiUrl,
                        "activeEmojiType" to occupant.activeEmojiType,
                        "activeEmojiAt" to occupant.activeEmojiAt,
                        "isLocked" to false,
                        "lastSeenAt" to System.currentTimeMillis(),
                        "updatedAt" to System.currentTimeMillis()
                    ),
                    SetOptions.merge()
                )
            }.await()
            QuotaGuard.recordSuccess()
            SeatTransactionOutcome.Success
        } catch (e: Exception) {
            when {
                e.message == "SEAT_FULL" -> SeatTransactionOutcome.SeatFull
                e.message == "SEAT_LOCKED" -> SeatTransactionOutcome.SeatLocked
                e is FirebaseFirestoreException && e.code == FirebaseFirestoreException.Code.PERMISSION_DENIED ->
                    SeatTransactionOutcome.Failed("Permission denied")
                e is FirebaseFirestoreException ->
                    SeatTransactionOutcome.Failed("${e.code.name}: ${e.message ?: "Could not take seat"}")
                else -> SeatTransactionOutcome.Failed(e.message ?: "Could not take seat")
            }
        }
    }

    suspend fun writeSeatOccupant(
        context: Context,
        roomId: String,
        seatNumber: Int,
        occupant: RoomParticipant,
        networkUserId: String
    ) {
        val fs = getFirestore(context) ?: return
        val seatKey = "$roomId#$seatNumber"
        val payloadHash = listOf(
            networkUserId, occupant.uid, occupant.name, occupant.username,
            occupant.avatarUrl, occupant.avatarIndex, occupant.frameId.orEmpty(),
            occupant.bubbleId.orEmpty(), occupant.role.name, occupant.isMicOn,
            occupant.isMutedByMod, occupant.level
        ).hashCode()
        if (lastSeatWriteByKey[seatKey] == payloadHash) return
        val seatRef = fs.collection(COL_ROOMS).document(roomId)
            .collection(SUB_SEATS).document(seatNumber.toString())
        try {
            logWrite("writeSeatOccupant", "$COL_ROOMS/$roomId/$SUB_SEATS/$seatNumber")
            seatRef.set(
                mapOf(
                    "seatNumber" to seatNumber,
                    "occupantUid" to networkUserId,
                    "occupantNumericUid" to occupant.uid,
                    "occupantName" to occupant.name,
                    "occupantUsername" to occupant.username,
                    "occupantPhoto" to occupant.avatarUrl,
                    "occupantAvatarIndex" to occupant.avatarIndex,
                    "occupantFrameId" to occupant.frameId.orEmpty(),
                    "occupantBubbleId" to occupant.bubbleId.orEmpty(),
                    "occupantRole" to occupant.role.name,
                    "occupantLevel" to occupant.level,
                    "isMicOn" to occupant.isMicOn,
                    "isMutedByMod" to occupant.isMutedByMod,
                    "activeEmojiUrl" to occupant.activeEmojiUrl,
                    "activeEmojiType" to occupant.activeEmojiType,
                    "activeEmojiAt" to occupant.activeEmojiAt,
                    "lastSeenAt" to System.currentTimeMillis(),
                    "updatedAt" to System.currentTimeMillis()
                ),
                SetOptions.merge()
            ).await()
            lastSeatWriteByKey[seatKey] = payloadHash
        } catch (_: Exception) {
        }
    }

    suspend fun clearSeatOccupant(
        context: Context,
        roomId: String,
        seatNumber: Int
    ) {
        val fs = getFirestore(context) ?: return
        lastSeatWriteByKey.remove("$roomId#$seatNumber")
        logWrite("clearSeatOccupant", "$COL_ROOMS/$roomId/$SUB_SEATS/$seatNumber")
        try {
            fs.collection(COL_ROOMS).document(roomId)
                .collection(SUB_SEATS).document(seatNumber.toString())
                .set(
                    mapOf(
                        "seatNumber" to seatNumber,
                        "occupantUid" to null,
                        "isMicOn" to false,
                        "isMutedByMod" to false,
                        "activeEmojiUrl" to null,
                        "activeEmojiType" to null,
                        "activeEmojiAt" to 0L
                    ),
                    SetOptions.merge()
                ).await()
        } catch (_: Exception) {
        }
    }

    /** Heartbeat: keeps this user's audience/seat docs fresh while the app is alive. */
    suspend fun touchRoomPresence(
        context: Context,
        roomId: String,
        networkId: String,
        seatedNumber: Int?
    ) {
        val fs = getFirestore(context) ?: return
        val now = System.currentTimeMillis()
        val roomRef = fs.collection(COL_ROOMS).document(roomId)
        logWrite("touchRoomPresence", "$COL_ROOMS/$roomId/$SUB_AUDIENCE/$networkId")
        runCatching {
            roomRef.collection(SUB_AUDIENCE).document(networkId)
                .update(mapOf("lastSeenAt" to now)).await()
        }
        if (seatedNumber != null && seatedNumber > 0) {
            runCatching {
                roomRef.collection(SUB_SEATS).document(seatedNumber.toString())
                    .update(mapOf("lastSeenAt" to now)).await()
            }
        }
    }

    /** Broadcasts one room-entry event so every participant can play the new user's entry once. */
    suspend fun pushEntryEvent(context: Context, event: RoomEntryEvent) {
        val fs = getFirestore(context) ?: return
        val authUid = currentAuthUid()
        if (authUid.isBlank() || event.roomId.isBlank()) return
        try {
            logWrite("pushEntryEvent", "$COL_ROOMS/${event.roomId}/$SUB_ENTRY_EVENTS/${sanitizeKey(event.id)}")
            fs.collection(COL_ROOMS).document(event.roomId)
                .collection(SUB_ENTRY_EVENTS).document(sanitizeKey(event.id))
                .set(
                    mapOf(
                        "id" to event.id,
                        "senderGoogleUid" to authUid,
                        "userId" to event.userId,
                        "userName" to event.userName,
                        "username" to event.username,
                        "numericUid" to event.numericUid,
                        "avatarUrl" to event.avatarUrl,
                        "avatarIndex" to event.avatarIndex,
                        "frameId" to event.frameId.orEmpty(),
                        "giftPattiUrl" to event.giftPattiUrl.orEmpty(),
                        "entryUrl" to event.entryUrl.orEmpty(),
                        "entryMediaType" to event.entryMediaType.orEmpty(),
                        "level" to event.level,
                        "createdAt" to (event.createdAt.takeIf { it > 0L } ?: System.currentTimeMillis())
                    )
                ).await()
            android.util.Log.d(
                "AuraEntryEvent",
                "Pushed entry event: room=${event.roomId}, uid=${event.numericUid}, " +
                    "name=${event.userName}, entryUrl=${event.entryUrl}, type=${event.entryMediaType}, time=${event.createdAt}"
            )
        } catch (e: Exception) {
            android.util.Log.e("AuraEntryEvent", "Failed to push entry event", e)
        }
    }

    suspend fun deleteEntryEvent(context: Context, roomId: String, eventId: String) {
        val fs = getFirestore(context) ?: return
        if (roomId.isBlank() || eventId.isBlank()) return
        try {
            fs.collection(COL_ROOMS).document(roomId)
                .collection(SUB_ENTRY_EVENTS).document(sanitizeKey(eventId))
                .delete().await()
        } catch (_: Exception) {
        }
    }

    /** Plays an animated emoji on the occupant's profile; every phone in the room sees it once. */
    suspend fun writeSeatEmoji(
        context: Context,
        roomId: String,
        seatNumber: Int,
        emojiUrl: String,
        emojiType: String,
        playedAt: Long
    ) {
        val fs = getFirestore(context) ?: return
        logWrite("writeSeatEmoji", "$COL_ROOMS/$roomId/$SUB_SEATS/$seatNumber")
        runCatching {
            fs.collection(COL_ROOMS).document(roomId)
                .collection(SUB_SEATS).document(seatNumber.toString())
                .update(
                    mapOf(
                        "activeEmojiUrl" to emojiUrl,
                        "activeEmojiType" to emojiType,
                        "activeEmojiAt" to playedAt
                    )
                ).await()
        }
    }

    suspend fun updateSeatLock(
        context: Context,
        roomId: String,
        seatNumber: Int,
        locked: Boolean
    ) {
        val fs = getFirestore(context) ?: return
        try {
            logWrite("updateSeatLock", "$COL_ROOMS/$roomId/$SUB_SEATS/$seatNumber")
            fs.collection(COL_ROOMS).document(roomId)
                .collection(SUB_SEATS).document(seatNumber.toString())
                .set(
                    mapOf(
                        "seatNumber" to seatNumber,
                        "isLocked" to locked
                    ),
                    SetOptions.merge()
                ).await()
        } catch (_: Exception) {
        }
    }

    suspend fun updateAllSeatLocks(
        context: Context,
        roomId: String,
        seatNumbers: List<Int>,
        locked: Boolean
    ) {
        val fs = getFirestore(context) ?: return
        val seatsCol = fs.collection(COL_ROOMS).document(roomId).collection(SUB_SEATS)
        try {
            logWrite("updateAllSeatLocks", "$COL_ROOMS/$roomId/$SUB_SEATS (${seatNumbers.size})")
            val batch = fs.batch()
            seatNumbers.forEach { num ->
                batch.set(
                    seatsCol.document(num.toString()),
                    mapOf("seatNumber" to num, "isLocked" to locked),
                    SetOptions.merge()
                )
            }
            batch.commit().await()
        } catch (_: Exception) {
        }
    }

    suspend fun muteAllSeatsRemote(
        context: Context,
        roomId: String,
        seatNumbersToMute: List<Int>
    ) {
        val fs = getFirestore(context) ?: return
        val seatsCol = fs.collection(COL_ROOMS).document(roomId).collection(SUB_SEATS)
        try {
            logWrite("muteAllSeatsRemote", "$COL_ROOMS/$roomId/$SUB_SEATS (${seatNumbersToMute.size})")
            val batch = fs.batch()
            seatNumbersToMute.forEach { num ->
                batch.update(
                    seatsCol.document(num.toString()),
                    mapOf(
                        "isMicOn" to false,
                        "isMutedByMod" to true,
                        "updatedAt" to System.currentTimeMillis()
                    )
                )
            }
            batch.commit().await()
        } catch (_: Exception) {
        }
    }

    suspend fun pushRoomChatMessage(
        context: Context,
        roomId: String,
        senderNetworkId: String,
        senderNumericUid: String,
        senderPhotoUrl: String,
        message: RoomChatMessage
    ) {
        val fs = getFirestore(context) ?: return
        val key = sanitizeKey(message.id)
        try {
            logWrite("pushRoomChatMessage", "$COL_ROOMS/$roomId/$SUB_CHAT/$key")
            fs.collection(COL_ROOMS).document(roomId)
                .collection(SUB_CHAT).document(key)
                .set(
                    mapOf(
                        "id" to message.id,
                        "senderGoogleUid" to senderNetworkId,
                        "senderUid" to senderNumericUid,
                        "senderName" to message.senderName,
                        "senderPhoto" to senderPhotoUrl,
                        "text" to message.text,
                        "isSystem" to message.isSystem,
                        "giftIconUrl" to message.giftIconUrl.orEmpty(),
                        "giftFallbackEmoji" to message.giftFallbackEmoji.orEmpty(),
                        "giftPrefixText" to message.giftPrefixText.orEmpty(),
                        "giftSuffixText" to message.giftSuffixText.orEmpty(),
                        "bubbleId" to message.bubbleId.orEmpty(),
                        "senderLevel" to message.senderLevel,
                        "timestamp" to System.currentTimeMillis()
                    )
                ).await()
        } catch (_: Exception) {
        }
    }

    /** Persists one gift announcement so every participant (seated + audience) plays the patti exactly once. */
    suspend fun pushGiftBanner(
        context: Context,
        banner: RoomGiftBannerEvent
    ) {
        val fs = getFirestore(context) ?: return
        val authUid = currentAuthUid()
        if (authUid.isBlank()) return
        try {
            logWrite("pushGiftBanner", "$COL_ROOMS/${banner.roomId}/$SUB_GIFT_BANNERS/${sanitizeKey(banner.id)}")
            fs.collection(COL_ROOMS).document(banner.roomId)
                .collection(SUB_GIFT_BANNERS).document(sanitizeKey(banner.id))
                .set(
                    mapOf(
                        "id" to banner.id,
                        "senderGoogleUid" to authUid,
                        "senderName" to banner.senderName,
                        "senderUsername" to banner.senderUsername,
                        "senderPhoto" to banner.senderPhotoUrl,
                        "senderAvatarIndex" to banner.senderAvatarIndex,
                        "senderFrameId" to banner.senderFrameId.orEmpty(),
                        "senderVipLevel" to banner.senderVipLevel,
                        "senderWealthLevel" to banner.senderWealthLevel,
                        "giftName" to banner.giftName,
                        "giftEmoji" to banner.giftEmoji,
                        "giftIconUrl" to banner.giftIconUrl.orEmpty(),
                        "recipientName" to banner.recipientName,
                        "count" to banner.count,
                        "giftPattiUrl" to banner.giftPattiUrl.orEmpty(),
                        "createdAt" to System.currentTimeMillis(),
                        "updatedAt" to System.currentTimeMillis()
                    ),
                    SetOptions.merge()
                ).await()
        } catch (_: Exception) {
        }
    }

    suspend fun clearRoomChatRemote(context: Context, roomId: String) {
        val fs = getFirestore(context) ?: return
        val roomRef = fs.collection(COL_ROOMS).document(roomId)
        try {
            val chatDocs = roomRef.collection(SUB_CHAT).get().await()
            logWrite("clearRoomChatRemote", "$COL_ROOMS/$roomId/$SUB_CHAT (${chatDocs.size()})")
            val batch = fs.batch()
            chatDocs.documents.forEach { batch.delete(it.reference) }
            batch.commit().await()
            logWrite("clearRoomChatRemote.ts", "$COL_ROOMS/$roomId")
            runCatching { roomRef.update(mapOf("chatClearedAt" to System.currentTimeMillis())).await() }
        } catch (_: Exception) {
        }
    }

    suspend fun kickUserRemote(
        context: Context,
        roomId: String,
        targetNetworkId: String,
        seatNumber: Int?
    ) {
        val fs = getFirestore(context) ?: return
        val roomRef = fs.collection(COL_ROOMS).document(roomId)
        try {
            logWrite("kickUserRemote", "$COL_ROOMS/$roomId/$SUB_KICKS/${sanitizeKey(targetNetworkId)}")
            roomRef.collection(SUB_KICKS).document(sanitizeKey(targetNetworkId))
                .set(mapOf("kickedAt" to System.currentTimeMillis())).await()
            runCatching { roomRef.collection(SUB_AUDIENCE).document(targetNetworkId).delete().await() }
            if (seatNumber != null && seatNumber > 0) {
                runCatching {
                    roomRef.collection(SUB_SEATS).document(seatNumber.toString())
                        .update(
                            mapOf(
                                "occupantUid" to null,
                                "isMicOn" to false,
                                "isMutedByMod" to false,
                                "activeEmojiUrl" to null,
                                "activeEmojiType" to null,
                                "activeEmojiAt" to 0L
                            )
                        )
                        .await()
                }
            }
        } catch (_: Exception) {
        }
    }

    fun observeLiveRoomSession(
        context: Context,
        roomId: String,
        localNetworkId: String,
        onChanged: (LiveRoomRealtimeSnapshot) -> Unit
    ): LiveRoomObserverHandle? {
        val fs = getFirestore(context) ?: return null
        val roomRef = fs.collection(COL_ROOMS).document(roomId)
        val authUid = currentAuthUid()

        var isLive = true
        var seatCount = 8
        var chatClearedAt = 0L
        var adminIds = emptySet<String>()
        var presenceList = emptyList<RoomPresenceParticipant>()
        var seatOccupants = emptyMap<Int, RoomParticipant>()
        var seatLocks = emptyMap<Int, Boolean>()
        var messages = emptyList<RoomChatMessage>()
        var blockedUsers = emptyList<RoomParticipant>()
        var kickedTimestamps = emptyMap<String, Long>()
        var giftBanners = emptyList<RoomGiftBannerEvent>()
        var entryEvents = emptyList<RoomEntryEvent>()
        var savedMembers = emptyList<RoomParticipant>()

        fun emit() {
            // Audience & seat documents in Firestore are the single source of truth.
            // A 2-minute heartbeat grace keeps brief network blips / backgrounding from
            // ejecting anyone, while truly dead clients eventually disappear.
            val now = System.currentTimeMillis()
            fun isFresh(lastSeen: Long): Boolean = lastSeen <= 0L || now - lastSeen < PRESENCE_STALE_MS
            val freshPresence = presenceList.filter {
                it.participant.userId == localNetworkId || isFresh(it.lastSeenAt)
            }
            val freshSeats = seatOccupants.filterValues {
                it.userId == localNetworkId || isFresh(it.lastSeenAt)
            }
            onChanged(
                LiveRoomRealtimeSnapshot(
                    roomId = roomId,
                    isLive = isLive,
                    seatCount = seatCount,
                    presence = freshPresence,
                    seatOccupants = freshSeats,
                    seatLocks = seatLocks,
                    messages = messages,
                    adminIds = adminIds,
                    blockedUsers = blockedUsers,
                    kickedTimestamps = kickedTimestamps,
                    chatClearedAt = chatClearedAt,
                    giftBanners = giftBanners,
                    entryEvents = entryEvents,
                    savedMembers = savedMembers
                )
            )
        }

        // No periodic timer re-emit: it re-ran the whole room snapshot every 30s
        // even when nothing changed. Listeners themselves drive emit().
        var emitActive = true
        val emitHandler = Handler(Looper.getMainLooper())
        val emitRunnable = Runnable { }

        val regs = mutableListOf<ListenerRegistration>()
        val observerScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            logListener("ATTACH", "observeLiveRoomSession", "$COL_ROOMS/$roomId (+seats)")
            regs += roomRef.addSnapshotListener { snap, _ ->
                if (snap != null && snap.exists()) {
                    isLive = snap.getBoolean("isLive") ?: true
                    seatCount = (snap.getLong("seatCount") ?: 8L).toInt().coerceIn(8, 20)
                    chatClearedAt = snap.getLong("chatClearedAt") ?: 0L
                    @Suppress("UNCHECKED_CAST")
                    adminIds = (snap.get("adminIds") as? List<String>).orEmpty().toSet()
                    emit()
                }
            }

            regs += roomRef.collection(SUB_AUDIENCE).limit(50).addSnapshotListener { snap, _ ->
                if (snap != null) {
                    presenceList = snap.documents.mapNotNull { d ->
                        val rawUid = d.getString("googleUid") ?: d.getString("userId") ?: d.id
                        val roleStr = d.getString("role").orEmpty()
                        val role = RoomRole.entries.firstOrNull { it.name == roleStr } ?: RoomRole.MEMBER
                        val displayName = d.getString("name").orEmpty().ifBlank { "User" }
                        val p = RoomParticipant(
                            userId = rawUid,
                            name = displayName,
                            username = d.getString("username").orEmpty()
                                .ifBlank { deriveUsername("", displayName, d.getString("uid").orEmpty()) },
                            uid = d.getString("uid").orEmpty(),
                            avatarIndex = (d.getLong("avatarIndex") ?: 0L).toInt(),
                            avatarUrl = d.getString("avatarUrl").orEmpty(),
                            frameId = d.getString("frameId")?.ifBlank { null },
                            bubbleId = d.getString("bubbleId")?.ifBlank { null },
                            role = role,
                            isMicOn = false,
                            level = (d.getLong("level") ?: 0L).toInt().coerceIn(0, WealthLevelCatalog.MAX_LEVEL)
                        )
                        RoomPresenceParticipant(
                            participant = p,
                            entryEffectId = d.getString("entryEffectId")?.ifBlank { null },
                            entryPattiUrl = d.getString("entryPattiUrl").orEmpty(),
                            vipLevel = (d.getLong("vipLevel") ?: 0L).toInt(),
                            joinedAt = d.getLong("joinedAt") ?: 0L,
                            lastSeenAt = d.getLong("lastSeenAt") ?: 0L
                        )
                    }
                    emit()
                }
            }

            // Permanent room members: keeps accepted member IDs visible in Members for all users.
            regs += roomRef.collection(SUB_MEMBERS).addSnapshotListener { snap, _ ->
                if (snap != null) {
                    savedMembers = snap.documents.mapNotNull { d ->
                        val rawId = d.getString("userId").orEmpty().ifBlank { d.id }
                        if (rawId.isBlank()) return@mapNotNull null
                        val displayName = d.getString("name").orEmpty().ifBlank { "User" }
                        val roleStr = d.getString("role").orEmpty()
                        val mappedId = when {
                            rawId == localNetworkId || rawId == authUid -> RoomController.LOCAL_USER_ID
                            else -> rawId
                        }
                        RoomParticipant(
                            userId = mappedId,
                            name = displayName,
                            username = d.getString("username").orEmpty()
                                .ifBlank { deriveUsername("", displayName, d.getString("uid").orEmpty()) },
                            uid = d.getString("uid").orEmpty(),
                            avatarIndex = (d.getLong("avatarIndex") ?: 0L).toInt(),
                            avatarUrl = d.getString("avatarUrl").orEmpty(),
                            frameId = d.getString("frameId")?.ifBlank { null },
                            role = RoomRole.entries.firstOrNull { it.name == roleStr } ?: RoomRole.MEMBER,
                            isMicOn = false
                        )
                    }
                    emit()
                }
            }

            regs += roomRef.collection(SUB_SEATS).addSnapshotListener { snap, _ ->
                if (snap != null) {
                    val occMap = mutableMapOf<Int, RoomParticipant>()
                    val lockMap = mutableMapOf<Int, Boolean>()
                    for (d in snap.documents) {
                        val seatNum = (d.getLong("seatNumber")?.toInt()) ?: d.id.toIntOrNull() ?: continue
                        if (d.getBoolean("isLocked") == true) {
                            lockMap[seatNum] = true
                        }
                        val occUid = d.getString("occupantUid")
                        if (!occUid.isNullOrBlank()) {
                            val roleStr = d.getString("occupantRole").orEmpty()
                            val role = RoomRole.entries.firstOrNull { it.name == roleStr } ?: RoomRole.MEMBER
                            val occName = d.getString("occupantName").orEmpty().ifBlank { "User" }
                            val occNumericUid = d.getString("occupantNumericUid").orEmpty()
                            occMap[seatNum] = RoomParticipant(
                                userId = occUid,
                                name = occName,
                                username = d.getString("occupantUsername").orEmpty()
                                    .ifBlank { deriveUsername("", occName, occNumericUid) },
                                uid = occNumericUid,
                                avatarIndex = (d.getLong("occupantAvatarIndex") ?: 0L).toInt(),
                                avatarUrl = d.getString("occupantPhoto").orEmpty(),
                                frameId = d.getString("occupantFrameId")?.ifBlank { null },
                                bubbleId = d.getString("occupantBubbleId")?.ifBlank { null },
                                role = role,
                                isMicOn = d.getBoolean("isMicOn") ?: false,
                                isMutedByMod = d.getBoolean("isMutedByMod") ?: false,
                                activeEmojiUrl = d.getString("activeEmojiUrl")?.ifBlank { null },
                                activeEmojiType = d.getString("activeEmojiType")?.ifBlank { null },
                                activeEmojiAt = d.getLong("activeEmojiAt") ?: 0L,
                                lastSeenAt = d.getLong("lastSeenAt") ?: 0L,
                                level = (d.getLong("occupantLevel") ?: 0L).toInt().coerceIn(0, WealthLevelCatalog.MAX_LEVEL)
                            )
                        }
                    }
                    seatOccupants = occMap
                    seatLocks = lockMap
                    emit()
                }
            }

            // Entry effects fallback: persisted per-room entry events so other participants
            // never miss an entry even if the realtime signaling publish was skipped/delayed.
            regs += roomRef.collection(SUB_ENTRY_EVENTS)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(20)
                .addSnapshotListener { snap, _ ->
                    if (snap != null) {
                        entryEvents = snap.documents.mapNotNull { d ->
                            val id = d.getString("id")?.ifBlank { d.id } ?: d.id
                            RoomEntryEvent(
                                id = id,
                                roomId = roomId,
                                userId = d.getString("userId").orEmpty(),
                                userName = d.getString("userName").orEmpty().ifBlank { "User" },
                                username = d.getString("username").orEmpty(),
                                numericUid = d.getString("numericUid").orEmpty(),
                                avatarUrl = d.getString("avatarUrl").orEmpty(),
                                avatarIndex = (d.getLong("avatarIndex") ?: 0L).toInt(),
                                frameId = d.getString("frameId")?.ifBlank { null },
                                giftPattiUrl = d.getString("giftPattiUrl")?.ifBlank { null },
                                entryUrl = d.getString("entryUrl")?.ifBlank { null },
                                entryMediaType = d.getString("entryMediaType")?.ifBlank { null },
                                level = (d.getLong("level") ?: 1L).toInt(),
                                createdAt = d.getLong("createdAt") ?: 0L
                            )
                        }.sortedBy { it.createdAt }
                        emit()
                    }
                }

            // Room chat is strictly live/ephemeral via Agora Signaling; do not attach a Firestore chat listener.

            // Blocked/kicks: one-shot read at join (not live listeners). Kick still
            // forces the victim out locally via their own chat/system notice.
            observerScope.launch {
                runCatching {
                    val blockedDocs = roomRef.collection(SUB_BLOCKED).get().await().documents
                    if (!isActive) return@runCatching
                    blockedUsers = blockedDocs.map { b ->
                        RoomParticipant(
                            userId = b.getString("userId") ?: b.id,
                            name = b.getString("name").orEmpty().ifBlank { "User" },
                            uid = b.getString("uid").orEmpty(),
                            avatarIndex = (b.getLong("avatarIndex") ?: 0L).toInt(),
                            avatarUrl = b.getString("avatarUrl").orEmpty(),
                            role = RoomRole.MEMBER
                        )
                    }
                    val kickDocs = roomRef.collection(SUB_KICKS).get().await().documents
                    if (!isActive) return@runCatching
                    kickedTimestamps = kickDocs.associate { d ->
                        d.id to (d.getLong("kickedAt") ?: 0L)
                    }
                    if (isActive) emit()
                }
            }

            // Gift banners and entry events are delivered through Agora Signaling, not Firestore.

            return LiveRoomObserverHandle(roomId, regs, null, emitHandler, emitRunnable, observerScope)
        } catch (_: Exception) {
            observerScope.cancel()
            emitHandler.removeCallbacks(emitRunnable)
            regs.forEach { runCatching { it.remove() } }
            return null
        }
    }

    fun removeLiveRoomObserver(context: Context, handle: LiveRoomObserverHandle?) {
        if (handle == null) return
        logListener("REMOVE", "removeLiveRoomObserver", "$COL_ROOMS/${handle.roomId} (${handle.registrations.size} regs)")
        handle.observerScope?.cancel()
        handle.emitHandler?.removeCallbacks(handle.emitRunnable)
        handle.registrations.forEach { runCatching { it.remove() } }
        val rtdbListener = handle.rtdbPresenceListener ?: return
        val db = getDatabase(context) ?: return
        runCatching {
            db.reference.child(RTDB_PRESENCE).child(handle.roomId).removeEventListener(rtdbListener)
        }
    }

    private suspend fun incrementPeriodDoc(
        fs: FirebaseFirestore,
        docRef: com.google.firebase.firestore.DocumentReference,
        baseFields: Map<String, Any>,
        totalField: String,
        todayField: String,
        weekField: String,
        monthField: String,
        dayKeyField: String,
        weekKeyField: String,
        monthKeyField: String,
        delta: Long
    ) {
        if (delta <= 0L) return
        val dayKey = currentDayKey()
        val weekKey = currentWeekKey()
        val monthKey = currentMonthKey()
        runCatching {
            logWrite("incrementPeriodDoc", docRef.path)
            fs.runTransaction { tx ->
                val snap = tx.get(docRef)
                val data = (snap.data ?: emptyMap()).toMutableMap()
                data.putAll(baseFields)
                fun readL(k: String): Long = (data[k] as? Number)?.toLong() ?: 0L

                val oldTotal = readL(totalField)
                val oldToday = if (data[dayKeyField] == dayKey) readL(todayField) else 0L
                val oldWeek = if (data[weekKeyField] == weekKey) readL(weekField) else 0L
                val oldMonth = if (data[monthKeyField] == monthKey) readL(monthField) else 0L

                data[totalField] = oldTotal + delta
                data[todayField] = oldToday + delta
                data[weekField] = oldWeek + delta
                data[monthField] = oldMonth + delta
                data[dayKeyField] = dayKey
                data[weekKeyField] = weekKey
                data[monthKeyField] = monthKey
                tx.set(docRef, data)
            }.await()
        }
    }

    suspend fun recordGiftRankingStats(
        context: Context,
        roomId: String?,
        senderUid: String,
        senderName: String,
        senderAvatarUrl: String,
        senderFrameId: String?,
        senderLevel: Int,
        senderWealthXp: Long,
        senderCountry: String,
        recipientNetworkIds: List<String>,
        totalDiamonds: Long,
        perRecipientDiamonds: Long
    ) {
        if (totalDiamonds <= 0L) return
        val fs = getFirestore(context) ?: return
        val authUid = currentAuthUid()
        if (authUid.isBlank()) return

        val senderRef = fs.collection(COL_RANK_STATS).document(authUid)
        val senderMeta = mapOf<String, Any>(
            "userId" to authUid,
            "uid" to senderUid,
            "name" to senderName.trim().ifBlank { "Ora User" },
            "photo" to senderAvatarUrl.trim(),
            "equippedFrameId" to senderFrameId.orEmpty(),
            "level" to senderLevel.coerceIn(0, WealthLevelCatalog.MAX_LEVEL),
            "wealthXp" to senderWealthXp,
            "country" to senderCountry
        )
        incrementPeriodDoc(
            fs = fs,
            docRef = senderRef,
            baseFields = senderMeta,
            totalField = "giftTotal",
            todayField = "giftToday",
            weekField = "giftWeek",
            monthField = "giftMonth",
            dayKeyField = "giftDayKey",
            weekKeyField = "giftWeekKey",
            monthKeyField = "giftMonthKey",
            delta = totalDiamonds
        )
        incrementPeriodDoc(
            fs = fs,
            docRef = senderRef,
            baseFields = senderMeta,
            totalField = "wealthTotal",
            todayField = "wealthToday",
            weekField = "wealthWeek",
            monthField = "wealthMonth",
            dayKeyField = "wealthDayKey",
            weekKeyField = "wealthWeekKey",
            monthKeyField = "wealthMonthKey",
            delta = totalDiamonds
        )

        if (!roomId.isNullOrBlank()) {
            incrementPeriodDoc(
                fs = fs,
                docRef = fs.collection(COL_ROOM_STATS).document(roomId),
                baseFields = mapOf("roomId" to roomId, "country" to senderCountry),
                totalField = "giftScoreTotal",
                todayField = "giftScoreToday",
                weekField = "giftScoreWeek",
                monthField = "giftScoreMonth",
                dayKeyField = "giftDayKey",
                weekKeyField = "giftWeekKey",
                monthKeyField = "giftMonthKey",
                delta = totalDiamonds
            )
        }

        if (perRecipientDiamonds > 0L) {
            recipientNetworkIds.distinct().forEach { rawId ->
                val targetId = if (rawId == RoomController.LOCAL_USER_ID) authUid else sanitizeKey(rawId)
                if (targetId.isNotBlank()) {
                    incrementPeriodDoc(
                        fs = fs,
                        docRef = fs.collection(COL_RANK_STATS).document(targetId),
                        baseFields = mapOf("userId" to targetId, "country" to senderCountry),
                        totalField = "hostTotal",
                        todayField = "hostToday",
                        weekField = "hostWeek",
                        monthField = "hostMonth",
                        dayKeyField = "hostDayKey",
                        weekKeyField = "hostWeekKey",
                        monthKeyField = "hostMonthKey",
                        delta = perRecipientDiamonds
                    )
                }
            }
        }
    }

    suspend fun syncFamilyStats(
        context: Context,
        familyName: String,
        leaderProfile: UserProfile,
        memberCount: Int,
        pointsTotal: Long,
        pointsDelta: Long = 0L
    ) {
        val fs = getFirestore(context) ?: return
        val cleanName = familyName.trim()
        if (cleanName.isBlank()) return
        val key = sanitizeKey(cleanName.lowercase())
        val famRef = fs.collection(COL_FAMILIES).document(key)
        val meta = mapOf<String, Any>(
            "id" to key,
            "name" to cleanName,
            "country" to leaderProfile.country.ifBlank { "India" },
            "leaderUid" to leaderProfile.uid,
            "leaderName" to leaderProfile.name.ifBlank { "Leader" },
            "leaderAvatarUrl" to leaderProfile.avatarUrl,
            "leaderFrameId" to leaderProfile.equippedFrameId.orEmpty(),
            "memberCount" to memberCount.coerceAtLeast(1)
        )
        if (pointsDelta > 0L) {
            incrementPeriodDoc(
                fs = fs,
                docRef = famRef,
                baseFields = meta,
                totalField = "pointsTotal",
                todayField = "pointsToday",
                weekField = "pointsWeek",
                monthField = "pointsMonth",
                dayKeyField = "pointsDayKey",
                weekKeyField = "pointsWeekKey",
                monthKeyField = "pointsMonthKey",
                delta = pointsDelta
            )
        } else {
            logWrite("syncFamilyStats", "$COL_FAMILIES/$key")
            runCatching { famRef.set(meta + ("pointsTotal" to pointsTotal), SetOptions.merge()).await() }
        }
    }

    fun observeLeaderboardData(
        context: Context,
        country: String,
        onChanged: (users: List<FirebaseUserRankRecord>, families: List<FirebaseFamilyRankRecord>) -> Unit
    ): LeaderboardObserverHandle? {
        val fs = getFirestore(context) ?: return null
        var latestUsers = emptyList<FirebaseUserRankRecord>()
        var latestFamilies = emptyList<FirebaseFamilyRankRecord>()

        val usersQuery = if (country.isNotBlank()) {
            fs.collection(COL_RANK_STATS).whereEqualTo("country", country).limit(100)
        } else {
            fs.collection(COL_RANK_STATS).limit(100)
        }
        val famQuery = if (country.isNotBlank()) {
            fs.collection(COL_FAMILIES).whereEqualTo("country", country).limit(50)
        } else {
            fs.collection(COL_FAMILIES).limit(50)
        }

        // One-shot load (no live listeners): ranking / discover / profile open par hi read hota hai.
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val dayKey = currentDayKey()
                val weekKey = currentWeekKey()
                val monthKey = currentMonthKey()
                val usersSnap = usersQuery.get().await()
                val famsSnap = famQuery.get().await()
                val users = usersSnap.documents.mapNotNull { d ->
                    val uid = d.getString("uid").orEmpty()
                    val name = d.getString("name").orEmpty()
                    if (uid.isBlank() && name.isBlank()) return@mapNotNull null
                    FirebaseUserRankRecord(
                        userId = d.getString("userId") ?: d.id,
                        uid = uid,
                        name = name.ifBlank { "Ora User" },
                        avatarUrl = d.getString("photo").orEmpty(),
                        country = d.getString("country").orEmpty(),
                        equippedFrameId = d.getString("equippedFrameId")?.ifBlank { null },
                        level = maxOf(
                            (d.getLong("level") ?: 0L).toInt().coerceIn(0, WealthLevelCatalog.MAX_LEVEL),
                            WealthLevelCatalog.levelForXp(d.getLong("wealthXp") ?: 0L)
                        ),
                        wealthXp = d.getLong("wealthXp") ?: 0L,
                        wealthToday = if (d.getString("wealthDayKey") == dayKey) (d.getLong("wealthToday") ?: 0L) else 0L,
                        wealthWeek = if (d.getString("wealthWeekKey") == weekKey) (d.getLong("wealthWeek") ?: 0L) else 0L,
                        wealthMonth = if (d.getString("wealthMonthKey") == monthKey) (d.getLong("wealthMonth") ?: 0L) else 0L,
                        giftToday = if (d.getString("giftDayKey") == dayKey) (d.getLong("giftToday") ?: 0L) else 0L,
                        giftWeek = if (d.getString("giftWeekKey") == weekKey) (d.getLong("giftWeek") ?: 0L) else 0L,
                        giftMonth = if (d.getString("giftMonthKey") == monthKey) (d.getLong("giftMonth") ?: 0L) else 0L,
                        giftTotal = d.getLong("giftTotal") ?: 0L,
                        hostToday = if (d.getString("hostDayKey") == dayKey) (d.getLong("hostToday") ?: 0L) else 0L,
                        hostWeek = if (d.getString("hostWeekKey") == weekKey) (d.getLong("hostWeek") ?: 0L) else 0L,
                        hostMonth = if (d.getString("hostMonthKey") == monthKey) (d.getLong("hostMonth") ?: 0L) else 0L,
                        hostTotal = d.getLong("hostTotal") ?: 0L,
                        followersCount = (d.getLong("followersCount") ?: 0L).toInt()
                    )
                }
                val families = famsSnap.documents.mapNotNull { d ->
                    val name = d.getString("name").orEmpty()
                    if (name.isBlank()) return@mapNotNull null
                    FirebaseFamilyRankRecord(
                        id = d.getString("id") ?: d.id,
                        name = name,
                        country = d.getString("country").orEmpty(),
                        leaderUid = d.getString("leaderUid").orEmpty(),
                        leaderName = d.getString("leaderName").orEmpty().ifBlank { "Leader" },
                        leaderAvatarUrl = d.getString("leaderAvatarUrl").orEmpty(),
                        leaderFrameId = d.getString("leaderFrameId")?.ifBlank { null },
                        memberCount = (d.getLong("memberCount") ?: 1L).toInt().coerceAtLeast(1),
                        pointsTotal = d.getLong("pointsTotal") ?: 0L,
                        pointsToday = if (d.getString("pointsDayKey") == dayKey) (d.getLong("pointsToday") ?: 0L) else 0L,
                        pointsWeek = if (d.getString("pointsWeekKey") == weekKey) (d.getLong("pointsWeek") ?: 0L) else 0L,
                        pointsMonth = if (d.getString("pointsMonthKey") == monthKey) (d.getLong("pointsMonth") ?: 0L) else 0L
                    )
                }
                onChanged(users, families)
            } catch (_: Exception) {
            }
        }
        return LeaderboardObserverHandle(emptyList())
    }

    fun removeLeaderboardObserver(handle: LeaderboardObserverHandle?) {
        handle?.registrations?.forEach { runCatching { it.remove() } }
    }
}
