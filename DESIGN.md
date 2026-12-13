---
name: OtoNota
description: Motorcycle repair shop POS — receipt printing, catalog, and revenue history for Android
colors:
  ink: "#0F172A"
  ink-muted: "#334155"
  canvas: "#F8FAFC"
  surface: "#FFFFFF"
  surface-variant: "#F1F5F9"
  outline: "#CBD5E1"
  outline-soft: "#E2E8F0"
  amber: "#D97706"
  amber-light: "#FEF3C7"
  amber-dark: "#78350F"
  green-action: "#15803D"
  green-light: "#DCFCE7"
  green-dark: "#14532D"
  alert-red: "#DC2626"
  alert-red-light: "#FEE2E2"
typography:
  display:
    fontFamily: "Roboto, sans-serif"
    fontSize: "32sp"
    fontWeight: 900
    lineHeight: 1.1
    letterSpacing: "-0.5"
  headline:
    fontFamily: "Roboto, sans-serif"
    fontSize: "28sp"
    fontWeight: 900
    lineHeight: 1.15
    letterSpacing: "0.5"
  title:
    fontFamily: "Roboto, sans-serif"
    fontSize: "22sp"
    fontWeight: 800
    lineHeight: 1.2
    letterSpacing: "-0.2"
  body:
    fontFamily: "Roboto, sans-serif"
    fontSize: "17sp"
    fontWeight: 700
    lineHeight: 1.35
  label:
    fontFamily: "Roboto, sans-serif"
    fontSize: "15sp"
    fontWeight: 900
    letterSpacing: "0.5"
rounded:
  xs: "8px"
  sm: "12px"
  md: "16px"
  lg: "20px"
  xl: "24px"
spacing:
  xs: "6px"
  sm: "10px"
  md: "16px"
  lg: "20px"
  xl: "24px"
components:
  button-primary:
    backgroundColor: "{colors.ink}"
    textColor: "{colors.surface}"
    rounded: "{rounded.md}"
    padding: "14px 20px"
    height: "64px"
  button-primary-hover:
    backgroundColor: "#020617"
  button-action-print:
    backgroundColor: "{colors.green-action}"
    textColor: "{colors.surface}"
    rounded: "{rounded.md}"
    height: "64px"
  button-outlined:
    backgroundColor: "{colors.surface}"
    textColor: "{colors.ink}"
    rounded: "{rounded.md}"
    height: "58px"
  service-tile:
    backgroundColor: "{colors.surface}"
    rounded: "{rounded.md}"
    padding: "8px 12px"
    height: "96px"
  input-field:
    backgroundColor: "{colors.canvas}"
    rounded: "{rounded.md}"
    padding: "16px 18px"
    height: "56px"
  input-field-focused:
    backgroundColor: "{colors.canvas}"
    rounded: "{rounded.md}"
  receipt-card:
    backgroundColor: "{colors.surface}"
    rounded: "{rounded.xl}"
    padding: "16px"
  status-pill-connected:
    backgroundColor: "{colors.green-light}"
    textColor: "{colors.green-dark}"
    rounded: "{rounded.sm}"
    padding: "10px 14px"
  status-pill-disconnected:
    backgroundColor: "{colors.amber-light}"
    textColor: "{colors.amber-dark}"
    rounded: "{rounded.sm}"
    padding: "10px 14px"
---

# Design System: OtoNota

## Overview

**Creative North Star: "The Repair Shop Register"**

OtoNota's visual language is built for the counter of a motorcycle repair shop — not for a smartphone user browsing on a couch. Every decision starts from that reality: harsh fluorescent lighting, a greasy thumb, an operator who may be 55 years old and unfamiliar with apps, and a line of motorbikes waiting outside. The design earns its keep by being unambiguous. If a text label needs a second look to parse, it has already failed. If a button requires a precise tap, it is too small. If anything looks decorative rather than functional, it does not belong here.

