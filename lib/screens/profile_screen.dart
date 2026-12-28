import 'dart:convert';

import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:image_picker/image_picker.dart';

import '../models/ora_models.dart';
import '../state/ora_store.dart';
import '../theme/ora_theme.dart';
import '../widgets/avatar_with_frame.dart';
import '../widgets/ora_media_view.dart';

class ProfileScreen extends StatefulWidget {
  final OraStore store;

  const ProfileScreen({super.key, required this.store});

  @override
  State<ProfileScreen> createState() => _ProfileScreenState();
}

class _ProfileScreenState extends State<ProfileScreen> {
  void _toast(String msg) {
    ScaffoldMessenger.of(context).showSnackBar(
      SnackBar(content: Text(msg), duration: const Duration(seconds: 2)),
    );
  }

  Uint8List? _decodeCover() {
    final c = widget.store.user.coverB64;
    if (c == null || c.isEmpty) return null;
    try {
      return base64Decode(c);
    } catch (_) {
      return null;
    }
  }

  void _openEditProfileSheet() {
    final pal = OraPalette(widget.store.isDark);
    final user = widget.store.user;
    final nameCtrl = TextEditingController(text: user.name);
    final bioCtrl = TextEditingController(text: user.bio);
    String gender = user.gender;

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
          child: SingleChildScrollView(
            child: Column(
              mainAxisSize: MainAxisSize.min,
              crossAxisAlignment: CrossAxisAlignment.stretch,
              children: [
                Text(
                  'Edit Profile',
                  textAlign: TextAlign.center,
                  style: TextStyle(
                    color: pal.ink,
                    fontSize: 18,
                    fontWeight: FontWeight.w900,
                  ),
                ),
                const SizedBox(height: 14),
                Center(
                  child: AvatarWithFrame(
                    name: user.name,
                    photoB64: user.photoB64,
                    photoUrl: user.photoUrl,
                    frameId: user.activeFrameId,
                    size: 86,
                  ),
                ),
                const SizedBox(height: 10),
                Row(
                  mainAxisAlignment: MainAxisAlignment.center,
                  children: [
                    TextButton.icon(
                      onPressed: () async {
                        final f = await ImagePicker().pickImage(
                          source: ImageSource.gallery,
                          maxWidth: 512,
                          imageQuality: 85,
                        );
                        if (f != null) {
                          final b = await f.readAsBytes();
                          await widget.store.updateProfile(
                            photoB64: base64Encode(b),
                          );
                          setS(() {});
                        }
                      },
                      icon: Icon(Icons.photo_camera_rounded, color: pal.accent),
                      label: Text('Photo', style: TextStyle(color: pal.ink)),
                    ),
                    TextButton.icon(
                      onPressed: () async {
                        final f = await ImagePicker().pickImage(
                          source: ImageSource.gallery,
                          maxWidth: 1080,
                          imageQuality: 82,
                        );
                        if (f != null) {
                          final b = await f.readAsBytes();
                          await widget.store.updateProfile(
                            coverB64: base64Encode(b),
                          );
                          setS(() {});
                        }
                      },
                      icon: Icon(Icons.wallpaper_rounded, color: pal.accent),
                      label: Text('Cover', style: TextStyle(color: pal.ink)),
                    ),
                  ],
                ),
                TextField(
                  controller: nameCtrl,
                  style: TextStyle(color: pal.ink, fontWeight: FontWeight.w700),
                  decoration: InputDecoration(
                    labelText: 'Name',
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
                  controller: bioCtrl,
                  style: TextStyle(color: pal.ink),
                  decoration: InputDecoration(
                    labelText: 'Bio',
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
                  children: [
                    Expanded(
                      child: ChoiceChip(
                        label: const Center(child: Text('Male')),
                        selected: gender == 'm',
                        selectedColor: OraColors.purple,
                        backgroundColor: pal.cardAlt,
                        labelStyle: TextStyle(
                          color: gender == 'm' ? Colors.white : pal.ink,
                        ),
                        onSelected: (_) => setS(() => gender = 'm'),
                      ),
                    ),
                    const SizedBox(width: 10),
                    Expanded(
                      child: ChoiceChip(
                        label: const Center(child: Text('Female')),
                        selected: gender == 'f',
                        selectedColor: OraColors.pink,
                        backgroundColor: pal.cardAlt,
                        labelStyle: TextStyle(
                          color: gender == 'f' ? Colors.white : pal.ink,
                        ),
                        onSelected: (_) => setS(() => gender = 'f'),
                      ),
                    ),
                  ],
                ),
                const SizedBox(height: 14),
                ElevatedButton(
                  onPressed: () async {
                    await widget.store.updateProfile(
                      name: nameCtrl.text,
                      bio: bioCtrl.text,
                      gender: gender,
                    );
                    if (ctx.mounted) Navigator.pop(ctx);
                  },
                  style: ElevatedButton.styleFrom(
                    backgroundColor: OraColors.purple,
                    foregroundColor: Colors.white,
                    padding: const EdgeInsets.symmetric(vertical: 14),
                    shape: RoundedRectangleBorder(
                      borderRadius: BorderRadius.circular(16),
                    ),
                  ),
                  child: const Text('Save Profile'),
                ),
              ],
            ),
          ),
        ),
      ),
    );
  }

  void _openWalletPage() {
    Navigator.of(context).push(
      MaterialPageRoute<void>(
        builder: (_) => _WalletSubPage(store: widget.store),
      ),
    );
  }

  void _openStorePage({bool bagOnly = false, StoreCategory initialCat = StoreCategory.frame}) {
    Navigator.of(context).push(
      MaterialPageRoute<void>(
        builder: (_) => _StoreSubPage(
          store: widget.store,
          bagOnly: bagOnly,
          initialCategory: initialCat,
        ),
      ),
    );
  }

  void _openSettingsPage() {
    Navigator.of(context).push(
      MaterialPageRoute<void>(
        builder: (_) => _SettingsSubPage(store: widget.store),
      ),
    );
  }

  void _pickPartner(String slot) {
    final pal = OraPalette(widget.store.isDark);
    final candidates = widget.store.directoryUsers.map((u) => u.name).toList();
    showModalBottomSheet<void>(
      context: context,
      backgroundColor: pal.card,
      shape: const RoundedRectangleBorder(
        borderRadius: BorderRadius.vertical(top: Radius.circular(26)),
      ),
      builder: (ctx) => Padding(
        padding: const EdgeInsets.fromLTRB(18, 16, 18, 24),
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            Text(
              '$slot Partner Chunein',
              style: TextStyle(
                color: pal.ink,
                fontSize: 17,
                fontWeight: FontWeight.w900,
              ),
            ),
            const SizedBox(height: 12),
            if (candidates.isEmpty)
              Padding(
                padding: const EdgeInsets.symmetric(vertical: 14),
                child: Text(
                  'Abhi koi aur registered user nahi mila.',
                  style: TextStyle(color: pal.muted),
                ),
              )
            else
              ...candidates.take(6).map(
                    (c) => ListTile(
                      onTap: () {
                        widget.store.setRelationship(slot, c);
                        Navigator.pop(ctx);
                      },
                      leading: AvatarWithFrame(name: c, size: 36),
                      title: Text(
                        c,
                        style: TextStyle(color: pal.ink, fontWeight: FontWeight.w700),
                      ),
                    ),
                  ),
            if (widget.store.user.relationships.containsKey(slot))
              TextButton(
                onPressed: () {
                  widget.store.setRelationship(slot, null);
                  Navigator.pop(ctx);
                },
                child: const Text(
                  'Hatayein',
                  style: TextStyle(color: OraColors.rose),
                ),
              ),
          ],
        ),
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    final store = widget.store;
    final user = store.user;
    final pal = OraPalette(store.isDark);
    final cov = _decodeCover();
    String? photoForPartner(String? name) {
      if (name == null || name.isEmpty) return null;
      for (final room in store.rooms) {
        for (final seat in room.seats) {
          if (seat.occupantName == name &&
              (seat.occupantPhotoB64?.isNotEmpty ?? false)) {
            return seat.occupantPhotoB64;
          }
        }
      }
      return null;
    }

    final gridItems = [
      _ProfileGridItem(
        icon: Icons.account_balance_wallet_rounded,
        label: 'Wallet',
        color: OraColors.gold,
        onTap: _openWalletPage,
      ),
      _ProfileGridItem(
        icon: Icons.storefront_rounded,
        label: 'Store',
        color: OraColors.purple,
        onTap: () => _openStorePage(),
      ),
      _ProfileGridItem(
        icon: Icons.shopping_bag_rounded,
        label: 'Bag',
        color: OraColors.pink,
        onTap: () => _openStorePage(bagOnly: true),
      ),
      _ProfileGridItem(
        icon: Icons.mic_rounded,
        label: 'My Room',
        color: const Color(0xFF6366F1),
        onTap: () {
          final mine = store.rooms.where((r) => r.isMine).toList();
          if (mine.isNotEmpty) {
            store.enterRoom(mine.first);
          } else {
            store.switchTab(NavTab.home);
            _toast('Home par My Room ya + se apna room banayein');
          }
        },
      ),
      _ProfileGridItem(
        icon: Icons.auto_awesome_rounded,
        label: 'Frames',
        color: const Color(0xFFF59E0B),
        onTap: () => _openStorePage(initialCat: StoreCategory.frame),
      ),
      _ProfileGridItem(
        icon: Icons.workspace_premium_rounded,
        label: 'VIP',
        color: OraColors.rose,
        onTap: () => _toast('VIP Level ${user.vipLevel} active'),
      ),
      _ProfileGridItem(
        icon: Icons.settings_rounded,
        label: 'Settings',
        color: OraColors.sky,
        onTap: _openSettingsPage,
      ),
      _ProfileGridItem(
        icon: Icons.logout_rounded,
        label: 'Logout',
        color: const Color(0xFFEF4444),
        onTap: store.logout,
      ),
    ];

    return Scaffold(
      backgroundColor: pal.bg,
      body: SingleChildScrollView(
        padding: const EdgeInsets.only(bottom: 96),
        child: Column(
          children: [
            // Edge-to-edge cover + dark/light + pencil switches
            Stack(
              clipBehavior: Clip.none,
              children: [
                Container(
                  height: 184,
                  width: double.infinity,
                  decoration: BoxDecoration(
                    gradient: (cov == null && (user.coverUrl == null || user.coverUrl!.isEmpty))
                        ? OraColors.luxuryHeroGrad
                        : null,
                    image: cov != null
                        ? DecorationImage(
                            image: MemoryImage(cov),
                            fit: BoxFit.cover,
                          )
                        : ((user.coverUrl != null && user.coverUrl!.isNotEmpty)
                            ? DecorationImage(
                                image: NetworkImage(user.coverUrl!),
                                fit: BoxFit.cover,
                              )
                            : null),
                  ),
                ),
                Positioned(
                  top: MediaQuery.of(context).padding.top + 10,
                  right: 14,
                  child: Row(
                    children: [
                      _CoverIconBtn(
                        icon: store.isDark
                            ? Icons.light_mode_rounded
                            : Icons.dark_mode_rounded,
                        onTap: store.toggleDarkMode,
                      ),
                      const SizedBox(width: 8),
                      _CoverIconBtn(
                        icon: Icons.edit_rounded,
                        onTap: _openEditProfileSheet,
                      ),
                    ],
                  ),
                ),
              ],
            ),

            // Half-overlapping Profile Card
            Transform.translate(
              offset: const Offset(0, -48),
              child: Padding(
                padding: const EdgeInsets.symmetric(horizontal: 14),
                child: Column(
                  children: [
                    AvatarWithFrame(
                      name: user.name,
                      photoB64: user.photoB64,
                      photoUrl: user.photoUrl,
                      frameId: user.activeFrameId,
                      size: 94,
                    ),
                    const SizedBox(height: 8),
                    Text(
                      user.name,
                      style: TextStyle(
                        color: pal.ink,
                        fontSize: 22,
                        fontWeight: FontWeight.w900,
                      ),
                    ),
                    const SizedBox(height: 6),
                    Wrap(
                      spacing: 8,
                      runSpacing: 6,
                      alignment: WrapAlignment.center,
                      children: [
                        GestureDetector(
                          onTap: () {
                            Clipboard.setData(ClipboardData(text: user.uid));
                            _toast('ID copy ho gayi: ${user.uid}');
                          },
                          child: Container(
                            padding: const EdgeInsets.symmetric(
                              horizontal: 10,
                              vertical: 4,
                            ),
                            decoration: BoxDecoration(
                              color: pal.pill,
                              borderRadius: BorderRadius.circular(99),
                            ),
                            child: Row(
                              mainAxisSize: MainAxisSize.min,
                              children: [
                                Text(
                                  'ID: ${user.uid}',
                                  style: TextStyle(
                                    color: pal.accent,
                                    fontWeight: FontWeight.w800,
                                    fontSize: 12,
                                  ),
                                ),
                                const SizedBox(width: 4),
                                Icon(
                                  Icons.copy_rounded,
                                  size: 13,
                                  color: pal.accent,
                                ),
                              ],
                            ),
                          ),
                        ),
                        if ((user.activeVipBadgeUrl ?? '').isNotEmpty)
                          OraMediaView(
                            url: user.activeVipBadgeUrl!,
                            width: 54,
                            height: 24,
                          )
                        else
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
                              'VIP ${user.vipLevel}',
                              style: const TextStyle(
                                color: Color(0xFF281500),
                                fontWeight: FontWeight.w900,
                                fontSize: 11.5,
                              ),
                            ),
                          ),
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
                            'Lv.${user.sendingLevel}',
                            style: const TextStyle(
                              color: Colors.white,
                              fontWeight: FontWeight.w800,
                              fontSize: 11.5,
                            ),
                          ),
                        ),
                      ],
                    ),
                    const SizedBox(height: 8),
                    Text(
                      user.bio,
                      textAlign: TextAlign.center,
                      style: TextStyle(color: pal.muted, fontSize: 13),
                    ),
                    const SizedBox(height: 14),

                    // Stats row
                    Container(
                      padding: const EdgeInsets.symmetric(vertical: 12),
                      decoration: BoxDecoration(
                        color: pal.card,
                        borderRadius: BorderRadius.circular(20),
                        border: Border.all(color: pal.border),
                      ),
                      child: Row(
                        children: [
                          _StatCol(
                            count: '${user.followers}',
                            label: 'Followers',
                            pal: pal,
                          ),
                          _StatCol(
                            count: '${user.following}',
                            label: 'Following',
                            pal: pal,
                          ),
                          _StatCol(
                            count: '${user.friends}',
                            label: 'Friends',
                            pal: pal,
                          ),
                        ],
                      ),
                    ),
                    const SizedBox(height: 12),

                    // Compact VIP & Wallet Cards
                    Row(
                      children: [
                        Expanded(
                          child: GestureDetector(
                            onTap: () => _openStorePage(),
                            child: Container(
                              padding: const EdgeInsets.all(14),
                              decoration: BoxDecoration(
                                gradient: OraColors.brandGrad,
                                borderRadius: BorderRadius.circular(18),
                              ),
                              child: Row(
                                children: [
                                  const Icon(
                                    Icons.workspace_premium_rounded,
                                    color: OraColors.goldLight,
                                    size: 24,
                                  ),
                                  const SizedBox(width: 10),
                                  Column(
                                    crossAxisAlignment: CrossAxisAlignment.start,
                                    children: [
                                      Text(
                                        'VIP Level ${user.vipLevel}',
                                        style: const TextStyle(
                                          color: Colors.white,
                                          fontWeight: FontWeight.w900,
                                          fontSize: 13.5,
                                        ),
                                      ),
                                      const Text(
                                        'Store & Frames',
                                        style: TextStyle(
                                          color: Colors.white70,
                                          fontSize: 11,
                                        ),
                                      ),
                                    ],
                                  ),
                                ],
                              ),
                            ),
                          ),
                        ),
                        const SizedBox(width: 10),
                        Expanded(
                          child: GestureDetector(
                            onTap: _openWalletPage,
                            child: Container(
                              padding: const EdgeInsets.all(14),
                              decoration: BoxDecoration(
                                color: pal.card,
                                borderRadius: BorderRadius.circular(18),
                                border: Border.all(color: pal.border),
                              ),
                              child: Row(
                                children: [
                                  const Icon(
                                    Icons.account_balance_wallet_rounded,
                                    color: OraColors.gold,
                                    size: 24,
                                  ),
                                  const SizedBox(width: 10),
                                  Column(
                                    crossAxisAlignment: CrossAxisAlignment.start,
                                    children: [
                                      Text(
                                        'Wallet',
                                        style: TextStyle(
                                          color: pal.ink,
                                          fontWeight: FontWeight.w900,
                                          fontSize: 13.5,
                                        ),
                                      ),
                                      Text(
                                        '🪙 ${user.coins}',
                                        style: const TextStyle(
                                          color: OraColors.gold,
                                          fontWeight: FontWeight.w800,
                                          fontSize: 12,
                                        ),
                                      ),
                                    ],
                                  ),
                                ],
                              ),
                            ),
                          ),
                        ),
                      ],
                    ),
                    const SizedBox(height: 12),

                    // Relationships Card
                    Container(
                      padding: const EdgeInsets.all(14),
                      decoration: BoxDecoration(
                        color: pal.card,
                        borderRadius: BorderRadius.circular(20),
                        border: Border.all(color: pal.border),
                      ),
                      child: Column(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        children: [
                          Text(
                            'Relationship',
                            style: TextStyle(
                              color: pal.ink,
                              fontSize: 14.5,
                              fontWeight: FontWeight.w900,
                            ),
                          ),
                          const SizedBox(height: 10),
                          Row(
                            mainAxisAlignment: MainAxisAlignment.spaceAround,
                            children: [
                              _RelSlot(
                                label: 'Couple',
                                partner: user.relationships['Couple'],
                                grad: const [OraColors.purple, OraColors.pink],
                                pal: pal,
                                ownPhotoB64: user.photoB64,
                                ownPhotoUrl: user.photoUrl,
                                ownFrameId: user.activeFrameId,
                                partnerPhotoB64:
                                    photoForPartner(user.relationships['Couple']),
                                onTap: () => _pickPartner('Couple'),
                              ),
                              _RelSlot(
                                label: 'Friend',
                                partner: user.relationships['Friend'],
                                grad: const [Color(0xFF3B82F6), OraColors.sky],
                                pal: pal,
                                onTap: () => _pickPartner('Friend'),
                              ),
                              _RelSlot(
                                label: 'Sister',
                                partner: user.relationships['Sister'],
                                grad: const [OraColors.gold, Color(0xFFF97316)],
                                pal: pal,
                                onTap: () => _pickPartner('Sister'),
                              ),
                              _RelSlot(
                                label: 'Bro',
                                partner: user.relationships['Bro'],
                                grad: const [Color(0xFF6366F1), OraColors.purple],
                                pal: pal,
                                onTap: () => _pickPartner('Bro'),
                              ),
                            ],
                          ),
                        ],
                      ),
                    ),
                    const SizedBox(height: 12),

                    // 4-Column Icon Grid Menu
                    Container(
                      padding: const EdgeInsets.all(12),
                      decoration: BoxDecoration(
                        color: pal.card,
                        borderRadius: BorderRadius.circular(22),
                        border: Border.all(color: pal.border),
                      ),
                      child: GridView.builder(
                        shrinkWrap: true,
                        physics: const NeverScrollableScrollPhysics(),
                        itemCount: gridItems.length,
                        gridDelegate:
                            const SliverGridDelegateWithFixedCrossAxisCount(
                          crossAxisCount: 4,
                          mainAxisSpacing: 10,
                          crossAxisSpacing: 10,
                          childAspectRatio: 0.9,
                        ),
                        itemBuilder: (_, i) {
                          final item = gridItems[i];
                          return GestureDetector(
                            onTap: item.onTap,
                            child: Container(
                              decoration: BoxDecoration(
                                color: pal.cardAlt,
                                borderRadius: BorderRadius.circular(16),
                                border: Border.all(color: pal.border),
                              ),
                              child: Column(
                                mainAxisAlignment: MainAxisAlignment.center,
                                children: [
                                  Container(
                                    width: 38,
                                    height: 38,
                                    decoration: BoxDecoration(
                                      borderRadius: BorderRadius.circular(12),
                                      color: ac(item.color, 0.16),
                                    ),
                                    child: Icon(
                                      item.icon,
                                      color: item.color,
                                      size: 20,
                                    ),
                                  ),
                                  const SizedBox(height: 6),
                                  Text(
                                    item.label,
                                    maxLines: 1,
                                    overflow: TextOverflow.ellipsis,
                                    style: TextStyle(
                                      color: pal.ink,
                                      fontWeight: FontWeight.w800,
                                      fontSize: 11.5,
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
              ),
            ),
          ],
        ),
      ),
    );
  }
}

class _CoverIconBtn extends StatelessWidget {
  final IconData icon;
  final VoidCallback onTap;

  const _CoverIconBtn({required this.icon, required this.onTap});

  @override
  Widget build(BuildContext context) {
    return GestureDetector(
      onTap: onTap,
      child: Container(
        width: 38,
        height: 38,
        decoration: BoxDecoration(
          shape: BoxShape.circle,
          color: ac(Colors.black, 0.42),
          border: Border.all(color: ac(Colors.white, 0.35)),
        ),
        child: Icon(icon, color: Colors.white, size: 19),
      ),
    );
  }
}

class _StatCol extends StatelessWidget {
  final String count;
  final String label;
  final OraPalette pal;

  const _StatCol({
    required this.count,
    required this.label,
    required this.pal,
  });

  @override
  Widget build(BuildContext context) {
    return Expanded(
      child: Column(
        children: [
          Text(
            count,
            style: TextStyle(
              color: pal.ink,
              fontWeight: FontWeight.w900,
              fontSize: 17,
            ),
          ),
          const SizedBox(height: 2),
          Text(
            label,
            style: TextStyle(
              color: pal.muted,
              fontWeight: FontWeight.w600,
              fontSize: 12,
            ),
          ),
        ],
      ),
    );
  }
}

class _RelSlot extends StatelessWidget {
  final String label;
  final String? partner;
  final List<Color> grad;
  final OraPalette pal;
  final VoidCallback onTap;
  final String? ownPhotoB64;
  final String? ownPhotoUrl;
  final String? ownFrameId;
  final String? partnerPhotoB64;

  const _RelSlot({
    required this.label,
    required this.partner,
    required this.grad,
    required this.pal,
    required this.onTap,
    this.ownPhotoB64,
    this.ownPhotoUrl,
    this.ownFrameId,
    this.partnerPhotoB64,
  });

  @override
  Widget build(BuildContext context) {
    final isCouple = label == 'Couple';
    Widget avatar;
    if (isCouple) {
      avatar = SizedBox(
        width: 62,
        height: 48,
        child: Stack(
          clipBehavior: Clip.none,
          children: [
            Positioned(
              left: 0,
              top: 2,
              child: AvatarWithFrame(
                name: 'Aap',
                photoB64: ownPhotoB64,
                photoUrl: ownPhotoUrl,
                frameId: ownFrameId,
                size: 30,
              ),
            ),
            if (partner != null)
              Positioned(
                right: 0,
                top: 2,
                child: AvatarWithFrame(
                  name: partner!,
                  photoB64: partnerPhotoB64,
                  size: 30,
                ),
              )
            else
              Positioned(
                right: 0,
                bottom: 0,
                child: Container(
                  width: 21,
                  height: 21,
                  decoration: BoxDecoration(
                    color: pal.card,
                    shape: BoxShape.circle,
                    border: Border.all(color: grad.last, width: 1.5),
                  ),
                  child: Icon(Icons.add_rounded, color: grad.last, size: 16),
                ),
              ),
            if (partner != null)
              Positioned(
                left: 22,
                bottom: -1,
                child: Container(
                  width: 19,
                  height: 19,
                  decoration: BoxDecoration(
                    gradient: LinearGradient(colors: grad),
                    shape: BoxShape.circle,
                    border: Border.all(color: pal.card, width: 1.5),
                  ),
                  child: const Icon(Icons.favorite_rounded,
                      color: Colors.white, size: 10),
                ),
              ),
          ],
        ),
      );
    } else {
      avatar = Container(
        width: 48,
        height: 48,
        decoration: BoxDecoration(
          shape: BoxShape.circle,
          color: pal.cardAlt,
          border: Border.all(color: grad.first, width: 1.8),
        ),
        alignment: Alignment.center,
        child: partner != null
            ? Text(
                partner![0].toUpperCase(),
                style: TextStyle(
                  color: pal.ink,
                  fontWeight: FontWeight.w900,
                  fontSize: 18,
                ),
              )
            : Icon(Icons.add_rounded, color: grad.first, size: 22),
      );
    }

    return GestureDetector(
      onTap: onTap,
      child: Column(
        children: [
          avatar,
          const SizedBox(height: 5),
          Container(
            padding: const EdgeInsets.symmetric(horizontal: 8, vertical: 2),
            decoration: BoxDecoration(
              gradient: LinearGradient(colors: grad),
              borderRadius: BorderRadius.circular(99),
            ),
            child: Text(
              partner ?? label,
              style: const TextStyle(
                color: Colors.white,
                fontSize: 10,
                fontWeight: FontWeight.w800,
              ),
            ),
          ),
        ],
      ),
    );
  }
}

class _ProfileGridItem {
  final IconData icon;
  final String label;
  final Color color;
  final VoidCallback onTap;

  const _ProfileGridItem({
    required this.icon,
    required this.label,
    required this.color,
    required this.onTap,
  });
}

class _WalletSubPage extends StatelessWidget {
  final OraStore store;

  const _WalletSubPage({required this.store});

  @override
  Widget build(BuildContext context) {
    final pal = OraPalette(store.isDark);
    const packs = [
      (100, '₹49'),
      (500, '₹199'),
      (1200, '₹499'),
      (3000, '₹999'),
    ];

    return AnimatedBuilder(
      animation: store,
      builder: (_, __) => Scaffold(
        backgroundColor: pal.bg,
        appBar: AppBar(
          backgroundColor: pal.card,
          foregroundColor: pal.ink,
          elevation: 0,
          title: const Text(
            'Wallet & Coins',
            style: TextStyle(fontWeight: FontWeight.w900),
          ),
        ),
        body: ListView(
          padding: const EdgeInsets.all(16),
          children: [
            Container(
              padding: const EdgeInsets.all(20),
              decoration: BoxDecoration(
                gradient: OraColors.luxuryHeroGrad,
                borderRadius: BorderRadius.circular(24),
                border: Border.all(color: ac(OraColors.gold, 0.5)),
              ),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  const Text(
                    'Available Balance',
                    style: TextStyle(color: Colors.white70, fontSize: 13),
                  ),
                  const SizedBox(height: 6),
                  Text(
                    '🪙 ${store.user.coins} Coins',
                    style: const TextStyle(
                      color: OraColors.goldLight,
                      fontSize: 28,
                      fontWeight: FontWeight.w900,
                    ),
                  ),
                  const SizedBox(height: 4),
                  Text(
                    '💎 ${store.user.diamonds} Diamonds',
                    style: const TextStyle(color: Colors.white, fontSize: 14),
                  ),
                ],
              ),
            ),
            const SizedBox(height: 18),
            Text(
              'Buy Coins',
              style: TextStyle(
                color: pal.ink,
                fontSize: 17,
                fontWeight: FontWeight.w900,
              ),
            ),
            const SizedBox(height: 10),
            GridView.builder(
              shrinkWrap: true,
              physics: const NeverScrollableScrollPhysics(),
              itemCount: packs.length,
              gridDelegate: const SliverGridDelegateWithFixedCrossAxisCount(
                crossAxisCount: 2,
                mainAxisSpacing: 10,
                crossAxisSpacing: 10,
                childAspectRatio: 1.45,
              ),
              itemBuilder: (_, i) {
                final (coins, price) = packs[i];
                return GestureDetector(
                  onTap: () async {
                    await store.addCoins(coins);
                    if (context.mounted) {
                      ScaffoldMessenger.of(context).showSnackBar(
                        SnackBar(content: Text('🪙 +$coins Coins add ho gaye!')),
                      );
                    }
                  },
                  child: Container(
                    padding: const EdgeInsets.all(14),
                    decoration: BoxDecoration(
                      color: pal.card,
                      borderRadius: BorderRadius.circular(20),
                      border: Border.all(color: pal.border),
                    ),
                    child: Column(
                      mainAxisAlignment: MainAxisAlignment.center,
                      children: [
                        Text(
                          '🪙 $coins',
                          style: const TextStyle(
                            color: OraColors.gold,
                            fontSize: 18,
                            fontWeight: FontWeight.w900,
                          ),
                        ),
                        const SizedBox(height: 6),
                        Container(
                          padding: const EdgeInsets.symmetric(
                            horizontal: 14,
                            vertical: 5,
                          ),
                          decoration: BoxDecoration(
                            gradient: OraColors.brandGrad,
                            borderRadius: BorderRadius.circular(99),
                          ),
                          child: Text(
                            price,
                            style: const TextStyle(
                              color: Colors.white,
                              fontWeight: FontWeight.w800,
                              fontSize: 12,
                            ),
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
}

class _StoreSubPage extends StatefulWidget {
  final OraStore store;
  final bool bagOnly;
  final StoreCategory initialCategory;

  const _StoreSubPage({
    required this.store,
    required this.bagOnly,
    required this.initialCategory,
  });

  @override
  State<_StoreSubPage> createState() => _StoreSubPageState();
}

class _StoreSubPageState extends State<_StoreSubPage> {
  late StoreCategory _cat;

  @override
  void initState() {
    super.initState();
    _cat = widget.initialCategory;
    widget.store.refreshCatalog();
  }

  @override
  Widget build(BuildContext context) {
    final pal = OraPalette(widget.store.isDark);
    return AnimatedBuilder(
      animation: widget.store,
      builder: (_, __) {
        final user = widget.store.user;
        final source = widget.store.visibleStoreItems;
        final items = source.where((it) {
          if (widget.bagOnly && !user.ownedItemIds.contains(it.id)) return false;
          return it.category == _cat;
        }).toList();

        return Scaffold(
          backgroundColor: pal.bg,
          appBar: AppBar(
            backgroundColor: pal.card,
            foregroundColor: pal.ink,
            elevation: 0,
            title: Text(
              widget.bagOnly ? 'My Bag' : 'Ora Store',
              style: const TextStyle(fontWeight: FontWeight.w900),
            ),
            actions: [
              IconButton(
                onPressed: widget.store.refreshCatalog,
                icon: const Icon(Icons.refresh_rounded),
              ),
              Center(
                child: Padding(
                  padding: const EdgeInsets.only(right: 16),
                  child: Text(
                    '🪙 ${user.coins}',
                    style: const TextStyle(
                      color: OraColors.gold,
                      fontWeight: FontWeight.w900,
                    ),
                  ),
                ),
              ),
            ],
          ),
          body: Column(
            children: [
              SizedBox(
                height: 54,
                child: ListView(
                  scrollDirection: Axis.horizontal,
                  padding: const EdgeInsets.fromLTRB(14, 10, 14, 6),
                  children: [
                    (StoreCategory.frame, 'Frames'),
                    (StoreCategory.entry, 'Entry'),
                    (StoreCategory.bubble, 'Chat Bubble'),
                    (StoreCategory.wallpaper, 'Wallpaper'),
                    (StoreCategory.gift, 'Gifts'),
                    (StoreCategory.vipBadge, 'VIP Patti'),
                  ].map((entry) {
                    final sel = _cat == entry.$1;
                    return Padding(
                      padding: const EdgeInsets.only(right: 8),
                      child: GestureDetector(
                        onTap: () => setState(() => _cat = entry.$1),
                        child: Container(
                          padding: const EdgeInsets.symmetric(horizontal: 14),
                          decoration: BoxDecoration(
                            gradient: sel ? OraColors.brandGrad : null,
                            color: sel ? null : pal.card,
                            borderRadius: BorderRadius.circular(99),
                            border: sel ? null : Border.all(color: pal.border),
                          ),
                          alignment: Alignment.center,
                          child: Text(
                            entry.$2,
                            style: TextStyle(
                              color: sel ? Colors.white : pal.muted,
                              fontWeight: FontWeight.w800,
                              fontSize: 12.5,
                            ),
                          ),
                        ),
                      ),
                    );
                  }).toList(),
                ),
              ),
              Expanded(
                child: items.isEmpty
                    ? Center(
                        child: Padding(
                          padding: const EdgeInsets.all(24),
                          child: Text(
                            widget.bagOnly
                                ? 'Aapke bag mein abhi koi item nahi hai.'
                                : 'Cloudflare R2 bucket mein is folder mein files (.png/.mp4/.svga/.webm/.json) upload karein — yahan apne aap dikhega.',
                            textAlign: TextAlign.center,
                            style: TextStyle(color: pal.muted),
                          ),
                        ),
                      )
                    : GridView.builder(
                        padding: const EdgeInsets.all(14),
                        itemCount: items.length,
                        gridDelegate:
                            const SliverGridDelegateWithFixedCrossAxisCount(
                          crossAxisCount: 2,
                          mainAxisSpacing: 12,
                          crossAxisSpacing: 12,
                          childAspectRatio: 0.78,
                        ),
                        itemBuilder: (_, i) {
                          final it = items[i];
                          final owned = user.ownedItemIds.contains(it.id);
                          final equipped = user.activeFrameId == it.id ||
                              user.activeEntryId == it.id ||
                              user.activeBubbleId == it.id ||
                              user.activeVipBadgeId == it.id;

                          Widget preview;
                          if (it.category == StoreCategory.frame) {
                            preview = AvatarWithFrame(
                              name: user.name,
                              photoB64: user.photoB64,
                              photoUrl: user.photoUrl,
                              frameId: it.id,
                              frameUrl: it.url,
                              frameMediaType: it.mediaType,
                              size: 62,
                            );
                          } else if (it.category == StoreCategory.bubble &&
                              (it.url ?? '').isNotEmpty) {
                            preview = NineSliceBubbleContainer(
                              imageUrl: it.url,
                              nineSlice: it.nineSlice,
                              child: const Text(
                                'Ora Chat',
                                style: TextStyle(
                                  color: Colors.white,
                                  fontWeight: FontWeight.w800,
                                  fontSize: 12,
                                ),
                              ),
                            );
                          } else if ((it.url ?? '').isNotEmpty) {
                            preview = ClipRRect(
                              borderRadius: BorderRadius.circular(14),
                              child: OraMediaView(
                                url: it.url!,
                                mediaType: it.mediaType,
                                width: 84,
                                height: 74,
                                fit: BoxFit.contain,
                              ),
                            );
                          } else {
                            preview = const Icon(
                              Icons.auto_awesome_rounded,
                              color: OraColors.gold,
                              size: 36,
                            );
                          }

                          return Container(
                            padding: const EdgeInsets.all(12),
                            decoration: BoxDecoration(
                              color: pal.card,
                              borderRadius: BorderRadius.circular(22),
                              border: Border.all(
                                color: equipped
                                    ? OraColors.gold
                                    : pal.border,
                                width: equipped ? 2 : 1,
                              ),
                            ),
                            child: Column(
                              children: [
                                if (it.tag.isNotEmpty)
                                  Align(
                                    alignment: Alignment.topRight,
                                    child: Container(
                                      padding: const EdgeInsets.symmetric(
                                        horizontal: 8,
                                        vertical: 2,
                                      ),
                                      decoration: BoxDecoration(
                                        gradient: OraColors.goldGrad,
                                        borderRadius: BorderRadius.circular(99),
                                      ),
                                      child: Text(
                                        it.tag,
                                        style: const TextStyle(
                                          color: Color(0xFF281500),
                                          fontSize: 10,
                                          fontWeight: FontWeight.w900,
                                        ),
                                      ),
                                    ),
                                  ),
                                Expanded(
                                  child: Center(child: preview),
                                ),
                                Text(
                                  it.name,
                                  maxLines: 1,
                                  overflow: TextOverflow.ellipsis,
                                  style: TextStyle(
                                    color: pal.ink,
                                    fontWeight: FontWeight.w800,
                                    fontSize: 13,
                                  ),
                                ),
                                const SizedBox(height: 3),
                                Text(
                                  owned ? 'Owned' : '🪙 ${it.price}',
                                  style: TextStyle(
                                    color: owned
                                        ? pal.accent
                                        : OraColors.gold,
                                    fontWeight: FontWeight.w800,
                                    fontSize: 12,
                                  ),
                                ),
                                const SizedBox(height: 8),
                                SizedBox(
                                  width: double.infinity,
                                  child: GestureDetector(
                                    onTap: () async {
                                      final err = await widget.store
                                          .buyOrEquipStoreItem(it);
                                      if (err != null && context.mounted) {
                                        ScaffoldMessenger.of(context)
                                            .showSnackBar(
                                          SnackBar(content: Text(err)),
                                        );
                                      }
                                    },
                                    child: Container(
                                      padding: const EdgeInsets.symmetric(
                                        vertical: 8,
                                      ),
                                      decoration: BoxDecoration(
                                        gradient: equipped
                                            ? OraColors.goldGrad
                                            : OraColors.brandGrad,
                                        borderRadius: BorderRadius.circular(99),
                                      ),
                                      alignment: Alignment.center,
                                      child: Text(
                                        equipped
                                            ? 'Equipped ✓'
                                            : (owned ? 'Lagayein' : 'Buy'),
                                        style: TextStyle(
                                          color: equipped
                                              ? const Color(0xFF281500)
                                              : Colors.white,
                                          fontWeight: FontWeight.w900,
                                          fontSize: 12,
                                        ),
                                      ),
                                    ),
                                  ),
                                ),
                              ],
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

class _SettingsSubPage extends StatelessWidget {
  final OraStore store;

  const _SettingsSubPage({required this.store});

  @override
  Widget build(BuildContext context) {
    final pal = OraPalette(store.isDark);
    return AnimatedBuilder(
      animation: store,
      builder: (_, __) => Scaffold(
        backgroundColor: pal.bg,
        appBar: AppBar(
          backgroundColor: pal.card,
          foregroundColor: pal.ink,
          elevation: 0,
          title: const Text(
            'Settings',
            style: TextStyle(fontWeight: FontWeight.w900),
          ),
        ),
        body: ListView(
          padding: const EdgeInsets.all(16),
          children: [
            Container(
              decoration: BoxDecoration(
                color: pal.card,
                borderRadius: BorderRadius.circular(20),
                border: Border.all(color: pal.border),
              ),
              child: Column(
                children: [
                  SwitchListTile(
                    value: store.isDark,
                    activeTrackColor: OraColors.purple,
                    title: Text(
                      'Royal Dark Mode',
                      style: TextStyle(
                        color: pal.ink,
                        fontWeight: FontWeight.w800,
                      ),
                    ),
                    subtitle: Text(
                      'Dark ya Light theme badlein',
                      style: TextStyle(color: pal.muted, fontSize: 12),
                    ),
                    onChanged: (_) => store.toggleDarkMode(),
                  ),
                  Divider(height: 1, color: pal.border),
                  SwitchListTile(
                    value: store.backExitEnabled,
                    activeTrackColor: OraColors.purple,
                    title: Text(
                      'Back Button Exit Confirm',
                      style: TextStyle(
                        color: pal.ink,
                        fontWeight: FontWeight.w800,
                      ),
                    ),
                    subtitle: Text(
                      'Home par double-tap Back se app band ho',
                      style: TextStyle(color: pal.muted, fontSize: 12),
                    ),
                    onChanged: store.setBackExitEnabled,
                  ),
                ],
              ),
            ),
            const SizedBox(height: 18),
            ElevatedButton.icon(
              onPressed: () {
                Navigator.pop(context);
                store.logout();
              },
              style: ElevatedButton.styleFrom(
                backgroundColor: OraColors.rose,
                foregroundColor: Colors.white,
                padding: const EdgeInsets.symmetric(vertical: 15),
                shape: RoundedRectangleBorder(
                  borderRadius: BorderRadius.circular(18),
                ),
              ),
              icon: const Icon(Icons.logout_rounded),
              label: const Text(
                'Log Out',
                style: TextStyle(fontWeight: FontWeight.w900),
              ),
            ),
          ],
        ),
      ),
    );
  }
}
