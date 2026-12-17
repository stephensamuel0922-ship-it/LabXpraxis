package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.local.LabProgressStore
import com.example.data.local.LabZoneUser
import com.example.data.local.LabZoneUserStore
import com.example.data.remote.CloudLabRepository
import com.example.engine.PhysicsSimulationMode
import com.example.ui.auth.LabZoneSignUpWall
import com.example.ui.auth.authStateFlow
import com.example.ui.auth.onGoogleSignInClicked
import com.example.ui.auth.signOut
import com.example.ui.screens.ActiveReactionsScreen
import com.example.ui.screens.AssessmentsScreen
import com.example.ui.screens.CertificatesScreen
import com.example.ui.screens.ChemistryWorkbenchScreen
import com.example.ui.screens.EnhancedPracticalScreen
import com.example.ui.screens.FreeLabScreen
import com.example.ui.screens.IChcQualificationScreen
import com.example.ui.screens.InstitutionScreen
import com.example.ui.screens.LabWorkspaceScreen
import com.example.ui.screens.LablockHubScreen
import com.example.ui.screens.LablockHubTab
import com.example.ui.screens.LabsCatalogScreen
import com.example.ui.screens.LandingScreen
import com.example.ui.screens.PeriodicTableScreen
import com.example.ui.screens.PhysicsSimulatorScreen
import com.example.ui.screens.ReactionKineticsScreen
import com.example.ui.screens.ResearchAndMatchScreen
import com.example.ui.components.OfflineStatusPill
import com.example.ui.components.ScienceLabThemeQuickToggle
import com.example.ui.theme.BorderLight
import com.example.ui.theme.InkSlate500
import com.example.ui.theme.InkSlate800
import com.example.ui.theme.Navy900
import com.example.ui.theme.ScientiaLabTheme
import com.example.ui.theme.Teal500
import com.example.ui.viewmodel.CloudAccountViewModel
import com.example.ui.viewmodel.CloudUiState
import com.example.ui.viewmodel.DeepResearchViewModel
import com.example.ui.viewmodel.WorkbenchMode
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch

enum class ScientiaScreen {
  LANDING,
  LABS,
  FREE_LAB,
  KINETICS,
  PERIODIC_TABLE,
  TUTOR,
  ASSESSMENTS,
  INSTITUTION,
  CERTIFICATES,
  WORKSPACE,
  ACTIVE_REACTIONS,
  ENHANCED_PRACTICAL,
  ICHC_CHALLENGE,
  LABLOCK_HUB,
  RESEARCH_MATCH,
  CHEMISTRY_WORKBENCH,
  PHYSICS_SIMULATOR
}

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    com.example.util.configureAppCheck(this, intent)
    // Initialize Room Database and seed foundational curriculum off the main thread
    lifecycleScope.launch(Dispatchers.IO) {
      com.example.data.local.AppDatabase.getDatabase(applicationContext)
    }
    enableEdgeToEdge()
    setContent {
      ScientiaLabTheme {
        ScientiaLabRoot()
      }
    }
  }
}