The system is built on Industrial Charcoal on Workshop Canvas — maximum contrast, zero atmosphere. The lone accent is Safety Amber: used exactly once per screen to signal the one live action or status the operator must pay attention to. Green belongs to the print action and success state only; it carries the weight of a physical cash register's confirmation light. Everything else is Slate.

Typography runs heavy throughout. Labels are uppercase, weight 900, with modest letter-spacing — the visual equivalent of printed form headers. Numerals (totals, prices) are displayed at outsized sizes so they can be verified at a glance without reading. There are no thin weights, no decorative serifs, and no ambient text below 15sp.

**Key Characteristics:**
- Maximum contrast at all times — readable from arm's length
- Safety Amber is the singular accent; it never competes with itself
- Touch targets sized for gloved or greasy hands: 48dp minimum, 56–64dp for primary actions
- Typography weight skews heavy: 700 minimum for body, 900 for labels and totals
- Tactile, confident button press: scale depression feedback on tap
- Flat surfaces with structural dividers — no decorative shadows or gradients
- Color-coded service categories (oil, tire, battery, wash, etc.) for instant recognition

## Colors

A two-pole palette: Slate for structure and content, Amber for the one live signal per screen.

### Primary
- **Industrial Charcoal** (`#0F172A` / Slate 900): Primary headings, button fills, high-contrast totals, all structural text. The dominant ink of the system; never replaced by a softer tone.
- **Deep Slate** (`#020617` / Slate 950): Hover / pressed state of the primary button fill. Conveys depth through tone, not shadow.

### Secondary
- **Safety Amber** (`#D97706` / Amber 600): The singular functional accent. Used for connection status pills (disconnected state), active selection indicators, and focus borders on inputs. Rarity is the point — when amber appears, something requires the operator's attention.
- **Amber Warm** (`#FEF3C7` / Amber 100): Background of the disconnected printer pill and amber-tinted icon containers.
- **Amber Deep** (`#78350F` / Amber 900): Text and icons on amber backgrounds — passes WCAG AA on `#FEF3C7`.

### Tertiary
- **Confirmation Green** (`#15803D` / Green 700): The print button and the success screen. This color means "done and printed." It appears nowhere else.
- **Green Wash** (`#DCFCE7` / Green 100): Background of the connected printer pill and quantity-add button.
- **Green Deep** (`#14532D` / Green 900): Text and icons on green backgrounds.
- **Alert Red** (`#DC2626` / Red 600): Destructive actions (delete receipt) and error states only.

### Neutral
- **Workshop Canvas** (`#F8FAFC` / Slate 50): Scaffold background and input field fill. The base layer.
- **Card Surface** (`#FFFFFF`): All card and modal backgrounds. One level above canvas.
- **Surface Variant** (`#F1F5F9` / Slate 100): Receipt card header background, `primaryContainer` in the Material color scheme.
- **Structural Border** (`#CBD5E1` / Slate 300): 1.5–2px dividers and default input borders. Visible but not heavy.
- **Soft Border** (`#E2E8F0` / Slate 200): Card container borders and subtle separators.
- **Muted Ink** (`#334155` / Slate 700): Secondary text — prices in catalog tiles, timestamps, helper labels. Dark enough to read; subdued enough to yield hierarchy to Industrial Charcoal.

### Named Rules
**The One Signal Rule.** Safety Amber (`#D97706`) is used on at most one element per screen. Its job is to draw the operator's eye to something that requires action. The moment it appears in two places, it stops working.

**The Green Lock Rule.** Confirmation Green (`#15803D`) belongs to two contexts only: the print button and the success screen. It must not appear on informational elements, decorative chips, or any surface not confirming a completed transaction.

## Typography

**Display Font:** Roboto (Material 3 system face, Android system default)
**Body / Label Font:** Roboto

**Character:** A single-family system with weight doing all the work. No decorative typefaces; no italic styles in production. The hierarchy is established entirely through size and weight contrast — from w900 uppercase labels to w700 body text. This keeps the app legible on cheap Android displays and under fluorescent shop lighting.

