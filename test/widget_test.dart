import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:shared_preferences/shared_preferences.dart';

import 'package:ora_live/main.dart';
import 'package:ora_live/models/ora_models.dart';
import 'package:ora_live/screens/voice_room_screen.dart';
import 'package:ora_live/state/ora_store.dart';

void main() {
  testWidgets('Ora Live full flow: IDs 10000+/100000+, Create->My Room, VIP/Wallet, Seat, Gift, Back',
      (WidgetTester tester) async {
    tester.view.physicalSize = const Size(430, 932);
    tester.view.devicePixelRatio = 1.0;
    addTearDown(tester.view.resetPhysicalSize);
    addTearDown(tester.view.resetDevicePixelRatio);

    SharedPreferences.setMockInitialValues({});
    final store = OraStore();
    await store.init(enableCloud: false);

    await tester.pumpWidget(OraLiveApp(store: store));
    await tester.pumpAndSettle();

    // 1. Login screen shown initially + default UID starts at 10000+
    expect(find.text('Ora Live'), findsWidgets);
    expect(int.parse(store.user.uid) >= 10000, isTrue);
    expect(find.byKey(const Key('google_signin_btn')), findsOneWidget);

    // 2. Sign in with Google fallback -> Home shows Create Room initially
    await tester.ensureVisible(find.byKey(const Key('google_signin_btn')));
    await tester.tap(find.byKey(const Key('google_signin_btn')));
    await tester.pumpAndSettle();
    expect(find.text('Voice Rooms'), findsOneWidget);
    expect(find.text('Create Room'), findsOneWidget);

    // 3. Create real room (Room ID >= 100000) -> seats & chat render
    store.createRoom(
      title: 'Ora Real Mehfil',
      category: 'Music',
      seatCount: 8,
    );
    await tester.pumpAndSettle();
    expect(store.activeRoom, isNotNull);
    expect(int.parse(store.activeRoom!.id) >= 100000, isTrue);
    final firstRoomId = store.activeRoom!.id;
    // Creating again must reuse same permanent Room ID (1 user = 1 room ID)
    final secondAttempt = store.createRoom(
      title: 'Duplicate Try',
      category: 'Music',
      seatCount: 8,
    );
    expect(secondAttempt.id, firstRoomId);
    expect(find.text('Seat 3'), findsOneWidget);

    // Bottom room bar has no standalone music note button (size 20); Menu grid opens Music Player
    expect(
      find.byWidgetPredicate(
        (w) => w is Icon && w.icon == Icons.music_note_rounded && w.size == 20,
      ),
      findsNothing,
    );
    await tester.tap(find.byIcon(Icons.grid_view_rounded));
    await tester.pumpAndSettle();
    expect(find.text('Music Player'), findsOneWidget);
    expect(find.text('Wallpapers'), findsOneWidget);
    expect(find.text('Clear Chat'), findsOneWidget);
    expect(find.text('Settings'), findsNothing);
    expect(find.text('Room Info'), findsNothing);
    expect(find.text('Minimize'), findsNothing);
    expect(find.text('Members'), findsNothing);
    expect(find.text('Room Lock'), findsNothing);
    expect(find.text('Gifts'), findsNothing);
    await tester.tap(find.byIcon(Icons.close_rounded));
    await tester.pumpAndSettle();

    // Tapping Room DP opens Members, Edit Room & Room Lock together
    await tester.tap(
      find.descendant(
        of: find.byType(VoiceRoomScreen),
        matching: find.text('Ora Real Mehfil'),
      ),
    );
    await tester.pumpAndSettle();
    expect(find.text('Edit Room'), findsOneWidget);
    expect(find.text('Room Lock'), findsOneWidget);
    expect(find.textContaining('Members ('), findsOneWidget);
    await tester.tapAt(const Offset(20, 40));
    await tester.pumpAndSettle();

    // Sequential playlist queue check
    store.addCustomPickedSongs(const [
      LocalSong(id: 'picked_2', title: 'Track Two', artist: 'B', durationMs: 12000, uri: '/sdcard/Music/2.mp3', path: '/sdcard/Music/2.mp3'),
      LocalSong(id: 'picked_1', title: 'Track One', artist: 'A', durationMs: 10000, uri: '/sdcard/Music/1.mp3', path: '/sdcard/Music/1.mp3'),
    ]);
    expect(store.deviceSongs.length, 2);
    store.currentSong = store.deviceSongs.first;
    await store.playNextSong(fromAutoComplete: true);
    expect(store.currentSong?.title, store.deviceSongs[1].title);

    // 4. Take empty seat & send gift -> Gift Wall tracks received gifts
    final err = store.tapSeat(store.activeRoom!, 3);
    expect(err, isNull);
    await tester.pump();

    const testGift = GiftSpec(id: 'rose', name: 'Gulab', price: 10, emoji: '🌹');
    final coinsBefore = store.user.coins;
    final gErr = store.sendGiftInRoom(
      store.activeRoom!,
      testGift,
      store.user.name,
    );
    expect(gErr, isNull);
    expect(store.user.coins, coinsBefore - testGift.price);
    expect(store.user.receivedGifts['rose'], 1);
    await tester.pump();
    expect(store.activeGiftBanner, isNotNull);
    expect(find.text('Gulab ✨'), findsOneWidget);

    // 5. Back from Room -> Home now shows My Room instead of Create Room
    String? toast;
    expect(store.handleHardwareBack((m) => toast = m), isFalse);
    expect(store.activeRoom, isNull);
    await tester.pumpAndSettle();
    expect(find.text('My Room'), findsOneWidget);

    // 6. Wallet Recharge -> unlocks VIP1+ & Daily Bonus works
    await store.rechargePack(OraStore.rechargePacks[2]); // 170,000 -> unlocks VIP1
    expect(store.user.vipLevel >= 1, isTrue);
    expect(await store.claimDailyVipBonus(), isNull);

    // 7. Switch to Profile -> Back returns to Home -> Home double-back exit
    store.switchTab(NavTab.profile);
    expect(store.currentTab, NavTab.profile);
    expect(store.handleHardwareBack((m) => toast = m), isFalse);
    expect(store.currentTab, NavTab.home);
    expect(store.handleHardwareBack((m) => toast = m), isFalse);
    expect(toast, isNotNull);
    expect(store.handleHardwareBack((m) => toast = m), isTrue);

    store.dispose();
  });
}