@Composable
fun ScientiaLabRoot() {
  val context = LocalContext.current
  val appContext = context.applicationContext
  val firebaseAvailable = remember(appContext) { FirebaseApp.getApps(appContext).isNotEmpty() }
  val authFlow = remember(firebaseAvailable) {
    if (firebaseAvailable) {
      runCatching { Firebase.auth.authStateFlow() }.getOrElse { flowOf(null) }
    } else {
      flowOf(null)
    }
  }
  val initialAuthUser = remember(firebaseAvailable) {
    if (firebaseAvailable) runCatching { Firebase.auth.currentUser }.getOrNull() else null
  }
  val authUser by authFlow.collectAsStateWithLifecycle(initialValue = initialAuthUser)
  var labZoneUser by remember { mutableStateOf(LabZoneUserStore.loadUser(appContext)) }
  var pendingWelcomeBanner by remember { mutableStateOf<String?>(null) }

  // HARD WALL: If labzone_user does NOT exist, block Dashboard completely.
  val activeProfile = labZoneUser
  if (activeProfile == null) {
    LabZoneSignUpWall(
      onSignUpSuccess = { savedUser ->
        pendingWelcomeBanner = "Welcome to LabZone, ${savedUser.fullName}!"
        labZoneUser = savedUser
      }
    )
  } else {
    key("${activeProfile.fullName}_${activeProfile.classLevel}_${authUser?.uid ?: "online"}") {
      ScientiaLabApp(
        labZoneUser = activeProfile,
        user = authUser,
        initialWelcomeMessage = pendingWelcomeBanner,
        onConsumeWelcomeMessage = { pendingWelcomeBanner = null },
        onLogout = {
          LabZoneUserStore.clearUser(appContext)
          pendingWelcomeBanner = null
          labZoneUser = null
        }
      )
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScientiaLabApp(
  labZoneUser: LabZoneUser,
  user: FirebaseUser?,
  initialWelcomeMessage: String? = null,
  onConsumeWelcomeMessage: () -> Unit = {},
  onLogout: () -> Unit = {}
) {
  val context = LocalContext.current
  val appContext = context.applicationContext
  val scope = rememberCoroutineScope()
  val credentialManager = remember(context) { CredentialManager.create(context) }
  val snackbarHostState = remember { SnackbarHostState() }
  var visibleWelcomeMessage by remember(initialWelcomeMessage) { mutableStateOf(initialWelcomeMessage) }

  LaunchedEffect(initialWelcomeMessage) {
    if (!initialWelcomeMessage.isNullOrBlank()) {
      snackbarHostState.showSnackbar(initialWelcomeMessage)
      onConsumeWelcomeMessage()
    }
  }

  val repository: CloudLabRepository? = remember(appContext, user?.uid) {
    if (user != null && FirebaseApp.getApps(appContext).isNotEmpty()) {
      runCatching {
        CloudLabRepository(
          FirebaseFirestore.getInstance(appContext.getString(R.string.firestore_database_id))
        )
      }.getOrNull()
    } else {
      null
    }
  }
  val cloudAccountViewModel: CloudAccountViewModel? = if (user != null && repository != null) {
    viewModel(
      key = "cloud_${user.uid}",
      factory = viewModelFactory {
        initializer {
          CloudAccountViewModel(repository = repository, currentUserId = user.uid)
        }
      }
    )
  } else {
    null
  }
  val deepResearchViewModel: DeepResearchViewModel = viewModel(
    key = "research_${user?.uid ?: labZoneUser.fullName}",
    factory = viewModelFactory {
      initializer {
        DeepResearchViewModel(repository = repository)
      }
    }
  )

  val completedIds by remember(appContext) {
    LabProgressStore.observeCompletedIds(appContext)
  }.collectAsStateWithLifecycle(initialValue = emptySet())
  val profileState = cloudAccountViewModel?.profileState?.collectAsStateWithLifecycle()?.value
  val cloudProgressState = cloudAccountViewModel?.labProgressState?.collectAsStateWithLifecycle()?.value
  val researchBriefsState = cloudAccountViewModel?.researchBriefsState?.collectAsStateWithLifecycle()?.value

  if (user != null && cloudAccountViewModel != null) {
    LaunchedEffect(user.uid, completedIds.size) {
      cloudAccountViewModel.ensureUserProfile(
        displayName = labZoneUser.fullName.ifBlank { user.displayName ?: "LabZone Student" },
        email = user.email ?: "",
        photoUrl = user.photoUrl?.toString(),
        safetySavvyBadge = false,
        totalCompletedCount = completedIds.size
      )
    }

    LaunchedEffect(cloudProgressState) {
      val records = (cloudProgressState as? CloudUiState.Success)?.data ?: return@LaunchedEffect
      records
        .filter { it.completed && !completedIds.contains(it.experimentId) }
        .forEach { record ->
          LabProgressStore.markCompleted(appContext, record.experimentId, record.score.toInt())
        }
    }
  }

  var currentScreen by remember { mutableStateOf(ScientiaScreen.LANDING) }
  var selectedExperimentId by remember { mutableStateOf<String?>(null) }
  var initialCatalogDeptId by remember { mutableStateOf<String?>(null) }
  var tutorInitialQuery by remember { mutableStateOf<String?>(null) }
  var selectedEnhancedPracticalId by remember { mutableStateOf<String?>(null) }
  var selectedIchcProblemId by remember { mutableStateOf<String?>(null) }
  var selectedLablockTab by remember { mutableStateOf(LablockHubTab.CLINICAL_SIMS) }
  var selectedResearchTab by remember { mutableIntStateOf(0) }
  var selectedWorkbenchMode by remember { mutableStateOf(WorkbenchMode.MOLECULAR_BONDING) }
  var selectedPhysicsMode by remember { mutableStateOf(PhysicsSimulationMode.PENDULUM) }
  var showAccountDialog by remember { mutableStateOf(false) }
  var optionalSignInBusy by remember { mutableStateOf(false) }
  var optionalSignInError by remember { mutableStateOf<String?>(null) }

  // Handle system back button for sub-screens
  if (currentScreen != ScientiaScreen.LANDING) {
    BackHandler {
      currentScreen = when (currentScreen) {
        ScientiaScreen.WORKSPACE -> ScientiaScreen.LABS
        ScientiaScreen.CERTIFICATES -> ScientiaScreen.LANDING
        ScientiaScreen.ACTIVE_REACTIONS -> ScientiaScreen.LANDING
        ScientiaScreen.ENHANCED_PRACTICAL -> ScientiaScreen.LANDING
        ScientiaScreen.ICHC_CHALLENGE -> ScientiaScreen.LANDING
        ScientiaScreen.LABLOCK_HUB -> ScientiaScreen.LANDING
        ScientiaScreen.RESEARCH_MATCH -> ScientiaScreen.LANDING
        ScientiaScreen.CHEMISTRY_WORKBENCH -> ScientiaScreen.LANDING
        ScientiaScreen.PHYSICS_SIMULATOR -> ScientiaScreen.LANDING
        else -> ScientiaScreen.LANDING
      }
    }
  }

  Scaffold(
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    topBar = {
      if (
        currentScreen != ScientiaScreen.WORKSPACE &&
        currentScreen != ScientiaScreen.FREE_LAB &&
        currentScreen != ScientiaScreen.ENHANCED_PRACTICAL &&
        currentScreen != ScientiaScreen.ICHC_CHALLENGE &&
        currentScreen != ScientiaScreen.LABLOCK_HUB &&
        currentScreen != ScientiaScreen.RESEARCH_MATCH &&
        currentScreen != ScientiaScreen.CHEMISTRY_WORKBENCH &&
        currentScreen != ScientiaScreen.PHYSICS_SIMULATOR
      ) {
        TopAppBar(
          title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                  .size(30.dp)
                  .clip(CircleShape)
                  .background(Color(0xFF10B981))
              ) {
                Icon(
                  imageVector = Icons.Default.Science,
                  contentDescription = null,
                  tint = Navy900,
                  modifier = Modifier.size(18.dp)
                )
              }
              Spacer(modifier = Modifier.width(8.dp))
              Column {
                Text(
                  text = "LABZONE",
                  style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    lineHeight = 18.sp,
                    letterSpacing = 0.2.sp,
                    color = Color.White
                  ),
                  maxLines = 1
                )
                Text(
                  text = "Learn online",
                  style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = FontWeight.Normal,
                    color = Color(0xFF34D399),
                    fontSize = 10.sp,
                    lineHeight = 13.sp
                  ),
                  maxLines = 1
                )
              }
            }
          },
          actions = {
            // Profile Icon + Name + Class
            Surface(
              color = Color(0xFF1E293B),
              border = BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.55f)),
              shape = RoundedCornerShape(20.dp),
              modifier = Modifier
                .clickable { showAccountDialog = true }
                .padding(end = 6.dp)
                .testTag("topbar_profile_pill")
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
              ) {
                Icon(
                  imageVector = Icons.Default.AccountCircle,
                  contentDescription = "Profile: ${labZoneUser.fullName}, ${labZoneUser.classLevel}",
                  tint = Color(0xFF10B981),
                  modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Column(modifier = Modifier.widthIn(max = 108.dp)) {
                  Text(
                    text = labZoneUser.fullName,
                    color = Color.White,
                    fontSize = 11.sp,
                    lineHeight = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                  )
                  Text(
                    text = labZoneUser.classLevel,
                    color = Color(0xFF34D399),
                    fontSize = 9.sp,
                    lineHeight = 11.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                  )
                }
              }
            }

            // Logout button -> clears labzone_user and restores Hard Wall
            OutlinedButton(
              onClick = {
                if (user != null) {
                  signOut(credentialManager, scope)
                }
                onLogout()
              },
              border = BorderStroke(1.dp, Color(0xFFEF4444).copy(alpha = 0.7f)),
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .height(34.dp)
                .padding(end = 6.dp)
                .testTag("topbar_logout_button")
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.Logout,
                contentDescription = "Logout",
                tint = Color(0xFFFCA5A5),
                modifier = Modifier.size(14.dp)
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = "Logout",
                color = Color(0xFFFCA5A5),
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
              )
            }
          },
          colors = TopAppBarDefaults.topAppBarColors(containerColor = Navy900)
        )
      }
    },
    bottomBar = {
      if (currentScreen != ScientiaScreen.WORKSPACE) {
        NavigationBar(
          containerColor = Color.White,
          modifier = Modifier
            .navigationBarsPadding()
            .border(androidx.compose.foundation.BorderStroke(1.dp, BorderLight))
            .testTag("main_navigation_bar")
        ) {
          NavigationBarItem(
            selected = currentScreen == ScientiaScreen.LANDING,
            onClick = { currentScreen = ScientiaScreen.LANDING },
            icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
            label = { Text("Home", fontSize = 10.sp) },
            colors = NavigationBarItemDefaults.colors(
              selectedIconColor = Navy900,
              indicatorColor = Teal500.copy(alpha = 0.3f),
              unselectedIconColor = Color(0xFF64748B)
            )
          )

          NavigationBarItem(
            selected = currentScreen == ScientiaScreen.LABS,
            onClick = {
              initialCatalogDeptId = null
              currentScreen = ScientiaScreen.LABS
            },
            icon = { Icon(Icons.Default.Science, contentDescription = "49 Labs") },
            label = { Text("Labs", fontSize = 10.sp) },
            colors = NavigationBarItemDefaults.colors(
              selectedIconColor = Navy900,
              indicatorColor = Teal500.copy(alpha = 0.3f),
              unselectedIconColor = Color(0xFF64748B)
            )
          )

          NavigationBarItem(
            selected = currentScreen == ScientiaScreen.FREE_LAB,
            onClick = { currentScreen = ScientiaScreen.FREE_LAB },
            icon = { Icon(Icons.Default.PlayArrow, contentDescription = "Free Lab") },
            label = { Text("Sandbox", fontSize = 10.sp) },
            colors = NavigationBarItemDefaults.colors(
              selectedIconColor = Navy900,
              indicatorColor = Teal500.copy(alpha = 0.3f),
              unselectedIconColor = Color(0xFF64748B)
            )
          )

          NavigationBarItem(
            selected = currentScreen == ScientiaScreen.TUTOR,
            onClick = {
              tutorInitialQuery = null
              currentScreen = ScientiaScreen.TUTOR
            },
            icon = { Icon(Icons.Default.AutoAwesome, contentDescription = "AI Tutor") },
            label = { Text("AI Tutor", fontSize = 10.sp) },
            colors = NavigationBarItemDefaults.colors(
              selectedIconColor = Navy900,
              indicatorColor = Teal500.copy(alpha = 0.3f),
              unselectedIconColor = Color(0xFF64748B)
            )
          )

          NavigationBarItem(
            selected = currentScreen == ScientiaScreen.ASSESSMENTS,
            onClick = { currentScreen = ScientiaScreen.ASSESSMENTS },
            icon = { Icon(Icons.Default.Quiz, contentDescription = "Quizzes") },
            label = { Text("Quiz", fontSize = 10.sp) },
            colors = NavigationBarItemDefaults.colors(
              selectedIconColor = Navy900,
              indicatorColor = Teal500.copy(alpha = 0.3f),
              unselectedIconColor = Color(0xFF64748B)
            )
          )

          NavigationBarItem(
            selected = currentScreen == ScientiaScreen.INSTITUTION,
            onClick = { currentScreen = ScientiaScreen.INSTITUTION },
            icon = { Icon(Icons.Default.School, contentDescription = "Faculty") },
            label = { Text("Faculty", fontSize = 10.sp) },
            colors = NavigationBarItemDefaults.colors(
              selectedIconColor = Navy900,
              indicatorColor = Teal500.copy(alpha = 0.3f),
              unselectedIconColor = Color(0xFF64748B)
            )
          )
        }
      }
    }
  ) { innerPadding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
    ) {
      if (!visibleWelcomeMessage.isNullOrBlank()) {
        Surface(
          color = Color(0xFF064E3B),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("welcome_labzone_banner")
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
          ) {
            Icon(
              imageVector = Icons.Default.CheckCircle,
              contentDescription = null,
              tint = Color(0xFF34D399),
              modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = visibleWelcomeMessage ?: "",
              color = Color.White,
              fontWeight = FontWeight.SemiBold,
              fontSize = 13.sp,
              modifier = Modifier.weight(1f)
            )
            TextButton(onClick = { visibleWelcomeMessage = null }) {
              Text("OK", color = Color(0xFF34D399), fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
          }
        }
      }

      Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
      when (currentScreen) {
        ScientiaScreen.LANDING -> LandingScreen(
          onNavigateToLabs = { deptId ->
            initialCatalogDeptId = deptId
            currentScreen = ScientiaScreen.LABS
          },
          onNavigateToFreeLab = { currentScreen = ScientiaScreen.FREE_LAB },
          onNavigateToKinetics = { currentScreen = ScientiaScreen.KINETICS },
          onNavigateToTutor = { currentScreen = ScientiaScreen.TUTOR },
          onNavigateToAssessments = { currentScreen = ScientiaScreen.ASSESSMENTS },
          onNavigateToInstitution = { currentScreen = ScientiaScreen.INSTITUTION },
          onNavigateToPeriodicTable = { currentScreen = ScientiaScreen.PERIODIC_TABLE },
          onNavigateToActiveReactions = { currentScreen = ScientiaScreen.ACTIVE_REACTIONS },
          onOpenEnhancedPractical = { practicalId ->
            selectedEnhancedPracticalId = practicalId
            currentScreen = ScientiaScreen.ENHANCED_PRACTICAL
          },
          onOpenIchcChallenge = { problemId ->
            selectedIchcProblemId = problemId
            currentScreen = ScientiaScreen.ICHC_CHALLENGE
          },
          onOpenLablock = { tab ->
            selectedLablockTab = tab
            currentScreen = ScientiaScreen.LABLOCK_HUB
          },
          onOpenResearchMatch = { tabIdx ->
            selectedResearchTab = tabIdx
            currentScreen = ScientiaScreen.RESEARCH_MATCH
          },
          onOpenChemistryWorkbench = { tabIdx ->
            selectedWorkbenchMode = if (tabIdx == 1) WorkbenchMode.TITRATION_LAB else WorkbenchMode.MOLECULAR_BONDING
            currentScreen = ScientiaScreen.CHEMISTRY_WORKBENCH
          },
          onOpenPhysicsSimulator = { tabIdx ->
            selectedPhysicsMode = if (tabIdx == 1) PhysicsSimulationMode.SPRING_MASS else PhysicsSimulationMode.PENDULUM
            currentScreen = ScientiaScreen.PHYSICS_SIMULATOR
          }
        )

        ScientiaScreen.PERIODIC_TABLE -> {
          PeriodicTableScreen(
            onNavigateBack = { currentScreen = ScientiaScreen.LANDING },
            onNavigateToFreeLabWithElement = { _ ->
              currentScreen = ScientiaScreen.FREE_LAB
            }
          )
        }

        ScientiaScreen.KINETICS -> {
          ReactionKineticsScreen(
            onNavigateBack = { currentScreen = ScientiaScreen.LANDING }
          )
        }

        ScientiaScreen.LABS -> LabsCatalogScreen(
          initialDepartmentId = initialCatalogDeptId,
          onLaunchExperiment = { expId ->
            selectedExperimentId = expId
            currentScreen = ScientiaScreen.WORKSPACE
          }
        )

        ScientiaScreen.WORKSPACE -> {
          LabWorkspaceScreen(
            experimentId = selectedExperimentId ?: "chem-01-strong-acid-base",
            onNavigateBack = { currentScreen = ScientiaScreen.LABS },
            onOpenTutorWithQuery = { query ->
              tutorInitialQuery = query
              currentScreen = ScientiaScreen.TUTOR
            },
            onCloudProgressSync = { expId, title, deptId, completed, score, safetyCompleted ->
              if (user != null && cloudAccountViewModel != null) {
                cloudAccountViewModel.syncLabRecord(
                  experimentId = expId,
                  title = title,
                  departmentId = deptId,
                  completed = completed,
                  score = score,
                  safetyChecklistCompleted = safetyCompleted
                )
                cloudAccountViewModel.ensureUserProfile(
                  displayName = user.displayName ?: "Scientia Researcher",
                  email = user.email ?: "",
                  photoUrl = user.photoUrl?.toString(),
                  safetySavvyBadge = safetyCompleted,
                  totalCompletedCount = completedIds.size + if (completed && !completedIds.contains(expId)) 1 else 0
                )
              }
            }
          )
        }

        ScientiaScreen.FREE_LAB -> {
          FreeLabScreen(
            onNavigateBack = { currentScreen = ScientiaScreen.LANDING },
            onOpenTutorWithQuery = { query ->
              tutorInitialQuery = query
              currentScreen = ScientiaScreen.TUTOR
            }
          )
        }

        ScientiaScreen.TUTOR -> {
          com.example.ui.screens.tutor.TutorChat(
            initialQuery = tutorInitialQuery,
            onNavigateBack = { currentScreen = ScientiaScreen.LANDING }
          )
        }

        ScientiaScreen.ASSESSMENTS -> {
          AssessmentsScreen(
            onNavigateToCertificates = { currentScreen = ScientiaScreen.CERTIFICATES }
          )
        }

        ScientiaScreen.INSTITUTION -> {
          InstitutionScreen()
        }

        ScientiaScreen.CERTIFICATES -> {
          CertificatesScreen()
        }

        ScientiaScreen.ACTIVE_REACTIONS -> {
          ActiveReactionsScreen(
            onNavigateBack = { currentScreen = ScientiaScreen.LANDING },
            onLaunchWorkspaceExperiment = { expId ->
              selectedExperimentId = expId
              currentScreen = ScientiaScreen.WORKSPACE
            }
          )
        }

        ScientiaScreen.ENHANCED_PRACTICAL -> {
          EnhancedPracticalScreen(
            practicalId = selectedEnhancedPracticalId ?: "practical-gram-stain-3d",
            onNavigateBack = { currentScreen = ScientiaScreen.LANDING },
            onLaunchLinkedExperiment = { expId ->
              selectedExperimentId = expId
              currentScreen = ScientiaScreen.WORKSPACE
            }
          )
        }

        ScientiaScreen.ICHC_CHALLENGE -> {
          IChcQualificationScreen(
            initialProblemId = selectedIchcProblemId,
            onNavigateBack = { currentScreen = ScientiaScreen.LANDING },
            onLaunchExperiment = { expId ->
              selectedExperimentId = expId
              currentScreen = ScientiaScreen.WORKSPACE
            }
          )
        }

        ScientiaScreen.LABLOCK_HUB -> {
          LablockHubScreen(
            initialTab = selectedLablockTab,
            onNavigateBack = { currentScreen = ScientiaScreen.LANDING },
            onLaunchExperiment = { expId ->
              selectedExperimentId = expId
              currentScreen = ScientiaScreen.WORKSPACE
            }
          )
        }

        ScientiaScreen.RESEARCH_MATCH -> {
          ResearchAndMatchScreen(
            deepResearchViewModel = deepResearchViewModel,
            cloudAccountViewModel = cloudAccountViewModel,
            initialTabIndex = selectedResearchTab,
            onNavigateBack = { currentScreen = ScientiaScreen.LANDING },
            onLaunchExperiment = { expId ->
              selectedExperimentId = expId
              currentScreen = ScientiaScreen.WORKSPACE
            },
            onOpenPractical = { practicalId ->
              selectedEnhancedPracticalId = practicalId
              currentScreen = ScientiaScreen.ENHANCED_PRACTICAL
            },
            onOpenLablockSims = {
              selectedLablockTab = LablockHubTab.CLINICAL_SIMS
              currentScreen = ScientiaScreen.LABLOCK_HUB
            },
            onOpenFreeLab = {
              currentScreen = ScientiaScreen.FREE_LAB
            }
          )
        }

        ScientiaScreen.CHEMISTRY_WORKBENCH -> {
          ChemistryWorkbenchScreen(
            initialMode = selectedWorkbenchMode,
            onNavigateBack = { currentScreen = ScientiaScreen.LANDING }
          )
        }

        ScientiaScreen.PHYSICS_SIMULATOR -> {
          PhysicsSimulatorScreen(
            initialMode = selectedPhysicsMode,
            onNavigateBack = { currentScreen = ScientiaScreen.LANDING }
          )
        }
      }
      }
    }
  }

  if (showAccountDialog) {
    val profile = (profileState as? CloudUiState.Success)?.data
    val syncedLabsCount = (cloudProgressState as? CloudUiState.Success)?.data?.count { it.completed }
      ?: completedIds.size
    val savedBriefsCount = (researchBriefsState as? CloudUiState.Success)?.data?.size ?: 0
    AlertDialog(
      onDismissRequest = {
        showAccountDialog = false
        optionalSignInError = null
      },
      icon = {
        Icon(
          imageVector = if (user != null) Icons.Default.CloudDone else Icons.Default.AccountCircle,
          contentDescription = null,
          tint = Color(0xFF10B981)
        )
      },
      title = {
        Text(
          text = "${labZoneUser.fullName} (${labZoneUser.classLevel})",
          fontWeight = FontWeight.SemiBold,
          color = InkSlate800
        )
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          if (labZoneUser.schoolName.isNotBlank()) {
            Text(
              text = "School: ${labZoneUser.schoolName}",
              fontSize = 13.sp,
              color = InkSlate500
            )
          }
          if (labZoneUser.phoneNumber.isNotBlank()) {
            Text(
              text = "Phone: ${labZoneUser.phoneNumber}",
              fontSize = 13.sp,
              color = InkSlate500
            )
          }
          Text(
            text = "Completed Labs: ${completedIds.size}",
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = InkSlate800
          )
          if (user != null) {
            Text(
              text = "Cloud Sync: ${profile?.email ?: user.email ?: "Connected"} ($syncedLabsCount labs, $savedBriefsCount briefs)",
              fontSize = 12.sp,
              color = Color(0xFF059669)
            )
          }
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(top = 4.dp)
          ) {
            OfflineStatusPill()
            ScienceLabThemeQuickToggle()
          }
          Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
          ) {
            OutlinedButton(
              onClick = {
                showAccountDialog = false
                currentScreen = ScientiaScreen.CERTIFICATES
              },
              modifier = Modifier.weight(1f)
            ) {
              Text("Certificates", fontSize = 11.sp)
            }
            OutlinedButton(
              onClick = {
                showAccountDialog = false
                currentScreen = ScientiaScreen.ACTIVE_REACTIONS
              },
              modifier = Modifier.weight(1f)
            ) {
              Text("Reactions", fontSize = 11.sp)
            }
          }
          if (user == null) {
            OutlinedButton(
              enabled = !optionalSignInBusy,
              onClick = {
                optionalSignInError = null
                optionalSignInBusy = true
                onGoogleSignInClicked(
                  context = context,
                  credentialManager = credentialManager,
                  onAuthSuccess = {
                    optionalSignInBusy = false
                  },
                  onAuthError = { msg ->
                    optionalSignInBusy = false
                    optionalSignInError = msg
                  },
                  scope = scope,
                  onAuthCancelled = {
                    optionalSignInBusy = false
                  }
                )
              },
              modifier = Modifier.fillMaxWidth().testTag("optional_google_sign_in_button")
            ) {
              Text(
                text = if (optionalSignInBusy) "Connecting Google Sync..." else "Connect Optional Cloud Sync",
                fontSize = 12.sp
              )
            }
            if (optionalSignInError != null) {
              Text(
                text = optionalSignInError ?: "",
                fontSize = 12.sp,
                color = Color(0xFFB91C1C)
              )
            }
          }
        }
      },
      confirmButton = {
        Button(
          onClick = {
            showAccountDialog = false
            selectedResearchTab = 0
            currentScreen = ScientiaScreen.RESEARCH_MATCH
          },
          colors = ButtonDefaults.buttonColors(containerColor = Navy900, contentColor = Color.White)
        ) {
          Text("Deep Research")
        }
      },
      dismissButton = {
        Row {
          OutlinedButton(
            onClick = {
              showAccountDialog = false
              if (user != null) {
                signOut(credentialManager, scope)
              }
              onLogout()
            },
            modifier = Modifier.testTag("dialog_logout_button")
          ) {
            Text("Logout", color = Color(0xFFB91C1C))
          }
          Spacer(modifier = Modifier.width(6.dp))
          TextButton(onClick = {
            showAccountDialog = false
            optionalSignInError = null
          }) {
            Text("Close")
          }
        }
      }
    )
  }
}
