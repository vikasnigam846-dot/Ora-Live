import 'package:flutter/material.dart';

import '../models/ora_models.dart';
import '../theme/ora_theme.dart';
import 'avatar_with_frame.dart';

class RoomSeatTile extends StatelessWidget {
  final RoomSeat seat;
  final bool isHostSeat;
  final bool isMe;
  final VoidCallback onTap;

  const RoomSeatTile({
    super.key,
    required this.seat,
    required this.isHostSeat,
    required this.isMe,
    required this.onTap,
  });

  @override
  Widget build(BuildContext context) {
    final occupied = seat.isOccupied;
    final avatarSize = isHostSeat ? 66.0 : 52.0;

    return GestureDetector(
      onTap: onTap,
      behavior: HitTestBehavior.opaque,
      child: Column(
        mainAxisSize: MainAxisSize.min,
        children: [
          Stack(
            clipBehavior: Clip.none,
            alignment: Alignment.center,
            children: [
              if (occupied)
                AvatarWithFrame(
                  name: seat.occupantName ?? 'User',
                  photoB64: seat.occupantPhotoB64,
                  photoUrl: seat.occupantPhotoUrl,
                  frameId: seat.frameId,
                  frameUrl: seat.frameUrl,
                  frameMediaType: seat.frameMediaType,
                  size: avatarSize,
                  showSpeakingPulse: seat.isSpeaking && !seat.isMuted,
                  showCrownTip: isHostSeat,
                )
              else
                Container(
                  width: avatarSize,
                  height: avatarSize,
                  decoration: BoxDecoration(
                    shape: BoxShape.circle,
                    color: seat.isLocked
                        ? ac(Colors.black, 0.45)
                        : ac(Colors.white, 0.08),
                    border: Border.all(
                      color: isHostSeat
                          ? ac(OraColors.gold, 0.6)
                          : ac(Colors.white, 0.2),
                      width: 1.5,
                    ),
                  ),
                  child: Icon(
                    seat.isLocked
                        ? Icons.lock_rounded
                        : (isHostSeat
                            ? Icons.workspace_premium_rounded
                            : Icons.weekend_rounded),
                    color: seat.isLocked
                        ? OraColors.goldLight
                        : ac(Colors.white, 0.88),
                    size: isHostSeat ? 28 : 23,
                  ),
                ),
              if (occupied && seat.isMuted)
                Positioned(
                  right: -2,
                  bottom: 0,
                  child: Container(
                    width: 20,
                    height: 20,
                    decoration: BoxDecoration(
                      shape: BoxShape.circle,
                      color: OraColors.rose,
                      border: Border.all(color: Colors.white, width: 1.4),
                    ),
                    child: const Icon(
                      Icons.mic_off_rounded,
                      color: Colors.white,
                      size: 12,
                    ),
                  ),
                ),
              if (occupied && isMe)
                Positioned(
                  left: -2,
                  bottom: 0,
                  child: Container(
                    padding: const EdgeInsets.symmetric(horizontal: 5, vertical: 1),
                    decoration: BoxDecoration(
                      gradient: OraColors.goldGrad,
                      borderRadius: BorderRadius.circular(99),
                    ),
                    child: const Text(
                      'YOU',
                      style: TextStyle(
                        color: Color(0xFF281500),
                        fontSize: 8.5,
                        fontWeight: FontWeight.w900,
                      ),
                    ),
                  ),
                ),
            ],
          ),
          const SizedBox(height: 5),
          Container(
            padding: const EdgeInsets.symmetric(horizontal: 8, vertical: 2),
            decoration: BoxDecoration(
              color: ac(Colors.black, 0.48),
              borderRadius: BorderRadius.circular(99),
              border: Border.all(
                color: isHostSeat
                    ? ac(OraColors.gold, 0.45)
                    : ac(Colors.white, 0.12),
              ),
            ),
            child: Text(
              occupied
                  ? ((seat.occupantName != null && seat.occupantName!.isNotEmpty)
                      ? seat.occupantName!
                      : (seat.occupantUid ?? 'User'))
                  : (isHostSeat
                      ? 'Host'
                      : (seat.isLocked ? 'Locked' : 'Seat ${seat.index}')),
              maxLines: 1,
              overflow: TextOverflow.ellipsis,
              style: TextStyle(
                color: occupied ? Colors.white : ac(Colors.white, 0.8),
                fontSize: 10.5,
                fontWeight: FontWeight.w700,
              ),
            ),
          ),
        ],
      ),
    );
  }
}
