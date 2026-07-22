package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Property
import com.example.ui.theme.Amber500
import com.example.ui.theme.Slate800
import com.example.ui.theme.Slate900
import com.example.ui.theme.Teal600
import java.text.NumberFormat
import java.util.Locale

@Composable
fun InteractiveMapView(
    properties: List<Property>,
    selectedProperty: Property?,
    savedPropertyIds: Set<String>,
    onSelectProperty: (Property) -> Unit,
    onFavoriteToggle: (Property) -> Unit,
    modifier: Modifier = Modifier
) {
    var isSatelliteMap by remember { mutableStateOf(false) }
    var zoomScale by remember { mutableFloatStateOf(1.0f) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }

    val shortCurrency = remember {
        NumberFormat.getCurrencyInstance(Locale.US).apply {
            maximumFractionDigits = 1
        }
    }

    fun formatShortPrice(price: Double): String {
        return if (price >= 1_000_000) {
            "\$${String.format(Locale.US, "%.2f", price / 1_000_000.0)}M"
        } else {
            "\$${(price / 1000).toInt()}k"
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("interactive_map_container")
    ) {
        // Map Canvas Rendering
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        zoomScale = (zoomScale * zoom).coerceIn(0.6f, 3.0f)
                        panOffset += pan
                    }
                }
        ) {
            val canvasWidth = size.width
            val canvasHeight = size.height

            // Background Map Style (Standard vs Satellite)
            if (isSatelliteMap) {
                drawRect(color = Color(0xFF1B2A38), size = size)
            } else {
                drawRect(color = Color(0xFFE2E8F0), size = size)
            }

            // Map Water Feature (Bay / Lake)
            val waterPath = Path().apply {
                moveTo(canvasWidth * 0.7f + panOffset.x, 0f)
                cubicTo(
                    canvasWidth * 0.65f + panOffset.x, canvasHeight * 0.3f + panOffset.y,
                    canvasWidth * 0.85f + panOffset.x, canvasHeight * 0.7f + panOffset.y,
                    canvasWidth * 0.75f + panOffset.x, canvasHeight
                )
                lineTo(canvasWidth, canvasHeight)
                lineTo(canvasWidth, 0f)
                close()
            }
            drawPath(
                path = waterPath,
                color = if (isSatelliteMap) Color(0xFF0F3B5F) else Color(0xFFBAE6FD)
            )

            // Map Grid / Road Arterials
            val roadColor = if (isSatelliteMap) Color(0x33FFFFFF) else Color.White
            val gridSpacing = 140f * zoomScale

            var x = (panOffset.x % gridSpacing)
            while (x < canvasWidth) {
                drawLine(
                    color = roadColor,
                    start = Offset(x, 0f),
                    end = Offset(x, canvasHeight),
                    strokeWidth = 10f * zoomScale
                )
                x += gridSpacing
            }

            var y = (panOffset.y % gridSpacing)
            while (y < canvasHeight) {
                drawLine(
                    color = roadColor,
                    start = Offset(0f, y),
                    end = Offset(canvasWidth, y),
                    strokeWidth = 10f * zoomScale
                )
                y += gridSpacing
            }

            // Neighborhood outlines
            drawCircle(
                color = if (isSatelliteMap) Color(0x3314B8A6) else Color(0x220D9488),
                radius = 180f * zoomScale,
                center = Offset(canvasWidth * 0.35f + panOffset.x, canvasHeight * 0.45f + panOffset.y),
                style = Stroke(width = 4f)
            )
        }

        // Overlay Map Pins for Properties
        properties.forEachIndexed { index, property ->
            val isSelected = selectedProperty?.id == property.id

            // Map Pin Coordinates based on latitude/longitude offset
            val pinX = remember(property.id, panOffset, zoomScale) {
                ((property.longitude + 122.45) * 4000 * zoomScale + 200 + panOffset.x).toFloat()
            }
            val pinY = remember(property.id, panOffset, zoomScale) {
                ((37.81 - property.latitude) * 4000 * zoomScale + 300 + panOffset.y).toFloat()
            }

            Surface(
                onClick = { onSelectProperty(property) },
                shape = RoundedCornerShape(20.dp),
                color = when {
                    isSelected -> Slate900
                    savedPropertyIds.contains(property.id) -> Amber500
                    else -> Teal600
                },
                shadowElevation = if (isSelected) 10.dp else 4.dp,
                modifier = Modifier
                    .padding(start = (pinX.coerceIn(40f, 850f)).dp, top = (pinY.coerceIn(100f, 1200f)).dp)
                    .border(
                        width = if (isSelected) 3.dp else 1.dp,
                        color = if (isSelected) Color.White else Color.Transparent,
                        shape = RoundedCornerShape(20.dp)
                    )
                    .testTag("map_pin_${property.id}")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = formatShortPrice(property.price),
                        color = Color.White,
                        fontSize = if (isSelected) 14.sp else 12.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }

        // Map Control Floating Buttons (Right Side)
        Column(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 80.dp, end = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FloatingActionButton(
                onClick = { isSatelliteMap = !isSatelliteMap },
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = Slate900,
                elevation = FloatingActionButtonDefaults.elevation(4.dp),
                modifier = Modifier
                    .size(44.dp)
                    .testTag("toggle_satellite_button")
            ) {
                Icon(
                    imageVector = if (isSatelliteMap) Icons.Default.Map else Icons.Default.Layers,
                    contentDescription = "Map Style",
                    modifier = Modifier.size(20.dp)
                )
            }

            FloatingActionButton(
                onClick = { zoomScale = (zoomScale * 1.2f).coerceAtMost(3.0f) },
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = Slate900,
                elevation = FloatingActionButtonDefaults.elevation(4.dp),
                modifier = Modifier
                    .size(44.dp)
                    .testTag("zoom_in_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Zoom In",
                    modifier = Modifier.size(20.dp)
                )
            }

            FloatingActionButton(
                onClick = { zoomScale = (zoomScale / 1.2f).coerceAtLeast(0.6f) },
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = Slate900,
                elevation = FloatingActionButtonDefaults.elevation(4.dp),
                modifier = Modifier
                    .size(44.dp)
                    .testTag("zoom_out_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Remove,
                    contentDescription = "Zoom Out",
                    modifier = Modifier.size(20.dp)
                )
            }

            FloatingActionButton(
                onClick = {
                    panOffset = Offset.Zero
                    zoomScale = 1.0f
                },
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = Teal600,
                elevation = FloatingActionButtonDefaults.elevation(4.dp),
                modifier = Modifier
                    .size(44.dp)
                    .testTag("recenter_button")
            ) {
                Icon(
                    imageVector = Icons.Default.MyLocation,
                    contentDescription = "Recenter",
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // Bottom Selected Property Preview Card
        AnimatedVisibility(
            visible = selectedProperty != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
        ) {
            selectedProperty?.let { prop ->
                PropertyCard(
                    property = prop,
                    isFavorite = savedPropertyIds.contains(prop.id),
                    onPropertyClick = onSelectProperty,
                    onFavoriteToggle = onFavoriteToggle,
                    modifier = Modifier.shadow(12.dp, RoundedCornerShape(16.dp))
                )
            }
        }
    }
}
