import 'package:firebase_core/firebase_core.dart';
import 'package:flutter/material.dart';

import 'screens/main_shell.dart';
import 'state/ora_store.dart';
import 'theme/ora_theme.dart';

Future<void> main() async {
  WidgetsFlutterBinding.ensureInitialized();
  bool firebaseReady = false;
  String? firebaseInitError;
  try {
    await Firebase.initializeApp();
    firebaseReady = Firebase.apps.isNotEmpty;
  } catch (e) {
    const apiKey = String.fromEnvironment('FIREBASE_API_KEY');
    const appId = String.fromEnvironment('FIREBASE_APP_ID');
    const senderId = String.fromEnvironment('FIREBASE_MESSAGING_SENDER_ID');
    const projectId = String.fromEnvironment('FIREBASE_PROJECT_ID');
    const storageBucket = String.fromEnvironment('FIREBASE_STORAGE_BUCKET');
    const databaseUrl = String.fromEnvironment('FIREBASE_DATABASE_URL');
    if (apiKey.isNotEmpty &&
        appId.isNotEmpty &&
        senderId.isNotEmpty &&
        projectId.isNotEmpty) {
      try {
        await Firebase.initializeApp(
          options: FirebaseOptions(
            apiKey: apiKey,
            appId: appId,
            messagingSenderId: senderId,
            projectId: projectId,
            storageBucket: storageBucket.isEmpty ? null : storageBucket,
            databaseURL: databaseUrl.isEmpty ? null : databaseUrl,
          ),
        );
        firebaseReady = Firebase.apps.isNotEmpty;
      } catch (e2) {
        firebaseReady = false;
        firebaseInitError = e2.toString();
      }
    } else {
      firebaseReady = false;
      firebaseInitError = e.toString();
    }
  }
  final store = OraStore();
  await store.init(
    firebaseReady: firebaseReady,
    firebaseInitError: firebaseInitError,
  );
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
