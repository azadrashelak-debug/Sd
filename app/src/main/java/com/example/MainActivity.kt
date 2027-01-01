package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Agriculture
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.AuthScreen
import com.example.auth.signOut
import com.example.data.Farmer
import com.example.data.FieldVisit
import com.example.data.SaaoRepository
import com.example.data.UiState
import com.example.ui.SaaoViewModel
import com.example.ui.components.OfficerProfileDialog
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.FarmerEditorSheet
import com.example.ui.screens.FarmersScreen
import com.example.ui.screens.TaskEditorSheet
import com.example.ui.screens.ToolsScreen
import com.example.ui.screens.VisitEditorSheet
import com.example.ui.screens.VisitsScreen
import com.example.ui.theme.SmartSaaoTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

private enum class SaaoTab(
  val labelRes: Int,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
) {
  HOME(R.string.nav_home, Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
  FARMERS(R.string.nav_farmers, Icons.Rounded.People, Icons.Outlined.People, "nav_farmers"),
  VISITS(R.string.nav_visits, Icons.Rounded.Assignment, Icons.Outlined.Assignment, "nav_visits"),
  TOOLS(R.string.nav_tools, Icons.Rounded.Science, Icons.Outlined.Science, "nav_tools"),
}

internal fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
  val listener = FirebaseAuth.AuthStateListener { auth ->
    trySend(auth.currentUser)
  }
  addAuthStateListener(listener)
  awaitClose { removeAuthStateListener(listener) }
}

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      SmartSaaoTheme {
        SmartSaaoRoot()
      }
    }
  }
}

