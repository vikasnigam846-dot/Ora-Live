import 'package:flutter/material.dart';

import '../models/ora_models.dart';
import '../state/ora_store.dart';

class WalletScreen extends StatefulWidget {
  final OraStore store;

  const WalletScreen({super.key, required this.store});

  @override
  State<WalletScreen> createState() => _WalletScreenState();
}

class _WalletScreenState extends State<WalletScreen> {
  int _tab = 0; // 0 = Recharge Coins, 1 = Exchange Coins
  RechargePack _selectedPack = OraStore.rechargePacks.first;
  final _exchangeCtrl = TextEditingController();

  @override
  void dispose() {
    _exchangeCtrl.dispose();
    super.dispose();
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

  void _toast(String msg) {
    ScaffoldMessenger.of(context).showSnackBar(
      SnackBar(content: Text(msg), duration: const Duration(seconds: 2)),
    );
  }

  void _confirmRecharge() {
    final pack = _selectedPack;
    showDialog<void>(
      context: context,
      builder: (ctx) => AlertDialog(
        backgroundColor: Colors.white,
        shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(22)),
        title: const Text(
          'GooglePay Recharge',
          style: TextStyle(color: Color(0xFF111827), fontWeight: FontWeight.w900),
        ),
        content: Text(
          '${_fmt(pack.coins)} Coins (${pack.priceInr}) add karein?\nIsse +${_fmt(pack.noblePoints)} Noble Points bhi milenge.',
          style: const TextStyle(color: Color(0xFF4B5563), fontSize: 13.5),
        ),
        actions: [
          TextButton(
            onPressed: () => Navigator.pop(ctx),
            child: const Text('Cancel', style: TextStyle(color: Color(0xFF6B7280))),
          ),
          ElevatedButton(
            onPressed: () async {
              Navigator.pop(ctx);
              await widget.store.rechargePack(pack);
              if (mounted) {
                _toast('🪙 ${_fmt(pack.coins)} Coins aur Noble Points add ho gaye!');
              }
            },
            style: ElevatedButton.styleFrom(
              backgroundColor: const Color(0xFF56440A),
              foregroundColor: Colors.white,
              shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(99)),
            ),
            child: const Text('Confirm Pay'),
          ),
        ],
      ),
    );
  }

  void _openHistorySheet() {
    showModalBottomSheet<void>(
      context: context,
      backgroundColor: Colors.white,
      shape: const RoundedRectangleBorder(
        borderRadius: BorderRadius.vertical(top: Radius.circular(24)),
      ),
      builder: (_) => Padding(
        padding: const EdgeInsets.fromLTRB(16, 16, 16, 28),
        child: Column(
          mainAxisSize: MainAxisSize.min,
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            const Text(
              'Coin & Crystal History',
              style: TextStyle(
                color: Color(0xFF111827),
                fontSize: 17,
                fontWeight: FontWeight.w900,
              ),
            ),
            const SizedBox(height: 12),
            if (widget.store.transactions.isEmpty)
              const Padding(
                padding: EdgeInsets.symmetric(vertical: 24),
                child: Text(
                  'Abhi koi transaction nahi hai.',
                  textAlign: TextAlign.center,
                  style: TextStyle(color: Color(0xFF6B7280)),
                ),
              )
            else
              Flexible(
                child: ListView.separated(
                  shrinkWrap: true,
                  itemCount: widget.store.transactions.length,
                  separatorBuilder: (_, __) => const Divider(height: 1),
                  itemBuilder: (_, i) {
                    final tx = widget.store.transactions[i];
                    final pos = tx.coinsDelta >= 0;
                    return ListTile(
                      dense: true,
                      title: Text(
                        tx.title,
                        style: const TextStyle(
                          color: Color(0xFF111827),
                          fontWeight: FontWeight.w700,
                          fontSize: 13,
                        ),
                      ),
                      trailing: Text(
                        '${pos ? '+' : ''}${_fmt(tx.coinsDelta)}',
                        style: TextStyle(
                          color: pos ? const Color(0xFF065F46) : const Color(0xFFDC2626),
                          fontWeight: FontWeight.w900,
                          fontSize: 13,
                        ),
                      ),
                    );
                  },
                ),
              ),
          ],
        ),
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    return AnimatedBuilder(
      animation: widget.store,
      builder: (_, __) {
        final user = widget.store.user;
        return Scaffold(
          backgroundColor: const Color(0xFFEBE8E1),
          body: SafeArea(
            child: Column(
              children: [
                // Header
                Container(
                  color: Colors.white,
                  padding: const EdgeInsets.symmetric(horizontal: 6, vertical: 8),
                  child: Row(
                    children: [
                      IconButton(
                        onPressed: () => Navigator.pop(context),
                        icon: const Icon(Icons.close_rounded, color: Color(0xFF1F2937)),
                      ),
                      const Expanded(
                        child: Text(
                          'My Wallet',
                          textAlign: TextAlign.center,
                          style: TextStyle(
                            color: Color(0xFF111827),
                            fontSize: 18,
                            fontWeight: FontWeight.w900,
                          ),
                        ),
                      ),
                      const SizedBox(width: 48),
                    ],
                  ),
                ),

                // Top Balance Cards & Recharge Event Banner
                Container(
                  color: const Color(0xFFF3EFE6),
                  padding: const EdgeInsets.fromLTRB(14, 10, 14, 10),
                  child: Column(
                    children: [
                      Row(
                        children: [
                          Expanded(
                            child: GestureDetector(
                              onTap: _openHistorySheet,
                              child: Container(
                                padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 10),
                                decoration: BoxDecoration(
                                  gradient: const LinearGradient(
                                    colors: [Color(0xFFB48A3E), Color(0xFF7D5C21)],
                                  ),
                                  borderRadius: BorderRadius.circular(14),
                                  border: Border.all(color: const Color(0xFFE5C158), width: 1.2),
                                ),
                                child: Column(
                                  crossAxisAlignment: CrossAxisAlignment.start,
                                  children: [
                                    const Text(
                                      'Coin Details >',
                                      style: TextStyle(color: Colors.white70, fontSize: 10.5),
                                    ),
                                    const SizedBox(height: 2),
                                    Text(
                                      '🪙 ${_fmt(user.coins)}',
                                      style: const TextStyle(
                                        color: Colors.white,
                                        fontWeight: FontWeight.w900,
                                        fontSize: 16,
                                      ),
                                    ),
                                  ],
                                ),
                              ),
                            ),
                          ),
                          const SizedBox(width: 10),
                          Expanded(
                            child: GestureDetector(
                              onTap: () => setState(() => _tab = 1),
                              child: Container(
                                padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 10),
                                decoration: BoxDecoration(
                                  gradient: const LinearGradient(
                                    colors: [Color(0xFF047857), Color(0xFF065F46)],
                                  ),
                                  borderRadius: BorderRadius.circular(14),
                                  border: Border.all(color: const Color(0xFF34D399), width: 1.2),
                                ),
                                child: Column(
                                  crossAxisAlignment: CrossAxisAlignment.start,
                                  children: [
                                    const Text(
                                      'Crystal Details >',
                                      style: TextStyle(color: Colors.white70, fontSize: 10.5),
                                    ),
                                    const SizedBox(height: 2),
                                    Text(
                                      '💎 ${_fmt(user.diamonds)}',
                                      style: const TextStyle(
                                        color: Color(0xFFFDE68A),
                                        fontWeight: FontWeight.w900,
                                        fontSize: 16,
                                      ),
                                    ),
                                  ],
                                ),
                              ),
                            ),
                          ),
                        ],
                      ),
                      const SizedBox(height: 10),
                      Container(
                        padding: const EdgeInsets.symmetric(horizontal: 14, vertical: 11),
                        decoration: BoxDecoration(
                          gradient: const LinearGradient(
                            colors: [Color(0xFF1F2E22), Color(0xFF0E442F), Color(0xFF533E16)],
                          ),
                          borderRadius: BorderRadius.circular(14),
                          border: Border.all(color: const Color(0xFFD4AF37), width: 1.2),
                        ),
                        child: Row(
                          children: [
                            const Icon(Icons.emoji_events_rounded, color: Color(0xFFFCD34D), size: 32),
                            const SizedBox(width: 10),
                            Expanded(
                              child: Column(
                                crossAxisAlignment: CrossAxisAlignment.start,
                                children: [
                                  const Text(
                                    'Recharge Event',
                                    style: TextStyle(
                                      color: Color(0xFFFDE68A),
                                      fontWeight: FontWeight.w900,
                                      fontSize: 15,
                                    ),
                                  ),
                                  Text(
                                    'Recharge coins to unlock Noble VIP1–VIP7 (${_fmt(user.noblePoints)} pts)',
                                    style: const TextStyle(color: Colors.white70, fontSize: 11),
                                  ),
                                ],
                              ),
                            ),
                          ],
                        ),
                      ),
                    ],
                  ),
                ),

                // Tabs Row: Recharge Coins | Exchange Coins | ?
                Container(
                  color: const Color(0xFFDFDCD3),
                  padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 10),
                  child: Row(
                    children: [
                      Expanded(
                        child: GestureDetector(
                          onTap: () => setState(() => _tab = 0),
                          child: Column(
                            children: [
                              Text(
                                'Recharge Coins',
                                style: TextStyle(
                                  color: _tab == 0 ? const Color(0xFF111827) : const Color(0xFF6B7280),
                                  fontWeight: FontWeight.w900,
                                  fontSize: 15,
                                ),
                              ),
                              if (_tab == 0) ...[
                                const SizedBox(height: 3),
                                Container(
                                  width: 44,
                                  height: 3,
                                  decoration: BoxDecoration(
                                    color: const Color(0xFFEAB308),
                                    borderRadius: BorderRadius.circular(99),
                                  ),
                                ),
                              ],
                            ],
                          ),
                        ),
                      ),
                      Expanded(
                        child: GestureDetector(
                          onTap: () => setState(() => _tab = 1),
                          child: Column(
                            children: [
                              Text(
                                'Exchange Coins',
                                style: TextStyle(
                                  color: _tab == 1 ? const Color(0xFF111827) : const Color(0xFF6B7280),
                                  fontWeight: FontWeight.w900,
                                  fontSize: 15,
                                ),
                              ),
                              if (_tab == 1) ...[
                                const SizedBox(height: 3),
                                Container(
                                  width: 44,
                                  height: 3,
                                  decoration: BoxDecoration(
                                    color: const Color(0xFFEAB308),
                                    borderRadius: BorderRadius.circular(99),
                                  ),
                                ),
                              ],
                            ],
                          ),
                        ),
                      ),
                      IconButton(
                        onPressed: _openHistorySheet,
                        constraints: const BoxConstraints(),
                        padding: EdgeInsets.zero,
                        icon: const Icon(Icons.help_outline_rounded, color: Color(0xFF4B5563), size: 20),
                      ),
                    ],
                  ),
                ),

                // White Sheet Container
                Expanded(
                  child: Container(
                    width: double.infinity,
                    decoration: const BoxDecoration(
                      color: Colors.white,
                      borderRadius: BorderRadius.vertical(top: Radius.circular(22)),
                    ),
                    child: _tab == 0
                        ? Column(
                            children: [
                              const Padding(
                                padding: EdgeInsets.fromLTRB(16, 16, 16, 8),
                                child: Column(
                                  children: [
                                    Text(
                                      'GooglePay',
                                      style: TextStyle(
                                        color: Color(0xFF111827),
                                        fontSize: 18,
                                        fontWeight: FontWeight.w900,
                                      ),
                                    ),
                                    SizedBox(height: 6),
                                    Text(
                                      'The actual payment amount may fluctuate and will be based on the final amount paid',
                                      textAlign: TextAlign.center,
                                      style: TextStyle(
                                        color: Color(0xFF6B7280),
                                        fontSize: 12,
                                        height: 1.35,
                                      ),
                                    ),
                                  ],
                                ),
                              ),
                              Expanded(
                                child: GridView.builder(
                                  padding: const EdgeInsets.fromLTRB(14, 8, 14, 12),
                                  itemCount: OraStore.rechargePacks.length,
                                  gridDelegate: const SliverGridDelegateWithFixedCrossAxisCount(
                                    crossAxisCount: 3,
                                    mainAxisSpacing: 10,
                                    crossAxisSpacing: 10,
                                    childAspectRatio: 0.9,
                                  ),
                                  itemBuilder: (_, i) {
                                    final pack = OraStore.rechargePacks[i];
                                    final sel = _selectedPack.id == pack.id;
                                    return GestureDetector(
                                      onTap: () => setState(() => _selectedPack = pack),
                                      child: Container(
                                        clipBehavior: Clip.antiAlias,
                                        decoration: BoxDecoration(
                                          color: const Color(0xFFFAF5EC),
                                          borderRadius: BorderRadius.circular(14),
                                          border: Border.all(
                                            color: sel ? const Color(0xFFB48A3E) : const Color(0xFFF3E4C6),
                                            width: sel ? 2 : 1,
                                          ),
                                        ),
                                        child: Column(
                                          children: [
                                            const Expanded(
                                              child: Center(
                                                child: Icon(
                                                  Icons.monetization_on_rounded,
                                                  color: Color(0xFFF59E0B),
                                                  size: 36,
                                                ),
                                              ),
                                            ),
                                            Text(
                                              '${pack.coins}',
                                              style: const TextStyle(
                                                color: Color(0xFF6B4212),
                                                fontWeight: FontWeight.w900,
                                                fontSize: 14,
                                              ),
                                            ),
                                            const SizedBox(height: 6),
                                            Container(
                                              width: double.infinity,
                                              padding: const EdgeInsets.symmetric(vertical: 5),
                                              color: const Color(0xFFFCE298),
                                              alignment: Alignment.center,
                                              child: Text(
                                                pack.priceInr,
                                                style: const TextStyle(
                                                  color: Color(0xFF1F2937),
                                                  fontWeight: FontWeight.w800,
                                                  fontSize: 11.5,
                                                ),
                                              ),
                                            ),
                                          ],
                                        ),
                                      ),
                                    );
                                  },
                                ),
                              ),
                              Container(
                                padding: const EdgeInsets.fromLTRB(16, 10, 16, 16),
                                decoration: const BoxDecoration(
                                  color: Colors.white,
                                  border: Border(top: BorderSide(color: Color(0xFFE5E7EB))),
                                ),
                                child: Row(
                                  children: [
                                    const Icon(
                                      Icons.monetization_on_rounded,
                                      color: Color(0xFFF59E0B),
                                      size: 24,
                                    ),
                                    const SizedBox(width: 6),
                                    Text(
                                      '${_selectedPack.coins}',
                                      style: const TextStyle(
                                        color: Color(0xFF6B4212),
                                        fontWeight: FontWeight.w900,
                                        fontSize: 17,
                                      ),
                                    ),
                                    const Spacer(),
                                    ElevatedButton(
                                      onPressed: _confirmRecharge,
                                      style: ElevatedButton.styleFrom(
                                        backgroundColor: const Color(0xFF56440A),
                                        foregroundColor: Colors.white,
                                        padding: const EdgeInsets.symmetric(
                                          horizontal: 30,
                                          vertical: 12,
                                        ),
                                        shape: RoundedRectangleBorder(
                                          borderRadius: BorderRadius.circular(99),
                                        ),
                                      ),
                                      child: const Text(
                                        'Recharge',
                                        style: TextStyle(
                                          fontWeight: FontWeight.w900,
                                          fontSize: 15,
                                        ),
                                      ),
                                    ),
                                  ],
                                ),
                              ),
                            ],
                          )
                        : Padding(
                            padding: const EdgeInsets.all(20),
                            child: Column(
                              crossAxisAlignment: CrossAxisAlignment.stretch,
                              children: [
                                Container(
                                  padding: const EdgeInsets.all(16),
                                  decoration: BoxDecoration(
                                    color: const Color(0xFFFAF5EC),
                                    borderRadius: BorderRadius.circular(16),
                                    border: Border.all(color: const Color(0xFFF3E4C6)),
                                  ),
                                  child: Column(
                                    crossAxisAlignment: CrossAxisAlignment.start,
                                    children: [
                                      const Text(
                                        'Crystals -> Coins Exchange (1:1)',
                                        style: TextStyle(
                                          color: Color(0xFF111827),
                                          fontWeight: FontWeight.w900,
                                          fontSize: 15.5,
                                        ),
                                      ),
                                      const SizedBox(height: 6),
                                      Text(
                                        'Available Crystals: 💎 ${_fmt(user.diamonds)}',
                                        style: const TextStyle(
                                          color: Color(0xFF065F46),
                                          fontWeight: FontWeight.w800,
                                        ),
                                      ),
                                    ],
                                  ),
                                ),
                                const SizedBox(height: 16),
                                TextField(
                                  controller: _exchangeCtrl,
                                  keyboardType: TextInputType.number,
                                  style: const TextStyle(color: Color(0xFF111827)),
                                  decoration: InputDecoration(
                                    labelText: 'Crystals amount daalein',
                                    border: OutlineInputBorder(
                                      borderRadius: BorderRadius.circular(14),
                                    ),
                                  ),
                                ),
                                const SizedBox(height: 14),
                                ElevatedButton(
                                  onPressed: () async {
                                    final amt = int.tryParse(_exchangeCtrl.text.trim()) ?? 0;
                                    final err = await widget.store.exchangeDiamondsToCoins(amt);
                                    if (err != null) {
                                      _toast(err);
                                    } else {
                                      _exchangeCtrl.clear();
                                      _toast('💎 $amt Crystals -> 🪙 $amt Coins exchange ho gaye!');
                                    }
                                  },
                                  style: ElevatedButton.styleFrom(
                                    backgroundColor: const Color(0xFF56440A),
                                    foregroundColor: Colors.white,
                                    padding: const EdgeInsets.symmetric(vertical: 14),
                                    shape: RoundedRectangleBorder(
                                      borderRadius: BorderRadius.circular(99),
                                    ),
                                  ),
                                  child: const Text(
                                    'Exchange to Coins',
                                    style: TextStyle(fontWeight: FontWeight.w900, fontSize: 15),
                                  ),
                                ),
                              ],
                            ),
                          ),
                  ),
                ),
              ],
            ),
          ),
        );
      },
    );
  }
}
