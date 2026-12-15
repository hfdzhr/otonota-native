---
name: OtoNota
description: Android point of sale for Indonesian motorcycle repair shops
colors:
  brand: "#F08131"
  brand-deep: "#98420C"
  brand-wash: "#FFF0E3"
  support: "#A9AAAE"
  support-wash: "#E8E9EB"
  danger: "#A72C2C"
  danger-wash: "#FCEAE8"
  carbon: "#403B48"
  carbon-copy: "#E1DFE6"
  carbon-copy-edge: "#A9AAAE"
  ink: "#24262B"
  ink-muted: "#555961"
  ink-hint: "#555961"
  paper: "#FFFFFF"
  ground: "#EDEEF0"
  hairline: "#B9BBC0"
  hairline-soft: "#E8E9EB"
typography:
  amount-large:
    fontFamily: "monospace"
    fontSize: "38sp"
    fontWeight: 700
    lineHeight: "44sp"
    letterSpacing: "-1sp"
  amount:
    fontFamily: "monospace"
    fontSize: "27sp"
    fontWeight: 700
    lineHeight: "32sp"
    letterSpacing: "-0.6sp"
  title:
    fontFamily: "Instrument Sans"
    fontSize: "18sp"
    fontWeight: 600
    lineHeight: "23sp"
  body:
    fontFamily: "Instrument Sans"
    fontSize: "16sp"
    fontWeight: 500
    lineHeight: "22sp"
  label:
    fontFamily: "Instrument Sans"
    fontSize: "12sp"
    fontWeight: 700
    lineHeight: "16sp"
    letterSpacing: "0.8sp"
  receipt:
    fontFamily: "monospace"
    fontSize: "13sp"
    fontWeight: 400
    lineHeight: "19sp"
rounded:
  stock: "4dp"
  stamp: "3dp"
spacing:
  tight: "8dp"
  compact: "10dp"
  outer: "12dp"
  inner: "14dp"
  regular: "16dp"
  roomy: "20dp"
components:
  coupon-card:
    backgroundColor: "{colors.paper}"
    rounded: "{rounded.stock}"
  carbon-copy:
    backgroundColor: "{colors.carbon-copy}"
    textColor: "{colors.carbon}"
    rounded: "{rounded.stock}"
  button-stamp:
    backgroundColor: "{colors.brand-deep}"
    textColor: "{colors.paper}"
    rounded: "6dp"
    height: "56dp"
  button-danger:
    backgroundColor: "{colors.danger}"
    textColor: "{colors.paper}"
    rounded: "{rounded.stock}"
    height: "56dp"
  button-primary:
    backgroundColor: "{colors.ink}"
    textColor: "{colors.paper}"
    rounded: "{rounded.stock}"
    height: "56dp"
  button-outlined:
    backgroundColor: "{colors.support-wash}"
    textColor: "{colors.ink}"
    rounded: "{rounded.stock}"
    height: "52dp"
---

# Design System: OtoNota

## Overview

**Creative North Star: "Buku Nota Oranye"**

The counter's paperwork is the interface. OtoNota behaves like a clean white sales book with warm brand-orange tabs, numbered coupons for the work in order, and a lilac carbon copy of the receipt. The shopkeeper can read the transaction before committing it. This is a calm, tactile system for a brightly lit repair-shop counter, not a colorful dashboard or an imitation of a physical printer.

The visual redesign keeps the product's Indonesian language and motorcycle-repair vocabulary. Instrument Sans speaks to people; a system monospace measures plates, prices, timestamps, and receipt rows.

**Key Characteristics:**
- White app bar and borderless white ticket stock on cool grey ground (`#EDEEF0`), separated by subtle shadows (`otoShadow`) and internal rules rather than box borders.
- Brand orange wash (`#FFF0E3`) tints the `ON` emblem, category icons, and `Tambah` / `+` controls; deep orange (`#98420C`) carries coupon number tabs, focus rules, and primary commitment buttons (`Cetak struk`, `Selesai`); carbon purple (`#403B48` on `#E1DFE6`) marks figures destined for paper; danger red (`#A72C2C`) marks destructive actions or a blocking printer warning.
- Numbered coupon heads show the cashier flow; `///` introduces supporting sections on other screens.
- Tap targets are at least 48dp; primary actions are 56dp.

## Colors

### Primary
- **Brand orange & deep orange** (`colors.brand` `#F08131`, `colors.brand-deep` `#98420C`, `colors.brand-wash` `#FFF0E3`): `brand` is the signature orange accent; `brand-deep` holds white text cleanly for coupon number tabs, `Cetak struk`, `Selesai`, and focus rules; `brand-wash` fills the `ON` monogram, category icon badges, and `Tambah` / `+` controls.

### Secondary
- **Carbon ink** (`colors.carbon` `#403B48`): Monetary figures and the text of the carbon copy.
- **Carbon copy** (`colors.carbon-copy` `#E1DFE6`): Receipt preview and monthly total, never a generic card background. `support` (`#A9AAAE`) styles the `03` tab and dashed receipt perforations.

### Tertiary
- **Danger red** (`colors.danger` `#A72C2C`): Destructive delete confirmations and a printer warning that blocks printing.

### Neutral
- **Paper** (`colors.paper` `#FFFFFF`): White header, coupon, card, and action-bar stock.
- **Ground** (`colors.ground` `#EDEEF0`): The quiet surrounding field.
- **Ink / ink-muted**: Primary (`#24262B`) and secondary (`#555961`) text. `hairline` (`#B9BBC0`) and `support-wash` (`#E8E9EB`) are structural separators.

