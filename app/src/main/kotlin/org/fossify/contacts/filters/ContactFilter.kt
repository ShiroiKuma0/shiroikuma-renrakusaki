package org.fossify.contacts.filters

import android.content.Context
import android.provider.ContactsContract.CommonDataKinds.Event
import org.fossify.commons.models.contacts.Contact
import org.fossify.contacts.extensions.config
import org.fossify.contacts.helpers.ROUTE_RIN
import org.fossify.contacts.helpers.ROUTE_RIN_PREFIX
import org.fossify.contacts.helpers.Rindenwa
import org.fossify.contacts.helpers.SystemMirror
import org.fossify.contacts.helpers.contactDefaultRoute

/** The three exclusive states of a contact, as its badge in the lists shows them. The ids are stored: never rename. */
const val STATE_PRIVATE = "private"
const val STATE_VISIBLE = "visible"
const val STATE_SYSTEM = "system"

fun visibilityStateOf(contact: Contact): String = when {
    !contact.isPrivate() -> STATE_SYSTEM
    contact.id in SystemMirror.cachedMirroredIds -> STATE_VISIBLE
    else -> STATE_PRIVATE
}

/**
 * What narrows a list of contacts: one [state] or all, with or without a number and a photo (null = either), only those
 * with a birthday, and the call [routes] of which a contact must have one (empty = any).
 */
data class ContactFilter(
    val state: String? = null,
    val number: Boolean? = null,
    val photo: Boolean? = null,
    val birthday: Boolean = false,
    val routes: Set<String> = emptySet(),
) {
    val isOn get() = this != NONE

    fun apply(context: Context, contacts: List<Contact>): List<Contact> = if (!isOn) contacts else contacts.filter { matches(context, it) }

    private fun matches(context: Context, contact: Contact): Boolean =
        (state == null || visibilityStateOf(contact) == state) &&
            (number == null || contact.phoneNumbers.isNotEmpty() == number) &&
            (photo == null || hasPicture(contact) == photo) &&
            (!birthday || contact.events.any { it.type == Event.TYPE_BIRTHDAY }) &&
            (routes.isEmpty() || routeKeyOf(context, contact) in routes)

    private fun hasPicture(contact: Contact) = contact.photo != null || contact.photoUri.isNotEmpty() || contact.thumbnailUri.isNotEmpty()

    fun encode(): String =
        listOf(state.orEmpty(), flag(number), flag(photo), if (birthday) "1" else "", routes.joinToString(",")).joinToString("|")

    private fun flag(value: Boolean?) = when (value) {
        null -> ""
        true -> "1"
        false -> "0"
    }

    companion object {
        val NONE = ContactFilter()
        private const val PARTS = 5

        fun decode(stored: String): ContactFilter {
            val parts = stored.split('|')
            if (parts.size != PARTS) return NONE
            val (state, number, photo, birthday, routes) = parts
            fun flag(text: String) = if (text.isEmpty()) null else text == "1"
            return ContactFilter(
                state = state.takeIf { it in setOf(STATE_PRIVATE, STATE_VISIBLE, STATE_SYSTEM) },
                number = flag(number),
                photo = flag(photo),
                birthday = birthday == "1",
                routes = routes.split(',').filter { it.isNotEmpty() }.toSet(),
            )
        }
    }
}

/** The route a contact is called by, with “the default 臨 account” resolved to the account it stands for. */
private fun routeKeyOf(context: Context, contact: Contact): String {
    val route = context.contactDefaultRoute(contact)
    if (route != ROUTE_RIN) return route
    val chosen = context.config.rinDefaultAccount
    val number = if (chosen >= 0) chosen else Rindenwa.cachedAccounts(context).firstOrNull { it.isDefault }?.number ?: -1
    return if (number >= 0) ROUTE_RIN_PREFIX + number else ROUTE_RIN
}
