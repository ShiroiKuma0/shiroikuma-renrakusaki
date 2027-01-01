package org.fossify.contacts.helpers

import org.fossify.commons.helpers.SHOW_ADDRESSES_FIELD
import org.fossify.commons.helpers.SHOW_CONTACT_SOURCE_FIELD
import org.fossify.commons.helpers.SHOW_EMAILS_FIELD
import org.fossify.commons.helpers.SHOW_EVENTS_FIELD
import org.fossify.commons.helpers.SHOW_FIRST_NAME_FIELD
import org.fossify.commons.helpers.SHOW_GROUPS_FIELD
import org.fossify.commons.helpers.SHOW_IMS_FIELD
import org.fossify.commons.helpers.SHOW_MIDDLE_NAME_FIELD
import org.fossify.commons.helpers.SHOW_NICKNAME_FIELD
import org.fossify.commons.helpers.SHOW_NOTES_FIELD
import org.fossify.commons.helpers.SHOW_ORGANIZATION_FIELD
import org.fossify.commons.helpers.SHOW_PHONE_NUMBERS_FIELD
import org.fossify.commons.helpers.SHOW_PREFIX_FIELD
import org.fossify.commons.helpers.SHOW_RINGTONE_FIELD
import org.fossify.commons.helpers.SHOW_STRUCTURED_ADDRESSES_FIELD
import org.fossify.commons.helpers.SHOW_SUFFIX_FIELD
import org.fossify.commons.helpers.SHOW_SURNAME_FIELD
import org.fossify.commons.helpers.SHOW_WEBSITES_FIELD
import org.fossify.commons.helpers.TAB_CALL_HISTORY
import org.fossify.commons.helpers.TAB_CONTACTS
import org.fossify.commons.helpers.TAB_FAVORITES
import org.fossify.commons.helpers.TAB_GROUPS
import org.joda.time.DateTime

const val GROUP = "group"
const val IS_FROM_SIMPLE_CONTACTS = "is_from_simple_contacts"
const val ADD_NEW_CONTACT_NUMBER = "add_new_contact_number"
const val DEFAULT_FILE_NAME = "contacts.vcf"
const val AVOID_CHANGING_TEXT_TAG = "avoid_changing_text_tag"
const val AVOID_CHANGING_VISIBILITY_TAG = "avoid_changing_visibility_tag"
const val FORMAT_PHONE_NUMBERS = "format_phone_numbers"

// When on, ViewContactActivity ignores the per-field "Manage shown contact fields" mask and
// shows every field a contact actually has. Configurable from Settings.
const val SHOW_ALL_FIELDS_WHEN_VIEWING = "show_all_fields_when_viewing"

// When on, viewing a contact shows its reading (フリガナ) under the name. Configurable from Settings.
const val SHOW_READING_WHEN_VIEWING = "show_reading_when_viewing"

// When on, the edit screen carries a reading (フリガナ) field under each name field, written to the
// provider's phonetic-name columns. Configurable from Settings.
const val SHOW_READING_FIELDS = "show_reading_fields"

// When on, the edit screen carries a pill that reveals every field the mask hides, for that screen
// only. Configurable from Settings.
const val SHOW_REVEAL_FIELDS_PILL = "show_reveal_fields_pill"

// Configurable contacts-list rows: which fields show, in what order, and how they wrap into columns.
// Encoded by ContactsListConfig as "key:checked:sameLine" entries joined by "|".
const val CONTACTS_LIST_FIELDS = "contacts_list_fields"

// Bumped on any contacts-list field/styling edit so MainActivity knows to rebuild the list.
const val CONTACTS_LIST_REVISION = "contacts_list_revision"

// One-time flip of stored layouts from the stock display name to "Lastname, Firstname" done.
const val SURNAME_FIRST_DEFAULT_APPLIED = "surname_first_default_applied"

// Main contacts list: gap between rows (dp), the horizontal divider between rows and the vertical divider
// between columns (dp, 0 = off). All three apply to both the single-column list and the 2–4 column grid.
const val CONTACTS_LIST_SPACING = "contacts_list_spacing"
const val CONTACTS_LIST_DIVIDER_THICKNESS = "contacts_list_divider_thickness"
const val CONTACTS_LIST_VDIVIDER_THICKNESS = "contacts_list_vdivider_thickness"
const val DEFAULT_CONTACTS_LIST_SPACING_DP = 2 // matches the stock tiny_margin row gap
const val MAX_CONTACTS_LIST_SPACING_DP = 40
const val MAX_CONTACTS_LIST_DIVIDER_DP = 12

