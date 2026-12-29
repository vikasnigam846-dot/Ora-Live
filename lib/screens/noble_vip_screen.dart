import 'package:flutter/material.dart';

import '../models/ora_models.dart';
import '../state/ora_store.dart';
import '../theme/ora_theme.dart';
import '../widgets/avatar_with_frame.dart';
import 'wallet_screen.dart';

class NobleVipScreen extends StatefulWidget {
  final OraStore store;

  const NobleVipScreen({super.key, required this.store});

  @override
  State<NobleVipScreen> createState() => _NobleVipScreenState();
}

class _NobleVipScreenState extends State<NobleVipScreen> {
  late int _selectedLevel;
  int _rightTab = 0; // 0 = Exclusive rights, 1 = Birthday privileges

  @override
  void initState() {
    super.initState();
    _selectedLevel = widget.store.user.vipLevel.clamp(1, 7);
  }

  void _toast(String msg) {
    ScaffoldMessenger.of(context).showSnackBar(
      SnackBar(content: Text(msg), duration: const Duration(seconds: 2)),
    );
  }

  String _fmt(int v) {
    final s = v.toString();
    final buf = StringBuffer();
    for (int i = 0; i < s.length; i++) {
      if (i > 0 && (s.length - i) % 3 == 0) buf.write(',');
      buf.write(s[i]);
    }
    return buf.toString();
  }

