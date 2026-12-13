package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// =============================================================================
// PROCIRCUIT 26 — ESPORTS BROADCAST x PRO SPORTS MANAGER PALETTE
// Deep Graphite Charcoal foundation + Single Dominant Broadcast Gold accent.
// No neon clutter; clean secondary colors strictly for match/team statuses.
// =============================================================================

// Core Graphite Surfaces
val GraphiteBg = Color(0xFF0B0D11)
val GraphiteSurface = Color(0xFF12161E)
val GraphiteCard = Color(0xFF181D27)
val GraphiteElevated = Color(0xFF202634)
val GraphiteHigh = Color(0xFF283041)
val BroadcastBorder = Color(0xFF2D3546)
val GraphiteBorder = BroadcastBorder
val BroadcastHairline = Color(0xFF222836)

// Single Dominant Primary Accent — Broadcast Championship Gold
val BroadcastGold = Color(0xFFF5B700)
val BroadcastGoldBright = Color(0xFFFFCA28)
val BroadcastGoldSoft = Color(0xFF33280B)
val BroadcastGoldDarkInk = GraphiteBg

// Secondary Status & Broadcast Side Colors (restrained, functional)
val BroadcastGreen = Color(0xFF22C55E)
val BroadcastGreenSoft = Color(0xFF0E2B1B)

val BroadcastCtBlue = Color(0xFF38BDF8)
val BroadcastCtSoft = Color(0xFF10283B)

val BroadcastCrimson = Color(0xFFEF4444)
val BroadcastCrimsonSoft = Color(0xFF361518)

val BroadcastAmber = Color(0xFFF59E0B)

// Typography Neutrals
val TextPrimary = Color(0xFFF3F5F9)
val TextSecondary = Color(0xFF9CA3AF)
val TextMuted = Color(0xFF6B7280)

// Backward-compatible semantic aliases (remapped to the new Broadcast Graphite system)
val ObsidianBg = GraphiteBg
val NavySurface = GraphiteSurface
val SlateSurface = GraphiteCard
val SlateSurfaceElevated = GraphiteElevated
val SlateSurfaceHigh = GraphiteHigh
val BorderSubtle = BroadcastBorder

val ObsidianSurface = GraphiteSurface
val ObsidianCard = GraphiteCard
val CtBlue = BroadcastCtBlue

// Primary accent mapped to Broadcast Gold so legacy references adopt the new non-neon identity
val EsportsTeal = BroadcastGold
val EsportsTealBright = BroadcastGoldBright
val EsportsTealSoft = BroadcastGoldSoft

val FlowEmerald = BroadcastGreen
val FlowEmeraldSoft = BroadcastGreenSoft

val TacticalCyan = BroadcastCtBlue
val TacticalCyanSoft = BroadcastCtSoft

val MajorGold = BroadcastGold
val MajorGoldSoft = BroadcastGoldSoft
val MajorGoldBright = BroadcastGoldBright

val TerrorRed = BroadcastCrimson
val TerrorRedSoft = BroadcastCrimsonSoft