// Int extra (a commons TAB_* mask) telling MainActivity which tab to open;
// sent by our Phone fork (shiroikuma-denwa) when its Contacts/Favorites tabs hand off to this app.
const val OPEN_TAB_INTENT_EXTRA = "shiroikuma_open_tab"

// The bottom bar shared by 連絡先, 電話 and 臨電話 (2026-11-17): Favorites, Contacts, 電話, 臨電話 — the same
// four tabs in the same order in all three apps, however this one was opened. The first two are our
// pages; 電話 (TAB_CALL_HISTORY) only hands over to denwa's call history and 臨電話 (TAB_RINDENWA, a bar-only
// id of ours) to Rindenwa's. A tab whose app is not installed is left out.
// The earlier "wear the dialer's tab mask" model (extra shiroikuma_dialer_tabs) is gone; the extra is ignored.
const val TAB_RINDENWA = 1 shl 20
val barTabsList = listOf(TAB_FAVORITES, TAB_CONTACTS, TAB_CALL_HISTORY, TAB_RINDENWA)
// The pager behind the bar, in bar order; Groups has no tab and comes last (Config.showGroupsPage).
val pagerTabsList = listOf(TAB_FAVORITES, TAB_CONTACTS, TAB_GROUPS)

// Our Phone fork, release then debug — the mirror of denwa's `contactsAppPackages`.
val dialerAppPackages = arrayListOf("shiroikuma.denwa", "shiroikuma.denwa.debug")
// Denwa's Recents, narrowed: the numbers to keep (ArrayList<String>) and the name to show for the filter.
// Sent with OPEN_TAB_INTENT_EXTRA = TAB_CALL_HISTORY by the contact screen's 発着信履歴. Keep in sync with denwa.
const val RECENTS_FILTER_NUMBERS_EXTRA = "shiroikuma_recents_filter_numbers"
const val RECENTS_FILTER_NAME_EXTRA = "shiroikuma_recents_filter_name"

const val DIALER_APP_MAIN_ACTIVITY = "org.fossify.phone.activities.MainActivity"

// denwa's dial screen. A call we place goes through THIS component explicitly — never a bare
// ACTION_CALL, which raises the app chooser (and once cost 白い熊 his dialer default). It is also
// where denwa applies the per-contact SIM and where it raises its own call screen while the phone
// is projecting to a car, so a call placed any other way loses both.
const val DIALER_APP_DIALER_ACTIVITY = "org.fossify.phone.activities.DialerActivity"

// denwa's dialpad. DialerActivity answers ACTION_CALL and nothing else — handed an ACTION_DIAL it
// toasts "an unknown error occurred" and finishes — so the no-permission fallback goes here, where
// the DIAL filters actually live, and arrives as a dialpad with the number already in it.
const val DIALER_APP_DIALPAD_ACTIVITY = "org.fossify.phone.activities.DialpadActivity"

// Tapping a favorite places a call instead of opening the contact: never, only while the phone is
// projecting to a car (the default — a grid of faces at the desk should not be a minefield), or
// always. Decided per gesture, so connecting the car takes effect on the very next tap.
const val TAP_FAVORITE_TO_CALL = "tap_favorite_to_call"
const val TAP_TO_CALL_NEVER = 0
const val TAP_TO_CALL_IN_CAR = 1
const val TAP_TO_CALL_ALWAYS = 2

// The one-time offer to give every favorite with several numbers a default one has been made.
const val FAVORITE_NUMBERS_SWEEP_OFFERED = "favorite_numbers_sweep_offered"

// Contact thumbnail (photo) size in the main Contacts list rows, in dp.
const val CONTACTS_LIST_THUMBNAIL_SIZE = "contacts_list_thumbnail_size"
const val DEFAULT_CONTACTS_LIST_THUMBNAIL_DP = 40 // matches the stock list_icon_size_medium
const val MIN_CONTACTS_LIST_THUMBNAIL_DP = 16
const val MAX_CONTACTS_LIST_THUMBNAIL_DP = 96

