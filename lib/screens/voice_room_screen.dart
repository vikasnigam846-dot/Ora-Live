import 'package:file_picker/file_picker.dart';
import 'package:flutter/material.dart';
import 'package:flutter/services.dart';

import '../models/ora_models.dart';
import '../state/ora_store.dart';
import '../theme/ora_theme.dart';
import '../widgets/avatar_with_frame.dart';
import '../widgets/gift_banner_overlay.dart';
import '../widgets/ora_media_view.dart';
import '../widgets/room_seat_tile.dart';
import 'user_profile_wall_screen.dart';

class VoiceRoomScreen extends StatefulWidget {
  final OraStore store;
  final VoiceRoom room;

  const VoiceRoomScreen({
    super.key,
    required this.store,
    required this.room,
  });

  @override
  State<VoiceRoomScreen> createState() => _VoiceRoomScreenState();
}

class _VoiceRoomScreenState extends State<VoiceRoomScreen> {
  final _msgCtrl = TextEditingController();
  final _scrollCtrl = ScrollController();
  final _powerButtonKey = GlobalKey();

  @override
  void dispose() {
    _msgCtrl.dispose();
    _scrollCtrl.dispose();
    super.dispose();
  }

  void _toast(String msg) {
    ScaffoldMessenger.of(context).showSnackBar(
      SnackBar(content: Text(msg), duration: const Duration(seconds: 2)),
    );
  }

  UserProfile? _findMemberProfile(String targetName, {int? seatIndex}) {
    final room = widget.room;
    if (targetName == widget.store.user.name) return widget.store.user;
    if (seatIndex != null && seatIndex >= 0 && seatIndex < room.seats.length) {
      final uid = room.seats[seatIndex].occupantUid;
      if (uid != null && room.memberProfiles.containsKey(uid)) {
        return room.memberProfiles[uid];
      }
    }
    for (final p in room.memberProfiles.values) {
      if (p.name == targetName || p.uid == targetName) return p;
    }
    return null;
  }

  void _onTapSeat(RoomSeat seat) {
    if (seat.isOccupied) {
      _openUserProfilePopup(seat.occupantName!, seatIndex: seat.index);
      return;
    }
    if (seat.isLocked && widget.store.canModerate(widget.room)) {
      widget.store.toggleSeatLock(widget.room, seat.index);
      _toast('Seat ${seat.index} unlock ho gayi');
      return;
    }
    final err = widget.store.tapSeat(widget.room, seat.index);
    if (err != null) _toast(err);
  }

