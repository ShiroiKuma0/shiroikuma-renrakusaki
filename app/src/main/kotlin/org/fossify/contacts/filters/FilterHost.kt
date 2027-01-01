package org.fossify.contacts.filters

import android.content.Context
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import android.graphics.Typeface
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.annotation.DrawableRes
import androidx.core.graphics.ColorUtils
import com.google.android.material.appbar.AppBarLayout
import org.fossify.commons.extensions.applyColorFilter
import org.fossify.commons.extensions.beVisibleIf
import org.fossify.commons.extensions.onTextChangeListener
import org.fossify.commons.helpers.FontHelper
import org.fossify.commons.helpers.SORT_BY_CUSTOM
import org.fossify.commons.helpers.SORT_BY_DATE_CREATED
import org.fossify.commons.helpers.SORT_BY_FIRST_NAME
import org.fossify.commons.helpers.SORT_BY_FULL_NAME
import org.fossify.commons.helpers.SORT_BY_MIDDLE_NAME
import org.fossify.commons.helpers.SORT_BY_SURNAME
import org.fossify.commons.helpers.SORT_DESCENDING
import org.fossify.commons.helpers.UiRole
import org.fossify.commons.helpers.uiColor
import org.fossify.commons.views.MySearchMenu
import org.fossify.contacts.R
import org.fossify.contacts.activities.SimpleActivity
import org.fossify.contacts.extensions.ThemeSlot
import org.fossify.contacts.extensions.config
import org.fossify.contacts.extensions.themeColor
import org.fossify.contacts.fragments.FavoritesFragment
import org.fossify.contacts.fragments.GroupsFragment
import org.fossify.contacts.fragments.MyViewPagerFragment
import org.fossify.contacts.helpers.ROUTE_OFF
import org.fossify.contacts.helpers.ROUTE_RIN_PREFIX
import org.fossify.contacts.helpers.ROUTE_RIN
import org.fossify.contacts.helpers.ROUTE_SIM1
import org.fossify.contacts.helpers.ROUTE_SIM2
import org.fossify.contacts.helpers.RIN_MARK
import org.fossify.contacts.helpers.Rindenwa
import org.fossify.contacts.helpers.rinBadgeColors
import org.fossify.commons.R as CR

/** Below this width the 一 二 三 四 詳 buttons stand in the fold-under instead of in the search field. */
private const val NARROW_BELOW_DP = 600

/** True on the folded screen. */
fun Context.isNarrowScreen() = resources.configuration.screenWidthDp < NARROW_BELOW_DP

/** The 一 二 三 四 詳 choice, where the fold-under carries it. */
class ColumnChoice(val labels: List<String>, val chosen: () -> Int, val choose: (Int) -> Unit)

/**
 * One filter head under [menu], serving whichever list is on the screen ([current]): it builds the head's model from the
 * list's [ContactFilter] and the sort order, answers its taps, and keeps “found / total” and the ✕ in the search field.
 * [resort] reloads the lists after the order changed.
 */
