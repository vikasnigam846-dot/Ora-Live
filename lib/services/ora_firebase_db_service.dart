import 'package:firebase_core/firebase_core.dart';
import 'package:firebase_database/firebase_database.dart';

import '../models/ora_models.dart';
import 'ora_cloud_service.dart';

class OraResolvedIdentity {
  final String uid;
  final String? roomId;
  final UserProfile? user;

  const OraResolvedIdentity({
    required this.uid,
    this.roomId,
    this.user,
  });
}

class OraFirebaseDbService {
  DatabaseReference get _root => FirebaseDatabase.instance.ref();

  bool get isAvailable {
    try {
      return Firebase.apps.isNotEmpty;
    } catch (_) {
      return false;
    }
  }

  static dynamic _normalize(dynamic v) {
    if (v is Map) {
      return v.map((k, val) => MapEntry(k.toString(), _normalize(val)));
    }
    if (v is List) {
      return v.map(_normalize).toList();
    }
    return v;
  }

  static Map<String, dynamic>? _asMap(dynamic v) {
    final norm = _normalize(v);
    if (norm is Map<String, dynamic>) return norm;
    return null;
  }

  Future<String> _allocateSeq(String counterName, int startAt) async {
    final ref = _root.child('counters/$counterName');
    final res = await ref.runTransaction((cur) {
      final existing = (cur as num?)?.toInt();
      final next = (existing == null || existing < startAt - 1)
          ? startAt
          : existing + 1;
      return Transaction.success(next);
    });
    final val = (res.snapshot.value as num?)?.toInt() ?? startAt;
    return (val < startAt ? startAt : val).toString();
  }

  Future<OraResolvedIdentity?> resolveOrCreateUser({
    required String fbUid,
    required String name,
    String email = '',
    String? photoUrl,
  }) async {
    if (!isAvailable || fbUid.trim().isEmpty) return null;
    try {
      final authRef = _root.child('authUsers/$fbUid');
      final authSnap = await authRef.get();
      final authMap = _asMap(authSnap.value);
      String? uid = authMap?['uid']?.toString();
      String? roomId = authMap?['roomId']?.toString();

      if (uid == null || (int.tryParse(uid) ?? 0) < 10000) {
        // Check if a user record with fbUid already exists before allocating
        final qSnap = await _root
            .child('users')
            .orderByChild('fbUid')
            .equalTo(fbUid)
            .limitToFirst(1)
            .get();
        final qMap = _asMap(qSnap.value);
        if (qMap != null && qMap.isNotEmpty) {
          uid = qMap.keys.first;
          final uData = _asMap(qMap.values.first);
          roomId ??= uData?['roomId']?.toString();
        }
      }

      if (uid == null || (int.tryParse(uid) ?? 0) < 10000) {
        uid = await _allocateSeq('nextUid', 10000);
      }

      await authRef.update({
        'uid': uid,
        if (roomId != null && roomId.isNotEmpty) 'roomId': roomId,
        if (email.isNotEmpty) 'email': email,
        'updatedAt': DateTime.now().millisecondsSinceEpoch,
      });

      final existingUser = await fetchUser(uid);
      if (existingUser == null) {
        final created = UserProfile(
          uid: uid,
          name: name.trim().isEmpty ? 'Ora User' : name.trim(),
          email: email.trim(),
          photoUrl: photoUrl,
          coins: 500,
          vipLevel: 0,
          noblePoints: 0,
        );
        await syncUser(created, fbUid: fbUid, roomId: roomId);
        return OraResolvedIdentity(uid: uid, roomId: roomId, user: created);
      }
      if (roomId == null || roomId.isEmpty) {
        final uSnap = await _root.child('users/$uid/roomId').get();
        final rVal = uSnap.value?.toString();
        if (rVal != null && (int.tryParse(rVal) ?? 0) >= 100000) {
          roomId = rVal;
          await authRef.update({'roomId': roomId});
        }
      }
      return OraResolvedIdentity(uid: uid, roomId: roomId, user: existingUser);
    } catch (_) {
      return null;
    }
  }

