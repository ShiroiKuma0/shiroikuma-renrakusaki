package org.fossify.contacts.fragments

import org.fossify.commons.helpers.uiColor
import org.fossify.commons.helpers.UiRole
import org.fossify.commons.extensions.rippleDrawable
import android.content.Context
import android.content.Intent
import android.util.AttributeSet
import android.view.ViewGroup
import android.widget.RelativeLayout
import androidx.coordinatorlayout.widget.CoordinatorLayout
import com.qtalk.recyclerviewfastscroller.RecyclerViewFastScroller
import com.reddit.indicatorfastscroll.FastScrollItemIndicator
import com.reddit.indicatorfastscroll.FastScrollerThumbView
import com.reddit.indicatorfastscroll.FastScrollerView
import org.fossify.commons.adapters.MyRecyclerViewAdapter
import org.fossify.commons.extensions.*
import org.fossify.commons.helpers.*
import org.fossify.commons.models.contacts.Contact
import org.fossify.commons.models.contacts.Group
import org.fossify.commons.views.MyFloatingActionButton
import org.fossify.commons.views.MyRecyclerView
import org.fossify.commons.views.MyTextView
import org.fossify.contacts.R
import org.fossify.contacts.activities.GroupContactsActivity
import org.fossify.contacts.activities.InsertOrEditContactActivity
import org.fossify.contacts.activities.MainActivity
import org.fossify.contacts.activities.SimpleActivity
import org.fossify.contacts.adapters.ContactsAdapter
import org.fossify.contacts.adapters.GroupsAdapter
import org.fossify.contacts.databinding.FragmentLayoutBinding
import org.fossify.contacts.databinding.FragmentLettersLayoutBinding
import org.fossify.contacts.extensions.ThemeSlot
import org.fossify.contacts.extensions.config
import org.fossify.contacts.extensions.themeColor
import org.fossify.contacts.filters.ContactFilter
import org.fossify.contacts.filters.FilterHost
import org.fossify.contacts.filters.visibilityStateOf
import org.fossify.contacts.helpers.AVOID_CHANGING_TEXT_TAG
import org.fossify.contacts.helpers.AVOID_CHANGING_VISIBILITY_TAG
import org.fossify.contacts.helpers.Config
import org.fossify.contacts.helpers.GROUP
import org.fossify.contacts.helpers.foldKana
import org.fossify.contacts.helpers.readingOf
import org.fossify.contacts.interfaces.RefreshContactsListener
import java.util.Locale