@Suppress("TooManyFunctions")
class FilterHost(
    private val activity: SimpleActivity,
    private val menu: MySearchMenu,
    private val columns: ColumnChoice?,
    private val current: () -> MyViewPagerFragment<*>?,
    private val resort: () -> Unit,
) : SkFilterHead.Listener {
    private val config = activity.config
    private val head = SkFilterHead(activity).apply {
        visibility = View.GONE
        listener = this@FilterHost
    }
    private val scrolled = HashSet<MyViewPagerFragment<*>>()
    private val search = menu.binding.topToolbarSearch
    private val count = TextView(activity).apply {
        maxLines = 1
        gravity = Gravity.CENTER_VERTICAL
        typeface = FontHelper.getTypeface(activity)
    }
    private val emptyText = ImageView(activity).apply {
        setImageResource(CR.drawable.ic_cross_vector)
        scaleType = ImageView.ScaleType.CENTER_INSIDE
        contentDescription = activity.getString(R.string.filters_empty_search)
        visibility = View.GONE
        // the text only: the filters have their own ✕
        setOnClickListener { search.setText("") }
    }

    init {
        config.rememberSortDefaults()
        // the appbar would otherwise take a view added in code for one that scrolls away
        menu.addView(
            head,
            AppBarLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                scrollFlags = AppBarLayout.LayoutParams.SCROLL_FLAG_NO_SCROLL
                // into the search field's own bottom margin: the share bar stands 9 dp under the field
                topMargin = -dp(HEAD_LIFT_DP)
            },
        )
        val tail = LinearLayout(activity).apply {
            id = R.id.filters_field_tail
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            val size = dp(CROSS_DP)
            val pad = dp(CROSS_PAD_DP)
            emptyText.setPadding(pad, pad, pad, pad)
            addView(emptyText, LinearLayout.LayoutParams(size, size))
            addView(count)
        }
        menu.binding.toolbarContainer.addView(
            tail,
            RelativeLayout.LayoutParams(RelativeLayout.LayoutParams.WRAP_CONTENT, RelativeLayout.LayoutParams.MATCH_PARENT).apply {
                addRule(RelativeLayout.START_OF, CR.id.top_toolbar)
            },
        )
        (search.layoutParams as RelativeLayout.LayoutParams).addRule(RelativeLayout.START_OF, R.id.filters_field_tail)
        search.onTextChangeListener { emptyText.beVisibleIf(it.isNotEmpty()) }
    }

    private fun dp(value: Int) = (value * activity.resources.displayMetrics.density).toInt()

    /** Opens the fold-under: what the “Change filter” line of an emptied list does. */
    fun open() = head.setOpen(true)

    /** Brings head and count in line with the list on the screen. Cheap enough for every change. */
    fun update() {
        val list = current()
        if (list == null) {
            head.visibility = View.GONE
            count.text = ""
            return
        }
        showCount(list)
        val narrowable = list !is GroupsFragment && (list.totalCount > 0 || list.listFilter.isOn)
        head.beVisibleIf(narrowable)
        if (!narrowable) return
        list.onListRebuilt = { if (current() === list) head.showAgain() }
        if (scrolled.add(list)) head.attachScrolling(list.listView) { current() === list }
        head.screen = if (list is FavoritesFragment) SCREEN_FAVORITES else SCREEN_CONTACTS
        head.setModel(modelOf(list))
    }

    private fun showCount(list: MyViewPagerFragment<*>) {
        val text = SpannableStringBuilder(list.shownCount.toString())
        text.setSpan(StyleSpan(Typeface.BOLD), 0, text.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        text.setSpan(ForegroundColorSpan(activity.uiColor(UiRole.FILTER_COUNT)), 0, text.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        text.append(" / ").append(list.totalCount.toString())
        count.setTextColor(activity.themeColor(ThemeSlot.TEXT_SECONDARY))
        count.setTextSize(TypedValue.COMPLEX_UNIT_SP, if (activity.isNarrowScreen()) COUNT_NARROW_SP else COUNT_SP)
        // nothing is loaded yet, or there is nothing at all
        count.text = if (list.totalCount > 0) text else ""
        emptyText.applyColorFilter(activity.themeColor(ThemeSlot.SEARCH_ICON))
    }

    // ---- the model ----

    private fun modelOf(list: MyViewPagerFragment<*>): SkFilterModel {
        val filter = list.listFilter
        val favorites = list is FavoritesFragment
        return SkFilterModel().apply {
            stateLabel = activity.getString(R.string.filters_group_state)
            stateIcon = R.drawable.ic_filter_all_vector
            allColor = activity.uiColor(UiRole.FILTER_ON)
            chosenState = filter.state
            val counts = list.stateCounts()
            fun state(id: String, label: Int, @DrawableRes icon: Int, slot: ThemeSlot) =
                states.add(SkFilterModel.State(id, activity.getString(label), icon, activity.themeColor(slot), counts[id] ?: 0))
            state(STATE_PRIVATE, R.string.filters_state_private, CR.drawable.ic_lock_vector, ThemeSlot.FILTER_PRIVATE)
            state(STATE_VISIBLE, R.string.filters_state_visible, R.drawable.ic_eye_badge_vector, ThemeSlot.FILTER_VISIBLE)
            state(STATE_SYSTEM, R.string.filters_state_system, R.drawable.ic_lock_crossed_badge_vector, ThemeSlot.FILTER_SYSTEM)

            groups.add(showOnlyGroup(filter))
            groups.add(routeGroup(filter))
            groups.add(sortGroup(favorites))
            if (columns != null && !favorites && activity.isNarrowScreen()) groups.add(columnGroup(columns))

            defaultPins.add(GROUP_SHOW to SHOW_NUMBER)
            defaultPins.add(GROUP_SHOW to SHOW_PHOTO)
            group(GROUP_ROUTE)!!.chips.filter { it.id.startsWith(ROUTE_RIN) }.take(2).forEach { defaultPins.add(GROUP_ROUTE to it.id) }
        }
    }

    private fun showOnlyGroup(filter: ContactFilter) = group(GROUP_SHOW, R.string.filters_group_show, CR.drawable.ic_filter_vector, ThemeSlot.FILTER_SHOW).apply {
        fun chip(id: String, label: Int, help: Int, @DrawableRes icon: Int, isOn: Boolean, paired: Boolean) =
            chips.add(SkFilterModel.Chip(id, activity.getString(label), icon, color).apply {
                on = isOn
                flips = paired
                this.help = activity.getString(help)
            })
        chip(SHOW_NUMBER, R.string.filters_with_number, R.string.filters_with_number_help, CR.drawable.ic_phone_vector, filter.number == true, true)
        chip(SHOW_NO_NUMBER, R.string.filters_without_number, R.string.filters_without_number_help, CR.drawable.ic_phone_vector, filter.number == false, true)
        chip(SHOW_PHOTO, R.string.filters_with_photo, R.string.filters_with_photo_help, CR.drawable.ic_glyph_image_vector, filter.photo == true, true)
        chip(SHOW_NO_PHOTO, R.string.filters_without_photo, R.string.filters_without_photo_help, CR.drawable.ic_glyph_image_vector, filter.photo == false, true)
        chip(SHOW_BIRTHDAY, R.string.filters_with_birthday, R.string.filters_with_birthday_help, R.drawable.ic_cake_vector, filter.birthday, false)
    }

    private fun routeGroup(filter: ContactFilter) = group(GROUP_ROUTE, R.string.filters_group_route, CR.drawable.ic_phone_vector, ThemeSlot.FILTER_ROUTE).apply {
        fun chip(route: String, label: String, color: Int, help: String) =
            chips.add(SkFilterModel.Chip(route, label, 0, color).apply {
                on = route in filter.routes
                this.help = help
            })
        fun byRoute(label: String) = activity.getString(R.string.filters_route_help, label)
        val sim1 = activity.getString(R.string.filters_route_sim, 1)
        val sim2 = activity.getString(R.string.filters_route_sim, 2)
        chip(ROUTE_SIM1, sim1, activity.themeColor(ThemeSlot.PHOTO_BADGE_SIM1), byRoute(sim1))
        chip(ROUTE_SIM2, sim2, activity.themeColor(ThemeSlot.PHOTO_BADGE_SIM2), byRoute(sim2))
        if (Rindenwa.isInstalled(activity)) {
            val accounts = Rindenwa.cachedAccounts(activity).filter { it.number >= 0 }.sortedBy { it.number }
            accounts.forEach { chip(ROUTE_RIN_PREFIX + it.number, it.badge, readable(activity.rinBadgeColors(it.number).first), byRoute(it.badge)) }
            if (accounts.isEmpty()) chip(ROUTE_RIN, RIN_MARK, readable(activity.rinBadgeColors(-1).first), byRoute(RIN_MARK))
        }
        chip(ROUTE_OFF, activity.getString(R.string.filters_no_route), activity.uiColor(UiRole.TEXT_NOTE), activity.getString(R.string.filters_no_route_help))
    }

    private fun sortGroup(favorites: Boolean) = group(GROUP_SORT, R.string.filters_group_sort, CR.drawable.ic_sort_vector, ThemeSlot.FILTER_SORT).apply {
        val order = sortOf(favorites)
        val isDefault = order == defaultSortOf(favorites)
        val fields = SORT_FIELDS.filter { favorites || it.first != SORT_BY_CUSTOM }
        // what no field claims is the date, as the lists take it
        val chosen = fields.firstOrNull { order and it.first != 0 }?.first ?: SORT_BY_DATE_CREATED
        fields.forEach { (field, label) ->
            val isOn = field == chosen
            val arrow = when {
                !isOn || field == SORT_BY_CUSTOM -> ""
                order and SORT_DESCENDING != 0 -> " ↓"
                else -> " ↑"
            }
            chips.add(SkFilterModel.Chip(field.toString(), activity.getString(label) + arrow, 0, color).apply {
                on = isOn
                quiet = isDefault
                help = activity.getString(if (field == SORT_BY_CUSTOM) R.string.filters_sort_custom_help else R.string.filters_sort_help)
            })
        }
    }

    private fun columnGroup(choice: ColumnChoice) = group(GROUP_COLUMNS, R.string.filters_group_columns, CR.drawable.ic_column_count_vector, ThemeSlot.FILTER_COLUMNS).apply {
        choice.labels.forEachIndexed { index, label ->
            chips.add(SkFilterModel.Chip(index.toString(), label, 0, color).apply {
                on = index == choice.chosen()
                quiet = true
                movable = false
                help = if (index == choice.labels.lastIndex) activity.getString(R.string.filters_detail_help)
                else activity.resources.getQuantityString(R.plurals.filters_columns_help, index + 1, index + 1)
            })
        }
    }

    private fun group(id: String, label: Int, @DrawableRes icon: Int, slot: ThemeSlot) =
        SkFilterModel.Group(id, activity.getString(label), icon, activity.themeColor(slot))

    // A badge's ground is made to lie under text; as a thin frame on the background a pure blue is hard to see.
    private fun readable(color: Int): Int {
        val ground = ColorUtils.setAlphaComponent(activity.uiColor(UiRole.BACKGROUND), 0xFF)
        if (ColorUtils.calculateContrast(ColorUtils.setAlphaComponent(color, 0xFF), ground) >= LEAST_CONTRAST) return color
        val hsl = FloatArray(HSL_PARTS).also { ColorUtils.colorToHSL(color, it) }
        // blue leans away from violet as it gets lighter
        if (hsl[0] in BLUE_HUES) hsl[0] = CLEAR_BLUE_HUE
        hsl[2] = if (ColorUtils.calculateLuminance(ground) < DARK_GROUND) LIGHT_ON_DARK else DARK_ON_LIGHT
        return ColorUtils.HSLToColor(hsl)
    }

    // ---- the order ----

    private fun sortOf(favorites: Boolean) = if (favorites && config.isCustomOrderSelected) SORT_BY_CUSTOM else config.sorting

    private fun defaultSortOf(favorites: Boolean) = if (favorites && config.defaultCustomOrder) SORT_BY_CUSTOM else config.defaultSorting

    private fun setSort(favorites: Boolean, order: Int) {
        if (order == SORT_BY_CUSTOM) {
            config.isCustomOrderSelected = true
        } else {
            if (favorites) config.isCustomOrderSelected = false
            config.sorting = order
        }
        update()
        resort()
    }

    // ---- what the head reports ----

    private fun change(filter: ContactFilter) = current()?.changeFilter(filter) ?: Unit

    override fun onClearAll() {
        val list = current() ?: return
        list.changeFilter(ContactFilter.NONE)
        val favorites = list is FavoritesFragment
        if (sortOf(favorites) != defaultSortOf(favorites)) setSort(favorites, defaultSortOf(favorites))
    }

    override fun onState(stateId: String?) {
        current()?.let { change(it.listFilter.copy(state = stateId)) }
    }

    override fun onChip(group: SkFilterModel.Group, chip: SkFilterModel.Chip) {
        val list = current() ?: return
        val filter = list.listFilter
        when (group.id) {
            GROUP_SHOW -> change(
                when (chip.id) {
                    // a lit one of a pair switches to its opposite
                    SHOW_NUMBER -> filter.copy(number = filter.number != true)
                    SHOW_NO_NUMBER -> filter.copy(number = filter.number == false)
                    SHOW_PHOTO -> filter.copy(photo = filter.photo != true)
                    SHOW_NO_PHOTO -> filter.copy(photo = filter.photo == false)
                    else -> filter.copy(birthday = !filter.birthday)
                }
            )

            GROUP_ROUTE -> change(filter.copy(routes = if (chip.on) filter.routes - chip.id else filter.routes + chip.id))

            GROUP_SORT -> {
                val favorites = list is FavoritesFragment
                val field = chip.id.toInt()
                when {
                    !chip.on -> setSort(favorites, field)
                    field != SORT_BY_CUSTOM -> setSort(favorites, sortOf(favorites) xor SORT_DESCENDING)
                }
            }

            GROUP_COLUMNS -> {
                columns?.choose?.invoke(chip.id.toInt())
                update()
            }
        }
    }

    override fun onOff(group: SkFilterModel.Group, chip: SkFilterModel.Chip) {
        val list = current() ?: return
        val filter = list.listFilter
        when (group.id) {
            GROUP_SHOW -> change(
                when (chip.id) {
                    SHOW_NUMBER, SHOW_NO_NUMBER -> filter.copy(number = null)
                    SHOW_PHOTO, SHOW_NO_PHOTO -> filter.copy(photo = null)
                    else -> filter.copy(birthday = false)
                }
            )

            GROUP_ROUTE -> change(filter.copy(routes = filter.routes - chip.id))
            GROUP_SORT -> (list is FavoritesFragment).let { setSort(it, defaultSortOf(it)) }
        }
    }

    companion object {
        // Stored with the order, the pins and the open state: never rename one of these.
        const val SCREEN_CONTACTS = "contacts"
        const val SCREEN_FAVORITES = "favorites"
        private const val GROUP_SHOW = "show"
        private const val GROUP_ROUTE = "route"
        private const val GROUP_SORT = "sort"
        private const val GROUP_COLUMNS = "columns"
        private const val SHOW_NUMBER = "number"
        private const val SHOW_NO_NUMBER = "no_number"
        private const val SHOW_PHOTO = "photo"
        private const val SHOW_NO_PHOTO = "no_photo"
        private const val SHOW_BIRTHDAY = "birthday"

        private val SORT_FIELDS = listOf(
            SORT_BY_CUSTOM to CR.string.custom,
            SORT_BY_FULL_NAME to CR.string.full_name,
            SORT_BY_FIRST_NAME to CR.string.first_name,
            SORT_BY_MIDDLE_NAME to CR.string.middle_name,
            SORT_BY_SURNAME to CR.string.surname,
            SORT_BY_DATE_CREATED to CR.string.date_created,
        )

        private const val HEAD_LIFT_DP = 11
        private const val CROSS_DP = 32
        private const val CROSS_PAD_DP = 7
        private const val COUNT_SP = 16f
        private const val COUNT_NARROW_SP = 13f
        private const val LEAST_CONTRAST = 3.0
        private const val HSL_PARTS = 3
        private val BLUE_HUES = 222f..262f
        private const val CLEAR_BLUE_HUE = 218f
        private const val DARK_GROUND = 0.2
        private const val LIGHT_ON_DARK = 0.6f
        private const val DARK_ON_LIGHT = 0.35f
    }
}