  Map<String, dynamic> _userPayload(
    UserProfile u, {
    String? fbUid,
    String? roomId,
  }) =>
      {
        'uid': u.uid,
        if (fbUid != null && fbUid.isNotEmpty) 'fbUid': fbUid,
        if (roomId != null && roomId.isNotEmpty) 'roomId': roomId,
        'name': u.name,
        'email': u.email,
        'bio': u.bio,
        'gender': u.gender,
        'photoUrl': u.photoUrl,
        'coverUrl': u.coverUrl,
        'coins': u.coins,
        'diamonds': u.diamonds,
        'vipLevel': u.vipLevel,
        'noblePoints': u.noblePoints,
        'sendingXp': u.sendingXp,
        'familyName': u.familyName,
        'hideVipBadge': u.hideVipBadge,
        'showEntryAnnouncement': u.showEntryAnnouncement,
        'lastVipBonusDay': u.lastVipBonusDay,
        'activeFrameId': u.activeFrameId,
        'activeFrameUrl': u.activeFrameUrl,
        'activeEntryId': u.activeEntryId,
        'activeEntryUrl': u.activeEntryUrl,
        'activeBubbleId': u.activeBubbleId,
        'activeBubbleUrl': u.activeBubbleUrl,
        'activeVipBadgeId': u.activeVipBadgeId,
        'activeVipBadgeUrl': u.activeVipBadgeUrl,
        'followers': u.followers,
        'following': u.following,
        'friends': u.friends,
        'ownedItemIds': u.ownedItemIds,
        'relationships': u.relationships,
        'receivedGifts': u.receivedGifts,
        'topGifters': u.topGifters,
        'updatedAt': DateTime.now().millisecondsSinceEpoch,
      };

  Future<void> syncUser(
    UserProfile u, {
    String? fbUid,
    String? roomId,
  }) async {
    if (!isAvailable || u.uid.isEmpty) return;
    try {
      await _root.child('users/${u.uid}').update(
            _userPayload(u, fbUid: fbUid, roomId: roomId),
          );
    } catch (_) {}
  }

  Future<void> recordGiftForUser({
    required String targetUid,
    required String giftId,
    required String fromName,
    required int price,
  }) async {
    if (!isAvailable || targetUid.isEmpty) return;
    try {
      final ref = _root.child('users/$targetUid');
      await ref.child('receivedGifts/$giftId').runTransaction((cur) {
        final prev = (cur as num?)?.toInt() ?? 0;
        return Transaction.success(prev + 1);
      });
      final safeKey = fromName.replaceAll(RegExp(r'[.#$\[\]/]'), '_');
      if (safeKey.isNotEmpty) {
        await ref.child('topGifters/$safeKey').runTransaction((cur) {
          final prev = (cur as num?)?.toInt() ?? 0;
          return Transaction.success(prev + price);
        });
      }
      await ref.child('diamonds').runTransaction((cur) {
        final prev = (cur as num?)?.toInt() ?? 0;
        final gain = price > 5 ? price ~/ 5 : 1;
        return Transaction.success(prev + gain);
      });
    } catch (_) {}
  }

  Future<UserProfile?> fetchUser(String uid) async {
    if (!isAvailable || uid.isEmpty) return null;
    try {
      final snap = await _root.child('users/$uid').get();
      final m = _asMap(snap.value);
      if (m == null) return null;
      return UserProfile.fromCloud(m);
    } catch (_) {
      return null;
    }
  }

