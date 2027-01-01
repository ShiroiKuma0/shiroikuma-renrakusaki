package org.fossify.contacts.adapters

import org.fossify.commons.helpers.uiColor
import org.fossify.commons.helpers.UiRole
import org.fossify.commons.extensions.circleRippleDrawable
import org.fossify.commons.extensions.circleDrawable
import org.fossify.contacts.extensions.styleSimBadge
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.ShortcutInfo
import android.content.pm.ShortcutManager
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.Icon
import android.graphics.drawable.LayerDrawable
import android.telephony.PhoneNumberUtils
import android.text.Spannable
import android.text.SpannableString
import android.text.TextUtils
import android.text.style.ForegroundColorSpan
import android.util.TypedValue
import android.view.Gravity
import android.view.LayoutInflater
import android.view.Menu
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.content.res.AppCompatResources
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.updateLayoutParams
import androidx.recyclerview.widget.ItemTouchHelper
import org.fossify.commons.helpers.VIEW_TYPE_LIST
import org.fossify.contacts.helpers.numberToCall
import org.fossify.contacts.extensions.callNumberWithSim
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.request.RequestOptions
import com.bumptech.glide.signature.ObjectKey
import com.qtalk.recyclerviewfastscroller.RecyclerViewFastScroller
import org.fossify.commons.adapters.MyRecyclerViewAdapter
import org.fossify.commons.dialogs.ConfirmationDialog
import org.fossify.commons.dialogs.RadioGroupDialog
import org.fossify.commons.extensions.*
import org.fossify.commons.helpers.*
import org.fossify.commons.interfaces.ItemMoveCallback
import org.fossify.commons.interfaces.ItemTouchHelperContract
import org.fossify.commons.interfaces.StartReorderDragListener
import org.fossify.commons.models.RadioItem
import org.fossify.commons.models.contacts.Contact
import org.fossify.commons.views.MyRecyclerView
import org.fossify.contacts.R
import org.fossify.contacts.extensions.getOwnContacts
import org.fossify.contacts.activities.SimpleActivity
import org.fossify.contacts.activities.ViewContactActivity
import org.fossify.contacts.dialogs.ChangeVisibilityDialog
import org.fossify.contacts.dialogs.CreateNewGroupDialog
import org.fossify.contacts.dialogs.pickDefaultRoute
import org.fossify.contacts.extensions.ThemeSlot
import org.fossify.contacts.extensions.applyThemeFont
import org.fossify.contacts.extensions.callNumberViaDialerApp
import org.fossify.contacts.extensions.callByRoute
import org.fossify.contacts.extensions.colorItemTitles
import org.fossify.contacts.dialogs.pickRinAccount
import org.fossify.contacts.helpers.RIN_MARK
import org.fossify.contacts.helpers.ROUTE_RIN
import org.fossify.contacts.helpers.ROUTE_RIN_PREFIX
import org.fossify.contacts.helpers.ROUTE_SIM1
import org.fossify.contacts.helpers.ROUTE_SIM2
import org.fossify.contacts.helpers.Rindenwa
import org.fossify.contacts.helpers.callNumberViaRindenwa
import org.fossify.contacts.helpers.contactCallsViaRin
import org.fossify.contacts.helpers.contactDefaultRoute
import org.fossify.contacts.helpers.contactRinAccount
import org.fossify.contacts.helpers.effectiveRinAccount
import org.fossify.contacts.helpers.rinBadgeColors
import org.fossify.contacts.helpers.rinBadgeFor
import org.fossify.contacts.helpers.setContactDefaultRoute
import org.fossify.contacts.helpers.rinBadge
import org.fossify.contacts.helpers.setContactRinAccount
import org.fossify.contacts.extensions.config
import org.fossify.contacts.extensions.editContact
import org.fossify.contacts.extensions.isFavoriteTapToDialActive
import org.fossify.contacts.extensions.promptForCallNumbers
import org.fossify.contacts.extensions.viewContact
import org.fossify.contacts.extensions.shareContacts
import org.fossify.contacts.extensions.themeColor
import org.fossify.contacts.helpers.*
import org.fossify.contacts.interfaces.RefreshContactsListener
import org.fossify.contacts.interfaces.RemoveFromGroupListener
import org.fossify.contacts.models.ContactSection
import java.text.Collator
import java.util.Collections
import java.util.Locale

// How long the tile stays visibly held after a tap that placed a call.
private const val DIAL_FEEDBACK_MS = 150L

// The 臨N badge on a contact photo: the default route, beside the SIM badges' 36 dp card.
private const val RIN_PHOTO_BADGE_SP = 15f
private const val RIN_PHOTO_BADGE_HEIGHT_DP = 26
private const val RIN_PHOTO_BADGE_PAD_DP = 6
private const val RIN_PHOTO_BADGE_RADIUS_DP = 6f

