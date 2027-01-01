package org.fossify.contacts.extensions

import android.media.AudioManager
import android.media.RingtoneManager
import org.fossify.commons.dialogs.SelectAlarmSoundDialog
import org.fossify.commons.extensions.getDefaultAlarmSound
import org.fossify.commons.helpers.SILENT
import org.fossify.commons.models.AlarmSound
import org.fossify.contacts.activities.SimpleActivity

/**
 * The commons' list of ringtones: the phone's default, no sound, the phone's own and the added ones. [current] is the
 * ringtone as a contact stores it: null for the default, empty for silence. [onPicked] gets the chosen sound with its
 * address in that same form; nothing is called when nothing was marked. A sound added from a file arrives in
 * onActivityResult under [addSoundRequest] instead: hand it to storeNewYourAlarmSound.
 */
fun SimpleActivity.pickRingtone(current: String?, addSoundRequest: Int, onPicked: (AlarmSound) -> Unit) {
    val marked = when {
        current == null -> getDefaultAlarmSound(RingtoneManager.TYPE_RINGTONE).uri
        current.isEmpty() -> SILENT
        // Android's list, used until +147, stored "…/123?title=…&canonical=1"; ours knows the plain address
        else -> current.substringBefore('?')
    }
    SelectAlarmSoundDialog(
        this, marked, AudioManager.STREAM_RING, addSoundRequest, RingtoneManager.TYPE_RINGTONE, true,
        onAlarmPicked = { sound ->
            // the platform reads an empty ringtone as silence; "silent" is a word of the commons alone
            if (sound != null) onPicked(if (sound.uri == SILENT) sound.copy(uri = "") else sound)
        },
        onAlarmSoundDeleted = {},
    )
}