  Future<List<UserProfile>> fetchUsers({String query = ''}) async {
    if (!isAvailable) return [];
    try {
      final snap = await _root.child('users').limitToLast(100).get();
      final raw = _asMap(snap.value);
      if (raw == null) return [];
      final q = query.trim().toLowerCase();
      final list = <UserProfile>[];
      for (final entry in raw.values) {
        final m = _asMap(entry);
        if (m == null) continue;
        final u = UserProfile.fromCloud(m);
        if (q.isEmpty ||
            u.name.toLowerCase().contains(q) ||
            u.uid.toLowerCase().contains(q)) {
          list.add(u);
        }
      }
      return list;
    } catch (_) {
      return [];
    }
  }

  Map<String, dynamic> _liteProfile(UserProfile u) => {
        'uid': u.uid,
        'name': u.name,
        'photoUrl': u.photoUrl,
        'coverUrl': u.coverUrl,
        'bio': u.bio,
        'vipLevel': u.vipLevel,
        'noblePoints': u.noblePoints,
        'familyName': u.familyName,
        'activeFrameId': u.activeFrameId,
        'activeFrameUrl': u.activeFrameUrl,
        'activeEntryId': u.activeEntryId,
        'activeEntryUrl': u.activeEntryUrl,
        'activeBubbleId': u.activeBubbleId,
        'activeBubbleUrl': u.activeBubbleUrl,
      };

  Map<String, dynamic> _seatPayload(RoomSeat s) => {
        'index': s.index,
        'occupantUid': s.occupantUid,
        'occupantName': s.occupantName,
        'occupantPhotoUrl': s.occupantPhotoUrl,
        'frameId': s.frameId,
        'frameUrl': s.frameUrl,
        'frameMediaType': s.frameMediaType,
        'isMuted': s.isMuted,
        'isLocked': s.isLocked,
        'isSpeaking': s.isSpeaking,
      };

  Map<String, dynamic> _msgPayload(RoomMessage m) => {
        'id': m.id,
        'senderUid': m.senderUid,
        'senderName': m.senderName,
        'senderPhotoUrl': m.senderPhotoUrl,
        'text': m.text,
        'bubbleId': m.bubbleId,
        'bubbleUrl': m.bubbleUrl,
        'bubbleNineSlice': m.bubbleNineSlice?.toJson(),
        'isGift': m.isGift,
        'isSystem': m.isSystem,
        'ts': DateTime.now().millisecondsSinceEpoch,
      };

