import 'dart:async';
import 'dart:convert';

import 'package:firebase_auth/firebase_auth.dart';
import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:google_sign_in/google_sign_in.dart';
import 'package:shared_preferences/shared_preferences.dart';

import '../models/ora_models.dart';
import '../services/ora_agora_service.dart';
import '../services/ora_cloud_service.dart';

class OraStore extends ChangeNotifier {
  static const String _kAuth = 'ora_auth_v1';
  static const String _kProfile = 'ora_profile_v1';
  static const String _kDark = 'ora_dark_v1';
  static const String _kBackConfirm = 'ora_back_confirm_v1';
  static const String _googleWebClientId = String.fromEnvironment(
    'GOOGLE_WEB_CLIENT_ID',
  );

  final OraCloudService cloud = OraCloudService();
  final OraAgoraService agora = OraAgoraService();

  bool initialized = false;
  bool firebaseReady = false;
  String? firebaseInitError;
  bool cloudEnabled = true;
  bool _disposed = false;
  bool authBusy = false;
  bool isSignedIn = false;
  bool isDark = true;
  bool backExitEnabled = true;
  bool syncBusy = false;

  NavTab currentTab = NavTab.home;
  final List<NavTab> tabHistory = [NavTab.home];

  VoiceRoom? activeRoom;
  VoiceRoom? minimizedRoom;
  bool micMuted = false;
  bool speakerMuted = false;
  GiftBannerEvent? activeGiftBanner;
  RoomEntryEvent? activeEntryEvent;
  Timer? _giftTimer;
  Timer? _entryTimer;
  Timer? _roomPollTimer;
  DateTime? _lastHomeBackAt;
  dynamic _roomSocket;
  String _lastHandledEventId = '';

  String homeCategory = 'All';
  String homeQuery = '';
  String messageFilter = 'All';
  String messageQuery = '';
  String? activeDmPeer;

  UserProfile user = UserProfile(uid: '1001', name: 'Aap');

  final List<VoiceRoom> rooms = [];
  final List<MomentPost> moments = [];
  final List<DirectChat> chats = [];
  final List<UserProfile> directoryUsers = [];
  final Set<String> followedUsers = {};
  final Set<String> joinedRoomIds = {};

  /// Live dynamic items fetched from Cloudflare R2 (`ora-live-media`).
  static List<StoreItem> storeItems = [];
  static List<GiftSpec> gifts = [];

  static StoreItem? findCatalogItem(String? id) {
    if (id == null || id.isEmpty) return null;
    for (final it in storeItems) {
      if (it.id == id) return it;
    }
    return null;
  }

  List<StoreItem> get wallpaperItems =>
      storeItems.where((x) => x.category == StoreCategory.wallpaper).toList();

  List<StoreItem> get vipBadgeItems =>
      storeItems.where((x) => x.category == StoreCategory.vipBadge).toList();

  List<StoreItem> get visibleStoreItems =>
      storeItems.where((x) => !x.hidden || user.ownedItemIds.contains(x.id)).toList();

  Future<void> init({
    bool firebaseReady = false,
    String? firebaseInitError,
    bool enableCloud = true,
  }) async {
    this.firebaseReady = firebaseReady;
    this.firebaseInitError = firebaseInitError;
    cloudEnabled = enableCloud;
    _bindAgoraCallbacks();

    final prefs = await SharedPreferences.getInstance();
    isDark = prefs.getBool(_kDark) ?? true;
    backExitEnabled = prefs.getBool(_kBackConfirm) ?? true;
    isSignedIn = prefs.getBool(_kAuth) ?? false;

    final raw = prefs.getString(_kProfile);
    if (raw != null && raw.isNotEmpty) {
      try {
        final m = jsonDecode(raw) as Map<String, dynamic>;
        user = UserProfile(
          uid: (m['uid'] as String?) ?? '1001',
          name: (m['name'] as String?) ?? 'Aap',
          email: (m['email'] as String?) ?? '',
          bio: (m['bio'] as String?) ?? 'Music, dosti aur Ora Live mehfil ✨',
          gender: (m['gender'] as String?) ?? 'm',
          photoB64: m['photoB64'] as String?,
          photoUrl: m['photoUrl'] as String?,
          coverB64: m['coverB64'] as String?,
          coverUrl: m['coverUrl'] as String?,
          coins: (m['coins'] as int?) ?? 500,
          diamonds: (m['diamonds'] as int?) ?? 50,
          vipLevel: (m['vipLevel'] as int?) ?? 1,
          sendingXp: (m['sendingXp'] as int?) ?? 0,
          activeFrameId: m['activeFrameId'] as String?,
          activeFrameUrl: m['activeFrameUrl'] as String?,
          activeEntryId: m['activeEntryId'] as String?,
          activeEntryUrl: m['activeEntryUrl'] as String?,
          activeBubbleId: m['activeBubbleId'] as String?,
          activeBubbleUrl: m['activeBubbleUrl'] as String?,
          activeVipBadgeId: m['activeVipBadgeId'] as String?,
          activeVipBadgeUrl: m['activeVipBadgeUrl'] as String?,
          followers: (m['followers'] as int?) ?? 0,
          following: (m['following'] as int?) ?? 0,
          friends: (m['friends'] as int?) ?? 0,
          ownedItemIds: List<String>.from((m['ownedItemIds'] as List?) ?? []),
          relationships:
              Map<String, String>.from((m['relationships'] as Map?) ?? {}),
        );
      } catch (_) {}
    }

    if (firebaseReady) {
      try {
        final fbUser = FirebaseAuth.instance.currentUser;
        if (fbUser != null) {
          isSignedIn = true;
          user.uid = _numericUidForFirebase(fbUser.uid);
          if ((fbUser.displayName ?? '').trim().isNotEmpty &&
              (user.name == 'Aap' || user.name.isEmpty)) {
            user.name = fbUser.displayName!.trim();
          }
          if ((fbUser.email ?? '').trim().isNotEmpty) {
            user.email = fbUser.email!.trim();
          }
          if ((fbUser.photoURL ?? '').trim().isNotEmpty &&
              (user.photoUrl == null || user.photoUrl!.isEmpty)) {
            user.photoUrl = fbUser.photoURL!.trim();
          }
        }
      } catch (_) {}
    }

    initialized = true;
    notifyListeners();

    if (enableCloud) {
      unawaited(refreshAllFromCloud());
    }
  }

