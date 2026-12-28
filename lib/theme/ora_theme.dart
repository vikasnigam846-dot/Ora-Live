import 'package:flutter/material.dart';

Color ac(Color c, double opacity) =>
    c.withAlpha((opacity * 255).round().clamp(0, 255));

class OraColors {
  static const Color royalBg = Color(0xFF0E081D);
  static const Color royalCard = Color(0xFF1A1132);
  static const Color royalCardAlt = Color(0xFF231742);
  static const Color royalBorder = Color(0xFF392766);

  static const Color purple = Color(0xFF8B5CF6);
  static const Color deepPurple = Color(0xFF6D28D9);
  static const Color pink = Color(0xFFEC4899);
  static const Color gold = Color(0xFFF59E0B);
  static const Color goldLight = Color(0xFFFDE68A);
  static const Color rose = Color(0xFFF43F5E);
  static const Color sky = Color(0xFF38BDF8);

  static const LinearGradient brandGrad = LinearGradient(
    colors: [deepPurple, purple, pink],
    begin: Alignment.topLeft,
    end: Alignment.bottomRight,
  );

  static const LinearGradient goldGrad = LinearGradient(
    colors: [Color(0xFFD97706), Color(0xFFF59E0B), Color(0xFFFDE68A)],
    begin: Alignment.topLeft,
    end: Alignment.bottomRight,
  );

  static const LinearGradient luxuryHeroGrad = LinearGradient(
    colors: [Color(0xFF3B1378), Color(0xFF6D28D9), Color(0xFF9D174D)],
    begin: Alignment.topLeft,
    end: Alignment.bottomRight,
  );

  static const List<List<Color>> roomThemes = [
    [Color(0xFF0B0714), Color(0xFF190E30), Color(0xFF0A0612)],
    [Color(0xFF1D0D38), Color(0xFF4C1D95), Color(0xFF170B2B)],
    [Color(0xFF2D0A2E), Color(0xFF831843), Color(0xFF1B0721)],
    [Color(0xFF0F172A), Color(0xFF1E3A8A), Color(0xFF0B1120)],
    [Color(0xFF231608), Color(0xFF78350F), Color(0xFF140D05)],
    [Color(0xFF171321), Color(0xFF312E81), Color(0xFF1E1B4B)],
  ];

  static const List<String> roomThemeNames = [
    'Royal Obsidian',
    'Amethyst Velvet',
    'Rose Quartz',
    'Midnight Sapphire',
    'Imperial Gold',
    'Nebula Indigo',
  ];
}

class OraPalette {
  final bool dark;
  const OraPalette(this.dark);

  Color get bg => dark ? OraColors.royalBg : const Color(0xFFF6F2FF);
  Color get card => dark ? OraColors.royalCard : Colors.white;
  Color get cardAlt => dark ? OraColors.royalCardAlt : const Color(0xFFFAF7FF);
  Color get border => dark ? OraColors.royalBorder : const Color(0xFFE7DDF8);
  Color get borderStrong =>
      dark ? const Color(0xFF4D3686) : const Color(0xFFD5C4F2);
  Color get ink => dark ? const Color(0xFFF6F2FF) : const Color(0xFF1B1230);
  Color get muted => dark ? const Color(0xFFAFA4CE) : const Color(0xFF6B5E86);
  Color get pill => dark ? const Color(0xFF2A1D4D) : const Color(0xFFF1E9FF);
  Color get accent => dark ? const Color(0xFFC4B5FD) : OraColors.deepPurple;
}