// Number of contacts shown per row in the main Contacts list (1 = list, 2–4 = grid). Set via the toolbar buttons.
const val CONTACTS_LIST_COLUMNS = "contacts_list_columns"
const val DEFAULT_CONTACTS_LIST_COLUMNS = 1
const val MAX_CONTACTS_LIST_COLUMNS = 4

// 詳 detail mode: single-column rows with last-call / last-SMS lines appended. Toggled by the 詳
// toolbar button (which overrides the 一二三四 column choice while on).
const val CONTACTS_LIST_DETAIL_MODE = "contacts_list_detail_mode"

// Timestamp format of the 詳 lines (TIME_FORMAT_* in TimeFormats.kt); default Japanese readings.
const val DETAIL_TIME_FORMAT = "detail_time_format"

// Editable SimpleDateFormat patterns for the 24-/12-hour detail formats, one per age bracket
// (today / earlier this year / older). Keys are suffixed with the mode int, so each mode keeps
// its own set; "" = the mode's built-in default (see defaultDetailPattern).
const val DETAIL_PATTERN_TODAY_PREFIX = "detail_pattern_today_"
const val DETAIL_PATTERN_YEAR_PREFIX = "detail_pattern_year_"
const val DETAIL_PATTERN_OLDER_PREFIX = "detail_pattern_older_"

// Letter sections on the main Contacts list: contacts grouped under big underlined per-letter headers
// (the denwa call-history look), each section foldable by tapping its header. Folded is the default;
// the set of expanded section titles persists. The 1–4 column layout applies within each section.
const val CONTACTS_LIST_GROUPED = "contacts_list_grouped"
const val EXPANDED_CONTACT_SECTIONS = "expanded_contact_sections"
const val CONTACTS_SECTION_UNDERLINE_THICKNESS = "contacts_section_underline_thickness"
const val CONTACTS_SECTION_DIVIDER_THICKNESS = "contacts_section_divider_thickness"
const val CONTACTS_SECTION_PADDING = "contacts_section_padding"
const val DEFAULT_SECTION_UNDERLINE_DP = 4
const val DEFAULT_SECTION_DIVIDER_DP = 0
const val DEFAULT_SECTION_PADDING_DP = 4
const val MAX_SECTION_PADDING_DP = 24

// Text placed between two fields that share a line (a "moved-right" column). Default: a comma.
// NOTE: this must NOT match ThemeSlot.COLUMN_SPACER.key ("contacts_list_column_spacer", which stores the
// spacer's color as an Int) — sharing one key makes getString()/getInt() collide and crash on read.
const val CONTACTS_LIST_COLUMN_SPACER = "contacts_list_spacer_text"
const val DEFAULT_CONTACTS_LIST_COLUMN_SPACER = ","
const val ALL_CONTACT_FIELDS = SHOW_PREFIX_FIELD or SHOW_FIRST_NAME_FIELD or SHOW_MIDDLE_NAME_FIELD or
    SHOW_SURNAME_FIELD or SHOW_SUFFIX_FIELD or SHOW_NICKNAME_FIELD or SHOW_PHONE_NUMBERS_FIELD or
    SHOW_EMAILS_FIELD or SHOW_ADDRESSES_FIELD or SHOW_IMS_FIELD or SHOW_STRUCTURED_ADDRESSES_FIELD or
    SHOW_EVENTS_FIELD or SHOW_NOTES_FIELD or SHOW_ORGANIZATION_FIELD or SHOW_WEBSITES_FIELD or
    SHOW_GROUPS_FIELD or SHOW_CONTACT_SOURCE_FIELD or SHOW_RINGTONE_FIELD

// Icons drawn on top of a contact's photo (the contact screen's top-bar icons and the action icons
// sitting on the photo's bottom edge): the width of the halo drawn behind them, in dp (0 = no halo).
// A contact photo is often a solid placeholder in the accent color, which a same-colored icon
// disappears into — the halo is what keeps them apart.
const val PHOTO_ICON_OUTLINE_THICKNESS = "photo_icon_outline_thickness"
const val DEFAULT_PHOTO_ICON_OUTLINE_DP = 2
const val MAX_PHOTO_ICON_OUTLINE_DP = 8

// Granular theming
const val THEME_V1_SEEDED = "theme_v1_seeded"
const val PURE_YELLOW_MIGRATED = "pure_yellow_migrated" // one-time #FFEB3B → #FFFF00 rewrite done
const val THEME_UNSET = Int.MIN_VALUE // a slot with this stored value follows its inherited default

