import 'dart:async';
import 'dart:math' as math;
import 'dart:ui' as ui;

import 'package:flutter/material.dart';
import 'package:flutter_svga/flutter_svga.dart';
import 'package:lottie/lottie.dart';
import 'package:video_player/video_player.dart';

import '../models/ora_models.dart';
import '../theme/ora_theme.dart';

String inferMediaTypeFromUrl(String? url, [String fallback = 'image']) {
  if (url == null || url.isEmpty) return fallback;
  final clean = url.split('?').first.toLowerCase();
  if (clean.endsWith('.mp4')) return 'mp4';
  if (clean.endsWith('.webm')) return 'webm';
  if (clean.endsWith('.svga')) return 'svga';
  if (clean.endsWith('.json')) return 'lottie';
  return 'image';
}

/// Renders Cloudflare R2 assets seamlessly across PNG/JPG/WebP/GIF, MP4, WebM,
/// SVGA, and Lottie JSON inside a RepaintBoundary to prevent background flash.
class OraMediaView extends StatelessWidget {
  final String url;
  final String? mediaType;
  final BoxFit fit;
  final double? width;
  final double? height;
  final bool muted;
  final Widget? placeholder;

  const OraMediaView({
    super.key,
    required this.url,
    this.mediaType,
    this.fit = BoxFit.contain,
    this.width,
    this.height,
    this.muted = true,
    this.placeholder,
  });

  @override
  Widget build(BuildContext context) {
    final cleanUrl = url.trim();
    if (cleanUrl.isEmpty ||
        (!cleanUrl.startsWith('http://') && !cleanUrl.startsWith('https://'))) {
      return placeholder ?? const SizedBox.shrink();
    }
    final kind = mediaType ?? inferMediaTypeFromUrl(cleanUrl);
    Widget inner;
    switch (kind) {
      case 'mp4':
      case 'webm':
        inner = _OraVideoLayer(url: cleanUrl, fit: fit, muted: muted);
        break;
      case 'svga':
        inner = SVGAEasyPlayer(resUrl: cleanUrl, fit: fit);
        break;
      case 'lottie':
        inner = Lottie.network(
          cleanUrl,
          fit: fit,
          repeat: true,
          errorBuilder: (_, __, ___) =>
              placeholder ?? const SizedBox.shrink(),
        );
        break;
      default:
        inner = Image.network(
          cleanUrl,
          fit: fit,
          gaplessPlayback: true,
          errorBuilder: (_, __, ___) =>
              placeholder ?? const SizedBox.shrink(),
        );
    }

    return RepaintBoundary(
      child: SizedBox(
        width: width,
        height: height,
        child: inner,
      ),
    );
  }
}

class _OraVideoLayer extends StatefulWidget {
  final String url;
  final BoxFit fit;
  final bool muted;

  const _OraVideoLayer({
    required this.url,
    required this.fit,
    this.muted = true,
  });

  @override
  State<_OraVideoLayer> createState() => _OraVideoLayerState();
}

class _OraVideoLayerState extends State<_OraVideoLayer> {
  VideoPlayerController? _ctrl;
  bool _ready = false;

  @override
  void initState() {
    super.initState();
    _init(widget.url);
  }

  @override
  void didUpdateWidget(covariant _OraVideoLayer oldWidget) {
    super.didUpdateWidget(oldWidget);
    if (oldWidget.url != widget.url) {
      _init(widget.url);
    } else if (oldWidget.muted != widget.muted && _ctrl != null) {
      unawaited(_ctrl!.setVolume(widget.muted ? 0.0 : 1.0));
    }
  }

  void _enforceMute() {
    final c = _ctrl;
    if (c != null && widget.muted && c.value.volume != 0.0) {
      unawaited(c.setVolume(0.0));
    }
  }

