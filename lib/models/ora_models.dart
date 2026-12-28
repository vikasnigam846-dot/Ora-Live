enum NavTab { home, discover, messages, profile }

enum StoreCategory { frame, entry, bubble }

class RoomSeat {
  final int index;
  String? occupantName;
  String? occupantPhotoB64;
  String? frameId;
  bool isLocked;
  bool isMuted;
  bool isSpeaking;

  RoomSeat({
    required this.index,
    this.occupantName,
    this.occupantPhotoB64,
    this.frameId,
    this.isLocked = false,
    this.isMuted = false,
    this.isSpeaking = false,
  });

  bool get isOccupied => occupantName != null && occupantName!.isNotEmpty;
}

class RoomMessage {
  final String id;
  final String senderName;
  final String text;
  final bool isSystem;
  final bool isGift;
  final String? bubbleId;

  const RoomMessage({
    required this.id,
    required this.senderName,
    required this.text,
    this.isSystem = false,
    this.isGift = false,
    this.bubbleId,
  });
}

class VoiceRoom {
  final String id;
  String title;
  String hostName;
  String category;
  String language;
  String announcement;
  String pin;
  int seatCount;
  int themeIndex;
  String? coverB64;
  bool isMine;
  bool isRoomMuted;
  List<RoomSeat> seats;
  List<RoomMessage> messages;
  List<String> memberNames;
  List<String> adminNames;
  List<String> mutedUsers;
  List<String> bannedUsers;

  VoiceRoom({
    required this.id,
    required this.title,
    required this.hostName,
    this.category = 'Live',
    this.language = 'Hindi',
    this.announcement = '',
    this.pin = '',
    this.seatCount = 8,
    this.themeIndex = 0,
    this.coverB64,
    this.isMine = false,
    this.isRoomMuted = false,
    required this.seats,
    required this.messages,
    required this.memberNames,
    List<String>? adminNames,
    List<String>? mutedUsers,
    List<String>? bannedUsers,
  })  : adminNames = adminNames ?? [],
        mutedUsers = mutedUsers ?? [],
        bannedUsers = bannedUsers ?? [];

  bool get isLocked => pin.isNotEmpty;
  int get occupiedCount => seats.where((s) => s.isOccupied).length;
}

class GiftSpec {
  final String id;
  final String name;
  final int price;
  final String emoji;
  final int accentValue;

  const GiftSpec({
    required this.id,
    required this.name,
    required this.price,
    required this.emoji,
    required this.accentValue,
  });
}

class GiftBannerEvent {
  final String fromName;
  final String toName;
  final GiftSpec gift;
  final String? senderPhotoB64;

  const GiftBannerEvent({
    required this.fromName,
    required this.toName,
    required this.gift,
    this.senderPhotoB64,
  });
}

class MomentPost {
  final String id;
  final String authorName;
  final String authorGender;
  final String caption;
  final String? imageB64;
  int likes;
  bool likedByMe;
  int giftCount;
  final List<String> comments;
  final String timeLabel;

  MomentPost({
    required this.id,
    required this.authorName,
    required this.authorGender,
    required this.caption,
    this.imageB64,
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
  final String peerName;
  final String gender;
  final bool isOnline;
  final List<DirectMessage> messages;

  DirectChat({
    required this.peerName,
    required this.gender,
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

  const StoreItem({
    required this.id,
    required this.category,
    required this.name,
    required this.price,
    this.tag = '',
    required this.primaryColorValue,
    required this.secondaryColorValue,
  });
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
  int coins;
  int diamonds;
  int vipLevel;
  int sendingXp;
  String? activeFrameId;
  String? activeEntryId;
  String? activeBubbleId;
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
    this.coins = 500,
    this.diamonds = 50,
    this.vipLevel = 1,
    this.sendingXp = 0,
    this.activeFrameId = 'frame_royal_gold',
    this.activeEntryId,
    this.activeBubbleId,
    this.followers = 18,
    this.following = 12,
    this.friends = 6,
    List<String>? ownedItemIds,
    Map<String, String>? relationships,
  })  : ownedItemIds = ownedItemIds ?? ['frame_royal_gold'],
        relationships = relationships ?? {};

  int get sendingLevel {
    int lvl = 1;
    while (lvl < 100 && sendingXp >= 20 * lvl * lvl) {
      lvl++;
    }
    return lvl;
  }
}