  void _bindAgoraCallbacks() {
    agora.onSpeakersChanged = () {
      final r = activeRoom ?? minimizedRoom;
      if (r == null) return;
      bool changed = false;
      for (final s in r.seats) {
        if (!s.isOccupied || s.isMuted || r.isRoomMuted) {
          if (s.isSpeaking) {
            s.isSpeaking = false;
            changed = true;
          }
          continue;
        }
        final seatUid = s.occupantUid ?? '';
        final rtcUid = seatUid.isNotEmpty
            ? OraAgoraService.numericUidFromString(seatUid)
            : 0;
        final speaking = rtcUid != 0 && agora.activeSpeakerUids.contains(rtcUid);
        if (s.isSpeaking != speaking) {
          s.isSpeaking = speaking;
          changed = true;
        }
      }
      if (changed) notifyListeners();
    };
    agora.onMusicChanged = () {
      final r = activeRoom ?? minimizedRoom;
      if (r != null && agora.currentSongTitle != null) {
        unawaited(
          cloud.postRoomAction(r.id, 'music', {
            'title': agora.currentSongTitle ?? '',
            'isPlaying': agora.isMusicPlaying && !agora.isMusicPaused,
            'djUid': user.uid,
            'djName': user.name,
            'positionMs': agora.musicPositionMs,
            'durationMs': agora.musicDurationMs,
          }),
        );
      }
      notifyListeners();
    };
  }

  static String _numericUidForFirebase(String rawUid) {
    var h = 2166136261;
    for (final c in rawUid.codeUnits) {
      h ^= c;
      h = (h * 16777619) & 0x7FFFFFFF;
    }
    final numId = 1001 + (h % 899000);
    return numId.toString();
  }

  Future<void> refreshAllFromCloud() async {
    if (!cloudEnabled) return;
    await refreshCatalog();
    if (isSignedIn) {
      await _syncProfileToCloud();
      await Future.wait([
        refreshRooms(),
        refreshMoments(),
        refreshUsers(),
        refreshDms(),
      ]);
    }
  }

  Future<void> refreshCatalog() async {
    if (!cloudEnabled) return;
    final items = await cloud.fetchCatalog(unlockIds: user.ownedItemIds);
    storeItems = items;
    gifts = items
        .where((x) => x.category == StoreCategory.gift && !x.hidden)
        .map(
          (g) => GiftSpec(
            id: g.id,
            name: g.name,
            price: g.price,
            mediaUrl: g.url,
            mediaType: g.mediaType,
            hidden: g.hidden,
          ),
        )
        .toList();
    notifyListeners();
  }

  Future<void> refreshRooms() async {
    final list = await cloud.fetchRooms();
    for (final r in list) {
      r.isMine = r.hostUid == user.uid;
    }
    rooms
      ..clear()
      ..addAll(list);
    notifyListeners();
  }

  Future<void> refreshMoments() async {
    final list = await cloud.fetchMoments();
    moments
      ..clear()
      ..addAll(list);
    notifyListeners();
  }

  Future<void> refreshUsers({String query = ''}) async {
    final list = await cloud.fetchUsers(query: query);
    directoryUsers
      ..clear()
      ..addAll(list.where((u) => u.uid != user.uid));
    notifyListeners();
  }

  Future<void> refreshDms() async {
    final rawThreads = await cloud.fetchDmThreads(user.uid);
    final updated = <DirectChat>[];
    for (final t in rawThreads) {
      final parts = List<String>.from((t['participants'] as List?) ?? []);
      final peerUid = parts.firstWhere((p) => p != user.uid, orElse: () => '');
      final msgs = ((t['messages'] as List?) ?? [])
          .whereType<Map<String, dynamic>>()
          .map(
            (m) => DirectMessage(
              from: (m['fromName'] as String?) ?? 'User',
              text: (m['text'] as String?) ?? '',
              time: '',
            ),
          )
          .toList();
      final peerObj = directoryUsers.cast<UserProfile?>().firstWhere(
            (u) => u?.uid == peerUid,
            orElse: () => null,
          );
      updated.add(
        DirectChat(
          peerUid: peerUid,
          peerName: peerObj?.name ??
              (msgs.isNotEmpty ? msgs.last.from : 'User $peerUid'),
          peerPhotoUrl: peerObj?.photoUrl,
          gender: peerObj?.gender ?? 'm',
          messages: msgs,
        ),
      );
    }
    chats
      ..clear()
      ..addAll(updated);
    notifyListeners();
  }

  Future<void> _saveProfile() async {
    final prefs = await SharedPreferences.getInstance();
    await prefs.setString(
      _kProfile,
      jsonEncode({
        'uid': user.uid,
        'name': user.name,
        'email': user.email,
        'bio': user.bio,
        'gender': user.gender,
        'photoB64': user.photoB64,
        'photoUrl': user.photoUrl,
        'coverB64': user.coverB64,
        'coverUrl': user.coverUrl,
        'coins': user.coins,
        'diamonds': user.diamonds,
        'vipLevel': user.vipLevel,
        'sendingXp': user.sendingXp,
        'activeFrameId': user.activeFrameId,
        'activeFrameUrl': user.activeFrameUrl,
        'activeEntryId': user.activeEntryId,
        'activeEntryUrl': user.activeEntryUrl,
        'activeBubbleId': user.activeBubbleId,
        'activeBubbleUrl': user.activeBubbleUrl,
        'activeVipBadgeId': user.activeVipBadgeId,
        'activeVipBadgeUrl': user.activeVipBadgeUrl,
        'followers': user.followers,
        'following': user.following,
        'friends': user.friends,
        'ownedItemIds': user.ownedItemIds,
        'relationships': user.relationships,
      }),
    );
  }

  Future<void> _syncProfileToCloud() async {
    if (!cloudEnabled || user.uid.isEmpty) return;
    await cloud.syncUser(user);
  }

  Future<void> signIn({
    String? uid,
    required String name,
    String email = '',
    String? photoUrl,
  }) async {
    if (uid != null && uid.trim().isNotEmpty) {
      user.uid = uid.trim();
    }
    final trimmed = name.trim();
    if (trimmed.isNotEmpty) {
      user.name = trimmed;
    }
    if (email.trim().isNotEmpty) {
      user.email = email.trim();
    }
    if (photoUrl != null && photoUrl.trim().isNotEmpty) {
      user.photoUrl = photoUrl.trim();
    }
    isSignedIn = true;
    currentTab = NavTab.home;
    tabHistory
      ..clear()
      ..add(NavTab.home);
    final prefs = await SharedPreferences.getInstance();
    await prefs.setBool(_kAuth, true);

    final cloudUser = cloudEnabled ? await cloud.fetchUser(user.uid) : null;
    if (cloudUser != null) {
      if ((cloudUser.photoUrl ?? '').isNotEmpty && user.photoUrl == null) {
        user.photoUrl = cloudUser.photoUrl;
      }
      if ((cloudUser.coverUrl ?? '').isNotEmpty) {
        user.coverUrl = cloudUser.coverUrl;
      }
      if (cloudUser.bio.isNotEmpty) user.bio = cloudUser.bio;
      user.coins = cloudUser.coins;
      user.vipLevel = cloudUser.vipLevel;
      user.activeFrameId = cloudUser.activeFrameId ?? user.activeFrameId;
      user.activeFrameUrl = cloudUser.activeFrameUrl ?? user.activeFrameUrl;
      user.activeEntryId = cloudUser.activeEntryId ?? user.activeEntryId;
      user.activeEntryUrl = cloudUser.activeEntryUrl ?? user.activeEntryUrl;
      user.activeBubbleId = cloudUser.activeBubbleId ?? user.activeBubbleId;
      user.activeBubbleUrl = cloudUser.activeBubbleUrl ?? user.activeBubbleUrl;
      user.ownedItemIds = cloudUser.ownedItemIds;
    }

    await _saveProfile();
    if (cloudEnabled) {
      await _syncProfileToCloud();
    }
    notifyListeners();
    if (cloudEnabled) {
      unawaited(refreshAllFromCloud());
    }
  }

