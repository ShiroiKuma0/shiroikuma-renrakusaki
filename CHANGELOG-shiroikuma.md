# Changelog — 白い熊 連絡先

The releases of the 白い熊 連絡先 fork of [Fossify Contacts](https://github.com/FossifyOrg/Contacts),
newest first. Each section names our changes under “白い熊 連絡先” and, where a release newly contains
something from upstream, that under “Upstream Fossify Contacts”. Upstream keeps its own notes in
`CHANGELOG.md`, which the fork does not touch.

Until `1.6.0+142` the version was `<upstream version>+<build counter>`. From the build after it the
version carries the upstream commit the fork is rebased on (date and time in UTC, `g` + hash), the
counter after the last `+` starts again at `+000` on every new upstream commit, and the version code
is a plain number that rises by one with every build. Until 2026-12-24 this history stood on top of
`CHANGELOG.md`; the sections below `Unreleased` are those texts, moved here unchanged.

---

## 1.6.0+2026-07-27.23-42.g6ce54d44+149 — 2027-01-01

Built on the `upstream/main` commit `6ce54d44` (2026-07-27), upstream version `1.6.0`. Since `…+144`;
the builds `…+145` to `…+148` between them were not released.

### 白い熊 連絡先

- **Filters in the house look, over Contacts and Favorites** and in the chooser another app opens: a bar
  with the shares of private, private + visible and system contacts (a tap shows only those), a row with
  what is on or the pinned filters, and a part that opens under it. New filters: with or without a
  number, with or without a photo, with a birthday, and by the route a contact is called by. Chips are
  rearranged and pinned by a long-press drag; the order, the pins and the filters travel in the export.
- **Sorting is in the same place**: a tap on the chosen order turns it round, and it now takes effect on
  the letter sections too. The dialogs “Sort by” and “Filter” and their two icons are gone.
- **The search field shows “found / total”** and has a ✕ that empties the text only.
- **Single accounts can no longer be hidden.** What the old “Filter” dialog had hidden is shown again.
- On the folded screen the buttons 一 二 三 四 詳 are in the opened filters, as the line “Columns”.
- **UI page → Filters**: the colours and sizes, shared with the file dialog; *Maintenance → Reset filter
  order*. Long labels no longer push a slider off the folded screen.
- Dragging a favorite while searching no longer loses the order of the favorites not shown.
- **Files are saved, opened and found in the family's own file dialog**, from our Commons: the export
  directory, exports and their import, contact files (VCF), fonts, the directory of the automatic
  backups, a contact's photo, a ringtone of one's own. Android's picker no longer opens anywhere:
  without the access to all files the dialog asks for it. An export directory chosen earlier goes on
  working.
- **Sharing a contact opens the family's own share dialog**: every app as a pill that can be moved,
  hidden and edited, and direct targets inside other apps.
- **The access to all files is asked for at the start** when it is missing, with “Grant” and “Not now”.
- **UI page → File dialog and Share dialog**, two new sections: the access, the tag list file of the
  search and the colours of both dialogs. They travel in the export.
- **“App language” reaches every screen**, below Android 13 too: the file dialog, the share dialog,
  About and the other screens of our Commons followed the phone's language there.
- **The ringtone of a contact or a group is chosen in the family's own list**, not in Android's: the
  default, no sound, the phone's ringtones and added ones, which stay in the list under their names.
  A ringtone given to a group now also reaches its private contacts, and “no sound” works there.
- “Export folder” is now called “Export directory”.
- Built against our Commons `7.1.3-sk12` (before: `7.1.3-sk2`).

### Upstream Fossify Contacts

Nothing new: the base is the same commit as in `…+144`.

## 1.6.0+2026-07-27.23-42.g6ce54d44+144 — 2026-12-24

Built on the `upstream/main` commit `6ce54d44` (2026-07-27), upstream version `1.6.0`. Since `1.6.0+141`;
the builds `1.6.0+142` and `…+143` between them were not released.

### 白い熊 連絡先

- **The default number is set on the contact card.** A contact with several numbers shows a star in
  the top corner of each phone tile: filled on the default number, outlined on the others. A tap makes
  that number the default — the one a tap on a favorite, a swipe and the call button dial — and a tap
  on the filled star clears it. The default number’s tile has the thick frame and is listed first
  (UI page → Contact card → *Default number first*; the star’s colour is *Default-number star*). The
  choice is written to every entry behind the card, and to the platform’s own default-number flag on a
  contact in system storage.
- **“App language” has the settled dialog of 2026-11-27:** 日本語 and English as two pinned pills that
  never scroll, under them a framed box that scrolls by itself with “System default” first, a bundled
  flag (Noto Color Emoji) on every pill and row, and the Cancel pill.
- **“App language” lists 47 languages:** 日本語 and English, and in the box every language that has four
  fifths or more of upstream’s strings — one row per language, each with the flag of its country:
  العربية, Azərbaycan, Беларуская, Български, Català, Čeština, Dansk, Deutsch, Ελληνικά, Esperanto,
  Español, Eesti, Euskara, فارسی, Suomi, Français, Gaeilge, Galego, עברית, हिन्दी, Hrvatski, Magyar,
  Indonesia, Italiano, Taqbaylit, 한국어, Lietuvių, മലയാളം, Norsk bokmål, Nederlands, Occitan, Polski,
  Português (Brasil), Română, Русский, Slovenčina, Slovenščina, Српски, Svenska, ไทย, Türkçe,
  Українська, Tiếng Việt, 中文 (简体) and 中文 (繁體). The fork’s own screens are in Japanese and English;
  another language shows those in English.
- **“Portrait only”**, a new switch in a new section *Screen* of the UI page, on by default: the app
  stays upright and never turns with the phone, in every fold state. Off, every screen follows the
  phone as before.
- **Version:** the name now carries the upstream commit the fork is rebased on, and the version code is
  a plain number that rises by one with every build (this build: 130144). The build counter starts
  again at `+000` on every new upstream commit.
- **Repository:** our changelog is this file, `CHANGELOG-shiroikuma.md`; upstream’s `CHANGELOG.md` is
  back to upstream’s text.

### Upstream Fossify Contacts

Nothing new: the same upstream commit as `1.6.0+141`.

## 1.6.0+141 — 2026-11-26

### 白い熊 連絡先

Since `1.6.0+136`, still on **Fossify Contacts 1.6.0**; Commons moves from **7.1.3-sk1** to **7.1.3-sk2**.

#### The contact card — tiles
- The contact screen is a card of **tiles**, built in code: an outlined, faintly tinted box per kind of
  information, in the colour of its kind, with an upper-case caption and a large faint icon.
- Head row: the photo tile (the whole photo, never cropped) beside the name tile — reading, favourite
  star, the visibility chip — and the company tile.
- **One full-width tile per phone number**, each with its own **call pills**: five slots, every one a
  call route (SIM 1, SIM 2, the SIP default, a named SIP account), *Write*, or off — set on the UI page
  → *Contact card* → *Pill 1…5*, so three SIP pills are possible. The pill of the contact's default
  route has the thick frame; a SIP pill's long-press offers a callback where the account can.
- The other kinds go two to a row from 520 dp of width, then the call-history tile.
- Tile colours are roles (UI page → *Contact card*): phone heavy green, messaging light blue, mail /
  address / web heavy blue, company orange, notes and events rose, storage dim gold — no violet and no
  magenta. Also settable: the faint icons and the strength of the tint.

#### The UI page
- **Every section has an icon in a colour of its kind**, alike on its heading and its chip — seven
  section-icon roles (Foundation → *Section icons of this page*); in the default order no two
  neighbours share a colour.
- **“App language” is the first section and the first chip.** Its picker is drawn in the family look:
  the current language alone in a pill, each language in its own name with its country beneath and the
  tag at the right. The choice is kept in the app's own settings as well, re-asserted at every start
  (EMUI drops the per-app language across a sideload update), and travels in the settings export.
- The offered languages are **Japanese and English** — the two in which every screen of the fork
  exists.
- A row's icon is sized by its label (1.25 × the text, at least 18 dp) and sits on its first line.
- Menu icon defaults moved off violet and magenta: call heavy green, message heavy blue, contact light
  blue, share orange, block rose. A colour set by hand is untouched.

#### Japanese
- Every string of the app has its Japanese: 52 missing ones translated, three reworded.
- Commons 7.1.3-sk2 brings the Japanese for the 16 strings Commons 7 added without one.

#### Private contacts
- **Private + visible for N minutes.** A fourth choice in the visibility dialog: the copy in system
  storage with an end — long enough to start a chat in a messenger — after which it removes itself (by
  an alarm, and at the latest when the app is next opened). The chip then reads “… until 18:15”.
  Minutes: UI page → *Private contacts* → *Temporary visibility: minutes* (5 – 60, default 10).
- The dialog and the chip now say what the visible state is: **a copy in system storage**, which every
  app with the Contacts permission reads.
- **Another app's own entries are no longer taken for contacts.** A messenger that may read contacts
  (Molly / Signal, WhatsApp, Telegram, Threema, Viber, MeeTime) writes an entry of its own beside each
  contact it recognises. Such an entry made a visible private contact show as “Mixed”, and choosing
  *Private* then moved it into private storage as a second contact. They are now left out of the lists,
  the visibility state, every move, the *System storage* status and its purge.
- The list merges same-name entries itself (the rule is the Commons' own), so an entry that is dropped
  can no longer take the row with it.

#### Menus
- ⋮ → **Blocked numbers ›** opens the blocked-numbers screen of 白い熊 電話 (from its `1.11.1+130`):
  Android lets only the default dialer keep that list. The row is shown only when that app offers the
  screen, and the menu rows are decided again at every return to the main screen.

## 1.6.0+136 — 2026-11-22

### 白い熊 連絡先

Since `1.6.0+135`, still on **Fossify Contacts 1.6.0**; Commons moves from **6.1.6-sk19** to **7.1.3-sk1**.

#### Commons 7.1.3-sk1
- The app is built on the patched Commons re-cut onto upstream **Commons 7.1.3**: every fork patch of
  `6.1.6-sk1` – `sk19` (anti-tamper removed, the role colours, pills, outlined switches, our date and
  time pickers, swipe to call, `Contact.extra`, …) replayed onto the new base.
- Follows upstream's own “migrate to commons 7” change: the flavour bools `hide_google_relations` and
  `pretend_thank_you_installed` give way to `is_google_play_build` (false in our foss build), which
  *More apps from us* and the Play-only FAQ entries now read — both stay hidden, as before.
- Commons 7's timed donation / rating prompt never appears: it is a no-op in the patched Commons.
- Upstream's “thank you” feature locks are gone from Commons; the app used none of them.

#### Packaging
- The unused `core` product flavour is removed, as upstream did; `foss` (ours) and `gplay` remain.

Nothing else changes in the app.

## 1.6.0+135 — 2026-11-21

### 白い熊 連絡先

Since `1.6.0+134`, still on **Fossify Contacts 1.6.0**; Commons moves from **6.1.6-sk18** to **6.1.6-sk19**.

#### Commons 6.1.6-sk19
- The app is built on the Commons revision the sister apps 予定表 and メッセージ use, so all of them share
  one role table.
- **Three more colours on the UI page**, in *Dialogs*: the time picker's digits, its separator and its
  AM / PM pill. They are the roles of the Commons' own time picker (`FamilyTimePicker`), which 連絡先
  itself does not show — the rows are there so the role list is the same in every app and travels in
  the settings export.
- The date picker gains a settable first day of the week and month-only / year-only forms in Commons;
  the birthday and event picker here is unchanged.

Nothing else changes in the app.

## 1.6.0+134 — 2026-11-21

### 白い熊 連絡先

Since `1.6.0+132`, still on **Fossify Contacts 1.6.0**; Commons moves from **6.1.6-sk17** to **6.1.6-sk18**.

#### Every colour is a settable role — none is written in XML
- **`#FFFF00` and `#000000` are defaults only.** They are written once, in the Commons role table, and
  every other default is derived from the background, accent and text roles — so changing one of those
  three still repaints everything that was not set by itself.
- **No layout, drawable, style or theme names a colour any more**, in the app or in Commons. Shapes
  (row grounds, ripples, swatches, dividers, the menu panel, badges, the shades over a contact photo)
  are built in code from their roles.
- **Every item has a role of its own, in the section it belongs to** on the UI page. New sections:
  *Text*, *Text fields and pickers*, *Dialogs*, *Switches*, *Check boxes and radio buttons*, *Bars* and
  *Toasts*; the button, menu and list roles sit in *Buttons*, *Menus* and *Contact lists*.
  - Buttons: text, frame, ground, the destructive colour; the floating button's icon, frame and ground.
  - Dialogs: ground, frame, title, text, and the button's text, frame and ground.
  - Switches: outline and dot, on and off, and the label.
  - Text fields: text, hint, the line focused and idle, label, cursor and selection; pickers and sliders.
  - Check boxes and radio buttons: on, off and label, each.
  - Menus: the panel's ground and frame, the row's label and frame, the divider.
  - Lists: divider, selected row, pressed row, the fast scroller, its bubble and the bubble's text.
  - Bars: the top bar's ground, title and icons; the selection bar's ground, text and icons; the status
    and navigation bars (a strip of the colour is drawn once one is set; until then the screen shows
    through); the bottom bar and its tabs; the search bar.
  - Toasts: ground, frame and text.
- **New roles of the app itself**: the SIM badge on a list photo (SIM 1, SIM 2, the digit, its halo),
  the arrow of an incoming, outgoing and missed call on the 詳 lines, the shade behind the icons over a
  contact photo and the ground behind the enlarged photo.
- **Reset**: the colour picker's *default* button puts one role back; Maintenance → *Reset all colours*
  puts back all of them, after a red confirmation. Every role travels in the settings export.
- Colours set before this release are kept: the ones stored on items Commons now draws are moved to
  their new keys once, at the first start.
- **Icons** keep a neutral placeholder fill in their files and are tinted in code — from the text role
  by default, from their own role where a screen has one. Brand marks, flags and the launcher icons keep
  their own colours.
- **Stock widgets are painted as they are created**, through one hook in the theme, so a text, button,
  field, check box, radio button, slider, picker or progress bar nobody styled by hand no longer shows
  the Material theme's own colours.
- What stays in XML: the black window background the system draws before any code runs (the app
  repaints it from the background role at once), and the grounds of the launcher icon variants.

#### What looks different
- **Top bars are black with a yellow title on every screen**, also when the list beneath is scrolled.
  The UI page and *Clean up duplicates* no longer open with a yellow bar. Ground, title and icons are
  settable (*Bars*, *Top bar*).
- **Muted text is an opaque darker yellow** instead of the text colour at 60 %.
- **“Customize colors” is gone from Settings**, together with the stock system / white / black-and-white
  themes and the choice of a launcher icon colour: the UI page is the one place colours are set. The
  launcher icon itself is unchanged.

#### A date picker of our own
- **The birthday / anniversary dialog has a new picker.** The platform's draws its day grid from theme
  colours no code can set, so it is replaced by a month grid drawn by the app.
- The chosen day carries an outlined ring and a bold digit — never a filled disc; today has a short
  line under it.
- Arrow pills step the month, and the year by one and by ten, so a birth year decades back is a few
  taps away. Week start and names follow the phone's language. *Hide year* works as before.
- Seven roles under *Dialogs*: days, chosen day, today's mark, weekday names, month and year, arrows,
  arrow frames.

#### One call route everywhere — a door for the sister apps
- **The private-contacts provider answers `get_route` and `set_route`** (`ContentResolver.call`): the
  route of a number as `sim1`, `sim2`, `rin`, `rin:N` or `off`, read and written by the apps on the
  *Apps allowed to read them* list. 白い熊 メッセージ uses it, so a route picked there is the contact's
  route here and the other way round.
- Numbers are matched as phone numbers; a write refreshes the badges in the lists.
- An older build answers nothing for these methods, which is how a caller tells “no route set” (`off`)
  from “no door”.

#### Under the hood
- Commons **6.1.6-sk18**: the role table (`UiRole`), role-reading views, the inflater hook, shapes in
  code, the date picker; `colors.xml`, the `md_` palette, 200 stock theme styles, 34 coloured shape
  drawables and the *Customize colors* screen are removed.
- The launcher icon variants carry their ground colour in the icon file itself.

## 1.6.0+132 — 2026-11-20

### 白い熊 連絡先

Since `1.6.0+130`, still on **Fossify Contacts 1.6.0**; Commons moves from **6.1.6-sk14** to **6.1.6-sk17**.

#### A default call route per contact
- **The SIM icon of the selection menu now picks a route, not only a SIM**: SIM 1, SIM 2, 白い熊 臨電話
  through its default account, one particular 臨N account, or none. The dialog is “Default call route
  for contact”; each line carries its own badge, and the SIMs, the 臨 accounts and “None” are divided.
- **A 臨 default is used** by a tap on a Favorites tile (tap-to-dial, never with a confirmation), by the
  call button, by “call” as the tap action in the lists, and by a tap on a number on the contact screen.
- **The photo badge in the lists shows it**: 臨N at the bottom centre, in the colours that account has in
  臨電話, beside the red 1 (bottom start) and the blue 2 (bottom end).
- Choosing a 臨N also makes it the contact's own 臨 account; choosing a SIM or none keeps that account.
- The Phone fork still reads only the SIM through the provider: a contact whose default is 臨 has no SIM
  there, and a call started from the Phone fork is routed the Phone fork's own way.

#### Swipe to call on tiles
- **Tiles swipe too** — the cells of the Favorites grid and of a Contacts list laid out in several
  columns — with the same left and right routes as rows.
- A tile slides inside its own cell: it commits after 40 % of its width or a flick, is clipped to the
  cell while it moves, and “Dialing…” shrinks to fit it.
- New switch: UI settings → Swipe to call → *Swipe tiles too* (on by default). Off, only full-width rows
  swipe and a sideways drag over a tile changes the tab again.

#### The UI settings page
- **A folding accordion**: every section folds under its heading (› folded, ⌄ open), all folded on a
  fresh install, and a folded section's rows are not built until it is opened, so the page opens faster.
- **A chip index under the settings link**: one small chip per section. A tap unfolds that section and
  scrolls to it; a long-press drags the chip, the chips reorder under the finger and the sections follow.
- *Reset section order* in Maintenance. Order and fold state are part of the settings export.
- “Call history on the contact screen” is a section of its own, no longer the tail of Swipe to call.
- **An icon on every row**, coloured by what the row does, in the menu icon colours: calls green,
  contacts cyan, export and automation orange, privacy magenta, plain settings in the accent. The field
  order list has one per field too.
- A thin darker line separates the sections; headings are underlined as wide as their text.

#### Look
- **Switches are outlined everywhere** — a round outline with a solid dot, right and in the accent when
  on, left and darker when off — on the UI page, in the app's settings and in dialogs.
- New colour: Foundation → *Switch that is off*.
- **The + button and the dialpad button are no longer filled**: the background shows through, the icon
  and a thick ring are in the accent.
- **A confirmation that deletes has a red main button**: deleting contacts, groups and duplicates. The
  “delete all” pill in Clean up duplicates is red as well.
- The 臨 account picker has one column for its badges, and a cog on the line that names no account.

#### Under the hood
- Commons `sk17`: tile-aware swipe, the outlined switch and floating button; `sk15`–`sk16` come along
  (red destructive dialog buttons, the family's look on Commons' own screens and on Customize colors).

## 1.6.0+130 — 2026-11-20

### 白い熊 連絡先

Since `1.6.0+129`, still on **Fossify Contacts 1.6.0** and Commons **6.1.6-sk14**.

#### New contact from another app
- **A name row in an “insert contact” request now fills the name fields.** An app that opens the
  new-contact editor with a `StructuredName` row among the intent's data rows gets its parts placed
  where it put them: prefix, first name, middle name, surname and suffix. Until now such a row was
  dropped and the editor opened with the name empty.
- This is what lets 白い熊 臨電話 (from `+047`) hand over the name it found for an unknown caller as the
  **Surname** — “add to contacts” in its call history opens the editor with number and name filled.
- An empty part never overwrites a value, so a name row and the classic `name` extra can be combined.

## 1.6.0+129 — 2026-11-19

### 白い熊 連絡先

Since `1.6.0+127`, still on **Fossify Contacts 1.6.0** and Commons **6.1.6-sk14**.

#### Callback through 白い熊 臨電話
- **A long-press on a 臨N badge whose account can set up a callback** (an Odorik line; needs 臨電話
  `+026` or later) opens a pill menu: *Callback*, *Call* and *Set 臨電話 account ›*. Callback has the
  provider ring 臨電話 first and, once answered, ring the contact and join the two.
- While the order is sent the screen says so, then confirms which line will ring, or shows 臨電話's own
  reason when the order is refused; an older 臨電話 without callback is named as such.
- A 臨N badge whose account cannot do callback keeps the long-press that opens the account picker directly.

#### Call history on the contact screen
- **An old call keeps the SIM badge of the card it was made with.** The Phone fork (from `1.11.1+120`)
  keeps a stamp per call — the badge as it looked when the call was made — and each row's badge is now
  drawn from it: digit, fill, digit colour and weight. Swapping the SIM cards or recolouring a badge no
  longer repaints earlier calls.
- A stamped call shows its badge even while only one SIM is active.
- A call without a stamp, or an older Phone fork that serves none, keeps the badge worked out from the
  call log's slot and today's colours, as before.

## 1.6.0+127 — 2026-11-17

### 白い熊 連絡先

Since `1.6.0+122`, still on **Fossify Contacts 1.6.0**; Commons is now **6.1.6-sk14**.

#### One bottom bar, shared with 白い熊 電話 and 白い熊 臨電話
- **The bar is fixed at four tabs — Favorites, Contacts, 電話, 臨電話** — the same in all three apps,
  however this one was opened. 電話 opens the Phone fork's call history and 臨電話 the SIP-phone fork's,
  each as a warm swap with no animation; a tab whose app is not installed is left out.
- **Drawn as card-folder tabs across the full width**: one bold line along the bar's top edge that dives
  around the tab in front, the others fainter behind it; the selected label is bold.
- **Groups has no tab any more.** It stays a page, reached from ⋮ → *Groups* or by paging past Contacts
  (the bar then shows nothing selected); UI settings → Tabs → *Groups page* switches it off.
- Gone: wearing the dialer's tab mask when opened from the Phone fork, and the *Manage shown tabs* setting.

#### Calling through 白い熊 臨電話
- **Route badges on every number of the contact screen**: 1 (red), 2 (blue) and 臨N. A tap dials by that
  route — a SIM through the Phone fork, 臨 through the SIP-phone fork's call door. UI settings →
  *Call routes*: the switch and the badge colours.
- **Each 臨N badge wears its own account's colours**, as set in 臨電話 (from its `+019`); our own 臨
  colours apply only when 臨電話 names none.
- **A default 臨 account** (UI settings → Call routes; default: the one selected in 臨電話) and **a
  per-contact override**: long-press a contact's 臨 badge, or selection menu → *Set 臨電話 account*.
  The picker lists the accounts with their coloured badges.
- A refused or failed 臨 call says why (not allowed, no such account, not ready, 臨電話 unavailable).

#### Swipe to call
- **Each side has its own route**: SIM 1, SIM 2, the 臨 default, a particular 臨N, or off (UI settings →
  *Swipe to call*; defaults stay SIM 1 left, SIM 2 right). A 臨 side shows its 臨N mark on a band in that
  account's colours, with two fallback colours of our own.

#### Menus
- **Every popup menu row is a full-width outlined pill with its icon** — toolbar ⋮, the selection menu's
  overflow and submenus. A › marks a row that opens something, a destructive row is drawn in the warning
  colour, a checkable row is a plain row with an outlined switch, and group dividers are a clear line.
- **Icons are coloured by role**: call green, message blue, contact cyan, copy / share orange,
  view / settings yellow, block magenta, delete red — all settable under UI settings → *Menus*.

#### Call history on the contact screen
- **The row follows the Phone fork's three-line row, less the name**: the number of the call and the
  contact's label for it, with ✉ (write to that number) and ☎ (call back on the SIM that call used) at
  the right; beneath, the SIM badge, arrow, time · duration and the country.
- A call you placed that was not answered takes the Phone fork's *unanswered* colour for arrow and time;
  an answered one takes the outgoing colour for both.
- The line between two calls is thin, inset from both edges, and left out under a day's last call.
- Reads the Phone fork's newer look settings (number, label, duration, country, the two action colours,
  their fonts and the number line's scale); an older Phone fork falls back to its subtitle look.

#### Private contacts
- **白い熊 臨電話 may read private contacts by default**, and was added once to a list stored earlier.
- **The provider now announces changes**: after any write to the private contacts, observers of its
  `contacts` address are notified, so 臨電話 refreshes its names without polling.

#### Packaging
- Commons **6.1.6-sk14**: the swipe takes a switch, mark, colour and label per side.
- `<queries>` now names `shiroikuma.rindenwa`.

## 1.6.0+122 — 2026-11-14

### 白い熊 連絡先

Since `1.6.0+119`, still on **Fossify Contacts 1.6.0**; Commons is now **6.1.6-sk13**.

#### Call history on the contact screen
- **A contact's latest calls are listed under its fields** (heading *発着信履歴* / *Call history*), read
  straight from the system call log and matched to the contact's numbers by their last nine digits.
- **Drawn like the Phone fork's Recents**: a heading per day (今日 / 昨日, else the imperial date with
  the weekday), and per call the SIM badge (with two SIMs), the direction arrow coloured as missed /
  incoming / outgoing, the time, the duration, and the place for a number from another country.
- **The look is the Phone fork's own**: its colours, fonts (imported font files included), line weights,
  text size and time / duration / date formats are read from it each time the screen opens, so a change
  there shows here. Without a Phone fork that serves its look (before `1.11.1+100`), its defaults apply.
- A contact with several numbers shows, in dim gold, which number each call used (its type when that
  tells them apart, else the number).
- **Tap a call** to open the Phone fork's Recents filtered to that number; **the pill
  *All calls in 白い熊 電話 ›*** opens it filtered to the whole contact. A long press copies the number.
- **UI settings → Swipe to call → Call history on the contact screen**: the switch (on by default) and
  *Calls shown* (3 / 5 / 10 / 20 / 50, default 10).

#### Shared with the Phone fork through Commons sk13
- **Swipe to call** and the **call-log time, duration and imperial-date formats** now come from the
  shared Commons library instead of a copy kept here, so both apps always behave the same. Nothing
  changes in use.

#### Packaging
- New dependencies: libphonenumber and its geocoder, for the place of a foreign number.

## 1.6.0+119 — 2026-11-09

### 白い熊 連絡先

Since `1.6.0+117`, still on **Fossify Contacts 1.6.0** and Commons **6.1.6-sk12**.

#### Swipe to call
- **Swipe a contact row to call it** in Contacts and Favorites: left calls its default number with
  **SIM 1**, right with **SIM 2**. The call goes through the Phone fork with the chosen SIM, which wins
  over any default SIM saved for the contact; the call confirmation, when on, still asks first.
- Exactly the Phone fork's swipe, ported unchanged: a drag past a quarter of the row or a quick flick
  commits, a shorter one springs back; the SIM-coloured band with its 1 / 2 phone mark shows whenever
  the row is off its place; after release the row slides on to the end of the line at the finger's
  speed, without a pause; the call is placed when the slide ends; the row then stays filled with the
  SIM colour and reads **“Dialing…”** until the call screen is in front (or a new swipe starts, or 15 s
  pass with no call).
- Single-column list rows only — not in a multi-column grid, while selecting, on letter headings, or on
  a contact without a number.
- **UI settings → Swipe to call**: the switch (on by default) and the colours of the SIM 1 band, the
  SIM 2 band, and the mark and “Dialing…” (red, blue and yellow by default, as in the Phone fork).
- Asks for the phone-state permission on the first swipe, to tell SIM 1 from SIM 2; refused, the call
  still goes out and the Phone fork asks which SIM.

#### UI settings page
- **Every row that does something on tap is now an outlined pill** as wide as its label, its
  explanation beneath: a › when it opens something, none when it acts in place after a confirmation;
  the main action of a section has the thick frame and bold label. **App settings** is the first pill
  on the page; *Export / Import…*, *Clean up duplicates*, *Check again* (with the live system-storage
  status as its explanation), *Move every contact to private*, the vCard actions in the Export / Import
  panel and the automation token's *Regenerate* are pills.
- Explanations are a **dim gold of their own**, with a thin dim-gold rule down the left of the item;
  a switch with an explanation has a bold yellow label. The colour is settable: Foundation →
  *Settings explanations* (default `#C8C800`). The panels' hints use it too.
- Rows are only as tall as their content: no minimum height, 2 dp above and below.

#### Fixes
- **The ⋮ over a contact's photo** is a yellow glyph with its dark halo again, like the icons beside it,
  instead of a white, meshed blob: the toolbar tinted the whole haloed icon, halo included.

## 1.6.0+117 — 2026-11-03

### 白い熊 連絡先

Since `1.6.0+116`, still on **Fossify Contacts 1.6.0** and Commons **6.1.6-sk12**.

#### Fixes
- **Private contacts' photos reach the Phone fork.** A private contact keeps its picture inside this
  app's own database, so the address handed to the allowed apps was always empty — after moving
  everything to private, the Phone fork showed only placeholder avatars in Recents, its lists and on the
  call screen. The contacts provider now gives each photo its own address and serves the picture itself,
  behind the same allow-list as the contacts; the address changes whenever the photo does, so a cached
  old picture is never shown.

## 1.6.0+116 — 2026-11-03

### 白い熊 連絡先

Everything added since `1.6.0+114`, still on **Fossify Contacts 1.6.0** and Commons **6.1.6-sk12**.
The phone's own contact storage can now be kept empty, and checked at a glance.

#### System storage (UI settings → Maintenance)
- **Status line**: live count of what is still outside private storage — raw contacts per account,
  entries on each SIM card, deletions not yet purged; visible-to-other-apps copies excluded. *Check
  again* re-reads it.
- **Move every contact to private** does the whole job: every system contact moved complete (vCard
  backup first), then the **SIM cards emptied** through the telephony SIM phonebook — Huawei only marks a
  SIM account's deleted entry as deleted and never removes it from the card — with any card entry whose
  number no private contact has saved as a private contact first; finally the leftover delete marks are
  purged. A live "n / total" counter, screen kept on.
- **New contacts are private** (on by default): the editor, another app's "add contact" and vCard import
  start in private storage; the editor's account picker can still choose another account.
- **Keep the phone clean automatically** (off by default): each time the app opens and the status is
  not clean, the full move runs in the background, with a toast saying how many moved.

#### Under the hood
- One implementation of a System ⇄ Private move (`ContactMover`), shared by the visibility menu and the
  bulk tool. It hands over the entry's **own** photo — never the combined contact's photo address, which
  can belong to another entry or lead nowhere.

## 1.6.0+114 — 2026-11-03

### 白い熊 連絡先

Everything added since `1.6.0+090`, still on **Fossify Contacts 1.6.0**, now against our patched
**Commons 6.1.6-sk12**. Private contacts become complete and selectively visible, the phonebook gets a
duplicate cleaner, and actions turn into pills.

#### Private contacts: who may read them
- The private-contacts provider no longer relies on a signature permission (the Messages fork is signed
  with a different key): it admits callers by **package name**, from **UI settings → Private contacts →
  Apps allowed to read them** — the Phone, Messages and Calendar forks by default, a `.debug` build
  admitted with its release id. The list is device-local and not carried by a settings export.
- The allowed-apps picker lists every launchable app, allowed ones first.

#### Visible to other apps
- A private contact can be made **visible to other apps**: a stripped system copy (name, reading,
  numbers, optional photo) in the phone's local account, tagged `RawContacts.SYNC1 =
  "shiroikuma.renrakusaki:<id>"`, rewritten on every save, removed when switched back or when the
  original is deleted. Account and photo are set in **UI settings → Private contacts → Visible to other
  apps**.
- This app never lists the copy: every list loads through one filter, which also puts the private
  original back when duplicate merging had picked the copy.
- A vCard export marks visible contacts (`X-SHIROIKUMA-VISIBLE`); importing such a card into private
  storage recreates the copy.

#### Badges and the three-way switch
- Every contact photo in the lists carries a **badge**: a crossed-out lock = system contact, an eye =
  private and visible, none = private only. Colours under **List colors → Visibility badges**; on/off
  under **Private contacts**.
- **Long-press a photo** (or tap the new **Visibility** line on the contact screen) for **System /
  Private / Private + visible**. The change applies to **every entry the merged list row stands for**;
  a row whose entries disagree shows nothing ticked and "Mixed". System ⇄ Private is a real move — every
  field and group membership travels with it — and needs no confirmation. Bulk **Make visible / Make
  private only** in the selection menu.
- The list redraws when only the visible set changed (it used to wait for the next data change, so a
  badge could lag one switch behind).

#### Every field, in the contact itself
- New, editable on system and private contacts alike: a **reading per name part**, **relationships**
  (type or custom label), **SIP addresses**, organization **department / job description / office
  location / company reading / ticker symbol**, a **custom label on events**, **send to voicemail**.
  Rarer provider data (primary flags, an IM's own type, a website's type, second organizations or notes,
  other apps' data) is kept verbatim, written back, and listed read-only on the contact screen.
- Stored in the contact itself (Commons `Contact.extra`, private DB upgraded in place from version 3 to
  4); a contact loaded without its extras is never saved over them.
- vCard export/import carries all of it: an authoritative `X-SHIROIKUMA-EXTRA`, plus standard
  `RELATED`, `X-SIP`, ORG department, `ROLE` and companions for other readers. Custom-label dates keep
  their label.
- Groups move between system and private by **name**, created on the other side when missing.
- Export falls back to the photo stored in the database when a private contact's photo file is gone.

#### Clean up duplicates
- **UI settings → Maintenance → Clean up duplicates**: exact copies (same content, store and account;
  only the name split may differ) removed in one tap, keeping stars and groups.
- Differing entries under one name are shown side by side: "Differs in: …" (storage, account, phone
  numbers, photo…), differing lines highlighted, real photos shown large (tap to view) — a SIM entry no
  longer "has" the photo of the contact it is joined to.
- **Merge all into N** (every number, e-mail, address, date, website, relation, SIP address and group;
  notes joined, a note contained in another left out; the photo of your choice when they differ),
  **Keep only N**, **Not duplicates** (not offered again), **Delete all**.
- A vCard backup of the affected contacts goes to `Android/data/shiroikuma.renrakusaki/files/
  cleanup-backups/` before every change.

#### Look
- Actions are **pills**: a main action has a thick frame and bold text, the rest a thin frame. Dialog
  buttons follow (Commons `pillDialogButtons`, **UI settings → Buttons**).
- The contact and edit screens' overflow menus follow the theme instead of the platform's white.
- UI settings: a solid accent top bar at every scroll position, your data sections first (Export /
  Import, Private contacts, Maintenance), space between sections, current values in the accent colour.

## 1.6.0+090 — 2026-09-26

### 白い熊 連絡先

Everything added since `1.6.0+086`, still on **Fossify Contacts 1.6.0**. The Favorites grid becomes
usable at 130 km/h, a name stops being written the way the sort order happens to want it, and the last
white menu in the app turns yellow.

#### Tap a favourite to call it
With Android Auto projecting to the head unit, the Favorites grid is the screen you reach for — and
every tap on it opened a contact, leaving a second, smaller number to aim at while driving. **A tap now
places the call.**

- **Three states, not a switch**: 「お気に入りのタップで発信」 in Settings → Main screen offers **しない /
  車に接続中のみ / 常に**, and defaults to the middle one. The same grid at the desk is a wall of faces
  where a stray tap must not ring somebody; in the car it is a set of call buttons.
- **The car is detected, not assumed.** Android Auto publishes its connection state through a provider
  any app may read, and that is read directly rather than pulling in a whole library for one integer.
  The manifest declares the Android Auto package so the provider is visible at all on Android 11+ —
  without that it would quietly answer "not in a car" with no error to show for it.
- **Asked at every gesture, never cached**: plug the phone in, and the grid already on screen changes
  its mind on the next tap. Unplug it, and the old behaviour is back just as immediately.
- **Long-press opens the contact** while dialling is active, which is what a tap used to do. Multi-select,
  which long-press used to start, moves to the toolbar's new Favorites-only 「選択」. With dialling off,
  every gesture is exactly what it was — long-press still starts multi-select, taps still open contacts.
- A short **haptic** and the tile held visibly pressed make a placed call feel placed before the dialer
  has had time to come up.

#### Which number rings, decided in advance
A dialog you have to read is the thing being designed out, so **no picker is ever shown at dial time**.

- The number is resolved in order: the platform's **default number** for that contact, else one marked
  primary, else the first **mobile**, else the first number there is. A contact with **no** number opens
  instead of doing nothing at all.
- The choice is stored as **Android's own `IS_SUPER_PRIMARY` flag**, not as a preference of this app's.
  Every app honours it — the companion dialer, the system dialer, and Android Auto's own — so the number
  this app would call is the number anything else calls. It is read straight off the contacts provider,
  since the contact layer only carries the weaker per-row "primary" flag.
- **You are asked while there is time to answer**: when a contact with several numbers is starred — from
  the Favorites add dialog, from the selection menu's 「お気に入りに追加」, from the star on the contact
  screen, and on **save** from the editor (where the star is only an unsaved flag until then). A number
  already starred as the default inside the editor counts as an answer and is not asked about again.
- **A sweep for the ones never asked**: 「発信する番号を設定」 in the Favorites overflow walks every
  favourite that has several numbers and no default yet, one dialog at a time — skippable per contact,
  re-runnable, and offered once by itself the first time that tab is opened with dialling on.
- The call is handed to the companion dialer's own dial screen **by name**. A bare call intent raises the
  app chooser; going through that screen is what applies the **per-contact SIM**, so the badge on the tile
  is the SIM that actually dials, and it is where the dialer raises its on-phone call screen while
  projection owns the foreground. Without the call permission it falls back to the dialpad, prefilled.

#### Four ways to write a name in a row
Sorting by surname and displaying 「姓、名」 were one decision in the list layout; they are two.

- The row now offers **「名 姓」, 「名 姓（大文字）」 and 「姓（大文字） 名」** beside the existing
  「姓、名」 — ordinary fields in 「表示する項目と順序」, so tick one and untick the other.
- Each carries its **own font, weight, size and colour** slot like every other field, and each joins the
  list **next to its siblings** rather than at the bottom, so a layout saved before they existed still
  finds them where the other name fields are.
- **Only the surname is ever upper-cased**, never the given name; a company-only contact with neither
  part still falls back to its display name, left exactly as it is.
- The sort order is untouched — surname-first sorting and surname-last display no longer imply each other.

#### The contextual bar's menu was the last white text in the app
Selecting contacts and opening the selection bar's overflow gave **white** menu items — Share, Send SMS,
Send email, Create shortcut, Select all, Delete — on the black popup with its yellow border, the one menu
in the app that had never been painted. Menu popups draw their titles in the platform theme's colour,
which no runtime theming reaches. They now take the fork's own **menu-text colour**, the same control the
toolbar's overflow already followed, on both the contacts and the groups bar, repainted on every
selection change without stacking or staling.

## 1.6.0+086 — 2026-09-25

### 白い熊 連絡先

Everything added since `1.6.0+083`, still on **Fossify Contacts 1.6.0**. The フリガナ a contact is
sorted and searched by finally has an editor that matches the way Android stores it — and the rest of
the fields stop hiding behind a settings dialog.

#### A reading field per name item, the way every other editor has it
The editor offered **one** joined 「フリガナ」 box: whatever was typed into it was split on whitespace
and the parts *guessed* into the provider's three phonetic columns — first token the family name, last
the given name. A two-word reading came out right by luck; anything else came out wrong. And the box
appeared only on a contact that had already been saved, so a new contact could not be given a reading
at all.

- **Three fields now, one under each name field** — 名のフリガナ under 名, ミドルネームのフリガナ
  under ミドルネーム, 姓のフリガナ under 姓 — mapping **one field to one column**
  (`PHONETIC_GIVEN_NAME` / `PHONETIC_MIDDLE_NAME` / `PHONETIC_FAMILY_NAME`). Nothing is split on the
  way in and nothing is reassembled on the way out. They ask the keyboard for phonetic input, so kana
  is one tap away.
- **They are there on a new contact too.** The contact layer reports only success, not the new row's
  id, so the reading is written immediately after the insert onto the newest name row — identified by
  the name that was just saved, and dropped rather than misapplied if anything else slipped in
  between. That is the same careful path the vCard import already used; it is now one shared routine
  instead of two copies.
- **Each field follows its own name field**, so a reading appears together with the name item it
  belongs to — including when the pill below unfolds a hidden one.
- A contact stored **on the device only** still shows none of them: that row lives in the local
  database, which has no phonetic columns at all.

#### The reading on the contact screen
Viewing a contact now shows its **reading under the name**, joined in the order names are displayed in
(姓 first when that is how you read them), copyable on a long press like every other field, and simply
absent when there is nothing stored. Until now the reading was invisible everywhere except the editor,
even though it decides where the contact sits in the list.

#### A pill that unfolds every field
Which fields the editor draws is a saved mask, buried in 表示する項目の管理 — so prefix, middle name,
suffix, nickname, IM, website and ringtone were effectively invisible unless you went and ticked them.
A **pill at the bottom of the editor** now unfolds the lot for **that screen only**, and folds them
back on a second tap. The saved mask is never written, so the everyday editor stays short. The
structured-address *mode* is deliberately left alone — those rows are built in one shape or the other
when the screen opens, and switching them mid-edit would throw away what had been typed.

#### Fixes & behavior
- **A reading typed on its own is no longer lost.** It lives outside the contact record, so changing
  only the reading and backing out used to discard it without ever showing the "save before closing?"
  prompt.
- **Moving a contact to another storage source keeps its reading.** That move is an insert plus a
  delete, and the reading stayed behind on the row that was deleted.
- Three switches in Settings, all **on** by default, next to the existing "show all saved fields":
  the pill, the reading fields, and the reading on the contact screen.

## 1.6.0+083 — 2026-09-14

### 白い熊 連絡先

Everything added since `1.6.0+082`, still on **Fossify Contacts 1.6.0**. One feature, and it takes
both forks: entered from the dialer, this app now wears the dialer's bottom bar.

#### Entered from the dialer, wear the dialer's bar
Tapping 白い熊 電話's Contacts or Favorites tab already handed off to this app — but we arrived
wearing our own bar, so **the Recents tab vanished** and the only way back to the call history was to
back out of 連絡先 entirely. The tab set is now borrowed for the length of that visit.

- **The bar comes from the dialer, not from us.** The dialer sends its own visible-tab mask alongside
  the tab it wants, and the bar is laid out from that mask in the dialer's order — **Contacts |
  Favorites | Recents** — so the two bars match **tab for tab**, even when a tab is switched off over
  there. Groups steps out of both the bar and the pager for that session.
- **Opened from its own launcher icon, this app is untouched** — Contacts | Favorites | Groups,
  exactly as before. The borrowed bar belongs to the hand-off and to nothing else.
- **Recents is a doorway, not a page.** Tapping it starts the dialer on its call history and bounces
  the selection back to the page you were on. The swap carries **no animation** and **nothing is shut
  down**, so both apps stay warm and alternating taps read as tabs of one app rather than two app
  launches.
- **Pixel-identical, by construction.** The Recents entry borrows the dialer's own clock icon and
  「通話履歴」 label from shared code, so nothing new is drawn on either side and the two bars cannot
  drift apart.
- The mode lasts for **the life of the screen**: it survives a rotation or a trip through the
  background, and a hand-off into an already-running instance rebuilds the bar on the new shape.
  One edge to know: tapping this app's **launcher icon while it is already running** resumes it as it
  stands, so a hand-off session keeps the dialer's bar (and its hidden Groups tab) until you back out
  of the app.

Needs **both** forks installed — 白い熊 電話 `1.11.1+072` or later ships the sending side.

## 1.6.0+082 — 2026-09-14

### 白い熊 連絡先

Everything added since `1.6.0+081`, still on **Fossify Contacts 1.6.0**. The companion defect to the
last release: a backup carried the contacts but not what the app knows *about* them, so a restored
phone came up with an empty Favorites tab.

#### Favourites survive a backup and restore
A restored address book had no favourites at all — every contact came back unstarred, and the
Favorites tab was simply empty. The star was lost twice over: the exporter never wrote it, and the
importer wrote a hardcoded "not a favourite" over whatever arrived.

- **vCard has no property for a favourite** — the format never had the idea, and its `PREF` marks one
  phone number over another rather than one contact over another. Starred contacts now carry
  **`X-FAVORITE`**, written for every route out of the app: the in-app .vcf export, the
  `BACKUP_CONTACTS` broadcast, and the `contacts.vcf` inside a category ZIP.
- **Imports read it back leniently** — under `X-FAVOURITE` and `X-ANDROID-STARRED` as well as our own
  spelling, and counting any value but an explicit no, since some exporters write the property bare.
- Nothing else was needed underneath: the contact layer already read the star from the provider and
  wrote it back after an insert. Only the file in between had nothing to say.

#### A contact's custom ringtone comes across — when it still exists
Per-contact ringtones were dropped on the way out and overwritten with "none" on the way back in.
They now travel as **`X-CUSTOM-RINGTONE`**, and are restored **only if the URI still names something
on the importing phone**.

- A ringtone URI is a device-local id: `content://media/…/audio/media/1234` points at a different
  track — or at nothing — once the card is opened on another phone, and a contact holding a dead one
  **rings silently**. An unresolvable URI is dropped, and the contact keeps the default ringtone.
- The check asks the media provider for the track's type rather than trying to open it, because a
  provider must answer that whatever permissions the caller holds — so a missing media permission
  cannot make a live ringtone look dead. The stock default-ringtone pointers are accepted as they are.

#### Every other kind of date survives too
vCard names no date but a birthday and an anniversary, so an **「その他」 or custom-labelled event** had
nowhere to go and was quietly dropped. Those now travel as **`X-EVENT`** carrying the provider's own
string verbatim, so both a full date and a recurring day-and-month come back exactly as they went out.

#### Contacts with no phone number are no longer left out of a backup
A display filter was deciding what went into a file. **「電話番号のある連絡先のみ表示」** — a setting about
what the *list* shows — was also being applied to exports, and a contact with only an e-mail address or
only an address was left out of the backup **without a word**.

- It hit the **automatic backup always**, and a **manual export whenever every source was ticked**.
- All three paths that gather contacts for a file now ignore it: the manual export, the per-source
  counts in the export dialog — so the number beside each source matches what actually gets written —
  and the automatic backup.

#### For an address book already restored
A backup taken before this build has no favourite, ringtone or extra date in it to find, and may be
missing number-less contacts entirely. Install this build on **both** phones, take a fresh backup on
the old one, and import it on the new one **after deleting the contacts already restored there** — an
import only ever adds, so restoring on top of them gives you every contact twice.

## 1.6.0+081 — 2026-09-08

### 白い熊 連絡先

Everything added since `1.6.0+080`, still on **Fossify Contacts 1.6.0**. One release, one defect: a
backup taken with this app did not carry the フリガナ, so every restore quietly rebuilt the address book
in the wrong order.

#### The reading (フリガナ) now survives a backup and restore
Restoring onto a new phone left the kana rows nearly empty — contacts belonging under さ, は or ま turned
up in ＃ or under their Latin name, and the gojūon ordering the whole list is built around was gone.
Nothing was lost from the contacts themselves; the reading simply never left the old phone.

- **The reading lives only in the provider's phonetic-name columns**, which the underlying contact model
  does not carry — so the vCard writer had never seen it and wrote an `N` line with no reading in it.
  Every route out of the app funnels through that one writer: the in-app .vcf export, the
  `BACKUP_CONTACTS` broadcast, and the `contacts.vcf` inside a category ZIP.
- **Exports now carry it two ways.** `SORT-AS` on `N` is the vCard 4.0 standard, but it collapses a
  reading into a single opaque sort key; the `X-PHONETIC-LAST-/MIDDLE-/FIRST-NAME` properties — what
  Android's own exporter, Google Contacts and the Japanese phone makers write — keep the
  family・middle・given split intact. Both go into every card, so a backup reads correctly either way.
- **Imports read them back and write the phonetic columns**, preferring the split X- form and falling
  back to `SORT-AS` / `SORT-STRING`. A reading that arrives as one string is split the way the contact
  editor splits one you type, so the two always agree.
- The reading is attached to the row just inserted **only after the name on that row is checked against
  what was written** — a sync running in the background cannot be handed someone else's reading.

#### Per-contact sort-field overrides survive a restore too
The same defect in a different place. **「並び替え」 overrides** — sort this contact by its reading,
nickname or organization — were stored under the contacts provider's **lookup key**, which every device
mints for itself. They rode along inside a backup and then matched nothing on the new phone, silently:
an override that misses looks exactly like no override at all.

- Overrides are now keyed by the contact's **display name**, falling back to its first phone number and
  then to its id — all of which come through a vCard round trip unchanged.
- **Existing overrides move across automatically** on the next contacts refresh, so nothing has to be
  set a second time on a phone that already has them.

#### For an address book already restored
A phone restored from an older backup cannot get its readings back — they were never in that file.
Install this build on **both** phones, take a fresh backup on the old one, and import it on the new one
**after deleting the contacts already restored there**: an import only ever adds, so restoring on top of
them gives you every contact twice.

## 1.6.0+080 — 2026-09-04

### 白い熊 連絡先

Everything added since `1.6.0+079`, still on **Fossify Contacts 1.6.0**. This release implements the
sister-app automation contract **v2**, and fixes a long-standing defect that had been quietly breaking
the one automation this app is asked for most.

#### 自由作業盤's language switch was never hearing our answer — fixed
The companion task runner's **Japanese⇄English switch** asks this app to back the contacts up first and
refuses to run unless that backup reports success. It has been reading a **silence** rather than an
answer, on every attempt.

- The manifest's `<queries>` element listed only the two upstream Fossify packages — the ones kept so
  this fork installs side-by-side. **Neither automation caller was named.**
- Every reply this app sends is a broadcast aimed at the caller with `setPackage(…)`, and since Android
  11 a `setPackage` to a package the sender cannot *see* is discarded **silently**. The export ran, wrote
  the right file, reported the right result — into nothing.
- It is the failure that passes every test that does not check whether the answer arrived, and the
  element being *present* is why an audit of the manifest missed it.
- **Both callers (白い熊 自由作業盤 and 白い熊 応用管理) are now named**, with the reason recorded in the
  manifest so it is not trimmed back later.

#### The authorization token is now optional — and off by default
A pasted 48-character secret cannot survive a wipe, and restoring this app onto a clean phone is exactly
the case the automation now exists to serve. A gate that only works once the phone is already set up is
no gate for setting the phone up.

- **Automation is now ON by default**; the master switch stays, because being able to close one app off
  is the point of having a switch at all.
- **New: 「認証トークンを使う？」, default OFF** — in 白い熊 連絡先 UI → **Export / Import** → 自動化,
  directly under 「自動化エクスポート」.
- **The token row is hidden unless that switch is on.** A secret sitting under an off switch only invites
  being pasted somewhere it will do nothing.
- **A token sent to the app when it is not required is ignored, never refused.** Tokens outlive the
  setting they were pasted for, and half a backup batch failing because one app's switch moved is exactly
  the friction the change removes.
- All three entry points — `BACKUP_CONTACTS`, `EXPORT_STATE`/`LIST_CATEGORIES`/`CANCEL_EXPORT`, and the
  new data door — now answer through **one** gate, so "disabled" and "bad token" cannot drift apart.
- The new preference is **excluded from export**, alongside the token and the enable switch: restoring a
  backup must never quietly relax this device's own security state.

#### A wiped phone can be put back — the data door
A new provider lets the app-manager fork (白い熊 応用管理) back up this app's *data*, not just its APK,
and restore it onto a phone where nothing has been set up yet.

- **`describe` · `export` · `import` · `cancel`.** `describe` answers what this app holds without
  exporting anything, so a list can be drawn — and compatibility judged — before any bytes move.
- **Callers are identified three ways: exact package name (never a prefix), the uid the kernel reports,
  and a pinned signing certificate.** A package name is not a namespace anyone owns, so a prefix test
  would have been weaker than the token it replaces.
- **The payload travels through a file handle the caller opens**, not a path. The backup is encrypted and
  checksummed per file it knows about, so a file dropped in from outside would sit in plaintext inside an
  otherwise encrypted archive and be unverified rather than verified.
- **Restoring exists only here.** It is never reachable by broadcast: an import overwrites this app's
  data, and the broadcast surface cannot tell who is calling.
- Long work runs in a foreground service, because a backgrounded app writing for minutes is frozen
  mid-stream on this phone — which yields a truncated archive underneath a success reply, the one failure
  indistinguishable from a good backup until the day it is needed.
- A refusal is always returned as a message, never thrown across the boundary.

#### Known limitation — restoring contacts onto a *freshly installed* app
Settings and fonts restore onto a clean phone without ceremony. **Contacts cannot**, yet: writing them
goes through the system contacts provider, which needs the `WRITE_CONTACTS` runtime permission, and an
app that has just been installed and never opened holds no runtime permissions at all. The import fails
honestly rather than reporting a success it did not achieve — but it will fail until the permission is
granted by hand. Granting it, or opening the app once and granting it there, is enough.

## 1.6.0+079 — 2026-08-16

### 白い熊 連絡先

Everything added since `1.6.0+76`, still on **Fossify Contacts 1.6.0**. One visible change and one to
how builds are named. From this release the fork's build counter is **zero-padded to three digits**,
so `1.6.0+76` is followed by `1.6.0+079` — the earlier tags stay as they were published.

#### 写真の上のアイコン — the icons over a contact's photo stop merging into it
A contact screen draws its icons straight on top of the photo, and on this palette a photo-less
contact is a solid pure-yellow placeholder — so a yellow icon over it was invisible, and stock white
was the only thing that read. Those icons are now the accent, over a halo in the background color.

- **The halo is the icon's own shape, not a box.** The glyph is stamped 16 times around a circle of
  the halo's radius in the outline color, then drawn on top in its fill color; at every width offered
  the stamps overlap, so the ring reads as one solid edge that traces the arrow, the star, the ⋮.
- **Covered on the view *and* edit screens:** the top bar's back arrow, edit, share, delete and
  overflow icons, plus the actions on the photo's bottom edge — favorite, call, SMS, email, and the
  edit screen's change-photo camera.
- **Re-entering a screen never thickens it.** The composed icon keeps the drawable it was built from,
  so the repaint that runs on every resume re-renders from the original instead of haloing the halo.
- The field icons *below* the photo are deliberately untouched — they sit on the background and
  already follow the foundation text color.
- **New section in 白い熊 連絡先 UI: 写真の上のアイコン**, between 上部バー and 頭文字セクション —
  a color for the top-bar icons, a color for the action icons, the halo's **thickness in dp**
  (0–8, default 2; 0 turns it off) and the halo's **color**. The two icon colors inherit from
  PRIMARY and the halo from BACKGROUND, so the palette still cascades until a slot is overridden.

#### The fork build counter is zero-padded to three digits
- **Every name the counter appears in now renders `+079`, not `+79`** — the version shown in the app,
  the APK filename, and the release tag cut from it. They sort in build order instead of lexically,
  where `+100` came before `+79`. It also puts this repo in line with the sister apps, which had
  already migrated.
- `gradle.properties` deliberately keeps the plain integer (the build task's auto-increment rewrites
  that literal), and `versionCode` still computes as `VERSION_CODE * 10000 + BUILD_NUMBER`, so
  upgrade ordering is untouched. The padding is applied once, where the version name is built.

## 1.6.0+76 — 2026-07-31

### 白い熊 連絡先

Everything added since `1.6.0+75`, still on **Fossify Contacts 1.6.0**. Two changes to the 保存復元
contract: the categories now state their own default, and a running export can be stopped from outside.

#### `LIST_CATEGORIES` states each category's default
白い熊 自由作業盤's 保存復元 project redraws its backup-item picker from this app's reply every time it
is opened, so whether an item starts ticked is this app's answer to give, not the picker's to guess.

- **Every line is now `id<TAB>label<TAB>parent<TAB>on|off`** — the contract's optional fourth field.
  The fields are positional, so the third is always present and **empty for a top-level item**; for a
  sub-option it is still its parent's id, and the line still follows the parent's.
- **Nothing in this app is `off`.** The rule is for data that is large, derived *and* re-creatable — a
  regenerable thumbnail cache, downloaded map tiles — and every category here (settings, fonts,
  contacts) is small and irreplaceable. Sending `on` still matters: it is the app stating a default
  rather than the picker assuming one, and any category added later inherits a field already there.
- `SettingsExport.Item` carries the answer as **`defaultOn`** (defaulting to `true`), with
  `Item.defaultSelection` as the single source of "what starts ticked".
- **The in-app Export / Import sheet seeds from the same flag**, so that sheet and the automation
  picker open on identical ticks.
- An **absent `items` extra** now resolves to `defaultSelection` rather than "every id" — identical
  today, and still correct the moment anything goes `off`.

#### `CANCEL_EXPORT` — a running export can be stopped
保存復元's 中止 button used to only stop *listening*, so a cancelled run carried on to the end and
delivered a backup that had been stopped. It now fires a real cancel at the app.

- **`shiroikuma.renrakusaki.action.CANCEL_EXPORT`**, a third action on the **same exported receiver**:
  the export runs inside that receiver, so the stop signal arrives at a component the caller can
  already reach — nothing has to start a non-exported service. Extras: `token` (the same gate as the
  other two) and an optional `reply_id` (absent = the export that is running, unambiguous because two
  at once are forbidden).
- **Fire-and-forget:** it sends no reply of its own, not even `OK:`.
- **Safe to send at any time.** With nothing running, after the export already finished, or naming a
  different `reply_id`, it is a **silent no-op** — not an error, not a reply, not a crash.
- **It unwinds at the next boundary, never mid-`write()`.** A `@Volatile` flag on the receiver's
  companion — a `BroadcastReceiver` is a fresh instance per delivery, so the run's state cannot live
  on the instance — is polled before every ZIP entry, and once more after the vCards are built, the
  long part of a run, so a cancel during the contact conversion keeps all of it out of the archive.
  No thread interruption, no `System.exit`.
- **The terminal reply still arrives:** `ERROR:cancelled` for the original request, through the normal
  reply broadcast, behind the same `AtomicBoolean` that already prevents a double-fire — sent even
  though nobody may still be listening, since it is what proves the run ended rather than continuing
  unseen.

#### A run that does not finish leaves nothing behind
- **`Target.discard()`**, called from the `finally` that already handles every failure, so a cancel
  and a real error end the same way: the destination is created before the first byte, so it is taken
  back. The backup directory is left exactly as it was found, never holding a short ZIP that looks
  like a backup.
- Backing it, **`deleteBackupFile()`** undoes `openBackupOutputStream` through the same three writers
  in the same order — persisted SAF grant, MediaStore row, plain file — because which one created the
  file is not knowable afterwards, and `File.delete()` silently fails on a MediaStore-owned entry
  under `Download/` or `Documents/`.
- **No `.part` stage**, deliberately: MediaStore rewrites a `DISPLAY_NAME` whose extension disagrees
  with the MIME type, so `…zip.part` would land as `…zip.part.zip`. Deleting the destination gives the
  same guarantee the `.part` convention exists to provide.

## 1.6.0+75 — 2026-07-25

### 白い熊 連絡先

Everything added since `1.6.0+67`, still on **Fossify Contacts 1.6.0** (upstream has not cut a new
release; `main` was synced to its latest maintenance commits).

#### The 保存復元 state-export contract
白い熊 自由作業盤's 保存復元 project backs up every sister app in one run. This build implements its
wire contract, so 連絡先 joins the batch.

- **`shiroikuma.renrakusaki.action.EXPORT_STATE`** — runs the same category ZIP as the Export /
  Import panel, **headlessly**: no Activity, no interaction. Extras: `token`, optional `path` (an
  absolute directory that **overrides** the configured export folder, created if missing), optional
  `items` (comma-separated category ids; absent means everything), optional `progress_action`, plus
  `reply_action` / `reply_package` / `reply_id`. Directory precedence is `path` → the configured
  export folder → `ERROR:no-directory`.
- **`shiroikuma.renrakusaki.action.LIST_CATEGORIES`** — instant, token-gated; replies `OK:` plus one
  `id<TAB>label` line per selectable item, a **sub-option** adding a third `parent-id` field after
  its parent's line so the caller can render it indented and make it follow the parent's toggle.
- **The reply:** `OK:<absolute path>|<bytes>|<human size>|<n> categories`, or `ERROR:<reason>` with
  `automation disabled` and `bad token` reported distinctly. Exactly one terminal reply per request,
  behind an `AtomicBoolean`, sent as a plain broadcast carrying `reply_id` + `result` with
  `FLAG_INCLUDE_STOPPED_PACKAGES`. Both byte forms are computed here, since the caller cannot stat
  the file.
- **Progress broadcasts** while exporting — **real counts, never a percentage**: `text` is the
  numbers-first line (`連絡先 123/456`, `区分 1/3 — 設定`) alongside `current` / `total` / `unit` as
  structured extras, throttled to at most one per 500 ms with an unthrottled final one at
  completion. Fed by a new per-contact callback on `VcfExporter`.
- Verified live on the Mate XT: a headless export wrote a valid 4.7 MB ZIP to an overridden path,
  `items` subsets and unknown ids behaved (unknown ids write **nothing**), the no-directory branch
  replied without writing, progress fired 605 ms and 502 ms apart, and every one of ten requests
  produced exactly one reply. The ordered-broadcast result is severed **even for a shell caller**
  (dumpsys shows a phantom record finishing empty beside the real one) and app-originated extras come
  back `STRIPPED`, so the reply text is readable only by the receiving app — which is precisely why
  the contract mandates the reply broadcast.

#### Export / Import — sub-options and a single panel
- **Sub-options:** the flat category enum became a parent/child model. `settings.fonts` is dotted
  under `settings`, and picking a **parent alone means that category's own data only** — its parts
  are separate ids, included only when asked for. Import applies the parts independently, so
  restoring font files without the prefs that reference them (or the reverse) is a valid choice.
- A **pre-sub-option ZIP is still recognised** by its entries, so older backups restore unchanged.
- **The section is two rows** — the export folder, and the row that opens the panel (its value line
  reports the last export). Everything selectable moved **into** the panel: the 全選択 master toggle,
  the category checklist with sub-options indented under their parent, and the one-shot VCF actions.
  The panel's buttons are Export / Import / Cancel. This matches the jami fork's layout.
- **Backup filenames are now `shiroikuma-renrakusaki_<yyyy-MM-dd_HH-mm-ss>.zip`** — version-free, so
  a backup is identified by when it was taken. The build that wrote it is recorded inside, as
  `manifest.json`'s `appVersion`. Older version-bearing names still match the discovery prefix, so
  the last-export line keeps finding them.
- The export core is **callable headlessly** — `exportBlocking(context, items, out, onProgress)`
  takes a `Context` instead of a `SimpleActivity`, with the panel and the receiver as two thin
  callers rather than duplicated logic. The configured export folder moved into `SettingsExport`, so
  both resolve the same one.

#### Automation UI
- The automation controls live **inside the Export / Import section**, directly below the export
  rows they drive — not in a section of their own — matching every sister app.
- **A master switch** (default off) labelled 自動化エクスポート, with a one-line description
  explaining that sister-app tasks may trigger this app's export through the token-gated intent.
- **A token row** showing the token **abbreviated** (`ad81fc6f…7a44a0dc`), copying it **in full** on
  tap with a confirmation toast, and carrying a **Regenerate** action on the right that warns pasted
  copies stop working until the new token is pasted into 自由作業盤. Copying deliberately avoids
  commons' `copyToClipboard`, which would toast the secret straight back onto the screen.
- The token still never travels in a backup: `automation_token` and `automation_enabled` stay in
  `PREFS_EXCLUDE`, verified by unzipping a headless export and grepping for the live token.

#### UI density
- **Rows are packed tight.** `indentRow` — the choke point all fourteen row builders pass through —
  now replaces the commons row style's 20 dp top/bottom padding with 4 dp, reclaiming 32 dp per row
  across the whole 白い熊 連絡先 UI page and the Export / Import panel. Section headers keep their
  spacing, since with rows this tight they are what separates one section from the next.

#### Fixes & packaging
- `openBackupOutputStream` takes a **MIME type**, so a state ZIP written under `Download/` or
  `Documents/` is no longer registered to MediaStore as `text/x-vcard`.
- Both exported receivers carry `tools:ignore="ExportedReceiver"` — the caller cannot hold a
  permission, so the token is the gate — which makes `lintFossRelease` pass again.
- `VcfExporter`'s progress callback is a **constructor** parameter, leaving `exportContacts`'
  signature (and its detekt baseline entries, which key on the full signature) untouched.
- **Upstream sync:** `main` fast-forwarded onto the latest FossifyOrg/Contacts maintenance commits —
  AGP 9.2.1 → 9.3.0, KSP 2.3.8 → 2.3.10, Gradle wrapper 9.5.1 → 9.6.1, refreshed lint baselines, and
  Belarusian, Persian, French, Hungarian, Portuguese (Portugal) and Romanian translations. All 39
  fork commits replayed with no conflicts; upstream still pins Commons 6.1.6, so the patched
  `6.1.6-sk7` pin is unchanged.

## 1.6.0+67 — 2026-07-23

### 白い熊 連絡先

Everything added since `1.6.0+44`, still on **Fossify Contacts 1.6.0**.

#### Major features
- **Japanese-aware sorting & letter sections:** sort keys starting with kana bucket into **gojūon
  rows** (あ か さ た な は ま や ら わ — voiced, semi-voiced and small kana fold into their base
  row, ん joins the わ row), Latin keys bucket A–Z after diacritic folding, everything else lands
  in ＃; section order kana → A–Z → ＃. Driven by the provider's **phonetic reading (フリガナ)**,
  loaded per refresh and editable as a proper Reading field in the contact editor.
- **Per-contact sort-field override:** a long-press "Sort by" picker (default / reading / nickname /
  organization), stored against the provider lookup key so it survives contact edits.
- **詳 detail list mode:** each contact's **last call and last SMS**, read straight from the system
  call-log and SMS providers (new `READ_CALL_LOG` / `READ_SMS` runtime permissions, requested only
  when the mode is enabled). Numbers are matched by their trailing digits so differing country-code
  formats still match.
- **Configurable detail timestamps:** Japanese readings (午前九時), the system date/time format, or
  plain 24-/12-hour clocks; non-Japanese modes prefix a numeric date on other days, with custom
  patterns for **today / this year / older** entered via a new pattern-input dialog.
- **Export / Import page:** category-based export to a plain-file ZIP — `settings.json` (every
  preference, typed) and **contacts as .vcf** — with per-category selection on both sides, a
  remembered export folder, last-export display, and a restart prompt after import.
- **`BACKUP_CONTACTS` automation broadcast** for the companion task runner (白い熊 自由作業盤): a
  token-gated, exported receiver runs a **full .vcf export of every contact source to any absolute
  path** (directory or file). The backup buffers the vCards in memory first and then writes, so a
  reported success means the file actually landed.

#### Automation reply channel (the EMUI saga)
- The backup replies `OK:<absolute written file>` / `ERROR:<reason>` on **every** terminal outcome —
  automation off, wrong token, missing/relative path, export failure, success — exactly once, via a
  **plain reply broadcast** described by `reply_action` / `reply_package` / `reply_id` string extras
  and answered with the echoed `reply_id` + `result`.
- That design is the survivor of live-verified EMUI failures: EMUI **severs the ordered-broadcast
  result channel** between third-party apps (the caller's `resultTo` is finished empty in ~10 ms
  while a severed copy runs on the `bgthirdapp` queue), **drops any broadcast carrying a live
  Binder** (`ResultReceiver`), and lets a `PendingIntent` reply fire into the void. `setResultData`
  is still set for AOSP correctness.
- Settings → **Automation** section: enable toggle, tap-to-copy / hold-to-regenerate token, and an
  **All files access** row (`MANAGE_EXTERNAL_STORAGE`) for backup targets outside
  Download/Documents.

#### UI & theming
- **Letter-section header theming:** header color/font, vertical padding, underline color +
  thickness, top divider color + thickness, and a group-by-letter toggle.
- **Per-tab list colors** and a "List rows" theming group.
- **詳 detail-line theming:** separate controls for the last-call and last-message lines.
- **Application language** setting (in-app locale via `AppCompatDelegate.setApplicationLocales`),
  persisted below Android 13 by the `autoStoreLocales` service.
- "Lastname, Firstname" display option and a theme switch list row.

#### Fixes & behavior
- The per-contact SIM `sim_slot` provider query **never throws** — a dialer query against a bad or
  missing contact now returns empty instead of crashing the caller.

#### Packaging
- Patched Commons pin bumped `6.1.6-sk5` → **`6.1.6-sk7`** (styled toasts, stale-source import
  fallback).
- New `androidx-documentfile` dependency for the export/import SAF work.

## 1.6.0+44 — 2026-06-30

### 白い熊 連絡先

First published release of the fork, built on **Fossify Contacts 1.6.0**. Everything below is added
on top of stock.

#### Major features
- **Granular Theme & Colors system** with a pure black `#000000` + pure yellow `#FFFF00` default
  palette (never material yellow `#FFEB3B`).
- **Fully configurable contacts list:** choose which fields are shown, reorder them, and arrange them
  into **1–4 columns** via one-tap 一二三四 per-row buttons — each field carrying its own font, size,
  and color.
- **Per-contact default SIM:** a SIM badge in the list, a picker from the long-press (CAB) menu, and a
  content provider that exposes the choice to the companion dialer so it auto-selects the right SIM.
- **View contact → "show all saved fields"** option that ignores the shown-fields mask.

#### UI & theming
- Black/yellow launcher icon — a yellow-traced figure on black (50% size).
- Configurable **top-bar**, **search action-icon**, and **overflow-menu** colors.
- Configurable contact **phone-number** color.
- **Per-element font** selection in the color pickers.
- **Alpha slider** on every color picker.
- **Recently-used colors** row in the color picker.
- Configurable contacts-list **thumbnail size** with a live preview.
- Contacts-list **row spacing**, **dividers** (including between columns), and a configurable column
  spacer for left-flowing multi-column layouts.
- Custom **人** placeholder icon for contacts without a photo.
- Contact name reset to **full opacity** (WYSIWYG), matching the number.
- The 白い熊 連絡先 settings page reorganized into a cascading, indented section layout.

#### Integrations
- **Tab hand-off from our Phone fork** (`shiroikuma.denwa`): launches this app directly on the
  **Contacts** or **Favorites** tab via the `shiroikuma_open_tab` intent extra — honored at first
  launch and delivered to a running instance via `onNewIntent`.

#### Packaging & side-by-side
- Rebranded to app id **`shiroikuma.renrakusaki`** (label 白い熊 連絡先, English + Japanese) so it
  installs **side-by-side** with the official build; the Kotlin namespace stays `org.fossify.contacts`
  to keep upstream rebases clean.
- Builds against a **patched Fossify Commons** (`6.1.6-sk5`) from `mavenLocal` that strips upstream's
  anti-tamper "fake version" / sideloading checks and adds black/yellow CAB & menu fixes.
- Custom fork build pipeline: `buildFoss` produces the signed `fossRelease` APK, copies it to `~/tmp/`,
  and auto-increments the fork build number. Fork version name is `<VERSION_NAME>+<BUILD_NUMBER>` and
  the effective `versionCode` is `VERSION_CODE * 10000 + BUILD_NUMBER`, keeping upgrades monotonic
  across upstream bumps.

#### Fixes & behavior
- Fixed `INSTALL_FAILED_CONFLICTING_PROVIDER` (distinct provider authority) so the fork installs
  alongside upstream.
- Removed the Commons "fake version" sideloading dialog app-wide — first neutralized at the splash and
  app-wide, then obsoleted entirely by linking the patched Commons.
- De-branded the GitHub new-issue form to this fork.

---