  void _openMembersSheet() {
    final pal = OraPalette(widget.store.isDark);
    final room = widget.room;
    showModalBottomSheet<void>(
      context: context,
      backgroundColor: pal.card,
      shape: const RoundedRectangleBorder(
        borderRadius: BorderRadius.vertical(top: Radius.circular(28)),
      ),
      builder: (ctx) => Padding(
        padding: const EdgeInsets.fromLTRB(18, 14, 18, 24),
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            Container(
              width: 44,
              height: 4,
              decoration: BoxDecoration(
                color: pal.borderStrong,
                borderRadius: BorderRadius.circular(99),
              ),
            ),
            const SizedBox(height: 12),
            Text(
              'Members (${room.memberNames.length})',
              style: TextStyle(
                color: pal.ink,
                fontSize: 18,
                fontWeight: FontWeight.w900,
              ),
            ),
            const SizedBox(height: 12),
            Flexible(
              child: ListView.separated(
                shrinkWrap: true,
                itemCount: room.memberNames.length,
                separatorBuilder: (_, __) => const SizedBox(height: 8),
                itemBuilder: (_, i) {
                  final name = room.memberNames[i];
                  final isHost = name == room.hostName;
                  final isAdm = room.adminNames.contains(name);
                  return ListTile(
                    onTap: () {
                      Navigator.pop(ctx);
                      _openUserProfilePopup(name);
                    },
                    shape: RoundedRectangleBorder(
                      borderRadius: BorderRadius.circular(16),
                      side: BorderSide(color: pal.border),
                    ),
                    tileColor: pal.cardAlt,
                    leading: AvatarWithFrame(
                      name: name,
                      photoB64: name == widget.store.user.name
                          ? widget.store.user.photoB64
                          : null,
                      photoUrl: name == widget.store.user.name
                          ? widget.store.user.photoUrl
                          : null,
                      size: 38,
                    ),
                    title: Text(
                      name == widget.store.user.name ? '$name (Aap)' : name,
                      style: TextStyle(
                        color: pal.ink,
                        fontWeight: FontWeight.w800,
                      ),
                    ),
                    trailing: Container(
                      padding: const EdgeInsets.symmetric(
                        horizontal: 10,
                        vertical: 4,
                      ),
                      decoration: BoxDecoration(
                        color: pal.pill,
                        borderRadius: BorderRadius.circular(99),
                      ),
                      child: Text(
                        isHost ? 'Host' : (isAdm ? 'Admin' : 'Member'),
                        style: TextStyle(
                          color: pal.accent,
                          fontSize: 11,
                          fontWeight: FontWeight.w800,
                        ),
                      ),
                    ),
                  );
                },
              ),
            ),
          ],
        ),
      ),
    );
  }

  Future<void> _openPowerMenu() async {
    final buttonContext = _powerButtonKey.currentContext;
    if (buttonContext == null) return;
    final button = buttonContext.findRenderObject() as RenderBox;
    final overlay = Overlay.of(context).context.findRenderObject() as RenderBox;
    final topLeft = button.localToGlobal(Offset.zero, ancestor: overlay);
    final menuRect = Rect.fromLTWH(
      topLeft.dx,
      topLeft.dy + button.size.height + 6,
      button.size.width,
      1,
    );
    final pal = OraPalette(widget.store.isDark);
    final choice = await showMenu<String>(
      context: context,
      position: RelativeRect.fromRect(menuRect, Offset.zero & overlay.size),
      color: pal.card,
      elevation: 14,
      shape: RoundedRectangleBorder(
        borderRadius: BorderRadius.circular(18),
        side: BorderSide(color: pal.border),
      ),
      constraints: const BoxConstraints(minWidth: 188, maxWidth: 188),
      items: [
        PopupMenuItem<String>(
          value: 'minimize',
          height: 48,
          child: _CompactPowerOption(
            icon: Icons.minimize_rounded,
            title: 'Minimize Room',
            color: OraColors.purple,
            pal: pal,
          ),
        ),
        PopupMenuItem<String>(
          value: 'leave',
          height: 48,
          child: _CompactPowerOption(
            icon: Icons.power_settings_new_rounded,
            title: 'Room se Bahar',
            color: OraColors.rose,
            pal: pal,
          ),
        ),
      ],
    );
    if (!mounted || choice == null) return;
    if (choice == 'minimize') {
      widget.store.minimizeRoom();
    } else {
      widget.store.leaveActiveRoom();
    }
  }

  void _openRoomMenuGrid() {
    final pal = OraPalette(widget.store.isDark);
    final room = widget.room;
    final mod = widget.store.canModerate(room);

    final tiles = <_MenuGridSpec>[
      _MenuGridSpec(
        icon: Icons.info_outline_rounded,
        label: 'Room Info',
        color: OraColors.purple,
        onTap: _openRoomInfoSheet,
      ),
      _MenuGridSpec(
        icon: Icons.palette_rounded,
        label: 'Wallpapers',
        color: OraColors.pink,
        onTap: () {
          if (!mod) return _toast('Themes sirf host/admin badal sakte hain');
          _openThemePickerSheet();
        },
      ),
      _MenuGridSpec(
        icon: Icons.music_note_rounded,
        label: 'Music',
        color: const Color(0xFF38BDF8),
        onTap: _openMusicPlayerSheet,
      ),
      _MenuGridSpec(
        icon: Icons.settings_rounded,
        label: 'Settings',
        color: OraColors.gold,
        onTap: _openRoomSettingsSheet,
      ),
      _MenuGridSpec(
        icon: Icons.card_giftcard_rounded,
        label: 'Gifts',
        color: OraColors.rose,
        onTap: () => _openGiftSheet(),
      ),
      _MenuGridSpec(
        icon: Icons.people_alt_rounded,
        label: 'Members',
        color: OraColors.sky,
        onTap: _openMembersSheet,
      ),
      _MenuGridSpec(
        icon: room.isLocked ? Icons.lock_open_rounded : Icons.lock_rounded,
        label: room.isLocked ? 'Unlock' : 'Room Lock',
        color: const Color(0xFF6366F1),
        onTap: () {
          if (!mod) return _toast('PIN sirf host/admin badal sakte hain');
          if (room.isLocked) {
            widget.store.updateRoomSettings(room, pin: '');
            _toast('Room unlock ho gaya');
          } else {
            _askSetPin();
          }
        },
      ),
      _MenuGridSpec(
        icon: Icons.cleaning_services_rounded,
        label: 'Clear Chat',
        color: const Color(0xFFEC4899),
        onTap: () {
          if (!mod) return _toast('Sirf host/admin chat clear kar sakte hain');
          widget.store.clearRoomChat(room);
          _toast('Chat saaf ho gayi');
        },
      ),
      _MenuGridSpec(
        icon: Icons.minimize_rounded,
        label: 'Minimize',
        color: const Color(0xFF7C3AED),
        onTap: widget.store.minimizeRoom,
      ),
    ];

    showModalBottomSheet<void>(
      context: context,
      backgroundColor: pal.card,
      shape: const RoundedRectangleBorder(
        borderRadius: BorderRadius.vertical(top: Radius.circular(28)),
      ),
      builder: (ctx) => Padding(
        padding: const EdgeInsets.fromLTRB(16, 14, 16, 26),
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            Row(
              children: [
                Icon(Icons.grid_view_rounded, color: pal.accent, size: 18),
                const SizedBox(width: 8),
                Text(
                  'Room Menu',
                  style: TextStyle(
                    color: pal.ink,
                    fontSize: 16.5,
                    fontWeight: FontWeight.w900,
                  ),
                ),
                const Spacer(),
                IconButton(
                  onPressed: () => Navigator.pop(ctx),
                  icon: Icon(Icons.close_rounded, color: pal.muted, size: 20),
                ),
              ],
            ),
            const SizedBox(height: 10),
            GridView.builder(
              shrinkWrap: true,
              physics: const NeverScrollableScrollPhysics(),
              itemCount: tiles.length,
              gridDelegate: const SliverGridDelegateWithFixedCrossAxisCount(
                crossAxisCount: 4,
                mainAxisSpacing: 10,
                crossAxisSpacing: 10,
                childAspectRatio: 0.92,
              ),
              itemBuilder: (_, i) {
                final t = tiles[i];
                return GestureDetector(
                  onTap: () {
                    Navigator.pop(ctx);
                    t.onTap();
                  },
                  child: Container(
                    decoration: BoxDecoration(
                      color: pal.cardAlt,
                      borderRadius: BorderRadius.circular(18),
                      border: Border.all(color: pal.border),
                    ),
                    child: Column(
                      mainAxisAlignment: MainAxisAlignment.center,
                      children: [
                        Container(
                          width: 40,
                          height: 40,
                          decoration: BoxDecoration(
                            borderRadius: BorderRadius.circular(13),
                            color: ac(t.color, 0.2),
                          ),
                          child: Icon(t.icon, color: t.color, size: 21),
                        ),
                        const SizedBox(height: 6),
                        Text(
                          t.label,
                          maxLines: 1,
                          overflow: TextOverflow.ellipsis,
                          style: TextStyle(
                            color: pal.ink,
                            fontSize: 11,
                            fontWeight: FontWeight.w800,
                          ),
                        ),
                      ],
                    ),
                  ),
                );
              },
            ),
          ],
        ),
      ),
    );
  }

  void _askSetPin() {
    final pal = OraPalette(widget.store.isDark);
    final ctrl = TextEditingController();
    showDialog<void>(
      context: context,
      builder: (ctx) => AlertDialog(
        backgroundColor: pal.card,
        shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(22)),
        title: Text(
          '4-Digit Room PIN',
          style: TextStyle(color: pal.ink, fontWeight: FontWeight.w900),
        ),
        content: TextField(
          controller: ctrl,
          maxLength: 4,
          keyboardType: TextInputType.number,
          style: TextStyle(color: pal.ink),
          decoration: InputDecoration(
            hintText: 'Jaise: 1234',
            hintStyle: TextStyle(color: pal.muted),
            filled: true,
            fillColor: pal.cardAlt,
          ),
        ),
        actions: [
          TextButton(
            onPressed: () => Navigator.pop(ctx),
            child: Text('Cancel', style: TextStyle(color: pal.muted)),
          ),
          ElevatedButton(
            onPressed: () {
              final p = ctrl.text.trim();
              if (p.length == 4 && int.tryParse(p) != null) {
                widget.store.updateRoomSettings(widget.room, pin: p);
                Navigator.pop(ctx);
                _toast('Room PIN lock lag gaya');
              } else {
                _toast('4 ank ka sahi PIN daalein');
              }
            },
            style: ElevatedButton.styleFrom(
              backgroundColor: OraColors.purple,
              foregroundColor: Colors.white,
            ),
            child: const Text('Save'),
          ),
        ],
      ),
    );
  }

  void _openThemePickerSheet() {
    final pal = OraPalette(widget.store.isDark);
    final cloudWallpapers = widget.store.wallpaperItems;
    showModalBottomSheet<void>(
      context: context,
      isScrollControlled: true,
      backgroundColor: pal.card,
      shape: const RoundedRectangleBorder(
        borderRadius: BorderRadius.vertical(top: Radius.circular(28)),
      ),
      builder: (ctx) => Padding(
        padding: const EdgeInsets.fromLTRB(16, 16, 16, 28),
        child: SingleChildScrollView(
          child: Column(
            mainAxisSize: MainAxisSize.min,
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              Text(
                'Room Wallpaper & Themes',
                style: TextStyle(
                  color: pal.ink,
                  fontSize: 18,
                  fontWeight: FontWeight.w900,
                ),
              ),
              const SizedBox(height: 12),
              if (cloudWallpapers.isNotEmpty) ...[
                Text(
                  'Cloudflare R2 Wallpapers',
                  style: TextStyle(
                    color: pal.accent,
                    fontSize: 13,
                    fontWeight: FontWeight.w800,
                  ),
                ),
                const SizedBox(height: 8),
                GridView.builder(
                  shrinkWrap: true,
                  physics: const NeverScrollableScrollPhysics(),
                  itemCount: cloudWallpapers.length,
                  gridDelegate: const SliverGridDelegateWithFixedCrossAxisCount(
                    crossAxisCount: 3,
                    mainAxisSpacing: 10,
                    crossAxisSpacing: 10,
                    childAspectRatio: 0.78,
                  ),
                  itemBuilder: (_, i) {
                    final wp = cloudWallpapers[i];
                    final sel = widget.room.wallpaperUrl == wp.url;
                    return GestureDetector(
                      onTap: () {
                        widget.store.updateRoomSettings(
                          widget.room,
                          wallpaperUrl: wp.url,
                          wallpaperMediaType: wp.mediaType,
                        );
                        Navigator.pop(ctx);
                      },
                      child: Column(
                        children: [
                          Expanded(
                            child: Container(
                              clipBehavior: Clip.antiAlias,
                              decoration: BoxDecoration(
                                color: pal.cardAlt,
                                borderRadius: BorderRadius.circular(16),
                                border: Border.all(
                                  color: sel ? OraColors.goldLight : pal.border,
                                  width: sel ? 2.5 : 1,
                                ),
                              ),
                              child: Stack(
                                fit: StackFit.expand,
                                children: [
                                  if (wp.url != null)
                                    OraMediaView(
                                      url: wp.url!,
                                      mediaType: wp.mediaType,
                                      fit: BoxFit.cover,
                                    ),
                                  if (sel)
                                    const Center(
                                      child: Icon(
                                        Icons.check_circle_rounded,
                                        color: OraColors.goldLight,
                                      ),
                                    ),
                                ],
                              ),
                            ),
                          ),
                          const SizedBox(height: 4),
                          Text(
                            wp.name,
                            maxLines: 1,
                            overflow: TextOverflow.ellipsis,
                            style: TextStyle(
                              color: pal.ink,
                              fontSize: 11,
                              fontWeight: FontWeight.w700,
                            ),
                          ),
                        ],
                      ),
                    );
                  },
                ),
                const SizedBox(height: 14),
              ],
              Text(
                'Default Dark Themes',
                style: TextStyle(
                  color: pal.muted,
                  fontSize: 12.5,
                  fontWeight: FontWeight.w800,
                ),
              ),
              const SizedBox(height: 8),
              GridView.builder(
                shrinkWrap: true,
                physics: const NeverScrollableScrollPhysics(),
                itemCount: OraColors.roomThemes.length,
                gridDelegate: const SliverGridDelegateWithFixedCrossAxisCount(
                  crossAxisCount: 3,
                  mainAxisSpacing: 10,
                  crossAxisSpacing: 10,
                  childAspectRatio: 0.9,
                ),
                itemBuilder: (_, i) {
                  final sel = (widget.room.wallpaperUrl == null ||
                          widget.room.wallpaperUrl!.isEmpty) &&
                      widget.room.themeIndex == i;
                  final cols = OraColors.roomThemes[i];
                  return GestureDetector(
                    onTap: () {
                      widget.store.updateRoomSettings(
                        widget.room,
                        themeIndex: i,
                        clearWallpaper: true,
                      );
                      Navigator.pop(ctx);
                    },
                    child: Column(
                      children: [
                        Expanded(
                          child: Container(
                            decoration: BoxDecoration(
                              borderRadius: BorderRadius.circular(16),
                              gradient: LinearGradient(
                                colors: cols,
                                begin: Alignment.topCenter,
                                end: Alignment.bottomCenter,
                              ),
                              border: Border.all(
                                color: sel ? OraColors.goldLight : pal.border,
                                width: sel ? 2.5 : 1,
                              ),
                            ),
                            alignment: Alignment.center,
                            child: sel
                                ? const Icon(
                                    Icons.check_circle_rounded,
                                    color: OraColors.goldLight,
                                  )
                                : null,
                          ),
                        ),
                        const SizedBox(height: 4),
                        Text(
                          OraColors.roomThemeNames[i],
                          maxLines: 1,
                          overflow: TextOverflow.ellipsis,
                          style: TextStyle(
                            color: pal.ink,
                            fontSize: 11,
                            fontWeight: FontWeight.w700,
                          ),
                        ),
                      ],
                    ),
                  );
                },
              ),
            ],
          ),
        ),
      ),
    );
  }

  void _openMusicPlayerSheet() {
    final pal = OraPalette(widget.store.isDark);
    final agora = widget.store.agora;
    showModalBottomSheet<void>(
      context: context,
      backgroundColor: pal.card,
      shape: const RoundedRectangleBorder(
        borderRadius: BorderRadius.vertical(top: Radius.circular(28)),
      ),
      builder: (ctx) => AnimatedBuilder(
        animation: widget.store,
        builder: (_, __) {
          final roomMusic = widget.room.music;
          final localPlaying = agora.isMusicPlaying;
          final title = localPlaying
              ? (agora.currentSongTitle ?? 'Playing Song')
              : (roomMusic.title.isNotEmpty
                  ? '${roomMusic.title} (DJ: ${roomMusic.djName})'
                  : 'Koi song nahi chal raha');
          final pos = agora.musicPositionMs;
          final dur = agora.musicDurationMs > 0 ? agora.musicDurationMs : 1;

          return Padding(
            padding: const EdgeInsets.fromLTRB(18, 16, 18, 28),
            child: Column(
              mainAxisSize: MainAxisSize.min,
              crossAxisAlignment: CrossAxisAlignment.stretch,
              children: [
                Row(
                  children: [
                    Container(
                      width: 42,
                      height: 42,
                      decoration: BoxDecoration(
                        gradient: OraColors.brandGrad,
                        borderRadius: BorderRadius.circular(14),
                      ),
                      child: const Icon(
                        Icons.music_note_rounded,
                        color: Colors.white,
                      ),
                    ),
                    const SizedBox(width: 12),
                    Expanded(
                      child: Column(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        children: [
                          Text(
                            'Agora Room Music Player',
                            style: TextStyle(
                              color: pal.ink,
                              fontWeight: FontWeight.w900,
                              fontSize: 16,
                            ),
                          ),
                          Text(
                            title,
                            maxLines: 1,
                            overflow: TextOverflow.ellipsis,
                            style: TextStyle(
                              color: pal.muted,
                              fontSize: 12.5,
                              fontWeight: FontWeight.w600,
                            ),
                          ),
                        ],
                      ),
                    ),
                  ],
                ),
                const SizedBox(height: 14),
                if (localPlaying) ...[
                  Slider(
                    value: pos.clamp(0, dur).toDouble(),
                    max: dur.toDouble(),
                    activeColor: OraColors.purple,
                    onChanged: (v) => agora.seekMusic(v.toInt()),
                  ),
                  Row(
                    mainAxisAlignment: MainAxisAlignment.center,
                    children: [
                      IconButton.filled(
                        onPressed: agora.togglePauseMusic,
                        style: IconButton.styleFrom(
                          backgroundColor: OraColors.purple,
                        ),
                        icon: Icon(
                          agora.isMusicPaused
                              ? Icons.play_arrow_rounded
                              : Icons.pause_rounded,
                          color: Colors.white,
                        ),
                      ),
                      const SizedBox(width: 16),
                      IconButton.outlined(
                        onPressed: agora.stopMusic,
                        icon: Icon(Icons.stop_rounded, color: OraColors.rose),
                      ),
                    ],
                  ),
                  const SizedBox(height: 8),
                ],
                Row(
                  children: [
                    Icon(Icons.volume_up_rounded, color: pal.muted, size: 18),
                    Expanded(
                      child: Slider(
                        value: agora.musicVolume.toDouble(),
                        max: 100,
                        activeColor: OraColors.gold,
                        onChanged: (v) => agora.setMusicVolume(v.toInt()),
                      ),
                    ),
                    Text(
                      '${agora.musicVolume}%',
                      style: TextStyle(
                        color: pal.ink,
                        fontWeight: FontWeight.w800,
                        fontSize: 12,
                      ),
                    ),
                  ],
                ),
                const SizedBox(height: 10),
                ElevatedButton.icon(
                  onPressed: () async {
                    try {
                      final f = await FilePicker.pickFile(
                        type: FileType.audio,
                      );
                      if (f != null && f.path != null) {
                        final err = await agora.playDeviceSong(
                          filePath: f.path!,
                          title: f.name,
                        );
                        if (err != null) _toast(err);
                      }
                    } catch (e) {
                      _toast('Audio file select nahi ho saki: $e');
                    }
                  },
                  style: ElevatedButton.styleFrom(
                    backgroundColor: OraColors.purple,
                    foregroundColor: Colors.white,
                    padding: const EdgeInsets.symmetric(vertical: 14),
                    shape: RoundedRectangleBorder(
                      borderRadius: BorderRadius.circular(16),
                    ),
                  ),
                  icon: const Icon(Icons.library_music_rounded),
                  label: const Text(
                    'Device se Song Chalayein (Agora Sync)',
                    style: TextStyle(fontWeight: FontWeight.w800),
                  ),
                ),
              ],
            ),
          );
        },
      ),
    );
  }

  void _openRoomInfoSheet() {
    final pal = OraPalette(widget.store.isDark);
    final room = widget.room;
    showModalBottomSheet<void>(
      context: context,
      backgroundColor: pal.card,
      shape: const RoundedRectangleBorder(
        borderRadius: BorderRadius.vertical(top: Radius.circular(28)),
      ),
      builder: (ctx) => Padding(
        padding: const EdgeInsets.fromLTRB(18, 16, 18, 26),
        child: Column(
          mainAxisSize: MainAxisSize.min,
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Text(
              'Room Information',
              style: TextStyle(
                color: pal.ink,
                fontSize: 19,
                fontWeight: FontWeight.w900,
              ),
            ),
            const SizedBox(height: 12),
            _InfoRow(
              icon: Icons.badge_rounded,
              label: 'Room Name',
              value: room.title,
              pal: pal,
            ),
            _InfoRow(
              icon: Icons.fingerprint_rounded,
              label: 'Room ID',
              value: room.id,
              pal: pal,
              onTap: () {
                Clipboard.setData(ClipboardData(text: room.id));
                _toast('Room ID copy ho gaya');
              },
            ),
            _InfoRow(
              icon: Icons.music_note_rounded,
              label: 'Topic',
              value: room.category,
              pal: pal,
            ),
            _InfoRow(
              icon: Icons.weekend_rounded,
              label: 'Seats',
              value: '${room.seatCount} Seats',
              pal: pal,
            ),
            _InfoRow(
              icon: Icons.campaign_rounded,
              label: 'Announcement',
              value: room.announcement.isEmpty ? 'Koi announcement nahi' : room.announcement,
              pal: pal,
            ),
          ],
        ),
      ),
    );
  }

  void _openRoomSettingsSheet() {
    final pal = OraPalette(widget.store.isDark);
    final room = widget.room;
    final mod = widget.store.canModerate(room);
    if (!mod) {
      _toast('Room settings sirf Host ya Admin badal sakte hain');
      return;
    }
    final titleCtrl = TextEditingController(text: room.title);
    final annCtrl = TextEditingController(text: room.announcement);
    int seats = room.seatCount;

    showModalBottomSheet<void>(
      context: context,
      isScrollControlled: true,
      backgroundColor: pal.card,
      shape: const RoundedRectangleBorder(
        borderRadius: BorderRadius.vertical(top: Radius.circular(28)),
      ),
      builder: (ctx) => StatefulBuilder(
        builder: (ctx, setS) => Padding(
          padding: EdgeInsets.fromLTRB(
            18,
            16,
            18,
            MediaQuery.of(ctx).viewInsets.bottom + 24,
          ),
          child: Column(
            mainAxisSize: MainAxisSize.min,
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              Text(
                'Room Settings',
                style: TextStyle(
                  color: pal.ink,
                  fontSize: 18,
                  fontWeight: FontWeight.w900,
                ),
              ),
              const SizedBox(height: 12),
              TextField(
                controller: titleCtrl,
                style: TextStyle(color: pal.ink),
                decoration: InputDecoration(
                  labelText: 'Room Name',
                  labelStyle: TextStyle(color: pal.muted),
                  filled: true,
                  fillColor: pal.cardAlt,
                  border: OutlineInputBorder(
                    borderRadius: BorderRadius.circular(14),
                  ),
                ),
              ),
              const SizedBox(height: 10),
              TextField(
                controller: annCtrl,
                style: TextStyle(color: pal.ink),
                decoration: InputDecoration(
                  labelText: 'Announcement',
                  labelStyle: TextStyle(color: pal.muted),
                  filled: true,
                  fillColor: pal.cardAlt,
                  border: OutlineInputBorder(
                    borderRadius: BorderRadius.circular(14),
                  ),
                ),
              ),
              const SizedBox(height: 10),
              Row(
                children: [8, 12].map((count) {
                  final sel = seats == count;
                  return Expanded(
                    child: Padding(
                      padding: const EdgeInsets.symmetric(horizontal: 4),
                      child: ChoiceChip(
                        label: Center(child: Text('$count Seats')),
                        selected: sel,
                        selectedColor: OraColors.purple,
                        backgroundColor: pal.cardAlt,
                        labelStyle: TextStyle(
                          color: sel ? Colors.white : pal.ink,
                          fontWeight: FontWeight.w800,
                        ),
                        onSelected: (_) => setS(() => seats = count),
                      ),
                    ),
                  );
                }).toList(),
              ),
              const SizedBox(height: 10),
              SwitchListTile(
                value: room.isRoomMuted,
                activeTrackColor: OraColors.purple,
                title: Text(
                  'Room Audio Mute',
                  style: TextStyle(color: pal.ink, fontWeight: FontWeight.w700),
                ),
                onChanged: (_) {
                  widget.store.toggleRoomMute(room);
                  setS(() {});
                },
              ),
              const SizedBox(height: 8),
              ElevatedButton(
                onPressed: () {
                  widget.store.updateRoomSettings(
                    room,
                    title: titleCtrl.text,
                    announcement: annCtrl.text,
                    seatCount: seats,
                  );
                  Navigator.pop(ctx);
                  _toast('Room settings update ho gayi');
                },
                style: ElevatedButton.styleFrom(
                  backgroundColor: OraColors.purple,
                  foregroundColor: Colors.white,
                  padding: const EdgeInsets.symmetric(vertical: 14),
                  shape: RoundedRectangleBorder(
                    borderRadius: BorderRadius.circular(14),
                  ),
                ),
                child: const Text('Save Changes'),
              ),
            ],
          ),
        ),
      ),
    );
  }

  void _openGiftSheet([String? targetName]) {
    final pal = OraPalette(widget.store.isDark);
    final recipient = targetName ?? widget.room.hostName;
    showModalBottomSheet<void>(
      context: context,
      backgroundColor: pal.card,
      shape: const RoundedRectangleBorder(
        borderRadius: BorderRadius.vertical(top: Radius.circular(28)),
      ),
      builder: (ctx) => Padding(
        padding: const EdgeInsets.fromLTRB(16, 16, 16, 26),
        child: Column(
          mainAxisSize: MainAxisSize.min,
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            Row(
              children: [
                Text(
                  'Gift -> $recipient',
                  style: TextStyle(
                    color: pal.ink,
                    fontSize: 17,
                    fontWeight: FontWeight.w900,
                  ),
                ),
                const Spacer(),
                Container(
                  padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 4),
                  decoration: BoxDecoration(
                    color: pal.pill,
                    borderRadius: BorderRadius.circular(99),
                  ),
                  child: Text(
                    '🪙 ${widget.store.user.coins}',
                    style: TextStyle(
                      color: OraColors.gold,
                      fontWeight: FontWeight.w900,
                      fontSize: 13,
                    ),
                  ),
                ),
              ],
            ),
            const SizedBox(height: 14),
            if (OraStore.gifts.isEmpty)
              Padding(
                padding: const EdgeInsets.symmetric(vertical: 20),
                child: Text(
                  'Cloudflare R2 "gifts/" folder mein gift files (.png, .svga, .mp4, .json) upload karein.',
                  textAlign: TextAlign.center,
                  style: TextStyle(color: pal.muted, fontSize: 13),
                ),
              )
            else
              GridView.builder(
                shrinkWrap: true,
                physics: const NeverScrollableScrollPhysics(),
                itemCount: OraStore.gifts.length,
                gridDelegate: const SliverGridDelegateWithFixedCrossAxisCount(
                  crossAxisCount: 3,
                  mainAxisSpacing: 10,
                  crossAxisSpacing: 10,
                  childAspectRatio: 0.96,
                ),
                itemBuilder: (_, i) {
                  final g = OraStore.gifts[i];
                  return GestureDetector(
                    onTap: () {
                      final err = widget.store.sendGiftInRoom(
                        widget.room,
                        g,
                        recipient,
                      );
                      Navigator.pop(ctx);
                      if (err != null) _toast(err);
                    },
                    child: Container(
                      padding: const EdgeInsets.all(8),
                      decoration: BoxDecoration(
                        color: pal.cardAlt,
                        borderRadius: BorderRadius.circular(18),
                        border: Border.all(color: pal.border),
                      ),
                      child: Column(
                        mainAxisAlignment: MainAxisAlignment.center,
                        children: [
                          if (g.mediaUrl != null && g.mediaUrl!.isNotEmpty)
                            OraMediaView(
                              url: g.mediaUrl!,
                              mediaType: g.mediaType,
                              width: 40,
                              height: 40,
                            )
                          else
                            Text(g.emoji, style: const TextStyle(fontSize: 28)),
                          const SizedBox(height: 4),
                          Text(
                            g.name,
                            maxLines: 1,
                            overflow: TextOverflow.ellipsis,
                            style: TextStyle(
                              color: pal.ink,
                              fontWeight: FontWeight.w800,
                              fontSize: 12,
                            ),
                          ),
                          Text(
                            '🪙 ${g.price}',
                            style: const TextStyle(
                              color: OraColors.gold,
                              fontWeight: FontWeight.w800,
                              fontSize: 11,
                            ),
                          ),
                        ],
                      ),
                    ),
                  );
                },
              ),
          ],
        ),
      ),
    );
  }

  void _openUserProfilePopup(String targetName, {int? seatIndex}) {
    final store = widget.store;
    final room = widget.room;
    final pal = OraPalette(store.isDark);
    final isSelf = targetName == store.user.name;
    final prof = _findMemberProfile(targetName, seatIndex: seatIndex);
    final isTargetHost = targetName == room.hostName;
    final isTargetAdmin = room.adminNames.contains(targetName);
    final mod = store.canModerate(room);
    final atSeat = seatIndex ??
        room.seats.indexWhere((s) => s.occupantName == targetName);

    showModalBottomSheet<void>(
      context: context,
      isScrollControlled: true,
      backgroundColor: pal.card,
      shape: const RoundedRectangleBorder(
        borderRadius: BorderRadius.vertical(top: Radius.circular(30)),
      ),
      builder: (ctx) => StatefulBuilder(
        builder: (ctx, setS) {
          final isFollowed = store.followedUsers.contains(targetName);
          final isMuted = room.mutedUsers.contains(targetName);
          final seatLocked =
              atSeat >= 0 && atSeat < room.seats.length && room.seats[atSeat].isLocked;

          return Padding(
            padding: const EdgeInsets.fromLTRB(16, 12, 16, 24),
            child: Column(
              mainAxisSize: MainAxisSize.min,
              children: [
                Container(
                  width: 46,
                  height: 5,
                  decoration: BoxDecoration(
                    color: pal.borderStrong,
                    borderRadius: BorderRadius.circular(99),
                  ),
                ),
                const SizedBox(height: 16),
                Stack(
                  clipBehavior: Clip.none,
                  alignment: Alignment.topCenter,
                  children: [
                    Container(
                      margin: const EdgeInsets.only(top: 46),
                      padding: const EdgeInsets.fromLTRB(14, 58, 14, 16),
                      decoration: BoxDecoration(
                        color: pal.cardAlt,
                        borderRadius: BorderRadius.circular(22),
                        border: Border.all(color: pal.border),
                      ),
                      child: Column(
                        children: [
                          Text(
                            targetName,
                            style: TextStyle(
                              color: pal.ink,
                              fontSize: 21,
                              fontWeight: FontWeight.w900,
                            ),
                          ),
                          const SizedBox(height: 6),
                          Row(
                            mainAxisAlignment: MainAxisAlignment.center,
                            children: [
                              Text(
                                'UID: ${isSelf ? store.user.uid : (prof?.uid ?? 'Member')}',
                                style: TextStyle(
                                  color: pal.muted,
                                  fontWeight: FontWeight.w700,
                                  fontSize: 13,
                                ),
                              ),
                            ],
                          ),
                          const SizedBox(height: 10),
                          Wrap(
                            spacing: 8,
                            children: [
                              Container(
                                padding: const EdgeInsets.symmetric(
                                  horizontal: 10,
                                  vertical: 4,
                                ),
                                decoration: BoxDecoration(
                                  gradient: OraColors.brandGrad,
                                  borderRadius: BorderRadius.circular(99),
                                ),
                                child: Text(
                                  'Lv.${isSelf ? store.user.sendingLevel : (prof?.sendingLevel ?? 1)}',
                                  style: const TextStyle(
                                    color: Colors.white,
                                    fontSize: 11.5,
                                    fontWeight: FontWeight.w800,
                                  ),
                                ),
                              ),
                              if ((prof?.activeVipBadgeUrl ?? '').isNotEmpty)
                                OraMediaView(
                                  url: prof!.activeVipBadgeUrl!,
                                  width: 48,
                                  height: 22,
                                ),
                              if (isTargetHost || isTargetAdmin)
                                Container(
                                  padding: const EdgeInsets.symmetric(
                                    horizontal: 10,
                                    vertical: 4,
                                  ),
                                  decoration: BoxDecoration(
                                    gradient: OraColors.goldGrad,
                                    borderRadius: BorderRadius.circular(99),
                                  ),
                                  child: Text(
                                    isTargetHost ? 'Owner' : 'Admin',
                                    style: const TextStyle(
                                      color: Color(0xFF281500),
                                      fontSize: 11.5,
                                      fontWeight: FontWeight.w900,
                                    ),
                                  ),
                                ),
                            ],
                          ),
                        ],
                      ),
                    ),
                    GestureDetector(
                      onTap: () {
                        Navigator.pop(ctx);
                        Navigator.of(context).push(
                          MaterialPageRoute<void>(
                            builder: (_) => UserProfileWallScreen(
                              store: store,
                              profile: prof ?? UserProfile(uid: 'Member', name: targetName),
                              isMe: isSelf,
                            ),
                          ),
                        );
                      },
                      child: AvatarWithFrame(
                        name: targetName,
                        photoB64: isSelf ? store.user.photoB64 : null,
                        photoUrl: isSelf ? store.user.photoUrl : prof?.photoUrl,
                        frameId: isSelf ? store.user.activeFrameId : prof?.activeFrameId,
                        frameUrl: isSelf ? store.user.activeFrameUrl : prof?.activeFrameUrl,
                        size: 88,
                      ),
                    ),
                  ],
                ),
                const SizedBox(height: 12),
                if (isSelf)
                  Row(
                    children: [
                      if (atSeat >= 0)
                        Expanded(
                          child: _PopupActionTile(
                            icon: Icons.weekend_rounded,
                            label: 'Seat Leave',
                            pal: pal,
                            onTap: () {
                              store.leaveMySeat(room);
                              Navigator.pop(ctx);
                            },
                          ),
                        ),
                      if (atSeat >= 0) const SizedBox(width: 10),
                      Expanded(
                        child: _PopupActionTile(
                          icon: Icons.card_giftcard_rounded,
                          label: 'Gifting',
                          pal: pal,
                          onTap: () {
                            Navigator.pop(ctx);
                            _openGiftSheet();
                          },
                        ),
                      ),
                    ],
                  )
                else ...[
                  if (mod)
                    GridView.count(
                      shrinkWrap: true,
                      physics: const NeverScrollableScrollPhysics(),
                      crossAxisCount: 3,
                      mainAxisSpacing: 8,
                      crossAxisSpacing: 8,
                      childAspectRatio: 1.35,
                      children: [
                        _PopupActionTile(
                          icon: isMuted ? Icons.mic_rounded : Icons.mic_off_rounded,
                          label: isMuted ? 'Unmute' : 'Mute Mic',
                          pal: pal,
                          onTap: () {
                            store.toggleMuteTarget(room, targetName);
                            setS(() {});
                          },
                        ),
                        _PopupActionTile(
                          icon: seatLocked
                              ? Icons.lock_open_rounded
                              : Icons.lock_rounded,
                          label: seatLocked ? 'Unlock' : 'Lock Seat',
                          pal: pal,
                          onTap: () {
                            if (atSeat >= 0) {
                              store.toggleSeatLock(room, atSeat);
                              Navigator.pop(ctx);
                            }
                          },
                        ),
                        _PopupActionTile(
                          icon: Icons.weekend_rounded,
                          label: 'Remove',
                          pal: pal,
                          onTap: () {
                            store.kickFromSeatOrRoom(room, targetName);
                            Navigator.pop(ctx);
                          },
                        ),
                        _PopupActionTile(
                          icon: Icons.exit_to_app_rounded,
                          label: 'Kick',
                          pal: pal,
                          onTap: () {
                            store.kickFromSeatOrRoom(
                              room,
                              targetName,
                              fullKick: true,
                            );
                            Navigator.pop(ctx);
                          },
                        ),
                        _PopupActionTile(
                          icon: Icons.shield_rounded,
                          label: isTargetAdmin ? 'Unadmin' : 'Make Admin',
                          pal: pal,
                          onTap: () {
                            store.toggleAdmin(room, targetName);
                            setS(() {});
                          },
                        ),
                        _PopupActionTile(
                          icon: Icons.chat_bubble_rounded,
                          label: 'Chat',
                          pal: pal,
                          onTap: () {
                            Navigator.pop(ctx);
                            store.leaveActiveRoom();
                            store.switchTab(NavTab.messages);
                            store.openDirectChat(targetName);
                          },
                        ),
                      ],
                    ),
                  const SizedBox(height: 12),
                  Row(
                    children: [
                      Expanded(
                        child: OutlinedButton.icon(
                          onPressed: () {
                            store.toggleFollow(targetName);
                            setS(() {});
                          },
                          style: OutlinedButton.styleFrom(
                            padding: const EdgeInsets.symmetric(vertical: 13),
                            side: BorderSide(color: pal.borderStrong),
                            shape: RoundedRectangleBorder(
                              borderRadius: BorderRadius.circular(16),
                            ),
                          ),
                          icon: Icon(
                            isFollowed ? Icons.check_rounded : Icons.add_rounded,
                            color: pal.accent,
                          ),
                          label: Text(
                            isFollowed ? 'Following' : 'Follow',
                            style: TextStyle(
                              color: pal.ink,
                              fontWeight: FontWeight.w800,
                            ),
                          ),
                        ),
                      ),
                      const SizedBox(width: 10),
                      Expanded(
                        child: GestureDetector(
                          onTap: () {
                            Navigator.pop(ctx);
                            _openGiftSheet(targetName);
                          },
                          child: Container(
                            height: 48,
                            decoration: BoxDecoration(
                              gradient: OraColors.brandGrad,
                              borderRadius: BorderRadius.circular(16),
                            ),
                            child: const Row(
                              mainAxisAlignment: MainAxisAlignment.center,
                              children: [
                                Icon(
                                  Icons.card_giftcard_rounded,
                                  color: Colors.white,
                                  size: 18,
                                ),
                                SizedBox(width: 6),
                                Text(
                                  'Send Gift',
                                  style: TextStyle(
                                    color: Colors.white,
                                    fontWeight: FontWeight.w800,
                                  ),
                                ),
                              ],
                            ),
                          ),
                        ),
                      ),
                    ],
                  ),
                ],
              ],
            ),
          );
        },
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    final store = widget.store;
    final room = widget.room;
    final joined = store.joinedRoomIds.contains(room.id);
    final themeCols =
        OraColors.roomThemes[room.themeIndex % OraColors.roomThemes.length];
    final hasWallpaper =
        room.wallpaperUrl != null && room.wallpaperUrl!.isNotEmpty;

    final hostSeat = room.seats.isNotEmpty ? room.seats.first : RoomSeat(index: 0);
    final guestSeats = room.seats.skip(1).toList();

    return Scaffold(
      backgroundColor: OraColors.royalBg,
      body: Stack(
        fit: StackFit.expand,
        children: [
          // Room Background Wallpaper Layer ONLY (never room card/avatar photo)
          RepaintBoundary(
            child: Container(
              decoration: BoxDecoration(
                gradient: LinearGradient(
                  colors: themeCols,
                  begin: Alignment.topCenter,
                  end: Alignment.bottomCenter,
                ),
              ),
              child: hasWallpaper
                  ? Stack(
                      fit: StackFit.expand,
                      children: [
                        OraMediaView(
                          url: room.wallpaperUrl!,
                          mediaType: room.wallpaperMediaType,
                          fit: BoxFit.cover,
                        ),
                        Container(color: ac(Colors.black, 0.44)),
                      ],
                    )
                  : null,
            ),
          ),
          SafeArea(
            child: Stack(
              children: [
                Column(
                  children: [
                  // Room Topbar — Clean Frosted Glass Pills (no green!)
                  Padding(
                    padding: const EdgeInsets.fromLTRB(12, 8, 12, 6),
                    child: Row(
                      children: [
                        Expanded(
                          child: GestureDetector(
                            onTap: _openRoomInfoSheet,
                            child: Container(
                              padding: const EdgeInsets.fromLTRB(4, 4, 8, 4),
                              decoration: BoxDecoration(
                                color: ac(Colors.white, 0.1),
                                borderRadius: BorderRadius.circular(99),
                                border: Border.all(color: ac(Colors.white, 0.18)),
                              ),
                              child: Row(
                                children: [
                                  AvatarWithFrame(
                                    name: room.title,
                                    photoB64: room.coverB64,
                                    photoUrl: room.photoUrl,
                                    size: 34,
                                  ),
                                  const SizedBox(width: 8),
                                  Expanded(
                                    child: Column(
                                      crossAxisAlignment: CrossAxisAlignment.start,
                                      mainAxisSize: MainAxisSize.min,
                                      children: [
                                        Text(
                                          room.title,
                                          maxLines: 1,
                                          overflow: TextOverflow.ellipsis,
                                          style: const TextStyle(
                                            color: Colors.white,
                                            fontWeight: FontWeight.w800,
                                            fontSize: 13.5,
                                          ),
                                        ),
                                        Text(
                                          'ID: ${room.id}',
                                          style: TextStyle(
                                            color: ac(Colors.white, 0.72),
                                            fontSize: 10.5,
                                            fontWeight: FontWeight.w600,
                                          ),
                                        ),
                                      ],
                                    ),
                                  ),
                                  GestureDetector(
                                    onTap: () => store.toggleJoinRoom(room),
                                    child: Container(
                                      padding: const EdgeInsets.symmetric(
                                        horizontal: 10,
                                        vertical: 5,
                                      ),
                                      decoration: BoxDecoration(
                                        gradient: joined ? null : OraColors.brandGrad,
                                        color: joined
                                            ? ac(OraColors.purple, 0.35)
                                            : null,
                                        borderRadius: BorderRadius.circular(99),
                                        border: joined
                                            ? Border.all(
                                                color: ac(OraColors.goldLight, 0.5),
                                              )
                                            : null,
                                      ),
                                      child: Row(
                                        mainAxisSize: MainAxisSize.min,
                                        children: [
                                          Icon(
                                            joined
                                                ? Icons.check_rounded
                                                : Icons.add_rounded,
                                            color: Colors.white,
                                            size: 13,
                                          ),
                                          const SizedBox(width: 3),
                                          Text(
                                            joined ? 'Joined' : 'Join',
                                            style: const TextStyle(
                                              color: Colors.white,
                                              fontSize: 11,
                                              fontWeight: FontWeight.w800,
                                            ),
                                          ),
                                        ],
                                      ),
                                    ),
                                  ),
                                ],
                              ),
                            ),
                          ),
                        ),
                        const SizedBox(width: 8),
                        GestureDetector(
                          onTap: _openMembersSheet,
                          child: Container(
                            height: 38,
                            padding: const EdgeInsets.symmetric(horizontal: 12),
                            decoration: BoxDecoration(
                              color: ac(Colors.white, 0.12),
                              borderRadius: BorderRadius.circular(99),
                              border: Border.all(color: ac(Colors.white, 0.2)),
                            ),
                            child: Row(
                              mainAxisSize: MainAxisSize.min,
                              children: [
                                const Icon(
                                  Icons.people_alt_rounded,
                                  color: Colors.white,
                                  size: 16,
                                ),
                                const SizedBox(width: 5),
                                Text(
                                  '${room.memberNames.length}',
                                  style: const TextStyle(
                                    color: Colors.white,
                                    fontWeight: FontWeight.w800,
                                    fontSize: 13,
                                  ),
                                ),
                              ],
                            ),
                          ),
                        ),
                        const SizedBox(width: 8),
                        GestureDetector(
                          key: _powerButtonKey,
                          onTap: _openPowerMenu,
                          child: Container(
                            width: 38,
                            height: 38,
                            decoration: BoxDecoration(
                              shape: BoxShape.circle,
                              color: ac(Colors.white, 0.12),
                              border: Border.all(color: ac(Colors.white, 0.2)),
                            ),
                            child: const Icon(
                              Icons.power_settings_new_rounded,
                              color: Colors.white,
                              size: 19,
                            ),
                          ),
                        ),
                      ],
                    ),
                  ),

                  // Host Throne Seat + Guest Seats (isolated RepaintBoundary -> zero splash)
                  RepaintBoundary(
                    child: Column(
                      mainAxisSize: MainAxisSize.min,
                      children: [
                        const SizedBox(height: 6),
                        RoomSeatTile(
                          seat: hostSeat,
                          isHostSeat: true,
                          isMe: hostSeat.occupantUid == store.user.uid ||
                              hostSeat.occupantName == store.user.name,
                          onTap: () => _onTapSeat(hostSeat),
                        ),
                        const SizedBox(height: 10),
                        Padding(
                          padding: const EdgeInsets.symmetric(horizontal: 10),
                          child: GridView.builder(
                            shrinkWrap: true,
                            physics: const NeverScrollableScrollPhysics(),
                            itemCount: guestSeats.length,
                            gridDelegate:
                                const SliverGridDelegateWithFixedCrossAxisCount(
                              crossAxisCount: 4,
                              mainAxisSpacing: 8,
                              crossAxisSpacing: 6,
                              childAspectRatio: 0.85,
                            ),
                            itemBuilder: (_, i) {
                              final s = guestSeats[i];
                              return RoomSeatTile(
                                seat: s,
                                isHostSeat: false,
                                isMe: s.occupantUid == store.user.uid ||
                                    s.occupantName == store.user.name,
                                onTap: () => _onTapSeat(s),
                              );
                            },
                          ),
                        ),
                      ],
                    ),
                  ),

                  const SizedBox(height: 8),

                  // Live Chat Feed
                  Expanded(
                    child: ListView.builder(
                      controller: _scrollCtrl,
                      padding: const EdgeInsets.symmetric(
                        horizontal: 12,
                        vertical: 4,
                      ),
                      itemCount: room.messages.length,
                      itemBuilder: (_, i) {
                        final m = room.messages[i];
                        final bubbleItem = OraStore.findCatalogItem(m.bubbleId);
                        final bubbleUrl = m.bubbleUrl ?? bubbleItem?.url;
                        final ns = m.bubbleNineSlice ?? bubbleItem?.nineSlice;

                        return Align(
                          alignment: Alignment.centerLeft,
                          child: GestureDetector(
                            onTap: m.isSystem
                                ? null
                                : () => _openUserProfilePopup(m.senderName),
                            child: NineSliceBubbleContainer(
                              imageUrl: bubbleUrl,
                              nineSlice: ns,
                              isGift: m.isGift,
                              isSystem: m.isSystem,
                              child: RichText(
                                text: TextSpan(
                                  children: [
                                    TextSpan(
                                      text: '${m.senderName}: ',
                                      style: const TextStyle(
                                        color: OraColors.goldLight,
                                        fontWeight: FontWeight.w800,
                                        fontSize: 12.5,
                                      ),
                                    ),
                                    TextSpan(
                                      text: m.text,
                                      style: const TextStyle(
                                        color: Colors.white,
                                        fontWeight: FontWeight.w500,
                                        fontSize: 12.5,
                                      ),
                                    ),
                                  ],
                                ),
                              ),
                            ),
                          ),
                        );
                      },
                    ),
                  ),

                  // Bottom Room Controls Bar
                  Padding(
                    padding: const EdgeInsets.fromLTRB(10, 6, 10, 12),
                    child: Row(
                      children: [
                        Expanded(
                          child: Container(
                            height: 44,
                            padding: const EdgeInsets.symmetric(horizontal: 10),
                            decoration: BoxDecoration(
                              color: ac(Colors.white, 0.1),
                              borderRadius: BorderRadius.circular(99),
                              border: Border.all(color: ac(Colors.white, 0.18)),
                            ),
                            child: Row(
                              children: [
                                Expanded(
                                  child: TextField(
                                    controller: _msgCtrl,
                                    style: const TextStyle(
                                      color: Colors.white,
                                      fontSize: 14,
                                    ),
                                    decoration: InputDecoration(
                                      hintText: 'Say hi...',
                                      hintStyle: TextStyle(
                                        color: ac(Colors.white, 0.65),
                                        fontSize: 13.5,
                                      ),
                                      border: InputBorder.none,
                                      isDense: true,
                                    ),
                                  ),
                                ),
                                GestureDetector(
                                  onTap: () {
                                    final err = store.sendRoomMessage(
                                      room,
                                      _msgCtrl.text,
                                    );
                                    _msgCtrl.clear();
                                    if (err != null) _toast(err);
                                    WidgetsBinding.instance
                                        .addPostFrameCallback((_) {
                                      if (_scrollCtrl.hasClients) {
                                        _scrollCtrl.jumpTo(
                                          _scrollCtrl.position.maxScrollExtent,
                                        );
                                      }
                                    });
                                  },
                                  child: Container(
                                    width: 32,
                                    height: 32,
                                    decoration: const BoxDecoration(
                                      shape: BoxShape.circle,
                                      gradient: OraColors.brandGrad,
                                    ),
                                    child: const Icon(
                                      Icons.send_rounded,
                                      color: Colors.white,
                                      size: 16,
                                    ),
                                  ),
                                ),
                              ],
                            ),
                          ),
                        ),
                        const SizedBox(width: 6),
                        _CircleRoomBtn(
                          icon: store.micMuted
                              ? Icons.mic_off_rounded
                              : Icons.mic_rounded,
                          active: !store.micMuted,
                          onTap: store.toggleMic,
                        ),
                        const SizedBox(width: 6),
                        _CircleRoomBtn(
                          icon: store.speakerMuted
                              ? Icons.volume_off_rounded
                              : Icons.volume_up_rounded,
                          active: !store.speakerMuted,
                          onTap: store.toggleSpeaker,
                        ),
                        const SizedBox(width: 6),
                        GestureDetector(
                          onTap: () => _openGiftSheet(),
                          child: Container(
                            width: 42,
                            height: 42,
                            decoration: BoxDecoration(
                              shape: BoxShape.circle,
                              gradient: OraColors.brandGrad,
                              boxShadow: [
                                BoxShadow(
                                  color: ac(OraColors.pink, 0.4),
                                  blurRadius: 10,
                                ),
                              ],
                            ),
                            child: const Icon(
                              Icons.card_giftcard_rounded,
                              color: Colors.white,
                              size: 20,
                            ),
                          ),
                        ),
                        const SizedBox(width: 6),
                        _CircleRoomBtn(
                          icon: Icons.music_note_rounded,
                          active: store.agora.isMusicPlaying || room.music.isPlaying,
                          onTap: _openMusicPlayerSheet,
                        ),
                        const SizedBox(width: 6),
                        _CircleRoomBtn(
                          icon: Icons.grid_view_rounded,
                          active: true,
                          onTap: _openRoomMenuGrid,
                        ),
                      ],
                    ),
                  ),
                ],
              ),
              if (store.activeGiftBanner != null)
                Positioned(
                  top: 62,
                  left: 0,
                  right: 0,
                  child: GiftBannerOverlay(event: store.activeGiftBanner!),
                ),
              if (store.activeEntryEvent != null) ...[
                if (store.activeEntryEvent!.mediaUrl != null &&
                    store.activeEntryEvent!.mediaUrl!.isNotEmpty)
                  Positioned.fill(
                    child: IgnorePointer(
                      child: Container(
                        color: ac(Colors.black, 0.22),
                        alignment: Alignment.center,
                        child: OraMediaView(
                          url: store.activeEntryEvent!.mediaUrl!,
                          mediaType: store.activeEntryEvent!.mediaType,
                          width: MediaQuery.of(context).size.width * 0.92,
                          height: MediaQuery.of(context).size.height * 0.65,
                          fit: BoxFit.contain,
                        ),
                      ),
                    ),
                  ),
                Positioned(
                  top: 66,
                  left: 16,
                  right: 16,
                  child: IgnorePointer(
                    child: TweenAnimationBuilder<double>(
                      tween: Tween(begin: 1.0, end: 0.0),
                      duration: const Duration(milliseconds: 420),
                      curve: Curves.easeOutCubic,
                      builder: (_, frac, child) => Transform.translate(
                        offset: Offset(frac * 220, 0),
                        child: child,
                      ),
                      child: Container(
                        padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 8),
                        decoration: BoxDecoration(
                          gradient: OraColors.brandGrad,
                          borderRadius: BorderRadius.circular(99),
                          border: Border.all(color: OraColors.goldLight, width: 1.5),
                          boxShadow: [
                            BoxShadow(
                              color: ac(OraColors.gold, 0.45),
                              blurRadius: 18,
                            ),
                          ],
                        ),
                        child: Row(
                          children: [
                            AvatarWithFrame(
                              name: store.activeEntryEvent!.userName,
                              photoUrl: store.activeEntryEvent!.userPhotoUrl,
                              frameUrl: store.activeEntryEvent!.frameUrl,
                              size: 40,
                            ),
                            const SizedBox(width: 10),
                            Expanded(
                              child: Column(
                                crossAxisAlignment: CrossAxisAlignment.start,
                                mainAxisSize: MainAxisSize.min,
                                children: [
                                  Row(
                                    children: [
                                      Flexible(
                                        child: Text(
                                          store.activeEntryEvent!.userName,
                                          maxLines: 1,
                                          overflow: TextOverflow.ellipsis,
                                          style: const TextStyle(
                                            color: OraColors.goldLight,
                                            fontWeight: FontWeight.w900,
                                            fontSize: 13.5,
                                          ),
                                        ),
                                      ),
                                      if (store.activeEntryEvent!.vipLevel >= 1) ...[
                                        const SizedBox(width: 6),
                                        Container(
                                          padding: const EdgeInsets.symmetric(
                                            horizontal: 6,
                                            vertical: 1,
                                          ),
                                          decoration: BoxDecoration(
                                            gradient: OraColors.goldGrad,
                                            borderRadius: BorderRadius.circular(99),
                                          ),
                                          child: Text(
                                            'VIP${store.activeEntryEvent!.vipLevel}',
                                            style: const TextStyle(
                                              color: Color(0xFF281500),
                                              fontSize: 9.5,
                                              fontWeight: FontWeight.w900,
                                            ),
                                          ),
                                        ),
                                      ],
                                    ],
                                  ),
                                  const Text(
                                    'Royal Entry ke saath room me aaye ✨',
                                    style: TextStyle(
                                      color: Colors.white,
                                      fontSize: 11.5,
                                      fontWeight: FontWeight.w700,
                                    ),
                                  ),
                                ],
                              ),
                            ),
                          ],
                        ),
                      ),
                    ),
                  ),
                ),
              ],
            ],
          ),
        ),
      ],
      ),
    );
  }
}