> [!NOTE] Earlier drafts of this document referenced Satoshi/Geist and JetBrains Mono. Those fonts are not bundled in this Compose build (there is no font asset in `app/src/main/res/font/`), so the app renders entirely in Roboto, the Android system face. This document records the actual implementation.

### Hierarchy
- **Display** (w900, 32sp, lh 1.1, ls −0.5): Giant total amount in the bottom bar and success screen. Scaled down via `FittedBox` when it overflows — it never clips.
- **Headline** (w900, 28sp, lh 1.15, ls +0.5): Success screen confirmation label ("STRUK TERCETAK"). Uppercase, full attention.
- **Title** (w800–w900, 22sp, lh 1.2, ls −0.2): App bar title, dialog titles, section headers.
- **Body** (w700–w800, 17–18sp, lh 1.35): Cart line names, service tile names, input text, dialog body. Never below w700.
- **Label** (w900, 13–15sp, ls +0.5, uppercase): Section dividers ("PILIH LAYANAN"), status pill text, card header labels. Uppercase is a system-wide convention for labels; never apply it to body text.
- **Caption / Meta** (w600–w700, 13sp): Timestamps, item counts, helper hints ("Tahan untuk ubah"). The only text permitted below 15sp.

### Named Rules
**The Weight Floor Rule.** No text in the app is lighter than w600. Thin and regular weights fail under bright shop lighting and on lower-end Android displays. The practical minimum for interactive labels is w800.

**The sp-only Rule.** All font sizes are expressed in `sp`, never `px` or logical pixels, so they scale correctly when the system font size is increased by an older user.

## Layout

OtoNota uses a single-axis responsive layout with one breakpoint at **700dp** (logical width):

- **Phone / narrow (< 700dp):** Single-column vertical stack. Vehicle info card → service grid → receipt sheet → bottom bar (pinned). The user scrolls down to see the full receipt before printing.
- **Tablet / wide (≥ 700dp):** Two-column split. Left panel (flex 6): vehicle info + service grid. Right panel (flex 5): receipt sheet + bottom bar. A 1dp vertical divider (`#E2E8F0`) separates the panels. No horizontal scroll; the grid uses `SliverGridDelegateWithMaxCrossAxisExtent` (maxCrossAxisExtent 220dp, 320dp on very narrow).

**Spacing rhythm:** 6 / 10 / 16 / 20 / 24dp. Cards carry 14–16dp internal padding. Screen-edge margins are 16dp. Component gaps are 8–12dp.

**Bottom bar:** Pinned to the bottom of the viewport on both layouts. Contains the total amount (left, display-sized) and the print button (right, 145×64dp minimum). Separated from content by a 2dp top border (`#CBD5E1`) and a subtle upward shadow (`0 −4px 12px rgba(0,0,0,0.08)`).

**Printer status pill:** Always the first element below the app bar, full-width within 16dp margins. Its height is determined by content (approximately 42dp). It is tappable as a navigation shortcut to printer settings.

**Max content width:** 540dp on the success screen (centered). No global max-width on the main screen — it uses the full available width.

## Elevation & Depth

OtoNota is a **structurally flat system**. Depth is conveyed through border lines and background contrast, not shadows. The few shadows used are ambient and barely visible — their job is to lift interactive surfaces just enough to separate them from the canvas, not to create a layered depth effect.

### Shadow Vocabulary
- **Card lift** (`0 2px 4px rgba(0,0,0,0.04)`): Service grid tiles. Barely perceptible; indicates tappability.
- **Container lift** (`0 4px 12px rgba(0,0,0,0.03)`): Receipt sheet card. Separates the white card from the white canvas.
- **Bottom bar lift** (`0 −4px 12px rgba(0,0,0,0.08)`): Pinned bottom bar. The strongest shadow in the system; communicates that content scrolls beneath it.
- **Button lift** (`elevation: 2`): Success screen action buttons only, to separate them from the dark green background.

### Named Rules
**The Structural Divider Rule.** When a visual boundary is needed between two peer areas (e.g., receipt card header vs. body, panel left vs. panel right), use a 1–2dp border in Structural Border (`#CBD5E1`) or Soft Border (`#E2E8F0`). Do not introduce a shadow where a line suffices.

