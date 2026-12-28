import 'dart:convert';
import 'dart:math' as math;
import 'dart:typed_data';

import 'package:flutter/material.dart';

import '../models/ora_models.dart';
import '../state/ora_store.dart';
import '../theme/ora_theme.dart';

class AvatarWithFrame extends StatelessWidget {
  final String name;
  final String? photoB64;
  final String? photoUrl;
  final String? frameId;
  final double size;
  final bool showSpeakingPulse;
  final bool showCrownTip;

  const AvatarWithFrame({
    super.key,
    required this.name,
    this.photoB64,
    this.photoUrl,
    this.frameId,
    this.size = 64,
    this.showSpeakingPulse = false,
    this.showCrownTip = false,
  });

  Uint8List? _decodePhoto() {
    if (photoB64 == null ||
        photoB64!.isEmpty ||
        photoB64!.startsWith('http://') ||
        photoB64!.startsWith('https://')) {
      return null;
    }
    try {
      final raw = photoB64!.contains(',') ? photoB64!.split(',').last : photoB64!;
      return base64Decode(raw);
    } catch (_) {
      return null;
    }
  }

  @override
  Widget build(BuildContext context) {
    final bytes = _decodePhoto();
    final netCandidate = photoUrl ??
        ((photoB64 != null &&
                (photoB64!.startsWith('http://') ||
                    photoB64!.startsWith('https://')))
            ? photoB64
            : null);
    final hasNet = bytes == null && netCandidate != null && netCandidate.isNotEmpty;
    final ImageProvider? provider = bytes != null
        ? MemoryImage(bytes)
        : (hasNet ? NetworkImage(netCandidate) : null);
    final frameItem = frameId == null
        ? null
        : OraStore.storeItems
            .cast<StoreItem?>()
            .firstWhere((x) => x?.id == frameId, orElse: () => null);

    final primary = frameItem != null
        ? Color(frameItem.primaryColorValue)
        : OraColors.purple;
    final secondary = frameItem != null
        ? Color(frameItem.secondaryColorValue)
        : OraColors.pink;

    final initial = name.trim().isNotEmpty ? name.trim()[0].toUpperCase() : 'O';

    return SizedBox(
      width: size + (frameItem != null ? 16 : 6),
      height: size + (frameItem != null ? 16 : 6),
      child: Stack(
        alignment: Alignment.center,
        clipBehavior: Clip.none,
        children: [
          if (showSpeakingPulse)
            Container(
              width: size + 12,
              height: size + 12,
              decoration: BoxDecoration(
                shape: BoxShape.circle,
                border: Border.all(
                  color: ac(OraColors.goldLight, 0.85),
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
              gradient: provider == null ? OraColors.brandGrad : null,
              color: provider != null ? const Color(0xFF2B1C4C) : null,
              border: Border.all(
                color: frameItem != null ? primary : Colors.white,
                width: frameItem != null ? 2.4 : 2.0,
              ),
              image: provider != null
                  ? DecorationImage(
                      image: provider,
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
            child: provider == null
                ? Text(
                    initial,
                    style: TextStyle(
                      color: Colors.white,
                      fontWeight: FontWeight.w900,
                      fontSize: size * 0.38,
                    ),
                  )
                : null,
          ),
          if (frameItem != null)
            IgnorePointer(
              child: CustomPaint(
                size: Size(size + 16, size + 16),
                painter: _LuxuryFramePainter(
                  primary: primary,
                  secondary: secondary,
                  showCrown: frameItem.id == 'frame_royal_gold' || showCrownTip,
                ),
              ),
            ),
        ],
      ),
    );
  }
}

class _LuxuryFramePainter extends CustomPainter {
  final Color primary;
  final Color secondary;
  final bool showCrown;

  const _LuxuryFramePainter({
    required this.primary,
    required this.secondary,
    required this.showCrown,
  });

  @override
  void paint(Canvas canvas, Size size) {
    final center = Offset(size.width / 2, size.height / 2);
    final radius = size.width / 2 - 3;

    final ringPaint = Paint()
      ..style = PaintingStyle.stroke
      ..strokeWidth = 3.0
      ..shader = SweepGradient(
        colors: [primary, secondary, OraColors.goldLight, primary],
      ).createShader(Rect.fromCircle(center: center, radius: radius));

    canvas.drawCircle(center, radius, ringPaint);

    // Subtle sparkle gems on left/right edges
    final gemPaint = Paint()..color = OraColors.goldLight;
    for (final angle in [-math.pi * 0.12, math.pi * 1.12]) {
      final p = Offset(
        center.dx + radius * math.cos(angle),
        center.dy + radius * math.sin(angle),
      );
      canvas.drawCircle(p, 2.8, gemPaint);
    }

    if (showCrown) {
      final crownTop = center.dy - radius - 7;
      final crownW = size.width * 0.34;
      final left = center.dx - crownW / 2;
      final right = center.dx + crownW / 2;
      final base = crownTop + 10;

      final crownPath = Path()
        ..moveTo(left + 2, base)
        ..lineTo(left, crownTop + 3)
        ..lineTo(left + crownW * 0.28, crownTop + 6)
        ..lineTo(center.dx, crownTop - 2)
        ..lineTo(right - crownW * 0.28, crownTop + 6)
        ..lineTo(right, crownTop + 3)
        ..lineTo(right - 2, base)
        ..close();

      final crownPaint = Paint()
        ..shader = LinearGradient(
          colors: [OraColors.goldLight, primary],
          begin: Alignment.topCenter,
          end: Alignment.bottomCenter,
        ).createShader(Rect.fromLTWH(left, crownTop - 2, crownW, 14));

      canvas.drawPath(crownPath, crownPaint);
    }
  }

  @override
  bool shouldRepaint(covariant _LuxuryFramePainter oldDelegate) =>
      oldDelegate.primary != primary ||
      oldDelegate.secondary != secondary ||
      oldDelegate.showCrown != showCrown;
}