// The visibility badge's diameter, as a fraction of the contact photo's.
private const val VISIBILITY_BADGE_FRACTION = 0.4f
class ContactsAdapter(
    activity: SimpleActivity,
    var contactItems: MutableList<Contact>,
    recyclerView: MyRecyclerView,
    highlightText: String = "",
    var viewType: Int = VIEW_TYPE_LIST,
    private val refreshListener: RefreshContactsListener?,
    private val location: Int,
    private val removeListener: RemoveFromGroupListener?,
    private val enableDrag: Boolean = false,
    itemClick: (Any) -> Unit,
    private val profileIconClick: ((Any) -> Unit)? = null,
    // Letter sections (grouped, foldable) — Contacts tab only; the pickers and Favorites stay flat.
    private val groupBySections: Boolean = false,
    // 詳 detail mode — single column, rows get last-call / last-SMS lines appended.
    private val detailMode: Boolean = false
) : MyRecyclerViewAdapter(activity, recyclerView, itemClick), RecyclerViewFastScroller.OnPopupTextUpdate, ItemTouchHelperContract {

    private val NEW_GROUP_ID = -1

    private var config = activity.config
    private var textToHighlight = highlightText

    // What the RecyclerView actually shows: contacts, interleaved with ContactSection headers in grouped
    // mode. [cellInfos] mirrors it position-for-position with each contact row's grid cell (null = header).
    private var displayItems = ArrayList<Any>()
    private var cellInfos = ArrayList<RowCell?>()

    var startNameWithSurname = config.startNameWithSurname
    var showContactThumbnails = config.showContactThumbnails
    var showPhoneNumbers = config.showPhoneNumbers
    var fontSize = activity.getTextSize()
    var onDragEndListener: (() -> Unit)? = null

    // Configured thumbnail size (px) for the custom list rows; grid keeps its own cell size.
    private val thumbnailSizePx = (config.contactsListThumbnailSize * activity.resources.displayMetrics.density).toInt()

    // Configured list-row layout grouped into lines (each line a list of column fields). Static for the
    // adapter's lifetime; a config change recreates the adapter via forceListRedraw.
    private val contactRowLines: List<List<RowField>> by lazy { buildContactRowLines() }

    private var touchHelper: ItemTouchHelper? = null
    private var startReorderDragListener: StartReorderDragListener? = null

    init {
        rebuildDisplayList()
        setupDragListener(true)
        setupRowDecoration()

        if (enableDrag) {
            touchHelper = ItemTouchHelper(ItemMoveCallback(this, viewType == VIEW_TYPE_GRID))
            touchHelper!!.attachToRecyclerView(recyclerView)

            startReorderDragListener = object : StartReorderDragListener {
                override fun requestDrag(viewHolder: RecyclerView.ViewHolder) {
                    touchHelper?.startDrag(viewHolder)
                }
            }
        }

        setupSwipeToCall()
    }

    // Swipe a row to call its default number. Each side dials by the route set for it in UI settings —
    // SIM 1, SIM 2, the 臨 default, a specific 臨N, or nothing (left = SIM 1 and right = SIM 2 unless changed,
    // as in denwa's call history). SwipeToCallCallback is shared with denwa through commons. Contacts and Favorites
    // only: list rows, and — unless switched off (Config.swipeTiles) — tiles too, the cells of the Favorites
    // grid and of a multi-column Contacts list, which commons sk17 swipes inside their own cell. Never while
    // selecting, and never on a letter-section header or a contact without a number.
    private fun setupSwipeToCall() {
        val onTab = location == LOCATION_CONTACTS_TAB || location == LOCATION_FAVORITES_TAB
        val left = SwipeSide(config.swipeLeftRoute)
        val right = SwipeSide(config.swipeRightRoute)
        if (!onTab || !config.swipeToCall || (!left.enabled && !right.enabled)) {
            recyclerView.removeSwipeToCall()
            return
        }
        recyclerView.setupSwipeToCall(
            SwipeToCallCallback(
                activity = activity,
                sim1Color = left.band,
                sim2Color = right.band,
                canSwipe = { position -> swipeableContactAt(position) != null },
                onSwipe = { position, swipedLeft ->
                    val contact = swipeableContactAt(position)
                    val number = contact?.numberToCall()
                    if (contact != null && number != null) {
                        val route = if (swipedLeft) left.route else right.route
                        activity.callByRoute(contact, number.value, contact.getNameToDisplay(), route)
                    }
                },
                simTextColor = activity.themeColor(ThemeSlot.SWIPE_TEXT),
                dialingText = activity.getString(R.string.dialing),
                leftEnabled = left.enabled,
                rightEnabled = right.enabled,
                leftTextColor = left.mark,
                rightTextColor = right.mark,
                leftIconRes = left.icon,
                rightIconRes = right.icon,
                leftLabel = left.label,
                rightLabel = right.label,
            )
        )
    }

    // How one swipe side looks for its route: the band's colour, the colour of its marking, and the marking
    // itself — the 1 / 2 phone glyph of a SIM, or the text 臨 / 臨N. A 臨 route is off while Rindenwa is missing.
    private inner class SwipeSide(val route: String) {
        private val isRin = route == ROUTE_RIN || route.startsWith(ROUTE_RIN_PREFIX)
        val enabled = when {
            isRin -> Rindenwa.isInstalled(activity)
            else -> route == ROUTE_SIM1 || route == ROUTE_SIM2
        }
        // A 臨 side wears its account's own badge colours from Rindenwa (the 臨 default: those of the default
        // account); our 臨 band colours stand in when Rindenwa names none.
        private val rinAccount = when {
            route == ROUTE_RIN -> config.rinDefaultAccount
            else -> route.removePrefix(ROUTE_RIN_PREFIX).toIntOrNull() ?: -1
        }
        private val rinOwn = Rindenwa.cachedAccounts(activity)
            .firstOrNull { if (rinAccount >= 0) it.number == rinAccount else it.isDefault }
        val band = when {
            isRin -> rinOwn?.badgeColor ?: activity.themeColor(ThemeSlot.SWIPE_RIN)
            route == ROUTE_SIM2 -> activity.themeColor(ThemeSlot.SWIPE_SIM2)
            else -> activity.themeColor(ThemeSlot.SWIPE_SIM1)
        }
        val mark = when {
            isRin -> rinOwn?.badgeTextColor ?: activity.themeColor(ThemeSlot.SWIPE_RIN_TEXT)
            else -> activity.themeColor(ThemeSlot.SWIPE_TEXT)
        }
        val icon = if (route == ROUTE_SIM2) {
            org.fossify.commons.R.drawable.ic_phone_two_vector
        } else {
            org.fossify.commons.R.drawable.ic_phone_one_vector
        }
        val label: String? = when {
            route == ROUTE_RIN -> RIN_MARK
            isRin -> rinBadge(rinAccount)
            else -> null
        }
    }

    private fun swipeableContactAt(position: Int): Contact? {
        if (actModeCallback.isSelectable) return null
        val tile = viewType != VIEW_TYPE_LIST || (recyclerView.layoutManager as? GridLayoutManager)?.let { it.spanCount > 1 } == true
        if (tile && !config.swipeTiles) return null
        val contact = displayItems.getOrNull(position) as? Contact ?: return null
        return if (contact.numberToCall() != null) contact else null
    }

    override fun getActionMenuId() = R.menu.cab

    override fun prepareActionMode(menu: Menu) {
        menu.apply {
            findItem(R.id.cab_edit).isVisible = isOneItemSelected()
            findItem(R.id.cab_remove).isVisible = location == LOCATION_FAVORITES_TAB || location == LOCATION_GROUP_CONTACTS
            findItem(R.id.cab_add_to_favorites).isVisible = location == LOCATION_CONTACTS_TAB || location == LOCATION_GROUP_CONTACTS
            findItem(R.id.cab_add_to_group).isVisible = location == LOCATION_CONTACTS_TAB || location == LOCATION_FAVORITES_TAB
            findItem(R.id.cab_send_sms_to_contacts).isVisible =
                location == LOCATION_CONTACTS_TAB || location == LOCATION_FAVORITES_TAB || location == LOCATION_GROUP_CONTACTS
            findItem(R.id.cab_send_email_to_contacts).isVisible =
                location == LOCATION_CONTACTS_TAB || location == LOCATION_FAVORITES_TAB || location == LOCATION_GROUP_CONTACTS
            findItem(R.id.cab_delete).isVisible = location == LOCATION_CONTACTS_TAB || location == LOCATION_GROUP_CONTACTS
            findItem(R.id.cab_create_shortcut).isVisible =
                isOreoPlus() && isOneItemSelected() && (location == LOCATION_FAVORITES_TAB || location == LOCATION_CONTACTS_TAB)
            // CAB only opens where long-press is enabled (never in INSERT_OR_EDIT), so one-selected suffices.
            findItem(R.id.cab_set_default_sim).isVisible = isOneItemSelected()
            findItem(R.id.cab_set_rin_account).isVisible = isOneItemSelected() && Rindenwa.isInstalled(activity)
            // "Visible to other apps" in bulk — only meaningful for private contacts (helpers/SystemMirror).
            val anyPrivate = getSelectedItems().any { it.isPrivate() }
            findItem(R.id.cab_make_visible).isVisible = anyPrivate
            findItem(R.id.cab_make_private_only).isVisible = anyPrivate

            if (location == LOCATION_GROUP_CONTACTS) {
                findItem(R.id.cab_remove).title = activity.getString(R.string.remove_from_group)
            }

            // Last, once every title is final: the popup draws them in the platform theme's white
            // otherwise, alone among the fork's menus. Same slot as the toolbar's overflow.
            colorItemTitles(activity.themeColor(ThemeSlot.SEARCH_MENU_TEXT))
        }
    }

    override fun actionItemPressed(id: Int) {
        if (selectedKeys.isEmpty()) {
            return
        }

        when (id) {
            R.id.cab_edit -> editContact()
            R.id.cab_select_all -> selectAll()
            R.id.cab_add_to_favorites -> addToFavorites()
            R.id.cab_add_to_group -> addToGroup()
            R.id.cab_share -> shareContacts()
            R.id.cab_send_sms_to_contacts -> sendSMSToContacts()
            R.id.cab_send_email_to_contacts -> sendEmailToContacts()
            R.id.cab_create_shortcut -> createShortcut()
            R.id.cab_set_default_sim -> setDefaultSim()
            R.id.cab_set_rin_account -> setRinAccount()
            R.id.cab_make_visible -> setVisibleToOtherApps(true)
            R.id.cab_make_private_only -> setVisibleToOtherApps(false)
            R.id.cab_remove -> removeContacts()
            R.id.cab_delete -> askConfirmDelete()
        }
    }

    override fun getSelectableItemCount() = contactItems.size

    override fun getIsItemSelectable(position: Int) = displayItems.getOrNull(position) is Contact

    override fun getItemSelectionKey(position: Int) = (displayItems.getOrNull(position) as? Contact)?.id

    override fun getItemKeyPosition(key: Int) = displayItems.indexOfFirst { (it as? Contact)?.id == key }

    override fun onActionModeCreated() {
        notifyDataSetChanged()
    }

    override fun onActionModeDestroyed() {
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val layout = when (viewType) {
            VIEW_TYPE_SECTION -> R.layout.item_contact_section

            VIEW_TYPE_GRID -> {
                if (showPhoneNumbers) org.fossify.commons.R.layout.item_contact_with_number_grid else org.fossify.commons.R.layout.item_contact_without_number_grid
            }

            // List rows are fully configurable (which fields, order, columns) — use our own layout.
            else -> R.layout.item_contact_custom
        }

        return createViewHolder(layout, parent)
    }

    override fun getItemViewType(position: Int): Int {
        return if (displayItems.getOrNull(position) is ContactSection) VIEW_TYPE_SECTION else viewType
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        when (val item = displayItems[position]) {
            is ContactSection -> {
                bindSectionView(holder.itemView, item)
                // MyRecyclerView's drag-select resolves positions via itemView.tag — every row needs it.
                bindViewHolder(holder)
            }

            is Contact -> {
                // a recycled holder must never keep a swiped row's offset (denwa's stuck-band safeguard)
                holder.itemView.translationX = 0f
                holder.itemView.clipBounds = null
                val allowLongClick = location != LOCATION_INSERT_OR_EDIT
                val view = holder.bindView(item, true, allowLongClick) { itemView, layoutPosition ->
                    setupView(itemView, item, holder)
                }
                if (location == LOCATION_FAVORITES_TAB) {
                    setupDialGestures(view, holder, item)
                }
                bindViewHolder(holder)
            }
        }
    }

    override fun getItemCount() = displayItems.size

    /** Whether the display position holds a section header (full-width in the grid). */
    fun isSectionAt(position: Int) = displayItems.getOrNull(position) is ContactSection

    private fun getItemWithKey(key: Int): Contact? = contactItems.firstOrNull { it.id == key }

    // The visible-copy set the badges were last drawn from. A Private ⇄ Visible switch changes no field of
    // any contact, so the contacts' hash alone would skip the redraw and leave a stale eye badge.
    private var boundMirroredIds: Set<Int> = SystemMirror.cachedMirroredIds

    fun updateItems(newItems: List<Contact>, highlightText: String = "") {
        val badgesChanged = SystemMirror.cachedMirroredIds != boundMirroredIds
        boundMirroredIds = SystemMirror.cachedMirroredIds
        if (newItems.hashCode() != contactItems.hashCode()) {
            contactItems = newItems.toMutableList()
            textToHighlight = highlightText
            rebuildDisplayList()
            notifyDataSetChanged()
            finishActMode()
        } else if (textToHighlight != highlightText) {
            textToHighlight = highlightText
            rebuildDisplayList()
            notifyDataSetChanged()
        } else if (badgesChanged) {
            notifyDataSetChanged()
        }
    }

    // Rebuild the flattened display list (and each row's grid cell) from the contacts. In grouped mode
    // contacts bucket under per-letter headers in their incoming (sorted) order; folded sections keep
    // only their header. While searching every section shows, so matches are never hidden by fold state.
    private fun rebuildDisplayList() {
        val items = ArrayList<Any>(contactItems.size)
        val cells = ArrayList<RowCell?>(contactItems.size)
        val columns = if (location == LOCATION_CONTACTS_TAB && !detailMode) config.contactsListColumns else 1

        if (!groupBySections) {
            contactItems.forEachIndexed { index, contact ->
                items.add(contact)
                cells.add(cellFor(index, contactItems.size, columns))
            }
        } else {
            // Order by section rank (kana rows あ〜わ, then A–Z, then ＃), then Japanese collation of
            // the kana-folded key — so readings and Latin names interleave correctly within a section.
            val collator = Collator.getInstance(Locale.JAPANESE)
            val keyed = contactItems.map { it to effectiveSortKey(it) }.sortedWith(
                compareBy<Pair<Contact, String>> { sectionRank(sectionTitleForSortKey(it.second)) }
                    .then(compareBy(collator) { foldKana(it.second) })
            ).let { if (config.sorting and SORT_DESCENDING != 0) it.asReversed() else it }

            val sections = LinkedHashMap<String, MutableList<Contact>>()
            keyed.forEach { (contact, key) ->
                sections.getOrPut(sectionTitleForSortKey(key)) { mutableListOf() }.add(contact)
            }

            val expandedTitles = config.expandedContactSections
            val searching = textToHighlight.isNotEmpty()
            var previousExpanded = false
            sections.forEach { (title, members) ->
                val expanded = searching || expandedTitles.contains(title)
                items.add(ContactSection(title, members.size, expanded, showTopDivider = expanded || previousExpanded))
                cells.add(null)
                if (expanded) {
                    members.forEachIndexed { index, contact ->
                        items.add(contact)
                        cells.add(cellFor(index, members.size, columns, grouped = true))
                    }
                }
                previousExpanded = expanded
            }

            // An open section at the very bottom has no following header to close it — mark its last
            // row so the decoration draws the closing full-width line there.
            if (previousExpanded) {
                for (i in cells.indices.reversed()) {
                    val cell = cells[i] ?: break
                    if (!cell.lastRow) {
                        break
                    }
                    cells[i] = cell.copy(sectionClose = true)
                }
            }
        }

        displayItems = items
        cellInfos = cells
    }

    private fun cellFor(index: Int, sectionSize: Int, columns: Int, grouped: Boolean = false): RowCell {
        val lastRowStart = ((sectionSize + columns - 1) / columns - 1) * columns
        return RowCell(
            column = index % columns,
            lastRow = index >= lastRowStart,
            // Only grouped sections draw the row gap + divider above their first row (below the header);
            // the flat list keeps its edge-to-edge start.
            firstRow = grouped && index < columns,
        )
    }

    // The name the global sort setting points at — the same derivation the letter fast-scroller uses.
    private fun sortNameFor(contact: Contact): String {
        val sorting = config.sorting
        val name = when {
            contact.isABusinessContact() -> contact.getFullCompany()
            sorting and SORT_BY_SURNAME != 0 && contact.surname.isNotEmpty() -> contact.surname
            sorting and SORT_BY_MIDDLE_NAME != 0 && contact.middleName.isNotEmpty() -> contact.middleName
            sorting and SORT_BY_FIRST_NAME != 0 && contact.firstName.isNotEmpty() -> contact.firstName
            startNameWithSurname -> contact.surname
            else -> contact.firstName
        }
        return name.ifEmpty { contact.getNameToDisplay() }
    }

    // What the grouped list actually sorts and buckets by: the contact's sort-field override when set
    // (and non-empty), else its reading (フリガナ), else the name per the global sort setting.
    private fun effectiveSortKey(contact: Contact): String {
        val reading = readingOf(contact)
        val overrideValue = when (config.getSortField(sortFieldKeyFor(contact))) {
            SORT_FIELD_READING -> reading
            SORT_FIELD_NICKNAME -> contact.nickname
            SORT_FIELD_ORGANIZATION -> contact.getFullCompany()
            else -> ""
        }
        return overrideValue.ifEmpty { reading.ifEmpty { sortNameFor(contact) } }
    }

    private fun bindSectionView(view: View, section: ContactSection) {
        val headerColor = activity.themeColor(ThemeSlot.SECTION_HEADER)
        // Bold + double size by default; an explicit slot weight/size (settable on the UI page) wins.
        val baseStyle = if (config.getFontWeight(ThemeSlot.SECTION_HEADER.key) == 0) Typeface.BOLD else Typeface.NORMAL
        view.findViewById<TextView>(R.id.section_fold_indicator).apply {
            text = if (section.expanded) UNFOLDED_INDICATOR else FOLDED_INDICATOR
            setTextColor(headerColor)
            setTextSize(TypedValue.COMPLEX_UNIT_PX, fontSize * SECTION_HEADER_SCALE)
            applyThemeFont(ThemeSlot.SECTION_HEADER, baseStyle)
            // Slightly larger than the letter, whatever size the slot resolves to (textSize is px here).
            setTextSize(TypedValue.COMPLEX_UNIT_PX, textSize * INDICATOR_SCALE)
        }
        view.findViewById<TextView>(R.id.section_title).apply {
            text = "${section.title} (${section.count})"
            setTextColor(headerColor)
            setTextSize(TypedValue.COMPLEX_UNIT_PX, fontSize * SECTION_HEADER_SCALE)
            applyThemeFont(ThemeSlot.SECTION_HEADER, baseStyle)
        }
        val paddingPx = (config.contactsSectionPadding * activity.resources.displayMetrics.density).toInt()
        view.findViewById<View>(R.id.section_content).updateLayoutParams<LinearLayout.LayoutParams> {
            topMargin = paddingPx
            bottomMargin = paddingPx
        }
        applyLine(
            view.findViewById(R.id.section_underline),
            activity.themeColor(ThemeSlot.SECTION_UNDERLINE),
            config.contactsSectionUnderlineThickness,
        )
        // Full-width separators only frame unfolded content (see ContactSection.showTopDivider).
        applyLine(
            view.findViewById(R.id.section_divider),
            activity.themeColor(ThemeSlot.SECTION_DIVIDER),
            if (section.showTopDivider) config.contactsSectionDividerThickness else 0,
        )
        view.setOnClickListener { toggleSection(section.title) }
    }

    // A plain View drawn as a line: colored, [thicknessDp] tall, hidden entirely at 0.
    private fun applyLine(line: View, color: Int, thicknessDp: Int) {
        if (thicknessDp <= 0) {
            line.beGone()
            return
        }
        line.beVisible()
        line.setBackgroundColor(color)
        line.updateLayoutParams { height = (thicknessDp * activity.resources.displayMetrics.density).toInt() }
    }

    // Flip one section's persisted fold state. Inert while searching — the search view forces every
    // section open, so a toggle would silently change what shows after the search closes.
    private fun toggleSection(title: String) {
        if (textToHighlight.isNotEmpty()) {
            return
        }
        val expanded = config.expandedContactSections.toMutableSet()
        if (!expanded.add(title)) {
            expanded.remove(title)
        }
        config.expandedContactSections = expanded
        rebuildDisplayList()
        notifyDataSetChanged()
    }

    private fun editContact() {
        val contact = getItemWithKey(selectedKeys.first()) ?: return
        activity.editContact(contact, config.mergeDuplicateContacts)
    }

    private fun askConfirmDelete() {
        val itemsCnt = selectedKeys.size
        val items = if (itemsCnt == 1) {
            "\"${getSelectedItems().first().getNameToDisplay()}\""
        } else {
            resources.getQuantityString(org.fossify.commons.R.plurals.delete_contacts, itemsCnt, itemsCnt)
        }

        val baseString = org.fossify.commons.R.string.deletion_confirmation
        val question = String.format(resources.getString(baseString), items)

        ConfirmationDialog(activity, question, destructive = true) {
            deleteContacts()
        }
    }

    private fun deleteContacts() {
        if (selectedKeys.isEmpty()) {
            return
        }

        val contactsToRemove = getSelectedItems()
        val positions = getSelectedItemPositions()
        contactItems.removeAll(contactsToRemove)

        activity.getOwnContacts(true) { allContacts ->
            ensureBackgroundThread {
                ContactsHelper(activity).deleteContacts(contactsToRemove
                    .flatMap { contactToRemove -> allContacts.filter {
                        (config.mergeDuplicateContacts || it.id == contactToRemove.id) && (it.getHashToCompare() == contactToRemove.getHashToCompare())
                    } }
                    .toMutableList() as ArrayList<Contact>)

                activity.runOnUiThread {
                    if (contactItems.isEmpty()) {
                        refreshListener?.refreshContacts(ALL_TABS_MASK)
                        finishActMode()
                    } else {
                        onContactsRemoved(positions)
                        refreshListener?.refreshContacts(TAB_CONTACTS or TAB_FAVORITES)
                    }
                }
            }
        }
    }

    // used for removing contacts from groups or favorites, not deleting actual contacts
    private fun removeContacts() {
        val contactsToRemove = getSelectedItems()
        val positions = getSelectedItemPositions()
        contactItems.removeAll(contactsToRemove)

        if (location == LOCATION_FAVORITES_TAB) {
            ContactsHelper(activity).removeFavorites(contactsToRemove)
            if (contactItems.isEmpty()) {
                refreshListener?.refreshContacts(TAB_FAVORITES)
                finishActMode()
            } else {
                onContactsRemoved(positions)
            }
        } else if (location == LOCATION_GROUP_CONTACTS) {
            removeListener?.removeFromGroup(contactsToRemove)
            onContactsRemoved(positions)
        }
    }

    // contactItems changed: refresh the display list, then notify. Grouped mode rebinds everything
    // (header counts and section runs shift); the flat list keeps the per-position removal animation.
    private fun onContactsRemoved(positions: ArrayList<Int>) {
        rebuildDisplayList()
        if (groupBySections) {
            notifyDataSetChanged()
            finishActMode()
        } else {
            removeSelectedItems(positions)
        }
    }

    /**
     * Favorites only. While tap-to-dial is active the grid answers the two gestures a car needs: a
     * tap places the call, a long-press opens the contact. Multi-select, which long-press starts
     * everywhere else, moves to the toolbar's "Select" — and once started from there, taps go back
     * to ticking rows, so the CAB still works exactly as it does on the Contacts tab.
     *
     * Whether dial mode is on is asked per gesture, never at bind time: plugging the phone into the
     * car changes the behaviour of the grid already on screen, with no redraw. With dial mode off,
     * both gestures fall through to commons' own handlers — upstream behaviour, untouched.
     */
    private fun setupDialGestures(view: View, holder: ViewHolder, contact: Contact) {
        view.setOnClickListener {
            if (!actModeCallback.isSelectable && activity.isFavoriteTapToDialActive()) {
                dialContact(view, contact)
            } else {
                holder.viewClicked(contact)
            }
        }

        view.setOnLongClickListener {
            if (!actModeCallback.isSelectable && activity.isFavoriteTapToDialActive()) {
                activity.viewContact(contact)
            } else {
                holder.viewLongClicked()
            }
            true
        }
    }

    // Call the contact's default number. A contact with no number at all opens instead — a tap that
    // looks like it did nothing is worse than the wrong screen. The haptic and the held-down tile
    // are what make a placed call feel placed before the dialer has had time to come up.
    private fun dialContact(view: View, contact: Contact) {
        val number = contact.numberToCall()
        if (number == null) {
            activity.viewContact(contact)
            return
        }

        view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
        view.isPressed = true
        view.postDelayed({ view.isPressed = false }, DIAL_FEEDBACK_MS)
        // The contact's default route: 臨電話 places its own call (never a confirmation here — this is the
        // tap made while driving); a SIM, or none, goes to denwa, which applies the contact's SIM.
        if (activity.contactCallsViaRin(contact)) {
            activity.callNumberViaRindenwa(number.value, contact.getNameToDisplay(), activity.effectiveRinAccount(contact), confirm = false)
        } else {
            activity.callNumberViaDialerApp(number.value)
        }
    }

    /** Start multi-select from the toolbar — what long-press does when tap-to-dial is not active. */
    fun startSelectMode() {
        if (!actModeCallback.isSelectable) {
            activity.startActionMode(actModeCallback)
        }
    }

    private fun addToFavorites() {
        val contacts = getSelectedItems()
        ContactsHelper(activity).addFavorites(contacts)
        refreshListener?.refreshContacts(TAB_FAVORITES)
        finishActMode()
        // Now one tap from being called — ask which number that tap dials (see promptForCallNumbers).
        activity.promptForCallNumbers(contacts)
    }

    private fun addToGroup() {
        val items = ArrayList<RadioItem>()
        ContactsHelper(activity).getStoredGroups {
            it.forEach {
                items.add(RadioItem(it.id!!.toInt(), it.title))
            }
            items.add(RadioItem(NEW_GROUP_ID, activity.getString(R.string.create_new_group)))
            showGroupsPicker(items)
        }
    }

    private fun showGroupsPicker(radioItems: ArrayList<RadioItem>) {
        val selectedContacts = getSelectedItems()
        RadioGroupDialog(activity, radioItems, 0) {
            if (it as Int == NEW_GROUP_ID) {
                CreateNewGroupDialog(activity) {
                    ensureBackgroundThread {
                        activity.addContactsToGroup(selectedContacts, it.id!!.toLong())
                        refreshListener?.refreshContacts(TAB_GROUPS)
                    }
                    finishActMode()
                }
            } else {
                ensureBackgroundThread {
                    activity.addContactsToGroup(selectedContacts, it.toLong())
                    refreshListener?.refreshContacts(TAB_GROUPS)
                }
                finishActMode()
            }
        }
    }

    private fun shareContacts() {
        activity.shareContacts(getSelectedItems())
    }

    private fun sendSMSToContacts() {
        activity.sendSMSToContacts(getSelectedItems())
    }

    private fun sendEmailToContacts() {
        activity.sendEmailToContacts(getSelectedItems())
    }

    @SuppressLint("NewApi")
    private fun createShortcut() {
        val manager = activity.getSystemService(ShortcutManager::class.java)
        if (manager.isRequestPinShortcutSupported) {
            val contact = getSelectedItems().first()
            // built here: a disc in the accent role under the contact's picture
            val drawable = LayerDrawable(
                arrayOf(circleDrawable(activity.uiColor(UiRole.ACCENT)), AppCompatResources.getDrawable(activity, org.fossify.commons.R.drawable.ic_person_vector))
            ).apply {
                setId(0, R.id.shortcut_contact_background)
                setId(1, R.id.shortcut_contact_image)
            }
            getShortcutImage(contact, drawable) {
                val intent = Intent(activity, ViewContactActivity::class.java)
                intent.action = Intent.ACTION_VIEW
                intent.putExtra(CONTACT_ID, contact.id)
                intent.putExtra(IS_PRIVATE, contact.isPrivate())
                intent.flags = intent.flags or Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NO_HISTORY

                val shortcut = ShortcutInfo.Builder(activity, contact.hashCode().toString())
                    .setShortLabel(contact.getNameToDisplay())
                    .setIcon(Icon.createWithBitmap(drawable.convertToBitmap()))
                    .setIntent(intent)
                    .build()

                manager.requestPinShortcut(shortcut, null)
            }
        }
    }

    private fun getShortcutImage(contact: Contact, drawable: Drawable, callback: () -> Unit) {
        val placeholderImage = AppCompatResources.getDrawable(activity, R.drawable.ic_unknown_contact)
        if (contact.photoUri.isEmpty() && contact.photo == null) {
            (drawable as LayerDrawable).setDrawableByLayerId(R.id.shortcut_contact_image, placeholderImage)
            callback()
        } else {
            ensureBackgroundThread {
                val options = RequestOptions()
                    .signature(ObjectKey(contact.getSignatureKey()))
                    .diskCacheStrategy(DiskCacheStrategy.RESOURCE)
                    .error(placeholderImage)

                val size = activity.resources.getDimension(org.fossify.commons.R.dimen.shortcut_size).toInt()
                val itemToLoad: Any? = contact.photoUri.ifEmpty { contact.photo }

                val builder = Glide.with(activity)
                    .asDrawable()
                    .load(itemToLoad)
                    .apply(options)
                    .apply(RequestOptions.circleCropTransform())
                    .into(size, size)

                try {
                    val bitmap = builder.get()
                    (drawable as LayerDrawable).setDrawableByLayerId(R.id.shortcut_contact_image, bitmap)
                } catch (e: Exception) {
                }

                activity.runOnUiThread {
                    callback()
                }
            }
        }
    }

    private fun getSelectedItems() = contactItems.filter { selectedKeys.contains(it.id) } as ArrayList<Contact>

    // Long-press ➜ CAB ➜ the SIM icon, "Default call route for contact": SIM 1 / SIM 2 / 臨 / 臨N / None for
    // every number the contact has. The Phone fork reads the SIM (via the content provider) to choose it,
    // incl. Android Auto; a 臨 default is ours alone (helpers/Rindenwa.contactDefaultRoute).
    // The contact's own 臨電話 account, beside its SIM: what the 臨 default dials through for it.
    private fun setRinAccount() {
        val contact = getSelectedItems().firstOrNull() ?: return
        activity.pickRinAccount(activity.contactRinAccount(contact), activity.getString(R.string.rin_account_use_default)) { account ->
            activity.setContactRinAccount(contact, account)
            finishActMode()
        }
    }

    private fun setDefaultSim() {
        val contact = getSelectedItems().firstOrNull() ?: return
        activity.pickDefaultRoute(activity.contactDefaultRoute(contact)) { route ->
            activity.setContactDefaultRoute(contact, route)
            finishActMode()
            notifyDataSetChanged()
        }
    }

    private fun setVisibleToOtherApps(visible: Boolean) {
        val ids = getSelectedItems().filter { it.isPrivate() }.map { it.id }
        val context = activity.applicationContext
        ensureBackgroundThread {
            val changed = SystemMirror.setVisible(context, ids, visible)
            activity.runOnUiThread {
                activity.toast(
                    activity.resources.getQuantityString(
                        if (visible) R.plurals.contacts_now_visible else R.plurals.contacts_now_private_only, changed, changed
                    )
                )
                finishActMode()
                notifyDataSetChanged()
            }
        }
    }

    // Overlay the contact's default route on its photo: SIM 1 red (bottom-start), SIM 2 blue (bottom-end),
    // number in yellow; 臨N in its account's own colours (bottom-centre). Rebuilt each bind so recycled rows
    // never show a stale badge.
    private fun setupSimBadge(view: View, contact: Contact) {
        val frame = view.findViewById<ConstraintLayout>(org.fossify.commons.R.id.item_contact_frame) ?: return
        frame.findViewById<View>(R.id.sim_badge)?.let { frame.removeView(it) }

        if (!showContactThumbnails) {
            return
        }
        val route = activity.contactDefaultRoute(contact)
        if (route.startsWith(ROUTE_RIN)) {
            frame.addView(rinPhotoBadge(contact))
            return
        }
        val slot = when (route) {
            ROUTE_SIM1 -> 1
            ROUTE_SIM2 -> 2
            else -> return
        }

        val badge = LayoutInflater.from(activity).inflate(R.layout.sim_badge, frame, false)
        badge.styleSimBadge(slot)
        badge.layoutParams = ConstraintLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            bottomToBottom = org.fossify.commons.R.id.item_contact_image
            if (slot == 1) {
                startToStart = org.fossify.commons.R.id.item_contact_image
            } else {
                endToEnd = org.fossify.commons.R.id.item_contact_image
            }
        }
        frame.addView(badge)
    }

    private fun rinPhotoBadge(contact: Contact): View {
        val density = activity.resources.displayMetrics.density
        val account = activity.effectiveRinAccount(contact)
        val (ground, mark) = activity.rinBadgeColors(account)
        return TextView(activity).apply {
            id = R.id.sim_badge
            text = activity.rinBadgeFor(account)
            setTextColor(mark)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, RIN_PHOTO_BADGE_SP)
            setTypeface(typeface, Typeface.BOLD)
            gravity = Gravity.CENTER
            includeFontPadding = false
            val pad = (RIN_PHOTO_BADGE_PAD_DP * density).toInt()
            setPadding(pad, 0, pad, 0)
            background = GradientDrawable().apply {
                cornerRadius = RIN_PHOTO_BADGE_RADIUS_DP * density
                setColor(ground)
            }
            layoutParams = ConstraintLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, (RIN_PHOTO_BADGE_HEIGHT_DP * density).toInt()
            ).apply {
                bottomToBottom = org.fossify.commons.R.id.item_contact_image
                startToStart = org.fossify.commons.R.id.item_contact_image
                endToEnd = org.fossify.commons.R.id.item_contact_image
            }
        }
    }

    // Who can see this contact, on the photo's top-end corner: crossed-out lock = system contact (every app),
    // eye = private with a system copy (SystemMirror), nothing = private only. Rebuilt on every bind.
    private fun setupVisibilityBadge(view: View, contact: Contact) {
        val frame = view.findViewById<ConstraintLayout>(org.fossify.commons.R.id.item_contact_frame) ?: return
        frame.findViewById<View>(R.id.visibility_badge)?.let { frame.removeView(it) }

        if (!showContactThumbnails || !config.showVisibilityBadges) {
            return
        }
        val (icon, slot) = when {
            !contact.isPrivate() -> R.drawable.ic_lock_crossed_badge_vector to ThemeSlot.BADGE_SYSTEM
            contact.id in SystemMirror.cachedMirroredIds -> R.drawable.ic_eye_badge_vector to ThemeSlot.BADGE_VISIBLE
            else -> return
        }

        val badge = LayoutInflater.from(activity).inflate(R.layout.visibility_badge, frame, false) as ImageView
        badge.setImageResource(icon)
        badge.applyColorFilter(activity.themeColor(slot))
        badge.background = circleDrawable(activity.themeColor(ThemeSlot.BADGE_OUTLINE))
        val image = view.findViewById<View>(org.fossify.commons.R.id.item_contact_image)
        val imageSize = image?.layoutParams?.width?.takeIf { it > 0 } ?: thumbnailSizePx
        val size = (imageSize * VISIBILITY_BADGE_FRACTION).toInt()
        badge.layoutParams = ConstraintLayout.LayoutParams(size, size).apply {
            topToTop = org.fossify.commons.R.id.item_contact_image
            endToEnd = org.fossify.commons.R.id.item_contact_image
        }
        frame.addView(badge)
    }

    override fun onViewRecycled(holder: ViewHolder) {
        super.onViewRecycled(holder)
        if (!activity.isDestroyed && !activity.isFinishing) {
            // Section-header rows have no contact image — guard, or recycling one NPEs in Glide.
            holder.itemView.findViewById<ImageView>(org.fossify.commons.R.id.item_contact_image)?.let {
                Glide.with(activity).clear(it)
            }
        }
    }

    private fun setupView(view: View, contact: Contact, holder: ViewHolder) {
        view.apply {
            setupViewBackground(activity)
            findViewById<ConstraintLayout>(org.fossify.commons.R.id.item_contact_frame)?.isSelected = selectedKeys.contains(contact.id)
            if (viewType == VIEW_TYPE_GRID) {
                setupGridText(this, contact)
            } else {
                setupCustomFields(this, contact)
            }

            findViewById<ImageView>(org.fossify.commons.R.id.item_contact_image).apply {
                beVisibleIf(showContactThumbnails)
                if (viewType == VIEW_TYPE_LIST) {
                    updateLayoutParams {
                        width = thumbnailSizePx
                        height = thumbnailSizePx
                    }
                }
                if (profileIconClick != null && viewType != VIEW_TYPE_GRID) {
                    background = activity.circleRippleDrawable()
                    setOnClickListener {
                        if (!actModeCallback.isSelectable) {
                            profileIconClick.invoke(contact)
                        } else {
                            holder.viewClicked(contact)
                        }
                    }
                    setOnLongClickListener {
                        // Long-press on the photo: who can see this contact (System / Private / Private +
                        // visible). Every row has a photo, badge or not, so the gesture is the same for all.
                        if (config.longPressPhotoVisibility && !actModeCallback.isSelectable) {
                            ChangeVisibilityDialog(activity, contact) { refreshListener?.refreshContacts(ALL_TABS_MASK) }
                        } else {
                            holder.viewLongClicked()
                        }
                        true
                    }
                }
            }

            if (showContactThumbnails) {
                val placeholderImage = AppCompatResources.getDrawable(context, R.drawable.ic_unknown_contact)
                if (contact.photoUri.isEmpty() && contact.photo == null) {
                    findViewById<ImageView>(org.fossify.commons.R.id.item_contact_image).setImageDrawable(placeholderImage)
                } else {
                    val options = RequestOptions()
                        .signature(ObjectKey(contact.getSignatureKey()))
                        .diskCacheStrategy(DiskCacheStrategy.RESOURCE)
                        .error(placeholderImage)
                        .centerCrop()

                    val itemToLoad: Any? = contact.photoUri.ifEmpty { contact.photo }

                    Glide.with(activity)
                        .load(itemToLoad)
                        .apply(options)
                        .apply(RequestOptions.circleCropTransform())
                        .into(findViewById(org.fossify.commons.R.id.item_contact_image))
                }
            }

            setupSimBadge(this, contact)
            setupVisibilityBadge(this, contact)

            val dragIcon = findViewById<ImageView>(org.fossify.commons.R.id.drag_handle_icon)
            if (enableDrag && textToHighlight.isEmpty()) {
                dragIcon.apply {
                    beVisibleIf(selectedKeys.isNotEmpty())
                    applyColorFilter(textColor)
                    setOnTouchListener { _, event ->
                        if (event.action == MotionEvent.ACTION_DOWN) {
                            startReorderDragListener?.requestDrag(holder)
                        }
                        false
                    }
                }
            } else {
                dragIcon.apply {
                    beGone()
                    setOnTouchListener(null)
                }
            }
        }
    }

    // Grid view keeps the stock name (+ optional number) rendering and its CONTACT_/FAVORITE_ slots.
    private fun setupGridText(view: View, contact: Contact) {
        val nameSlot = if (location == LOCATION_FAVORITES_TAB) ThemeSlot.FAVORITE_NAME else ThemeSlot.CONTACT_NAME
        view.findViewById<TextView>(org.fossify.commons.R.id.item_contact_name).apply {
            text = highlightedName(contact)
            alpha = 1f
            setTextColor(textColor)
            setTextSize(TypedValue.COMPLEX_UNIT_PX, fontSize)
            applyThemeFont(nameSlot)
        }

        setupGridNumber(view, contact)
    }

    private fun highlightedName(contact: Contact): CharSequence {
        val fullName = contact.getNameToDisplay()
        if (textToHighlight.isEmpty()) {
            return fullName
        }
        return if (fullName.normalizeString().contains(textToHighlight.normalizeString(), true)) {
            fullName.highlightTextPart(textToHighlight, properPrimaryColor)
        } else {
            fullName.highlightTextFromNumbers(textToHighlight, properPrimaryColor)
        }
    }

    private fun setupGridNumber(view: View, contact: Contact) {
        val numberView = view.findViewById<TextView>(org.fossify.commons.R.id.item_contact_number) ?: return
        val phoneNumberToUse = if (textToHighlight.isEmpty()) {
            contact.phoneNumbers.firstOrNull()
        } else {
            contact.phoneNumbers.firstOrNull { it.value.contains(textToHighlight) } ?: contact.phoneNumbers.firstOrNull()
        }
        val rawNumber = phoneNumberToUse?.value ?: ""
        val numberText = if (config.formatPhoneNumbers) rawNumber.formatPhoneNumber() else rawNumber
        val numberSlot = if (location == LOCATION_FAVORITES_TAB) ThemeSlot.FAVORITE_NUMBER else ThemeSlot.CONTACT_NUMBER
        numberView.apply {
            text = if (textToHighlight.isEmpty()) {
                numberText
            } else {
                numberText.highlightTextPart(textToHighlight, properPrimaryColor, false, true)
            }
            alpha = 1f
            setTextColor(activity.themeColor(numberSlot))
            setTextSize(TypedValue.COMPLEX_UNIT_PX, fontSize)
            applyThemeFont(numberSlot)
        }
    }

    // List view: render the configured fields into the custom row, grouped into lines/columns.
    // Empty values are skipped, and a line with no non-empty value is dropped entirely.
    private fun setupCustomFields(view: View, contact: Contact) {
        val fieldsHolder = view.findViewById<LinearLayout>(R.id.item_contact_fields_holder) ?: return
        fieldsHolder.removeAllViews()
        contactRowLines.forEach { lineFields ->
            val columns = lineFields.mapNotNull { field ->
                val text = field.extract(contact, activity)
                if (text.isEmpty()) null else field to text
            }
            if (columns.isEmpty()) {
                return@forEach
            }
            val lineView = LinearLayout(activity).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT,
                )
            }
            columns.forEachIndexed { index, (field, text) ->
                if (index > 0) {
                    lineView.addView(buildSpacerView())
                }
                lineView.addView(buildFieldView(field, text, isLast = index == columns.lastIndex))
            }
            fieldsHolder.addView(lineView)
        }

        if (detailMode) {
            lastCallFor(contact)?.let {
                fieldsHolder.addView(buildEventLineView(CALL_GLYPH, it, ThemeSlot.DETAIL_CALL))
            }
            lastMessageFor(contact)?.let {
                fieldsHolder.addView(buildEventLineView(SMS_GLYPH, it, ThemeSlot.DETAIL_SMS))
            }
        }
    }

    // A 詳 info line: leading glyph (☎ / ✉), a direction arrow colored by kind (incoming blue,
    // outgoing green, missed red), then the timestamp in the configured format.
    private fun buildEventLineView(glyph: String, event: LastEvent, slot: ThemeSlot): TextView {
        val arrow = if (event.incoming) INCOMING_ARROW else OUTGOING_ARROW
        val arrowColor = when {
            event.missed -> activity.themeColor(ThemeSlot.DETAIL_MISSED)
            event.incoming -> activity.themeColor(ThemeSlot.DETAIL_INCOMING)
            else -> activity.themeColor(ThemeSlot.DETAIL_OUTGOING)
        }
        val line = SpannableString("$glyph $arrow ${event.timestamp.formatDetailTime(activity)}")
        val arrowStart = glyph.length + 1
        line.setSpan(
            ForegroundColorSpan(arrowColor),
            arrowStart,
            arrowStart + arrow.length,
            Spannable.SPAN_EXCLUSIVE_EXCLUSIVE,
        )
        return TextView(activity).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT,
            )
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
            text = line
            setTextColor(activity.themeColor(slot))
            setTextSize(TypedValue.COMPLEX_UNIT_PX, fontSize)
            applyThemeFont(slot)
        }
    }

    // Columns flow left-to-right: every column is wrap_content except the last, which takes the remaining
    // width (so it ellipsizes rather than overflowing). Separation between columns is the spacer view.
    private fun buildFieldView(field: RowField, text: String, isLast: Boolean): TextView {
        return TextView(activity).apply {
            layoutParams = if (isLast) {
                LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            } else {
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT,
                )
            }
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
            this.text = when {
                textToHighlight.isEmpty() -> text
                field == RowField.PHONE -> text.highlightTextFromNumbers(textToHighlight, properPrimaryColor)
                else -> text.highlightTextPart(textToHighlight, properPrimaryColor)
            }
            setTextColor(activity.themeColor(field.slot))
            setTextSize(TypedValue.COMPLEX_UNIT_PX, fontSize)
            applyThemeFont(field.slot)
        }
    }

    // The configurable separator drawn between two columns on the same line (default: a comma).
    private fun buildSpacerView(): TextView {
        return TextView(activity).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT,
            ).apply {
                marginEnd = activity.resources.getDimensionPixelSize(org.fossify.commons.R.dimen.small_margin)
            }
            maxLines = 1
            text = config.contactsListColumnSpacer
            setTextColor(activity.themeColor(ThemeSlot.COLUMN_SPACER))
            setTextSize(TypedValue.COMPLEX_UNIT_PX, fontSize)
            applyThemeFont(ThemeSlot.COLUMN_SPACER)
        }
    }

    // Apply the configurable row spacing + divider to the list (idempotent: drop any prior instance first).
    // List view only — grid keeps its own cell spacing.
    private fun setupRowDecoration() {
        for (i in recyclerView.itemDecorationCount - 1 downTo 0) {
            if (recyclerView.getItemDecorationAt(i) is ContactsRowDecoration) {
                recyclerView.removeItemDecorationAt(i)
            }
        }
        if (viewType != VIEW_TYPE_LIST) {
            return
        }
        val density = activity.resources.displayMetrics.density
        val columns = if (location == LOCATION_CONTACTS_TAB && !detailMode) config.contactsListColumns else 1
        val spacingPx = (config.contactsListSpacing * density).toInt()
        val hDividerPx = (config.contactsListDividerThickness * density).toInt()
        val vDividerPx = (config.contactsListVerticalDividerThickness * density).toInt()
        val sectionLinePx = if (groupBySections) (config.contactsSectionDividerThickness * density).toInt() else 0
        recyclerView.addItemDecoration(
            ContactsRowDecoration(
                columns,
                spacingPx,
                hDividerPx,
                activity.themeColor(ThemeSlot.CONTACT_DIVIDER),
                vDividerPx,
                activity.themeColor(ThemeSlot.CONTACT_VDIVIDER),
                sectionLinePx,
                activity.themeColor(ThemeSlot.SECTION_DIVIDER),
            ) { position -> cellInfos.getOrNull(position) }
        )
    }

    private fun buildContactRowLines(): List<List<RowField>> {
        val lines = ArrayList<MutableList<RowField>>()
        ContactsListConfig.parse(config.contactsListFields).filter { it.checked }.forEach { entry ->
            if (!entry.sameLine || lines.isEmpty()) {
                lines.add(mutableListOf(entry.field))
            } else {
                lines.last().add(entry.field)
            }
        }
        return lines
    }

    override fun onChange(position: Int) = (displayItems.getOrNull(position) as? Contact)?.getBubbleText() ?: ""

    override fun onRowMoved(fromPosition: Int, toPosition: Int) {
        activity.config.isCustomOrderSelected = true

        if (fromPosition < toPosition) {
            for (i in fromPosition until toPosition) {
                Collections.swap(contactItems, i, i + 1)
            }
        } else {
            for (i in fromPosition downTo toPosition + 1) {
                Collections.swap(contactItems, i, i - 1)
            }
        }

        // Drag-reorder only exists on the flat Favorites list, where the display list mirrors contactItems.
        rebuildDisplayList()
        notifyItemMoved(fromPosition, toPosition)
    }

    override fun onRowSelected(myViewHolder: ViewHolder?) {}

    override fun onRowClear(myViewHolder: ViewHolder?) {
        onDragEndListener?.invoke()
    }

    companion object {
        // Adapter-local view type for the letter-section header rows; the contact rows use the
        // commons VIEW_TYPE_LIST / VIEW_TYPE_GRID values, so keep a safe distance from those.
        private const val VIEW_TYPE_SECTION = 1000

        // Fold-state glyphs on the section headers, styled like the header letter itself.
        private const val FOLDED_INDICATOR = "▸"
        private const val UNFOLDED_INDICATOR = "▾"

        // 詳 info-line glyphs: the event kind, then its direction.
        private const val CALL_GLYPH = "☎"
        private const val SMS_GLYPH = "✉"
        private const val INCOMING_ARROW = "↙"
        private const val OUTGOING_ARROW = "↗"

        // Default header size relative to the list font (66% of the original 2x look); a per-slot
        // font size set on the UI page overrides it entirely.
        private const val SECTION_HEADER_SCALE = 1.32f

        // The fold/unfold glyph renders slightly larger than the header letter it follows.
        private const val INDICATOR_SCALE = 1.2f
    }
}
