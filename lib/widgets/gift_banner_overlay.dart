import 'package:flutter/material.dart';

import '../models/ora_models.dart';
import '../theme/ora_theme.dart';
import 'avatar_with_frame.dart';
import 'ora_media_view.dart';

class GiftBannerOverlay extends StatelessWidget {
  final GiftBannerEvent event;

  const GiftBannerOverlay({super.key, required this.event});

  @override
  Widget build(BuildContext context) {
    final accent = Color(event.gift.accentValue);
    return TweenAnimationBuilder<double>(
      tween: Tween(begin: -30, end: 0),
      duration: const Duration(milliseconds: 360),
      curve: Curves.easeOutBack,
      builder: (_, dx, child) => Transform.translate(
        offset: Offset(dx, 0),
        child: child,
      ),
      child: Container(
        margin: const EdgeInsets.symmetric(horizontal: 12),
        padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 6),
        decoration: BoxDecoration(
          gradient: LinearGradient(
            colors: [
              ac(OraColors.deepPurple, 0.94),
              ac(accent, 0.88),
              ac(OraColors.gold, 0.92),
            ],
          ),
          borderRadius: BorderRadius.circular(99),
          border: Border.all(color: OraColors.goldLight, width: 1.5),
          boxShadow: [
            BoxShadow(
              color: ac(OraColors.gold, 0.45),
              blurRadius: 16,
              offset: const Offset(0, 4),
            ),
          ],
        ),
        child: Row(
          mainAxisSize: MainAxisSize.min,
          children: [
            AvatarWithFrame(
              name: event.fromName,
              photoB64: event.senderPhotoB64,
              photoUrl: event.senderPhotoUrl,
              size: 32,
            ),
            const SizedBox(width: 8),
            Flexible(
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                mainAxisSize: MainAxisSize.min,
                children: [
                  Text(
                    event.fromName,
                    maxLines: 1,
                    overflow: TextOverflow.ellipsis,
                    style: const TextStyle(
                      color: OraColors.goldLight,
                      fontWeight: FontWeight.w900,
                      fontSize: 12.5,
                    ),
                  ),
                  Text(
                    '${event.toName} ko ${event.gift.name} bheja · ${event.gift.price} coins',
                    maxLines: 1,
                    overflow: TextOverflow.ellipsis,
                    style: const TextStyle(
                      color: Colors.white,
                      fontWeight: FontWeight.w600,
                      fontSize: 11,
                    ),
                  ),
                ],
              ),
            ),
            const SizedBox(width: 10),
            if (event.gift.mediaUrl != null && event.gift.mediaUrl!.isNotEmpty)
              OraMediaView(
                url: event.gift.mediaUrl!,
                mediaType: event.gift.mediaType,
                width: 34,
                height: 34,
              )
            else
              Text(event.gift.emoji, style: const TextStyle(fontSize: 26)),
          ],
        ),
      ),
    );
  }
}

/// Full-room Gift Effect Overlay shown across the voice room whenever a gift
/// is sent by any user (renders R2 SVGA / MP4 / WebM / Lottie / PNG or animated emoji burst).
class GiftEffectOverlay extends StatelessWidget {
  final GiftBannerEvent event;

  const GiftEffectOverlay({super.key, required this.event});

  @override
  Widget build(BuildContext context) {
    final accent = Color(event.gift.accentValue);
    final hasMedia =
        event.gift.mediaUrl != null && event.gift.mediaUrl!.trim().isNotEmpty;
    final sz = MediaQuery.of(context).size;

    return IgnorePointer(
      child: TweenAnimationBuilder<double>(
        key: ValueKey('gf_fx_${event.id}_${event.gift.id}'),
        tween: Tween(begin: 0.72, end: 1.0),
        duration: const Duration(milliseconds: 420),
        curve: Curves.easeOutBack,
        builder: (_, scale, child) => Transform.scale(
          scale: scale,
          child: child,
        ),
        child: Container(
          color: ac(Colors.black, 0.16),
          alignment: Alignment.center,
          child: hasMedia
              ? Stack(
                  alignment: Alignment.center,
                  children: [
                    Container(
                      width: sz.width * 0.72,
                      height: sz.width * 0.72,
                      decoration: BoxDecoration(
                        shape: BoxShape.circle,
                        gradient: RadialGradient(
                          colors: [
                            ac(accent, 0.28),
                            ac(OraColors.gold, 0.1),
                            Colors.transparent,
                          ],
                        ),
                      ),
                    ),
                    OraMediaView(
                      url: event.gift.mediaUrl!,
                      mediaType: event.gift.mediaType,
                      width: sz.width * 0.9,
                      height: sz.height * 0.58,
                      fit: BoxFit.contain,
                      muted: false,
                    ),
                  ],
                )
              : Container(
                  padding: const EdgeInsets.symmetric(
                    horizontal: 28,
                    vertical: 22,
                  ),
                  decoration: BoxDecoration(
                    shape: BoxShape.circle,
                    gradient: RadialGradient(
                      colors: [
                        ac(accent, 0.42),
                        ac(OraColors.gold, 0.18),
                        Colors.transparent,
                      ],
                    ),
                  ),
                  child: Column(
                    mainAxisSize: MainAxisSize.min,
                    children: [
                      Text(
                        event.gift.emoji,
                        style: const TextStyle(fontSize: 78),
                      ),
                      const SizedBox(height: 8),
                      Container(
                        padding: const EdgeInsets.symmetric(
                          horizontal: 14,
                          vertical: 5,
                        ),
                        decoration: BoxDecoration(
                          gradient: OraColors.brandGrad,
                          borderRadius: BorderRadius.circular(99),
                          border: Border.all(
                            color: OraColors.goldLight,
                            width: 1.2,
                          ),
                        ),
                        child: Text(
                          '${event.gift.name} ✨',
                          style: const TextStyle(
                            color: Colors.white,
                            fontWeight: FontWeight.w900,
                            fontSize: 13.5,
                          ),
                        ),
                      ),
                    ],
                  ),
                ),
        ),
      ),
    );
  }
}