// Per-contact sort-field override: one entry per contact (keyed device-independently by
// sortFieldKeyFor — "name:", "num:" or the "contact:<contactId>" fallback), value = which field
// supplies the sort/bucketing key in the grouped Contacts list. Absent/DEFAULT = reading if present,
// else the name per the global sort setting. Entries older builds wrote under the provider lookup key
// are moved onto the new keys by migrateSortFieldKeys on every contacts refresh.
const val SORT_FIELD_PREFIX = "sort_field_"
const val SORT_FIELD_DEFAULT = 0
const val SORT_FIELD_READING = 1
const val SORT_FIELD_NICKNAME = 2
const val SORT_FIELD_ORGANIZATION = 3

// Per-contact default SIM: one entry per phone number (keyed by the number), value = SIM slot (1 or 2).
// Read by our Phone fork (shiroikuma-denwa) via MyContactsContentProvider to pick the SIM for
// outgoing calls, including from Android Auto. Absent/0 = no preference.
const val SIM_SLOT_PREFIX = "sim_slot_"
const val SIM_SLOT_PROVIDER_PATH = "sim_slot" // ContentProvider path denwa queries (number → slot)
const val PHOTO_PROVIDER_PATH = "photo" // ContentProvider path serving a private contact's picture: photo/<id>

// Per-element fonts: one entry per text slot, keyed by the slot key.
const val FONT_FAMILY_PREFIX = "font_family_" // String, "" = system/global default
const val FONT_WEIGHT_PREFIX = "font_weight_" // Int, 0 = default, else 100..900
const val FONT_SIZE_PREFIX = "font_size_"     // Int sp, 0 = default
const val MAX_FONT_SIZE_SP = 40

const val AUTOMATIC_BACKUP_REQUEST_CODE = 10001
const val AUTO_BACKUP_INTERVAL_IN_DAYS = 1

// On-demand backup over a token-gated broadcast, sent by our automation fork (shiroikuma-jiyusagyoban)
// before risky system operations — EMUI recreates contacts2.db on a system-locale change, which wiped
// every contact on 2026-07-22. The task backs up, then waits for the OK:/ERROR: line to come back
// as a plain reply broadcast to its own exported receiver (reply_action/reply_package/reply_id) —
// the only channel that works on this EMUI: the ordered-broadcast result is severed between
// third-party apps, and any Binder-bearing extra (ResultReceiver, PendingIntent) is dropped or
// never arrives — see receivers/BackupContactsReceiver. The token lives in Settings → Automation.
const val ACTION_BACKUP_CONTACTS = "shiroikuma.renrakusaki.action.BACKUP_CONTACTS"
const val EXTRA_AUTOMATION_TOKEN = "token"
const val EXTRA_BACKUP_PATH = "path"
const val EXTRA_REPLY_ACTION = "reply_action"
const val EXTRA_REPLY_PACKAGE = "reply_package"
const val EXTRA_REPLY_ID = "reply_id"
const val EXTRA_REPLY_RESULT = "result"
const val AUTOMATION_ENABLED = "automation_enabled"

// Contract v2 (2026-09-04): the token became optional. The master switch above now defaults ON and this
// decides whether a caller must also present the secret — default OFF. The pair exists because a pasted
// secret cannot survive a wipe, and the case the family now serves is 応用管理 restoring apps AND their
// data onto a clean phone, where nothing has been pasted anywhere yet. Both are read by exactly one
// gate, Config.refuseAutomation.
const val AUTOMATION_REQUIRE_TOKEN = "automation_require_token"
const val AUTOMATION_TOKEN = "automation_token"

// Which apps may read our private contacts (and the per-contact SIM) through MyContactsContentProvider.
// Replaced the signature-level READ_PRIVATE_DATA permission (2026-11-02): Messēji is signed with a
// different key, so a signature lock could never admit it. The provider checks the caller's package
// against this set instead; a ".debug" build is admitted when its release id is. Device-local — never
// carried by a settings export (see SettingsExport.PREFS_EXCLUDE).
const val PRIVATE_DATA_APPS = "private_data_apps"
val DEFAULT_PRIVATE_DATA_APPS = setOf("shiroikuma.denwa", "shiroikuma.messeji", "shiroikuma.yotehyo", "shiroikuma.rindenwa")