  /// Guarantees 1 permanent sequential Room ID (`100000+`) per user/account.
  Future<VoiceRoom?> createOrGetPermanentRoom({
    required UserProfile user,
    required String fbUid,
    required String title,
    required String category,
    required int seatCount,
    String pin = '',
    String? photoUrl,
  }) async {
    if (!isAvailable) return null;
    try {
      String? existingId;
      if (fbUid.isNotEmpty) {
        final authSnap = await _root.child('authUsers/$fbUid/roomId').get();
        final v = authSnap.value?.toString();
        if (v != null && (int.tryParse(v) ?? 0) >= 100000) {
          existingId = v;
        }
      }
      if (existingId == null && user.uid.isNotEmpty) {
        final uSnap = await _root.child('users/${user.uid}/roomId').get();
        final v = uSnap.value?.toString();
        if (v != null && (int.tryParse(v) ?? 0) >= 100000) {
          existingId = v;
        }
      }
      if (existingId == null && user.uid.isNotEmpty) {
        final qSnap = await _root
            .child('rooms')
            .orderByChild('hostUid')
            .equalTo(user.uid)
            .limitToFirst(1)
            .get();
        final qMap = _asMap(qSnap.value);
        if (qMap != null && qMap.isNotEmpty) {
          existingId = qMap.keys.first;
        }
      }

      if (existingId != null) {
        final rSnap = await _root.child('rooms/$existingId').get();
        final rMap = _asMap(rSnap.value);
        if (rMap != null) {
          if (fbUid.isNotEmpty) {
            await _root.child('authUsers/$fbUid').update({'roomId': existingId});
          }
          if (user.uid.isNotEmpty) {
            await _root.child('users/${user.uid}').update({'roomId': existingId});
          }
          final existing = OraCloudService.roomFromCloud(rMap);
          existing.isMine = true;
          return existing;
        }
      }

      final newId = existingId ?? await _allocateSeq('nextRoomId', 100000);
      final totalSeats = (seatCount == 12 ? 12 : 8) + 1;
      final frameUrl = user.activeFrameUrl;
      final seats = List.generate(
        totalSeats,
        (i) => _seatPayload(
          RoomSeat(
            index: i,
            occupantUid: i == 0 ? user.uid : null,
            occupantName: i == 0 ? user.name : null,
            occupantPhotoUrl: i == 0 ? user.photoUrl : null,
            frameId: i == 0 ? user.activeFrameId : null,
            frameUrl: i == 0 ? frameUrl : null,
          ),
        ),
      );
      final now = DateTime.now().millisecondsSinceEpoch;
      final payload = <String, dynamic>{
        'id': newId,
        'title': title.trim().isEmpty ? '${user.name} Room' : title.trim(),
        'hostUid': user.uid,
        if (fbUid.isNotEmpty) 'hostFbUid': fbUid,
        'hostName': user.name,
        'category': category,
        'announcement': 'Ora Live mein swagat hai!',
        'pin': pin.trim(),
        'seatCount': seatCount == 12 ? 12 : 8,
        'themeIndex': 0,
        'wallpaperUrl': null,
        'wallpaperMediaType': null,
        'photoUrl': photoUrl,
        'isRoomMuted': false,
        'seats': seats,
        'adminUids': [user.uid],
        'memberUids': [user.uid],
        'memberNames': [user.name],
        'memberProfiles': {user.uid: _liteProfile(user)},
        'messages': [
          _msgPayload(
            RoomMessage(
              id: 'sys_$now',
              senderName: 'System',
              text: '${user.name} ne apna room shuru kiya',
              isSystem: true,
            ),
          ),
        ],
        'music': {
          'title': '',
          'isPlaying': false,
          'djUid': '',
          'djName': '',
          'positionMs': 0,
          'durationMs': 0,
        },
        'updatedAt': now,
      };
      await _root.child('rooms/$newId').set(payload);
      if (fbUid.isNotEmpty) {
        await _root.child('authUsers/$fbUid').update({'roomId': newId});
      }
      if (user.uid.isNotEmpty) {
        await _root.child('users/${user.uid}').update({'roomId': newId});
      }
      final room = OraCloudService.roomFromCloud(payload);
      room.isMine = true;
      return room;
    } catch (_) {
      return null;
    }
  }

  Future<List<VoiceRoom>> fetchRooms() async {
    if (!isAvailable) return [];
    try {
      final snap = await _root.child('rooms').limitToLast(60).get();
      final raw = _asMap(snap.value);
      if (raw == null) return [];
      final rooms = <VoiceRoom>[];
      for (final val in raw.values) {
        final m = _asMap(val);
        if (m == null) continue;
        final r = OraCloudService.roomFromCloud(m);
        if (r.id.isNotEmpty) rooms.add(r);
      }
      rooms.sort((a, b) => b.id.compareTo(a.id));
      return rooms;
    } catch (_) {
      return [];
    }
  }

  Stream<Map<String, dynamic>?> watchRoomRaw(String roomId) {
    if (!isAvailable || roomId.isEmpty) return const Stream.empty();
    return _root.child('rooms/$roomId').onValue.map((ev) {
      return _asMap(ev.snapshot.value);
    });
  }