## Shapes

OtoNota uses a consistently rounded corner language — every container is softened to reduce visual harshness and to match the warm, approachable tone expected in a neighborhood repair shop POS.

- **8dp (xs):** Icon badge containers inside tiles and receipt headers.
- **12dp (sm):** Quantity stepper buttons (−/+), status pill, secondary in-line chips.
- **14dp:** History list items and receipt detail bottom sheet border.
- **16dp (md):** Service grid tiles, input fields, all three button variants (ElevatedButton, FilledButton, OutlinedButton), manual-add button.
- **18dp:** Success screen action buttons (slightly more rounded for the full-bleed success state).
- **20dp (lg):** Vehicle info card container.
- **24dp (xl):** Receipt sheet card, dialog corners, bottom sheet top radius.

**Form language:** All containers are rectangular with uniform radius — no pill shapes (except the status indicator), no asymmetric corners, no clipping. The `ReceiptEdge` composable (`ui/components/ReceiptEdge.kt`) creates a zigzag torn-paper edge on the receipt preview (`ReceiptSheet`) as the one exception — a functional signature component that makes the printed receipt metaphor literal.

## Components

### Buttons

Buttons in OtoNota are heavy, tactile, and large. They feel like pressing a physical key on a register — confident depression, instant feedback.

- **Shape:** Rounded corners (16dp standard, 18dp on success screen)
- **Primary (FilledButton — Print):** `#15803D` background, white text, 145×64dp minimum. The print button is always the rightmost element in the bottom bar; it is the only action with its own color.
- **Primary (FilledButton — Confirm):** `#0F172A` background, white text, full-width in dialogs, 56–58dp height. Used for single-action confirmation ("MENGERTI").
- **Outlined (OutlinedButton):** White background, `#CBD5E1` border (1.6–1.8dp), Charcoal text. 50–58dp height. Used for secondary actions like "TULIS MANUAL / LAINNYA."
- **Ghost (FilledButton with low-opacity fill):** White `rgba` background (0.20 opacity), white text. Used for reprint on the success screen to avoid competing with the primary white button.
- **Haptic feedback:** Every button press triggers `HapticFeedback.lightImpact()`. This is non-negotiable for the POS context.
- **Text style:** 19–22sp, w800–w900, uppercase, letter-spacing +0.5. Never sentence case on a POS button.

### Service Tiles

The catalog grid is the primary interactive surface on the main screen.

- **Shape:** 16dp radius, 2dp category-colored border (see `serviceVisual()`), 4px ambient shadow
- **Size:** 96dp tall, variable width (up to 220dp, 320dp on narrow screens)
- **Layout:** 48×48dp category icon (12dp radius badge, category-tinted background) + name text + price text, horizontal
- **States:** `InkWell` ripple on tap; long-press triggers catalog edit. No explicit selected state — items are added to cart immediately on tap.
- **Category color coding:** Oil (rust/amber), Tire (slate), Battery (orange), Wash (sky blue), On-site visit (indigo), Service/tune-up (emerald). Default fallback: Industrial Charcoal border on white.

### Receipt Sheet Card

The live receipt preview in the main flow.

- **Container:** White, 24dp radius, 1.6dp Soft Border, 12px ambient lift shadow
- **Header:** Slate 50 background, bottom 1.5dp border. Contains receipt icon badge + "DAFTAR STRUK BELANJA" label + item count chip.
- **Cart rows:** 12dp vertical padding per row, 1.5dp Structural Border separator between rows (omitted on last row).
- **Quantity steppers:** −: `#E2E8F0` tinted 44×44dp circle. +: `#DCFCE7` green-tinted 44×44dp circle. Both 12dp radius.
- **Empty state:** Center-aligned icon (`Icons.touch_app_rounded`) + two-line instructional text. No illustration.

### Input Fields

Large, clearly labeled, one purpose per field.

