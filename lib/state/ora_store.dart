import 'dart:async';
import 'dart:convert';
import 'dart:math';

import 'package:firebase_auth/firebase_auth.dart';
import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:google_sign_in/google_sign_in.dart';
import 'package:shared_preferences/shared_preferences.dart';

import '../models/ora_models.dart';

class OraStore extends ChangeNotifier {
  static const String _kAuth = 'ora_auth_v1';
  static const String _kProfile = 'ora_profile_v1';
  static const String _kDark = 'ora_dark_v1';
  static const String _kBackConfirm = 'ora_back_confirm_v1';

  static const String _googleWebClientId = String.fromEnvironment(
    'GOOGLE_WEB_CLIENT_ID',
  );

  bool initialized = false;
  bool firebaseReady = false;
  String? firebaseInitError;
  bool authBusy = false;
  bool isSignedIn = false;
  bool isDark = true;
  bool backExitEnabled = true;

  NavTab currentTab = NavTab.home;
  final List<NavTab> tabHistory = [NavTab.home];

  VoiceRoom? activeRoom;
  VoiceRoom? minimizedRoom;
  bool micMuted = false;
  bool speakerMuted = false;
  GiftBannerEvent? activeGiftBanner;
  Timer? _giftTimer;
  Timer? _speakTimer;
  DateTime? _lastHomeBackAt;

  String homeCategory = 'All';
  String homeQuery = '';
  String messageFilter = 'All';
  String messageQuery = '';
  String? activeDmPeer;

  UserProfile user = UserProfile(uid: '1001', name: 'Aap');

  final List<VoiceRoom> rooms = [];
  final List<MomentPost> moments = [];
  final List<DirectChat> chats = [];
  final Set<String> followedUsers = {'Priya'};
  final Set<String> joinedRoomIds = {};

  static const List<GiftSpec> gifts = [
    GiftSpec(
      id: 'rose',
      name: 'Gulab',
      price: 10,
      emoji: '🌹',
      accentValue: 0xFFEC4899,
    ),
    GiftSpec(
      id: 'choco',
      name: 'Chocolate',
      price: 25,
      emoji: '🍫',
      accentValue: 0xFFD97706,
    ),
    GiftSpec(
      id: 'ring',
      name: 'Diamond Ring',
      price: 50,
      emoji: '💍',
      accentValue: 0xFF38BDF8,
    ),
    GiftSpec(
      id: 'car',
      name: 'Royal Car',
      price: 120,
      emoji: '🏎️',
      accentValue: 0xFF8B5CF6,
    ),
    GiftSpec(
      id: 'crown',
      name: 'Ora Crown',
      price: 250,
      emoji: '👑',
      accentValue: 0xFFF59E0B,
    ),
  ];

  static const List<StoreItem> storeItems = [
    StoreItem(
      id: 'frame_royal_gold',
      category: StoreCategory.frame,
      name: 'Royal Gold Crown',
      price: 0,
      tag: 'Default',
      primaryColorValue: 0xFFF59E0B,
      secondaryColorValue: 0xFF8B5CF6,
    ),
    StoreItem(
      id: 'frame_amethyst_wing',
      category: StoreCategory.frame,
      name: 'Amethyst Wings',
      price: 150,
      tag: 'VIP 1',
      primaryColorValue: 0xFFA855F7,
      secondaryColorValue: 0xFFEC4899,
    ),
    StoreItem(
      id: 'frame_imperial_halo',
      category: StoreCategory.frame,
      name: 'Imperial Sun Halo',
      price: 300,
      tag: 'VIP 2',
      primaryColorValue: 0xFFFBBF24,
      secondaryColorValue: 0xFFF43F5E,
    ),
    StoreItem(
      id: 'frame_sapphire_aura',
      category: StoreCategory.frame,
      name: 'Sapphire Aura',
      price: 450,
      tag: 'VIP 3',
      primaryColorValue: 0xFF38BDF8,
      secondaryColorValue: 0xFF6366F1,
    ),
    StoreItem(
      id: 'entry_royal_pulse',
      category: StoreCategory.entry,
      name: 'Royal Crown Entry',
      price: 280,
      tag: 'Entry',
      primaryColorValue: 0xFF9333EA,
      secondaryColorValue: 0xFFF59E0B,
    ),
    StoreItem(
      id: 'entry_starlight',
      category: StoreCategory.entry,
      name: 'Starlight Carpet',
      price: 420,
      tag: 'VIP 2',
      primaryColorValue: 0xFFEC4899,
      secondaryColorValue: 0xFF6366F1,
    ),
    StoreItem(
      id: 'bubble_velvet',
      category: StoreCategory.bubble,
      name: 'Velvet Purple Bubble',
      price: 120,
      tag: 'Chat',
      primaryColorValue: 0xFF7C3AED,
      secondaryColorValue: 0xFFEC4899,
    ),
    StoreItem(
      id: 'bubble_gold',
      category: StoreCategory.bubble,
      name: 'Golden VIP Bubble',
      price: 220,
      tag: 'VIP',
      primaryColorValue: 0xFFD97706,
      secondaryColorValue: 0xFFF59E0B,
    ),
  ];

