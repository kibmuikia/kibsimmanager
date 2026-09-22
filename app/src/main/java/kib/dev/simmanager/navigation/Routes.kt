package kib.dev.simmanager.navigation

/**
 * Central route registry. Keep args as constants here too, so screens and
 * the host never hand-type a path/key.
 */
object Routes {
    const val PERMISSION = "permission"
    const val DASHBOARD = "dashboard"
    const val CONTACT_LIST = "contact_list"
    const val EDIT_CONTACT = "edit_contact"
    const val COPY_WIZARD = "copy_wizard"
    const val SETTINGS = "settings"

    // arg-bearing routes
    const val ARG_SUB_ID = "subId"
    const val ARG_CONTACT_ID = "contactId" // nullable-ish: "new" sentinel for create

    const val CONTACT_LIST_ROUTE = "$CONTACT_LIST/{$ARG_SUB_ID}"
    const val EDIT_CONTACT_ROUTE = "$EDIT_CONTACT/{$ARG_SUB_ID}?$ARG_CONTACT_ID={$ARG_CONTACT_ID}"

    fun contactList(subId: Int) = "$CONTACT_LIST/$subId"
    fun editContact(subId: Int, contactId: String = "new") =
        "$EDIT_CONTACT/$subId?$ARG_CONTACT_ID=$contactId"
}