  Future<void> joinRoom({
    required VoiceRoom room,
    required UserProfile user,
    String? entryUrl,
    String? entryMediaType,
  }) async {
    if (!isAvailable) return;
    try {
      final ref = _root.child('rooms/${room.id}');
      if (!room.memberUids.contains(user.uid)) {
        room.memberUids.add(user.uid);
      }
      if (!room.memberNames.contains(user.name)) {
        room.memberNames.add(user.name);
      }
      final now = DateTime.now().millisecondsSinceEpoch;
      final patch = <String, dynamic>{
        'memberUids': room.memberUids,
        'memberNames': room.memberNames,
        'memberProfiles/${user.uid}': _liteProfile(user),
        'messages': room.messages.take(80).map(_msgPayload).toList(),
        'updatedAt': now,
      };
      if ((entryUrl != null && entryUrl.isNotEmpty) ||
          (user.vipLevel >= 1 && user.showEntryAnnouncement)) {
        patch['latestEvent'] = {
          'type': 'entry',
          'id': 'ent_${now}_${user.uid}',
          'uid': user.uid,
          'name': user.name,
          'photoUrl': user.photoUrl,
          'frameUrl': user.activeFrameUrl,
          'vipLevel': user.vipLevel,
          'mediaUrl': entryUrl,
          'mediaType': entryMediaType ?? 'image',
          'ts': now,
        };
      }
      await ref.update(patch);
    } catch (_) {}
  }

  Future<void> saveSeats(VoiceRoom room) async {
    if (!isAvailable) return;
    try {
      await _root.child('rooms/${room.id}').update({
        'seats': room.seats.map(_seatPayload).toList(),
        'memberProfiles': room.memberProfiles.map(
          (k, v) => MapEntry(k, _liteProfile(v)),
        ),
        'messages': room.messages.take(80).map(_msgPayload).toList(),
        'updatedAt': DateTime.now().millisecondsSinceEpoch,
      });
    } catch (_) {}
  }

  Future<void> saveMessages(VoiceRoom room) async {
    if (!isAvailable) return;
    try {
      await _root.child('rooms/${room.id}').update({
        'messages': room.messages.take(80).map(_msgPayload).toList(),
        'updatedAt': DateTime.now().millisecondsSinceEpoch,
      });
    } catch (_) {}
  }

  Future<void> pushGiftEvent(
    VoiceRoom room, {
    required GiftBannerEvent event,
  }) async {
    if (!isAvailable) return;
    try {
      final now = DateTime.now().millisecondsSinceEpoch;
      await _root.child('rooms/${room.id}').update({
        'latestEvent': {
          'type': 'gift',
          'id': event.id.isNotEmpty ? event.id : 'gift_$now',
          'senderName': event.fromName,
          'senderPhotoUrl': event.senderPhotoUrl,
          'recipientName': event.toName,
          'giftId': event.gift.id,
          'giftName': event.gift.name,
          'mediaUrl': event.gift.mediaUrl,
          'mediaType': event.gift.mediaType,
          'price': event.gift.price,
          'ts': now,
        },
        'messages': room.messages.take(80).map(_msgPayload).toList(),
        'updatedAt': now,
      });
    } catch (_) {}
  }

  Future<void> updateRoomSettings(VoiceRoom room) async {
    if (!isAvailable) return;
    try {
      await _root.child('rooms/${room.id}').update({
        'title': room.title,
        'category': room.category,
        'announcement': room.announcement,
        'pin': room.pin,
        'seatCount': room.seatCount,
        'themeIndex': room.themeIndex,
        'wallpaperUrl': room.wallpaperUrl,
        'wallpaperMediaType': room.wallpaperMediaType,
        'photoUrl': room.photoUrl,
        'isRoomMuted': room.isRoomMuted,
        'seats': room.seats.map(_seatPayload).toList(),
        'adminUids': room.adminNames,
        'updatedAt': DateTime.now().millisecondsSinceEpoch,
      });
    } catch (_) {}
  }

  Future<void> updateRoomMusic(String roomId, RoomMusicState m) async {
    if (!isAvailable) return;
    try {
      await _root.child('rooms/$roomId/music').set({
        'title': m.title,
        'isPlaying': m.isPlaying,
        'djUid': m.djUid,
        'djName': m.djName,
        'positionMs': m.positionMs,
        'durationMs': m.durationMs,
        'updatedAt': DateTime.now().millisecondsSinceEpoch,
      });
    } catch (_) {}
  }