  String _mapAuthError(FirebaseAuthException e) {
    switch (e.code) {
      case 'invalid-email':
        return 'Email address sahi format mein nahi hai.';
      case 'user-not-found':
      case 'wrong-password':
      case 'invalid-credential':
        return 'Email ya password galat hai.';
      case 'email-already-in-use':
        return 'Yeh email pehle se registered hai. Log In karein.';
      case 'weak-password':
        return 'Password kam se kam 6 akshar ka rakhein.';
      case 'user-disabled':
        return 'Yeh account abhi band hai.';
      case 'operation-not-allowed':
        return 'Firebase Console me yeh sign-in method enabled nahi hai.';
      case 'too-many-requests':
        return 'Bahut zyada koshish hui. Thodi der baad try karein.';
      case 'network-request-failed':
        return 'Internet connection check karein.';
      case 'channel-error':
        return 'Email aur password sahi se bharein.';
      default:
        return e.message ?? 'Login nahi ho saka (${e.code}).';
    }
  }

  String _mapGooglePlatformError(PlatformException e) {
    final msg = '${e.code} ${e.message ?? ''} ${e.details ?? ''}';
    if (msg.contains('ApiException: 10') || msg.contains('DEVELOPER_ERROR')) {
      return 'Google Sign-In config error (Code 10): APK SHA-1 ya Firebase Web Client ID mismatch hai.';
    }
    if (msg.contains('ApiException: 12500')) {
      return 'Google Sign-In failed (Code 12500): Firebase Console me Support Email aur Google Sign-In enable karein.';
    }
    if (msg.contains('ApiException: 7')) {
      return 'Network error (Code 7): Internet check karke dobara try karein.';
    }
    if (msg.contains('ApiException: 12501') || msg.contains('canceled')) {
      return 'Google sign-in cancel ho gaya.';
    }
    return 'Google Sign-In error (${e.code}): ${e.message ?? 'Dobara try karein.'}';
  }

  Future<String?> signInWithEmail({
    required String email,
    required String password,
  }) async {
    final cleanEmail = email.trim();
    if (!firebaseReady) {
      final derived = cleanEmail.split('@').first.replaceAll('.', ' ');
      await signIn(name: derived, email: cleanEmail);
      return null;
    }
    authBusy = true;
    notifyListeners();
    try {
      final cred = await FirebaseAuth.instance.signInWithEmailAndPassword(
        email: cleanEmail,
        password: password,
      );
      final u = cred.user;
      final derived = (u?.displayName ?? '').trim().isNotEmpty
          ? u!.displayName!.trim()
          : cleanEmail.split('@').first.replaceAll('.', ' ');
      await signIn(
        uid: u != null ? _numericUidForFirebase(u.uid) : null,
        name: derived,
        email: u?.email ?? cleanEmail,
        photoUrl: u?.photoURL,
      );
      return null;
    } on FirebaseAuthException catch (e) {
      return _mapAuthError(e);
    } on PlatformException catch (e) {
      return 'Login error (${e.code}): ${e.message ?? 'Dobara try karein.'}';
    } catch (e) {
      return 'Login error: $e';
    } finally {
      authBusy = false;
      notifyListeners();
    }
  }

  Future<String?> signUpWithEmail({
    required String name,
    required String email,
    required String password,
  }) async {
    final cleanName = name.trim();
    final cleanEmail = email.trim();
    if (!firebaseReady) {
      await signIn(name: cleanName, email: cleanEmail);
      return null;
    }
    authBusy = true;
    notifyListeners();
    try {
      final cred = await FirebaseAuth.instance.createUserWithEmailAndPassword(
        email: cleanEmail,
        password: password,
      );
      if (cleanName.isNotEmpty) {
        await cred.user?.updateDisplayName(cleanName);
      }
      final u = cred.user;
      await signIn(
        uid: u != null ? _numericUidForFirebase(u.uid) : null,
        name: cleanName,
        email: u?.email ?? cleanEmail,
        photoUrl: u?.photoURL,
      );
      return null;
    } on FirebaseAuthException catch (e) {
      return _mapAuthError(e);
    } on PlatformException catch (e) {
      return 'Sign Up error (${e.code}): ${e.message ?? 'Dobara try karein.'}';
    } catch (e) {
      return 'Sign Up error: $e';
    } finally {
      authBusy = false;
      notifyListeners();
    }
  }

  Future<String?> sendPasswordReset(String email) async {
    final cleanEmail = email.trim();
    if (cleanEmail.isEmpty || !cleanEmail.contains('@')) {
      return 'Pehle sahi email address likhein.';
    }
    if (!firebaseReady) {
      return 'Firebase config link hone par password reset email jayega.';
    }
    try {
      await FirebaseAuth.instance.sendPasswordResetEmail(email: cleanEmail);
      return null;
    } on FirebaseAuthException catch (e) {
      return _mapAuthError(e);
    } catch (e) {
      return 'Reset email error: $e';
    }
  }

  Future<String?> signInWithGoogle() async {
    if (!firebaseReady) {
      await signIn(
        name: user.name == 'Aap' ? 'Ora Star' : user.name,
        email: 'oralive.user@gmail.com',
      );
      return null;
    }
    authBusy = true;
    notifyListeners();
    try {
      final gSign = GoogleSignIn(
        scopes: const ['email', 'profile'],
        serverClientId:
            _googleWebClientId.isEmpty ? null : _googleWebClientId,
      );
      final gUser = await gSign.signIn();
      if (gUser == null) {
        return 'Google sign-in cancel ho gaya.';
      }
      final gAuth = await gUser.authentication;
      if (gAuth.idToken == null && gAuth.accessToken == null) {
        return 'Google token nahi mila. Firebase SHA-1 aur Web Client ID check karein.';
      }
      final cred = GoogleAuthProvider.credential(
        accessToken: gAuth.accessToken,
        idToken: gAuth.idToken,
      );
      final res = await FirebaseAuth.instance.signInWithCredential(cred);
      final u = res.user;
      final name = (u?.displayName ?? gUser.displayName ?? 'Ora User').trim();
      await signIn(
        uid: u != null ? _numericUidForFirebase(u.uid) : null,
        name: name.isEmpty ? 'Ora User' : name,
        email: u?.email ?? gUser.email,
        photoUrl: u?.photoURL ?? gUser.photoUrl,
      );
      return null;
    } on FirebaseAuthException catch (e) {
      return _mapAuthError(e);
    } on PlatformException catch (e) {
      return _mapGooglePlatformError(e);
    } catch (e) {
      return 'Google login fail hua ($e).';
    } finally {
      authBusy = false;
      notifyListeners();
    }
  }

