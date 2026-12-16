package com.example.ui

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.outlined.AssignmentTurnedIn
import androidx.compose.material.icons.outlined.ListAlt
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.PointOfSale
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.localization.stringsFor
import com.example.ui.components.ReceiptPreviewSheet
import com.example.ui.components.ShopSetupDialog
import com.example.ui.screens.CounterDashboardScreen
import com.example.ui.screens.CustomerDetailScreen
import com.example.ui.screens.CustomersScreen
import com.example.ui.screens.FormsTrackerScreen
import com.example.ui.screens.NewBillScreen
import com.example.ui.screens.RatesAndShopScreen
import com.example.ui.viewmodel.BillingViewModel
import com.example.ui.viewmodel.CustomerFilter
import com.example.ui.viewmodel.JanSewaViewModel
import kotlinx.coroutines.launch

object AppRoutes {
    const val COUNTER = "counter"
    const val CUSTOMERS = "customers"
    const val FORMS = "forms"
    const val RATES = "rates"
    const val NEW_BILL = "new_bill"
    const val CUSTOMER_DETAIL = "customer_detail/{customerId}"

    fun customerDetail(customerId: Long) = "customer_detail/$customerId"
}

private data class TopDestination(
    val route: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val label: String,
    val testTag: String
)

@Composable
fun JanSewaApp(
    viewModel: JanSewaViewModel,
    billingViewModel: BillingViewModel
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val shopProfile by viewModel.shopProfile.collectAsStateWithLifecycle()
    val metrics by viewModel.dashboardMetrics.collectAsStateWithLifecycle()
    val bills by viewModel.allBills.collectAsStateWithLifecycle()
    val customers by viewModel.customerSummaries.collectAsStateWithLifecycle()
    val allServices by viewModel.allServices.collectAsStateWithLifecycle()
    val activeServices by viewModel.activeServices.collectAsStateWithLifecycle()
    val applications by viewModel.allApplications.collectAsStateWithLifecycle()
    val customerFilter by viewModel.customerFilter.collectAsStateWithLifecycle()
    val formStatusFilter by viewModel.formStatusFilter.collectAsStateWithLifecycle()
    val billingDraft by billingViewModel.state.collectAsStateWithLifecycle()

    val strings = remember(shopProfile.language) { stringsFor(shopProfile.language) }
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    var activeReceiptBillId by remember { mutableStateOf<Long?>(null) }
    var showShopSetupDialog by remember { mutableStateOf(false) }

    val topDestinations = remember(strings) {
        listOf(
            TopDestination(
                route = AppRoutes.COUNTER,
                selectedIcon = Icons.Filled.PointOfSale,
                unselectedIcon = Icons.Outlined.PointOfSale,
                label = strings.navCounter,
                testTag = "nav_counter"
            ),
            TopDestination(
                route = AppRoutes.CUSTOMERS,
                selectedIcon = Icons.Filled.People,
                unselectedIcon = Icons.Outlined.People,
                label = strings.navCustomers,
                testTag = "nav_customers"
            ),
            TopDestination(
                route = AppRoutes.FORMS,
                selectedIcon = Icons.Filled.AssignmentTurnedIn,
                unselectedIcon = Icons.Outlined.AssignmentTurnedIn,
                label = strings.navForms,
                testTag = "nav_forms"
            ),
            TopDestination(
                route = AppRoutes.RATES,
                selectedIcon = Icons.Filled.ListAlt,
                unselectedIcon = Icons.Outlined.ListAlt,
                label = strings.navRates,
                testTag = "nav_rates"
            )
        )
    }

    val isTopLevel = currentRoute in topDestinations.map { it.route }

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun openNewBill(customerId: Long? = null) {
        val preselected = customerId?.let { id -> customers.firstOrNull { it.id == id } }
        billingViewModel.resetDraft(preselected)
        navController.navigate(AppRoutes.NEW_BILL)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 840.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (useNavRail && isTopLevel) {
                NavigationRail(
                    header = {
                        FloatingActionButton(
                            onClick = { openNewBill() },
                            containerColor = MaterialTheme.colorScheme.secondary,
                            contentColor = MaterialTheme.colorScheme.onSecondary,
                            modifier = Modifier
                                .padding(top = 12.dp, bottom = 8.dp)
                                .testTag("rail_new_bill_fab")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = strings.newBill)
                        }
                    }
                ) {
                    Spacer(Modifier.weight(1f))
                    topDestinations.forEach { dest ->
                        val selected = currentRoute == dest.route
                        NavigationRailItem(
                            selected = selected,
                            onClick = { navigateTopLevel(dest.route) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                    contentDescription = dest.label
                                )
                            },
                            label = { Text(dest.label, maxLines = 1) },
                            modifier = Modifier.testTag(dest.testTag)
                        )
                    }
                    Spacer(Modifier.weight(1f))
                }
            }

            Scaffold(
                modifier = Modifier.weight(1f),
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                floatingActionButton = {
                    if (!useNavRail && (currentRoute == AppRoutes.COUNTER || currentRoute == AppRoutes.CUSTOMERS)) {
                        ExtendedFloatingActionButton(
                            onClick = { openNewBill() },
                            icon = { Icon(Icons.Default.Add, contentDescription = null) },
                            text = { Text(strings.newBill) },
                            containerColor = MaterialTheme.colorScheme.secondary,
                            contentColor = MaterialTheme.colorScheme.onSecondary,
                            modifier = Modifier.testTag("fab_new_bill")
                        )
                    }
                },
                bottomBar = {
                    if (!useNavRail && isTopLevel) {
                        NavigationBar {
                            topDestinations.forEach { dest ->
                                val selected = currentRoute == dest.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTopLevel(dest.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.label
                                        )
                                    },
                                    label = { Text(dest.label, maxLines = 1) },
                                    modifier = Modifier.testTag(dest.testTag)
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                val contentModifier = if (isTopLevel) Modifier.padding(innerPadding) else Modifier

                NavHost(
                    navController = navController,
                    startDestination = AppRoutes.COUNTER,
                    modifier = Modifier.fillMaxSize()
                ) {
                    composable(AppRoutes.COUNTER) {
                        CounterDashboardScreen(
                            shopProfile = shopProfile,
                            metrics = metrics,
                            bills = bills,
                            strings = strings,
                            onCycleLanguage = viewModel::cycleLanguage,
                            onOpenShopSetup = { showShopSetupDialog = true },
                            onOpenNewBill = { openNewBill() },
                            onOpenUdhaarTab = {
                                viewModel.setCustomerFilter(CustomerFilter.UDHAAR_ONLY)
                                navigateTopLevel(AppRoutes.CUSTOMERS)
                            },
                            onOpenFormsTab = { navigateTopLevel(AppRoutes.FORMS) },
                            onOpenRatesTab = { navigateTopLevel(AppRoutes.RATES) },
                            onSelectBill = { billId -> activeReceiptBillId = billId },
                            modifier = contentModifier
                        )
                    }

                    composable(AppRoutes.CUSTOMERS) {
                        CustomersScreen(
                            customers = customers,
                            activeFilter = customerFilter,
                            strings = strings,
                            onFilterChange = viewModel::setCustomerFilter,
                            onSelectCustomer = { customerId ->
                                navController.navigate(AppRoutes.customerDetail(customerId))
                            },
                            onAddCustomer = viewModel::saveCustomer,
                            modifier = contentModifier
                        )
                    }

                    composable(AppRoutes.FORMS) {
                        FormsTrackerScreen(
                            applications = applications,
                            customers = customers,
                            activeStatusFilter = formStatusFilter,
                            shopProfile = shopProfile,
                            strings = strings,
                            onStatusFilterChange = viewModel::setFormStatusFilter,
                            onAdvanceStatus = viewModel::advanceFormStatus,
                            onUpdateApplication = viewModel::updateFormApplication,
                            onAddStandaloneForm = viewModel::addStandaloneApplication,
                            onDeleteApplication = viewModel::deleteFormApplication,
                            modifier = contentModifier
                        )
                    }

                    composable(AppRoutes.RATES) {
                        RatesAndShopScreen(
                            shopProfile = shopProfile,
                            services = allServices,
                            strings = strings,
                            onLanguageSelected = viewModel::setLanguage,
                            onOpenShopSetup = { showShopSetupDialog = true },
                            onSaveService = viewModel::saveService,
                            onDeleteService = viewModel::deleteService,
                            modifier = contentModifier
                        )
                    }

                    composable(AppRoutes.NEW_BILL) {
                        NewBillScreen(
                            draft = billingDraft,
                            customers = customers,
                            services = activeServices,
                            language = shopProfile.language,
                            strings = strings,
                            billingViewModel = billingViewModel,
                            onBack = { navController.popBackStack() },
                            onBillCreated = { billId ->
                                navController.popBackStack()
                                activeReceiptBillId = billId
                            }
                        )
                    }

                    composable(
                        route = AppRoutes.CUSTOMER_DETAIL,
                        arguments = listOf(navArgument("customerId") { type = NavType.LongType })
                    ) { entry ->
                        val customerId = entry.arguments?.getLong("customerId") ?: 0L
                        val detailFlow = remember(customerId) {
                            viewModel.observeCustomerDetail(customerId)
                        }
                        val detail by detailFlow.collectAsStateWithLifecycle(
                            initialValue = com.example.ui.viewmodel.CustomerDetailState()
                        )
                        if (detail.summary != null) {
                            CustomerDetailScreen(
                                detail = detail,
                                shopProfile = shopProfile,
                                strings = strings,
                                onBack = { navController.popBackStack() },
                                onNewBillForCustomer = { cust -> openNewBill(cust.id) },
                                onSelectBill = { billId -> activeReceiptBillId = billId },
                                onRecordUdhaarPayment = { amount, mode, note ->
                                    viewModel.recordUdhaarPayment(customerId, amount, mode, note)
                                    coroutineScope.launch {
                                        snackbarHostState.showSnackbar(strings.paymentSavedMsg)
                                    }
                                },
                                onUpdateCustomer = viewModel::saveCustomer,
                                onDeleteCustomer = viewModel::deleteCustomer
                            )
                        }
                    }
                }
            }
        }
    }

    // Receipt Preview Sheet for any selected/newly-created bill
    val receiptId = activeReceiptBillId
    if (receiptId != null) {
        val billFlow = remember(receiptId) { viewModel.observeBill(receiptId) }
        val billWithItems by billFlow.collectAsStateWithLifecycle(initialValue = null)
        LaunchedEffect(receiptId, billWithItems) {
            // Observe stream smoothly
        }
        val loadedBill = billWithItems
        if (loadedBill != null) {
            ReceiptPreviewSheet(
                billWithItems = loadedBill,
                shopProfile = shopProfile,
                strings = strings,
                onDismiss = { activeReceiptBillId = null },
                onDeleteBill = { viewModel.deleteBill(loadedBill.bill.id) }
            )
        }
    }

    if (showShopSetupDialog) {
        ShopSetupDialog(
            profile = shopProfile,
            strings = strings,
            onDismiss = { showShopSetupDialog = false },
            onSave = { updated ->
                viewModel.saveShopProfile(updated)
                coroutineScope.launch {
                    snackbarHostState.showSnackbar(stringsFor(updated.language).shopSavedMsg)
                }
            }
        )
    }
}
