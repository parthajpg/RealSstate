package com.example.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import com.example.data.model.ListingStatus
import com.example.data.model.PropertyType
import com.example.ui.theme.Slate900
import com.example.ui.theme.Teal600

@Composable
fun FilterChipBar(
    filterState: FilterState,
    onFilterChange: (FilterState) -> Unit,
    onOpenFilterModal: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Open Filter Drawer Button
        Surface(
            onClick = onOpenFilterModal,
            shape = RoundedCornerShape(20.dp),
            color = Slate900,
            contentColor = Color.White,
            modifier = Modifier.testTag("all_filters_button")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.FilterList,
                    contentDescription = "All Filters",
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Filters",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Quick Property Type Chips
        PropertyType.values().take(4).forEach { type ->
            val isSelected = filterState.selectedPropertyType == type
            FilterChip(
                selected = isSelected,
                onClick = {
                    val newType = if (isSelected) PropertyType.ALL else type
                    onFilterChange(filterState.copy(selectedPropertyType = newType))
                },
                label = { Text(type.displayName) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Teal600,
                    selectedLabelColor = Color.White
                )
            )
        }

        // Min Beds Chip
        listOf(0, 2, 3, 4).forEach { beds ->
            if (beds > 0) {
                val isSelected = filterState.minBeds == beds
                FilterChip(
                    selected = isSelected,
                    onClick = {
                        val newBeds = if (isSelected) 0 else beds
                        onFilterChange(filterState.copy(minBeds = newBeds))
                    },
                    label = { Text("$beds+ Beds") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Teal600,
                        selectedLabelColor = Color.White
                    )
                )
            }
        }

        // Status Quick Filter
        ListingStatus.values().forEach { status ->
            val isSelected = filterState.selectedStatus == status
            FilterChip(
                selected = isSelected,
                onClick = {
                    val newStatus = if (isSelected) null else status
                    onFilterChange(filterState.copy(selectedStatus = newStatus))
                },
                label = { Text(status.displayName) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Color(status.badgeColorHex),
                    selectedLabelColor = Color.White
                )
            )
        }
    }
}