// 臨電話 joined the defaults in +123. A phone whose list was already stored never sees a new default, so
// it is added to the stored list once (App.onCreate) — once, so unticking it afterwards sticks.
const val PRIVATE_DATA_RINDENWA_ADDED = "private_data_rindenwa_added"

// ---- 白い熊 臨電話 (Rindenwa, our SIP phone) ----
// Its call door: a ContentProvider driven by ContentResolver.call() — "accounts" lists its SIP accounts,
// "dial" places a call (helpers/Rindenwa.kt). Gated by Rindenwa's own allow-list; we are on it by default.
// The same contract is documented on Rindenwa's side (SkCallsProvider) — keep the names in sync.
const val RINDENWA_PACKAGE = "shiroikuma.rindenwa"
const val RINDENWA_MAIN_ACTIVITY = "org.linphone.ui.main.MainActivity"
const val RINDENWA_CALLS_AUTHORITY = "shiroikuma.rindenwa.calls"
// Boolean extra for Rindenwa's MainActivity: land on the call history whatever was open (the 臨電話 tab).
const val RINDENWA_OPEN_HISTORY_EXTRA = "shiroikuma_open_history"

// The 臨 account calls go out through when nothing says otherwise: a 臨 number (0–9), or RIN_ACCOUNT_SELECTED
// for "whichever account is selected in 臨電話". A contact can override it, per number like its SIM.
const val RIN_DEFAULT_ACCOUNT = "rin_default_account"
const val RIN_ACCOUNT_PREFIX = "rin_account_"
const val RIN_ACCOUNT_SELECTED = -1
// Per number, like the SIM slot: this contact's DEFAULT route is 臨電話 (through its own 臨 account, else the
// default account) rather than a SIM. Set from the selection menu's route picker; a SIM slot clears it.
const val RIN_DEFAULT_ROUTE_PREFIX = "rin_default_route_"
// The last account list Rindenwa gave us (JSON), so badges and pickers have it before Rindenwa answers.
const val CONTACT_FILTER_PREFIX = "contact_filter_"
const val FILTER_GLOW_SIZE = "filter_glow_size"
const val FILTER_DIM = "filter_dim"
const val DEFAULT_SORTING = "filter_default_sorting"
const val DEFAULT_CUSTOM_ORDER = "filter_default_custom_order"
const val DEFAULT_FILTER_GLOW = 5
const val DEFAULT_FILTER_DIM = 38
const val RIN_ACCOUNTS_CACHE = "rin_accounts_cache"

// Call routes — what a swipe side or a route badge dials through. Stored as strings: sim1, sim2,
// rin (the 臨 default: the contact's own account, else the setting above), rin:N (always 臨N), off.
const val ROUTE_SIM1 = "sim1"
const val ROUTE_SIM2 = "sim2"
const val ROUTE_RIN = "rin"
const val ROUTE_RIN_PREFIX = "rin:"
const val ROUTE_OFF = "off"
const val SWIPE_LEFT_ROUTE = "swipe_left_route"
const val SWIPE_RIGHT_ROUTE = "swipe_right_route"
// The 1 / 2 / 臨N badges on each number of the contact screen.
const val ROUTE_BADGES = "route_badges"
// The contact card (+137): what each pill under a phone number does — a call route, PILL_ACTION_SMS, or
// ROUTE_OFF for no pill — comma-joined, PHONE_PILL_COUNT entries.
const val PHONE_PILLS = "contact_phone_pills"
const val PHONE_PILL_COUNT = 5
const val PILL_ACTION_SMS = "sms"
const val DEFAULT_PHONE_PILLS = "$ROUTE_SIM1,$ROUTE_SIM2,$ROUTE_RIN,$PILL_ACTION_SMS,$ROUTE_OFF"
// How strongly a tile of the card is tinted with its kind's colour (percent), and its large faint icon.
const val CARD_TILE_FILL = "card_tile_fill"
const val DEFAULT_CARD_TILE_FILL = 7
const val MAX_CARD_TILE_FILL = 30
const val CARD_WATERMARKS = "card_watermarks"
// "Portrait only" (helpers/ScreenOrientation): every activity stays upright, in every fold state. Default on.
const val PORTRAIT_ONLY = "portrait_only"
// The card lists the contact's default number first (the star on a phone tile sets it); off = by type only.
const val CARD_DEFAULT_NUMBER_FIRST = "card_default_number_first"
// The Groups page: no tab of its own in the shared four-tab bar, reached from ⋮ or by paging past Contacts.
const val SHOW_GROUPS_PAGE = "show_groups_page"

