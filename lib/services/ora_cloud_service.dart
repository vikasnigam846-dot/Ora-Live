import 'dart:async';
import 'dart:convert';
import 'dart:io';
import 'dart:typed_data';

import 'package:http/http.dart' as http;

import '../models/ora_models.dart';

class AgoraTokenBundle {
  final String appId;
  final String token;
  final int uid;
  final String channel;

  const AgoraTokenBundle({
    required this.appId,
    required this.token,
    required this.uid,
    required this.channel,
  });
}

class OraCloudService {
  static const String baseUrl = String.fromEnvironment(
    'ORA_WORKER_URL',
    defaultValue: 'https://ora-live-worker.vikasnigam846.workers.dev',
  );

  final http.Client _client = http.Client();

  Uri _u(String path, [Map<String, String>? query]) {
    final uri = Uri.parse('$baseUrl$path');
    return query == null ? uri : uri.replace(queryParameters: query);
  }

  Future<Map<String, dynamic>?> _getJson(
    String path, [
    Map<String, String>? query,
  ]) async {
    try {
      final res = await _client
          .get(_u(path, query))
          .timeout(const Duration(seconds: 12));
      if (res.statusCode >= 200 && res.statusCode < 300) {
        return jsonDecode(res.body) as Map<String, dynamic>;
      }
    } catch (_) {}
    return null;
  }

  Future<Map<String, dynamic>?> _postJson(
    String path,
    Map<String, dynamic> body,
  ) async {
    try {
      final res = await _client
          .post(
            _u(path),
            headers: const {'Content-Type': 'application/json'},
            body: jsonEncode(body),
          )
          .timeout(const Duration(seconds: 12));
      if (res.body.isNotEmpty) {
        return jsonDecode(res.body) as Map<String, dynamic>;
      }
    } catch (_) {}
    return null;
  }

  Future<String?> uploadMedia({
    required String key,
    required Uint8List bytes,
    String contentType = 'image/jpeg',
  }) async {
    final res = await _postJson('/upload', {
      'key': key,
      'contentType': contentType,
      'base64': base64Encode(bytes),
    });
    if (res != null && res['ok'] == true) {
      return res['url'] as String?;
    }
    return null;
  }

  Future<List<StoreItem>> fetchCatalog({List<String> unlockIds = const []}) async {
    final q = unlockIds.isEmpty ? null : {'unlockIds': unlockIds.join(',')};
    final res = await _getJson('/catalog', q);
    if (res == null || res['ok'] != true) return [];
    final raw = (res['items'] as List?) ?? [];
    return raw
        .whereType<Map<String, dynamic>>()
        .map(StoreItem.fromCloud)
        .toList();
  }

  Future<String?> resolveUserUid({
    required String authKey,
    required String email,
    required String name,
    String? photoUrl,
  }) async {
    final res = await _postJson('/users/resolve', {
      'authKey': authKey,
      'email': email,
      'name': name,
      'photoUrl': photoUrl,
    });
    if (res != null && res['ok'] == true) {
      return res['uid'] as String?;
    }
    return null;
  }

  Future<UserProfile?> syncUser(UserProfile u) async {
    final res = await _postJson('/users/${Uri.encodeComponent(u.uid)}/sync', {
      'uid': u.uid,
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
    });
    if (res != null && res['ok'] == true && res['user'] is Map<String, dynamic>) {
      return UserProfile.fromCloud(res['user'] as Map<String, dynamic>);
    }
    return null;
  }

  Future<UserProfile?> fetchUser(String uid) async {
    final res = await _getJson('/users/${Uri.encodeComponent(uid)}');
    if (res != null && res['ok'] == true && res['user'] is Map<String, dynamic>) {
      return UserProfile.fromCloud(res['user'] as Map<String, dynamic>);
    }
    return null;
  }

  Future<List<UserProfile>> fetchUsers({String query = ''}) async {
    final res = await _getJson(
      '/users',
      query.trim().isEmpty ? null : {'q': query.trim()},
    );
    if (res == null || res['ok'] != true) return [];
    final raw = (res['users'] as List?) ?? [];
    return raw
        .whereType<Map<String, dynamic>>()
        .map(UserProfile.fromCloud)
        .toList();
  }

  Future<List<VoiceRoom>> fetchRooms() async {
    final res = await _getJson('/rooms');
    if (res == null || res['ok'] != true) return [];
    final raw = (res['rooms'] as List?) ?? [];
    return raw
        .whereType<Map<String, dynamic>>()
        .map(roomFromCloud)
        .toList();
  }

  Future<VoiceRoom?> fetchRoomState(String roomId) async {
    final res = await _getJson('/rooms/${Uri.encodeComponent(roomId)}/state');
    if (res != null && res['ok'] == true && res['room'] is Map<String, dynamic>) {
      return roomFromCloud(res['room'] as Map<String, dynamic>);
    }
    return null;
  }

  Future<VoiceRoom?> createOrUpdateRoom(Map<String, dynamic> payload) async {
    final res = await _postJson('/rooms', payload);
    if (res != null && res['ok'] == true && res['room'] is Map<String, dynamic>) {
      return roomFromCloud(res['room'] as Map<String, dynamic>);
    }
    return null;
  }

  Future<VoiceRoom?> postRoomAction(
    String roomId,
    String action,
    Map<String, dynamic> payload,
  ) async {
    final res = await _postJson(
      '/rooms/${Uri.encodeComponent(roomId)}/$action',
      payload,
    );
    if (res != null && res['ok'] == true && res['room'] is Map<String, dynamic>) {
      return roomFromCloud(res['room'] as Map<String, dynamic>);
    }
    return null;
  }

