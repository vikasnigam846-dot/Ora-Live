import 'dart:async';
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
  final Widget? placeholder;

  const OraMediaView({
    super.key,
    required this.url,
    this.mediaType,
    this.fit = BoxFit.contain,
    this.width,
    this.height,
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
        inner = _OraVideoLayer(url: cleanUrl, fit: fit);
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

  const _OraVideoLayer({required this.url, required this.fit});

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
    }
  }

  Future<void> _init(String url) async {
    final old = _ctrl;
    _ctrl = null;
    if (mounted) setState(() => _ready = false);
    await old?.dispose();
    try {
      final c = VideoPlayerController.networkUrl(
        Uri.parse(url),
        videoPlayerOptions: VideoPlayerOptions(mixWithOthers: true),
      );
      _ctrl = c;
      await c.initialize();
      await c.setLooping(true);
      await c.setVolume(0.0);
      await c.play();
      if (mounted && _ctrl == c) {
        setState(() => _ready = true);
      }
    } catch (_) {}
  }

  @override
  void dispose() {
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

/// 9-Slice Chat Bubble container that computes exact pixel centerSlice
/// from uploaded bubble texture dimensions so corners never stretch.
class NineSliceBubbleContainer extends StatefulWidget {
  final String? imageUrl;
  final NineSliceConfig? nineSlice;
  final bool isGift;
  final bool isSystem;
  final Widget child;

  const NineSliceBubbleContainer({
    super.key,
    this.imageUrl,
    this.nineSlice,
    this.isGift = false,
    this.isSystem = false,
    required this.child,
  });

  @override
  State<NineSliceBubbleContainer> createState() =>
      _NineSliceBubbleContainerState();
}

class _NineSliceBubbleContainerState extends State<NineSliceBubbleContainer> {
  ui.Size? _imgSize;
  ImageStream? _stream;
  ImageStreamListener? _listener;

  @override
  void initState() {
    super.initState();
    _resolveSize();
  }

  @override
  void didUpdateWidget(covariant NineSliceBubbleContainer oldWidget) {
    super.didUpdateWidget(oldWidget);
    if (oldWidget.imageUrl != widget.imageUrl) {
      _imgSize = null;
      _resolveSize();
    }
  }

  void _resolveSize() {
    _detach();
    final url = widget.imageUrl;
    if (url == null || url.isEmpty) return;
    final kind = inferMediaTypeFromUrl(url);
    if (kind != 'image') return;
    final provider = NetworkImage(url);
    final stream = provider.resolve(ImageConfiguration.empty);
    final listener = ImageStreamListener(
      (info, _) {
        if (!mounted) return;
        setState(() {
          _imgSize = ui.Size(
            info.image.width.toDouble(),
            info.image.height.toDouble(),
          );
        });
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
    final url = widget.imageUrl;
    final sz = _imgSize;
    final ns = widget.nineSlice ?? const NineSliceConfig();

    if (url != null && url.isNotEmpty && sz != null && sz.width > 6 && sz.height > 6) {
      final l = (sz.width * ns.left).clamp(1.0, sz.width * 0.45);
      final t = (sz.height * ns.top).clamp(1.0, sz.height * 0.45);
      final r = (sz.width * (1.0 - ns.right)).clamp(l + 1.0, sz.width - 1.0);
      final b = (sz.height * (1.0 - ns.bottom)).clamp(t + 1.0, sz.height - 1.0);
      return Container(
        margin: const EdgeInsets.only(bottom: 6),
        padding: const EdgeInsets.symmetric(horizontal: 14, vertical: 9),
        decoration: BoxDecoration(
          image: DecorationImage(
            image: NetworkImage(url),
            centerSlice: Rect.fromLTRB(l, t, r, b),
            fit: BoxFit.fill,
          ),
        ),
        child: widget.child,
      );
    }

    return Container(
      margin: const EdgeInsets.only(bottom: 6),
      padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 7),
      decoration: BoxDecoration(
        gradient: widget.isGift ? OraColors.brandGrad : null,
        color: widget.isGift
            ? null
            : (widget.isSystem ? ac(Colors.black, 0.35) : ac(Colors.white, 0.1)),
        borderRadius: BorderRadius.circular(16),
        border: Border.all(
          color: widget.isGift ? OraColors.goldLight : ac(Colors.white, 0.14),
        ),
      ),
      child: widget.child,
    );
  }
}