  Future<List<MomentPost>> fetchMoments() async {
    if (!isAvailable) return [];
    try {
      final snap = await _root.child('moments').limitToLast(60).get();
      final raw = _asMap(snap.value);
      if (raw == null) return [];
      final list = <MomentPost>[];
      raw.forEach((k, v) {
        final m = _asMap(v);
        if (m == null) return;
        final liked = List<String>.from((m['likedUids'] as List?) ?? []);
        list.add(
          MomentPost(
            id: (m['id'] as String?) ?? k,
            authorUid: (m['authorUid'] as String?) ?? '',
            authorName: (m['authorName'] as String?) ?? 'User',
            authorPhotoUrl: m['authorPhotoUrl'] as String?,
            caption: (m['caption'] as String?) ?? '',
            mediaUrl: m['mediaUrl'] as String?,
            mediaType: (m['mediaType'] as String?) ?? 'image',
            likes: liked.isNotEmpty
                ? liked.length
                : (m['likes'] as num?)?.toInt() ?? 0,
            likedByMe: (m['likedByMe'] as bool?) ?? false,
          ),
        );
      });
      return list.reversed.toList();
    } catch (_) {
      return [];
    }
  }

  Future<void> createMoment(Map<String, dynamic> payload) async {
    if (!isAvailable) return;
    try {
      final id = (payload['id'] as String?) ??
          'mom_${DateTime.now().millisecondsSinceEpoch}';
      await _root.child('moments/$id').set({
        ...payload,
        'id': id,
        'ts': DateTime.now().millisecondsSinceEpoch,
      });
    } catch (_) {}
  }

  Future<void> toggleLikeMoment(String id, String uid) async {
    if (!isAvailable || id.isEmpty) return;
    try {
      final ref = _root.child('moments/$id/likedUids');
      final snap = await ref.get();
      final list = ((snap.value as List?) ?? []).map((e) => e.toString()).toList();
      if (list.contains(uid)) {
        list.remove(uid);
      } else {
        list.add(uid);
      }
      await ref.set(list);
    } catch (_) {}
  }

  Future<List<Map<String, dynamic>>> fetchDmThreads(String uid) async {
    if (!isAvailable || uid.isEmpty) return [];
    try {
      final snap = await _root.child('dms').get();
      final raw = _asMap(snap.value);
      if (raw == null) return [];
      final out = <Map<String, dynamic>>[];
      for (final v in raw.values) {
        final m = _asMap(v);
        if (m == null) continue;
        final parts = List<String>.from((m['participants'] as List?) ?? []);
        if (parts.contains(uid)) {
          out.add(m);
        }
      }
      return out;
    } catch (_) {
      return [];
    }
  }

  Future<void> sendDm({
    required String fromUid,
    required String fromName,
    required String toUid,
    required String text,
  }) async {
    if (!isAvailable || fromUid.isEmpty || toUid.isEmpty) return;
    try {
      final sorted = [fromUid, toUid]..sort();
      final pairId = '${sorted[0]}_${sorted[1]}';
      final ref = _root.child('dms/$pairId');
      final snap = await ref.get();
      final existing = _asMap(snap.value);
      final msgs = List<dynamic>.from((existing?['messages'] as List?) ?? []);
      msgs.add({
        'fromUid': fromUid,
        'fromName': fromName,
        'text': text,
        'ts': DateTime.now().millisecondsSinceEpoch,
      });
      await ref.set({
        'id': pairId,
        'participants': sorted,
        'updatedAt': DateTime.now().millisecondsSinceEpoch,
        'messages': msgs.length > 100 ? msgs.sublist(msgs.length - 100) : msgs,
      });
    } catch (_) {}
  }
}
