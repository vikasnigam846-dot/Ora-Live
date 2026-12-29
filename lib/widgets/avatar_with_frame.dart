import 'dart:convert';
import 'dart:math' as math;
import 'dart:typed_data';

import 'package:flutter/material.dart';

import '../state/ora_store.dart';
import '../theme/ora_theme.dart';
import 'ora_media_view.dart';

class AvatarWithFrame extends StatefulWidget {
  final String name;
  final String? photoB64;
  final String? photoUrl;
  final String? frameId;
  final String? frameUrl;
  final String? frameMediaType;
  final double size;
  final bool showSpeakingPulse;
  final bool showCrownTip;

  const AvatarWithFrame({
    super.key,
    required this.name,
    this.photoB64,
    this.photoUrl,
    this.frameId,
    this.frameUrl,
    this.frameMediaType,
    this.size = 64,
    this.showSpeakingPulse = false,
    this.showCrownTip = false,
  });

  @override
  State<AvatarWithFrame> createState() => _AvatarWithFrameState();
}

class _AvatarWithFrameState extends State<AvatarWithFrame> {
  Uint8List? _cachedBytes;
  ImageProvider? _cachedProvider;

  @override
  void initState() {
    super.initState();
    _syncProvider();
  }

  @override
  void didUpdateWidget(covariant AvatarWithFrame oldWidget) {
    super.didUpdateWidget(oldWidget);
    if (oldWidget.photoB64 != widget.photoB64 ||
        oldWidget.photoUrl != widget.photoUrl) {
      _syncProvider();
    }
  }

  void _syncProvider() {
    _cachedBytes = null;
    _cachedProvider = null;

    final b64 = widget.photoB64;
    if (b64 != null &&
        b64.isNotEmpty &&
        !b64.startsWith('http://') &&
        !b64.startsWith('https://')) {
      try {
        final raw = b64.contains(',') ? b64.split(',').last : b64;
        _cachedBytes = base64Decode(raw);
        _cachedProvider = MemoryImage(_cachedBytes!);
        return;
      } catch (_) {}
    }

    final url = widget.photoUrl ??
        ((b64 != null && (b64.startsWith('http://') || b64.startsWith('https://')))
            ? b64
            : null);
    if (url != null && url.isNotEmpty) {
      _cachedProvider = NetworkImage(url);
    }
  }

  @override
  Widget build(BuildContext context) {
    final frameItem = OraStore.findCatalogItem(widget.frameId);
    final resolvedFrameUrl = widget.frameUrl ?? frameItem?.url;
    final resolvedFrameType =
        widget.frameMediaType ?? frameItem?.mediaType;
    final hasAnyFrame =
        (resolvedFrameUrl != null && resolvedFrameUrl.isNotEmpty) ||
            frameItem != null;

    final primary = frameItem != null
        ? Color(frameItem.primaryColorValue)
        : OraColors.purple;
    final secondary = frameItem != null
        ? Color(frameItem.secondaryColorValue)
        : OraColors.pink;

    final initial = widget.name.trim().isNotEmpty
        ? widget.name.trim()[0].toUpperCase()
        : 'O';
    final size = widget.size;
    final framePad = math.max(28.0, size * 0.44);
    final frameSize = size + framePad;
    final fallbackFrameSize = size + math.max(22.0, size * 0.32);

    return SizedBox(
      width: size + (hasAnyFrame ? framePad : 6),
      height: size + (hasAnyFrame ? framePad : 6),
      child: Stack(
        alignment: Alignment.center,
        clipBehavior: Clip.none,
        children: [
          if (widget.showSpeakingPulse)
            Container(
              width: size + 12,
              height: size + 12,
              decoration: BoxDecoration(
                shape: BoxShape.circle,
                border: Border.all(
                  color: ac(OraColors.goldLight, 0.9),
                  width: 2.2,
                ),
                boxShadow: [
                  BoxShadow(
                    color: ac(OraColors.gold, 0.45),
                    blurRadius: 12,
                    spreadRadius: 1,
                  ),
                ],
              ),
            ),
          Container(
            width: size,
            height: size,
            decoration: BoxDecoration(
              shape: BoxShape.circle,
              gradient: _cachedProvider == null ? OraColors.brandGrad : null,
              color: _cachedProvider != null ? const Color(0xFF2B1C4C) : null,
              border: Border.all(
                color: hasAnyFrame ? primary : Colors.white,
                width: hasAnyFrame ? 2.2 : 2.0,
              ),
              image: _cachedProvider != null
                  ? DecorationImage(
                      image: _cachedProvider!,
                      fit: BoxFit.cover,
                    )
                  : null,
              boxShadow: [
                BoxShadow(
                  color: ac(primary, 0.28),
                  blurRadius: 10,
                  offset: const Offset(0, 4),
                ),
              ],
            ),
            alignment: Alignment.center,
            child: _cachedProvider == null
                ? Text(
                    initial,
                    style: TextStyle(
                      color: Colors.white,
                      fontWeight: FontWeight.w900,
                      fontSize: size * 0.4,
                    ),
                  )
                : null,
          ),
          // Cloudflare R2 Frame (PNG/WebP/MP4/WebM/SVGA/Lottie) overlaid cleanly
          if (resolvedFrameUrl != null && resolvedFrameUrl.isNotEmpty)
            IgnorePointer(
              child: OraMediaView(
                url: resolvedFrameUrl,
                mediaType: resolvedFrameType,
                width: frameSize,
                height: frameSize,
                fit: BoxFit.contain,
              ),
            )
          else if (frameItem != null)
            IgnorePointer(
              child: SizedBox(
                width: fallbackFrameSize,
                height: fallbackFrameSize,
                child: CustomPaint(
                  painter: _RoyalFramePainter(
                    primary: primary,
                    secondary: secondary,
                    isGold: frameItem.id.contains('gold') ||
                        frameItem.id.contains('imperial'),
                  ),
                ),
              ),
            ),
          if (widget.showCrownTip && !hasAnyFrame)
            Positioned(
              top: -6,
              child: Icon(
                Icons.workspace_premium_rounded,
                color: OraColors.goldLight,
                size: size * 0.3,
              ),
            ),
        ],
      ),
    );
  }
}

class _RoyalFramePainter extends CustomPainter {
  final Color primary;
  final Color secondary;
  final bool isGold;

  _RoyalFramePainter({
    required this.primary,
    required this.secondary,
    required this.isGold,
  });

  @override
  void paint(Canvas canvas, Size size) {
    final center = Offset(size.width / 2, size.height / 2);
    final r = size.width / 2 - 2.5;
    final rect = Rect.fromCircle(center: center, radius: r);

    final ringPaint = Paint()
      ..style = PaintingStyle.stroke
      ..strokeWidth = 3.2
      ..shader = SweepGradient(
        colors: [primary, secondary, OraColors.goldLight, primary],
      ).createShader(rect);
    canvas.drawCircle(center, r, ringPaint);

    final gemPaint = Paint()
      ..color = isGold ? OraColors.goldLight : secondary
      ..style = PaintingStyle.fill;
    for (int i = 0; i < 6; i++) {
      final a = (i * math.pi) / 3 - math.pi / 2;
      final pt = Offset(
        center.dx + (r + 1) * math.cos(a),
        center.dy + (r + 1) * math.sin(a),
      );
      canvas.drawCircle(pt, i == 0 ? 3.4 : 2.1, gemPaint);
    }
  }

  @override
  bool shouldRepaint(covariant _RoyalFramePainter old) =>
      old.primary != primary || old.secondary != secondary;
}
