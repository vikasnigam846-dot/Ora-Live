enum NavTab { home, discover, messages, profile }

enum StoreCategory { frame, entry, bubble, wallpaper, gift, vipBadge }

class NineSliceConfig {
  final double left;
  final double top;
  final double right;
  final double bottom;

  const NineSliceConfig({
    this.left = 0.34,
    this.top = 0.34,
    this.right = 0.34,
    this.bottom = 0.34,
  });

  factory NineSliceConfig.fromJson(Map<String, dynamic> j) {
    double d(String k, double def) =>
        (j[k] is num) ? (j[k] as num).toDouble().clamp(0.05, 0.48) : def;
    return NineSliceConfig(
      left: d('left', 0.34),
      top: d('top', 0.34),
      right: d('right', 0.34),
      bottom: d('bottom', 0.34),
    );
  }

  Map<String, dynamic> toJson() => {
        'left': left,
        'top': top,
        'right': right,
        'bottom': bottom,
      };
}

class RoomSeat {
  final int index;
  String? occupantUid;
  String? occupantName;
  String? occupantPhotoB64;
  String? occupantPhotoUrl;
  String? frameId;
  String? frameUrl;
  String? frameMediaType;
  bool isLocked;
  bool isMuted;
  bool isSpeaking;

  RoomSeat({
    required this.index,
    this.occupantUid,
    this.occupantName,
    this.occupantPhotoB64,
    this.occupantPhotoUrl,
    this.frameId,
    this.frameUrl,
    this.frameMediaType,
    this.isLocked = false,
    this.isMuted = false,
    this.isSpeaking = false,
  });

  bool get isOccupied =>
      (occupantUid != null && occupantUid!.isNotEmpty) ||
      (occupantName != null && occupantName!.isNotEmpty);

  factory RoomSeat.fromJson(Map<String, dynamic> j) => RoomSeat(
        index: (j['index'] as num?)?.toInt() ?? 0,
        occupantUid: j['occupantUid'] as String?,
        occupantName: j['occupantName'] as String?,
        occupantPhotoUrl: j['occupantPhotoUrl'] as String?,
        frameId: j['frameId'] as String?,
        frameUrl: j['frameUrl'] as String?,
        frameMediaType: j['frameMediaType'] as String?,
        isLocked: (j['isLocked'] as bool?) ?? false,
        isMuted: (j['isMuted'] as bool?) ?? false,
        isSpeaking: (j['isSpeaking'] as bool?) ?? false,
      );
}

class RoomMessage {
  final String id;
  final String senderUid;
  final String senderName;
  final String? senderPhotoUrl;
  final String text;
  final bool isSystem;
  final bool isGift;
  final String? bubbleId;
  final String? bubbleUrl;
  final NineSliceConfig? bubbleNineSlice;

  const RoomMessage({
    required this.id,
    this.senderUid = '',
    required this.senderName,
    this.senderPhotoUrl,
    required this.text,
    this.isSystem = false,
    this.isGift = false,
    this.bubbleId,
    this.bubbleUrl,
    this.bubbleNineSlice,
  });

  factory RoomMessage.fromJson(Map<String, dynamic> j) => RoomMessage(
        id: (j['id'] as String?) ?? '',
        senderUid: (j['senderUid'] as String?) ?? '',
        senderName: (j['senderName'] as String?) ?? 'User',
        senderPhotoUrl: j['senderPhotoUrl'] as String?,
        text: (j['text'] as String?) ?? '',
        isSystem: (j['isSystem'] as bool?) ?? false,
        isGift: (j['isGift'] as bool?) ?? false,
        bubbleId: j['bubbleId'] as String?,
        bubbleUrl: j['bubbleUrl'] as String?,
        bubbleNineSlice: j['bubbleNineSlice'] is Map<String, dynamic>
            ? NineSliceConfig.fromJson(
                j['bubbleNineSlice'] as Map<String, dynamic>,
              )
            : null,
      );
}

class RoomMusicState {
  String title;
  bool isPlaying;
  String djUid;
  String djName;
  int positionMs;
  int durationMs;

  RoomMusicState({
    this.title = '',
    this.isPlaying = false,
    this.djUid = '',
    this.djName = '',
    this.positionMs = 0,
    this.durationMs = 0,
  });

  factory RoomMusicState.fromJson(Map<String, dynamic> j) => RoomMusicState(
        title: (j['title'] as String?) ?? '',
        isPlaying: (j['isPlaying'] as bool?) ?? false,
        djUid: (j['djUid'] as String?) ?? '',
        djName: (j['djName'] as String?) ?? '',
        positionMs: (j['positionMs'] as num?)?.toInt() ?? 0,
        durationMs: (j['durationMs'] as num?)?.toInt() ?? 0,
      );
}

