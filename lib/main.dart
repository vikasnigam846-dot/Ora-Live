import 'package:firebase_core/firebase_core.dart';
import 'package:flutter/material.dart';

import 'screens/main_shell.dart';
import 'state/ora_store.dart';
import 'theme/ora_theme.dart';

Future<void> main() async {
  WidgetsFlutterBinding.ensureInitialized();
  bool firebaseReady = false;
  try {
    await Firebase.initializeApp();
    firebaseReady = Firebase.apps.isNotEmpty;
  } catch (_) {
    firebaseReady = false;
  }
  final store = OraStore();
  await store.init(firebaseReady: firebaseReady);
  runApp(OraLiveApp(store: store));
}

class OraLiveApp extends StatelessWidget {
  final OraStore store;

  const OraLiveApp({super.key, required this.store});

  @override
  Widget build(BuildContext context) {
    return AnimatedBuilder(
      animation: store,
      builder: (_, __) => MaterialApp(
        title: 'Ora Live',
        debugShowCheckedModeBanner: false,
        theme: ThemeData(
          useMaterial3: true,
          brightness: store.isDark ? Brightness.dark : Brightness.light,
          scaffoldBackgroundColor:
              store.isDark ? OraColors.royalBg : const Color(0xFFF6F2FF),
          colorScheme: ColorScheme.fromSeed(
            seedColor: OraColors.purple,
            brightness: store.isDark ? Brightness.dark : Brightness.light,
          ),
        ),
        home: MainShell(store: store),
      ),
    );
  }
}