class _CircleRoomBtn extends StatelessWidget {
  final IconData icon;
  final bool active;
  final VoidCallback onTap;

  const _CircleRoomBtn({
    required this.icon,
    required this.active,
    required this.onTap,
  });

  @override
  Widget build(BuildContext context) {
    return GestureDetector(
      onTap: onTap,
      child: Container(
        width: 42,
        height: 42,
        decoration: BoxDecoration(
          shape: BoxShape.circle,
          color: ac(Colors.white, active ? 0.12 : 0.05),
          border: Border.all(
            color: ac(active ? Colors.white : OraColors.rose, 0.28),
          ),
        ),
        child: Icon(
          icon,
          color: active ? Colors.white : OraColors.rose,
          size: 20,
        ),
      ),
    );
  }
}

class _CompactPowerOption extends StatelessWidget {
  final IconData icon;
  final String title;
  final Color color;
  final OraPalette pal;

  const _CompactPowerOption({
    required this.icon,
    required this.title,
    required this.color,
    required this.pal,
  });

  @override
  Widget build(BuildContext context) {
    return Row(
      children: [
        Container(
          width: 29,
          height: 29,
          decoration: BoxDecoration(
            color: color.withValues(alpha: 0.14),
            borderRadius: BorderRadius.circular(9),
          ),
          child: Icon(icon, color: color, size: 17),
        ),
        const SizedBox(width: 9),
        Expanded(
          child: Text(
            title,
            style: TextStyle(color: pal.ink, fontSize: 12.5, fontWeight: FontWeight.w800),
          ),
        ),
      ],
    );
  }
}

