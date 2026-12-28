import 'package:flutter/material.dart';

import '../state/ora_store.dart';
import '../theme/ora_theme.dart';

class SplashAuthScreen extends StatefulWidget {
  final OraStore store;

  const SplashAuthScreen({super.key, required this.store});

  @override
  State<SplashAuthScreen> createState() => _SplashAuthScreenState();
}

class _SplashAuthScreenState extends State<SplashAuthScreen> {
  bool _isSignUp = false;
  bool _obscure = true;
  final _nameCtrl = TextEditingController();
  final _emailCtrl = TextEditingController();
  final _passCtrl = TextEditingController();
  String _error = '';

  @override
  void dispose() {
    _nameCtrl.dispose();
    _emailCtrl.dispose();
    _passCtrl.dispose();
    super.dispose();
  }

  void _showError(String err) {
    if (!mounted) return;
    setState(() => _error = err);
    ScaffoldMessenger.of(context)
      ..hideCurrentSnackBar()
      ..showSnackBar(
        SnackBar(
          content: Text(err),
          backgroundColor: OraColors.rose,
          duration: const Duration(seconds: 4),
        ),
      );
  }

  Future<void> _submitEmail() async {
    if (widget.store.authBusy) return;
    final email = _emailCtrl.text.trim();
    final pass = _passCtrl.text;
    final name = _nameCtrl.text.trim();
    if (email.isEmpty || !email.contains('@')) {
      _showError('Sahi email address daalein.');
      return;
    }
    if (pass.length < 6) {
      _showError('Password kam se kam 6 akshar ka ho.');
      return;
    }
    if (_isSignUp && name.isEmpty) {
      _showError('Apna naam likhein.');
      return;
    }
    setState(() => _error = '');
    final err = _isSignUp
        ? await widget.store.signUpWithEmail(
            name: name,
            email: email,
            password: pass,
          )
        : await widget.store.signInWithEmail(
            email: email,
            password: pass,
          );
    if (err != null && mounted) {
      _showError(err);
    }
  }

  Future<void> _googleSignIn() async {
    if (widget.store.authBusy) return;
    setState(() => _error = '');
    final err = await widget.store.signInWithGoogle();
    if (err != null && mounted) {
      _showError(err);
    }
  }

