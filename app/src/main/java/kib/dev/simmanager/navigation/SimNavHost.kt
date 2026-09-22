package kib.dev.simmanager.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kib.dev.simmanager.BuildConfig
import kib.dev.simmanager.core.ui.components.PlaceholderScreen
//import kib.dev.simmanager.sim.presentation.contactlist.ContactListScreen
//import kib.dev.simmanager.sim.presentation.copywizard.CopyWizardScreen
//import kib.dev.simmanager.sim.presentation.dashboard.DashboardScreen
//import kib.dev.simmanager.sim.presentation.editcontact.EditContactScreen
import kib.dev.simmanager.sim.presentation.permission.PermissionRationaleScreen
//import kib.dev.simmanager.sim.presentation.settings.SettingsScreen

/**
 * TEMP (testing-phase) START-DESTINATION OVERRIDE
 * -------------------------------------------------
 * The permission gate is wired in as [Routes.PERMISSION], but while the
 * SIM data layer is still being built out, forcing every test run through
 * a real runtime-permission grant is friction we don't need yet.
 *
 * In debug builds only, [startDestination] resolves to [Routes.DASHBOARD]
 * directly — every other route stays reachable exactly as it will in
 * production. In release builds this always evaluates to [Routes.PERMISSION].
 *
 * REMOVE this override (delete the `if` and just use PERMISSION) once real
 * debug/release build variants exist and final gating lands — tracked so
 * this doesn't need to be re-requested later.
 */
private val startDestination: String
    get() = if (BuildConfig.DEBUG) Routes.DASHBOARD else Routes.PERMISSION

@Composable
fun SimNavHost(
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Routes.PERMISSION) {
            PermissionRationaleScreen(
                onPermissionResolved = {
                    navController.navigate(Routes.DASHBOARD) {
                        // permission screen is a gate, not a back-stack stop
                        popUpTo(Routes.PERMISSION) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.DASHBOARD) {
//            DashboardScreen(
//                onOpenSimContacts = { subId ->
//                    navController.navigate(Routes.contactList(subId))
//                },
//                onOpenCopyWizard = {
//                    navController.navigate(Routes.COPY_WIZARD)
//                },
//                onOpenSettings = {
//                    navController.navigate(Routes.SETTINGS)
//                }
//            )
            PlaceholderScreen(name = "Dashboard Screen")
        }

        composable(
            route = Routes.CONTACT_LIST_ROUTE,
            arguments = listOf(NavigationArgs.subIdArg)
        ) { backStackEntry ->
//            val subId = backStackEntry.arguments?.getInt(Routes.ARG_SUB_ID) ?: return@composable
//            ContactListScreen(
//                subId = subId,
//                onAddContact = {
//                    navController.navigate(Routes.editContact(subId))
//                },
//                onEditContact = { contactId ->
//                    navController.navigate(Routes.editContact(subId, contactId))
//                },
//                onBack = { navController.popBackStack() }
//            )
            PlaceholderScreen(name = "Contact List Screen")
        }

        composable(
            route = Routes.EDIT_CONTACT_ROUTE,
            arguments = listOf(NavigationArgs.subIdArg, NavigationArgs.contactIdArg)
        ) { backStackEntry ->
//            val subId = backStackEntry.arguments?.getInt(Routes.ARG_SUB_ID) ?: return@composable
//            val contactId = backStackEntry.arguments?.getString(Routes.ARG_CONTACT_ID) ?: "new"
//            EditContactScreen(
//                subId = subId,
//                contactId = contactId.takeIf { it != "new" },
//                onSaved = { navController.popBackStack() },
//                onDeleted = { navController.popBackStack() },
//                onBack = { navController.popBackStack() }
//            )
            PlaceholderScreen(name = "Edit Contact Screen")
        }

        composable(Routes.COPY_WIZARD) {
//            CopyWizardScreen(
//                onDone = { navController.popBackStack() },
//                onBack = { navController.popBackStack() }
//            )
            PlaceholderScreen(name = "Copy Wizard Screen")
        }

        composable(Routes.SETTINGS) {
//            SettingsScreen(
//                onBack = { navController.popBackStack() }
//            )
            PlaceholderScreen(name = "Settings Screen")
        }
    }
}