  Future<void> logout() async {
    await leaveActiveRoom();
    minimizedRoom = null;
    isSignedIn = false;
    activeDmPeer = null;
    if (firebaseReady) {
      try {
        await FirebaseAuth.instance.signOut();
      } catch (_) {}
      try {
        await GoogleSignIn().signOut();
      } catch (_) {}
    }
    final prefs = await SharedPreferences.getInstance();
    await prefs.setBool(_kAuth, false);
    notifyListeners();
  }

  Future<void> toggleDarkMode() async {
    isDark = !isDark;
    final prefs = await SharedPreferences.getInstance();
    await prefs.setBool(_kDark, isDark);
    notifyListeners();
  }

  Future<void> setBackExitEnabled(bool val) async {
    backExitEnabled = val;
    final prefs = await SharedPreferences.getInstance();
    await prefs.setBool(_kBackConfirm, val);
    notifyListeners();
  }

  void switchTab(NavTab tab) {
    if (currentTab == tab && activeDmPeer == null) return;
    activeDmPeer = null;
    currentTab = tab;
    if (tab == NavTab.home) {
      tabHistory
        ..clear()
        ..add(NavTab.home);
    } else if (tabHistory.isEmpty || tabHistory.last != tab) {
      if (!tabHistory.contains(NavTab.home)) {
        tabHistory.insert(0, NavTab.home);
      }
      tabHistory.add(tab);
    }
    notifyListeners();
  }

  void setHomeCategory(String cat) {
    homeCategory = cat;
    notifyListeners();
  }

  void setHomeQuery(String q) {
    homeQuery = q;
    notifyListeners();
  }

  List<VoiceRoom> get filteredRooms {
    final q = homeQuery.trim().toLowerCase();
    return rooms.where((r) {
      final catOk = homeCategory == 'All' || r.category == homeCategory;
      final qOk = q.isEmpty ||
          r.title.toLowerCase().contains(q) ||
          r.hostName.toLowerCase().contains(q) ||
          r.id.contains(q);
      return catOk && qOk;
    }).toList();
  }

  void enterRoom(VoiceRoom room) {
    if (minimizedRoom != null && minimizedRoom != room) {
      _removeUserFromSeats(minimizedRoom!);
      minimizedRoom = null;
    }
    if (activeRoom != null && activeRoom != room) {
      _removeUserFromSeats(activeRoom!);
    }
    activeRoom = room;
    minimizedRoom = null;
    if (!room.memberNames.contains(user.name)) {
      room.memberNames.add(user.name);
    }
    if (!room.memberUids.contains(user.uid)) {
      room.memberUids.add(user.uid);
    }
    room.memberProfiles[user.uid] = user;
    notifyListeners();

    if (cloudEnabled) {
      unawaited(_joinRoomRealtimeAndVoice(room));
    }
  }

  Future<void> _joinRoomRealtimeAndVoice(VoiceRoom room) async {
    final entryItem = findCatalogItem(user.activeEntryId);
    final updated = await cloud.postRoomAction(room.id, 'join', {
      'uid': user.uid,
      'name': user.name,
      'entryUrl': user.activeEntryUrl ?? entryItem?.url,
      'entryMediaType': entryItem?.mediaType,
    });
    if (updated != null && activeRoom?.id == room.id) {
      _applyCloudRoomState(room, updated);
    }
    _connectRoomRealtime(room);

    final onSeat = room.seats.any((s) => s.occupantUid == user.uid);
    await agora.joinRoom(
      cloud: cloud,
      channelId: room.id,
      userUid: user.uid,
      asBroadcaster: onSeat || room.isMine,
      micMuted: micMuted,
      speakerMuted: speakerMuted,
    );
  }

  void _connectRoomRealtime(VoiceRoom room) {
    _disconnectRoomRealtime();
    unawaited(() async {
      final ws = await cloud.connectRoomSocket(room.id, user.uid);
      if (ws != null) {
        _roomSocket = ws;
        ws.listen(
          (raw) {
            try {
              final d = jsonDecode(raw.toString()) as Map<String, dynamic>;
              if (d['type'] == 'room_state' &&
                  d['room'] is Map<String, dynamic>) {
                final remote = OraCloudService.roomFromCloud(
                  d['room'] as Map<String, dynamic>,
                );
                final latestEvt =
                    (d['room'] as Map<String, dynamic>)['latestEvent'];
                _handleLatestRoomEvent(latestEvt);
                _applyCloudRoomState(room, remote);
              }
            } catch (_) {}
          },
          onDone: () {
            _roomSocket = null;
          },
          onError: (_) {
            _roomSocket = null;
          },
        );
      }
    }());

    _roomPollTimer = Timer.periodic(const Duration(seconds: 4), (_) async {
      final target = activeRoom ?? minimizedRoom;
      if (target == null || _roomSocket != null) return;
      final remote = await cloud.fetchRoomState(target.id);
      if (remote != null) {
        _applyCloudRoomState(target, remote);
      }
    });
  }

  void _disconnectRoomRealtime() {
    _roomPollTimer?.cancel();
    _roomPollTimer = null;
    try {
      _roomSocket?.close();
    } catch (_) {}
    _roomSocket = null;
  }

  void _handleLatestRoomEvent(dynamic evt) {
    if (evt is! Map<String, dynamic>) return;
    final eid = (evt['id'] as String?) ?? '';
    if (eid.isEmpty || eid == _lastHandledEventId) return;
    _lastHandledEventId = eid;

    if (evt['type'] == 'gift') {
      final g = GiftSpec(
        id: (evt['giftId'] as String?) ?? 'gift',
        name: (evt['giftName'] as String?) ?? 'Gift',
        price: (evt['price'] as num?)?.toInt() ?? 0,
        mediaUrl: evt['mediaUrl'] as String?,
        mediaType: (evt['mediaType'] as String?) ?? 'image',
      );
      _showGiftBanner(
        GiftBannerEvent(
          fromName: (evt['senderName'] as String?) ?? 'User',
          toName: (evt['recipientName'] as String?) ?? 'Host',
          gift: g,
        ),
      );
      notifyListeners();
    } else if (evt['type'] == 'entry') {
      _showEntryBanner(
        RoomEntryEvent(
          id: eid,
          userName: (evt['name'] as String?) ?? 'User',
          mediaUrl: evt['mediaUrl'] as String?,
          mediaType: (evt['mediaType'] as String?) ?? 'image',
        ),
      );
      notifyListeners();
    }
  }

  void _applyCloudRoomState(VoiceRoom local, VoiceRoom remote) {
    local.title = remote.title;
    local.announcement = remote.announcement;
    local.themeIndex = remote.themeIndex;
    local.wallpaperUrl = remote.wallpaperUrl;
    local.wallpaperMediaType = remote.wallpaperMediaType;
    local.photoUrl = remote.photoUrl ?? local.photoUrl;
    local.seats = remote.seats;
    local.messages = remote.messages;
    local.memberUids = remote.memberUids;
    local.memberNames = remote.memberNames;
    local.adminNames = remote.adminNames;
    local.memberProfiles = remote.memberProfiles;
    local.music = remote.music;
    notifyListeners();
  }