  Future<void> _init(String url) async {
    final old = _ctrl;
    old?.removeListener(_enforceMute);
    _ctrl = null;
    if (mounted) setState(() => _ready = false);
    await old?.dispose();
    try {
      final c = VideoPlayerController.networkUrl(
        Uri.parse(url),
        videoPlayerOptions: VideoPlayerOptions(
          mixWithOthers: true,
          allowBackgroundPlayback: false,
        ),
      );
      _ctrl = c;
      await c.initialize();
      await c.setLooping(true);
      await c.setVolume(widget.muted ? 0.0 : 1.0);
      c.addListener(_enforceMute);
      await c.play();
      await c.setVolume(widget.muted ? 0.0 : 1.0);
      if (mounted && _ctrl == c) {
        setState(() => _ready = true);
      }
    } catch (_) {}
  }

  @override
  void dispose() {
    _ctrl?.removeListener(_enforceMute);
    _ctrl?.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final c = _ctrl;
    if (!_ready || c == null || !c.value.isInitialized) {
      return const SizedBox.shrink();
    }
    return FittedBox(
      fit: widget.fit,
      clipBehavior: Clip.hardEdge,
      child: SizedBox(
        width: c.value.size.width > 0 ? c.value.size.width : 100,
        height: c.value.size.height > 0 ? c.value.size.height : 100,
        child: VideoPlayer(c),
      ),
    );
  }
}

class _OraBubbleImageCache {
  static final Map<String, ui.Image> _images = {};
}

/// Auto 9-Slice Chat Bubble container ported from AuraLive `drawAutoNineSlice`:
/// Works with ANY single PNG/WebP uploaded to R2 `chat-bubbles/`, automatically
/// scaling corners & borders proportionally so they never clip or distort,
/// supports [mirrorHorizontal] for outgoing DM bubbles using the SAME single PNG,
/// and also supports `.svga`, `.mp4`, `.webm`, and `.json` Lottie chat bubbles.
class NineSliceBubbleContainer extends StatefulWidget {
  final String? imageUrl;
  final NineSliceConfig? nineSlice;
  final bool mirrorHorizontal;
  final bool isGift;
  final bool isSystem;
  final bool isMineFallback;
  final EdgeInsetsGeometry? padding;
  final Widget child;

  const NineSliceBubbleContainer({
    super.key,
    this.imageUrl,
    this.nineSlice,
    this.mirrorHorizontal = false,
    this.isGift = false,
    this.isSystem = false,
    this.isMineFallback = false,
    this.padding,
    required this.child,
  });

  @override
  State<NineSliceBubbleContainer> createState() =>
      _NineSliceBubbleContainerState();
}

class _NineSliceBubbleContainerState extends State<NineSliceBubbleContainer> {
  ui.Image? _decodedImage;
  ImageStream? _stream;
  ImageStreamListener? _listener;

  @override
  void initState() {
    super.initState();
    _loadImage();
  }

  @override
  void didUpdateWidget(covariant NineSliceBubbleContainer oldWidget) {
    super.didUpdateWidget(oldWidget);
    if (oldWidget.imageUrl != widget.imageUrl) {
      _loadImage();
    }
  }

  void _loadImage() {
    _detach();
    final url = widget.imageUrl?.trim();
    if (url == null || url.isEmpty) {
      _decodedImage = null;
      return;
    }
    if (inferMediaTypeFromUrl(url) != 'image') {
      _decodedImage = null;
      return;
    }
    final cached = _OraBubbleImageCache._images[url];
    if (cached != null) {
      _decodedImage = cached;
      return;
    }

    final provider = NetworkImage(url);
    final stream = provider.resolve(ImageConfiguration.empty);
    final listener = ImageStreamListener(
      (info, _) {
        final cloned = info.image.clone();
        if (_OraBubbleImageCache._images.length > 48) {
          _OraBubbleImageCache._images.clear();
        }
        _OraBubbleImageCache._images[url] = cloned;
        if (mounted) {
          setState(() => _decodedImage = cloned);
        }
      },
      onError: (_, __) {},
    );
    stream.addListener(listener);
    _stream = stream;
    _listener = listener;
  }