  void _forgotPassword() {
    final pal = OraPalette(widget.store.isDark);
    final resetCtrl = TextEditingController(text: _emailCtrl.text.trim());
    String msg = '';
    showDialog<void>(
      context: context,
      builder: (ctx) => StatefulBuilder(
        builder: (ctx, setS) => AlertDialog(
          backgroundColor: pal.card,
          shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(22)),
          title: Text(
            'Password Reset',
            style: TextStyle(color: pal.ink, fontWeight: FontWeight.w900),
          ),
          content: Column(
            mainAxisSize: MainAxisSize.min,
            children: [
              Text(
                'Apna registered email daalein — reset link bhej diya jayega.',
                style: TextStyle(color: pal.muted, fontSize: 13),
              ),
              const SizedBox(height: 12),
              TextField(
                controller: resetCtrl,
                keyboardType: TextInputType.emailAddress,
                style: TextStyle(color: pal.ink),
                decoration: InputDecoration(
                  hintText: 'you@example.com',
                  hintStyle: TextStyle(color: pal.muted),
                  filled: true,
                  fillColor: pal.cardAlt,
                  border: OutlineInputBorder(
                    borderRadius: BorderRadius.circular(14),
                  ),
                ),
              ),
              if (msg.isNotEmpty) ...[
                const SizedBox(height: 8),
                Text(
                  msg,
                  style: const TextStyle(color: OraColors.rose, fontSize: 12),
                ),
              ],
            ],
          ),
          actions: [
            TextButton(
              onPressed: () => Navigator.pop(ctx),
              child: Text('Cancel', style: TextStyle(color: pal.muted)),
            ),
            ElevatedButton(
              onPressed: () async {
                final err = await widget.store.sendPasswordReset(resetCtrl.text);
                if (err == null) {
                  if (ctx.mounted) Navigator.pop(ctx);
                  if (mounted) {
                    ScaffoldMessenger.of(context).showSnackBar(
                      const SnackBar(
                        content: Text('Password reset email bhej diya gaya!'),
                      ),
                    );
                  }
                } else {
                  setS(() => msg = err);
                }
              },
              style: ElevatedButton.styleFrom(
                backgroundColor: OraColors.purple,
                foregroundColor: Colors.white,
              ),
              child: const Text('Send Link'),
            ),
          ],
        ),
      ),
    );
  }

  void _showPolicy(String title, String body) {
    final pal = OraPalette(widget.store.isDark);
    showModalBottomSheet<void>(
      context: context,
      backgroundColor: pal.card,
      shape: const RoundedRectangleBorder(
        borderRadius: BorderRadius.vertical(top: Radius.circular(26)),
      ),
      builder: (_) => Padding(
        padding: const EdgeInsets.fromLTRB(20, 16, 20, 28),
        child: Column(
          mainAxisSize: MainAxisSize.min,
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Center(
              child: Container(
                width: 44,
                height: 4,
                decoration: BoxDecoration(
                  color: pal.borderStrong,
                  borderRadius: BorderRadius.circular(99),
                ),
              ),
            ),
            const SizedBox(height: 14),
            Text(
              title,
              style: TextStyle(
                color: pal.ink,
                fontSize: 18,
                fontWeight: FontWeight.w900,
              ),
            ),
            const SizedBox(height: 10),
            Text(
              body,
              style: TextStyle(color: pal.muted, fontSize: 14, height: 1.45),
            ),
            const SizedBox(height: 18),
            SizedBox(
              width: double.infinity,
              child: ElevatedButton(
                onPressed: () => Navigator.pop(context),
                style: ElevatedButton.styleFrom(
                  backgroundColor: OraColors.purple,
                  foregroundColor: Colors.white,
                  shape: RoundedRectangleBorder(
                    borderRadius: BorderRadius.circular(14),
                  ),
                ),
                child: const Text('Samajh Gaya'),
              ),
            ),
          ],
        ),
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    final pal = OraPalette(widget.store.isDark);

    return Scaffold(
      body: Container(
        decoration: const BoxDecoration(
          gradient: LinearGradient(
            colors: [Color(0xFF130826), Color(0xFF2E125E), Color(0xFF15092A)],
            begin: Alignment.topLeft,
            end: Alignment.bottomRight,
          ),
        ),
        child: SafeArea(
          child: SingleChildScrollView(
            padding: const EdgeInsets.symmetric(horizontal: 18, vertical: 20),
            child: Column(
              children: [
                const SizedBox(height: 8),
                Container(
                  width: 118,
                  height: 118,
                  padding: const EdgeInsets.all(6),
                  decoration: BoxDecoration(
                    shape: BoxShape.circle,
                    color: ac(Colors.white, 0.08),
                    border: Border.all(
                      color: ac(OraColors.goldLight, 0.6),
                      width: 2,
                    ),
                    boxShadow: [
                      BoxShadow(
                        color: ac(OraColors.gold, 0.25),
                        blurRadius: 28,
                      ),
                    ],
                  ),
                  child: ClipOval(
                    child: Image.asset(
                      'assets/images/ora_logo.png',
                      fit: BoxFit.cover,
                    ),
                  ),
                ),
                const SizedBox(height: 12),
                ShaderMask(
                  shaderCallback: (r) => OraColors.goldGrad.createShader(r),
                  child: const Text(
                    'Ora Live',
                    style: TextStyle(
                      fontSize: 34,
                      fontWeight: FontWeight.w900,
                      color: Colors.white,
                      letterSpacing: 1.2,
                    ),
                  ),
                ),
                const SizedBox(height: 4),
                Text(
                  'Group Voice Rooms · Dosti · Mehfil',
                  style: TextStyle(
                    color: ac(Colors.white, 0.78),
                    fontSize: 13.5,
                    fontWeight: FontWeight.w600,
                  ),
                ),
                const SizedBox(height: 8),
                Container(
                  padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 4),
                  decoration: BoxDecoration(
                    color: ac(Colors.white, 0.08),
                    borderRadius: BorderRadius.circular(99),
                    border: Border.all(
                      color: widget.store.firebaseReady
                          ? ac(OraColors.goldLight, 0.55)
                          : ac(Colors.white, 0.18),
                    ),
                  ),
                  child: Text(
                    widget.store.firebaseReady
                        ? 'Firebase Auth Active'
                        : 'Firebase Setup Pending (Preview Auth)',
                    style: TextStyle(
                      color: widget.store.firebaseReady
                          ? OraColors.goldLight
                          : ac(Colors.white, 0.72),
                      fontSize: 11,
                      fontWeight: FontWeight.w700,
                    ),
                  ),
                ),
                if (!widget.store.firebaseReady &&
                    widget.store.firebaseInitError != null) ...[
                  const SizedBox(height: 6),
                  Text(
                    widget.store.firebaseInitError!,
                    textAlign: TextAlign.center,
                    maxLines: 2,
                    overflow: TextOverflow.ellipsis,
                    style: TextStyle(
                      color: ac(OraColors.rose, 0.9),
                      fontSize: 10.5,
                      fontWeight: FontWeight.w600,
                    ),
                  ),
                ],
                const SizedBox(height: 16),
                Container(
                  padding: const EdgeInsets.all(18),
                  decoration: BoxDecoration(
                    color: pal.card,
                    borderRadius: BorderRadius.circular(28),
                    border: Border.all(color: pal.border),
                    boxShadow: [
                      BoxShadow(
                        color: ac(Colors.black, 0.32),
                        blurRadius: 28,
                        offset: const Offset(0, 12),
                      ),
                    ],
                  ),
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.stretch,
                    children: [
                      Container(
                        padding: const EdgeInsets.all(4),
                        decoration: BoxDecoration(
                          color: pal.pill,
                          borderRadius: BorderRadius.circular(99),
                        ),
                        child: Row(
                          children: [
                            Expanded(
                              child: _TabPill(
                                label: 'Log In',
                                selected: !_isSignUp,
                                onTap: () => setState(() {
                                  _isSignUp = false;
                                  _error = '';
                                }),
                                pal: pal,
                              ),
                            ),
                            Expanded(
                              child: _TabPill(
                                label: 'Sign Up',
                                selected: _isSignUp,
                                onTap: () => setState(() {
                                  _isSignUp = true;
                                  _error = '';
                                }),
                                pal: pal,
                              ),
                            ),
                          ],
                        ),
                      ),
                      const SizedBox(height: 16),
                      if (_isSignUp) ...[
                        _InputBox(
                          controller: _nameCtrl,
                          hint: 'Aapka Naam',
                          icon: Icons.person_rounded,
                          pal: pal,
                        ),
                        const SizedBox(height: 10),
                      ],
                      _InputBox(
                        controller: _emailCtrl,
                        hint: 'you@example.com',
                        icon: Icons.email_rounded,
                        keyboardType: TextInputType.emailAddress,
                        pal: pal,
                      ),
                      const SizedBox(height: 10),
                      _InputBox(
                        controller: _passCtrl,
                        hint: 'Password',
                        icon: Icons.lock_rounded,
                        obscure: _obscure,
                        pal: pal,
                        suffix: IconButton(
                          onPressed: () => setState(() => _obscure = !_obscure),
                          icon: Icon(
                            _obscure
                                ? Icons.visibility_rounded
                                : Icons.visibility_off_rounded,
                            color: pal.muted,
                            size: 20,
                          ),
                        ),
                      ),
                      if (!_isSignUp)
                        Align(
                          alignment: Alignment.centerRight,
                          child: TextButton(
                            onPressed: _forgotPassword,
                            child: Text(
                              'Forgot password?',
                              style: TextStyle(
                                color: pal.accent,
                                fontSize: 12.5,
                                fontWeight: FontWeight.w800,
                              ),
                            ),
                          ),
                        ),
                      if (_error.isNotEmpty) ...[
                        const SizedBox(height: 8),
                        Container(
                          padding: const EdgeInsets.symmetric(
                            horizontal: 12,
                            vertical: 10,
                          ),
                          decoration: BoxDecoration(
                            color: ac(OraColors.rose, 0.14),
                            borderRadius: BorderRadius.circular(14),
                            border: Border.all(color: ac(OraColors.rose, 0.5)),
                          ),
                          child: Row(
                            children: [
                              const Icon(
                                Icons.error_outline_rounded,
                                color: OraColors.rose,
                                size: 18,
                              ),
                              const SizedBox(width: 8),
                              Expanded(
                                child: Text(
                                  _error,
                                  style: const TextStyle(
                                    color: OraColors.rose,
                                    fontWeight: FontWeight.w700,
                                    fontSize: 12.5,
                                  ),
                                ),
                              ),
                            ],
                          ),
                        ),
                      ],
                      const SizedBox(height: 12),
                      GestureDetector(
                        onTap: widget.store.authBusy ? null : _submitEmail,
                        child: Container(
                          height: 50,
                          decoration: BoxDecoration(
                            gradient: OraColors.brandGrad,
                            borderRadius: BorderRadius.circular(18),
                            boxShadow: [
                              BoxShadow(
                                color: ac(OraColors.purple, 0.35),
                                blurRadius: 14,
                                offset: const Offset(0, 6),
                              ),
                            ],
                          ),
                          alignment: Alignment.center,
                          child: widget.store.authBusy
                              ? const SizedBox(
                                  width: 22,
                                  height: 22,
                                  child: CircularProgressIndicator(
                                    color: Colors.white,
                                    strokeWidth: 2.5,
                                  ),
                                )
                              : Text(
                                  _isSignUp ? 'Create Account' : 'Log In',
                                  style: const TextStyle(
                                    color: Colors.white,
                                    fontWeight: FontWeight.w800,
                                    fontSize: 15.5,
                                  ),
                                ),
                        ),
                      ),
                      const SizedBox(height: 14),
                      Row(
                        children: [
                          Expanded(child: Divider(color: pal.border)),
                          Padding(
                            padding: const EdgeInsets.symmetric(horizontal: 10),
                            child: Text(
                              'YA',
                              style: TextStyle(
                                color: pal.muted,
                                fontWeight: FontWeight.w700,
                                fontSize: 12,
                              ),
                            ),
                          ),
                          Expanded(child: Divider(color: pal.border)),
                        ],
                      ),
                      const SizedBox(height: 14),
                      OutlinedButton.icon(
                        key: const Key('google_signin_btn'),
                        onPressed: _googleSignIn,
                        style: OutlinedButton.styleFrom(
                          padding: const EdgeInsets.symmetric(vertical: 14),
                          backgroundColor: pal.cardAlt,
                          foregroundColor: pal.ink,
                          side: BorderSide(color: pal.borderStrong),
                          shape: RoundedRectangleBorder(
                            borderRadius: BorderRadius.circular(18),
                          ),
                        ),
                        icon: Container(
                          width: 24,
                          height: 24,
                          decoration: const BoxDecoration(
                            shape: BoxShape.circle,
                            color: Colors.white,
                          ),
                          alignment: Alignment.center,
                          child: const Text(
                            'G',
                            style: TextStyle(
                              color: Color(0xFF4285F4),
                              fontWeight: FontWeight.w900,
                              fontSize: 15,
                            ),
                          ),
                        ),
                        label: const Text(
                          'Continue with Google',
                          style: TextStyle(fontWeight: FontWeight.w800),
                        ),
                      ),
                      const SizedBox(height: 12),
                      Wrap(
                        alignment: WrapAlignment.center,
                        children: [
                          TextButton(
                            onPressed: () => _showPolicy(
                              'Terms of Service',
                              'Ora Live ek social group voice chat platform hai. Sabhi users ke saath pyaar aur izzat se pesh aayein.',
                            ),
                            child: Text(
                              'Terms',
                              style: TextStyle(color: pal.accent, fontSize: 12),
                            ),
                          ),
                          TextButton(
                            onPressed: () => _showPolicy(
                              'Privacy Policy',
                              'Aapki profile photo, naam aur room preferences is device par securely save hote hain.',
                            ),
                            child: Text(
                              'Privacy Policy',
                              style: TextStyle(color: pal.accent, fontSize: 12),
                            ),
                          ),
                        ],
                      ),
                    ],
                  ),
                ),
              ],
            ),
          ),
        ),
      ),
    );
  }
}