  void minimizeRoom() {
    if (activeRoom == null) return;
    minimizedRoom = activeRoom;
    activeRoom = null;
    notifyListeners();
  }

  void restoreMinimizedRoom() {
    if (minimizedRoom == null) return;
    activeRoom = minimizedRoom;
    minimizedRoom = null;
    notifyListeners();
  }

  Future<void> leaveActiveRoom() async {
    final r = activeRoom;
    if (r != null) {
      _removeUserFromSeats(r);
      if (cloudEnabled) {
        unawaited(cloud.postRoomAction(r.id, 'leave', {'uid': user.uid}));
      }
      activeRoom = null;
    }
    _disconnectRoomRealtime();
    if (cloudEnabled) await agora.leaveRoom();
    activeGiftBanner = null;
    activeEntryEvent = null;
    notifyListeners();
  }

  Future<void> closeMinimizedRoom() async {
    final r = minimizedRoom;
    if (r != null) {
      _removeUserFromSeats(r);
      if (cloudEnabled) {
        unawaited(cloud.postRoomAction(r.id, 'leave', {'uid': user.uid}));
      }
      minimizedRoom = null;
    }
    _disconnectRoomRealtime();
    if (cloudEnabled) await agora.leaveRoom();
    notifyListeners();
  }

  void _removeUserFromSeats(VoiceRoom room) {
    for (final s in room.seats) {
      if (s.occupantName == user.name || s.occupantUid == user.uid) {
        s.occupantUid = null;
        s.occupantName = null;
        s.occupantPhotoB64 = null;
        s.occupantPhotoUrl = null;
        s.frameId = null;
        s.frameUrl = null;
        s.isSpeaking = false;
      }
    }
  }

  VoiceRoom createRoom({
    required String title,
    required String category,
    required int seatCount,
    String pin = '',
    String? coverB64,
  }) {
    final id = (100001 + DateTime.now().millisecondsSinceEpoch % 890000).toString();
    final total = seatCount + 1;
    final frameItem = findCatalogItem(user.activeFrameId);
    final seats = List.generate(
      total,
      (i) => RoomSeat(
        index: i,
        occupantUid: i == 0 ? user.uid : null,
        occupantName: i == 0 ? user.name : null,
        occupantPhotoB64: i == 0 ? user.photoB64 : null,
        occupantPhotoUrl: i == 0 ? user.photoUrl : null,
        frameId: i == 0 ? user.activeFrameId : null,
        frameUrl: i == 0 ? (user.activeFrameUrl ?? frameItem?.url) : null,
        frameMediaType: i == 0 ? frameItem?.mediaType : null,
      ),
    );
    final room = VoiceRoom(
      id: id,
      title: title.trim(),
      hostUid: user.uid,
      hostName: user.name,
      category: category,
      language: 'Hindi',
      announcement: 'Ora Live mein swagat hai!',
      pin: pin.trim(),
      seatCount: seatCount,
      themeIndex: 0,
      coverB64: coverB64, // Room card & avatar ONLY (never room wallpaper)
      isMine: true,
      seats: seats,
      messages: [
        RoomMessage(
          id: 'c_${DateTime.now().microsecondsSinceEpoch}',
          senderName: 'System',
          text: '${user.name} ne apna room shuru kiya',
          isSystem: true,
        ),
      ],
      memberUids: [user.uid],
      memberNames: [user.name],
      memberProfiles: {user.uid: user},
    );
    rooms.insert(0, room);
    enterRoom(room);

    if (cloudEnabled) {
      unawaited(() async {
        String? roomPhotoUrl = room.photoUrl;
        if (coverB64 != null && coverB64.isNotEmpty) {
          try {
            final raw = coverB64.contains(',') ? coverB64.split(',').last : coverB64;
            final uploaded = await cloud.uploadMedia(
              key: 'users/${user.uid}/rooms/$id/photo.jpg',
              bytes: base64Decode(raw),
            );
            if (uploaded != null) {
              roomPhotoUrl = uploaded;
              room.photoUrl = uploaded;
            }
          } catch (_) {}
        }
        await cloud.createOrUpdateRoom({
          'id': id,
          'title': room.title,
          'hostUid': user.uid,
          'hostName': user.name,
          'hostPhotoUrl': user.photoUrl,
          'hostFrameId': user.activeFrameId,
          'hostFrameUrl': user.activeFrameUrl ?? frameItem?.url,
          'category': category,
          'seatCount': seatCount,
          'photoUrl': roomPhotoUrl,
        });
      }());
    }

    return room;
  }

  bool canModerate(VoiceRoom room) =>
      room.isMine ||
      room.hostUid == user.uid ||
      room.hostName == user.name ||
      room.adminNames.contains(user.name) ||
      room.adminNames.contains(user.uid);

  String? tapSeat(VoiceRoom room, int seatIndex) {
    if (seatIndex < 0 || seatIndex >= room.seats.length) {
      return null;
    }
    final seat = room.seats[seatIndex];
    if (seat.isLocked) {
      return 'Yeh seat lock hai.';
    }
    if (seatIndex == 0 && !room.isMine && seat.occupantName == null) {
      return 'Yeh seat sirf Host ke liye hai.';
    }
    if (seat.isOccupied) {
      return null;
    }
    _removeUserFromSeats(room);
    final frameItem = findCatalogItem(user.activeFrameId);
    seat.occupantUid = user.uid;
    seat.occupantName = user.name;
    seat.occupantPhotoB64 = user.photoB64;
    seat.occupantPhotoUrl = user.photoUrl;
    seat.frameId = user.activeFrameId;
    seat.frameUrl = user.activeFrameUrl ?? frameItem?.url;
    seat.frameMediaType = frameItem?.mediaType;
    seat.isMuted = micMuted;

    _appendRoomMsg(
      room,
      RoomMessage(
        id: 'st_${DateTime.now().microsecondsSinceEpoch}',
        senderName: 'System',
        text: seatIndex == 0
            ? '${user.name} Host seat par baithe'
            : '${user.name} Seat $seatIndex par baith gaye',
        isSystem: true,
      ),
    );
    notifyListeners();

    if (cloudEnabled) {
      unawaited(
        cloud.postRoomAction(room.id, 'seat', {
          'op': 'take',
          'seatIndex': seatIndex,
          'uid': user.uid,
          'name': user.name,
          'photoUrl': user.photoUrl,
          'frameId': user.activeFrameId,
          'frameUrl': user.activeFrameUrl ?? frameItem?.url,
        }),
      );
      unawaited(agora.setBroadcasterRole(asBroadcaster: true, micMuted: micMuted));
    }
    return null;
  }