  void _openNobleSettings() {
    final u = widget.store.user;
    showDialog<void>(
      context: context,
      builder: (ctx) => StatefulBuilder(
        builder: (ctx, setS) => AlertDialog(
          backgroundColor: const Color(0xFF1D140E),
          shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(22)),
          title: const Text(
            'Noble Settings',
            style: TextStyle(color: Colors.white, fontWeight: FontWeight.w900),
          ),
          content: Column(
            mainAxisSize: MainAxisSize.min,
            children: [
              SwitchListTile(
                value: u.hideVipBadge,
                activeTrackColor: OraColors.gold,
                title: const Text(
                  'Hide VIP Badge',
                  style: TextStyle(color: Colors.white, fontWeight: FontWeight.w700),
                ),
                subtitle: const Text(
                  'Rooms me apna VIP badge chhupayein',
                  style: TextStyle(color: Colors.white60, fontSize: 11.5),
                ),
                onChanged: (v) async {
                  await widget.store.updateVipPreferences(hideBadge: v);
                  setS(() {});
                },
              ),
              SwitchListTile(
                value: u.showEntryAnnouncement,
                activeTrackColor: OraColors.gold,
                title: const Text(
                  'Royal Entry Announcement',
                  style: TextStyle(color: Colors.white, fontWeight: FontWeight.w700),
                ),
                subtitle: const Text(
                  'Room enter par VIP entry banner dikhayein',
                  style: TextStyle(color: Colors.white60, fontSize: 11.5),
                ),
                onChanged: (v) async {
                  await widget.store.updateVipPreferences(showEntry: v);
                  setS(() {});
                },
              ),
            ],
          ),
          actions: [
            TextButton(
              onPressed: () => Navigator.pop(ctx),
              child: const Text('Band Karein', style: TextStyle(color: OraColors.goldLight)),
            ),
          ],
        ),
      ),
    );
  }

  void _openRulesDialog() {
    showDialog<void>(
      context: context,
      builder: (ctx) => AlertDialog(
        backgroundColor: const Color(0xFF1D140E),
        shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(22)),
        title: const Text(
          'Noble VIP Rules (VIP1 - VIP7)',
          style: TextStyle(color: OraColors.goldLight, fontWeight: FontWeight.w900),
        ),
        content: const Text(
          '• Wallet se coins recharge karne par har coin par 1 Noble Point milta hai.\n'
          '• VIP1 (165,000 pts) se VIP7 (10,000,000 pts) tak har tier par naye Style & Feature privileges unlock hote hain.\n'
          '• Activated VIP members rozana Daily Bonus claim kar sakte hain.',
          style: TextStyle(color: Colors.white70, height: 1.5, fontSize: 13),
        ),
        actions: [
          TextButton(
            onPressed: () => Navigator.pop(ctx),
            child: const Text('Samajh Gaya', style: TextStyle(color: OraColors.goldLight)),
          ),
        ],
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    return AnimatedBuilder(
      animation: widget.store,
      builder: (_, __) {
        final user = widget.store.user;
        final tier = OraStore.vipTiers.firstWhere(
          (t) => t.level == _selectedLevel,
          orElse: () => OraStore.vipTiers.first,
        );
        final isOwned = user.vipLevel >= tier.level ||
            user.noblePoints >= tier.requiredNoblePoints;
        final progressVal = isOwned
            ? 1.0
            : (user.noblePoints / tier.requiredNoblePoints).clamp(0.0, 1.0);
        final remaining = (tier.requiredNoblePoints - user.noblePoints).clamp(0, 1 << 30);

        final unlockedStyles = OraStore.vipStylePrivileges
            .where((p) => _selectedLevel >= p.minVipLevel)
            .toList();
        final unlockedFeatures = OraStore.vipFeaturePrivileges
            .where((p) => _selectedLevel >= p.minVipLevel)
            .toList();

        return Scaffold(
          backgroundColor: const Color(0xFF0F0B09),
          body: Container(
            decoration: const BoxDecoration(
              gradient: LinearGradient(
                colors: [Color(0xFF0F0B09), Color(0xFF1A120C), Color(0xFF120C08)],
                begin: Alignment.topCenter,
                end: Alignment.bottomCenter,
              ),
            ),
            child: SafeArea(
              child: Column(
                children: [
                  // Top Bar
                  Padding(
                    padding: const EdgeInsets.symmetric(horizontal: 6, vertical: 6),
                    child: Row(
                      children: [
                        IconButton(
                          onPressed: () => Navigator.pop(context),
                          icon: const Icon(Icons.arrow_back_ios_new_rounded, color: Colors.white),
                        ),
                        const Expanded(
                          child: Text(
                            'Become a Noble',
                            textAlign: TextAlign.center,
                            style: TextStyle(
                              color: Colors.white,
                              fontSize: 18,
                              fontWeight: FontWeight.w900,
                            ),
                          ),
                        ),
                        IconButton(
                          onPressed: _openNobleSettings,
                          icon: const Icon(Icons.tune_rounded, color: Colors.white),
                        ),
                        IconButton(
                          onPressed: _openRulesDialog,
                          icon: const Icon(Icons.help_outline_rounded, color: Colors.white),
                        ),
                      ],
                    ),
                  ),

                  // VIP1 .. VIP7 Horizontal Selector
                  SizedBox(
                    height: 44,
                    child: ListView.separated(
                      scrollDirection: Axis.horizontal,
                      padding: const EdgeInsets.symmetric(horizontal: 14),
                      itemCount: OraStore.vipTiers.length,
                      separatorBuilder: (_, __) => const SizedBox(width: 10),
                      itemBuilder: (_, i) {
                        final t = OraStore.vipTiers[i];
                        final sel = t.level == _selectedLevel;
                        return GestureDetector(
                          onTap: () => setState(() => _selectedLevel = t.level),
                          child: Container(
                            padding: const EdgeInsets.symmetric(horizontal: 18, vertical: 8),
                            decoration: BoxDecoration(
                              gradient: sel
                                  ? const LinearGradient(
                                      colors: [Color(0xFFFDF0B3), Color(0xFFE5B95C), Color(0xFFB5802B)],
                                    )
                                  : null,
                              color: sel ? null : const Color(0xFF1A140F),
                              borderRadius: BorderRadius.circular(99),
                              border: sel ? null : Border.all(color: const Color(0xFF3E3024)),
                            ),
                            alignment: Alignment.center,
                            child: Text(
                              'VIP${t.level}',
                              style: TextStyle(
                                color: sel ? const Color(0xFF281500) : const Color(0xFFA8947A),
                                fontWeight: FontWeight.w900,
                                fontSize: 13.5,
                              ),
                            ),
                          ),
                        );
                      },
                    ),
                  ),
                  const SizedBox(height: 10),

                  // Scrollable Noble Hero & Privileges
                  Expanded(
                    child: ListView(
                      padding: const EdgeInsets.fromLTRB(14, 4, 14, 24),
                      children: [
                        // Noble Crest & Progress Card
                        Container(
                          padding: const EdgeInsets.all(16),
                          decoration: BoxDecoration(
                            borderRadius: BorderRadius.circular(24),
                            gradient: LinearGradient(
                              colors: [
                                ac(Color(tier.primaryColorHex), 0.25),
                                const Color(0xFF18110C),
                                ac(Color(tier.secondaryColorHex), 0.22),
                              ],
                              begin: Alignment.topLeft,
                              end: Alignment.bottomRight,
                            ),
                            border: Border.all(color: const Color(0xFF5D4424)),
                          ),
                          child: Row(
                            children: [
                              Expanded(
                                child: Column(
                                  crossAxisAlignment: CrossAxisAlignment.start,
                                  children: [
                                    Row(
                                      children: [
                                        AvatarWithFrame(
                                          name: user.name,
                                          photoB64: user.photoB64,
                                          photoUrl: user.photoUrl,
                                          frameUrl: user.activeFrameUrl,
                                          size: 42,
                                        ),
                                        const SizedBox(width: 10),
                                        Expanded(
                                          child: Column(
                                            crossAxisAlignment: CrossAxisAlignment.start,
                                            children: [
                                              Text(
                                                user.name,
                                                maxLines: 1,
                                                overflow: TextOverflow.ellipsis,
                                                style: const TextStyle(
                                                  color: Colors.white,
                                                  fontWeight: FontWeight.w900,
                                                  fontSize: 15,
                                                ),
                                              ),
                                              Text(
                                                '${tier.rankTitle} Tier',
                                                style: const TextStyle(
                                                  color: OraColors.goldLight,
                                                  fontWeight: FontWeight.w700,
                                                  fontSize: 11.5,
                                                ),
                                              ),
                                            ],
                                          ),
                                        ),
                                      ],
                                    ),
                                    const SizedBox(height: 12),
                                    ShaderMask(
                                      shaderCallback: (r) => OraColors.goldGrad.createShader(r),
                                      child: Text(
                                        'VIP${tier.level}',
                                        style: const TextStyle(
                                          fontSize: 30,
                                          fontWeight: FontWeight.w900,
                                          color: Colors.white,
                                          letterSpacing: 1.1,
                                        ),
                                      ),
                                    ),
                                    const SizedBox(height: 6),
                                    ClipRRect(
                                      borderRadius: BorderRadius.circular(99),
                                      child: LinearProgressIndicator(
                                        value: progressVal,
                                        minHeight: 7,
                                        backgroundColor: Colors.white12,
                                        valueColor: const AlwaysStoppedAnimation(OraColors.goldLight),
                                      ),
                                    ),
                                    const SizedBox(height: 6),
                                    Text(
                                      '${_fmt(user.noblePoints)} / ${_fmt(tier.requiredNoblePoints)}',
                                      style: const TextStyle(
                                        color: Colors.white70,
                                        fontSize: 12,
                                        fontWeight: FontWeight.w700,
                                      ),
                                    ),
                                    const SizedBox(height: 6),
                                    Container(
                                      padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 3),
                                      decoration: BoxDecoration(
                                        color: isOwned ? ac(OraColors.gold, 0.25) : Colors.black45,
                                        borderRadius: BorderRadius.circular(99),
                                        border: Border.all(
                                          color: isOwned ? OraColors.goldLight : Colors.white24,
                                        ),
                                      ),
                                      child: Text(
                                        isOwned ? 'Activated ✓' : 'Not Activated',
                                        style: TextStyle(
                                          color: isOwned ? OraColors.goldLight : Colors.white70,
                                          fontSize: 11,
                                          fontWeight: FontWeight.w800,
                                        ),
                                      ),
                                    ),
                                  ],
                                ),
                              ),
                              const SizedBox(width: 12),
                              // Royal Crest Pedestal Emblem
                              Column(
                                children: [
                                  Container(
                                    width: 104,
                                    height: 104,
                                    decoration: BoxDecoration(
                                      shape: BoxShape.circle,
                                      gradient: RadialGradient(
                                        colors: [
                                          ac(Color(tier.primaryColorHex), 0.75),
                                          ac(Color(tier.secondaryColorHex), 0.3),
                                          Colors.transparent,
                                        ],
                                      ),
                                      border: Border.all(color: OraColors.goldLight, width: 2.5),
                                    ),
                                    child: Column(
                                      mainAxisAlignment: MainAxisAlignment.center,
                                      children: [
                                        const Icon(
                                          Icons.workspace_premium_rounded,
                                          color: Color(0xFFFDF0B3),
                                          size: 46,
                                        ),
                                        Container(
                                          padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 2),
                                          decoration: BoxDecoration(
                                            gradient: OraColors.goldGrad,
                                            borderRadius: BorderRadius.circular(99),
                                          ),
                                          child: Text(
                                            'VIP${tier.level}',
                                            style: const TextStyle(
                                              color: Color(0xFF281500),
                                              fontSize: 11,
                                              fontWeight: FontWeight.w900,
                                            ),
                                          ),
                                        ),
                                      ],
                                    ),
                                  ),
                                  const SizedBox(height: 6),
                                  Container(
                                    width: 84,
                                    height: 10,
                                    decoration: BoxDecoration(
                                      gradient: OraColors.goldGrad,
                                      borderRadius: BorderRadius.circular(99),
                                    ),
                                  ),
                                ],
                              ),
                            ],
                          ),
                        ),
                        const SizedBox(height: 14),

                        // Exclusive rights | Birthday privileges Pill Toggle
                        Container(
                          padding: const EdgeInsets.all(4),
                          decoration: BoxDecoration(
                            color: const Color(0xFF1D140E),
                            borderRadius: BorderRadius.circular(99),
                            border: Border.all(color: const Color(0xFF4A3520)),
                          ),
                          child: Row(
                            children: [
                              Expanded(
                                child: GestureDetector(
                                  onTap: () => setState(() => _rightTab = 0),
                                  child: Container(
                                    padding: const EdgeInsets.symmetric(vertical: 10),
                                    decoration: BoxDecoration(
                                      gradient: _rightTab == 0 ? OraColors.goldGrad : null,
                                      borderRadius: BorderRadius.circular(99),
                                    ),
                                    alignment: Alignment.center,
                                    child: Text(
                                      'Exclusive rights',
                                      style: TextStyle(
                                        color: _rightTab == 0 ? const Color(0xFF281500) : Colors.white70,
                                        fontWeight: FontWeight.w900,
                                        fontSize: 13.5,
                                      ),
                                    ),
                                  ),
                                ),
                              ),
                              Expanded(
                                child: GestureDetector(
                                  onTap: () => setState(() => _rightTab = 1),
                                  child: Container(
                                    padding: const EdgeInsets.symmetric(vertical: 10),
                                    decoration: BoxDecoration(
                                      gradient: _rightTab == 1 ? OraColors.goldGrad : null,
                                      borderRadius: BorderRadius.circular(99),
                                    ),
                                    alignment: Alignment.center,
                                    child: Text(
                                      'Birthday privileges',
                                      style: TextStyle(
                                        color: _rightTab == 1 ? const Color(0xFF281500) : Colors.white70,
                                        fontWeight: FontWeight.w900,
                                        fontSize: 13.5,
                                      ),
                                    ),
                                  ),
                                ),
                              ),
                            ],
                          ),
                        ),
                        const SizedBox(height: 16),

                        if (_rightTab == 0) ...[
                          Center(
                            child: Text(
                              '✦ Style Privilege ${unlockedStyles.length}/${OraStore.vipStylePrivileges.length} ✦',
                              style: const TextStyle(
                                color: Color(0xFFFDF0B3),
                                fontSize: 16,
                                fontWeight: FontWeight.w900,
                              ),
                            ),
                          ),
                          const SizedBox(height: 12),
                          Wrap(
                            spacing: 10,
                            runSpacing: 10,
                            children: OraStore.vipStylePrivileges.map((priv) {
                              final unlocked = _selectedLevel >= priv.minVipLevel;
                              IconData ic;
                              switch (priv.id) {
                                case 'style_car':
                                  ic = Icons.directions_car_rounded;
                                  break;
                                case 'style_identity':
                                  ic = Icons.verified_user_rounded;
                                  break;
                                case 'style_nameplate':
                                  ic = Icons.badge_rounded;
                                  break;
                                case 'style_royal_entry':
                                  ic = Icons.auto_awesome_rounded;
                                  break;
                                case 'style_tiara':
                                  ic = Icons.workspace_premium_rounded;
                                  break;
                                case 'style_taillight':
                                  ic = Icons.bolt_rounded;
                                  break;
                                case 'style_entry_effect':
                                  ic = Icons.celebration_rounded;
                                  break;
                                case 'style_profile_bg':
                                  ic = Icons.wallpaper_rounded;
                                  break;
                                case 'style_colorful_nick':
                                  ic = Icons.color_lens_rounded;
                                  break;
                                case 'style_chat_skin':
                                  ic = Icons.chat_bubble_rounded;
                                  break;
                                default:
                                  ic = Icons.credit_card_rounded;
                              }
                              return Container(
                                width: priv.isWide
                                    ? (MediaQuery.of(context).size.width - 38) * 0.62
                                    : (MediaQuery.of(context).size.width - 48) / 3,
                                padding: const EdgeInsets.all(10),
                                decoration: BoxDecoration(
                                  color: const Color(0xFF21160F),
                                  borderRadius: BorderRadius.circular(16),
                                  border: Border.all(
                                    color: unlocked
                                        ? const Color(0xFF78572A)
                                        : const Color(0xFF3A291C),
                                  ),
                                ),
                                child: Column(
                                  mainAxisSize: MainAxisSize.min,
                                  children: [
                                    Container(
                                      width: 44,
                                      height: 44,
                                      decoration: BoxDecoration(
                                        shape: BoxShape.circle,
                                        color: unlocked
                                            ? ac(OraColors.gold, 0.2)
                                            : Colors.white10,
                                      ),
                                      child: Icon(
                                        ic,
                                        color: unlocked ? OraColors.goldLight : Colors.white38,
                                        size: 24,
                                      ),
                                    ),
                                    const SizedBox(height: 8),
                                    Text(
                                      priv.title,
                                      maxLines: 2,
                                      textAlign: TextAlign.center,
                                      overflow: TextOverflow.ellipsis,
                                      style: TextStyle(
                                        color: unlocked ? Colors.white : Colors.white54,
                                        fontSize: 11,
                                        fontWeight: FontWeight.w800,
                                      ),
                                    ),
                                    const SizedBox(height: 3),
                                    Text(
                                      unlocked ? 'VIP${priv.minVipLevel}+' : 'Locked (VIP${priv.minVipLevel})',
                                      style: TextStyle(
                                        color: unlocked ? OraColors.goldLight : Colors.white38,
                                        fontSize: 9.5,
                                        fontWeight: FontWeight.w700,
                                      ),
                                    ),
                                  ],
                                ),
                              );
                            }).toList(),
                          ),
                          const SizedBox(height: 18),
                          Center(
                            child: Text(
                              '✦ Feature Privilege ${unlockedFeatures.length}/${OraStore.vipFeaturePrivileges.length} ✦',
                              style: const TextStyle(
                                color: Color(0xFFFDF0B3),
                                fontSize: 16,
                                fontWeight: FontWeight.w900,
                              ),
                            ),
                          ),
                          const SizedBox(height: 10),
                          if (isOwned && user.vipLevel >= 1)
                            Padding(
                              padding: const EdgeInsets.only(bottom: 10),
                              child: ElevatedButton.icon(
                                onPressed: () async {
                                  final err = await widget.store.claimDailyVipBonus();
                                  _toast(err ?? 'VIP${user.vipLevel} Daily Bonus mil gaya!');
                                },
                                style: ElevatedButton.styleFrom(
                                  backgroundColor: OraColors.gold,
                                  foregroundColor: const Color(0xFF281500),
                                  padding: const EdgeInsets.symmetric(vertical: 12),
                                  shape: RoundedRectangleBorder(
                                    borderRadius: BorderRadius.circular(14),
                                  ),
                                ),
                                icon: const Icon(Icons.card_giftcard_rounded),
                                label: Text(
                                  'Claim Daily Bonus (+${tier.dailyBonusCoins} Coins)',
                                  style: const TextStyle(fontWeight: FontWeight.w900),
                                ),
                              ),
                            ),
                          ...OraStore.vipFeaturePrivileges.map((fp) {
                            final unlocked = _selectedLevel >= fp.minVipLevel;
                            return Container(
                              margin: const EdgeInsets.only(bottom: 8),
                              padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 10),
                              decoration: BoxDecoration(
                                color: const Color(0xFF21160F),
                                borderRadius: BorderRadius.circular(14),
                                border: Border.all(color: const Color(0xFF4A3520)),
                              ),
                              child: Row(
                                children: [
                                  Icon(
                                    unlocked ? Icons.check_circle_rounded : Icons.lock_rounded,
                                    color: unlocked ? OraColors.goldLight : Colors.white38,
                                    size: 20,
                                  ),
                                  const SizedBox(width: 10),
                                  Expanded(
                                    child: Column(
                                      crossAxisAlignment: CrossAxisAlignment.start,
                                      children: [
                                        Text(
                                          fp.title,
                                          style: TextStyle(
                                            color: unlocked ? Colors.white : Colors.white60,
                                            fontWeight: FontWeight.w800,
                                            fontSize: 13,
                                          ),
                                        ),
                                        Text(
                                          fp.subtitle,
                                          style: const TextStyle(
                                            color: Colors.white54,
                                            fontSize: 11,
                                          ),
                                        ),
                                      ],
                                    ),
                                  ),
                                  Text(
                                    'VIP${fp.minVipLevel}',
                                    style: TextStyle(
                                      color: unlocked ? OraColors.goldLight : Colors.white38,
                                      fontWeight: FontWeight.w900,
                                      fontSize: 11.5,
                                    ),
                                  ),
                                ],
                              ),
                            );
                          }),
                        ] else ...[
                          Container(
                            padding: const EdgeInsets.all(18),
                            decoration: BoxDecoration(
                              color: const Color(0xFF21160F),
                              borderRadius: BorderRadius.circular(20),
                              border: Border.all(color: const Color(0xFF5D4424)),
                            ),
                            child: Column(
                              children: [
                                const Icon(Icons.cake_rounded, color: OraColors.goldLight, size: 48),
                                const SizedBox(height: 10),
                                Text(
                                  'VIP${tier.level} Birthday Gift Pack',
                                  style: const TextStyle(
                                    color: Colors.white,
                                    fontSize: 17,
                                    fontWeight: FontWeight.w900,
                                  ),
                                ),
                                const SizedBox(height: 6),
                                Text(
                                  '🪙 ${_fmt(tier.birthdayCoins)} Birthday Bonus Coins + Royal Entry Celebration Banner',
                                  textAlign: TextAlign.center,
                                  style: const TextStyle(color: Colors.white70, fontSize: 13),
                                ),
                              ],
                            ),
                          ),
                        ],
                      ],
                    ),
                  ),

                  // Bottom Sticky Noble Point + Recharge Bar
                  Container(
                    padding: const EdgeInsets.fromLTRB(16, 12, 16, 14),
                    decoration: const BoxDecoration(
                      gradient: LinearGradient(
                        colors: [Color(0xFF47331D), Color(0xFF2B1E11)],
                      ),
                      border: Border(top: BorderSide(color: Color(0xFF6B4F2B))),
                    ),
                    child: Row(
                      children: [
                        Expanded(
                          child: Column(
                            crossAxisAlignment: CrossAxisAlignment.start,
                            children: [
                              Text(
                                'Noble Point: ${_fmt(user.noblePoints)}',
                                style: const TextStyle(
                                  color: Colors.white,
                                  fontWeight: FontWeight.w900,
                                  fontSize: 14,
                                ),
                              ),
                              const SizedBox(height: 2),
                              Text(
                                isOwned
                                    ? 'VIP${tier.level} Active hai ✨'
                                    : 'Recharge ${_fmt(remaining)} more to activate VIP${tier.level}',
                                style: const TextStyle(
                                  color: Color(0xFFFDE68A),
                                  fontSize: 11.5,
                                  fontWeight: FontWeight.w600,
                                ),
                              ),
                            ],
                          ),
                        ),
                        const SizedBox(width: 12),
                        GestureDetector(
                          onTap: () {
                            Navigator.of(context).push(
                              MaterialPageRoute<void>(
                                builder: (_) => WalletScreen(store: widget.store),
                              ),
                            );
                          },
                          child: Container(
                            padding: const EdgeInsets.symmetric(horizontal: 26, vertical: 12),
                            decoration: BoxDecoration(
                              gradient: const LinearGradient(
                                colors: [Color(0xFFFDF0B3), Color(0xFFE5B95C), Color(0xFFC59436)],
                              ),
                              borderRadius: BorderRadius.circular(99),
                            ),
                            child: const Text(
                              'Recharge',
                              style: TextStyle(
                                color: Color(0xFF281500),
                                fontWeight: FontWeight.w900,
                                fontSize: 14.5,
                              ),
                            ),
                          ),
                        ),
                      ],
                    ),
                  ),
                ],
              ),
            ),
          ),
        );
      },
    );
  }
}