class _TabPill extends StatelessWidget {
  final String label;
  final bool selected;
  final VoidCallback onTap;
  final OraPalette pal;

  const _TabPill({
    required this.label,
    required this.selected,
    required this.onTap,
    required this.pal,
  });

  @override
  Widget build(BuildContext context) {
    return GestureDetector(
      onTap: onTap,
      child: AnimatedContainer(
        duration: const Duration(milliseconds: 200),
        padding: const EdgeInsets.symmetric(vertical: 11),
        decoration: BoxDecoration(
          gradient: selected ? OraColors.brandGrad : null,
          borderRadius: BorderRadius.circular(99),
        ),
        alignment: Alignment.center,
        child: Text(
          label,
          style: TextStyle(
            color: selected ? Colors.white : pal.muted,
            fontWeight: FontWeight.w800,
            fontSize: 13.5,
          ),
        ),
      ),
    );
  }
}

class _InputBox extends StatelessWidget {
  final TextEditingController controller;
  final String hint;
  final IconData icon;
  final bool obscure;
  final TextInputType? keyboardType;
  final Widget? suffix;
  final OraPalette pal;

  const _InputBox({
    required this.controller,
    required this.hint,
    required this.icon,
    required this.pal,
    this.obscure = false,
    this.keyboardType,
    this.suffix,
  });

  @override
  Widget build(BuildContext context) {
    return Container(
      decoration: BoxDecoration(
        color: pal.cardAlt,
        borderRadius: BorderRadius.circular(16),
        border: Border.all(color: pal.borderStrong),
      ),
      child: TextField(
        controller: controller,
        obscureText: obscure,
        keyboardType: keyboardType,
        style: TextStyle(color: pal.ink, fontWeight: FontWeight.w600),
        decoration: InputDecoration(
          prefixIcon: Icon(icon, color: pal.accent, size: 20),
          suffixIcon: suffix,
          hintText: hint,
          hintStyle: TextStyle(color: pal.muted),
          border: InputBorder.none,
          contentPadding:
              const EdgeInsets.symmetric(horizontal: 14, vertical: 15),
        ),
      ),
    );
  }
}