  void leaveMySeat(VoiceRoom room) {
    _removeUserFromSeats(room);
    _appendRoomMsg(
      room,
      RoomMessage(
        id: 'lv_${DateTime.now().microsecondsSinceEpoch}',
        senderName: 'System',
        text: '${user.name} ne seat chhod di',
        isSystem: true,
      ),
    );
    notifyListeners();
    if (cloudEnabled) {
      unawaited(
        cloud.postRoomAction(room.id, 'seat', {'op': 'leave', 'uid': user.uid}),
      );
      unawaited(agora.setBroadcasterRole(asBroadcaster: false, micMuted: true));
    }
  }

  void toggleMic() {
    micMuted = !micMuted;
    final r = activeRoom ?? minimizedRoom;
    bool onSeat = false;
    int seatIndex = -1;
    if (r != null) {
      for (final s in r.seats) {
        if (s.occupantName == user.name || s.occupantUid == user.uid) {
          onSeat = true;
          seatIndex = s.index;
          s.isMuted = micMuted;
          if (micMuted) s.isSpeaking = false;
        }
      }
      if (cloudEnabled && seatIndex >= 0) {
        unawaited(
          cloud.postRoomAction(r.id, 'seat', {
            'op': 'mute',
            'seatIndex': seatIndex,
            'uid': user.uid,
            'muted': micMuted,
          }),
        );
      }
    }
    if (cloudEnabled) unawaited(agora.setMicMuted(micMuted, onSeat: onSeat));
    notifyListeners();
  }

  void toggleSpeaker() {
    speakerMuted = !speakerMuted;
    if (cloudEnabled) unawaited(agora.setSpeakerMuted(speakerMuted));
    notifyListeners();
  }

  void toggleJoinRoom(VoiceRoom room) {
    if (joinedRoomIds.contains(room.id)) {
      joinedRoomIds.remove(room.id);
    } else {
      joinedRoomIds.add(room.id);
      if (!room.memberNames.contains(user.name)) {
        room.memberNames.add(user.name);
      }
      _appendRoomMsg(
        room,
        RoomMessage(
          id: 'jn_${DateTime.now().microsecondsSinceEpoch}',
          senderName: 'System',
          text: '${user.name} room ke member ban gaye',
          isSystem: true,
        ),
      );
    }
    notifyListeners();
  }

  String? sendRoomMessage(VoiceRoom room, String text) {
    final t = text.trim();
    if (t.isEmpty) return null;
    if (room.bannedUsers.contains(user.name)) {
      return 'Aap is room chat se banned hain.';
    }
    final bubbleItem = findCatalogItem(user.activeBubbleId);
    final msg = RoomMessage(
      id: 'msg_${DateTime.now().microsecondsSinceEpoch}',
      senderUid: user.uid,
      senderName: user.name,
      senderPhotoUrl: user.photoUrl,
      text: t,
      bubbleId: user.activeBubbleId,
      bubbleUrl: user.activeBubbleUrl ?? bubbleItem?.url,
      bubbleNineSlice: bubbleItem?.nineSlice,
    );
    _appendRoomMsg(room, msg);
    notifyListeners();

    if (cloudEnabled) {
      unawaited(
        cloud.postRoomAction(room.id, 'message', {
          'senderUid': user.uid,
          'senderName': user.name,
          'senderPhotoUrl': user.photoUrl,
          'text': t,
          'bubbleId': user.activeBubbleId,
          'bubbleUrl': user.activeBubbleUrl ?? bubbleItem?.url,
          'bubbleNineSlice': bubbleItem?.nineSlice?.toJson(),
        }),
      );
    }
    return null;
  }

  void _appendRoomMsg(VoiceRoom room, RoomMessage msg) {
    room.messages.add(msg);
    if (room.messages.length > 80) {
      room.messages.removeAt(0);
    }
  }

  String? sendGiftInRoom(VoiceRoom room, GiftSpec gift, String recipient) {
    if (user.coins < gift.price) {
      return 'Coins kam hain! Wallet se coins add karein.';
    }
    user.coins -= gift.price;
    user.sendingXp += gift.price;
    user.diamonds += gift.price > 5 ? gift.price ~/ 5 : 1;
    _appendRoomMsg(
      room,
      RoomMessage(
        id: 'gf_${DateTime.now().microsecondsSinceEpoch}',
        senderUid: user.uid,
        senderName: user.name,
        text: '${gift.emoji} ${gift.name} bheja -> $recipient (${gift.price} coins)',
        isGift: true,
      ),
    );
    _showGiftBanner(
      GiftBannerEvent(
        fromName: user.name,
        toName: recipient,
        gift: gift,
        senderPhotoB64: user.photoB64,
        senderPhotoUrl: user.photoUrl,
      ),
    );
    unawaited(_saveProfile());
    if (cloudEnabled) {
      unawaited(_syncProfileToCloud());
      unawaited(
        cloud.postRoomAction(room.id, 'gift', {
          'senderUid': user.uid,
          'senderName': user.name,
          'recipientName': recipient,
          'giftId': gift.id,
          'giftName': gift.name,
          'mediaUrl': gift.mediaUrl,
          'mediaType': gift.mediaType,
          'price': gift.price,
        }),
      );
    }
    notifyListeners();
    return null;
  }

  void _showGiftBanner(GiftBannerEvent event) {
    _giftTimer?.cancel();
    activeGiftBanner = event;
    _giftTimer = Timer(const Duration(seconds: 4), () {
      activeGiftBanner = null;
      notifyListeners();
    });
  }

  void _showEntryBanner(RoomEntryEvent event) {
    _entryTimer?.cancel();
    activeEntryEvent = event;
    _entryTimer = Timer(const Duration(seconds: 4), () {
      activeEntryEvent = null;
      notifyListeners();
    });
  }

  void toggleSeatLock(VoiceRoom room, int index) {
    if (!canModerate(room) || index < 0 || index >= room.seats.length) return;
    final seat = room.seats[index];
    seat.isLocked = !seat.isLocked;
    if (seat.isLocked) {
      seat.occupantUid = null;
      seat.occupantName = null;
      seat.occupantPhotoB64 = null;
      seat.occupantPhotoUrl = null;
      seat.frameId = null;
      seat.frameUrl = null;
      seat.isSpeaking = false;
    }
    unawaited(
      cloud.postRoomAction(room.id, 'seat', {'op': 'lock', 'seatIndex': index}),
    );
    notifyListeners();
  }

  void toggleMuteTarget(VoiceRoom room, String target) {
    if (!canModerate(room)) return;
    final muteNow = !room.mutedUsers.contains(target);
    if (muteNow) {
      room.mutedUsers.add(target);
    } else {
      room.mutedUsers.remove(target);
    }
    for (final s in room.seats) {
      if (s.occupantName == target) {
        s.isMuted = muteNow;
        if (muteNow) s.isSpeaking = false;
        unawaited(
          cloud.postRoomAction(room.id, 'seat', {
            'op': 'mute',
            'seatIndex': s.index,
            'muted': muteNow,
          }),
        );
      }
    }
    _appendRoomMsg(
      room,
      RoomMessage(
        id: 'mt_${DateTime.now().microsecondsSinceEpoch}',
        senderName: 'System',
        text: '$target ka mic ${muteNow ? 'mute' : 'unmute'} kiya gaya',
        isSystem: true,
      ),
    );
    notifyListeners();
  }