// "Visible to other apps" (helpers/SystemMirror): the account copies are written to ("" = the phone's
// own local account) and whether a copy carries the photo.
const val MIRROR_ACCOUNT = "mirror_account"
const val MIRROR_PHOTO = "mirror_photo"
const val TEMPORARY_VISIBILITY = "temporary_visibility" // private id:end (epoch ms), comma-joined; device-local
const val TEMPORARY_VISIBILITY_MINUTES = "temporary_visibility_minutes"
const val DEFAULT_TEMPORARY_VISIBILITY_MINUTES = 10
val TEMPORARY_VISIBILITY_MINUTE_CHOICES = listOf(5, 10, 15, 30, 60)
const val SHOW_VISIBILITY_BADGES = "show_visibility_badges"

// Swipe a contact row to call its default number: left with SIM 1, right with SIM 2 (denwa's swipe).
const val SWIPE_TO_CALL = "swipe_to_call"
// …and the same swipe on a tile: a Favorites grid cell, a cell of a multi-column Contacts list.
const val SWIPE_TILES = "swipe_tiles"
// The UI settings page: the order of its sections (keys, comma-joined) and which of them are unfolded.
const val UI_SECTION_ORDER = "ui_section_order"
const val UI_SECTIONS_OPEN = "ui_sections_open"
// The app's own language (UI page → App language): a BCP 47 tag, empty = follow the system; absent = never
// stored. Kept beside the AppCompat per-app locale because EMUI drops that across a sideload update.
const val APP_LANGUAGE = "app_language"
// "App language" was moved to the top of a stored section order, once (+138).
const val UI_LANGUAGE_MOVED_FIRST = "ui_language_moved_first"
const val CONTACT_CALL_HISTORY = "contact_call_history"
const val CONTACT_CALL_HISTORY_COUNT = "contact_call_history_count"
const val LONG_PRESS_PHOTO_VISIBILITY = "long_press_photo_visibility"
const val SHOW_VISIBILITY_ROW = "show_visibility_row"
// Duplicate groups 白い熊 marked as different contacts sharing a name (DuplicateCleaner), by name key.
const val NOT_DUPLICATE_NAMES = "not_duplicate_names"
const val PILL_BUTTONS_SEEDED = "pill_buttons_seeded"
// Maintenance: new contacts go to private storage; system contacts found on start move there by themselves.
const val NEW_CONTACTS_PRIVATE = "new_contacts_private"
const val AUTO_KEEP_CLEAN = "auto_keep_clean"
// vCard flag on a private contact that has a visible copy, so an export → import round trip keeps it.
const val X_SHIROIKUMA_VISIBLE = "X-SHIROIKUMA-VISIBLE"

// The 保存復元 state-export contract, implemented by receivers/StateExportReceiver: 自由作業盤's
// 保存復元 project backs up every sister app in one run, firing EXPORT_STATE at each app so it writes
// its own category ZIP headlessly (no Activity) and replies with the written path and size, plus
// LIST_CATEGORIES so the picker can offer this app's categories. Same token gate and same plain
// reply-broadcast channel as ACTION_BACKUP_CONTACTS above; "token", "path", "reply_action",
// "reply_package" and "reply_id" are shared with it verbatim.
const val ACTION_EXPORT_STATE = "shiroikuma.renrakusaki.action.EXPORT_STATE"
const val ACTION_LIST_CATEGORIES = "shiroikuma.renrakusaki.action.LIST_CATEGORIES"

// Stop a running EXPORT_STATE from outside (contract addition, 2026-07-28): 保存復元's 中止 button used
// to only stop listening, so a cancelled run carried on and delivered a backup 白い熊 had stopped.
// Token-gated like the others, takes an optional "reply_id" (absent = the export that is running,
// unambiguous because two at once are forbidden), sends no reply of its own, and is a silent no-op
// when nothing is running or the export already finished.
const val ACTION_CANCEL_EXPORT = "shiroikuma.renrakusaki.action.CANCEL_EXPORT"
const val EXTRA_EXPORT_ITEMS = "items"
const val EXTRA_PROGRESS_ACTION = "progress_action"

