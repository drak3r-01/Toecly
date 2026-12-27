package com.toecly.ui.designsystem

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/** Every color of the app. Screens read them from [ToeclyTheme.colors], never as literals. */
@Immutable
data class ToeclyColors(
    /** App background. */
    val page: Color,
    /** Cards, answer rows, navigation bar. */
    val card: Color,
    /** Progress tracks, letter tiles, secondary buttons. */
    val muted: Color,
    /** Main text, selected answer. */
    val ink: Color,
    /** Secondary text. */
    val soft: Color,
    /** Decorative outlines only (below 3:1). */
    val line: Color,
    /** Main button, empty blank, flag dot. */
    val action: Color,
    /** Text on [action]: 20 sp display font or larger. */
    val onAction: Color,
    /** Progress fills, answered cells, chameleon green. Never text. */
    val fill: Color,
    /** Green text and icons. */
    val brandText: Color,
    /** Selected tab, chip or checkbox; next score step. */
    val select: Color,
    /** Content on [select]. */
    val onSelect: Color,
    /** Header behind the score, splash. */
    val jungle: Color,
    /** Decorative leaves on [jungle]. */
    val leaf: Color,
    /** Front leaves on [jungle]. */
    val leafHigh: Color,
    /** Main text on [jungle]. */
    val onJungle: Color,
    /** Secondary text on [jungle]. */
    val onJungleSoft: Color,
    /** Right answer. */
    val ok: Color,
    /** Content on [ok]. */
    val onOk: Color,
    /** Right-answer text on [card]. */
    val okStrong: Color,
    /** Wrong answer. */
    val bad: Color,
    /** Content on [bad]. */
    val onBad: Color,
    /** Wrong-answer tile, and error text on [card]. */
    val badStrong: Color,
    /** Word cards, timer. */
    val tip: Color,
    /** Content on [tip]. */
    val onTip: Color,
)

val LightToeclyColors = ToeclyColors(
    page = Color(0xFFE4F7EC),
    card = Color(0xFFFFFFFF),
    muted = Color(0xFFD2EEDF),
    ink = Color(0xFF08332D),
    soft = Color(0xFF3F665D),
    line = Color(0xFFA9CFBE),
    action = Color(0xFFF0337A),
    onAction = Color(0xFFFFFFFF),
    fill = Color(0xFF1FC98B),
    brandText = Color(0xFF0B6B55),
    select = Color(0xFFC9F24B),
    onSelect = Color(0xFF08332D),
    jungle = Color(0xFF08332D),
    leaf = Color(0xFF0F5A4B),
    leafHigh = Color(0xFF13705C),
    onJungle = Color(0xFFFFFFFF),
    onJungleSoft = Color(0xFFC4EADD),
    ok = Color(0xFFC9F24B),
    onOk = Color(0xFF22330A),
    okStrong = Color(0xFF4E7A00),
    bad = Color(0xFFFFD3C7),
    onBad = Color(0xFF6E1C0A),
    badStrong = Color(0xFFC93E1F),
    tip = Color(0xFFFFE0EB),
    onTip = Color(0xFF8E1748),
)

val DarkToeclyColors = ToeclyColors(
    page = Color(0xFF06251F),
    card = Color(0xFF0D3D34),
    muted = Color(0xFF175549),
    ink = Color(0xFFEBFBF4),
    soft = Color(0xFFA5D0C2),
    line = Color(0xFF33705F),
    action = Color(0xFFFF5C96),
    onAction = Color(0xFF2E0517),
    fill = Color(0xFF1FC98B),
    brandText = Color(0xFF6FE3B8),
    select = Color(0xFFC9F24B),
    onSelect = Color(0xFF08332D),
    jungle = Color(0xFF06251F),
    leaf = Color(0xFF0B3C33),
    leafHigh = Color(0xFF0F4E42),
    onJungle = Color(0xFFFFFFFF),
    onJungleSoft = Color(0xFFC4EADD),
    ok = Color(0xFFC9F24B),
    onOk = Color(0xFF22330A),
    okStrong = Color(0xFFC9F24B),
    bad = Color(0xFF6B2415),
    onBad = Color(0xFFFFD9CF),
    badStrong = Color(0xFFFF9A82),
    tip = Color(0xFF571C36),
    onTip = Color(0xFFFFD0E0),
)

/** The branch the chameleon walks on: score, progress bars, empty states. Same in both themes. */
val BranchColor = Color(0xFF8A5638)
