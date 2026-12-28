import 'dart:convert';
import 'dart:typed_data';

import 'package:flutter/material.dart';

import '../models/ora_models.dart';
import '../theme/ora_theme.dart';

class FloatingMiniRoom extends StatefulWidget {
  final VoiceRoom room;
  final VoidCallback onRestore;
  final VoidCallback onClose;

  const FloatingMiniRoom({
    super.key,
    required this.room,
    required this.onRestore,
    required this.onClose,
  });

  @override
  State<FloatingMiniRoom> createState() => _FloatingMiniRoomState();
}

class _FloatingMiniRoomState extends State<FloatingMiniRoom>
    with SingleTickerProviderStateMixin {
  Offset? _pos;
  late final AnimationController _anim;

  @override
  void initState() {
    super.initState();
    _anim = AnimationController(
      vsync: this,
      duration: const Duration(milliseconds: 900),
    )..repeat(reverse: true);
  }

  @override
  void dispose() {
    _anim.dispose();
    super.dispose();
  }

  Uint8List? _cover() {
    final c = widget.room.coverB64;
    if (c == null || c.isEmpty) return null;
    try {
      return base64Decode(c.contains(',') ? c.split(',').last : c);
    } catch (_) {
      return null;
    }
  }

  @override
  Widget build(BuildContext context) {
    final sz = MediaQuery.of(context).size;
    final defaultPos = Offset(sz.width - 84, sz.height - 178);
    final pos = _pos ?? defaultPos;
    final imgBytes = _cover();

    return Positioned(
      left: pos.dx.clamp(8.0, sz.width - 78),
      top: pos.dy.clamp(60.0, sz.height - 150),
      child: GestureDetector(
        onPanUpdate: (d) {
          setState(() {
            _pos = Offset(
              (pos.dx + d.delta.dx).clamp(8.0, sz.width - 78),
              (pos.dy + d.delta.dy).clamp(60.0, sz.height - 150),
            );
          });
        },
        onTap: widget.onRestore,
        child: SizedBox(
          width: 72,
          height: 82,
          child: Stack(
            clipBehavior: Clip.none,
            alignment: Alignment.center,
            children: [
              Container(
                width: 64,
                height: 64,
                decoration: BoxDecoration(
                  shape: BoxShape.circle,
                  gradient: imgBytes == null ? OraColors.brandGrad : null,
                  image: imgBytes != null
                      ? DecorationImage(
                          image: MemoryImage(imgBytes),
                          fit: BoxFit.cover,
                        )
                      : null,
                  border: Border.all(color: OraColors.goldLight, width: 2.4),
                  boxShadow: [
                    BoxShadow(
                      color: ac(OraColors.purple, 0.55),
                      blurRadius: 16,
                      spreadRadius: 1,
                    ),
                  ],
                ),
                alignment: Alignment.center,
                child: imgBytes == null
                    ? Text(
                        widget.room.title[0].toUpperCase(),
                        style: const TextStyle(
                          color: Colors.white,
                          fontSize: 24,
                          fontWeight: FontWeight.w900,
                        ),
                      )
                    : null,
              ),
              Positioned(
                top: 0,
                child: Container(
                  padding: const EdgeInsets.symmetric(horizontal: 7, vertical: 2),
                  decoration: BoxDecoration(
                    color: OraColors.rose,
                    borderRadius: BorderRadius.circular(99),
                  ),
                  child: const Text(
                    'LIVE',
                    style: TextStyle(
                      color: Colors.white,
                      fontSize: 8.5,
                      fontWeight: FontWeight.w900,
                    ),
                  ),
                ),
              ),
              Positioned(
                right: 0,
                top: 2,
                child: GestureDetector(
                  onTap: widget.onClose,
                  child: Container(
                    width: 22,
                    height: 22,
                    decoration: BoxDecoration(
                      shape: BoxShape.circle,
                      color: Colors.black87,
                      border: Border.all(color: Colors.white54),
                    ),
                    child: const Icon(
                      Icons.close_rounded,
                      color: Colors.white,
                      size: 13,
                    ),
                  ),
                ),
              ),
              Positioned(
                bottom: 0,
                child: AnimatedBuilder(
                  animation: _anim,
                  builder: (_, __) {
                    return Row(
                      mainAxisSize: MainAxisSize.min,
                      children: List.generate(4, (i) {
                        final phase = (_anim.value + i * 0.25) % 1.0;
                        final h = 5.0 + 7.0 * (1 - (phase - 0.5).abs() * 2);
                        return Container(
                          width: 3,
                          height: h,
                          margin: const EdgeInsets.symmetric(horizontal: 1.5),
                          decoration: BoxDecoration(
                            color: OraColors.goldLight,
                            borderRadius: BorderRadius.circular(99),
                          ),
                        );
                      }),
                    );
                  },
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }
}