class _PopupActionTile extends StatelessWidget {
  final IconData icon;
  final String label;
  final OraPalette pal;
  final VoidCallback onTap;

  const _PopupActionTile({
    required this.icon,
    required this.label,
    required this.pal,
    required this.onTap,
  });

  @override
  Widget build(BuildContext context) {
    return GestureDetector(
      onTap: onTap,
      child: Container(
        padding: const EdgeInsets.symmetric(vertical: 10, horizontal: 6),
        decoration: BoxDecoration(
          color: pal.cardAlt,
          borderRadius: BorderRadius.circular(16),
          border: Border.all(color: pal.border),
        ),
        child: Column(
          mainAxisAlignment: MainAxisAlignment.center,
          children: [
            Icon(icon, color: pal.accent, size: 20),
            const SizedBox(height: 5),
            Text(
              label,
              maxLines: 1,
              overflow: TextOverflow.ellipsis,
              style: TextStyle(
                color: pal.ink,
                fontSize: 11.5,
                fontWeight: FontWeight.w800,
              ),
            ),
          ],
        ),
      ),
    );
  }
}

class _InfoRow extends StatelessWidget {
  final IconData icon;
  final String label;
  final String value;
  final OraPalette pal;
  final VoidCallback? onTap;

  const _InfoRow({
    required this.icon,
    required this.label,
    required this.value,
    required this.pal,
    this.onTap,
  });

  @override
  Widget build(BuildContext context) {
    return GestureDetector(
      onTap: onTap,
      child: Container(
        margin: const EdgeInsets.only(bottom: 8),
        padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 11),
        decoration: BoxDecoration(
          color: pal.cardAlt,
          borderRadius: BorderRadius.circular(14),
          border: Border.all(color: pal.border),
        ),
        child: Row(
          children: [
            Icon(icon, color: pal.accent, size: 19),
            const SizedBox(width: 10),
            Text(
              label,
              style: TextStyle(
                color: pal.muted,
                fontWeight: FontWeight.w700,
                fontSize: 13,
              ),
            ),
            const Spacer(),
            Flexible(
              child: Text(
                value,
                maxLines: 1,
                overflow: TextOverflow.ellipsis,
                style: TextStyle(
                  color: pal.ink,
                  fontWeight: FontWeight.w800,
                  fontSize: 13,
                ),
              ),
            ),
          ],
        ),
      ),
    );
  }
}

class _MenuGridSpec {
  final IconData icon;
  final String label;
  final Color color;
  final VoidCallback onTap;

  const _MenuGridSpec({
    required this.icon,
    required this.label,
    required this.color,
    required this.onTap,
  });
}