class VoiceRoom {
  final String id;
  String title;
  String hostUid;
  String hostName;
  String category;
  String language;
  String announcement;
  String pin;
  int seatCount;
  int themeIndex;
  String? wallpaperUrl;
  String? wallpaperMediaType;
  String? coverB64; // Room card/avatar photo ONLY (never room wallpaper)
  String? photoUrl; // Room card/avatar R2 URL ONLY
  bool isMine;
  bool isRoomMuted;
  List<RoomSeat> seats;
  List<RoomMessage> messages;
  List<String> memberUids;
  List<String> memberNames;
  List<String> adminNames;
  List<String> mutedUsers;
  List<String> bannedUsers;
  Map<String, UserProfile> memberProfiles;
  RoomMusicState music;

  VoiceRoom({
    required this.id,
    required this.title,
    this.hostUid = '',
    required this.hostName,
    this.category = 'Live',
    this.language = 'Hindi',
    this.announcement = '',
    this.pin = '',
    this.seatCount = 8,
    this.themeIndex = 0,
    this.wallpaperUrl,
    this.wallpaperMediaType,
    this.coverB64,
    this.photoUrl,
    this.isMine = false,
    this.isRoomMuted = false,
    required this.seats,
    required this.messages,
    List<String>? memberUids,
    required this.memberNames,
    List<String>? adminNames,
    List<String>? mutedUsers,
    List<String>? bannedUsers,
    Map<String, UserProfile>? memberProfiles,
    RoomMusicState? music,
  })  : memberUids = memberUids ?? [],
        adminNames = adminNames ?? [],
        mutedUsers = mutedUsers ?? [],
        bannedUsers = bannedUsers ?? [],
        memberProfiles = memberProfiles ?? {},
        music = music ?? RoomMusicState();

  bool get isLocked => pin.isNotEmpty;
  int get occupiedCount => seats.where((s) => s.isOccupied).length;
}

class GiftSpec {
  final String id;
  final String name;
  final int price;
  final String emoji;
  final int accentValue;
  final String? mediaUrl;
  final String mediaType;
  final bool hidden;

  const GiftSpec({
    required this.id,
    required this.name,
    required this.price,
    this.emoji = '🎁',
    this.accentValue = 0xFFEC4899,
    this.mediaUrl,
    this.mediaType = 'image',
    this.hidden = false,
  });
}

class GiftBannerEvent {
  final String fromName;
  final String toName;
  final GiftSpec gift;
  final String? senderPhotoB64;
  final String? senderPhotoUrl;

  const GiftBannerEvent({
    required this.fromName,
    required this.toName,
    required this.gift,
    this.senderPhotoB64,
    this.senderPhotoUrl,
  });
}

class RoomEntryEvent {
  final String id;
  final String userName;
  final String? userPhotoUrl;
  final String? mediaUrl;
  final String mediaType;

  const RoomEntryEvent({
    required this.id,
    required this.userName,
    this.userPhotoUrl,
    this.mediaUrl,
    this.mediaType = 'image',
  });
}

class MomentPost {
  final String id;
  final String authorUid;
  final String authorName;
  final String authorGender;
  final String? authorPhotoUrl;
  final String? authorFrameUrl;
  final String caption;
  final String? imageB64;
  final String? mediaUrl;
  final String mediaType;
  int likes;
  bool likedByMe;
  int giftCount;
  final List<String> comments;
  final String timeLabel;

  MomentPost({
    required this.id,
    this.authorUid = '',
    required this.authorName,
    this.authorGender = 'm',
    this.authorPhotoUrl,
    this.authorFrameUrl,
    required this.caption,
    this.imageB64,
    this.mediaUrl,
    this.mediaType = 'image',
    this.likes = 0,
    this.likedByMe = false,
    this.giftCount = 0,
    List<String>? comments,
    this.timeLabel = 'Abhi',
  }) : comments = comments ?? [];
}

class DirectMessage {
  final String from;
  final String text;
  final String time;

  const DirectMessage({
    required this.from,
    required this.text,
    required this.time,
  });
}

class DirectChat {
  final String peerUid;
  final String peerName;
  final String? peerPhotoUrl;
  final String gender;
  final bool isOnline;
  final List<DirectMessage> messages;

  DirectChat({
    this.peerUid = '',
    required this.peerName,
    this.peerPhotoUrl,
    this.gender = 'm',
    this.isOnline = true,
    required this.messages,
  });
}

class StoreItem {
  final String id;
  final StoreCategory category;
  final String name;
  final int price;
  final String tag;
  final int primaryColorValue;
  final int secondaryColorValue;
  final String? url;
  final String mediaType;
  final bool hidden;
  final NineSliceConfig? nineSlice;

  const StoreItem({
    required this.id,
    required this.category,
    required this.name,
    required this.price,
    this.tag = '',
    this.primaryColorValue = 0xFF8B5CF6,
    this.secondaryColorValue = 0xFFEC4899,
    this.url,
    this.mediaType = 'image',
    this.hidden = false,
    this.nineSlice,
  });