- **Style:** Filled, Slate 50 background, 16dp radius, 1.5dp Structural Border
- **Size:** 56dp+ effective height (18px vertical padding + 17–18sp text)
- **Focus:** Border widens to 2.2dp and shifts to Industrial Charcoal (`#0F172A`) — no amber on focus (amber is reserved for status signals)
- **Label:** 17sp, w600, Muted Ink. Always positioned above the field.
- **Plate Number field:** Applies `PlateInputFormatter` — auto-uppercase, formats to Indonesian plate format.
- **Hint text:** 17sp, `#94A3B8` (Slate 400).

### Status Pill (Printer Connection)

The always-visible connection indicator, the only persistent status surface in the app.

- **Connected:** `#DCFCE7` background, `#14532D` text and icon, 2dp `greenDark` border at 0.4 opacity
- **Disconnected:** `#FEF3C7` background, `#78350F` text and icon, 2dp `amberDark` border at 0.4 opacity
- **Shape:** 14dp radius, full-width within 16dp screen margin
- **Behavior:** Tappable — navigates to printer settings screen. Chevron icon on right signals navigability.
- **Labels:** "Printer Siap: [Name]" (connected) · "Printer Tidak Tersambung (Ketuk di sini)" (disconnected) · "Printer Belum Dipilih (Ketuk di sini)" (unconfigured)

### Navigation

OtoNota uses flat stack navigation (no bottom navigation bar). Screens are pushed via `MaterialPageRoute`:

- **Home → History:** `IconButton.filledTonal` in app bar (top right)
- **Home → Printer Settings:** `IconButton.filledTonal` in app bar + printer pill tap
- **Home → Success:** automatic after successful print
- **Back:** System Back gesture and hardware back button (Material 3 / predictive back compatible)

The app bar uses `centerTitle: false`, white background, 0 elevation (2dp `scrolledUnderElevation`). The title area contains an amber-tinted icon badge + shop name text. This is the only place the shop name appears in the UI.

### Signature Component: ReceiptEdge

A Compose `Canvas` inside `ReceiptEdge` draws an 8dp zigzag torn-paper edge along the top or bottom of the thermal receipt preview (`ReceiptSheet`). This is the one decorative element in the system — grounded in the product's physical metaphor (a printed receipt torn from a thermal roll). It fills with the container's background color, creating a negative-space serration. It appears only on the receipt preview; it must not be repurposed elsewhere.

## Do's and Don'ts

### Do:
- **Do** use Industrial Charcoal (`#0F172A`) for all primary text, button fills, and structural labels.
- **Do** keep all button heights at 56dp minimum; 64dp for primary actions.
- **Do** use uppercase with `letterSpacing: 0.5` for all label-role text (section headers, button labels, status text).
- **Do** apply `HapticFeedback.lightImpact()` on every tap action — the tactile feedback is part of the POS register metaphor.
- **Do** use `FittedBox` with `BoxFit.scaleDown` on price / total text so it never clips on narrow screens.
- **Do** express elevation through border lines first; add a shadow only when a border alone fails to separate surfaces.
- **Do** use `sp` units for all font sizes to respect the system font scale setting.
- **Do** color-code service tiles using `serviceVisual()` — it makes the catalog scannable in under a second.

### Don't:
- **Don't** use Safety Amber (`#D97706`) on more than one element per screen.
- **Don't** use Confirmation Green (`#15803D`) outside the print button and success screen.
- **Don't** place text below 15sp except for caption/meta contexts (timestamps, item counts).
- **Don't** use font weights below w600 anywhere in the UI.
- **Don't** add decorative gradients, blur effects, or multi-layer shadows — the system is intentionally flat.
- **Don't** use pure black (`#000000`); use Industrial Charcoal (`#0F172A`) instead.
- **Don't** introduce a bottom navigation bar — the app uses a flat stack with app bar icon buttons only.
- **Don't** show inline validation errors as red text below inputs; use a dialog or snackbar so the error is impossible to miss on a small screen.
- **Don't** repurpose `ReceiptEdge` outside the receipt preview — the zigzag edge is a receipt metaphor, not a general divider motif.
