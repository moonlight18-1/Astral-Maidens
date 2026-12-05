package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Castle
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.authStateFlow
import com.example.auth.signOutUser
import com.example.data.GameFirestoreRepository
import com.example.ui.components.CurrencyTopBar
import com.example.ui.components.StarlightBackdrop
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BattleArenaScreen
import com.example.ui.screens.GachaSummonScreen
import com.example.ui.screens.HeroineBarracksScreen
import com.example.ui.screens.SanctuaryHubScreen
import com.example.ui.screens.SeasonalEventScreen
import com.example.ui.theme.AstralMaidensTheme
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CrimsonDanger
import com.example.ui.theme.DarkGoldContainer
import com.example.ui.theme.IvoryMist
import com.example.ui.theme.LavenderAsh
import com.example.ui.theme.RoyalAbyss
import com.example.viewmodel.GameUiState
import com.example.viewmodel.PlayerViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

private enum class MainTab(
    val labelRes: Int,
    val icon: ImageVector
) {
    SANCTUARY(R.string.nav_sanctuary, Icons.Filled.Castle),
    BARRACKS(R.string.nav_barracks, Icons.Filled.Groups),
    SUMMON(R.string.nav_summon, Icons.Filled.AutoAwesome),
    EVENT(R.string.nav_event, Icons.Filled.NightsStay)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AstralMaidensTheme {
                AppNavigation()
            }
        }
    }
}

@Composable
fun AppNavigation(auth: FirebaseAuth = Firebase.auth) {
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    val user = currentUser

    if (user == null) {
        AuthScreen(onAuthSuccess = {})
    } else {
        val uid = user.uid
        val displayName = user.displayName
        key(uid) {
            AstralMaidensShell(
                currentUserId = uid,
                initialDisplayName = displayName
            )
        }
    }
}

@Composable
private fun AstralMaidensShell(
    currentUserId: String,
    initialDisplayName: String?
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: PlayerViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                PlayerViewModel(
                    repository = GameFirestoreRepository(db),
                    currentUserId = currentUserId,
                    initialDisplayName = initialDisplayName
                )
            }
        }
    )

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()
    val lastGachaOutcome by viewModel.lastGachaOutcome.collectAsStateWithLifecycle()
    val activeBattle by viewModel.activeBattle.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(toastMessage) {
        val msg = toastMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToast()
        }
    }

    var currentTab by remember { mutableStateOf(MainTab.SANCTUARY) }
    var inspectedHeroineId by remember { mutableStateOf<String?>(null) }

    val onSignOut: () -> Unit = {
        signOutUser(credentialManager = credentialManager, scope = scope)
    }

    val battle = activeBattle
    if (battle != null) {
        BattleArenaScreen(
            battleState = battle,
            onSelectTarget = viewModel::selectBattleTarget,
            onUseSkill = viewModel::usePlayerSkill,
            onToggleAuto = viewModel::toggleAutoBattle,
            onToggleSpeed = viewModel::toggleSpeed,
            onExitBattle = viewModel::exitBattle
        )
        return
    }

    StarlightBackdrop {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 700.dp

            Scaffold(
                containerColor = androidx.compose.ui.graphics.Color.Transparent,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    if (!useRail && uiState is GameUiState.Ready) {
                        NavigationBar(containerColor = RoyalAbyss) {
                            MainTab.entries.forEach { tab ->
                                val selected = currentTab == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = {
                                        currentTab = tab
                                        if (tab != MainTab.BARRACKS) inspectedHeroineId = null
                                    },
                                    icon = { Icon(tab.icon, contentDescription = stringResource(tab.labelRes)) },
                                    label = { Text(stringResource(tab.labelRes)) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = ChampagneGold,
                                        selectedTextColor = ChampagneGold,
                                        indicatorColor = DarkGoldContainer,
                                        unselectedIconColor = LavenderAsh,
                                        unselectedTextColor = LavenderAsh
                                    )
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail && uiState is GameUiState.Ready) {
                        NavigationRail(
                            containerColor = RoyalAbyss,
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            MainTab.entries.forEach { tab ->
                                val selected = currentTab == tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = {
                                        currentTab = tab
                                        if (tab != MainTab.BARRACKS) inspectedHeroineId = null
                                    },
                                    icon = { Icon(tab.icon, contentDescription = stringResource(tab.labelRes)) },
                                    label = { Text(stringResource(tab.labelRes)) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = ChampagneGold,
                                        selectedTextColor = ChampagneGold,
                                        indicatorColor = DarkGoldContainer,
                                        unselectedIconColor = LavenderAsh,
                                        unselectedTextColor = LavenderAsh
                                    )
                                )
                            }
                        }
                    }

                    when (val state = uiState) {
                        GameUiState.Loading -> {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    CircularProgressIndicator(color = ChampagneGold)
                                    Text(
                                        text = "Đang đồng bộ Thánh Điện Ánh Trăng...",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = LavenderAsh
                                    )
                                }
                            }
                        }

                        is GameUiState.Error -> {
                            Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text("Không thể kết nối dữ liệu", style = MaterialTheme.typography.titleLarge, color = CrimsonDanger)
                                    Text(state.message, style = MaterialTheme.typography.bodyMedium, color = IvoryMist)
                                    Button(onClick = onSignOut) {
                                        Text("Đăng xuất & thử lại")
                                    }
                                }
                            }
                        }

                        is GameUiState.Ready -> {
                            Column(modifier = Modifier.fillMaxSize()) {
                                CurrencyTopBar(
                                    profile = state.profile,
                                    onSignOut = onSignOut
                                )
                                Box(modifier = Modifier.weight(1f)) {
                                    when (currentTab) {
                                        MainTab.SANCTUARY -> SanctuaryHubScreen(
                                            profile = state.profile,
                                            cards = state.cards,
                                            onStartStage = viewModel::startBattle,
                                            onOpenBarracks = { currentTab = MainTab.BARRACKS },
                                            onOpenSummon = { currentTab = MainTab.SUMMON },
                                            onOpenSeasonalEvent = { currentTab = MainTab.EVENT },
                                            onInspectHeroine = { id ->
                                                inspectedHeroineId = id
                                                currentTab = MainTab.BARRACKS
                                            }
                                        )
                                        MainTab.BARRACKS -> HeroineBarracksScreen(
                                            profile = state.profile,
                                            cards = state.cards,
                                            selectedHeroineId = inspectedHeroineId,
                                            isBusy = isBusy,
                                            onSelectHeroine = { inspectedHeroineId = it },
                                            onToggleSquad = viewModel::toggleSquadMember,
                                            onToggleFavorite = viewModel::toggleFavorite,
                                            onUpgrade = viewModel::upgradeHeroine,
                                            onGoToSummon = { currentTab = MainTab.SUMMON }
                                        )
                                        MainTab.SUMMON -> GachaSummonScreen(
                                            profile = state.profile,
                                            isBusy = isBusy,
                                            lastOutcome = lastGachaOutcome,
                                            onSummon = viewModel::summon,
                                            onDismissOutcome = viewModel::dismissGachaOutcome
                                        )
                                        MainTab.EVENT -> SeasonalEventScreen(
                                            profile = state.profile,
                                            cards = state.cards,
                                            isBusy = isBusy,
                                            onStartEventStage = viewModel::startBattle,
                                            onClaimMilestone = viewModel::claimMilestone,
                                            onPurchaseShopItem = viewModel::buyEventShopItem,
                                            onGoToLimitedSummon = { currentTab = MainTab.SUMMON }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