  void kickFromSeatOrRoom(VoiceRoom room, String target, {bool fullKick = false}) {
    if (!canModerate(room) || target == room.hostName) return;
    for (final s in room.seats) {
      if (s.occupantName == target) {
        s.occupantUid = null;
        s.occupantName = null;
        s.occupantPhotoB64 = null;
        s.occupantPhotoUrl = null;
        s.frameId = null;
        s.frameUrl = null;
        s.isSpeaking = false;
        unawaited(
          cloud.postRoomAction(room.id, 'seat', {'op': 'kick', 'seatIndex': s.index}),
        );
      }
    }
    if (fullKick) {
      room.memberNames.remove(target);
      room.adminNames.remove(target);
    }
    _appendRoomMsg(
      room,
      RoomMessage(
        id: 'kk_${DateTime.now().microsecondsSinceEpoch}',
        senderName: 'System',
        text: fullKick
            ? '$target ko room se nikal diya'
            : '$target ko seat se hataya',
        isSystem: true,
      ),
    );
    notifyListeners();
  }

  void toggleAdmin(VoiceRoom room, String target) {
    if (!(room.isMine || room.hostName == user.name)) return;
    if (room.adminNames.contains(target)) {
      room.adminNames.remove(target);
    } else {
      room.adminNames.add(target);
    }
    notifyListeners();
  }

  void updateRoomSettings(
    VoiceRoom room, {
    String? title,
    String? category,
    String? language,
    String? announcement,
    String? pin,
    int? themeIndex,
    String? wallpaperUrl,
    String? wallpaperMediaType,
    bool clearWallpaper = false,
    int? seatCount,
    String? coverB64,
    bool clearCover = false,
  }) {
    if (title != null && title.trim().isNotEmpty) room.title = title.trim();
    if (category != null) room.category = category;
    if (language != null) room.language = language;
    if (announcement != null) room.announcement = announcement.trim();
    if (pin != null) room.pin = pin.trim();
    if (themeIndex != null) room.themeIndex = themeIndex;
    if (clearWallpaper) {
      room.wallpaperUrl = null;
      room.wallpaperMediaType = null;
    } else if (wallpaperUrl != null) {
      room.wallpaperUrl = wallpaperUrl;
      room.wallpaperMediaType = wallpaperMediaType;
    }
    if (clearCover) {
      room.coverB64 = null;
    } else if (coverB64 != null) {
      room.coverB64 = coverB64;
    }
    if (seatCount != null && seatCount != room.seatCount) {
      room.seatCount = seatCount;
      final needed = seatCount + 1;
      if (room.seats.length < needed) {
        for (int i = room.seats.length; i < needed; i++) {
          room.seats.add(RoomSeat(index: i));
        }
      } else if (room.seats.length > needed) {
        room.seats = room.seats.sublist(0, needed);
      }
    }

    unawaited(() async {
      if (coverB64 != null && coverB64.isNotEmpty) {
        try {
          final raw = coverB64.contains(',') ? coverB64.split(',').last : coverB64;
          final uploaded = await cloud.uploadMedia(
            key: 'users/${user.uid}/rooms/${room.id}/photo.jpg',
            bytes: base64Decode(raw),
          );
          if (uploaded != null) room.photoUrl = uploaded;
        } catch (_) {}
      }
      await cloud.postRoomAction(room.id, 'wallpaper', {
        'themeIndex': room.themeIndex,
        'wallpaperUrl': room.wallpaperUrl,
        'wallpaperMediaType': room.wallpaperMediaType,
        'title': room.title,
        'announcement': room.announcement,
        'photoUrl': room.photoUrl,
      });
    }());
    notifyListeners();
  }

  void clearRoomChat(VoiceRoom room) {
    if (!canModerate(room)) return;
    room.messages.clear();
    notifyListeners();
  }

  void toggleRoomMute(VoiceRoom room) {
    if (!canModerate(room)) return;
    room.isRoomMuted = !room.isRoomMuted;
    notifyListeners();
  }

  Future<void> addCoins(int amount) async {
    user.coins += amount;
    await _saveProfile();
    unawaited(_syncProfileToCloud());
    notifyListeners();
  }

  Future<String?> buyOrEquipStoreItem(StoreItem item) async {
    final owned = user.ownedItemIds.contains(item.id);
    if (!owned) {
      if (user.coins < item.price) {
        return 'Coins kam hain! (${item.price} coins chahiye)';
      }
      user.coins -= item.price;
      user.ownedItemIds.add(item.id);
    }
    switch (item.category) {
      case StoreCategory.frame:
        final unequip = user.activeFrameId == item.id && owned;
        user.activeFrameId = unequip ? null : item.id;
        user.activeFrameUrl = unequip ? null : item.url;
        _syncUserAvatarAcrossRooms();
        break;
      case StoreCategory.entry:
        final unequip = user.activeEntryId == item.id && owned;
        user.activeEntryId = unequip ? null : item.id;
        user.activeEntryUrl = unequip ? null : item.url;
        break;
      case StoreCategory.bubble:
        final unequip = user.activeBubbleId == item.id && owned;
        user.activeBubbleId = unequip ? null : item.id;
        user.activeBubbleUrl = unequip ? null : item.url;
        break;
      case StoreCategory.vipBadge:
        final unequip = user.activeVipBadgeId == item.id && owned;
        user.activeVipBadgeId = unequip ? null : item.id;
        user.activeVipBadgeUrl = unequip ? null : item.url;
        break;
      case StoreCategory.wallpaper:
        if (activeRoom != null && canModerate(activeRoom!)) {
          updateRoomSettings(
            activeRoom!,
            wallpaperUrl: item.url,
            wallpaperMediaType: item.mediaType,
          );
        }
        break;
      case StoreCategory.gift:
        break;
    }
    await _saveProfile();
    unawaited(_syncProfileToCloud());
    notifyListeners();
    return null;
  }

  void _syncUserAvatarAcrossRooms() {
    for (final r in rooms) {
      r.memberProfiles[user.uid] = user;
      if (r.hostUid == user.uid && r.isMine) {
        r.hostName = user.name;
      }
      for (final s in r.seats) {
        if (s.occupantName == user.name || s.occupantUid == user.uid) {
          s.occupantPhotoB64 = user.photoB64;
          s.occupantPhotoUrl = user.photoUrl;
          s.frameId = user.activeFrameId;
          s.frameUrl = user.activeFrameUrl;
        }
      }
    }
  }

