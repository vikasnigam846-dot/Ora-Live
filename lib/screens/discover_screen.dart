import 'dart:convert';
import 'dart:typed_data';

import 'package:flutter/material.dart';
import 'package:image_picker/image_picker.dart';

import '../models/ora_models.dart';
import '../state/ora_store.dart';
import '../theme/ora_theme.dart';
import '../widgets/avatar_with_frame.dart';

class DiscoverScreen extends StatefulWidget {
  final OraStore store;

  const DiscoverScreen({super.key, required this.store});

  @override
  State<DiscoverScreen> createState() => _DiscoverScreenState();
}

class _DiscoverScreenState extends State<DiscoverScreen> {
  final _postCtrl = TextEditingController();
  String? _draftImageB64;

  @override
  void dispose() {
    _postCtrl.dispose();
    super.dispose();
  }

  Future<void> _pickPhoto() async {
    final f = await ImagePicker().pickImage(
      source: ImageSource.gallery,
      maxWidth: 900,
      imageQuality: 82,
    );
    if (f != null) {
      final b = await f.readAsBytes();
      setState(() => _draftImageB64 = base64Encode(b));
    }
  }

  void _openComments(MomentPost post) {
    final pal = OraPalette(widget.store.isDark);
    final ctrl = TextEditingController();
    showModalBottomSheet<void>(
      context: context,
      isScrollControlled: true,
      backgroundColor: pal.card,
      shape: const RoundedRectangleBorder(
        borderRadius: BorderRadius.vertical(top: Radius.circular(26)),
      ),
      builder: (ctx) => StatefulBuilder(
        builder: (ctx, setS) => Padding(
          padding: EdgeInsets.fromLTRB(
            18,
            14,
            18,
            MediaQuery.of(ctx).viewInsets.bottom + 20,
          ),
          child: Column(
            mainAxisSize: MainAxisSize.min,
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              Text(
                'Comments (${post.comments.length})',
                style: TextStyle(
                  color: pal.ink,
                  fontSize: 17,
                  fontWeight: FontWeight.w900,
                ),
              ),
              const SizedBox(height: 10),
              if (post.comments.isEmpty)
                Padding(
                  padding: const EdgeInsets.symmetric(vertical: 16),
                  child: Text(
                    'Abhi koi comment nahi hai.',
                    style: TextStyle(color: pal.muted),
                  ),
                )
              else
                ...post.comments.map(
                  (c) => Container(
                    margin: const EdgeInsets.only(bottom: 8),
                    padding: const EdgeInsets.all(10),
                    decoration: BoxDecoration(
                      color: pal.cardAlt,
                      borderRadius: BorderRadius.circular(14),
                      border: Border.all(color: pal.border),
                    ),
                    child: Text(c, style: TextStyle(color: pal.ink)),
                  ),
                ),
              const SizedBox(height: 8),
              Row(
                children: [
                  Expanded(
                    child: TextField(
                      controller: ctrl,
                      style: TextStyle(color: pal.ink),
                      decoration: InputDecoration(
                        hintText: 'Comment likhein...',
                        hintStyle: TextStyle(color: pal.muted),
                        filled: true,
                        fillColor: pal.cardAlt,
                        border: OutlineInputBorder(
                          borderRadius: BorderRadius.circular(99),
                        ),
                        contentPadding: const EdgeInsets.symmetric(
                          horizontal: 14,
                          vertical: 10,
                        ),
                      ),
                    ),
                  ),
                  const SizedBox(width: 8),
                  IconButton(
                    onPressed: () {
                      if (ctrl.text.trim().isEmpty) return;
                      widget.store.addMomentComment(post, ctrl.text);
                      ctrl.clear();
                      setS(() {});
                    },
                    style: IconButton.styleFrom(
                      backgroundColor: OraColors.purple,
                      foregroundColor: Colors.white,
                    ),
                    icon: const Icon(Icons.send_rounded, size: 18),
                  ),
                ],
              ),
            ],
          ),
        ),
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    final store = widget.store;
    final pal = OraPalette(store.isDark);

    Uint8List? draftBytes;
    if (_draftImageB64 != null) {
      try {
        draftBytes = base64Decode(_draftImageB64!);
      } catch (_) {}
    }

    return Scaffold(
      backgroundColor: pal.bg,
      body: SafeArea(
        child: Column(
          children: [
            Padding(
              padding: const EdgeInsets.fromLTRB(16, 14, 16, 10),
              child: Row(
                children: [
                  Text(
                    'Moment',
                    style: TextStyle(
                      color: pal.ink,
                      fontSize: 22,
                      fontWeight: FontWeight.w900,
                    ),
                  ),
                  const Spacer(),
                  Container(
                    padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 5),
                    decoration: BoxDecoration(
                      color: pal.pill,
                      borderRadius: BorderRadius.circular(99),
                    ),
                    child: Text(
                      '${store.moments.length} posts',
                      style: TextStyle(
                        color: pal.accent,
                        fontSize: 12,
                        fontWeight: FontWeight.w800,
                      ),
                    ),
                  ),
                ],
              ),
            ),
            Container(
              margin: const EdgeInsets.symmetric(horizontal: 14),
              padding: const EdgeInsets.all(12),
              decoration: BoxDecoration(
                color: pal.card,
                borderRadius: BorderRadius.circular(20),
                border: Border.all(color: pal.border),
              ),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.stretch,
                children: [
                  Row(
                    children: [
                      Expanded(
                        child: TextField(
                          controller: _postCtrl,
                          style: TextStyle(color: pal.ink, fontSize: 14),
                          decoration: InputDecoration(
                            hintText: 'Aaj kya chal raha hai? Moment share karein...',
                            hintStyle: TextStyle(color: pal.muted, fontSize: 13),
                            border: InputBorder.none,
                          ),
                        ),
                      ),
                      IconButton(
                        onPressed: _pickPhoto,
                        icon: Icon(Icons.photo_library_rounded, color: pal.accent),
                      ),
                      GestureDetector(
                        onTap: () {
                          store.createMoment(
                            caption: _postCtrl.text,
                            imageB64: _draftImageB64,
                          );
                          _postCtrl.clear();
                          setState(() => _draftImageB64 = null);
                        },
                        child: Container(
                          padding: const EdgeInsets.symmetric(
                            horizontal: 14,
                            vertical: 8,
                          ),
                          decoration: BoxDecoration(
                            gradient: OraColors.brandGrad,
                            borderRadius: BorderRadius.circular(99),
                          ),
                          child: const Text(
                            'Post',
                            style: TextStyle(
                              color: Colors.white,
                              fontWeight: FontWeight.w800,
                              fontSize: 13,
                            ),
                          ),
                        ),
                      ),
                    ],
                  ),
                  if (draftBytes != null) ...[
                    const SizedBox(height: 8),
                    Stack(
                      children: [
                        ClipRRect(
                          borderRadius: BorderRadius.circular(14),
                          child: Image.memory(
                            draftBytes,
                            height: 120,
                            width: double.infinity,
                            fit: BoxFit.cover,
                          ),
                        ),
                        Positioned(
                          top: 6,
                          right: 6,
                          child: GestureDetector(
                            onTap: () => setState(() => _draftImageB64 = null),
                            child: Container(
                              padding: const EdgeInsets.all(4),
                              decoration: const BoxDecoration(
                                shape: BoxShape.circle,
                                color: Colors.black54,
                              ),
                              child: const Icon(
                                Icons.close_rounded,
                                color: Colors.white,
                                size: 16,
                              ),
                            ),
                          ),
                        ),
                      ],
                    ),
                  ],
                ],
              ),
            ),
            const SizedBox(height: 10),
            Expanded(
              child: ListView.separated(
                padding: const EdgeInsets.fromLTRB(14, 0, 14, 90),
                itemCount: store.moments.length,
                separatorBuilder: (_, __) => const SizedBox(height: 12),
                itemBuilder: (_, i) {
                  final post = store.moments[i];
                  Uint8List? imgBytes;
                  if (post.imageB64 != null) {
                    try {
                      imgBytes = base64Decode(post.imageB64!);
                    } catch (_) {}
                  }
                  return Container(
                    padding: const EdgeInsets.all(14),
                    decoration: BoxDecoration(
                      color: pal.card,
                      borderRadius: BorderRadius.circular(22),
                      border: Border.all(color: pal.border),
                    ),
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Row(
                          children: [
                            AvatarWithFrame(
                              name: post.authorName,
                              photoB64: post.authorName == store.user.name
                                  ? store.user.photoB64
                                  : null,
                              size: 40,
                            ),
                            const SizedBox(width: 10),
                            Expanded(
                              child: Column(
                                crossAxisAlignment: CrossAxisAlignment.start,
                                children: [
                                  Text(
                                    post.authorName,
                                    style: TextStyle(
                                      color: pal.ink,
                                      fontWeight: FontWeight.w800,
                                      fontSize: 14.5,
                                    ),
                                  ),
                                  Text(
                                    post.timeLabel,
                                    style: TextStyle(
                                      color: pal.muted,
                                      fontSize: 11.5,
                                    ),
                                  ),
                                ],
                              ),
                            ),
                          ],
                        ),
                        if (post.caption.isNotEmpty) ...[
                          const SizedBox(height: 10),
                          Text(
                            post.caption,
                            style: TextStyle(
                              color: pal.ink,
                              fontSize: 14,
                              height: 1.4,
                            ),
                          ),
                        ],
                        if (imgBytes != null) ...[
                          const SizedBox(height: 10),
                          ClipRRect(
                            borderRadius: BorderRadius.circular(16),
                            child: Image.memory(
                              imgBytes,
                              width: double.infinity,
                              height: 190,
                              fit: BoxFit.cover,
                            ),
                          ),
                        ] else if (post.mediaUrl != null &&
                            post.mediaUrl!.isNotEmpty) ...[
                          const SizedBox(height: 10),
                          ClipRRect(
                            borderRadius: BorderRadius.circular(16),
                            child: Image.network(
                              post.mediaUrl!,
                              width: double.infinity,
                              height: 190,
                              fit: BoxFit.cover,
                            ),
                          ),
                        ],
                        const SizedBox(height: 12),
                        Row(
                          children: [
                            _ActionPill(
                              icon: post.likedByMe
                                  ? Icons.favorite_rounded
                                  : Icons.favorite_border_rounded,
                              label: '${post.likes}',
                              color: post.likedByMe ? OraColors.pink : pal.muted,
                              pal: pal,
                              onTap: () => store.toggleLikeMoment(post),
                            ),
                            const SizedBox(width: 10),
                            _ActionPill(
                              icon: Icons.chat_bubble_outline_rounded,
                              label: '${post.comments.length}',
                              color: pal.muted,
                              pal: pal,
                              onTap: () => _openComments(post),
                            ),
                            const SizedBox(width: 10),
                            _ActionPill(
                              icon: Icons.card_giftcard_rounded,
                              label: '${post.giftCount} · 10c',
                              color: OraColors.gold,
                              pal: pal,
                              onTap: () {
                                final err = store.giftMoment(post, 10);
                                ScaffoldMessenger.of(context).showSnackBar(
                                  SnackBar(
                                    content: Text(
                                      err ?? '🌹 ${post.authorName} ko gift bheja!',
                                    ),
                                  ),
                                );
                              },
                            ),
                          ],
                        ),
                      ],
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
}

class _ActionPill extends StatelessWidget {
  final IconData icon;
  final String label;
  final Color color;
  final OraPalette pal;
  final VoidCallback onTap;

  const _ActionPill({
    required this.icon,
    required this.label,
    required this.color,
    required this.pal,
    required this.onTap,
  });

  @override
  Widget build(BuildContext context) {
    return GestureDetector(
      onTap: onTap,
      child: Container(
        padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 7),
        decoration: BoxDecoration(
          color: pal.cardAlt,
          borderRadius: BorderRadius.circular(99),
          border: Border.all(color: pal.border),
        ),
        child: Row(
          mainAxisSize: MainAxisSize.min,
          children: [
            Icon(icon, color: color, size: 16),
            const SizedBox(width: 5),
            Text(
              label,
              style: TextStyle(
                color: pal.ink,
                fontWeight: FontWeight.w700,
                fontSize: 12.5,
              ),
            ),
          ],
        ),
      ),
    );
  }
}