  void _detach() {
    if (_stream != null && _listener != null) {
      _stream!.removeListener(_listener!);
    }
    _stream = null;
    _listener = null;
  }

  @override
  void dispose() {
    _detach();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final url = widget.imageUrl?.trim() ?? '';
    final hasUrl = url.isNotEmpty;
    final kind = hasUrl ? inferMediaTypeFromUrl(url) : 'none';
    final img = _decodedImage;
    final pad = widget.padding ??
        EdgeInsets.symmetric(
          horizontal: (hasUrl && img != null) ? 16 : 14,
          vertical: (hasUrl && img != null) ? 10 : 8,
        );

    if (hasUrl && kind != 'image') {
      return Container(
        margin: const EdgeInsets.only(bottom: 6),
        child: Stack(
          alignment: Alignment.centerLeft,
          children: [
            Positioned.fill(
              child: Transform(
                alignment: Alignment.center,
                transform: widget.mirrorHorizontal
                    ? (Matrix4.identity()..scaleByDouble(-1.0, 1.0, 1.0, 1.0))
                    : Matrix4.identity(),
                child: ClipRRect(
                  borderRadius: BorderRadius.circular(14),
                  child: OraMediaView(
                    url: url,
                    mediaType: kind,
                    fit: BoxFit.fill,
                  ),
                ),
              ),
            ),
            Padding(padding: pad, child: widget.child),
          ],
        ),
      );
    }

    if (hasUrl && img != null) {
      return Container(
        margin: const EdgeInsets.only(bottom: 6),
        child: CustomPaint(
          painter: _AutoNineSlicePainter(
            image: img,
            nineSlice: widget.nineSlice ?? const NineSliceConfig(),
            mirrorHorizontal: widget.mirrorHorizontal,
          ),
          child: Padding(padding: pad, child: widget.child),
        ),
      );
    }

    return Container(
      margin: const EdgeInsets.only(bottom: 6),
      padding: widget.padding ??
          const EdgeInsets.symmetric(horizontal: 12, vertical: 7),
      decoration: BoxDecoration(
        gradient: (widget.isGift || widget.isMineFallback)
            ? OraColors.brandGrad
            : null,
        color: (widget.isGift || widget.isMineFallback)
            ? null
            : (widget.isSystem ? ac(Colors.black, 0.35) : ac(Colors.white, 0.1)),
        borderRadius: BorderRadius.circular(16),
        border: Border.all(
          color: widget.isGift
              ? OraColors.goldLight
              : (widget.isMineFallback ? Colors.transparent : ac(Colors.white, 0.14)),
        ),
      ),
      child: widget.child,
    );
  }
}

class _AutoNineSlicePainter extends CustomPainter {
  final ui.Image image;
  final NineSliceConfig nineSlice;
  final bool mirrorHorizontal;

  _AutoNineSlicePainter({
    required this.image,
    required this.nineSlice,
    required this.mirrorHorizontal,
  });