  Future<void> updateProfile({
    String? name,
    String? bio,
    String? gender,
    String? photoB64,
    bool clearPhoto = false,
    String? coverB64,
    bool clearCover = false,
  }) async {
    final oldName = user.name;
    if (name != null && name.trim().isNotEmpty) {
      user.name = name.trim();
    }
    if (bio != null) user.bio = bio.trim();
    if (gender != null) user.gender = gender;

    if (clearPhoto) {
      user.photoB64 = null;
      user.photoUrl = null;
    } else if (photoB64 != null && photoB64.isNotEmpty) {
      user.photoB64 = photoB64;
      try {
        final raw = photoB64.contains(',') ? photoB64.split(',').last : photoB64;
        final uploaded = await cloud.uploadMedia(
          key: 'users/${user.uid}/profile/avatar_${DateTime.now().millisecondsSinceEpoch}.jpg',
          bytes: base64Decode(raw),
        );
        if (uploaded != null) user.photoUrl = uploaded;
      } catch (_) {}
    }

    if (clearCover) {
      user.coverB64 = null;
      user.coverUrl = null;
    } else if (coverB64 != null && coverB64.isNotEmpty) {
      user.coverB64 = coverB64;
      try {
        final raw = coverB64.contains(',') ? coverB64.split(',').last : coverB64;
        final uploaded = await cloud.uploadMedia(
          key: 'users/${user.uid}/profile/cover_${DateTime.now().millisecondsSinceEpoch}.jpg',
          bytes: base64Decode(raw),
        );
        if (uploaded != null) user.coverUrl = uploaded;
      } catch (_) {}
    }

    if (oldName != user.name) {
      for (final r in rooms) {
        if (r.hostName == oldName) r.hostName = user.name;
        r.memberNames =
            r.memberNames.map((n) => n == oldName ? user.name : n).toList();
        r.adminNames =
            r.adminNames.map((n) => n == oldName ? user.name : n).toList();
        for (final s in r.seats) {
          if (s.occupantName == oldName) s.occupantName = user.name;
        }
      }
    }
    _syncUserAvatarAcrossRooms();
    await _saveProfile();
    unawaited(_syncProfileToCloud());
    notifyListeners();
  }

  void toggleFollow(String name) {
    if (followedUsers.contains(name)) {
      followedUsers.remove(name);
      if (user.following > 0) user.following--;
    } else {
      followedUsers.add(name);
      user.following++;
    }
    unawaited(_saveProfile());
    unawaited(_syncProfileToCloud());
    notifyListeners();
  }

  void setRelationship(String slot, String? partner) {
    if (partner == null || partner.trim().isEmpty) {
      user.relationships.remove(slot);
    } else {
      user.relationships[slot] = partner.trim();
    }
    unawaited(_saveProfile());
    unawaited(_syncProfileToCloud());
    notifyListeners();
  }

  Future<void> createMoment({required String caption, String? imageB64}) async {
    if (caption.trim().isEmpty && imageB64 == null) return;
    final id = 'p_${DateTime.now().microsecondsSinceEpoch}';
    String? mediaUrl;
    if (imageB64 != null && imageB64.isNotEmpty) {
      try {
        final raw = imageB64.contains(',') ? imageB64.split(',').last : imageB64;
        mediaUrl = await cloud.uploadMedia(
          key: 'moments/${user.uid}_$id.jpg',
          bytes: base64Decode(raw),
        );
      } catch (_) {}
    }
    moments.insert(
      0,
      MomentPost(
        id: id,
        authorUid: user.uid,
        authorName: user.name,
        authorGender: user.gender,
        authorPhotoUrl: user.photoUrl,
        authorFrameUrl: user.activeFrameUrl,
        caption: caption.trim(),
        imageB64: imageB64,
        mediaUrl: mediaUrl,
        timeLabel: 'Abhi',
      ),
    );
    notifyListeners();

    await cloud.createMoment({
      'id': id,
      'authorUid': user.uid,
      'authorName': user.name,
      'authorPhotoUrl': user.photoUrl,
      'authorFrameId': user.activeFrameId,
      'caption': caption.trim(),
      'mediaUrl': mediaUrl,
    });
  }

  void toggleLikeMoment(MomentPost post) {
    post.likedByMe = !post.likedByMe;
    post.likes += post.likedByMe ? 1 : -1;
    unawaited(cloud.toggleLikeMoment(post.id, user.uid));
    notifyListeners();
  }

  void addMomentComment(MomentPost post, String text) {
    final t = text.trim();
    if (t.isEmpty) return;
    post.comments.add('${user.name}: $t');
    notifyListeners();
  }

  String? giftMoment(MomentPost post, int cost) {
    if (user.coins < cost) return 'Coins kam hain!';
    user.coins -= cost;
    user.sendingXp += cost;
    post.giftCount++;
    unawaited(_saveProfile());
    unawaited(_syncProfileToCloud());
    notifyListeners();
    return null;
  }

  DirectChat openDirectChat(String peerName, {String peerUid = '', String? peerPhotoUrl}) {
    var existing = chats.where((c) => c.peerName == peerName).toList();
    if (existing.isEmpty) {
      final created = DirectChat(
        peerUid: peerUid,
        peerName: peerName,
        peerPhotoUrl: peerPhotoUrl,
        messages: [],
      );
      chats.insert(0, created);
      activeDmPeer = peerName;
      notifyListeners();
      return created;
    }
    activeDmPeer = peerName;
    notifyListeners();
    return existing.first;
  }

  void closeDirectChat() {
    activeDmPeer = null;
    notifyListeners();
  }

  void sendDirectMessage(String peerName, String text) {
    final t = text.trim();
    if (t.isEmpty) return;
    final chat = chats.firstWhere(
      (c) => c.peerName == peerName,
      orElse: () {
        final created = DirectChat(peerName: peerName, messages: []);
        chats.insert(0, created);
        return created;
      },
    );
    chat.messages.add(DirectMessage(from: user.name, text: t, time: 'Abhi'));
    if (chat.peerUid.isNotEmpty) {
      unawaited(
        cloud.sendDm(
          fromUid: user.uid,
          fromName: user.name,
          toUid: chat.peerUid,
          text: t,
        ),
      );
    }
    notifyListeners();
  }

  bool handleHardwareBack(void Function(String msg) showToast) {
    if (activeRoom != null) {
      unawaited(leaveActiveRoom());
      return false;
    }
    if (activeDmPeer != null) {
      closeDirectChat();
      return false;
    }
    if (isSignedIn && currentTab != NavTab.home) {
      if (tabHistory.length > 1) {
        tabHistory.removeLast();
        currentTab = tabHistory.last;
      } else {
        currentTab = NavTab.home;
        tabHistory
          ..clear()
          ..add(NavTab.home);
      }
      notifyListeners();
      return false;
    }
    if (!backExitEnabled) {
      return false;
    }
    final now = DateTime.now();
    if (_lastHomeBackAt != null &&
        now.difference(_lastHomeBackAt!) <= const Duration(milliseconds: 2000)) {
      _lastHomeBackAt = null;
      return true;
    }
    _lastHomeBackAt = now;
    showToast('Bahar jaane ke liye dubara Back dabayein');
    return false;
  }

  @override
  void notifyListeners() {
    if (_disposed) return;
    super.notifyListeners();
  }

  @override
  void dispose() {
    _disposed = true;
    _giftTimer?.cancel();
    _entryTimer?.cancel();
    _disconnectRoomRealtime();
    unawaited(agora.dispose());
    super.dispose();
  }
}
