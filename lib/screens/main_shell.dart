import 'package:flutter/material.dart';
import 'package:flutter/services.dart';

import '../models/ora_models.dart';
import '../state/ora_store.dart';
import '../theme/ora_theme.dart';
import '../widgets/floating_mini_room.dart';
import 'discover_screen.dart';
import 'home_screen.dart';
import 'messages_screen.dart';
import 'profile_screen.dart';
import 'splash_auth_screen.dart';
import 'voice_room_screen.dart';

class MainShell extends StatelessWidget {
  final OraStore store;

  const MainShell({super.key, required this.store});

  @override
  Widget build(BuildContext context) {
    return AnimatedBuilder(
      animation: store,
      builder: (context, _) {
        if (!store.initialized) {
          return const Scaffold(
            backgroundColor: OraColors.royalBg,
            body: Center(
              child: CircularProgressIndicator(color: OraColors.gold),
            ),
          );
        }

        if (!store.isSignedIn) {
          return PopScope(
            canPop: false,
            onPopInvokedWithResult: (didPop, _) {
              if (didPop) return;
              final exitNow = store.handleHardwareBack((msg) {
                ScaffoldMessenger.of(context).showSnackBar(
                  SnackBar(content: Text(msg)),
                );
              });
              if (exitNow) SystemNavigator.pop();
            },
            child: SplashAuthScreen(store: store),
          );
        }

        final pal = OraPalette(store.isDark);
        final activeRoom = store.activeRoom;
        final minimized = store.minimizedRoom;

        return PopScope(
          canPop: false,
          onPopInvokedWithResult: (didPop, _) {
            if (didPop) return;
            final nav = Navigator.of(context);
            if (nav.canPop()) {
              nav.pop();
              return;
            }
            final exitNow = store.handleHardwareBack((msg) {
              ScaffoldMessenger.of(context).showSnackBar(
                SnackBar(
                  content: Text(msg),
                  duration: const Duration(milliseconds: 1800),
                ),
              );
            });
            if (exitNow) SystemNavigator.pop();
          },
          child: Stack(
            children: [
              Scaffold(
                backgroundColor: pal.bg,
                body: IndexedStack(
                  index: store.currentTab.index,
                  children: [
                    HomeScreen(store: store),
                    DiscoverScreen(store: store),
                    MessagesScreen(store: store),
                    ProfileScreen(store: store),
                  ],
                ),
                bottomNavigationBar: SafeArea(
                  top: false,
                  child: Container(
                    margin: const EdgeInsets.fromLTRB(12, 0, 12, 10),
                    padding: const EdgeInsets.all(6),
                    decoration: BoxDecoration(
                      color: pal.card,
                      borderRadius: BorderRadius.circular(26),
                      border: Border.all(color: pal.border),
                      boxShadow: [
                        BoxShadow(
                          color: ac(Colors.black, 0.24),
                          blurRadius: 18,
                          offset: const Offset(0, 6),
                        ),
                      ],
                    ),
                    child: Row(
                      children: [
                        _NavBtn(
                          icon: Icons.home_rounded,
                          label: 'Home',
                          selected: store.currentTab == NavTab.home,
                          pal: pal,
                          onTap: () => store.switchTab(NavTab.home),
                        ),
                        _NavBtn(
                          icon: Icons.explore_rounded,
                          label: 'Moment',
                          selected: store.currentTab == NavTab.discover,
                          pal: pal,
                          onTap: () => store.switchTab(NavTab.discover),
                        ),
                        _NavBtn(
                          icon: Icons.chat_bubble_rounded,
                          label: 'Messages',
                          selected: store.currentTab == NavTab.messages,
                          pal: pal,
                          onTap: () => store.switchTab(NavTab.messages),
                        ),
                        _NavBtn(
                          icon: Icons.person_rounded,
                          label: 'Profile',
                          selected: store.currentTab == NavTab.profile,
                          pal: pal,
                          onTap: () => store.switchTab(NavTab.profile),
                        ),
                      ],
                    ),
                  ),
                ),
              ),
              if (minimized != null && activeRoom == null)
                FloatingMiniRoom(
                  room: minimized,
                  onRestore: store.restoreMinimizedRoom,
                  onClose: store.closeMinimizedRoom,
                ),
              if (activeRoom != null)
                Positioned.fill(
                  child: VoiceRoomScreen(store: store, room: activeRoom),
                ),
            ],
          ),
        );
      },
    );
  }
}

class _NavBtn extends StatelessWidget {
  final IconData icon;
  final String label;
  final bool selected;
  final OraPalette pal;
  final VoidCallback onTap;

  const _NavBtn({
    required this.icon,
    required this.label,
    required this.selected,
    required this.pal,
    required this.onTap,
  });

  @override
  Widget build(BuildContext context) {
    return Expanded(
      child: GestureDetector(
        onTap: onTap,
        child: AnimatedContainer(
          duration: const Duration(milliseconds: 180),
          padding: const EdgeInsets.symmetric(vertical: 8),
          decoration: BoxDecoration(
            gradient: selected ? OraColors.brandGrad : null,
            borderRadius: BorderRadius.circular(18),
          ),
          child: Column(
            mainAxisSize: MainAxisSize.min,
            children: [
              Icon(
                icon,
                color: selected ? Colors.white : pal.muted,
                size: 22,
              ),
              const SizedBox(height: 2),
              Text(
                label,
                style: TextStyle(
                  color: selected ? Colors.white : pal.muted,
                  fontSize: 10.5,
                  fontWeight: FontWeight.w800,
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }
}
