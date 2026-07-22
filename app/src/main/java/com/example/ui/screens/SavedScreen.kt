package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.local.PropertyEntity
import com.example.data.model.Property
import com.example.ui.theme.Rose600
import com.example.ui.theme.Slate900
import com.example.ui.theme.Teal600
import java.text.NumberFormat
import java.util.Locale

@Composable
fun SavedScreen(
    savedEntities: List<PropertyEntity>,
    allSampleProperties: List<Property>,
    onSelectProperty: (Property) -> Unit,
    onRemoveFavorite: (Property) -> Unit,
    onUpdateNotes: (propertyId: String, notes: String) -> Unit,
    onExploreClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val currencyFormatter = remember {
        NumberFormat.getCurrencyInstance(Locale.US).apply {
            maximumFractionDigits = 0
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .testTag("saved_properties_screen")
    ) {
        Text(
            text = "Saved Homes",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
            color = Slate900
        )
        Text(
            text = "${savedEntities.size} properties saved in your Room database",
            style = MaterialTheme.typography.bodyMedium,
            color = Teal600,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        if (savedEntities.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(Rose600.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = null,
                            tint = Rose600,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "No Saved Homes Yet",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Slate900
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Tap the heart icon on any listing to save homes and track price changes.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = onExploreClick,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Slate900)
                    ) {
                        Text("Explore Listings")
                    }
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
                items(savedEntities, key = { it.id }) { entity ->
                    val matchingProp = allSampleProperties.find { it.id == entity.id }

                    SavedPropertyRowItem(
                        entity = entity,
                        onItemClick = {
                            matchingProp?.let { onSelectProperty(it) }
                        },
                        onRemove = {
                            matchingProp?.let { onRemoveFavorite(it) }
                        },
                        onSaveNotes = { notes ->
                            onUpdateNotes(entity.id, notes)
                        },
                        currencyFormatter = currencyFormatter
                    )
                }
            }
        }
    }
}

@Composable
private fun SavedPropertyRowItem(
    entity: PropertyEntity,
    onItemClick: () -> Unit,
    onRemove: () -> Unit,
    onSaveNotes: (String) -> Unit,
    currencyFormatter: NumberFormat
) {
    var isEditingNotes by remember { mutableStateOf(false) }
    var notesInput by remember { mutableStateOf(entity.userNotes) }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onItemClick() }
            .testTag("saved_property_card_${entity.id}")
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AsyncImage(
                    model = entity.imageUrl,
                    contentDescription = entity.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(90.dp)
                        .clip(RoundedCornerShape(12.dp))
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = currencyFormatter.format(entity.price),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp,
                        color = Slate900
                    )
                    Text(
                        text = entity.title,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = Slate900,
                        maxLines = 1
                    )
                    Text(
                        text = "${entity.bedrooms} bds • ${entity.bathrooms} ba • ${entity.squareFeet} sqft",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                    Text(
                        text = "${entity.address}, ${entity.city}",
                        fontSize = 12.sp,
                        color = Teal600
                    )
                }

                IconButton(
                    onClick = onRemove,
                    modifier = Modifier.testTag("remove_favorite_${entity.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Remove",
                        tint = Rose600
                    )
                }
            }

            // Custom Notes Section
            Spacer(modifier = Modifier.height(8.dp))
            if (isEditingNotes) {
                Column {
                    OutlinedTextField(
                        value = notesInput,
                        onValueChange = { notesInput = it },
                        label = { Text("Personal Notes") },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 2
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { isEditingNotes = false }) {
                            Text("Cancel")
                        }
                        TextButton(onClick = {
                            onSaveNotes(notesInput)
                            isEditingNotes = false
                        }) {
                            Text("Save Note", fontWeight = FontWeight.Bold, color = Teal600)
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (entity.userNotes.isBlank()) "Add private note..." else "Note: ${entity.userNotes}",
                        fontSize = 12.sp,
                        color = if (entity.userNotes.isBlank()) Color.Gray else Slate900,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { isEditingNotes = true }
                    )
                    IconButton(onClick = { isEditingNotes = true }) {
                        Icon(
                            imageVector = Icons.Default.EditNote,
                            contentDescription = "Edit Note",
                            tint = Teal600,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}
