import 'dart:convert';
import 'dart:typed_data';

import 'package:flutter/material.dart';
import 'package:image_picker/image_picker.dart';

import '../models/ora_models.dart';
import '../state/ora_store.dart';
import '../theme/ora_theme.dart';
import '../widgets/avatar_with_frame.dart';
import 'my_rooms_screen.dart';

class HomeScreen extends StatefulWidget {
  final OraStore store;

  const HomeScreen({super.key, required this.store});

  @override
  State<HomeScreen> createState() => _HomeScreenState();
}

class _HomeScreenState extends State<HomeScreen> {
  final _searchCtrl = TextEditingController();
  final _bannerCtrl = PageController();
  int _bannerIndex = 0;

  static const _categories = ['All', 'Music', 'Poetry', 'Dosti', 'Gaming'];

  @override
  void dispose() {
    _searchCtrl.dispose();
    _bannerCtrl.dispose();
    super.dispose();
  }

  void _openRoom(VoiceRoom room) {
    if (room.isLocked && !room.isMine) {
      _askPin(room);
    } else {
      widget.store.enterRoom(room);
    }
  }

  void _askPin(VoiceRoom room) {
    final pal = OraPalette(widget.store.isDark);
    final pinCtrl = TextEditingController();
    String err = '';
    showDialog<void>(
      context: context,
      builder: (ctx) => StatefulBuilder(
        builder: (ctx, setS) => AlertDialog(
          backgroundColor: pal.card,
          shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(24)),
          title: Text(
            'Room Locked',
            style: TextStyle(color: pal.ink, fontWeight: FontWeight.w900),
          ),
          content: Column(
            mainAxisSize: MainAxisSize.min,
            children: [
              Text(
                '${room.title} mein jaane ke liye 4-digit PIN daalein',
                style: TextStyle(color: pal.muted, fontSize: 13),
              ),
              const SizedBox(height: 12),
              TextField(
                controller: pinCtrl,
                maxLength: 4,
                keyboardType: TextInputType.number,
                style: TextStyle(color: pal.ink, fontWeight: FontWeight.w800),
                decoration: InputDecoration(
                  hintText: 'PIN (demo: 1234)',
                  hintStyle: TextStyle(color: pal.muted),
                  filled: true,
                  fillColor: pal.cardAlt,
                  border: OutlineInputBorder(
                    borderRadius: BorderRadius.circular(14),
                  ),
                ),
              ),
              if (err.isNotEmpty)
                Text(err, style: const TextStyle(color: OraColors.rose, fontSize: 12)),
            ],
          ),
          actions: [
            TextButton(
              onPressed: () => Navigator.pop(ctx),
              child: Text('Cancel', style: TextStyle(color: pal.muted)),
            ),
            ElevatedButton(
              onPressed: () {
                if (pinCtrl.text.trim() == room.pin) {
                  Navigator.pop(ctx);
                  widget.store.enterRoom(room);
                } else {
                  setS(() => err = 'Galat PIN!');
                }
              },
              style: ElevatedButton.styleFrom(
                backgroundColor: OraColors.purple,
                foregroundColor: Colors.white,
              ),
              child: const Text('Enter'),
            ),
          ],
        ),
      ),
    );
  }

  void _openCreateRoomSheet() {
    final pal = OraPalette(widget.store.isDark);
    final nameCtrl = TextEditingController(
      text: '${widget.store.user.name} ka Room',
    );
    final pinCtrl = TextEditingController();
    String category = 'Music';
    int seats = 8;
    String? coverB64;

    showModalBottomSheet<void>(
      context: context,
      isScrollControlled: true,
      backgroundColor: pal.card,
      shape: const RoundedRectangleBorder(
        borderRadius: BorderRadius.vertical(top: Radius.circular(28)),
      ),
      builder: (ctx) => StatefulBuilder(
        builder: (ctx, setS) {
          Uint8List? covBytes;
          if (coverB64 != null) {
            try {
              covBytes = base64Decode(coverB64!);
            } catch (_) {}
          }
          return Padding(
            padding: EdgeInsets.fromLTRB(
              18,
              14,
              18,
              MediaQuery.of(ctx).viewInsets.bottom + 24,
            ),
            child: SingleChildScrollView(
              child: Column(
                mainAxisSize: MainAxisSize.min,
                crossAxisAlignment: CrossAxisAlignment.stretch,
                children: [
                  Center(
                    child: Container(
                      width: 44,
                      height: 4,
                      decoration: BoxDecoration(
                        color: pal.borderStrong,
                        borderRadius: BorderRadius.circular(99),
                      ),
                    ),
                  ),
                  const SizedBox(height: 14),
                  Text(
                    'Create Voice Room',
                    textAlign: TextAlign.center,
                    style: TextStyle(
                      color: pal.ink,
                      fontSize: 19,
                      fontWeight: FontWeight.w900,
                    ),
                  ),
                  const SizedBox(height: 16),
                  Center(
                    child: GestureDetector(
                      onTap: () async {
                        final picked = await ImagePicker().pickImage(
                          source: ImageSource.gallery,
                          maxWidth: 720,
                          imageQuality: 82,
                        );
                        if (picked != null) {
                          final b = await picked.readAsBytes();
                          setS(() => coverB64 = base64Encode(b));
                        }
                      },
                      child: Container(
                        width: 86,
                        height: 86,
                        decoration: BoxDecoration(
                          borderRadius: BorderRadius.circular(24),
                          gradient: covBytes == null ? OraColors.brandGrad : null,
                          image: covBytes != null
                              ? DecorationImage(
                                  image: MemoryImage(covBytes),
                                  fit: BoxFit.cover,
                                )
                              : null,
                          border: Border.all(
                            color: OraColors.goldLight,
                            width: 2,
                          ),
                        ),
                        child: covBytes == null
                            ? const Column(
                                mainAxisAlignment: MainAxisAlignment.center,
                                children: [
                                  Icon(
                                    Icons.camera_alt_rounded,
                                    color: Colors.white,
                                    size: 26,
                                  ),
                                  SizedBox(height: 4),
                                  Text(
                                    'Cover',
                                    style: TextStyle(
                                      color: Colors.white,
                                      fontSize: 11,
                                      fontWeight: FontWeight.w800,
                                    ),
                                  ),
                                ],
                              )
                            : null,
                      ),
                    ),
                  ),
                  const SizedBox(height: 14),
                  TextField(
                    controller: nameCtrl,
                    maxLength: 28,
                    style: TextStyle(color: pal.ink, fontWeight: FontWeight.w700),
                    decoration: InputDecoration(
                      labelText: 'Room Name',
                      labelStyle: TextStyle(color: pal.muted),
                      filled: true,
                      fillColor: pal.cardAlt,
                      border: OutlineInputBorder(
                        borderRadius: BorderRadius.circular(16),
                      ),
                    ),
                  ),
                  const SizedBox(height: 8),
                  Text(
                    'Room Topic',
                    style: TextStyle(
                      color: pal.muted,
                      fontSize: 12.5,
                      fontWeight: FontWeight.w800,
                    ),
                  ),
                  const SizedBox(height: 6),
                  Wrap(
                    spacing: 8,
                    children: ['Music', 'Poetry', 'Dosti', 'Gaming'].map((c) {
                      final sel = c == category;
                      return ChoiceChip(
                        label: Text(c),
                        selected: sel,
                        selectedColor: OraColors.purple,
                        backgroundColor: pal.cardAlt,
                        labelStyle: TextStyle(
                          color: sel ? Colors.white : pal.ink,
                          fontWeight: FontWeight.w700,
                        ),
                        onSelected: (_) => setS(() => category = c),
                      );
                    }).toList(),
                  ),
                  const SizedBox(height: 10),
                  Row(
                    children: [
                      Expanded(
                        child: ChoiceChip(
                          label: const Center(child: Text('8 Seats')),
                          selected: seats == 8,
                          selectedColor: OraColors.purple,
                          backgroundColor: pal.cardAlt,
                          labelStyle: TextStyle(
                            color: seats == 8 ? Colors.white : pal.ink,
                            fontWeight: FontWeight.w800,
                          ),
                          onSelected: (_) => setS(() => seats = 8),
                        ),
                      ),
                      const SizedBox(width: 10),
                      Expanded(
                        child: ChoiceChip(
                          label: const Center(child: Text('12 Seats')),
                          selected: seats == 12,
                          selectedColor: OraColors.purple,
                          backgroundColor: pal.cardAlt,
                          labelStyle: TextStyle(
                            color: seats == 12 ? Colors.white : pal.ink,
                            fontWeight: FontWeight.w800,
                          ),
                          onSelected: (_) => setS(() => seats = 12),
                        ),
                      ),
                    ],
                  ),
                  const SizedBox(height: 10),
                  TextField(
                    controller: pinCtrl,
                    maxLength: 4,
                    keyboardType: TextInputType.number,
                    style: TextStyle(color: pal.ink),
                    decoration: InputDecoration(
                      labelText: 'Optional 4-digit PIN (khali chhodein = open)',
                      labelStyle: TextStyle(color: pal.muted, fontSize: 12),
                      filled: true,
                      fillColor: pal.cardAlt,
                      border: OutlineInputBorder(
                        borderRadius: BorderRadius.circular(16),
                      ),
                    ),
                  ),
                  const SizedBox(height: 10),
                  GestureDetector(
                    onTap: () {
                      final title = nameCtrl.text.trim();
                      if (title.isEmpty) return;
                      Navigator.pop(ctx);
                      widget.store.createRoomAsync(
                        title: title,
                        category: category,
                        seatCount: seats,
                        pin: pinCtrl.text.trim(),
                        coverB64: coverB64,
                      );
                    },
                    child: Container(
                      height: 50,
                      decoration: BoxDecoration(
                        gradient: OraColors.brandGrad,
                        borderRadius: BorderRadius.circular(16),
                      ),
                      alignment: Alignment.center,
                      child: const Text(
                        'Go Live Now',
                        style: TextStyle(
                          color: Colors.white,
                          fontSize: 15.5,
                          fontWeight: FontWeight.w900,
                        ),
                      ),
                    ),
                  ),
                ],
              ),
            ),
          );
        },
      ),
    );
  }

  void _openMyRoom() {
    if (widget.store.myCreatedRoom == null) {
      _openCreateRoomSheet();
      return;
    }
    Navigator.of(context).push(
      MaterialPageRoute<void>(
        builder: (_) => MyRoomsScreen(
          store: widget.store,
          onCreateRoom: _openCreateRoomSheet,
        ),
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    final store = widget.store;
    final pal = OraPalette(store.isDark);
    final list = store.filteredRooms;

    return Scaffold(
      backgroundColor: pal.bg,
      body: SafeArea(
        child: CustomScrollView(
          slivers: [
            SliverToBoxAdapter(
              child: Padding(
                padding: const EdgeInsets.fromLTRB(14, 10, 14, 8),
                child: Column(
                  children: [
                    Row(
                      children: [
                        Container(
                          width: 38,
                          height: 38,
                          decoration: BoxDecoration(
                            borderRadius: BorderRadius.circular(12),
                            color: const Color(0xFF1D1038),
                            border: Border.all(
                              color: ac(OraColors.gold, 0.55),
                            ),
                          ),
                          clipBehavior: Clip.antiAlias,
                          child: Image.asset(
                            'assets/images/ora_logo.png',
                            fit: BoxFit.cover,
                          ),
                        ),
                        const SizedBox(width: 9),
                        Expanded(
                          child: Text(
                            'Ora Live',
                            style: TextStyle(
                              color: pal.ink,
                              fontSize: 20,
                              fontWeight: FontWeight.w900,
                            ),
                          ),
                        ),
                        GestureDetector(
                          onTap: _openMyRoom,
                          child: Container(
                            padding: const EdgeInsets.symmetric(
                              horizontal: 14,
                              vertical: 8,
                            ),
                            decoration: BoxDecoration(
                              gradient: OraColors.brandGrad,
                              borderRadius: BorderRadius.circular(99),
                              boxShadow: [
                                BoxShadow(
                                  color: ac(OraColors.purple, 0.3),
                                  blurRadius: 10,
                                ),
                              ],
                            ),
                            child: Row(
                              mainAxisSize: MainAxisSize.min,
                              children: [
                                Icon(
                                  store.myCreatedRoom != null
                                      ? Icons.mic_rounded
                                      : Icons.add_rounded,
                                  color: Colors.white,
                                  size: 16,
                                ),
                                const SizedBox(width: 4),
                                Text(
                                  store.myCreatedRoom != null
                                      ? 'My Room'
                                      : 'Create Room',
                                  style: const TextStyle(
                                    color: Colors.white,
                                    fontWeight: FontWeight.w800,
                                    fontSize: 12.5,
                                  ),
                                ),
                              ],
                            ),
                          ),
                        ),
                      ],
                    ),
                    const SizedBox(height: 10),
                    Container(
                      height: 44,
                      decoration: BoxDecoration(
                        color: pal.card,
                        borderRadius: BorderRadius.circular(99),
                        border: Border.all(color: pal.borderStrong),
                      ),
                      child: TextField(
                        controller: _searchCtrl,
                        onChanged: store.setHomeQuery,
                        style: TextStyle(color: pal.ink, fontSize: 14),
                        decoration: InputDecoration(
                          prefixIcon: Icon(
                            Icons.search_rounded,
                            color: pal.accent,
                            size: 20,
                          ),
                          hintText: 'Room ka naam ya ID search karein',
                          hintStyle: TextStyle(color: pal.muted, fontSize: 13.5),
                          border: InputBorder.none,
                          contentPadding: const EdgeInsets.symmetric(vertical: 11),
                        ),
                      ),
                    ),
                  ],
                ),
              ),
            ),
            SliverToBoxAdapter(
              child: SizedBox(
                height: 158,
                child: PageView(
                  controller: _bannerCtrl,
                  onPageChanged: (i) => setState(() => _bannerIndex = i),
                  children: [
                    _HeroSlide(
                      title: 'Join Voice Rooms &\nMake New Friends',
                      sub: 'Seat par baitho aur royal mehfil shuru karein.',
                      icon: Icons.mic_rounded,
                      onTap: _openCreateRoomSheet,
                    ),
                    _HeroSlide(
                      title: 'Apna Royal Room\nAbhi Banayein',
                      sub: 'My Room dabao aur doston ko bulao.',
                      icon: Icons.workspace_premium_rounded,
                      onTap: _openMyRoom,
                    ),
                    _HeroSlide(
                      title: 'Gold Crown Frames\nStore Mein Ready',
                      sub: 'Profile ke Store se royal frames chunein.',
                      icon: Icons.storefront_rounded,
                      onTap: () => store.switchTab(NavTab.profile),
                    ),
                  ],
                ),
              ),
            ),
            SliverToBoxAdapter(
              child: Column(
                children: [
                  const SizedBox(height: 8),
                  Row(
                    mainAxisAlignment: MainAxisAlignment.center,
                    children: List.generate(3, (i) {
                      final active = i == _bannerIndex;
                      return AnimatedContainer(
                        duration: const Duration(milliseconds: 220),
                        width: active ? 22 : 7,
                        height: 7,
                        margin: const EdgeInsets.symmetric(horizontal: 3),
                        decoration: BoxDecoration(
                          color: active ? OraColors.gold : pal.borderStrong,
                          borderRadius: BorderRadius.circular(99),
                        ),
                      );
                    }),
                  ),
                  const SizedBox(height: 10),
                  SizedBox(
                    height: 38,
                    child: ListView.separated(
                      padding: const EdgeInsets.symmetric(horizontal: 14),
                      scrollDirection: Axis.horizontal,
                      itemCount: _categories.length,
                      separatorBuilder: (_, __) => const SizedBox(width: 8),
                      itemBuilder: (_, i) {
                        final cat = _categories[i];
                        final sel = store.homeCategory == cat;
                        return GestureDetector(
                          onTap: () => store.setHomeCategory(cat),
                          child: Container(
                            padding: const EdgeInsets.symmetric(horizontal: 16),
                            decoration: BoxDecoration(
                              gradient: sel ? OraColors.brandGrad : null,
                              color: sel ? null : pal.card,
                              borderRadius: BorderRadius.circular(99),
                              border: sel ? null : Border.all(color: pal.border),
                            ),
                            alignment: Alignment.center,
                            child: Text(
                              cat,
                              style: TextStyle(
                                color: sel ? Colors.white : pal.muted,
                                fontWeight: FontWeight.w800,
                                fontSize: 13,
                              ),
                            ),
                          ),
                        );
                      },
                    ),
                  ),
                  Padding(
                    padding: const EdgeInsets.fromLTRB(16, 14, 16, 8),
                    child: Row(
                      mainAxisAlignment: MainAxisAlignment.spaceBetween,
                      children: [
                        Text(
                          'Voice Rooms',
                          style: TextStyle(
                            color: pal.ink,
                            fontSize: 18,
                            fontWeight: FontWeight.w900,
                          ),
                        ),
                        Text(
                          '${list.length} rooms',
                          style: TextStyle(
                            color: pal.accent,
                            fontWeight: FontWeight.w800,
                            fontSize: 12.5,
                          ),
                        ),
                      ],
                    ),
                  ),
                ],
              ),
            ),
            if (list.isEmpty)
              SliverToBoxAdapter(
                child: Padding(
                  padding: const EdgeInsets.all(28),
                  child: Column(
                    children: [
                      Text(
                        'Abhi koi live room nahi hai — + Create se apna room banayein.',
                        textAlign: TextAlign.center,
                        style: TextStyle(color: pal.muted, fontWeight: FontWeight.w600),
                      ),
                      const SizedBox(height: 10),
                      TextButton.icon(
                        onPressed: store.refreshRooms,
                        icon: const Icon(Icons.refresh_rounded),
                        label: const Text('Refresh Rooms'),
                      ),
                    ],
                  ),
                ),
              )
            else
              SliverPadding(
                padding: const EdgeInsets.fromLTRB(14, 0, 14, 90),
                sliver: SliverGrid(
                  gridDelegate: const SliverGridDelegateWithFixedCrossAxisCount(
                    crossAxisCount: 2,
                    mainAxisSpacing: 12,
                    crossAxisSpacing: 12,
                    childAspectRatio: 0.86,
                  ),
                  delegate: SliverChildBuilderDelegate(
                    (_, i) => _RoomCard(
                      room: list[i],
                      pal: pal,
                      onTap: () => _openRoom(list[i]),
                    ),
                    childCount: list.length,
                  ),
                ),
              ),
          ],
        ),
      ),
    );
  }
}

class _HeroSlide extends StatelessWidget {
  final String title;
  final String sub;
  final IconData icon;
  final VoidCallback onTap;

  const _HeroSlide({
    required this.title,
    required this.sub,
    required this.icon,
    required this.onTap,
  });

  @override
  Widget build(BuildContext context) {
    return GestureDetector(
      onTap: onTap,
      child: Container(
        margin: const EdgeInsets.symmetric(horizontal: 14),
        padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 12),
        decoration: BoxDecoration(
          gradient: OraColors.luxuryHeroGrad,
          borderRadius: BorderRadius.circular(24),
          border: Border.all(color: ac(OraColors.gold, 0.4)),
          boxShadow: [
            BoxShadow(
              color: ac(OraColors.purple, 0.25),
              blurRadius: 16,
              offset: const Offset(0, 8),
            ),
          ],
        ),
        child: Row(
          children: [
            Expanded(
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                mainAxisAlignment: MainAxisAlignment.center,
                mainAxisSize: MainAxisSize.min,
                children: [
                  Text(
                    title,
                    maxLines: 2,
                    overflow: TextOverflow.ellipsis,
                    style: const TextStyle(
                      color: Colors.white,
                      fontSize: 17,
                      fontWeight: FontWeight.w900,
                      height: 1.15,
                    ),
                  ),
                  const SizedBox(height: 6),
                  Text(
                    sub,
                    maxLines: 2,
                    overflow: TextOverflow.ellipsis,
                    style: TextStyle(
                      color: ac(Colors.white, 0.85),
                      fontSize: 12,
                      fontWeight: FontWeight.w600,
                    ),
                  ),
                ],
              ),
            ),
            const SizedBox(width: 12),
            Container(
              width: 62,
              height: 62,
              decoration: BoxDecoration(
                shape: BoxShape.circle,
                color: ac(Colors.white, 0.14),
                border: Border.all(color: ac(OraColors.goldLight, 0.65), width: 1.6),
              ),
              child: Icon(icon, color: OraColors.goldLight, size: 30),
            ),
          ],
        ),
      ),
    );
  }
}