@Composable
private fun SmartSaaoRoot(auth: FirebaseAuth = Firebase.auth) {
  val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
  val user = currentUser
  if (user == null) {
    AuthScreen(onAuthSuccess = {})
  } else {
    key(user.uid) {
      SmartSaaoApp(
        currentUserId = user.uid,
        officerName = user.displayName.orEmpty(),
        officerEmail = user.email.orEmpty(),
      )
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SmartSaaoApp(
  currentUserId: String,
  officerName: String,
  officerEmail: String,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val credentialManager = remember(context) { CredentialManager.create(context) }

  val saaoViewModel: SaaoViewModel = viewModel(
    key = currentUserId,
    factory = viewModelFactory {
      initializer {
        val app = checkNotNull(this[APPLICATION_KEY]) {
          "APPLICATION_KEY missing from CreationExtras"
        }
        val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
        SaaoViewModel(SaaoRepository(db), currentUserId)
      }
    },
  )

  val farmersState by saaoViewModel.farmersState.collectAsStateWithLifecycle()
  val visitsState by saaoViewModel.visitsState.collectAsStateWithLifecycle()
  val tasksState by saaoViewModel.tasksState.collectAsStateWithLifecycle()
  val summary by saaoViewModel.summary.collectAsStateWithLifecycle()
  val isSaving by saaoViewModel.isSaving.collectAsStateWithLifecycle()

  val snackbarHostState = remember { SnackbarHostState() }
  LaunchedEffect(saaoViewModel) {
    saaoViewModel.messages.collect { message ->
      snackbarHostState.showSnackbar(message)
    }
  }

  var activeTab by remember { mutableStateOf(SaaoTab.HOME) }
  var visitsSubTab by remember { mutableIntStateOf(0) }
  var toolsSubTab by remember { mutableIntStateOf(0) }

  var showProfileDialog by remember { mutableStateOf(false) }
  var showFarmerSheet by remember { mutableStateOf(false) }
  var editingFarmer by remember { mutableStateOf<Farmer?>(null) }

  var showVisitSheet by remember { mutableStateOf(false) }
  var editingVisit by remember { mutableStateOf<FieldVisit?>(null) }
  var visitPrefillFarmer by remember { mutableStateOf<Farmer?>(null) }

  var showTaskSheet by remember { mutableStateOf(false) }

  BackHandler(enabled = activeTab != SaaoTab.HOME) {
    activeTab = SaaoTab.HOME
  }

  val farmersList = (farmersState as? UiState.Success)?.data.orEmpty()

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useRail = maxWidth >= 600.dp

    Row(modifier = Modifier.fillMaxSize()) {
      if (useRail) {
        NavigationRail(
          containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
          modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing),
        ) {
          Spacer(modifier = Modifier.weight(0.1f))
          SaaoTab.entries.forEach { tab ->
            val selected = activeTab == tab
            NavigationRailItem(
              selected = selected,
              onClick = { activeTab = tab },
              icon = {
                Icon(
                  imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                  contentDescription = stringResource(tab.labelRes),
                )
              },
              label = { Text(stringResource(tab.labelRes)) },
              modifier = Modifier.testTag(tab.testTag),
            )
          }
          Spacer(modifier = Modifier.weight(1f))
        }
      }

      Scaffold(
        modifier = Modifier.weight(1f),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
          CenterAlignedTopAppBar(
            colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
              containerColor = MaterialTheme.colorScheme.background,
            ),
            title = {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                  shape = RoundedCornerShape(10.dp),
                  color = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(30.dp),
                ) {
                  Box(contentAlignment = Alignment.Center) {
                    Icon(
                      imageVector = Icons.Rounded.Agriculture,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.onPrimary,
                      modifier = Modifier.size(18.dp),
                    )
                  }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = when (activeTab) {
                    SaaoTab.HOME -> stringResource(R.string.app_name)
                    SaaoTab.FARMERS -> stringResource(R.string.nav_farmers)
                    SaaoTab.VISITS -> stringResource(R.string.nav_visits)
                    SaaoTab.TOOLS -> stringResource(R.string.nav_tools)
                  },
                  style = MaterialTheme.typography.titleLarge,
                )
              }
            },
            actions = {
              IconButton(
                onClick = { showProfileDialog = true },
                modifier = Modifier.testTag("profile_button"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.AccountCircle,
                  contentDescription = "Officer profile and report",
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(28.dp),
                )
              }
            },
          )
        },
        bottomBar = {
          if (!useRail) {
            NavigationBar(
              containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
              tonalElevation = 2.dp,
            ) {
              SaaoTab.entries.forEach { tab ->
                val selected = activeTab == tab
                NavigationBarItem(
                  selected = selected,
                  onClick = { activeTab = tab },
                  icon = {
                    Icon(
                      imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                      contentDescription = stringResource(tab.labelRes),
                    )
                  },
                  label = { Text(stringResource(tab.labelRes)) },
                  modifier = Modifier.testTag(tab.testTag),
                )
              }
            }
          }
        },
        floatingActionButton = {
          when (activeTab) {
            SaaoTab.FARMERS -> {
              ExtendedFloatingActionButton(
                onClick = {
                  editingFarmer = null
                  showFarmerSheet = true
                },
                icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                text = { Text("Add Farmer") },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("fab_add_farmer"),
              )
            }
            SaaoTab.VISITS -> {
              ExtendedFloatingActionButton(
                onClick = {
                  if (visitsSubTab == 0) {
                    editingVisit = null
                    visitPrefillFarmer = null
                    showVisitSheet = true
                  } else {
                    showTaskSheet = true
                  }
                },
                icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                text = { Text(if (visitsSubTab == 0) "Log Visit" else "Add Task") },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("fab_add_visit_or_task"),
              )
            }
            else -> Unit
          }
        },
      ) { innerPadding ->
        Box(
          modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding),
        ) {
          when (activeTab) {
            SaaoTab.HOME -> DashboardScreen(
              officerName = officerName,
              summary = summary,
              visitsState = visitsState,
              tasksState = tasksState,
              onAddFarmer = {
                editingFarmer = null
                showFarmerSheet = true
              },
              onLogVisit = {
                editingVisit = null
                visitPrefillFarmer = null
                showVisitSheet = true
              },
              onOpenCalculator = {
                toolsSubTab = 0
                activeTab = SaaoTab.TOOLS
              },
              onAddTask = { showTaskSheet = true },
              onOpenFarmersTab = { activeTab = SaaoTab.FARMERS },
              onOpenVisitsTab = {
                visitsSubTab = 0
                activeTab = SaaoTab.VISITS
              },
              onOpenTasksTab = {
                visitsSubTab = 1
                activeTab = SaaoTab.VISITS
              },
              onToggleTask = { saaoViewModel.toggleTask(it) },
            )
            SaaoTab.FARMERS -> FarmersScreen(
              farmersState = farmersState,
              onAddFarmer = {
                editingFarmer = null
                showFarmerSheet = true
              },
              onEditFarmer = { farmer ->
                editingFarmer = farmer
                showFarmerSheet = true
              },
              onDeleteFarmer = { saaoViewModel.deleteFarmer(it.id) },
              onLogVisitForFarmer = { farmer ->
                editingVisit = null
                visitPrefillFarmer = farmer
                showVisitSheet = true
              },
            )
            SaaoTab.VISITS -> VisitsScreen(
              selectedSubTab = visitsSubTab,
              onSelectSubTab = { visitsSubTab = it },
              visitsState = visitsState,
              tasksState = tasksState,
              onLogVisit = {
                editingVisit = null
                visitPrefillFarmer = null
                showVisitSheet = true
              },
              onEditVisit = { visit ->
                editingVisit = visit
                visitPrefillFarmer = null
                showVisitSheet = true
              },
              onUpdateVisitStatus = { visit, status ->
                saaoViewModel.updateVisitStatus(visit.id, status)
              },
              onDeleteVisit = { saaoViewModel.deleteVisit(it.id) },
              onAddTask = { showTaskSheet = true },
              onToggleTask = { saaoViewModel.toggleTask(it) },
              onDeleteTask = { saaoViewModel.deleteTask(it.id) },
            )
            SaaoTab.TOOLS -> ToolsScreen(
              selectedToolTab = toolsSubTab,
              onSelectToolTab = { toolsSubTab = it },
            )
          }
        }
      }
    }
  }

  if (showFarmerSheet) {
    FarmerEditorSheet(
      initial = editingFarmer,
      isSaving = isSaving,
      onSave = { farmer ->
        saaoViewModel.saveFarmer(farmer) {
          showFarmerSheet = false
          editingFarmer = null
        }
      },
      onDismiss = {
        showFarmerSheet = false
        editingFarmer = null
      },
    )
  }

  if (showVisitSheet) {
    VisitEditorSheet(
      initial = editingVisit,
      prefillFarmer = visitPrefillFarmer,
      farmers = farmersList,
      isSaving = isSaving,
      onSave = { visit ->
        saaoViewModel.saveVisit(visit) {
          showVisitSheet = false
          editingVisit = null
          visitPrefillFarmer = null
        }
      },
      onDismiss = {
        showVisitSheet = false
        editingVisit = null
        visitPrefillFarmer = null
      },
    )
  }

  if (showTaskSheet) {
    TaskEditorSheet(
      isSaving = isSaving,
      onSave = { title, category, dueDateLabel, priority ->
        saaoViewModel.addTask(title, category, dueDateLabel, priority) {
          showTaskSheet = false
        }
      },
      onDismiss = { showTaskSheet = false },
    )
  }

  if (showProfileDialog) {
    OfficerProfileDialog(
      officerName = officerName,
      officerEmail = officerEmail,
      summary = summary,
      onShareReport = {
        val report = saaoViewModel.buildBlockReportText(officerName, officerEmail)
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
          action = Intent.ACTION_SEND
          putExtra(Intent.EXTRA_TEXT, report)
          putExtra(Intent.EXTRA_SUBJECT, "Smart SAAO Block Summary")
          type = "text/plain"
        }
        context.startActivity(Intent.createChooser(sendIntent, "Share Block Summary"))
        showProfileDialog = false
      },
      onSignOut = {
        showProfileDialog = false
        signOut(credentialManager, scope)
      },
      onDismiss = { showProfileDialog = false },
    )
  }
}
