package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.FormatListBulleted
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.FilterState
import com.example.data.model.Property
import com.example.ui.components.FilterChipBar
import com.example.ui.components.InteractiveMapView
import com.example.ui.components.PropertyCard
import com.example.ui.theme.Slate900
import com.example.ui.theme.Teal600
import com.example.ui.viewmodel.ViewMode

@Composable
fun ExploreScreen(
    properties: List<Property>,
    selectedProperty: Property?,
    viewMode: ViewMode,
    filterState: FilterState,
    savedPropertyIds: Set<String>,
    onSelectProperty: (Property?) -> Unit,
    onFavoriteToggle: (Property) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onFilterChange: (FilterState) -> Unit,
    onToggleViewMode: () -> Unit,
    onOpenFilterModal: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Search Bar & Filter Header
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)) {
                    // Search Input
                    OutlinedTextField(
                        value = filterState.query,
                        onValueChange = onSearchQueryChange,
                        placeholder = { Text("Search City, Zip, Address, or MLS...") },
                        leadingIcon = {
                            Icon(imageVector = Icons.Default.Search, contentDescription = "Search", tint = Teal600)
                        },
                        trailingIcon = {
                            if (filterState.query.isNotEmpty()) {
                                IconButton(onClick = { onSearchQueryChange("") }) {
                                    Icon(imageVector = Icons.Default.Clear, contentDescription = "Clear")
                                }
                            }
                        },
                        shape = RoundedCornerShape(24.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Teal600,
                            unfocusedBorderColor = Color.LightGray
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .testTag("explore_search_input")
                    )

                    // Horizontal Filter Bar
                    FilterChipBar(
                        filterState = filterState,
                        onFilterChange = onFilterChange,
                        onOpenFilterModal = onOpenFilterModal
                    )
                }
            }

            // Main Content Area (Map View or List View)
            when (viewMode) {
                ViewMode.MAP -> {
                    InteractiveMapView(
                        properties = properties,
                        selectedProperty = selectedProperty,
                        savedPropertyIds = savedPropertyIds,
                        onSelectProperty = { onSelectProperty(it) },
                        onFavoriteToggle = onFavoriteToggle,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                ViewMode.LIST -> {
                    if (properties.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "🏡 No Properties Found",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Slate900
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Try adjusting your price range or filter choices.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.Gray
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            item {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${properties.size} Homes Available",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = Slate900
                                    )
                                    Text(
                                        text = filterState.sortBy.label,
                                        fontSize = 12.sp,
                                        color = Teal600,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }

                            items(properties, key = { it.id }) { property ->
                                PropertyCard(
                                    property = property,
                                    isFavorite = savedPropertyIds.contains(property.id),
                                    onPropertyClick = { onSelectProperty(it) },
                                    onFavoriteToggle = onFavoriteToggle
                                )
                            }
                        }
                    }
                }
            }
        }

        // Floating Switch View FAB (Bottom Center)
        ExtendedFloatingActionButton(
            onClick = onToggleViewMode,
            containerColor = Slate900,
            contentColor = Color.White,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 24.dp)
                .testTag("toggle_view_mode_fab")
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (viewMode == ViewMode.MAP) Icons.Default.FormatListBulleted else Icons.Default.Map,
                    contentDescription = "Toggle View",
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (viewMode == ViewMode.MAP) "Show List (${properties.size})" else "Show Map",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }
    }
}
