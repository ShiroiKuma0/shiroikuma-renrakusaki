package org.fossify.contacts.helpers

import org.fossify.commons.filedialog.SkFileKind
import org.fossify.contacts.R

/** The kinds of file this app saves and opens through the commons' file dialog. */
object FileKinds {
    val EXPORT = SkFileKind(R.string.files_kind_export, setOf("zip"), arrayOf("application/zip", "application/octet-stream", "*/*"))
    val VCARD = SkFileKind(R.string.files_kind_vcard, setOf("vcf"), arrayOf("text/x-vcard", "text/vcard"))

    // Narrower than the commons' own FONT: importFont takes no TTC.
    val FONT = SkFileKind(R.string.files_kind_font, setOf("ttf", "otf"), arrayOf("*/*"))
}
