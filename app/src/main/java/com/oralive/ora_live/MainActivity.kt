package com.oralive.ora_live

import android.content.Intent
import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.oralive.ora_live.data.AppLanguage
import com.oralive.ora_live.data.AppLanguageHolder
import com.oralive.ora_live.data.AppThemeMode
import com.oralive.ora_live.data.FirebaseRoomRepository
import com.oralive.ora_live.data.UserPreferences
import com.oralive.ora_live.navigation.AuraNavGraph
import com.oralive.ora_live.room.FloatingRoomBridge
import com.oralive.ora_live.service.RoomFloatingService
import com.oralive.ora_live.ui.components.AuraBackground
import com.oralive.ora_live.ui.components.AuraLogo
import com.oralive.ora_live.ui.theme.OraLiveTheme
import com.oralive.ora_live.ui.theme.isThemeDark
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val presenceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var presenceJob: Job? = null

    override fun onResume() {
        super.onResume()
        presenceJob?.cancel()
        presenceJob = presenceScope.launch {
            while (true) {
                FirebaseRoomRepository.setMyOnlinePresence(applicationContext, true)
                delay(60_000L)
            }
        }
    }

    override fun onPause() {
        super.onPause()
        presenceJob?.cancel()
        presenceJob = null
        presenceScope.launch {
            FirebaseRoomRepository.setMyOnlinePresence(applicationContext, false)
        }
    }

    override fun onDestroy() {
        presenceJob?.cancel()
        super.onDestroy()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleIncomingIntent(intent)

        setContent {
            val userPreferences = remember { UserPreferences(applicationContext) }
            val profileState by userPreferences.userProfileFlow.collectAsState(initial = null)
            val themeModeState by userPreferences.themeModeFlow.collectAsState(initial = null)
            val appLanguageState by userPreferences.appLanguageFlow.collectAsState(initial = null)
            val followedIdsState by userPreferences.followedUserIdsFlow.collectAsState(initial = null)
            val chatThreadsState by userPreferences.chatThreadsFlow.collectAsState(initial = null)
            val roomModerationState by userPreferences.roomModerationFlow.collectAsState(initial = null)
            val walletHistoryState by userPreferences.walletHistoryFlow.collectAsState(initial = null)
            val backpackIdsState by userPreferences.backpackItemIdsFlow.collectAsState(initial = null)
            val agencyStateLoaded by userPreferences.agencyStateFlow.collectAsState(initial = null)
            val appSettingsLoaded by userPreferences.appSettingsFlow.collectAsState(initial = null)
            val feedbackListLoaded by userPreferences.feedbackListFlow.collectAsState(initial = null)
            val savedRoomsLoaded by userPreferences.savedRoomsFlow.collectAsState(initial = null)

            val activeThemeMode = themeModeState ?: AppThemeMode.DARK
            val activeLanguage = appLanguageState ?: AppLanguage.ENGLISH
            AppLanguageHolder.current = activeLanguage
            val isDark = isThemeDark(activeThemeMode)

            LaunchedEffect(isDark) {
                enableEdgeToEdge(
                    statusBarStyle = if (isDark) {
                        SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(
                            AndroidColor.TRANSPARENT,
                            AndroidColor.TRANSPARENT
                        )
                    },
                    navigationBarStyle = if (isDark) {
                        SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(
                            AndroidColor.TRANSPARENT,
                            AndroidColor.TRANSPARENT
                        )
                    }
                )
            }

            OraLiveTheme(themeMode = activeThemeMode, language = activeLanguage) {
                val profile = profileState
                val followedIds = followedIdsState
                val chatThreads = chatThreadsState
                val roomModerationMap = roomModerationState
                val walletHistory = walletHistoryState
                val backpackIds = backpackIdsState
                val agencyState = agencyStateLoaded
                val appSettings = appSettingsLoaded
                val feedbackList = feedbackListLoaded
                val savedRooms = savedRoomsLoaded
                if (profile == null || themeModeState == null || appLanguageState == null || followedIds == null || chatThreads == null || roomModerationMap == null || walletHistory == null || backpackIds == null || agencyState == null || appSettings == null || feedbackList == null || savedRooms == null) {
                    AuraBackground {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            AuraLogo(size = 156.dp, includeWordmark = true)
                        }
                    }
                } else {
                    AuraNavGraph(
                        userPreferences = userPreferences,
                        currentProfile = profile,
                        currentThemeMode = activeThemeMode,
                        currentLanguage = activeLanguage,
                        followedUserIds = followedIds,
                        chatThreads = chatThreads,
                        roomModerationMap = roomModerationMap,
                        walletHistory = walletHistory,
                        backpackItemIds = backpackIds,
                        agencyState = agencyState,
                        appSettings = appSettings,
                        feedbackList = feedbackList,
                        savedRooms = savedRooms
                    )
                }
            }
        }
    }

    private fun handleIncomingIntent(intent: Intent?) {
        if (intent?.getBooleanExtra(RoomFloatingService.EXTRA_OPEN_ROOM, false) == true) {
            FloatingRoomBridge.requestOpenRoom()
        }
    }
}
