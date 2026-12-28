import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:shared_preferences/shared_preferences.dart';

import 'package:ora_live/main.dart';
import 'package:ora_live/models/ora_models.dart';
import 'package:ora_live/state/ora_store.dart';

void main() {
  testWidgets('Ora Live full flow: Auth -> Home -> Voice Room -> Seat -> Gift -> Back',
      (WidgetTester tester) async {
    tester.view.physicalSize = const Size(430, 932);
    tester.view.devicePixelRatio = 1.0;
    addTearDown(tester.view.resetPhysicalSize);
    addTearDown(tester.view.resetDevicePixelRatio);

    SharedPreferences.setMockInitialValues({});
    final store = OraStore();
    await store.init();

    await tester.pumpWidget(OraLiveApp(store: store));
    await tester.pumpAndSettle();

    // 1. Login screen shown initially
    expect(find.text('Ora Live'), findsWidgets);
    expect(find.byKey(const Key('google_signin_btn')), findsOneWidget);

    // 2. Sign in with Google -> navigates to Home
    await tester.ensureVisible(find.byKey(const Key('google_signin_btn')));
    await tester.tap(find.byKey(const Key('google_signin_btn')));
    await tester.pumpAndSettle();
    expect(find.text('Voice Rooms'), findsOneWidget);
    expect(find.text('Ora Royal Mehfil'), findsOneWidget);

    // 3. Enter voice room -> seats & chat render
    await tester.ensureVisible(find.text('Ora Royal Mehfil'));
    await tester.tap(find.text('Ora Royal Mehfil'));
    await tester.pumpAndSettle();
    expect(store.activeRoom, isNotNull);
    expect(find.text('Seat 3'), findsOneWidget);

    // 4. Take empty seat & send gift
    final err = store.tapSeat(store.activeRoom!, 3);
    expect(err, isNull);
    await tester.pump();

    final coinsBefore = store.user.coins;
    final gErr = store.sendGiftInRoom(
      store.activeRoom!,
      OraStore.gifts.first,
      'Priya',
    );
    expect(gErr, isNull);
    expect(store.user.coins, coinsBefore - OraStore.gifts.first.price);
    await tester.pump();
    expect(store.activeGiftBanner, isNotNull);

    // 5. Back from Room -> returns to Home without exiting
    String? toast;
    expect(store.handleHardwareBack((m) => toast = m), isFalse);
    expect(store.activeRoom, isNull);

    // 6. Switch to Profile -> Back returns to Home
    store.switchTab(NavTab.profile);
    expect(store.currentTab, NavTab.profile);
    expect(store.handleHardwareBack((m) => toast = m), isFalse);
    expect(store.currentTab, NavTab.home);

    // 7. Home double-back exit confirmation
    expect(store.handleHardwareBack((m) => toast = m), isFalse);
    expect(toast, isNotNull);
    expect(store.handleHardwareBack((m) => toast = m), isTrue);

    // 8. Logout & email sign-up fallback check
    await store.logout();
    expect(store.isSignedIn, isFalse);
    await store.signUpWithEmail(
      name: 'Vikas',
      email: 'vikas@example.com',
      password: 'password123',
    );
    expect(store.isSignedIn, isTrue);
    expect(store.user.name, 'Vikas');

    store.dispose();
  });
}
