import 'dart:convert';
import 'dart:typed_data';

import 'package:flutter/material.dart';
import 'package:flutter/services.dart';

import '../models/ora_models.dart';
import '../state/ora_store.dart';
import '../theme/ora_theme.dart';
import '../widgets/avatar_with_frame.dart';
import '../widgets/ora_media_view.dart';

class UserProfileWallScreen extends StatefulWidget {
  final OraStore store;
  final UserProfile profile;
  final bool isMe;

  const UserProfileWallScreen({
    super.key,
    required this.store,
    required this.profile,
    required this.isMe,
  });

  @override
  State<UserProfileWallScreen> createState() => _UserProfileWallScreenState();
}

class _UserProfileWallScreenState extends State<UserProfileWallScreen> {
  int _tab = 0; // 0 = About Me & Gift Wall, 1 = Moments
  Uint8List? _coverBytes;

  @override
  void initState() {
    super.initState();
    _syncCover();
  }

  void _syncCover() {
    final c = widget.profile.coverB64;
    if (c != null && c.isNotEmpty) {
      try {
        _coverBytes = base64Decode(c.contains(',') ? c.split(',').last : c);
        return;
      } catch (_) {}
    }
    _coverBytes = null;
  }

  void _editFamilyDialog() {
    final ctrl = TextEditingController(text: widget.profile.familyName);
    showDialog<void>(
      context: context,
      builder: (ctx) => AlertDialog(
        backgroundColor: const Color(0xFF1F1638),
        shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(20)),
        title: const Text(
          'Family Name',
          style: TextStyle(color: Colors.white, fontWeight: FontWeight.w900),
        ),
        content: TextField(
          controller: ctrl,
          style: const TextStyle(color: Colors.white),
          decoration: const InputDecoration(
            hintText: 'Jaise: Royal Mehfil Family',
            hintStyle: TextStyle(color: Colors.white54),
          ),
        ),
        actions: [
          TextButton(
            onPressed: () => Navigator.pop(ctx),
            child: const Text('Cancel', style: TextStyle(color: Colors.white60)),
          ),
          ElevatedButton(
            onPressed: () async {
              await widget.store.setFamilyName(ctrl.text);
              if (ctx.mounted) Navigator.pop(ctx);
            },
            style: ElevatedButton.styleFrom(backgroundColor: OraColors.purple),
            child: const Text('Save'),
          ),
        ],
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    return AnimatedBuilder(
      animation: widget.store,
      builder: (_, __) {
        final p = widget.isMe ? widget.store.user : widget.profile;
        final pal = OraPalette(widget.store.isDark);
        final moments = widget.store.moments
            .where((m) => m.authorUid == p.uid || m.authorName == p.name)
            .toList();
        final giftEntries = p.receivedGifts.entries.toList()
          ..sort((a, b) => b.value.compareTo(a.value));
        final topFans = p.topGifters.entries.toList()
          ..sort((a, b) => b.value.compareTo(a.value));
        final totalGiftsReceived =
            p.receivedGifts.values.fold<int>(0, (sum, v) => sum + v);

        return Scaffold(
          backgroundColor: pal.bg,
          bottomNavigationBar: widget.isMe
              ? null
              : SafeArea(
                  child: Container(
                    padding: const EdgeInsets.fromLTRB(16, 10, 16, 12),
                    decoration: BoxDecoration(
                      color: pal.card,
                      border: Border(top: BorderSide(color: pal.border)),
                    ),
                    child: Row(
                      children: [
                        Expanded(
                          child: OutlinedButton.icon(
                            onPressed: () => widget.store.toggleFollow(p.name),
                            icon: Icon(
                              widget.store.followedUsers.contains(p.name)
                                  ? Icons.check_rounded
                                  : Icons.add_rounded,
                              color: pal.accent,
                            ),
                            label: Text(
                              widget.store.followedUsers.contains(p.name)
                                  ? 'Following'
                                  : 'Follow',
                              style: TextStyle(color: pal.ink, fontWeight: FontWeight.w800),
                            ),
                          ),
                        ),
                        const SizedBox(width: 12),
                        Expanded(
                          child: ElevatedButton.icon(
                            onPressed: () {
                              Navigator.pop(context);
                              widget.store.leaveActiveRoom();
                              widget.store.switchTab(NavTab.messages);
                              widget.store.openDirectChat(
                                p.name,
                                peerUid: p.uid,
                                peerPhotoUrl: p.photoUrl,
                              );
                            },
                            style: ElevatedButton.styleFrom(
                              backgroundColor: OraColors.purple,
                              foregroundColor: Colors.white,
                            ),
                            icon: const Icon(Icons.chat_bubble_rounded, size: 18),
                            label: const Text('Message', style: TextStyle(fontWeight: FontWeight.w800)),
                          ),
                        ),
                      ],
                    ),
                  ),
                ),
          body: ListView(
            padding: const EdgeInsets.only(bottom: 36),
            children: [
              // Cover Banner + Back
              Stack(
                clipBehavior: Clip.none,
                children: [
                  Container(
                    height: 210,
                    width: double.infinity,
                    decoration: BoxDecoration(
                      gradient: (_coverBytes == null &&
                              (p.coverUrl == null || p.coverUrl!.isEmpty))
                          ? OraColors.luxuryHeroGrad
                          : null,
                      image: _coverBytes != null
                          ? DecorationImage(
                              image: MemoryImage(_coverBytes!),
                              fit: BoxFit.cover,
                            )
                          : ((p.coverUrl != null && p.coverUrl!.isNotEmpty)
                              ? DecorationImage(
                                  image: NetworkImage(p.coverUrl!),
                                  fit: BoxFit.cover,
                                )
                              : null),
                    ),
                  ),
                  Positioned(
                    top: MediaQuery.of(context).padding.top + 8,
                    left: 12,
                    child: CircleAvatar(
                      backgroundColor: Colors.black54,
                      child: IconButton(
                        onPressed: () => Navigator.pop(context),
                        icon: const Icon(Icons.arrow_back_ios_new_rounded, color: Colors.white, size: 18),
                      ),
                    ),
                  ),
                ],
              ),

              Transform.translate(
                offset: const Offset(0, -44),
                child: Padding(
                  padding: const EdgeInsets.symmetric(horizontal: 14),
                  child: Column(
                    children: [
                      AvatarWithFrame(
                        name: p.name,
                        photoB64: widget.isMe ? p.photoB64 : null,
                        photoUrl: p.photoUrl,
                        frameId: p.activeFrameId,
                        frameUrl: p.activeFrameUrl,
                        size: 92,
                      ),
                      const SizedBox(height: 8),
                      Text(
                        p.name,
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
                              Clipboard.setData(ClipboardData(text: p.uid));
                              ScaffoldMessenger.of(context).showSnackBar(
                                SnackBar(content: Text('UID copy ho gaya: ${p.uid}')),
                              );
                            },
                            child: Container(
                              padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 4),
                              decoration: BoxDecoration(
                                color: pal.pill,
                                borderRadius: BorderRadius.circular(99),
                              ),
                              child: Text(
                                'UID: ${p.uid}',
                                style: TextStyle(
                                  color: pal.accent,
                                  fontWeight: FontWeight.w800,
                                  fontSize: 12,
                                ),
                              ),
                            ),
                          ),
                          if (p.vipLevel > 0)
                            Container(
                              padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 4),
                              decoration: BoxDecoration(
                                gradient: OraColors.goldGrad,
                                borderRadius: BorderRadius.circular(99),
                              ),
                              child: Text(
                                'VIP${p.vipLevel}',
                                style: const TextStyle(
                                  color: Color(0xFF281500),
                                  fontWeight: FontWeight.w900,
                                  fontSize: 11.5,
                                ),
                              ),
                            ),
                          Container(
                            padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 4),
                            decoration: BoxDecoration(
                              gradient: OraColors.brandGrad,
                              borderRadius: BorderRadius.circular(99),
                            ),
                            child: Text(
                              'Lv.${p.sendingLevel}',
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
                        p.bio,
                        textAlign: TextAlign.center,
                        style: TextStyle(color: pal.muted, fontSize: 13),
                      ),
                      const SizedBox(height: 14),

                      // Stats Row
                      Container(
                        padding: const EdgeInsets.symmetric(vertical: 12),
                        decoration: BoxDecoration(
                          color: pal.card,
                          borderRadius: BorderRadius.circular(18),
                          border: Border.all(color: pal.border),
                        ),
                        child: Row(
                          children: [
                            _Stat(label: 'Followers', count: '${p.followers}', pal: pal),
                            _Stat(label: 'Following', count: '${p.following}', pal: pal),
                            _Stat(label: 'Friends', count: '${p.friends}', pal: pal),
                            _Stat(label: 'Gifts', count: '$totalGiftsReceived', pal: pal),
                          ],
                        ),
                      ),
                      const SizedBox(height: 12),

                      // Tab Switch: About Me / Moments
                      Row(
                        children: [
                          Expanded(
                            child: GestureDetector(
                              onTap: () => setState(() => _tab = 0),
                              child: Container(
                                padding: const EdgeInsets.symmetric(vertical: 10),
                                decoration: BoxDecoration(
                                  gradient: _tab == 0 ? OraColors.brandGrad : null,
                                  color: _tab == 0 ? null : pal.card,
                                  borderRadius: BorderRadius.circular(99),
                                  border: _tab == 0 ? null : Border.all(color: pal.border),
                                ),
                                alignment: Alignment.center,
                                child: Text(
                                  'Wall · Gift Wall & Family',
                                  style: TextStyle(
                                    color: _tab == 0 ? Colors.white : pal.muted,
                                    fontWeight: FontWeight.w800,
                                    fontSize: 12.5,
                                  ),
                                ),
                              ),
                            ),
                          ),
                          const SizedBox(width: 8),
                          Expanded(
                            child: GestureDetector(
                              onTap: () => setState(() => _tab = 1),
                              child: Container(
                                padding: const EdgeInsets.symmetric(vertical: 10),
                                decoration: BoxDecoration(
                                  gradient: _tab == 1 ? OraColors.brandGrad : null,
                                  color: _tab == 1 ? null : pal.card,
                                  borderRadius: BorderRadius.circular(99),
                                  border: _tab == 1 ? null : Border.all(color: pal.border),
                                ),
                                alignment: Alignment.center,
                                child: Text(
                                  'Moments (${moments.length})',
                                  style: TextStyle(
                                    color: _tab == 1 ? Colors.white : pal.muted,
                                    fontWeight: FontWeight.w800,
                                    fontSize: 12.5,
                                  ),
                                ),
                              ),
                            ),
                          ),
                        ],
                      ),
                      const SizedBox(height: 12),

                      if (_tab == 0) ...[
                        // Family Card
                        Container(
                          padding: const EdgeInsets.all(14),
                          decoration: BoxDecoration(
                            color: pal.card,
                            borderRadius: BorderRadius.circular(20),
                            border: Border.all(color: pal.border),
                          ),
                          child: Row(
                            children: [
                              Container(
                                width: 44,
                                height: 44,
                                decoration: BoxDecoration(
                                  gradient: OraColors.brandGrad,
                                  borderRadius: BorderRadius.circular(14),
                                ),
                                child: const Icon(Icons.groups_rounded, color: Colors.white),
                              ),
                              const SizedBox(width: 12),
                              Expanded(
                                child: Column(
                                  crossAxisAlignment: CrossAxisAlignment.start,
                                  children: [
                                    Text(
                                      'Family',
                                      style: TextStyle(
                                        color: pal.muted,
                                        fontSize: 11.5,
                                        fontWeight: FontWeight.w700,
                                      ),
                                    ),
                                    Text(
                                      p.familyName.isNotEmpty
                                          ? p.familyName
                                          : 'Abhi kisi Family se nahi jude',
                                      style: TextStyle(
                                        color: pal.ink,
                                        fontWeight: FontWeight.w900,
                                        fontSize: 14.5,
                                      ),
                                    ),
                                  ],
                                ),
                              ),
                              if (widget.isMe)
                                TextButton(
                                  onPressed: _editFamilyDialog,
                                  child: Text(
                                    p.familyName.isEmpty ? 'Set Family' : 'Edit',
                                    style: TextStyle(color: pal.accent, fontWeight: FontWeight.w800),
                                  ),
                                ),
                            ],
                          ),
                        ),
                        const SizedBox(height: 12),

                        // Badges Card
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
                                'Honor Badges',
                                style: TextStyle(
                                  color: pal.ink,
                                  fontWeight: FontWeight.w900,
                                  fontSize: 15,
                                ),
                              ),
                              const SizedBox(height: 10),
                              Wrap(
                                spacing: 8,
                                runSpacing: 8,
                                children: [
                                  _HonorChip(
                                    icon: Icons.star_rounded,
                                    label: 'Wealth Lv.${p.sendingLevel}',
                                    color: OraColors.gold,
                                    pal: pal,
                                  ),
                                  _HonorChip(
                                    icon: Icons.workspace_premium_rounded,
                                    label: p.vipLevel > 0 ? 'VIP${p.vipLevel}' : 'Noble VIP',
                                    color: OraColors.pink,
                                    pal: pal,
                                  ),
                                  _HonorChip(
                                    icon: Icons.card_giftcard_rounded,
                                    label: '$totalGiftsReceived Gifts',
                                    color: OraColors.purple,
                                    pal: pal,
                                  ),
                                  _HonorChip(
                                    icon: Icons.groups_rounded,
                                    label: p.familyName.isNotEmpty ? p.familyName : 'Family Honor',
                                    color: OraColors.sky,
                                    pal: pal,
                                  ),
                                ],
                              ),
                            ],
                          ),
                        ),
                        const SizedBox(height: 12),

                        // Gift Wall Card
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
                              Row(
                                children: [
                                  Text(
                                    'Gift Wall ($totalGiftsReceived)',
                                    style: TextStyle(
                                      color: pal.ink,
                                      fontWeight: FontWeight.w900,
                                      fontSize: 15,
                                    ),
                                  ),
                                  const Spacer(),
                                  if (topFans.isNotEmpty)
                                    Text(
                                      'Top Fan: ${topFans.first.key}',
                                      style: const TextStyle(
                                        color: OraColors.gold,
                                        fontWeight: FontWeight.w800,
                                        fontSize: 12,
                                      ),
                                    ),
                                ],
                              ),
                              const SizedBox(height: 10),
                              if (giftEntries.isEmpty)
                                Padding(
                                  padding: const EdgeInsets.symmetric(vertical: 14),
                                  child: Text(
                                    'Abhi koi gift receive nahi hua hai.',
                                    style: TextStyle(color: pal.muted, fontSize: 13),
                                  ),
                                )
                              else
                                Wrap(
                                  spacing: 10,
                                  runSpacing: 10,
                                  children: giftEntries.map((e) {
                                    final item = OraStore.findCatalogItem(e.key);
                                    return Container(
                                      width: 82,
                                      padding: const EdgeInsets.all(8),
                                      decoration: BoxDecoration(
                                        color: pal.cardAlt,
                                        borderRadius: BorderRadius.circular(14),
                                        border: Border.all(color: pal.border),
                                      ),
                                      child: Column(
                                        children: [
                                          if (item?.url != null)
                                            OraMediaView(
                                              url: item!.url!,
                                              mediaType: item.mediaType,
                                              width: 38,
                                              height: 38,
                                            )
                                          else
                                            const Text('🎁', style: TextStyle(fontSize: 26)),
                                          const SizedBox(height: 4),
                                          Text(
                                            item?.name ?? e.key,
                                            maxLines: 1,
                                            overflow: TextOverflow.ellipsis,
                                            style: TextStyle(
                                              color: pal.ink,
                                              fontSize: 10.5,
                                              fontWeight: FontWeight.w700,
                                            ),
                                          ),
                                          Text(
                                            'x${e.value}',
                                            style: const TextStyle(
                                              color: OraColors.gold,
                                              fontWeight: FontWeight.w900,
                                              fontSize: 11,
                                            ),
                                          ),
                                        ],
                                      ),
                                    );
                                  }).toList(),
                                ),
                            ],
                          ),
                        ),
                      ] else ...[
                        if (moments.isEmpty)
                          Container(
                            padding: const EdgeInsets.all(24),
                            decoration: BoxDecoration(
                              color: pal.card,
                              borderRadius: BorderRadius.circular(18),
                              border: Border.all(color: pal.border),
                            ),
                            child: Text(
                              'Abhi koi moment post nahi hai.',
                              textAlign: TextAlign.center,
                              style: TextStyle(color: pal.muted),
                            ),
                          )
                        else
                          ...moments.map(
                            (m) => Container(
                              margin: const EdgeInsets.only(bottom: 10),
                              padding: const EdgeInsets.all(14),
                              decoration: BoxDecoration(
                                color: pal.card,
                                borderRadius: BorderRadius.circular(18),
                                border: Border.all(color: pal.border),
                              ),
                              child: Column(
                                crossAxisAlignment: CrossAxisAlignment.start,
                                children: [
                                  Text(m.caption, style: TextStyle(color: pal.ink)),
                                  if (m.mediaUrl != null) ...[
                                    const SizedBox(height: 8),
                                    ClipRRect(
                                      borderRadius: BorderRadius.circular(12),
                                      child: Image.network(m.mediaUrl!, fit: BoxFit.cover),
                                    ),
                                  ],
                                ],
                              ),
                            ),
                          ),
                      ],
                    ],
                  ),
                ),
              ),
            ],
          ),
        );
      },
    );
  }
}

