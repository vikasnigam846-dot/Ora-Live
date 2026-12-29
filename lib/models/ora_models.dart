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
  final String id;
  final String fromName;
  final String toName;
  final GiftSpec gift;
  final String? senderPhotoB64;
  final String? senderPhotoUrl;

  const GiftBannerEvent({
    this.id = '',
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
  final String? frameUrl;
  final int vipLevel;
  final String? mediaUrl;
  final String mediaType;

  const RoomEntryEvent({
    required this.id,
    required this.userName,
    this.userPhotoUrl,
    this.frameUrl,
    this.vipLevel = 0,
    this.mediaUrl,
    this.mediaType = 'image',
  });
}

class VipTier {
  final int level;
  final String name;
  final String rankTitle;
  final int requiredNoblePoints;
  final int dailyBonusCoins;
  final int birthdayCoins;
  final int primaryColorHex;
  final int secondaryColorHex;
  final List<String> perks;

  const VipTier({
    required this.level,
    required this.name,
    required this.rankTitle,
    required this.requiredNoblePoints,
    required this.dailyBonusCoins,
    required this.birthdayCoins,
    required this.primaryColorHex,
    required this.secondaryColorHex,
    required this.perks,
  });
}

class VipPrivilege {
  final String id;
  final String title;
  final String subtitle;
  final int minVipLevel;
  final bool isWide;

  const VipPrivilege({
    required this.id,
    required this.title,
    required this.subtitle,
    required this.minVipLevel,
    this.isWide = false,
  });
}

class RechargePack {
  final String id;
  final int coins;
  final String priceInr;
  final int noblePoints;

  const RechargePack({
    required this.id,
    required this.coins,
    required this.priceInr,
    required this.noblePoints,
  });
}

class WalletTransaction {
  final String id;
  final String title;
  final int coinsDelta;
  final int timestampMs;

  const WalletTransaction({
    required this.id,
    required this.title,
    required this.coinsDelta,
    required this.timestampMs,
  });

  Map<String, dynamic> toJson() => {
        'id': id,
        'title': title,
        'coinsDelta': coinsDelta,
        'timestampMs': timestampMs,
      };

  factory WalletTransaction.fromJson(Map<String, dynamic> j) =>
      WalletTransaction(
        id: (j['id'] as String?) ?? '',
        title: (j['title'] as String?) ?? '',
        coinsDelta: (j['coinsDelta'] as num?)?.toInt() ?? 0,
        timestampMs: (j['timestampMs'] as num?)?.toInt() ?? 0,
      );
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
  int noblePoints;
  int sendingXp;
  String familyName;
  bool hideVipBadge;
  bool showEntryAnnouncement;
  int lastVipBonusDay;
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
  Map<String, int> receivedGifts;
  Map<String, int> topGifters;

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
    this.diamonds = 0,
    this.vipLevel = 0,
    this.noblePoints = 0,
    this.sendingXp = 0,
    this.familyName = '',
    this.hideVipBadge = false,
    this.showEntryAnnouncement = true,
    this.lastVipBonusDay = 0,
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
    Map<String, int>? receivedGifts,
    Map<String, int>? topGifters,
  })  : ownedItemIds = ownedItemIds ?? [],
        relationships = relationships ?? {},
        receivedGifts = receivedGifts ?? {},
        topGifters = topGifters ?? {};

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
        vipLevel: (j['vipLevel'] as num?)?.toInt() ?? 0,
        noblePoints: (j['noblePoints'] as num?)?.toInt() ?? 0,
        sendingXp: (j['sendingXp'] as num?)?.toInt() ?? 0,
        familyName: (j['familyName'] as String?) ?? '',
        hideVipBadge: (j['hideVipBadge'] as bool?) ?? false,
        showEntryAnnouncement: (j['showEntryAnnouncement'] as bool?) ?? true,
        lastVipBonusDay: (j['lastVipBonusDay'] as num?)?.toInt() ?? 0,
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
        receivedGifts: ((j['receivedGifts'] as Map?) ?? {})
            .map((k, v) => MapEntry(k.toString(), (v as num?)?.toInt() ?? 0)),
        topGifters: ((j['topGifters'] as Map?) ?? {})
            .map((k, v) => MapEntry(k.toString(), (v as num?)?.toInt() ?? 0)),
      );

  int get sendingLevel => (sendingXp ~/ 100) + 1;
  int get vipThreshold => vipLevel <= 1
      ? 165000
      : (vipLevel == 2
          ? 350000
          : (vipLevel == 3 ? 700000 : (vipLevel == 4 ? 1500000 : 3000000)));
  double get vipProgress => (noblePoints / vipThreshold).clamp(0.0, 1.0);
}

enum MusicRepeatMode { sequentialAll, repeatOne, shuffle }

class LocalSong {
  final String id;
  final String title;
  final String artist;
  final int durationMs;
  final String uri;
  final String? path;

  const LocalSong({
    required this.id,
    required this.title,
    required this.artist,
    required this.durationMs,
    required this.uri,
    this.path,
  });

  factory LocalSong.fromMap(Map<dynamic, dynamic> m) => LocalSong(
        id: (m['id'] ?? '').toString(),
        title: (m['title'] ?? 'Unknown Track').toString(),
        artist: (m['artist'] ?? 'Unknown Artist').toString(),
        durationMs: (m['durationMs'] as num?)?.toInt() ?? 0,
        uri: (m['uri'] ?? '').toString(),
        path: m['path']?.toString(),
      );
}