**The Carbon Figures Rule.** Monetary figures use monospace and carbon; category is conveyed by icon shape, never by a rainbow of category fills.

**The Signal Rule.** Danger red is scarce: use it only for deletion or a missing-printer warning. Never use it to decorate every row.

## Typography

**Language:** bundled Instrument Sans (OFL 1.1, upstream commit `7fa2230`) for the current trial. **Measurement:** `FontFamily.Monospace`. Only regular, medium, semibold, and bold upright weights are bundled.

- **Shop name:** 19sp, semibold; the quiet identity in the navy header.
- **Screen title:** 18sp, semibold. Body: 16sp, medium; stronger decisions use semibold.
- **Micro-label:** 12sp, bold and tracked; uppercase only on coupon heads, field labels, totals, and short section markers. Never uppercase paragraphs, actions, or item names.
- **Actions:** 15sp bold in sentence case; the primary action names its result, such as “Cetak struk”.
- **Metadata:** 14sp, medium; timestamps use 13sp monospace and plates use 17sp bold monospace.
- **Price:** 15sp medium monospace. Amount: 27sp bold monospace; success amount: 38sp. Amounts auto-size down on narrow screens rather than clip.
- **Receipt:** 13sp monospace with 19sp line height. Its rows use the same 32-column formatter as the printer; the draft intentionally omits the not-yet-issued transaction timestamp.

**The Two Voices Rule.** Human language stays in Instrument Sans; numbers and codes get monospace for comparison, not for decoration. Android font scaling remains active. The UI uses “Nomor plat (opsional)” as the familiar label for the glossary's Nomor Polisi.

## Layout

The cashier uses a single scrollable coupon column under 700dp, with the total and print action pinned above navigation/IME insets. At 700dp and wider, vehicle and service coupons occupy the left 6/11 of the screen; the carbon receipt and pinned action occupy the right 5/11. The two panels are divided by a 1dp rule. Other screens scroll vertically; success content is centered within a 480dp maximum width.

Outer horizontal inset is 12dp, coupon gap 10dp, and common coupon padding 12–20dp. The navy header receives status-bar insets; bottom actions receive navigation-bar or IME insets. Interactive rows and controls use 48dp minimum targets, and the primary action 56dp. The printer line has two states only: selected or not selected; it does not claim a persistent Bluetooth connection.

## Elevation & Depth

Surfaces are borderless and lifted gently with `otoShadow`: 1dp–1.5dp on compact chips, monograms, and icon/strip buttons, 2dp on resting coupons/cards/strip actions (4dp when selected), 3dp on top bars, 6dp on bottom action bars (alongside the 2dp deep-orange top accent rule), and 8dp on modal dialogs. No outer box borders are drawn around cards, coupons, or buttons; internal 1dp hairlines and dashed receipt perforations handle inner structure. The short pressed scale on `OtoButton`, with haptic feedback, reinforces tactile action.

**The Stock Rule.** Prefer a single borderless shadowed coupon over bordered boxes or cards nested inside cards. Use a dashed perforation only to mark a separable receipt edge, not every divider.

## Shapes

Coupon, explicit dialog, and square stepper corners are 4dp; smaller stamp marks are 3dp; `Stamp` and strip buttons use 6dp; category icon badges and the splash monogram use 8dp; one-column catalog rows use 10dp; and `Pilihan Kasir` two-column cards use 12dp. Dashed perforations belong to receipt edges, while form rules are thin and functional.

## Components

- **`CouponCard` / `CouponHead`:** Borderless white stock lifted with `otoShadow`, with an optional numbered `brand-deep` tab (or `support` tab on Struk) and short title. `SectionLabel` uses a `brand-deep` `///` for unnumbered supporting sections.
- **`ReceiptSheetCard`:** Carbon-copy stock with perforations above and below, a `support` head, item count, and monospaced text from `EscPosReceiptBuilder.previewText`. It previews text layout, not the physical Bluetooth output.
- **`ServicePickCard` & `CatalogListRow`:** `ServicePickCard` displays up to 6 curated `Pilihan Kasir` in a 2-column grid with icon, full untruncated name, unit price, and explicit `Tambah` or `− / qty / +` controls (tapping name or price never adds). `CatalogListRow` displays the full catalog in `Semua layanan` (with optional search and `Buat entri baru`) and any extra selected items. Both support “Ubah harga” for per-receipt price overrides.
- **`OtoTextField`:** Always-visible uppercase micro-label, ruled value area and `brand-deep` focus rule. The editable area is at least 48dp tall; plates and monetary input use the monospace voice.
- **`OtoButton`:** `brand-deep` for printing or completing selection (`Cetak struk`, `Selesai`), `danger` for destructive deletion, `ink` for ordinary primary actions (`Simpan`, `Transaksi baru`), soft `support-wash` fill for secondary actions (`Outlined`), and white `paper` for tertiary (`Quiet`) actions, all borderless with soft `otoShadow`. Press feedback is a restrained scale and haptic tick; disabled state is visibly muted.
- **`PrinterStatusBar`:** A quiet white line with an orange printer glyph when a printer is selected; a white red-accented attention strip when none is selected. Both navigate to printer settings.

## Do's and Don'ts

### Do:
- **Do** keep the order of work obvious through numbered coupons, a readable total, and a pinned print action.
- **Do** use Indonesian resource strings for user-facing copy and preserve glossary terms.
- **Do** check layout at narrow width and larger Android font scale before shipping.

### Don't:
- **Don't** restore category-colored tile borders, nested card stacks, or w900 uppercase body copy.
- **Don't** describe a saved printer as connected; a socket exists only during a print attempt.
- **Don't** confuse a textual receipt preview with proof of actual paper output.