  Future<List<MomentPost>> fetchMoments() async {
    final res = await _getJson('/moments');
    if (res == null || res['ok'] != true) return [];
    final raw = (res['moments'] as List?) ?? [];
    return raw
        .whereType<Map<String, dynamic>>()
        .map((m) {
          final liked = List<String>.from((m['likedUids'] as List?) ?? []);
          return MomentPost(
            id: (m['id'] as String?) ?? '',
            authorUid: (m['authorUid'] as String?) ?? '',
            authorName: (m['authorName'] as String?) ?? 'User',
            authorPhotoUrl: m['authorPhotoUrl'] as String?,
            caption: (m['caption'] as String?) ?? '',
            mediaUrl: m['mediaUrl'] as String?,
            mediaType: (m['mediaType'] as String?) ?? 'image',
            likes: liked.length,
          );
        })
        .toList();
  }

  Future<void> createMoment(Map<String, dynamic> payload) async {
    await _postJson('/moments', payload);
  }

  Future<void> toggleLikeMoment(String id, String uid) async {
    await _postJson('/moments/${Uri.encodeComponent(id)}/like', {'uid': uid});
  }

  Future<List<Map<String, dynamic>>> fetchDmThreads(String uid) async {
    final res = await _getJson('/dms', {'uid': uid});
    if (res == null || res['ok'] != true) return [];
    return ((res['threads'] as List?) ?? [])
        .whereType<Map<String, dynamic>>()
        .toList();
  }

  Future<void> sendDm({
    required String fromUid,
    required String fromName,
    required String toUid,
    required String text,
  }) async {
    await _postJson('/dms', {
      'fromUid': fromUid,
      'fromName': fromName,
      'toUid': toUid,
      'text': text,
    });
  }

  Future<AgoraTokenBundle?> fetchAgoraToken({
    required String channel,
    required int uid,
    required bool publisher,
  }) async {
    final res = await _getJson('/agora-token', {
      'channel': channel,
      'uid': uid.toString(),
      'role': publisher ? 'publisher' : 'subscriber',
    });
    if (res == null || res['ok'] != true) return null;
    final token = (res['token'] as String?) ?? '';
    final appId = (res['appId'] as String?) ?? '';
    if (token.isEmpty || appId.isEmpty) return null;
    return AgoraTokenBundle(
      appId: appId,
      token: token,
      uid: (res['uid'] as num?)?.toInt() ?? uid,
      channel: channel,
    );
  }

  Future<WebSocket?> connectRoomSocket(String roomId, String uid) async {
    try {
      final wsBase = baseUrl.replaceFirst('https://', 'wss://').replaceFirst('http://', 'ws://');
      final uri = '$wsBase/ws?roomId=${Uri.encodeComponent(roomId)}&uid=${Uri.encodeComponent(uid)}';
      return await WebSocket.connect(uri).timeout(const Duration(seconds: 8));
    } catch (_) {
      return null;
    }
  }

  static VoiceRoom roomFromCloud(Map<String, dynamic> j) {
    final rawProfiles = (j['memberProfiles'] as Map?) ?? {};
    final profiles = <String, UserProfile>{};
    rawProfiles.forEach((k, v) {
      if (v is Map<String, dynamic>) {
        profiles[k.toString()] = UserProfile.fromCloud(v);
      }
    });

    final seatCount = (j['seatCount'] as num?)?.toInt() ?? 8;
    var seats = ((j['seats'] as List?) ?? [])
        .whereType<Map<String, dynamic>>()
        .map(RoomSeat.fromJson)
        .toList();
    if (seats.isEmpty) {
      seats = List.generate(seatCount + 1, (i) => RoomSeat(index: i));
    }
    final msgs = ((j['messages'] as List?) ?? [])
        .whereType<Map<String, dynamic>>()
        .map(RoomMessage.fromJson)
        .toList();
    final rawNames = List<String>.from((j['memberNames'] as List?) ?? []);
    final mUids = List<String>.from((j['memberUids'] as List?) ?? []);
    final mNames = rawNames.isNotEmpty
        ? rawNames
        : mUids
            .map((uid) => profiles[uid]?.name ?? uid)
            .where((s) => s.isNotEmpty)
            .toList();

    return VoiceRoom(
      id: (j['id'] as String?) ?? '',
      title: (j['title'] as String?) ?? 'Ora Room',
      hostUid: (j['hostUid'] as String?) ?? '',
      hostName: (j['hostName'] as String?) ?? 'Host',
      category: (j['category'] as String?) ?? 'Live',
      announcement: (j['announcement'] as String?) ?? '',
      pin: (j['pin'] as String?) ?? '',
      seatCount: seatCount,
      themeIndex: (j['themeIndex'] as num?)?.toInt() ?? 0,
      wallpaperUrl: j['wallpaperUrl'] as String?,
      wallpaperMediaType: j['wallpaperMediaType'] as String?,
      photoUrl: j['photoUrl'] as String?,
      isRoomMuted: (j['isRoomMuted'] as bool?) ?? false,
      seats: seats,
      messages: msgs,
      memberUids: mUids,
      memberNames: mNames.isEmpty ? [(j['hostName'] as String?) ?? 'Host'] : mNames,
      adminNames: List<String>.from((j['adminUids'] as List?) ?? []),
      memberProfiles: profiles,
      music: j['music'] is Map<String, dynamic>
          ? RoomMusicState.fromJson(j['music'] as Map<String, dynamic>)
          : RoomMusicState(),
    );
  }
}