  Future<void> init({
    bool firebaseReady = false,
    String? firebaseInitError,
  }) async {
    this.firebaseReady = firebaseReady;
    this.firebaseInitError = firebaseInitError;
    _seedInitialData();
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
          coins: (m['coins'] as int?) ?? 500,
          diamonds: (m['diamonds'] as int?) ?? 50,
          vipLevel: (m['vipLevel'] as int?) ?? 1,
          sendingXp: (m['sendingXp'] as int?) ?? 0,
          activeFrameId: m['activeFrameId'] as String?,
          activeEntryId: m['activeEntryId'] as String?,
          activeBubbleId: m['activeBubbleId'] as String?,
          followers: (m['followers'] as int?) ?? 18,
          following: (m['following'] as int?) ?? 12,
          friends: (m['friends'] as int?) ?? 6,
          ownedItemIds:
              List<String>.from((m['ownedItemIds'] as List?) ?? ['frame_royal_gold']),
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
          if ((fbUser.displayName ?? '').trim().isNotEmpty) {
            user.name = fbUser.displayName!.trim();
          }
          if ((fbUser.email ?? '').trim().isNotEmpty) {
            user.email = fbUser.email!.trim();
          }
          if ((fbUser.photoURL ?? '').trim().isNotEmpty) {
            user.photoUrl = fbUser.photoURL!.trim();
          }
        }
      } catch (_) {}
    }

    _syncSpeakingSimulation();
    initialized = true;
    notifyListeners();
  }

  void _seedInitialData() {
    List<RoomSeat> makeSeats(int count, List<String?> prefill) {
      return List.generate(count, (i) {
        final occ = i < prefill.length ? prefill[i] : null;
        return RoomSeat(
          index: i,
          occupantName: occ,
          frameId: i == 0 ? 'frame_royal_gold' : null,
          isSpeaking: occ != null && i <= 1,
        );
      });
    }

    rooms
      ..clear()
      ..addAll([
        VoiceRoom(
          id: '100001',
          title: 'Ora Royal Mehfil',
          hostName: 'Priya',
          category: 'Music',
          language: 'Hindi',
          announcement: 'Ora Live mein swagat hai! Pyar se baatein karein.',
          seatCount: 8,
          themeIndex: 1,
          seats: makeSeats(9, ['Priya', 'Ravi', 'Neha', null, 'Aman']),
          messages: [
            RoomMessage(
              id: 'm1',
              senderName: 'System',
              text: 'Ora Live voice room mein swagat hai ✨',
              isSystem: true,
            ),
            RoomMessage(
              id: 'm2',
              senderName: 'Priya',
              text: 'Sab log mic on karke join karein 🎙️',
            ),
            RoomMessage(
              id: 'm3',
              senderName: 'Ravi',
              text: 'Namaste sabko!',
            ),
          ],
          memberNames: ['Priya', 'Ravi', 'Neha', 'Aman'],
        ),
        VoiceRoom(
          id: '100002',
          title: 'Sham Ki Chai & Shayari',
          hostName: 'Aarav',
          category: 'Poetry',
          language: 'Urdu',
          announcement: 'Shaam ke alfaaz aur dil ki baatein.',
          seatCount: 8,
          themeIndex: 4,
          seats: makeSeats(9, ['Aarav', 'Simran']),
          messages: [
            RoomMessage(
              id: 'm4',
              senderName: 'Aarav',
              text: 'Aaj ki shayari kis ke naam?',
            ),
          ],
          memberNames: ['Aarav', 'Simran'],
        ),
        VoiceRoom(
          id: '100003',
          title: 'Late Night Adda',
          hostName: 'Zoya',
          category: 'Dosti',
          language: 'Hindi',
          announcement: 'Naye dost banayein aur chill karein.',
          seatCount: 12,
          themeIndex: 2,
          seats: makeSeats(13, ['Zoya', 'Kabir', null, 'Meera']),
          messages: [
            RoomMessage(
              id: 'm5',
              senderName: 'Zoya',
              text: 'Kaise ho sab dost?',
            ),
          ],
          memberNames: ['Zoya', 'Kabir', 'Meera'],
        ),
        VoiceRoom(
          id: '100004',
          title: 'VIP Lounge (PIN 1234)',
          hostName: 'Kabir',
          category: 'Gaming',
          language: 'English',
          announcement: 'Private lounge for squad.',
          pin: '1234',
          seatCount: 8,
          themeIndex: 3,
          seats: makeSeats(9, ['Kabir']),
          messages: [],
          memberNames: ['Kabir'],
        ),
      ]);

    moments
      ..clear()
      ..addAll([
        MomentPost(
          id: 'p1',
          authorName: 'Priya',
          authorGender: 'f',
          caption: 'Aaj raat 9 baje Ora Royal Mehfil mein live singing session 🎶✨',
          likes: 24,
          giftCount: 3,
          comments: ['Zaroor aayenge!', 'Awesome voice 🔥'],
          timeLabel: '12m pehle',
        ),
        MomentPost(
          id: 'p2',
          authorName: 'Ravi',
          authorGender: 'm',
          caption: 'Naya Royal Gold Crown frame liya Store se, kaisa lag raha hai? 👑',
          likes: 19,
          giftCount: 2,
          comments: ['Ekdam royal look!'],
          timeLabel: '45m pehle',
        ),
      ]);

    chats
      ..clear()
      ..addAll([
        DirectChat(
          peerName: 'Ora Live Team',
          gender: 'f',
          isOnline: true,
          messages: [
            DirectMessage(
              from: 'Ora Live Team',
              text: 'Ora Live mein aapka swagat hai! Apna voice room banayein.',
              time: 'Abhi',
            ),
          ],
        ),
        DirectChat(
          peerName: 'Priya',
          gender: 'f',
          isOnline: true,
          messages: [
            DirectMessage(
              from: 'Priya',
              text: 'Namaste! Room mein seat par aao 😊',
              time: '5m',
            ),
          ],
        ),
        DirectChat(
          peerName: 'Ravi',
          gender: 'm',
          isOnline: false,
          messages: [
            DirectMessage(
              from: 'Ravi',
              text: 'Aaj shayari room mein milte hain!',
              time: '1h',
            ),
          ],
        ),
        DirectChat(
          peerName: 'Neha',
          gender: 'f',
          isOnline: true,
          messages: [
            DirectMessage(
              from: 'Neha',
              text: 'Hi! Voice chat par aayein.',
              time: '2h',
            ),
          ],
        ),
      ]);
  }

  void _syncSpeakingSimulation() {
    _speakTimer?.cancel();
    final rng = Random();
    _speakTimer = Timer.periodic(const Duration(milliseconds: 1100), (_) {
      final r = activeRoom ?? minimizedRoom;
      if (r == null) return;
      bool changed = false;
      for (final s in r.seats) {
        if (!s.isOccupied) {
          if (s.isSpeaking) {
            s.isSpeaking = false;
            changed = true;
          }
          continue;
        }
        if (s.occupantName == user.name) {
          final want = !micMuted && !r.isRoomMuted && rng.nextBool();
          if (s.isSpeaking != want) {
            s.isSpeaking = want;
            changed = true;
          }
        } else {
          final want = !s.isMuted && !r.isRoomMuted && rng.nextInt(10) < 6;
          if (s.isSpeaking != want) {
            s.isSpeaking = want;
            changed = true;
          }
        }
      }
      if (changed) notifyListeners();
    });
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
        'coins': user.coins,
        'diamonds': user.diamonds,
        'vipLevel': user.vipLevel,
        'sendingXp': user.sendingXp,
        'activeFrameId': user.activeFrameId,
        'activeEntryId': user.activeEntryId,
        'activeBubbleId': user.activeBubbleId,
        'followers': user.followers,
        'following': user.following,
        'friends': user.friends,
        'ownedItemIds': user.ownedItemIds,
        'relationships': user.relationships,
      }),
    );
  }

  Future<void> signIn({
    required String name,
    String email = '',
    String? photoUrl,
  }) async {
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
    await _saveProfile();
    notifyListeners();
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
      await signIn(
        name: cleanName,
        email: cred.user?.email ?? cleanEmail,
        photoUrl: cred.user?.photoURL,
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
      return 'Firebase config (google-services.json) link hone par password reset email jayega.';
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
    leaveActiveRoom();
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
    _appendRoomMsg(
      room,
      RoomMessage(
        id: 'sys_${DateTime.now().microsecondsSinceEpoch}',
        senderName: 'System',
        text: '${user.name} room mein join hue',
        isSystem: true,
      ),
    );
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

  void leaveActiveRoom() {
    final r = activeRoom;
    if (r != null) {
      _removeUserFromSeats(r);
      activeRoom = null;
    }
    activeGiftBanner = null;
    notifyListeners();
  }

  void closeMinimizedRoom() {
    final r = minimizedRoom;
    if (r != null) {
      _removeUserFromSeats(r);
      minimizedRoom = null;
    }
    notifyListeners();
  }

  void _removeUserFromSeats(VoiceRoom room) {
    for (final s in room.seats) {
      if (s.occupantName == user.name) {
        s.occupantName = null;
        s.occupantPhotoB64 = null;
        s.frameId = null;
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
    final id = (100005 + rooms.length).toString();
    final total = seatCount + 1; // index 0 = Host seat + 8 or 12 guest seats
    final seats = List.generate(
      total,
      (i) => RoomSeat(
        index: i,
        occupantName: i == 0 ? user.name : null,
        occupantPhotoB64: i == 0 ? user.photoB64 : null,
        frameId: i == 0 ? user.activeFrameId : null,
      ),
    );
    final room = VoiceRoom(
      id: id,
      title: title.trim(),
      hostName: user.name,
      category: category,
      language: 'Hindi',
      announcement: 'Ora Live mein swagat hai!',
      pin: pin.trim(),
      seatCount: seatCount,
      themeIndex: 0,
      coverB64: coverB64,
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
      memberNames: [user.name],
    );
    rooms.insert(0, room);
    enterRoom(room);
    return room;
  }

  bool canModerate(VoiceRoom room) =>
      room.isMine ||
      room.hostName == user.name ||
      room.adminNames.contains(user.name);

  String? tapSeat(VoiceRoom room, int seatIndex) {
    final seat = room.seats[seatIndex];
    if (seat.isLocked) {
      return 'Yeh seat lock hai.';
    }
    if (seatIndex == 0 && !room.isMine && seat.occupantName == null) {
      return 'Yeh seat sirf Host ke liye hai.';
    }
    if (seat.isOccupied) {
      return null; // Caller opens user profile popup
    }
    _removeUserFromSeats(room);
    seat.occupantName = user.name;
    seat.occupantPhotoB64 = user.photoB64;
    seat.frameId = user.activeFrameId;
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
  }

  void toggleMic() {
    micMuted = !micMuted;
    final r = activeRoom ?? minimizedRoom;
    if (r != null) {
      for (final s in r.seats) {
        if (s.occupantName == user.name) {
          s.isMuted = micMuted;
          if (micMuted) s.isSpeaking = false;
        }
      }
    }
    notifyListeners();
  }

  void toggleSpeaker() {
    speakerMuted = !speakerMuted;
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
    _appendRoomMsg(
      room,
      RoomMessage(
        id: 'msg_${DateTime.now().microsecondsSinceEpoch}',
        senderName: user.name,
        text: t,
        bubbleId: user.activeBubbleId,
      ),
    );
    notifyListeners();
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
    user.diamonds += max(1, gift.price ~/ 5);
    _appendRoomMsg(
      room,
      RoomMessage(
        id: 'gf_${DateTime.now().microsecondsSinceEpoch}',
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
      ),
    );
    _saveProfile();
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

  void toggleSeatLock(VoiceRoom room, int index) {
    if (!canModerate(room) || index < 0 || index >= room.seats.length) return;
    final seat = room.seats[index];
    seat.isLocked = !seat.isLocked;
    if (seat.isLocked) {
      seat.occupantName = null;
      seat.occupantPhotoB64 = null;
      seat.frameId = null;
      seat.isSpeaking = false;
    }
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
        s.occupantName = null;
        s.occupantPhotoB64 = null;
        s.frameId = null;
        s.isSpeaking = false;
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
        user.activeFrameId =
            user.activeFrameId == item.id && owned ? null : item.id;
        _syncUserAvatarAcrossRooms();
        break;
      case StoreCategory.entry:
        user.activeEntryId =
            user.activeEntryId == item.id && owned ? null : item.id;
        break;
      case StoreCategory.bubble:
        user.activeBubbleId =
            user.activeBubbleId == item.id && owned ? null : item.id;
        break;
    }
    await _saveProfile();
    notifyListeners();
    return null;
  }

  void _syncUserAvatarAcrossRooms() {
    for (final r in rooms) {
      if (r.hostName == user.name && r.isMine) {
        r.hostName = user.name;
      }
      for (final s in r.seats) {
        if (s.occupantName == user.name) {
          s.occupantPhotoB64 = user.photoB64;
          s.frameId = user.activeFrameId;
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
    } else if (photoB64 != null) {
      user.photoB64 = photoB64;
    }
    if (clearCover) {
      user.coverB64 = null;
    } else if (coverB64 != null) {
      user.coverB64 = coverB64;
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
    _saveProfile();
    notifyListeners();
  }

  void setRelationship(String slot, String? partner) {
    if (partner == null || partner.trim().isEmpty) {
      user.relationships.remove(slot);
    } else {
      user.relationships[slot] = partner.trim();
    }
    _saveProfile();
    notifyListeners();
  }

  void createMoment({required String caption, String? imageB64}) {
    if (caption.trim().isEmpty && imageB64 == null) return;
    moments.insert(
      0,
      MomentPost(
        id: 'p_${DateTime.now().microsecondsSinceEpoch}',
        authorName: user.name,
        authorGender: user.gender,
        caption: caption.trim(),
        imageB64: imageB64,
        timeLabel: 'Abhi',
      ),
    );
    notifyListeners();
  }

  void toggleLikeMoment(MomentPost post) {
    post.likedByMe = !post.likedByMe;
    post.likes += post.likedByMe ? 1 : -1;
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
    _saveProfile();
    notifyListeners();
    return null;
  }

  DirectChat openDirectChat(String peerName) {
    var existing = chats.where((c) => c.peerName == peerName).toList();
    if (existing.isEmpty) {
      final created = DirectChat(
        peerName: peerName,
        gender: 'f',
        isOnline: true,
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
        final created = DirectChat(peerName: peerName, gender: 'f', messages: []);
        chats.insert(0, created);
        return created;
      },
    );
    chat.messages.add(DirectMessage(from: user.name, text: t, time: 'Abhi'));
    notifyListeners();
  }

  /// Centralized back button handler across Room, DM, Tabs, and Home double-tap exit.
  /// Returns `true` if back press should exit the app.
  bool handleHardwareBack(void Function(String msg) showToast) {
    if (activeRoom != null) {
      leaveActiveRoom();
      return false;
    }
    if (currentTab == NavTab.messages && activeDmPeer != null) {
      activeDmPeer = null;
      notifyListeners();
      return false;
    }
    if (tabHistory.length > 1) {
      tabHistory.removeLast();
      currentTab = tabHistory.last;
      notifyListeners();
      return false;
    }
    if (currentTab != NavTab.home) {
      currentTab = NavTab.home;
      tabHistory
        ..clear()
        ..add(NavTab.home);
      notifyListeners();
      return false;
    }
    if (!backExitEnabled) {
      return true;
    }
    final now = DateTime.now();
    if (_lastHomeBackAt != null &&
        now.difference(_lastHomeBackAt!).inMilliseconds <= 2000) {
      _lastHomeBackAt = null;
      return true;
    }
    _lastHomeBackAt = now;
    showToast('App band karne ke liye dobara Back dabayein');
    return false;
  }

  @override
  void dispose() {
    _giftTimer?.cancel();
    _speakTimer?.cancel();
    super.dispose();
  }
}
