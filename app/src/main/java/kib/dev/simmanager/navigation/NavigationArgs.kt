package kib.dev.simmanager.navigation

import androidx.navigation.NavType
import androidx.navigation.navArgument

/**
 * Shared navArgument() defs so ContactListScreen/EditContactScreen and the
 * NavHost graph builder agree on types without repeating themselves.
 */
object NavigationArgs {
    val subIdArg = navArgument(Routes.ARG_SUB_ID) { type = NavType.IntType }

    val contactIdArg = navArgument(Routes.ARG_CONTACT_ID) {
        type = NavType.StringType
        defaultValue = "new"
    }
}