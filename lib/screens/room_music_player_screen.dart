import 'dart:async';

import 'package:file_picker/file_picker.dart';
import 'package:flutter/material.dart';
import 'package:permission_handler/permission_handler.dart';

import '../models/ora_models.dart';
import '../state/ora_store.dart';
import '../theme/ora_theme.dart';

class RoomMusicPlayerScreen extends StatefulWidget {
  final OraStore store;
  final VoiceRoom room;

  const RoomMusicPlayerScreen({
    super.key,
    required this.store,
    required this.room,
  });

  @override
  State<RoomMusicPlayerScreen> createState() => _RoomMusicPlayerScreenState();
}

class _RoomMusicPlayerScreenState extends State<RoomMusicPlayerScreen>
    with SingleTickerProviderStateMixin {
  final _searchCtrl = TextEditingController();
  late final AnimationController _discCtrl;
  String _query = '';
  double? _dragSeekMs;

  @override
  void initState() {
    super.initState();
    _discCtrl = AnimationController(
      vsync: this,
      duration: const Duration(seconds: 10),
    );
    widget.store.addListener(_syncDisc);
    _syncDisc();
    if (widget.store.deviceSongs.isEmpty) {
      unawaited(widget.store.loadDeviceSongs(requestPermission: true));
    }
  }

  void _syncDisc() {
    final agora = widget.store.agora;
    final playing = agora.isMusicPlaying && !agora.isMusicPaused;
    if (playing && !_discCtrl.isAnimating) {
      _discCtrl.repeat();
    } else if (!playing && _discCtrl.isAnimating) {
      _discCtrl.stop();
    }
  }

  @override
  void dispose() {
    widget.store.removeListener(_syncDisc);
    _discCtrl.dispose();
    _searchCtrl.dispose();
    super.dispose();
  }

  void _toast(String msg) {
    if (!mounted) return;
    ScaffoldMessenger.of(context).showSnackBar(
      SnackBar(
        content: Text(msg),
        behavior: SnackBarBehavior.floating,
        shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(14)),
      ),
    );
  }

  String _fmtMs(int ms) {
    final totalSec = (ms ~/ 1000).clamp(0, 359999);
    final hrs = totalSec ~/ 3600;
    final mins = (totalSec % 3600) ~/ 60;
    final secs = totalSec % 60;
    final mStr = mins.toString().padLeft(2, '0');
    final sStr = secs.toString().padLeft(2, '0');
    return hrs > 0 ? '$hrs:$mStr:$sStr' : '$mStr:$sStr';
  }

  Future<void> _pickAudioFile() async {
    try {
      final f = await FilePicker.pickFile(type: FileType.audio);
      if (f == null || f.path == null || f.path!.isEmpty) return;
      final song = LocalSong(
        id: 'picked_${DateTime.now().microsecondsSinceEpoch}',
        title: f.name.replaceAll(RegExp(r'\.[a-zA-Z0-9]+$'), ''),
        artist: 'Device File',
        durationMs: 0,
        uri: f.path!,
        path: f.path!,
      );
      widget.store.addCustomPickedSongs([song]);
      final err = await widget.store.playLocalSong(song);
      if (err != null) _toast(err);
    } catch (e) {
      _toast('Audio file select nahi ho saki: $e');
    }
  }

  IconData _repeatIcon(MusicRepeatMode mode) {
    switch (mode) {
      case MusicRepeatMode.sequentialAll:
        return Icons.repeat_rounded;
      case MusicRepeatMode.repeatOne:
        return Icons.repeat_one_rounded;
      case MusicRepeatMode.shuffle:
        return Icons.shuffle_rounded;
    }
  }

  String _repeatLabel(MusicRepeatMode mode) {
    switch (mode) {
      case MusicRepeatMode.sequentialAll:
        return 'Auto Next';
      case MusicRepeatMode.repeatOne:
        return 'Repeat 1';
      case MusicRepeatMode.shuffle:
        return 'Shuffle';
    }
  }

  @override
  Widget build(BuildContext context) {
    final store = widget.store;
    final pal = OraPalette(store.isDark);

    return AnimatedBuilder(
      animation: store,
      builder: (_, __) {
        final agora = store.agora;
        final current = store.currentSong;
        final roomMusic = widget.room.music;
        final isPlayingNow = agora.isMusicPlaying && !agora.isMusicPaused;
        final hasLocalTrack = current != null || agora.isMusicPlaying;

        final displayTitle = current?.title ??
            agora.currentSongTitle ??
            (roomMusic.title.isNotEmpty
                ? roomMusic.title
                : 'Koi song select nahi hai');
        final displayArtist = current != null
            ? '${current.artist} • Agora Room Sync'
            : (roomMusic.title.isNotEmpty
                ? 'DJ: ${roomMusic.djName} • Room me chal raha hai'
                : 'Phone library se song chunein (ek ke baad ek chalega)');

        final rawDuration = agora.musicDurationMs > 0
            ? agora.musicDurationMs
            : (current?.durationMs ?? 0);
        final safeMax = rawDuration > 0 ? rawDuration : 1;
        final currentPos = (_dragSeekMs ?? agora.musicPositionMs.toDouble())
            .clamp(0.0, safeMax.toDouble());

        final q = _query.trim().toLowerCase();
        final songs = q.isEmpty
            ? store.deviceSongs
            : store.deviceSongs
                .where(
                  (s) =>
                      s.title.toLowerCase().contains(q) ||
                      s.artist.toLowerCase().contains(q),
                )
                .toList();

        return Scaffold(
          backgroundColor: pal.bg,
          appBar: AppBar(
            backgroundColor: Colors.transparent,
            elevation: 0,
            foregroundColor: pal.ink,
            title: const Text(
              'Room Music Player',
              style: TextStyle(fontWeight: FontWeight.w900, fontSize: 18),
            ),
            actions: [
              IconButton(
                tooltip: 'Add Audio File',
                onPressed: _pickAudioFile,
                icon: const Icon(Icons.playlist_add_rounded),
              ),
              IconButton(
                tooltip: 'Refresh Library',
                onPressed: () =>
                    store.loadDeviceSongs(requestPermission: true),
                icon: const Icon(Icons.refresh_rounded),
              ),
            ],
          ),
          body: Column(
            children: [
              // Now Playing Console Card
              Container(
                margin: const EdgeInsets.fromLTRB(16, 4, 16, 12),
                padding: const EdgeInsets.all(16),
                decoration: BoxDecoration(
                  gradient: LinearGradient(
                    colors: [
                      const Color(0xFF21123E),
                      const Color(0xFF140D27),
                    ],
                    begin: Alignment.topLeft,
                    end: Alignment.bottomRight,
                  ),
                  borderRadius: BorderRadius.circular(26),
                  border: Border.all(color: ac(OraColors.purple, 0.45)),
                  boxShadow: [
                    BoxShadow(
                      color: ac(OraColors.purple, 0.25),
                      blurRadius: 22,
                      offset: const Offset(0, 8),
                    ),
                  ],
                ),
                child: Column(
                  children: [
                    Row(
                      children: [
                        RotationTransition(
                          turns: _discCtrl,
                          child: Container(
                            width: 68,
                            height: 68,
                            decoration: BoxDecoration(
                              shape: BoxShape.circle,
                              gradient: OraColors.brandGrad,
                              border: Border.all(
                                color: OraColors.goldLight,
                                width: 2,
                              ),
                              boxShadow: [
                                BoxShadow(
                                  color: ac(OraColors.pink, 0.4),
                                  blurRadius: 16,
                                ),
                              ],
                            ),
                            child: Stack(
                              alignment: Alignment.center,
                              children: [
                                Container(
                                  width: 24,
                                  height: 24,
                                  decoration: BoxDecoration(
                                    shape: BoxShape.circle,
                                    color: const Color(0xFF140D27),
                                    border: Border.all(
                                      color: Colors.white54,
                                      width: 2,
                                    ),
                                  ),
                                ),
                                Icon(
                                  isPlayingNow
                                      ? Icons.graphic_eq_rounded
                                      : Icons.music_note_rounded,
                                  color: Colors.white,
                                  size: 16,
                                ),
                              ],
                            ),
                          ),
                        ),
                        const SizedBox(width: 14),
                        Expanded(
                          child: Column(
                            crossAxisAlignment: CrossAxisAlignment.start,
                            children: [
                              Container(
                                padding: const EdgeInsets.symmetric(
                                  horizontal: 8,
                                  vertical: 3,
                                ),
                                decoration: BoxDecoration(
                                  color: ac(OraColors.gold, 0.18),
                                  borderRadius: BorderRadius.circular(99),
                                ),
                                child: Text(
                                  isPlayingNow
                                      ? 'NOW PLAYING • ${_repeatLabel(store.musicRepeatMode)}'
                                      : 'AGORA MUSIC • ${_repeatLabel(store.musicRepeatMode)}',
                                  style: const TextStyle(
                                    color: OraColors.goldLight,
                                    fontSize: 9.5,
                                    fontWeight: FontWeight.w900,
                                    letterSpacing: 0.4,
                                  ),
                                ),
                              ),
                              const SizedBox(height: 6),
                              Text(
                                displayTitle,
                                maxLines: 1,
                                overflow: TextOverflow.ellipsis,
                                style: const TextStyle(
                                  color: Colors.white,
                                  fontWeight: FontWeight.w900,
                                  fontSize: 16,
                                ),
                              ),
                              const SizedBox(height: 2),
                              Text(
                                displayArtist,
                                maxLines: 1,
                                overflow: TextOverflow.ellipsis,
                                style: TextStyle(
                                  color: ac(Colors.white, 0.72),
                                  fontSize: 12,
                                  fontWeight: FontWeight.w600,
                                ),
                              ),
                            ],
                          ),
                        ),
                      ],
                    ),
                    const SizedBox(height: 12),
                    // Seek Bar + Timestamps
                    Row(
                      children: [
                        Text(
                          _fmtMs(currentPos.round()),
                          style: TextStyle(
                            color: ac(Colors.white, 0.72),
                            fontSize: 11,
                            fontWeight: FontWeight.w700,
                          ),
                        ),
                        Expanded(
                          child: SliderTheme(
                            data: SliderTheme.of(context).copyWith(
                              trackHeight: 3.5,
                              thumbShape: const RoundSliderThumbShape(
                                enabledThumbRadius: 6,
                              ),
                            ),
                            child: Slider(
                              value: hasLocalTrack ? currentPos : 0.0,
                              min: 0.0,
                              max: safeMax.toDouble(),
                              activeColor: OraColors.pink,
                              inactiveColor: ac(Colors.white, 0.16),
                              onChanged: hasLocalTrack
                                  ? (v) => setState(() => _dragSeekMs = v)
                                  : null,
                              onChangeEnd: hasLocalTrack
                                  ? (v) {
                                      setState(() => _dragSeekMs = null);
                                      agora.seekMusic(v.toInt());
                                    }
                                  : null,
                            ),
                          ),
                        ),
                        Text(
                          _fmtMs(rawDuration),
                          style: TextStyle(
                            color: ac(Colors.white, 0.72),
                            fontSize: 11,
                            fontWeight: FontWeight.w700,
                          ),
                        ),
                      ],
                    ),
                    // Transport Buttons
                    Row(
                      mainAxisAlignment: MainAxisAlignment.spaceEvenly,
                      children: [
                        IconButton(
                          tooltip: _repeatLabel(store.musicRepeatMode),
                          onPressed: store.cycleMusicRepeatMode,
                          icon: Icon(
                            _repeatIcon(store.musicRepeatMode),
                            color: OraColors.goldLight,
                          ),
                        ),
                        IconButton(
                          tooltip: 'Previous Track',
                          onPressed: store.deviceSongs.isEmpty
                              ? null
                              : store.playPreviousSong,
                          icon: const Icon(
                            Icons.skip_previous_rounded,
                            color: Colors.white,
                            size: 30,
                          ),
                        ),
                        GestureDetector(
                          onTap: () {
                            if (agora.isMusicPlaying) {
                              agora.togglePauseMusic();
                            } else if (current != null) {
                              unawaited(store.playLocalSong(current));
                            } else if (songs.isNotEmpty) {
                              unawaited(store.playLocalSong(songs.first));
                            } else {
                              _pickAudioFile();
                            }
                          },
                          child: Container(
                            width: 56,
                            height: 56,
                            decoration: BoxDecoration(
                              shape: BoxShape.circle,
                              gradient: OraColors.brandGrad,
                              boxShadow: [
                                BoxShadow(
                                  color: ac(OraColors.pink, 0.45),
                                  blurRadius: 16,
                                ),
                              ],
                            ),
                            child: Icon(
                              isPlayingNow
                                  ? Icons.pause_rounded
                                  : Icons.play_arrow_rounded,
                              color: Colors.white,
                              size: 32,
                            ),
                          ),
                        ),
                        IconButton(
                          tooltip: 'Next Track',
                          onPressed: store.deviceSongs.isEmpty
                              ? null
                              : () => store.playNextSong(),
                          icon: const Icon(
                            Icons.skip_next_rounded,
                            color: Colors.white,
                            size: 30,
                          ),
                        ),
                        IconButton(
                          tooltip: 'Stop',
                          onPressed: hasLocalTrack ? store.stopMusicPlayer : null,
                          icon: Icon(
                            Icons.stop_circle_outlined,
                            color: hasLocalTrack
                                ? OraColors.rose
                                : ac(Colors.white, 0.25),
                          ),
                        ),
                      ],
                    ),
                    const SizedBox(height: 6),
                    // Volume slider
                    Row(
                      children: [
                        Icon(
                          Icons.volume_down_rounded,
                          color: ac(Colors.white, 0.7),
                          size: 18,
                        ),
                        Expanded(
                          child: SliderTheme(
                            data: SliderTheme.of(context).copyWith(
                              trackHeight: 2.5,
                              thumbShape: const RoundSliderThumbShape(
                                enabledThumbRadius: 5,
                              ),
                            ),
                            child: Slider(
                              value: agora.musicVolume.toDouble(),
                              min: 0,
                              max: 100,
                              activeColor: OraColors.goldLight,
                              inactiveColor: ac(Colors.white, 0.16),
                              onChanged: (v) => agora.setMusicVolume(v.toInt()),
                            ),
                          ),
                        ),
                        SizedBox(
                          width: 38,
                          child: Text(
                            '${agora.musicVolume}%',
                            textAlign: TextAlign.end,
                            style: const TextStyle(
                              color: Colors.white,
                              fontSize: 11.5,
                              fontWeight: FontWeight.w800,
                            ),
                          ),
                        ),
                      ],
                    ),
                  ],
                ),
              ),

              // Library Header + Search
              Padding(
                padding: const EdgeInsets.fromLTRB(16, 0, 16, 8),
                child: Row(
                  children: [
                    Icon(Icons.library_music_rounded, color: pal.accent, size: 18),
                    const SizedBox(width: 8),
                    Text(
                      'Phone Music Library (${songs.length})',
                      style: TextStyle(
                        color: pal.ink,
                        fontWeight: FontWeight.w900,
                        fontSize: 14.5,
                      ),
                    ),
                    const Spacer(),
                    TextButton.icon(
                      onPressed: _pickAudioFile,
                      icon: const Icon(Icons.folder_open_rounded, size: 16),
                      label: const Text(
                        'Browse',
                        style: TextStyle(fontWeight: FontWeight.w800),
                      ),
                    ),
                  ],
                ),
              ),
              if (store.hasAudioPermission && store.deviceSongs.isNotEmpty)
                Padding(
                  padding: const EdgeInsets.fromLTRB(16, 0, 16, 10),
                  child: TextField(
                    controller: _searchCtrl,
                    onChanged: (v) => setState(() => _query = v),
                    style: TextStyle(color: pal.ink, fontSize: 13.5),
                    decoration: InputDecoration(
                      hintText: 'Song ya artist search karein...',
                      hintStyle: TextStyle(color: pal.muted, fontSize: 13),
                      prefixIcon: Icon(Icons.search_rounded, color: pal.muted),
                      filled: true,
                      fillColor: pal.cardAlt,
                      contentPadding: const EdgeInsets.symmetric(vertical: 10),
                      border: OutlineInputBorder(
                        borderRadius: BorderRadius.circular(14),
                        borderSide: BorderSide(color: pal.border),
                      ),
                      enabledBorder: OutlineInputBorder(
                        borderRadius: BorderRadius.circular(14),
                        borderSide: BorderSide(color: pal.border),
                      ),
                    ),
                  ),
                ),

              // Songs List / Permission / Empty
              Expanded(
                child: !store.hasAudioPermission
                    ? Center(
                        child: Padding(
                          padding: const EdgeInsets.all(24),
                          child: Container(
                            padding: const EdgeInsets.all(18),
                            decoration: BoxDecoration(
                              color: pal.card,
                              borderRadius: BorderRadius.circular(22),
                              border: Border.all(color: pal.border),
                            ),
                            child: Column(
                              mainAxisSize: MainAxisSize.min,
                              children: [
                                Icon(
                                  Icons.music_note_rounded,
                                  color: OraColors.pink,
                                  size: 40,
                                ),
                                const SizedBox(height: 10),
                                Text(
                                  'Music Permission Chahiye',
                                  style: TextStyle(
                                    color: pal.ink,
                                    fontWeight: FontWeight.w900,
                                    fontSize: 16,
                                  ),
                                ),
                                const SizedBox(height: 6),
                                Text(
                                  'Apne phone ke songs load karne aur room me ek ke baad ek chalane ke liye Audio access allow karein.',
                                  textAlign: TextAlign.center,
                                  style: TextStyle(
                                    color: pal.muted,
                                    fontSize: 12.5,
                                  ),
                                ),
                                const SizedBox(height: 14),
                                SizedBox(
                                  width: double.infinity,
                                  child: ElevatedButton(
                                    onPressed: () => store.loadDeviceSongs(
                                      requestPermission: true,
                                    ),
                                    style: ElevatedButton.styleFrom(
                                      backgroundColor: OraColors.purple,
                                      foregroundColor: Colors.white,
                                      shape: RoundedRectangleBorder(
                                        borderRadius: BorderRadius.circular(14),
                                      ),
                                    ),
                                    child: const Text('Grant Music Permission'),
                                  ),
                                ),
                                const SizedBox(height: 8),
                                Row(
                                  children: [
                                    Expanded(
                                      child: OutlinedButton(
                                        onPressed: openAppSettings,
                                        child: const Text('App Settings'),
                                      ),
                                    ),
                                    const SizedBox(width: 10),
                                    Expanded(
                                      child: OutlinedButton(
                                        onPressed: _pickAudioFile,
                                        child: const Text('Browse File'),
                                      ),
                                    ),
                                  ],
                                ),
                              ],
                            ),
                          ),
                        ),
                      )
                    : store.isLoadingSongs
                        ? const Center(child: CircularProgressIndicator())
                        : songs.isEmpty
                            ? Center(
                                child: Padding(
                                  padding: const EdgeInsets.all(24),
                                  child: Column(
                                    mainAxisSize: MainAxisSize.min,
                                    children: [
                                      Icon(
                                        Icons.music_off_rounded,
                                        size: 42,
                                        color: pal.muted,
                                      ),
                                      const SizedBox(height: 8),
                                      Text(
                                        'Device me koi audio song nahi mila',
                                        style: TextStyle(
                                          color: pal.ink,
                                          fontWeight: FontWeight.w800,
                                        ),
                                      ),
                                      const SizedBox(height: 12),
                                      ElevatedButton.icon(
                                        onPressed: _pickAudioFile,
                                        style: ElevatedButton.styleFrom(
                                          backgroundColor: OraColors.purple,
                                          foregroundColor: Colors.white,
                                        ),
                                        icon: const Icon(
                                            Icons.library_music_rounded),
                                        label: const Text('File Manager se Chunein'),
                                      ),
                                    ],
                                  ),
                                ),
                              )
                            : ListView.separated(
                                padding:
                                    const EdgeInsets.fromLTRB(16, 0, 16, 24),
                                itemCount: songs.length,
                                separatorBuilder: (_, __) =>
                                    const SizedBox(height: 8),
                                itemBuilder: (_, i) {
                                  final s = songs[i];
                                  final isCurrent = current?.id == s.id;
                                  return GestureDetector(
                                    onTap: () async {
                                      final err = await store.playLocalSong(s);
                                      if (err != null) _toast(err);
                                    },
                                    child: Container(
                                      padding: const EdgeInsets.symmetric(
                                        horizontal: 12,
                                        vertical: 10,
                                      ),
                                      decoration: BoxDecoration(
                                        color: isCurrent
                                            ? ac(OraColors.pink, 0.14)
                                            : pal.card,
                                        borderRadius: BorderRadius.circular(16),
                                        border: Border.all(
                                          color: isCurrent
                                              ? OraColors.pink
                                              : pal.border,
                                        ),
                                      ),
                                      child: Row(
                                        children: [
                                          Container(
                                            width: 42,
                                            height: 42,
                                            decoration: BoxDecoration(
                                              shape: BoxShape.circle,
                                              gradient: isCurrent
                                                  ? OraColors.brandGrad
                                                  : null,
                                              color: isCurrent
                                                  ? null
                                                  : pal.cardAlt,
                                            ),
                                            child: Icon(
                                              isCurrent && isPlayingNow
                                                  ? Icons.graphic_eq_rounded
                                                  : Icons.play_arrow_rounded,
                                              color: isCurrent
                                                  ? Colors.white
                                                  : OraColors.pink,
                                            ),
                                          ),
                                          const SizedBox(width: 12),
                                          Expanded(
                                            child: Column(
                                              crossAxisAlignment:
                                                  CrossAxisAlignment.start,
                                              children: [
                                                Text(
                                                  s.title,
                                                  maxLines: 1,
                                                  overflow:
                                                      TextOverflow.ellipsis,
                                                  style: TextStyle(
                                                    color: pal.ink,
                                                    fontWeight: FontWeight.w800,
                                                    fontSize: 13.5,
                                                  ),
                                                ),
                                                const SizedBox(height: 2),
                                                Text(
                                                  s.artist,
                                                  maxLines: 1,
                                                  overflow:
                                                      TextOverflow.ellipsis,
                                                  style: TextStyle(
                                                    color: pal.muted,
                                                    fontSize: 11.5,
                                                    fontWeight: FontWeight.w600,
                                                  ),
                                                ),
                                              ],
                                            ),
                                          ),
                                          if (s.durationMs > 0)
                                            Text(
                                              _fmtMs(s.durationMs),
                                              style: TextStyle(
                                                color: pal.muted,
                                                fontSize: 11.5,
                                                fontWeight: FontWeight.w700,
                                              ),
                                            ),
                                        ],
                                      ),
                                    ),
                                  );
                                },
                              ),
              ),
            ],
          ),
        );
      },
    );
  }
}