class _RoomCard extends StatelessWidget {
  final VoiceRoom room;
  final OraPalette pal;
  final VoidCallback onTap;

  const _RoomCard({
    required this.room,
    required this.pal,
    required this.onTap,
  });

  Uint8List? _cover() {
    if (room.coverB64 == null || room.coverB64!.isEmpty) return null;
    try {
      return base64Decode(room.coverB64!);
    } catch (_) {
      return null;
    }
  }

  @override
  Widget build(BuildContext context) {
    final cov = _cover();
    final hasNetPhoto =
        cov == null && room.photoUrl != null && room.photoUrl!.isNotEmpty;
    final themeCols =
        OraColors.roomThemes[room.themeIndex % OraColors.roomThemes.length];

    return GestureDetector(
      onTap: onTap,
      child: Container(
        decoration: BoxDecoration(
          color: pal.card,
          borderRadius: BorderRadius.circular(22),
          border: Border.all(color: pal.border),
          boxShadow: [
            BoxShadow(
              color: ac(Colors.black, 0.14),
              blurRadius: 12,
              offset: const Offset(0, 6),
            ),
          ],
        ),
        clipBehavior: Clip.antiAlias,
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            Expanded(
              child: Container(
                decoration: BoxDecoration(
                  gradient: (!hasNetPhoto && cov == null)
                      ? LinearGradient(
                          colors: [themeCols[1], OraColors.deepPurple],
                          begin: Alignment.topLeft,
                          end: Alignment.bottomRight,
                        )
                      : null,
                  image: cov != null
                      ? DecorationImage(
                          image: MemoryImage(cov),
                          fit: BoxFit.cover,
                        )
                      : (hasNetPhoto
                          ? DecorationImage(
                              image: NetworkImage(room.photoUrl!),
                              fit: BoxFit.cover,
                            )
                          : null),
                ),
                padding: const EdgeInsets.all(10),
                child: Stack(
                  children: [
                    if (cov == null && !hasNetPhoto)
                      Center(
                        child: Icon(
                          Icons.music_note_rounded,
                          color: ac(Colors.white, 0.35),
                          size: 38,
                        ),
                      ),
                    Positioned(
                      top: 0,
                      left: 0,
                      child: Container(
                        padding: const EdgeInsets.symmetric(
                          horizontal: 8,
                          vertical: 3,
                        ),
                        decoration: BoxDecoration(
                          color: ac(Colors.black, 0.52),
                          borderRadius: BorderRadius.circular(99),
                        ),
                        child: Text(
                          room.category,
                          style: const TextStyle(
                            color: OraColors.goldLight,
                            fontSize: 10,
                            fontWeight: FontWeight.w800,
                          ),
                        ),
                      ),
                    ),
                    Positioned(
                      bottom: 0,
                      right: 0,
                      child: Container(
                        padding: const EdgeInsets.symmetric(
                          horizontal: 8,
                          vertical: 3,
                        ),
                        decoration: BoxDecoration(
                          color: ac(Colors.black, 0.55),
                          borderRadius: BorderRadius.circular(99),
                        ),
                        child: Row(
                          mainAxisSize: MainAxisSize.min,
                          children: [
                            const Icon(
                              Icons.headphones_rounded,
                              color: Colors.white,
                              size: 12,
                            ),
                            const SizedBox(width: 4),
                            Text(
                              '${room.occupiedCount}',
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
            Padding(
              padding: const EdgeInsets.fromLTRB(10, 9, 10, 10),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Row(
                    children: [
                      if (room.isLocked) ...[
                        const Icon(
                          Icons.lock_rounded,
                          color: OraColors.gold,
                          size: 13,
                        ),
                        const SizedBox(width: 4),
                      ],
                      Expanded(
                        child: Text(
                          room.title,
                          maxLines: 1,
                          overflow: TextOverflow.ellipsis,
                          style: TextStyle(
                            color: pal.ink,
                            fontSize: 13.5,
                            fontWeight: FontWeight.w900,
                          ),
                        ),
                      ),
                    ],
                  ),
                  const SizedBox(height: 6),
                  Row(
                    children: [
                      AvatarWithFrame(name: room.hostName, size: 22),
                      const SizedBox(width: 6),
                      Expanded(
                        child: Column(
                          crossAxisAlignment: CrossAxisAlignment.start,
                          children: [
                            Text(
                              room.hostName,
                              maxLines: 1,
                              overflow: TextOverflow.ellipsis,
                              style: TextStyle(
                                color: pal.ink,
                                fontSize: 11.5,
                                fontWeight: FontWeight.w700,
                              ),
                            ),
                            Text(
                              'ID: ${room.id}',
                              style: TextStyle(
                                color: pal.accent,
                                fontSize: 10,
                                fontWeight: FontWeight.w700,
                              ),
                            ),
                          ],
                        ),
                      ),
                    ],
                  ),
                ],
              ),
            ),
          ],
        ),
      ),
    );
  }
}
