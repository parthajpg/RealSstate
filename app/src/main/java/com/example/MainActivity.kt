package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.HomeWork
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.AgentBookingDialog
import com.example.ui.components.AgentChatDialog
import com.example.ui.components.FilterBottomSheet
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.MortgageScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.PropertyDetailScreen
import com.example.ui.screens.SavedScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.Slate900
import com.example.ui.theme.Teal600
import com.example.ui.viewmodel.AppTab
import com.example.ui.viewmodel.HavenViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: HavenViewModel by viewModels()

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MyApplicationTheme {
                val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
                val viewMode by viewModel.viewMode.collectAsStateWithLifecycle()
                val selectedProperty by viewModel.selectedProperty.collectAsStateWithLifecycle()
                val filteredProperties by viewModel.filteredProperties.collectAsStateWithLifecycle()
                val allProperties by viewModel.allProperties.collectAsStateWithLifecycle()
                val filterState by viewModel.filterState.collectAsStateWithLifecycle()
                val savedPropertyIds by viewModel.savedPropertyIds.collectAsStateWithLifecycle()
                val savedEntities by viewModel.savedEntities.collectAsStateWithLifecycle()
                val mortgageCalculation by viewModel.mortgageState.collectAsStateWithLifecycle()
                val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
                val tourBooking by viewModel.tourBooking.collectAsStateWithLifecycle()
                val isChatVisible by viewModel.isChatVisible.collectAsStateWithLifecycle()
                val isFilterModalVisible by viewModel.isFilterModalVisible.collectAsStateWithLifecycle()

                Scaffold(
                    topBar = {
                        if (selectedProperty == null) {
                            HavenTopBar()
                        }
                    },
                    bottomBar = {
                        if (selectedProperty == null) {
                            HavenBottomNavBar(
                                currentTab = currentTab,
                                onSelectTab = { viewModel.setTab(it) }
                            )
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        // Main Navigation Screen Switching
                        if (selectedProperty != null) {
                            selectedProperty?.let { prop ->
                                PropertyDetailScreen(
                                    property = prop,
                                    isFavorite = savedPropertyIds.contains(prop.id),
                                    mortgageCalculation = mortgageCalculation,
                                    onBackClick = { viewModel.selectProperty(null) },
                                    onFavoriteToggle = { viewModel.toggleFavorite(it) },
                                    onScheduleTourClick = { viewModel.openTourBooking(prop) },
                                    onOpenAgentChat = { viewModel.toggleChatModal(true) },
                                    onUpdateMortgage = { price, down, rate, term, tax, ins, hoa ->
                                        viewModel.updateMortgage(price, down, rate, term, tax, ins, hoa)
                                    }
                                )
                            }
                        } else {
                            when (currentTab) {
                                AppTab.EXPLORE -> {
                                    ExploreScreen(
                                        properties = filteredProperties,
                                        selectedProperty = selectedProperty,
                                        viewMode = viewMode,
                                        filterState = filterState,
                                        savedPropertyIds = savedPropertyIds,
                                        onSelectProperty = { viewModel.selectProperty(it) },
                                        onFavoriteToggle = { viewModel.toggleFavorite(it) },
                                        onSearchQueryChange = { viewModel.updateSearchQuery(it) },
                                        onFilterChange = { viewModel.updateFilterState(it) },
                                        onToggleViewMode = {
                                            viewModel.setViewMode(
                                                if (viewMode == com.example.ui.viewmodel.ViewMode.MAP)
                                                    com.example.ui.viewmodel.ViewMode.LIST
                                                else
                                                    com.example.ui.viewmodel.ViewMode.MAP
                                            )
                                        },
                                        onOpenFilterModal = { viewModel.toggleFilterModal(true) }
                                    )
                                }

                                AppTab.MORTGAGE -> {
                                    MortgageScreen(
                                        mortgageCalculation = mortgageCalculation,
                                        onUpdateMortgage = { price, down, rate, term, tax, ins, hoa ->
                                            viewModel.updateMortgage(price, down, rate, term, tax, ins, hoa)
                                        }
                                    )
                                }

                                AppTab.SAVED -> {
                                    SavedScreen(
                                        savedEntities = savedEntities,
                                        allSampleProperties = allProperties,
                                        onSelectProperty = { viewModel.selectProperty(it) },
                                        onRemoveFavorite = { viewModel.toggleFavorite(it) },
                                        onUpdateNotes = { id, notes -> viewModel.updateNotesForSavedProperty(id, notes) },
                                        onExploreClick = { viewModel.setTab(AppTab.EXPLORE) }
                                    )
                                }

                                AppTab.PROFILE -> {
                                    ProfileScreen()
                                }
                            }
                        }

                        // Filter Bottom Sheet Modal
                        if (isFilterModalVisible) {
                            FilterBottomSheet(
                                filterState = filterState,
                                onFilterChange = { viewModel.updateFilterState(it) },
                                onReset = { viewModel.resetFilters() },
                                onDismiss = { viewModel.toggleFilterModal(false) }
                            )
                        }

                        // Agent Booking Dialog
                        tourBooking?.let { tour ->
                            AgentBookingDialog(
                                agentName = tour.agentName,
                                isConfirmed = tour.isConfirmed,
                                onConfirmBooking = { date, type, notes ->
                                    viewModel.confirmTourBooking(date, type, notes)
                                },
                                onDismiss = { viewModel.closeTourBooking() }
                            )
                        }

                        // Agent Chat Modal Dialog
                        if (isChatVisible) {
                            AgentChatDialog(
                                agentName = selectedProperty?.listingAgent?.name ?: "Sarah Jenkins",
                                messages = chatMessages,
                                onSendMessage = { viewModel.sendChatMessage(it) },
                                onDismiss = { viewModel.toggleChatModal(false) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HavenTopBar() {
    TopAppBar(
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Teal600),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.HomeWork,
                        contentDescription = "Haven Logo",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "HAVEN",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = Slate900,
                        letterSpacing = 2.sp
                    )
                    Text(
                        text = "Real Estate & Homes",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Teal600
                    )
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        modifier = Modifier.testTag("haven_top_app_bar")
    )
}

@Composable
private fun HavenBottomNavBar(
    currentTab: AppTab,
    onSelectTab: (AppTab) -> Unit
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .windowInsetsPadding(WindowInsets.navigationBars)
            .testTag("bottom_navigation_bar")
    ) {
        NavigationBarItem(
            selected = currentTab == AppTab.EXPLORE,
            onClick = { onSelectTab(AppTab.EXPLORE) },
            icon = { Icon(imageVector = Icons.Default.Explore, contentDescription = "Explore") },
            label = { Text("Explore") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Teal600,
                selectedTextColor = Teal600,
                indicatorColor = Teal600.copy(alpha = 0.15f)
            ),
            modifier = Modifier.testTag("tab_explore")
        )

        NavigationBarItem(
            selected = currentTab == AppTab.MORTGAGE,
            onClick = { onSelectTab(AppTab.MORTGAGE) },
            icon = { Icon(imageVector = Icons.Default.Calculate, contentDescription = "Mortgage") },
            label = { Text("Mortgage") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Teal600,
                selectedTextColor = Teal600,
                indicatorColor = Teal600.copy(alpha = 0.15f)
            ),
            modifier = Modifier.testTag("tab_mortgage")
        )

        NavigationBarItem(
            selected = currentTab == AppTab.SAVED,
            onClick = { onSelectTab(AppTab.SAVED) },
            icon = { Icon(imageVector = Icons.Default.Favorite, contentDescription = "Saved") },
            label = { Text("Saved") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Teal600,
                selectedTextColor = Teal600,
                indicatorColor = Teal600.copy(alpha = 0.15f)
            ),
            modifier = Modifier.testTag("tab_saved")
        )

        NavigationBarItem(
            selected = currentTab == AppTab.PROFILE,
            onClick = { onSelectTab(AppTab.PROFILE) },
            icon = { Icon(imageVector = Icons.Default.Person, contentDescription = "Profile") },
            label = { Text("Profile") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Teal600,
                selectedTextColor = Teal600,
                indicatorColor = Teal600.copy(alpha = 0.15f)
            ),
            modifier = Modifier.testTag("tab_profile")
        )
    }
}
