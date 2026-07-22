package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.FilterState
import com.example.data.model.PropertyType
import com.example.data.model.SortOption
import com.example.ui.theme.Slate900
import com.example.ui.theme.Teal600
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FilterBottomSheet(
    filterState: FilterState,
    onFilterChange: (FilterState) -> Unit,
    onReset: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var localFilters by remember { mutableStateOf(filterState) }

    val currencyFormatter = remember {
        NumberFormat.getCurrencyInstance(Locale.US).apply {
            maximumFractionDigits = 0
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.testTag("filter_bottom_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Filter Properties",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Slate900
                )
                IconButton(onClick = onDismiss) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Close")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Sort By
            Text(
                text = "Sort By",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = Slate900
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(vertical = 8.dp)
            ) {
                SortOption.values().forEach { sort ->
                    FilterChip(
                        selected = localFilters.sortBy == sort,
                        onClick = { localFilters = localFilters.copy(sortBy = sort) },
                        label = { Text(sort.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Teal600,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Price Range Slider
            Text(
                text = "Price Range",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = Slate900
            )
            Text(
                text = "${currencyFormatter.format(localFilters.minPrice)} - ${if (localFilters.maxPrice >= 10_000_000) "Any Price" else currencyFormatter.format(localFilters.maxPrice)}",
                fontSize = 14.sp,
                color = Teal600,
                fontWeight = FontWeight.SemiBold
            )
            RangeSlider(
                value = (localFilters.minPrice.toFloat() / 100_000f)..(localFilters.maxPrice.toFloat() / 100_000f),
                onValueChange = { range ->
                    localFilters = localFilters.copy(
                        minPrice = (range.start * 100_000).toDouble(),
                        maxPrice = (range.endInclusive * 100_000).toDouble()
                    )
                },
                valueRange = 0f..50f, // 0 to $5,000,000
                colors = SliderDefaults.colors(thumbColor = Teal600, activeTrackColor = Teal600)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Property Type
            Text(
                text = "Property Type",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = Slate900
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(vertical = 8.dp)
            ) {
                PropertyType.values().forEach { type ->
                    FilterChip(
                        selected = localFilters.selectedPropertyType == type,
                        onClick = { localFilters = localFilters.copy(selectedPropertyType = type) },
                        label = { Text(type.displayName) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Teal600,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Bedrooms & Bathrooms
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Min Bedrooms",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Slate900
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        listOf(0, 1, 2, 3, 4).forEach { bed ->
                            FilterChip(
                                selected = localFilters.minBeds == bed,
                                onClick = { localFilters = localFilters.copy(minBeds = bed) },
                                label = { Text(if (bed == 0) "Any" else "$bed+") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Teal600,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Amenities
            Text(
                text = "Amenities & Features",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = Slate900
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(vertical = 8.dp)
            ) {
                FilterChip(
                    selected = localFilters.hasPool,
                    onClick = { localFilters = localFilters.copy(hasPool = !localFilters.hasPool) },
                    label = { Text("Swimming Pool") }
                )
                FilterChip(
                    selected = localFilters.hasWaterfront,
                    onClick = { localFilters = localFilters.copy(hasWaterfront = !localFilters.hasWaterfront) },
                    label = { Text("Waterfront / View") }
                )
                FilterChip(
                    selected = localFilters.hasAirConditioning,
                    onClick = { localFilters = localFilters.copy(hasAirConditioning = !localFilters.hasAirConditioning) },
                    label = { Text("Smart HVAC") }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Footer Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        onReset()
                        onDismiss()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Reset All")
                }

                Button(
                    onClick = {
                        onFilterChange(localFilters)
                        onDismiss()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("apply_filters_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Slate900)
                ) {
                    Text("Apply Filters", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