  @override
  void paint(Canvas canvas, Size size) {
    final srcW = image.width.toDouble();
    final srcH = image.height.toDouble();
    final destW = size.width;
    final destH = size.height;
    if (srcW < 4 || srcH < 4 || destW <= 1 || destH <= 1) return;

    final double capSrcL =
        (srcW * nineSlice.left).clamp(1.0, srcW / 2 - 1).toDouble();
    final double capSrcR =
        (srcW * nineSlice.right).clamp(1.0, srcW - capSrcL - 1).toDouble();
    final double capSrcMidW = math.max(1.0, srcW - capSrcL - capSrcR);

    final double capSrcT =
        (srcH * nineSlice.top).clamp(1.0, srcH / 2 - 1).toDouble();
    final double capSrcB =
        (srcH * nineSlice.bottom).clamp(1.0, srcH - capSrcT - 1).toDouble();
    final double capSrcMidH = math.max(1.0, srcH - capSrcT - capSrcB);

    const singleLineRefPx = 46.0;
    final double preferredScale =
        (singleLineRefPx / srcH).clamp(0.45, 1.35).toDouble();
    final double maxScaleW = destW / (capSrcL + capSrcR + 2.0);
    final double maxScaleH = destH / (capSrcT + capSrcB + 2.0);
    final double capScale = math
        .min(preferredScale, math.min(maxScaleW, maxScaleH))
        .clamp(0.12, 2.0)
        .toDouble();

    final double dstL = (capSrcL * capScale)
        .clamp(1.0, math.max(1.0, destW / 2 - 1))
        .toDouble();
    final double dstR = (capSrcR * capScale)
        .clamp(1.0, math.max(1.0, destW - dstL - 1))
        .toDouble();
    final double dstMidW = math.max(0.0, destW - dstL - dstR);

    final double dstT = (capSrcT * capScale)
        .clamp(1.0, math.max(1.0, destH / 2 - 1))
        .toDouble();
    final double dstB = (capSrcB * capScale)
        .clamp(1.0, math.max(1.0, destH - dstT - 1))
        .toDouble();
    final double dstMidH = math.max(0.0, destH - dstT - dstB);

    final paint = Paint()..filterQuality = FilterQuality.high;

    void patch(
      double sx,
      double sy,
      double sw,
      double sh,
      double dx,
      double dy,
      double dw,
      double dh,
    ) {
      if (sw <= 0 || sh <= 0 || dw <= 0 || dh <= 0) return;
      canvas.drawImageRect(
        image,
        Rect.fromLTWH(sx, sy, sw, sh),
        Rect.fromLTWH(dx, dy, dw, dh),
        paint,
      );
    }

    canvas.save();
    if (mirrorHorizontal) {
      canvas.translate(destW / 2, destH / 2);
      canvas.scale(-1.0, 1.0);
      canvas.translate(-destW / 2, -destH / 2);
    }

    final sx1 = capSrcL;
    final sx2 = capSrcL + capSrcMidW;
    final sy1 = capSrcT;
    final sy2 = capSrcT + capSrcMidH;

    final dx1 = dstL;
    final dx2 = dstL + dstMidW;
    final dy1 = dstT;
    final dy2 = dstT + dstMidH;

    // Top row
    patch(0, 0, capSrcL, capSrcT, 0, 0, dstL, dstT);
    patch(sx1, 0, capSrcMidW, capSrcT, dx1, 0, dstMidW, dstT);
    patch(sx2, 0, capSrcR, capSrcT, dx2, 0, dstR, dstT);

    // Middle row
    patch(0, sy1, capSrcL, capSrcMidH, 0, dy1, dstL, dstMidH);
    patch(sx1, sy1, capSrcMidW, capSrcMidH, dx1, dy1, dstMidW, dstMidH);
    patch(sx2, sy1, capSrcR, capSrcMidH, dx2, dy1, dstR, dstMidH);

    // Bottom row
    patch(0, sy2, capSrcL, capSrcB, 0, dy2, dstL, dstB);
    patch(sx1, sy2, capSrcMidW, capSrcB, dx1, dy2, dstMidW, dstB);
    patch(sx2, sy2, capSrcR, capSrcB, dx2, dy2, dstR, dstB);

    canvas.restore();
  }

  @override
  bool shouldRepaint(covariant _AutoNineSlicePainter old) =>
      old.image != image ||
      old.mirrorHorizontal != mirrorHorizontal ||
      old.nineSlice.left != nineSlice.left ||
      old.nineSlice.top != nineSlice.top ||
      old.nineSlice.right != nineSlice.right ||
      old.nineSlice.bottom != nineSlice.bottom;
}