// Progress-broadcast payload. 白い熊's requirement: real counts, never a percentage — "text" is the
// numbers-first line shown in 自由作業盤's notification, current/total/unit the structured form.
const val EXTRA_PROGRESS_APP = "app"
const val EXTRA_PROGRESS_TEXT = "text"
const val EXTRA_PROGRESS_CURRENT = "current"
const val EXTRA_PROGRESS_TOTAL = "total"
const val EXTRA_PROGRESS_UNIT = "unit"

// At most one progress broadcast per this many ms (the completion one is always sent).
const val PROGRESS_THROTTLE_MS = 500L

const val AUTO_BACKUP_CONTACT_SOURCES = "auto_backup_contact_sources"

// extras used at third party intents
const val KEY_NAME = "name"
const val KEY_EMAIL = "email"
const val KEY_MAILTO = "mailto"

const val LOCATION_CONTACTS_TAB = 0
const val LOCATION_FAVORITES_TAB = 1
const val LOCATION_GROUP_CONTACTS = 2
const val LOCATION_INSERT_OR_EDIT = 3

val tabsList = arrayListOf(
    TAB_CONTACTS,
    TAB_FAVORITES,
    TAB_GROUPS
)
const val ALL_TABS_MASK = TAB_CONTACTS or TAB_FAVORITES or TAB_GROUPS

// phone number/email types
const val CELL = "CELL"
const val WORK = "WORK"
const val HOME = "HOME"
const val OTHER = "OTHER"
const val PREF = "PREF"
const val MAIN = "MAIN"
const val FAX = "FAX"
const val WORK_FAX = "WORK;FAX"
const val HOME_FAX = "HOME;FAX"
const val PAGER = "PAGER"
const val MOBILE = "MOBILE"
const val CUSTOM = "CUSTOM"

// フリガナ in a vCard. The standard route is SORT-AS on N (vCard 4.0; ez-vcard turns it into a
// SORT-STRING property when the card is written as 3.0), but that carries the reading as one opaque
// sort key. These extended properties are what Android's own vCard exporter, Google Contacts and the
// Japanese phone makers write and read, and they keep the family/middle/given split intact — so we
// write both and prefer these on import.
const val X_PHONETIC_LAST_NAME = "X-PHONETIC-LAST-NAME"
const val X_PHONETIC_MIDDLE_NAME = "X-PHONETIC-MIDDLE-NAME"
const val X_PHONETIC_FIRST_NAME = "X-PHONETIC-FIRST-NAME"

// A favourite, a custom ringtone, and the events vCard has no property for. Nothing standard covers
// these — the format has no notion of a favourite, PREF is per-property rather than per-card, and
// BDAY and ANNIVERSARY are the only dates it names — so everything else fell out of a round trip
// through our own export. Written only when there is something to write. On import the favourite is
// read leniently, under the other spellings a foreign export might use as well as our own.
const val X_FAVORITE = "X-FAVORITE"
val X_FAVORITE_NAMES = listOf(X_FAVORITE, "X-FAVOURITE", "X-ANDROID-STARRED")
const val X_CUSTOM_RINGTONE = "X-CUSTOM-RINGTONE"
const val X_EVENT = "X-EVENT"
const val X_EVENT_TYPE_PARAM = "TYPE"
const val X_EVENT_LABEL_PARAM = "X-LABEL"

// IMs not supported by Ez-vcard
const val HANGOUTS = "Hangouts"
const val QQ = "QQ"
const val JABBER = "Jabber"

const val WHATSAPP = "whatsapp"
const val SIGNAL = "signal"
const val VIBER = "viber"
const val TELEGRAM = "telegram"
const val THREEMA = "threema"


// 6 am is the hardcoded automatic backup time, intervals shorter than 1 day are not yet supported.
fun getNextAutoBackupTime(): DateTime {
    val now = DateTime.now()
    val sixHour = now.withHourOfDay(6)
    return if (now.millis < sixHour.millis) {
        sixHour
    } else {
        sixHour.plusDays(AUTO_BACKUP_INTERVAL_IN_DAYS)
    }
}

fun getPreviousAutoBackupTime(): DateTime {
    val nextBackupTime = getNextAutoBackupTime()
    return nextBackupTime.minusDays(AUTO_BACKUP_INTERVAL_IN_DAYS)
}