abstract class MyViewPagerFragment<Binding : MyViewPagerFragment.InnerBinding>(context: Context, attributeSet: AttributeSet) :
    CoordinatorLayout(context, attributeSet) {
    protected var activity: SimpleActivity? = null
    protected var allContacts = ArrayList<Contact>()

    private var lastHashCode = 0
    private var contactsIgnoringSearch = listOf<Contact>()
    private var groupsIgnoringSearch = listOf<Group>()
    private lateinit var config: Config
    protected lateinit var innerBinding: Binding

    /** Everything of this page before it is narrowed, in its order. */
    protected var pageContacts = listOf<Contact>()

    /** What narrows the page (filters/FilterHost); on the main screen it is remembered, in the chooser it is not. */
    var listFilter = ContactFilter.NONE
        private set
    private var searchQuery = ""

    var shownCount = 0
        protected set
    var totalCount = 0
        protected set

    /** The counts, the filter or the order changed. */
    var onListChanged: (() -> Unit)? = null

    /** The list was filled anew after a tap on a filter. */
    var onListRebuilt: (() -> Unit)? = null

    val listView: MyRecyclerView get() = innerBinding.fragmentList

    var skipHashComparing = false
    var forceListRedraw = false

    fun setupFragment(activity: SimpleActivity) {
        config = activity.config
        if (this.activity == null) {
            this.activity = activity
            filterKey()?.let { listFilter = ContactFilter.decode(config.getContactFilter(it)) }
            innerBinding.fragmentFab.beGoneIf(activity is InsertOrEditContactActivity)
            innerBinding.fragmentFab.setOnClickListener {
                fabClicked()
            }

            innerBinding.fragmentPlaceholder2.setOnClickListener {
                placeholderClicked()
            }

            innerBinding.fragmentPlaceholder2.underlineText()

            when (this) {
                is ContactsFragment -> {
                    innerBinding.fragmentFab.contentDescription = activity.getString(org.fossify.commons.R.string.create_new_contact)
                }

                is FavoritesFragment -> {
                    innerBinding.fragmentPlaceholder.text = activity.getString(R.string.no_favorites)
                    innerBinding.fragmentPlaceholder2.text = activity.getString(org.fossify.commons.R.string.add_favorites)
                    innerBinding.fragmentFab.contentDescription = activity.getString(org.fossify.commons.R.string.add_favorites)
                }

                is GroupsFragment -> {
                    innerBinding.fragmentPlaceholder.text = activity.getString(R.string.no_group_created)
                    innerBinding.fragmentPlaceholder2.text = activity.getString(R.string.create_group)
                    innerBinding.fragmentFab.contentDescription = activity.getString(R.string.create_group)
                }
            }
        }
    }

    fun setupColors(textColor: Int, adjustedPrimaryColor: Int) {
        // Each tab has its own name / fast-scroller slot; defaults inherit the foundation text / primary.
        val nameColor = when (this) {
            is FavoritesFragment -> context.themeColor(ThemeSlot.FAVORITE_NAME)
            is GroupsFragment -> context.themeColor(ThemeSlot.GROUP_NAME)
            else -> context.themeColor(ThemeSlot.CONTACT_NAME)
        }
        val fastscrollerColor = when (this) {
            is FavoritesFragment -> context.themeColor(ThemeSlot.FAVORITE_FASTSCROLLER)
            is GroupsFragment -> context.themeColor(ThemeSlot.GROUP_FASTSCROLLER)
            else -> context.themeColor(ThemeSlot.CONTACT_FASTSCROLLER)
        }

        when (this) {
            is GroupsFragment -> (innerBinding.fragmentList.adapter as? GroupsAdapter)?.updateTextColor(nameColor)
            else -> (innerBinding.fragmentList.adapter as? ContactsAdapter)?.apply {
                updateTextColor(nameColor)
            }
        }

        context.updateTextColors(innerBinding.fragmentWrapper.parent as ViewGroup)
        innerBinding.fragmentFastscroller?.updateColors(fastscrollerColor)
        innerBinding.fragmentPlaceholder2.setTextColor(adjustedPrimaryColor)
        innerBinding.fragmentPlaceholder2.background = context.rippleDrawable(PLACEHOLDER_RIPPLE_RADIUS_DP)

        innerBinding.letterFastscroller?.textColor = textColor.getColorStateList()
        innerBinding.letterFastscroller?.pressedTextColor = fastscrollerColor
        innerBinding.letterFastscrollerThumb?.fontSize = context.getTextSize()
        innerBinding.letterFastscrollerThumb?.textColor = context.uiColor(UiRole.SCROLL_BUBBLE_TEXT)
        innerBinding.letterFastscrollerThumb?.thumbColor = fastscrollerColor.getColorStateList()
    }

    fun startNameWithSurnameChanged(startNameWithSurname: Boolean) {
        if (this !is GroupsFragment) {
            (innerBinding.fragmentList.adapter as? ContactsAdapter)?.apply {
                config.sorting = if (startNameWithSurname) SORT_BY_SURNAME else SORT_BY_FIRST_NAME
                config.defaultSorting = config.sorting
                (this@MyViewPagerFragment.activity!! as MainActivity).refreshContacts(TAB_CONTACTS or TAB_FAVORITES)
            }
        }
    }

    fun refreshContacts(contacts: ArrayList<Contact>, placeholderText: String? = null) {
        if ((config.showTabs and TAB_CONTACTS == 0 && this is ContactsFragment && activity !is InsertOrEditContactActivity) ||
            (config.showTabs and TAB_FAVORITES == 0 && this is FavoritesFragment) ||
            (config.showTabs and TAB_GROUPS == 0 && this is GroupsFragment)
        ) {
            return
        }

        if (config.lastUsedContactSource.isEmpty()) {
            val grouped = contacts.groupBy { it.source }.maxWithOrNull(compareBy { it.value.size })
            config.lastUsedContactSource = grouped?.key ?: ""
        }

        allContacts = contacts
        pageContacts = when (this) {
            is GroupsFragment -> contacts
            is FavoritesFragment -> {
                val contactSources = activity!!.getVisibleContactSources()
                val favouriteContacts = contacts
                    .filter { it.starred == 1 && contactSources.contains(it.source) }

                if (activity!!.config.isCustomOrderSelected) {
                    sortFavourites(favouriteContacts)
                } else {
                    favouriteContacts
                }
            }

            else -> {
                val contactSources = activity!!.getVisibleContactSources()
                contacts.filter { contactSources.contains(it.source) }
            }
        }

        val filtered = listFilter.apply(context, pageContacts)
        if (this !is GroupsFragment) totalCount = pageContacts.size

        var currentHash = 0
        filtered.forEach {
            currentHash += it.getHashWithoutPrivatePhoto()
        }

        if (currentHash != lastHashCode || skipHashComparing || filtered.isEmpty()) {
            skipHashComparing = false
            lastHashCode = currentHash
            activity?.runOnUiThread {
                setupContacts(filtered)

                if (placeholderText != null) {
                    innerBinding.fragmentPlaceholder.text = placeholderText
                    innerBinding.fragmentPlaceholder.tag = AVOID_CHANGING_TEXT_TAG
                    innerBinding.fragmentPlaceholder2.beGone()
                    innerBinding.fragmentPlaceholder2.tag = AVOID_CHANGING_VISIBILITY_TAG
                }
                onListChanged?.invoke()
            }
        } else {
            activity?.runOnUiThread { onListChanged?.invoke() }
        }
    }

    // The filter is remembered per page on the main screen only: the chooser opens with the whole list.
    private fun filterKey(): String? = when {
        activity !is MainActivity -> null
        this is ContactsFragment -> FilterHost.SCREEN_CONTACTS
        this is FavoritesFragment -> FilterHost.SCREEN_FAVORITES
        else -> null
    }

    /** Narrows the page by [filter] at once, keeping the search. */
    fun changeFilter(filter: ContactFilter) {
        if (filter == listFilter) return
        listFilter = filter
        filterKey()?.let { config.setContactFilter(it, filter.encode()) }
        finishActMode()
        lastHashCode = 0
        setupContacts(filter.apply(context, pageContacts))
        if (searchQuery.isNotEmpty()) onSearchQueryChanged(searchQuery)
        innerBinding.fragmentList.scrollToPosition(0)
        onListRebuilt?.invoke()
        onListChanged?.invoke()
    }

    /** How many contacts of the whole page are in each state. */
    fun stateCounts(): Map<String, Int> = pageContacts.groupingBy { visibilityStateOf(it) }.eachCount()

    // A list that is empty only because it is narrowed says so, and offers the filters instead of its usual line.
    private fun showEmptyReason(shown: Int) {
        if (shown > 0 || innerBinding.fragmentPlaceholder.tag == AVOID_CHANGING_TEXT_TAG) return
        val narrowed = pageContacts.isNotEmpty()
        innerBinding.fragmentPlaceholder.setText(
            if (this is FavoritesFragment && !narrowed) R.string.no_favorites else org.fossify.commons.R.string.no_contacts_found
        )
        innerBinding.fragmentPlaceholder2.setText(
            if (this is FavoritesFragment && !narrowed) org.fossify.commons.R.string.add_favorites else org.fossify.commons.R.string.change_filter
        )
        innerBinding.fragmentPlaceholder2.underlineText()
        innerBinding.fragmentPlaceholder2.beVisibleIf(narrowed || this is FavoritesFragment)
    }

    /** True when the list is empty only because a filter is on. */
    protected fun isEmptiedByFilter() = listFilter.isOn && pageContacts.isNotEmpty()

    private fun sortFavourites(contacts: List<Contact>): List<Contact> {
        val favoritesOrder = activity?.config?.favoritesContactsOrder
        if (favoritesOrder.isNullOrEmpty()) {
            return contacts
        }

        val orderList = Converters().jsonToStringList(favoritesOrder)
        val map = orderList.withIndex().associate { it.value to it.index }

        return contacts.sortedBy { contact ->
            map[contact.id.toString()]
        }
    }

    private fun setupContacts(contacts: List<Contact>) {
        when (this) {
            is GroupsFragment -> {
                setupGroupsAdapter(contacts) {
                    groupsIgnoringSearch = (innerBinding.fragmentList.adapter as? GroupsAdapter)?.groups ?: ArrayList()
                    shownCount = groupsIgnoringSearch.size
                    totalCount = groupsIgnoringSearch.size
                    onListChanged?.invoke()
                }
            }

            is FavoritesFragment -> {
                setupContactsFavoritesAdapter(contacts)
                shownCount = contacts.size
                showEmptyReason(contacts.size)
                contactsIgnoringSearch = (innerBinding.fragmentList.adapter as? ContactsAdapter)?.contactItems ?: listOf()
                setupLetterFastscroller(contacts)
                innerBinding.letterFastscrollerThumb.setupWithFastScroller(innerBinding.letterFastscroller)
            }

            is ContactsFragment -> {
                setupContactsAdapter(contacts)
                shownCount = contacts.size
                showEmptyReason(contacts.size)
                contactsIgnoringSearch = (innerBinding.fragmentList.adapter as? ContactsAdapter)?.contactItems ?: ArrayList()
                setupLetterFastscroller(contacts)
                innerBinding.letterFastscrollerThumb.setupWithFastScroller(innerBinding.letterFastscroller)
            }
        }
    }

    private fun setupGroupsAdapter(contacts: List<Contact>, callback: () -> Unit) {
        ContactsHelper(activity!!).getStoredGroups {
            var storedGroups = it
            contacts.forEach {
                it.groups.forEach {
                    val group = it
                    val storedGroup = storedGroups.firstOrNull { it.id == group.id }
                    storedGroup?.addContact()
                }
            }

            storedGroups = storedGroups.asSequence().sortedWith(compareBy { it.title.lowercase(Locale.getDefault()).normalizeString() })
                .toMutableList() as ArrayList<Group>

            innerBinding.fragmentPlaceholder2.beVisibleIf(storedGroups.isEmpty())
            innerBinding.fragmentPlaceholder.beVisibleIf(storedGroups.isEmpty())
            innerBinding.letterFastscroller?.beVisibleIf(storedGroups.isNotEmpty())

            val currAdapter = innerBinding.fragmentList.adapter
            if (currAdapter == null) {
                GroupsAdapter(activity as SimpleActivity, storedGroups, activity as RefreshContactsListener, innerBinding.fragmentList) {
                    activity?.hideKeyboard()
                    Intent(activity, GroupContactsActivity::class.java).apply {
                        putExtra(GROUP, it as Group)
                        activity!!.startActivity(this)
                    }
                }.apply {
                    innerBinding.fragmentList.adapter = this
                }

                if (context.areSystemAnimationsEnabled) {
                    innerBinding.fragmentList.scheduleLayoutAnimation()
                }
            } else {
                (currAdapter as GroupsAdapter).apply {
                    showContactThumbnails = activity.config.showContactThumbnails
                    updateItems(storedGroups)
                }
            }

            callback()
        }
    }

    fun showContactThumbnailsChanged(showThumbnails: Boolean) {
        if (this is GroupsFragment) {
            (innerBinding.fragmentList.adapter as? GroupsAdapter)?.apply {
                showContactThumbnails = showThumbnails
                notifyDataSetChanged()
            }
        } else {
            (innerBinding.fragmentList.adapter as? ContactsAdapter)?.apply {
                showContactThumbnails = showThumbnails
                notifyDataSetChanged()
            }
        }
    }

    fun setupLetterFastscroller(contacts: List<Contact>) {
        val sorting = context.config.sorting
        innerBinding.letterFastscroller?.setupWithRecyclerView(innerBinding.fragmentList, { position ->
            try {
                val contact = contacts[position]
                var name = when {
                    contact.isABusinessContact() -> contact.getFullCompany()
                    sorting and SORT_BY_SURNAME != 0 && contact.surname.isNotEmpty() -> contact.surname
                    sorting and SORT_BY_MIDDLE_NAME != 0 && contact.middleName.isNotEmpty() -> contact.middleName
                    sorting and SORT_BY_FIRST_NAME != 0 && contact.firstName.isNotEmpty() -> contact.firstName
                    context.config.startNameWithSurname -> contact.surname
                    else -> contact.firstName
                }

                if (name.isEmpty()) {
                    name = contact.getNameToDisplay()
                }

                val character = if (name.isNotEmpty()) name.substring(0, 1) else ""
                FastScrollItemIndicator.Text(character.normalizeString().uppercase(Locale.getDefault()))
            } catch (e: Exception) {
                FastScrollItemIndicator.Text("")
            }
        })
    }

    fun fontSizeChanged() {
        if (this is GroupsFragment) {
            (innerBinding.fragmentList.adapter as? GroupsAdapter)?.apply {
                fontSize = activity.getTextSize()
                notifyDataSetChanged()
            }
        } else {
            (innerBinding.fragmentList.adapter as? ContactsAdapter)?.apply {
                fontSize = activity.getTextSize()
                notifyDataSetChanged()
            }
        }
    }

    fun finishActMode() {
        (innerBinding.fragmentList.adapter as? MyRecyclerViewAdapter)?.finishActMode()
    }

    fun onSearchQueryChanged(text: String) {
        val adapter = innerBinding.fragmentList.adapter
        val fixedText = text.trim().replace("\\s+".toRegex(), " ")
        searchQuery = text
        if (adapter is ContactsAdapter) {
            val shouldNormalize = fixedText.normalizeString() == fixedText
            val foldedQuery = foldKana(fixedText)
            val filtered = contactsIgnoringSearch.filter {
                getProperText(it.getNameToDisplay(), shouldNormalize).contains(fixedText, true) ||
                    getProperText(it.nickname, shouldNormalize).contains(fixedText, true) ||
                    // Reading (フリガナ) matches kana-insensitively: a hiragana query finds katakana readings.
                    foldKana(readingOf(it)).contains(foldedQuery, true) ||
                    (fixedText.toLongOrNull() != null && it.phoneNumbers.any {
                        fixedText.normalizePhoneNumber().isNotEmpty() && it.normalizedNumber.contains(fixedText.normalizePhoneNumber(), true)
                    }) ||
                    it.emails.any { it.value.contains(fixedText, true) } ||
                    it.addresses.any { getProperText(it.value, shouldNormalize).contains(fixedText, true) } ||
                    it.IMs.any { it.value.contains(fixedText, true) } ||
                    getProperText(it.notes, shouldNormalize).contains(fixedText, true) ||
                    getProperText(it.organization.company, shouldNormalize).contains(fixedText, true) ||
                    getProperText(it.organization.jobPosition, shouldNormalize).contains(fixedText, true) ||
                    it.websites.any { it.contains(fixedText, true) }
            } as ArrayList

            filtered.sortBy {
                val nameToDisplay = it.getNameToDisplay()
                !getProperText(nameToDisplay, shouldNormalize).startsWith(fixedText, true) && !nameToDisplay.contains(fixedText, true)
            }

            if (filtered.isEmpty() && this@MyViewPagerFragment is FavoritesFragment) {
                if (innerBinding.fragmentPlaceholder.tag != AVOID_CHANGING_TEXT_TAG) {
                    innerBinding.fragmentPlaceholder.text = activity?.getString(org.fossify.commons.R.string.no_contacts_found)
                }
            }

            innerBinding.fragmentPlaceholder.beVisibleIf(filtered.isEmpty())
            adapter.updateItems(filtered, fixedText.normalizeString())
            setupLetterFastscroller(filtered)
            shownCount = filtered.size
            onListChanged?.invoke()
        } else if (adapter is GroupsAdapter) {
            val filtered = groupsIgnoringSearch.filter {
                it.title.contains(fixedText, true)
            } as ArrayList

            if (filtered.isEmpty()) {
                innerBinding.fragmentPlaceholder.text = activity?.getString(org.fossify.commons.R.string.no_items_found)
            }

            innerBinding.fragmentPlaceholder.beVisibleIf(filtered.isEmpty())
            adapter.updateItems(filtered, text)
            shownCount = filtered.size
            onListChanged?.invoke()
        }
    }

    fun onSearchClosed() {
        searchQuery = ""
        if (innerBinding.fragmentList.adapter is ContactsAdapter) {
            (innerBinding.fragmentList.adapter as? ContactsAdapter)?.updateItems(contactsIgnoringSearch)
            setupLetterFastscroller(contactsIgnoringSearch)
            setupViewVisibility(contactsIgnoringSearch.isNotEmpty())
            shownCount = contactsIgnoringSearch.size
            showEmptyReason(shownCount)
        } else if (innerBinding.fragmentList.adapter is GroupsAdapter) {
            (innerBinding.fragmentList.adapter as? GroupsAdapter)?.updateItems(ArrayList(groupsIgnoringSearch))
            setupViewVisibility(groupsIgnoringSearch.isNotEmpty())
            shownCount = groupsIgnoringSearch.size
        }

        onListChanged?.invoke()
    }

    fun setupViewVisibility(hasItemsToShow: Boolean) {
        if (innerBinding.fragmentPlaceholder2.tag != AVOID_CHANGING_VISIBILITY_TAG) {
            innerBinding.fragmentPlaceholder2.beVisibleIf(!hasItemsToShow)
        }

        innerBinding.fragmentPlaceholder.beVisibleIf(!hasItemsToShow)
        innerBinding.fragmentList.beVisibleIf(hasItemsToShow)
    }

    abstract fun fabClicked()

    abstract fun placeholderClicked()

    interface InnerBinding {
        val fragmentList: MyRecyclerView
        val fragmentPlaceholder: MyTextView
        val fragmentPlaceholder2: MyTextView
        val fragmentFab: MyFloatingActionButton
        val fragmentWrapper: RelativeLayout
        val letterFastscroller: FastScrollerView?
        val letterFastscrollerThumb: FastScrollerThumbView?
        val fragmentFastscroller: RecyclerViewFastScroller?
    }

    class LetterLayout(val binding: FragmentLettersLayoutBinding) : InnerBinding {
        override val fragmentList: MyRecyclerView = binding.fragmentList
        override val fragmentPlaceholder: MyTextView = binding.fragmentPlaceholder
        override val fragmentPlaceholder2: MyTextView = binding.fragmentPlaceholder2
        override val fragmentFab: MyFloatingActionButton = binding.fragmentFab
        override val fragmentWrapper: RelativeLayout = binding.fragmentWrapper
        override val letterFastscroller: FastScrollerView = binding.letterFastscroller
        override val letterFastscrollerThumb: FastScrollerThumbView = binding.letterFastscrollerThumb
        override val fragmentFastscroller: RecyclerViewFastScroller? = null
    }

    class FragmentLayout(val binding: FragmentLayoutBinding) : InnerBinding {
        override val fragmentList: MyRecyclerView = binding.fragmentList
        override val fragmentPlaceholder: MyTextView = binding.fragmentPlaceholder
        override val fragmentPlaceholder2: MyTextView = binding.fragmentPlaceholder2
        override val fragmentFab: MyFloatingActionButton = binding.fragmentFab
        override val fragmentWrapper: RelativeLayout = binding.fragmentWrapper
        override val letterFastscroller: FastScrollerView? = null
        override val letterFastscrollerThumb: FastScrollerThumbView? = null
        override val fragmentFastscroller: RecyclerViewFastScroller = binding.fragmentFastscroller
    }
}

private const val PLACEHOLDER_RIPPLE_RADIUS_DP = 16f
