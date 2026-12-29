import 'package:flutter/material.dart';

import '../models/ora_models.dart';
import '../state/ora_store.dart';
import '../theme/ora_theme.dart';
import '../widgets/avatar_with_frame.dart';

class MyRoomsScreen extends StatelessWidget {
  final OraStore store;
  final VoidCallback onCreateRoom;

  const MyRoomsScreen({
    super.key,
    required this.store,
    required this.onCreateRoom,
  });

  @override
  Widget build(BuildContext context) {
    return AnimatedBuilder(
      animation: store,
      builder: (_, __) {
        final pal = OraPalette(store.isDark);
        final myRoom = store.myCreatedRoom;
        final joined = store.myJoinedRooms;

        return Scaffold(
          backgroundColor: pal.bg,
          appBar: AppBar(
            backgroundColor: pal.card,
            foregroundColor: pal.ink,
            elevation: 0,
            title: const Text(
              'My Room',
              style: TextStyle(fontWeight: FontWeight.w900),
            ),
          ),
          body: ListView(
            padding: const EdgeInsets.fromLTRB(16, 16, 16, 36),
            children: [
              // Section 1: My Created Room
              Text(
                'My Created Room',
                style: TextStyle(
                  color: pal.accent,
                  fontWeight: FontWeight.w900,
                  fontSize: 13.5,
                ),
              ),
              const SizedBox(height: 8),
              if (myRoom != null)
                _RoomRowCard(
                  room: myRoom,
                  badge: 'Host',
                  pal: pal,
                  onTap: () {
                    Navigator.pop(context);
                    store.enterRoom(myRoom);
                  },
                )
              else
                Container(
                  padding: const EdgeInsets.all(18),
                  decoration: BoxDecoration(
                    color: pal.card,
                    borderRadius: BorderRadius.circular(20),
                    border: Border.all(color: pal.border),
                  ),
                  child: Column(
                    children: [
                      Icon(Icons.mic_rounded, color: pal.accent, size: 36),
                      const SizedBox(height: 8),
                      Text(
                        'Aapne abhi tak apna room nahi banaya hai.',
                        textAlign: TextAlign.center,
                        style: TextStyle(color: pal.muted, fontSize: 13),
                      ),
                      const SizedBox(height: 12),
                      ElevatedButton(
                        onPressed: () {
                          Navigator.pop(context);
                          onCreateRoom();
                        },
                        style: ElevatedButton.styleFrom(
                          backgroundColor: OraColors.purple,
                          foregroundColor: Colors.white,
                          shape: RoundedRectangleBorder(
                            borderRadius: BorderRadius.circular(99),
                          ),
                        ),
                        child: const Text(
                          'Create Room',
                          style: TextStyle(fontWeight: FontWeight.w900),
                        ),
                      ),
                    ],
                  ),
                ),

              const SizedBox(height: 22),

              // Section 2: Joined Rooms
              Text(
                'Joined Rooms (${joined.length})',
                style: TextStyle(
                  color: pal.accent,
                  fontWeight: FontWeight.w900,
                  fontSize: 13.5,
                ),
              ),
              const SizedBox(height: 8),
              if (joined.isEmpty)
                Container(
                  padding: const EdgeInsets.all(18),
                  decoration: BoxDecoration(
                    color: pal.card,
                    borderRadius: BorderRadius.circular(18),
                    border: Border.all(color: pal.border),
                  ),
                  child: Text(
                    'Aapne abhi kisi room ko Join nahi kiya hai. Kisi bhi room ke andar "+ Join" dabayein taaki woh yahan dikhe.',
                    style: TextStyle(color: pal.muted, fontSize: 13, height: 1.4),
                  ),
                )
              else
                ...joined.map(
                  (r) => Padding(
                    padding: const EdgeInsets.only(bottom: 10),
                    child: _RoomRowCard(
                      room: r,
                      badge: 'Joined',
                      pal: pal,
                      onTap: () {
                        Navigator.pop(context);
                        store.enterRoom(r);
                      },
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

class _RoomRowCard extends StatelessWidget {
  final VoiceRoom room;
  final String badge;
  final OraPalette pal;
  final VoidCallback onTap;

  const _RoomRowCard({
    required this.room,
    required this.badge,
    required this.pal,
    required this.onTap,
  });

  @override
  Widget build(BuildContext context) {
    return GestureDetector(
      onTap: onTap,
      child: Container(
        padding: const EdgeInsets.all(12),
        decoration: BoxDecoration(
          color: pal.card,
          borderRadius: BorderRadius.circular(18),
          border: Border.all(color: pal.border),
        ),
        child: Row(
          children: [
            AvatarWithFrame(
              name: room.title,
              photoB64: room.coverB64,
              photoUrl: room.photoUrl,
              size: 48,
            ),
            const SizedBox(width: 12),
            Expanded(
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(
                    room.title,
                    maxLines: 1,
                    overflow: TextOverflow.ellipsis,
                    style: TextStyle(
                      color: pal.ink,
                      fontWeight: FontWeight.w900,
                      fontSize: 15,
                    ),
                  ),
                  const SizedBox(height: 2),
                  Text(
                    'ID: ${room.id} · Host: ${room.hostName}',
                    style: TextStyle(color: pal.muted, fontSize: 12),
                  ),
                ],
              ),
            ),
            Container(
              padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 4),
              decoration: BoxDecoration(
                gradient: OraColors.brandGrad,
                borderRadius: BorderRadius.circular(99),
              ),
              child: Text(
                badge,
                style: const TextStyle(
                  color: Colors.white,
                  fontWeight: FontWeight.w800,
                  fontSize: 11,
                ),
              ),
            ),
          ],
        ),
      ),
    );
  }
}