  factory StoreItem.fromCloud(Map<String, dynamic> j) {
    final catRaw = (j['category'] as String?) ?? 'frame';
    StoreCategory cat;
    switch (catRaw) {
      case 'entry':
        cat = StoreCategory.entry;
        break;
      case 'bubble':
        cat = StoreCategory.bubble;
        break;
      case 'wallpaper':
        cat = StoreCategory.wallpaper;
        break;
      case 'gift':
        cat = StoreCategory.gift;
        break;
      case 'vip_badge':
        cat = StoreCategory.vipBadge;
        break;
      default:
        cat = StoreCategory.frame;
    }
    return StoreItem(
      id: (j['id'] as String?) ?? '',
      category: cat,
      name: (j['name'] as String?) ?? 'Ora Item',
      price: (j['price'] as num?)?.toInt() ?? 0,
      tag: (j['tag'] as String?) ?? '',
      url: j['url'] as String?,
      mediaType: (j['mediaType'] as String?) ?? 'image',
      hidden: (j['hidden'] as bool?) ?? false,
      nineSlice: j['nineSlice'] is Map<String, dynamic>
          ? NineSliceConfig.fromJson(j['nineSlice'] as Map<String, dynamic>)
          : null,
    );
  }
}

class UserProfile {
  String uid;
  String name;
  String email;
  String bio;
  String gender;
  String? photoB64;
  String? photoUrl;
  String? coverB64;
  String? coverUrl;
  int coins;
  int diamonds;
  int vipLevel;
  int sendingXp;
  String? activeFrameId;
  String? activeFrameUrl;
  String? activeEntryId;
  String? activeEntryUrl;
  String? activeBubbleId;
  String? activeBubbleUrl;
  String? activeVipBadgeId;
  String? activeVipBadgeUrl;
  int followers;
  int following;
  int friends;
  List<String> ownedItemIds;
  Map<String, String> relationships;

  UserProfile({
    required this.uid,
    required this.name,
    this.email = '',
    this.bio = 'Music, dosti aur Ora Live mehfil ✨',
    this.gender = 'm',
    this.photoB64,
    this.photoUrl,
    this.coverB64,
    this.coverUrl,
    this.coins = 500,
    this.diamonds = 50,
    this.vipLevel = 1,
    this.sendingXp = 0,
    this.activeFrameId,
    this.activeFrameUrl,
    this.activeEntryId,
    this.activeEntryUrl,
    this.activeBubbleId,
    this.activeBubbleUrl,
    this.activeVipBadgeId,
    this.activeVipBadgeUrl,
    this.followers = 0,
    this.following = 0,
    this.friends = 0,
    List<String>? ownedItemIds,
    Map<String, String>? relationships,
  })  : ownedItemIds = ownedItemIds ?? [],
        relationships = relationships ?? {};

  factory UserProfile.fromCloud(Map<String, dynamic> j) => UserProfile(
        uid: (j['uid'] as String?) ?? '',
        name: (j['name'] as String?) ?? 'User',
        email: (j['email'] as String?) ?? '',
        bio: (j['bio'] as String?) ?? 'Music, dosti aur Ora Live mehfil ✨',
        gender: (j['gender'] as String?) ?? 'm',
        photoUrl: j['photoUrl'] as String?,
        coverUrl: j['coverUrl'] as String?,
        coins: (j['coins'] as num?)?.toInt() ?? 500,
        diamonds: (j['diamonds'] as num?)?.toInt() ?? 0,
        vipLevel: (j['vipLevel'] as num?)?.toInt() ?? 1,
        sendingXp: (j['sendingXp'] as num?)?.toInt() ?? 0,
        activeFrameId: j['activeFrameId'] as String?,
        activeFrameUrl: j['activeFrameUrl'] as String?,
        activeEntryId: j['activeEntryId'] as String?,
        activeEntryUrl: j['activeEntryUrl'] as String?,
        activeBubbleId: j['activeBubbleId'] as String?,
        activeBubbleUrl: j['activeBubbleUrl'] as String?,
        activeVipBadgeId: j['activeVipBadgeId'] as String?,
        activeVipBadgeUrl: j['activeVipBadgeUrl'] as String?,
        followers: (j['followers'] as num?)?.toInt() ?? 0,
        following: (j['following'] as num?)?.toInt() ?? 0,
        friends: (j['friends'] as num?)?.toInt() ?? 0,
        ownedItemIds: List<String>.from((j['ownedItemIds'] as List?) ?? []),
        relationships:
            Map<String, String>.from((j['relationships'] as Map?) ?? {}),
      );

  int get sendingLevel => (sendingXp ~/ 100) + 1;
  int get vipThreshold => vipLevel == 1
      ? 500
      : (vipLevel == 2 ? 1500 : (vipLevel == 3 ? 3500 : 8000));
  double get vipProgress => (sendingXp / vipThreshold).clamp(0.0, 1.0);
}
