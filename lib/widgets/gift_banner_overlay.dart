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