class _Stat extends StatelessWidget {
  final String count;
  final String label;
  final OraPalette pal;

  const _Stat({required this.count, required this.label, required this.pal});

  @override
  Widget build(BuildContext context) {
    return Expanded(
      child: Column(
        children: [
          Text(
            count,
            style: TextStyle(color: pal.ink, fontSize: 17, fontWeight: FontWeight.w900),
          ),
          const SizedBox(height: 2),
          Text(label, style: TextStyle(color: pal.muted, fontSize: 11.5)),
        ],
      ),
    );
  }
}

class _HonorChip extends StatelessWidget {
  final IconData icon;
  final String label;
  final Color color;
  final OraPalette pal;

  const _HonorChip({
    required this.icon,
    required this.label,
    required this.color,
    required this.pal,
  });

  @override
  Widget build(BuildContext context) {
    return Container(
      padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 6),
      decoration: BoxDecoration(
        color: ac(color, 0.14),
        borderRadius: BorderRadius.circular(12),
        border: Border.all(color: ac(color, 0.45)),
      ),
      child: Row(
        mainAxisSize: MainAxisSize.min,
        children: [
          Icon(icon, color: color, size: 15),
          const SizedBox(width: 5),
          Text(
            label,
            style: TextStyle(color: pal.ink, fontSize: 11.5, fontWeight: FontWeight.w800),
          ),
        ],
      ),
    );
  }
}
