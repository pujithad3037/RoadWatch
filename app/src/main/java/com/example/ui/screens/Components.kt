@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ComplaintCategory
import com.example.data.model.ComplaintEntity
import com.example.data.model.ComplaintStatus
import com.example.data.model.DamageSeverity
import com.example.ui.theme.*
import kotlin.math.sqrt

/**
 * Status chips mapping helper mapping enums to specific semantic Material 3 colors
 */
@Composable
fun StatusBadge(status: String, modifier: Modifier = Modifier) {
    val (bgColor, textColor, label) = when (status.uppercase()) {
        "PENDING" -> Triple(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f), MaterialTheme.colorScheme.primary, "Pending Verify")
        "VERIFIED" -> Triple(SuccessGreen.copy(alpha = 0.2f), SuccessGreen, "Verified Genuine")
        "ASSIGNED" -> Triple(WarningYellow.copy(alpha = 0.2f), OrangeAccent, "Assigned Team")
        "UNDER_REPAIR" -> Triple(SafetyOrange.copy(alpha = 0.2f), SafetyOrangeDark, "Under Repair")
        "COMPLETED" -> Triple(SuccessGreen.copy(alpha = 0.3f), Color.White, "Restored Complete")
        "REJECTED_FAKE" -> Triple(HazardRed.copy(alpha = 0.2f), HazardRed, "Flagged Fake")
        else -> Triple(Color.Gray.copy(alpha = 0.2f), Color.Gray, "Archived")
    }

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, textColor.copy(alpha = 0.5f)),
        modifier = modifier
    ) {
        Text(
            text = label,
            color = textColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun CategoryBadge(category: String, modifier: Modifier = Modifier) {
    val textLabel = when (category.uppercase()) {
        "POTHOLE" -> "🕳️ Pothole"
        "ROAD_CRACK" -> "⚡ Crack"
        "DRAINAGE_ISSUE" -> "💧 Drainage"
        "GARBAGE" -> "🗑️ Trash Collection"
        "STREET_LIGHT_FAILURE" -> "💡 Dark Street"
        "WATER_LOGGING" -> "🌊 Flood Basin"
        "OPEN_MANHOLE" -> "🚨 Open Drain"
        "ROAD_COLLAPSE" -> "💥 Collapse"
        else -> "⚠️ General Hazard"
    }

    Surface(
        color = SlateLight.copy(alpha = 0.6f),
        shape = RoundedCornerShape(6.dp),
        modifier = modifier
    ) {
        Text(
            text = textLabel,
            color = Color.White,
            fontSize = 11.sp,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun SeverityBadge(severity: String, modifier: Modifier = Modifier) {
    val (color, label) = when (severity.uppercase()) {
        "CRITICAL" -> Pair(HazardRed, "CRITICAL RISK")
        "HIGH" -> Pair(SafetyOrange, "HIGH")
        "MEDIUM" -> Pair(WarningYellow, "MEDIUM")
        else -> Pair(SuccessGreen, "LOW")
    }

    Surface(
        color = color.copy(alpha = 0.25f),
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, color),
        modifier = modifier
    ) {
        Text(
            text = label,
            color = color,
            fontSize = 10.sp,
            fontWeight = FontWeight.Black,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
        )
    }
}

/**
 * 1. HIGH FIDELITY INTERACTIVE VECTOR CITY PANEL MAP (Jetpack Compose Canvas)
 * Implements road grids, glowing Heatmaps indicating High-Risk Zones, Panning & Zoom gestures,
 * interactive marker click regions and quick bottom overlays.
 */
@Composable
fun InteractiveVectorMap(
    complaints: List<ComplaintEntity>,
    selected: ComplaintEntity?,
    onSelect: (ComplaintEntity?) -> Unit,
    modifier: Modifier = Modifier
) {
    var offsetX by remember { mutableStateOf(0f) }
    var offsetY by remember { mutableStateOf(0f) }
    var zoomFactor by remember { mutableStateOf(1.2f) }

    // Map Center references
    val cityCenterLat = 12.9716
    val cityCenterLng = 77.5946

    // Conversion helper coordinate to Local Canvas plane
    fun coordinateToOffset(lat: Double, lng: Double, width: Float, height: Float): Offset {
        val scaleX = 400000f * zoomFactor
        val scaleY = 400000f * zoomFactor

        val dx = (lng - cityCenterLng).toFloat() * scaleX
        val dy = -(lat - cityCenterLat).toFloat() * scaleY // Latitude is inverted Y

        val mapCenterX = width / 2 + offsetX
        val mapCenterY = height / 2 + offsetY

        return Offset(mapCenterX + dx, mapCenterY + dy)
    }

    Box(
        modifier = modifier
            .background(SlateDark)
            .clip(RoundedCornerShape(16.dp))
            .border(2.dp, SlateLight, RoundedCornerShape(16.dp))
    ) {
        // Map Grid Canvas Engine
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        offsetX += dragAmount.x
                        offsetY += dragAmount.y
                    }
                }
                .pointerInput(Unit) {
                    detectTapGestures { tapOffset ->
                        // Detect item marker clicks
                        var found: ComplaintEntity? = null
                        for (item in complaints) {
                            val itemOffset = coordinateToOffset(item.latitude, item.longitude, size.width.toFloat(), size.height.toFloat())
                            val clickRadius = 24.dp.toPx()
                            val dist = sqrt((tapOffset.x - itemOffset.x) * (tapOffset.x - itemOffset.x) + (tapOffset.y - itemOffset.y) * (tapOffset.y - itemOffset.y))
                            if (dist < clickRadius) {
                                found = item
                                break
                            }
                        }
                        onSelect(found)
                    }
                }
        ) {
            val width = size.width
            val height = size.height

            // 1. Draw Grid Lines
            val gridStep = 80f * zoomFactor
            val gridPaint = Paint().apply {
                color = SlateLight.copy(alpha = 0.25f)
                strokeWidth = 2f
            }

            // Draw radial coordinates grid
            var gridX = (offsetX % gridStep)
            while (gridX < width) {
                drawLine(
                    color = SlateLight.copy(alpha = 0.2f),
                    start = Offset(gridX, 0f),
                    end = Offset(gridX, height),
                    strokeWidth = 1f
                )
                gridX += gridStep
            }
            var gridY = (offsetY % gridStep)
            while (gridY < height) {
                drawLine(
                    color = SlateLight.copy(alpha = 0.2f),
                    start = Offset(0f, gridY),
                    end = Offset(width, gridY),
                    strokeWidth = 1f
                )
                gridY += gridStep
            }

            // 2. Draw Realistic Vector Roads Plan
            val roadBrush = SolidColor(SlateMedium)
            val roadOutlineBrush = SolidColor(SlateLight)

            // Drawing major intersecting highways
            // Horizontal Highway (Broadway Avenue)
            val hw1Lat = 12.9716
            val hw1CenterY = coordinateToOffset(hw1Lat, cityCenterLng, width, height).y
            drawRect(
                brush = roadBrush,
                topLeft = Offset(0f, hw1CenterY - 14.dp.toPx()),
                size = Size(width, 28.dp.toPx())
            )
            drawLine(
                color = WarningYellow.copy(alpha = 0.8f),
                start = Offset(0f, hw1CenterY),
                end = Offset(width, hw1CenterY),
                strokeWidth = 3f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(20f, 15f), 0f)
            )

            // Vertical Main Boulevard
            val hw2Lng = 77.5946
            val hw2CenterX = coordinateToOffset(cityCenterLat, hw2Lng, width, height).x
            drawRect(
                brush = roadBrush,
                topLeft = Offset(hw2CenterX - 14.dp.toPx(), 0f),
                size = Size(28.dp.toPx(), height)
            )
            drawLine(
                color = WarningYellow.copy(alpha = 0.8f),
                start = Offset(hw2CenterX, 0f),
                end = Offset(hw2CenterX, height),
                strokeWidth = 3f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(20f, 15f), 0f)
            )

            // Minor Diagonal bypasses
            val diagStart = coordinateToOffset(12.968, 77.590, width, height)
            val diagEnd = coordinateToOffset(12.980, 77.600, width, height)
            drawLine(
                color = SlateMedium,
                start = diagStart,
                end = diagEnd,
                strokeWidth = 16.dp.toPx()
            )
            drawLine(
                color = Color.White.copy(alpha = 0.4f),
                start = diagStart,
                end = diagEnd,
                strokeWidth = 1f
            )

            // 3. DRAW GLOWING RADIAL HEATMAPPED ACCIDENT RISKS ZONES
            complaints.forEach { complaint ->
                if (complaint.status != "COMPLETED" && complaint.status != "REJECTED_FAKE" && complaint.accidentRiskScore >= 55) {
                    val riskOffset = coordinateToOffset(complaint.latitude, complaint.longitude, width, height)
                    val radius = (complaint.accidentRiskScore.toFloat() / 100f) * 75.dp.toPx() * zoomFactor

                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                HazardRed.copy(alpha = 0.35f),
                                HazardRed.copy(alpha = 0.15f),
                                Color.Transparent
                            ),
                            center = riskOffset,
                            radius = radius
                        ),
                        center = riskOffset,
                        radius = radius
                    )
                }
            }

            // 4. DRAW COLOR-CODED COMPLAINT PINS
            complaints.forEach { complaint ->
                val pinOffset = coordinateToOffset(complaint.latitude, complaint.longitude, width, height)

                // Select marker base color
                val markerColor = when (complaint.status.uppercase()) {
                    "COMPLETED" -> SuccessGreen
                    "REJECTED_FAKE" -> Color.DarkGray
                    else -> when (complaint.severity.uppercase()) {
                        "CRITICAL" -> HazardRed
                        "HIGH" -> SafetyOrange
                        "MEDIUM" -> WarningYellow
                        else -> OrangeAccent
                    }
                }

                // Is currently selected?
                val isSelected = selected?.id == complaint.id
                val scale = if (isSelected) 1.5f else 1.0f

                // Draw pulsing border around critical risks
                if (complaint.severity == "CRITICAL" && complaint.status != "COMPLETED") {
                    drawCircle(
                        color = HazardRed.copy(alpha = 0.4f),
                        center = pinOffset,
                        radius = (14.dp.toPx() + 4.dp.toPx()),
                        style = Stroke(width = 2f)
                    )
                }

                // Marker dot shadow
                drawCircle(
                    color = Color.Black.copy(alpha = 0.5f),
                    center = Offset(pinOffset.x + 2f, pinOffset.y + 2f),
                    radius = 9.dp.toPx() * scale
                )

                // Main Marker Circle container
                drawCircle(
                    color = markerColor,
                    center = pinOffset,
                    radius = 8.dp.toPx() * scale
                )

                // Core inner center point
                drawCircle(
                    color = if (complaint.status == "COMPLETED") Color.White else SlateDark,
                    center = pinOffset,
                    radius = 3.dp.toPx() * scale
                )
            }
        }

        // Map Control Overlays (Top Left)
        Column(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(12.dp)
                .background(SlateMedium.copy(alpha = 0.85f), RoundedCornerShape(8.dp))
                .border(1.dp, SlateLight, RoundedCornerShape(8.dp))
                .padding(8.dp)
        ) {
            Text("Risk Level Overlay", color = Color.LightGray, fontSize = 11.sp)
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                Box(modifier = Modifier.size(10.dp).background(HazardRed, CircleShape))
                Text(" Critical Zone", color = Color.White, fontSize = 10.sp, modifier = Modifier.padding(end = 8.dp))
                Box(modifier = Modifier.size(10.dp).background(SafetyOrange, CircleShape))
                Text(" High", color = Color.White, fontSize = 10.sp, modifier = Modifier.padding(end = 8.dp))
                Box(modifier = Modifier.size(10.dp).background(SuccessGreen, CircleShape))
                Text(" Closed/Solved", color = Color.White, fontSize = 10.sp)
            }
        }

        // Zoom/Pan controllers (Top Right)
        Column(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(12.dp)
        ) {
            FloatingActionButton(
                onClick = { zoomFactor = (zoomFactor + 0.2f).coerceIn(0.5f, 3.5f) },
                containerColor = SlateMedium,
                contentColor = Color.White,
                modifier = Modifier.size(40.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Zoom In")
            }
            Spacer(modifier = Modifier.height(8.dp))
            FloatingActionButton(
                onClick = { zoomFactor = (zoomFactor - 0.2f).coerceIn(0.5f, 3.5f) },
                containerColor = SlateMedium,
                contentColor = Color.White,
                modifier = Modifier.size(40.dp)
            ) {
                Icon(Icons.Default.Remove, contentDescription = "Zoom Out")
            }
            Spacer(modifier = Modifier.height(8.dp))
            FloatingActionButton(
                onClick = {
                    offsetX = 0f
                    offsetY = 0f
                    zoomFactor = 1.2f
                },
                containerColor = SlateMedium,
                contentColor = Color.White,
                modifier = Modifier.size(40.dp)
            ) {
                Icon(Icons.Default.MyLocation, contentDescription = "Center Map")
            }
        }

        // Selected marker metadata Drawer overlay at bottom of the map container
        AnimatedVisibility(
            visible = selected != null,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(12.dp)
        ) {
            if (selected != null) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SlateMedium),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, SlateLight),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = selected.title,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 14.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = { onSelect(null) },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(Icons.Default.Close, "Dismiss Panel", tint = Color.LightGray)
                            }
                        }

                        Text(
                            text = "📍 ${selected.address}",
                            color = Color.LightGray,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(top = 4.dp)
                        ) {
                            CategoryBadge(selected.category)
                            Spacer(modifier = Modifier.width(6.dp))
                            SeverityBadge(selected.severity)
                            Spacer(modifier = Modifier.width(6.dp))
                            StatusBadge(selected.status)
                        }

                        Divider(color = SlateLight, modifier = Modifier.padding(vertical = 8.dp))

                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.TrendingUp, "Risk Icon", tint = WarningYellow, modifier = Modifier.size(16.dp))
                                Text(
                                    text = " Accident Risk Index: ${selected.accidentRiskScore}%",
                                    color = if (selected.accidentRiskScore > 70) HazardRed else Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Text(
                                text = "TAP CARD FOR FULL TIMELINE TRACKING",
                                color = SafetyOrange,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.End
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * 2. FULL-SCREEN DRAG-AND-DROP MAP CURSOR PICKER (Simulation Overlay)
 */
@Composable
fun MapPickerSimulation(
    onConfirm: (Double, Double, String) -> Unit,
    onCancel: () -> Unit
) {
    var lat by remember { mutableStateOf(12.9716) }
    var lng by remember { mutableStateOf(77.5946) }
    var scaleX by remember { mutableStateOf(0f) }
    var scaleY by remember { mutableStateOf(0f) }

    val streetNames = listOf(
        "Kensington High Street",
        "Broadway Avenue Curve",
        "Central Bypass Bypass-9",
        "Market Lane Block-4B",
        "Industrial Bypass Freeway-2",
        "Residential Loop Rd 5"
    )

    fun getSimulatedAddress(l1: Double, l2: Double): String {
        return streetNames[((l1 + l2) * 1000 % streetNames.size).toInt().coerceIn(0, streetNames.size - 1)] + ", Metropolis City"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateDark)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        lng += dragAmount.x * 0.00001
                        lat -= dragAmount.y * 0.00001 // Y coordinate inverted
                    }
                }
        ) {
            scaleX = size.width
            scaleY = size.height

            // Render a localized city roadmap blueprint canvas background
            drawRect(color = SlateMedium)

            // Grid Layouts
            val step = 100f
            for (x in 0..(scaleX / step).toInt()) {
                drawLine(SlateLight.copy(alpha = 0.3f), Offset(x * step, 0f), Offset(x * step, scaleY))
            }
            for (y in 0..(scaleY / step).toInt()) {
                drawLine(SlateLight.copy(alpha = 0.3f), Offset(0f, y * step), Offset(scaleX, y * step))
            }

            // Central crossing highway
            drawRect(
                color = SlateLight,
                topLeft = Offset(0f, scaleY / 2 - 30f),
                size = Size(scaleX, 60f)
            )
            // Yellow median dash
            drawLine(
                color = WarningYellow,
                start = Offset(0f, scaleY / 2),
                end = Offset(scaleX, scaleY / 2),
                strokeWidth = 3f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(30f, 20f), 0f)
            )

            // Vertical Boulevard highway
            drawRect(
                color = SlateLight,
                topLeft = Offset(scaleX / 2 - 30f, 0f),
                size = Size(60f, scaleY)
            )
            drawLine(
                color = WarningYellow,
                start = Offset(scaleX / 2, 0f),
                end = Offset(scaleX / 2, scaleY),
                strokeWidth = 3f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(30f, 20f), 0f)
            )
        }

        // Center static Reticle cursor crosshairs
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .size(40.dp)
                .border(2.dp, SafetyOrange, CircleShape)
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(6.dp)
                    .background(HazardRed, CircleShape)
            )
        }

        // Floating Instruction panel
        Card(
            colors = CardDefaults.cardColors(containerColor = SlateMedium.copy(alpha = 0.9f)),
            border = BorderStroke(1.dp, SlateLight),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    "📍 Drag Map to Pin Location",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Text(
                    "Move the crosshair precisely to where you found the road damage. GPS location will auto-detect local street address.",
                    color = Color.LightGray,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // GPS display parameters
                Row(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("DETECTED ADDRESS:", color = SafetyOrange, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text(getSimulatedAddress(lat, lng), color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text("GPS COORDINATES:", color = Color.LightGray, fontSize = 10.sp)
                        Text("${String.format("%.5f", lat)}, ${String.format("%.5f", lng)}", color = Color.White, fontSize = 12.sp)
                    }
                }
            }
        }

        // Action controls buttons (Cancel, Confirm Pin)
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(24.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Button(
                onClick = onCancel,
                colors = ButtonDefaults.buttonColors(containerColor = SlateMedium),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, SlateLight),
                modifier = Modifier.weight(1f).padding(end = 6.dp)
            ) {
                Text("Cancel", color = Color.White)
            }

            Button(
                onClick = { onConfirm(lat, lng, getSimulatedAddress(lat, lng)) },
                colors = ButtonDefaults.buttonColors(containerColor = SafetyOrange),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1.5f).padding(start = 6.dp)
            ) {
                Text("Confirm Location", color = OffBlack, fontWeight = FontWeight.Bold)
            }
        }
    }
}

/**
 * 3. CAMERA CAPTURE WORKFLOW HUD SIMULATOR
 * Fully styled mobile scanner viewport centered on targets with shutter actions, simulation triggers,
 * and high/low light indicators.
 */
@Composable
fun CameraCaptureSimulation(
    onCapture: (String) -> Unit,
    onCancel: () -> Unit
) {
    val beforeRepairImagesMocks = listOf(
        "https://images.unsplash.com/photo-1541888946425-d81bb19240f5?q=80&w=600",
        "https://images.unsplash.com/photo-1515162305285-0293e4767cc2?q=80&w=600",
        "https://images.unsplash.com/photo-1504307651254-35680f356dfd?q=80&w=600",
        "https://images.unsplash.com/photo-1584467541268-b040f83be3fd?q=80&w=600"
    )

    var mockIdx by remember { mutableStateOf(0) }
    var flashlightOn by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // Deep camera background mock rendering simulated visuals using Unsplash structures
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    drawRect(color = Color.DarkGray.copy(alpha = 0.25f))
                }
        ) {
            // Camera overlay image mock helper
            Text(
                "CAMERA SCANNER FEED [MOCK]",
                color = Color.White.copy(alpha = 0.35f),
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(bottom = 120.dp)
            )

            // Let's render a visually rich representation representing a broken pothole
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 40.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("📷 Simulating Lens Optics", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(modifier = Modifier.height(12.dp))
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .border(2.dp, if (flashlightOn) WarningYellow else Color.White, RoundedCornerShape(12.dp))
                        .background(SlateMedium),
                    colors = CardDefaults.cardColors(containerColor = SlateDark)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Text(
                            "Surface Damage Object Detected\n(Pothole Shape Verified)\nTap Shutter to Capture.",
                            color = WarningYellow,
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                }
            }
        }

        // 4 corners camera calibration guides
        Box(
            modifier = Modifier
                .padding(40.dp)
                .fillMaxSize()
                .border(2.dp, Color.White.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
        )

        // Shutter HUD controller
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(32.dp)
                .fillMaxWidth()
                .background(Color.Black.copy(alpha = 0.65f), RoundedCornerShape(24.dp))
                .padding(16.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text(
                    "SWAP SIMULATED SCENE DAMAGE TYPE:",
                    color = Color.LightGray,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )

                // Simulated sliders for testing multiple images
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 16.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    Button(
                        onClick = { mockIdx = (mockIdx + 1) % beforeRepairImagesMocks.size },
                        colors = ButtonDefaults.buttonColors(containerColor = SlateLight),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.height(32.dp)
                    ) {
                        Text("Switch Image Mock (Style ${mockIdx + 1})", fontSize = 10.sp)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Flash Toggle
                    IconButton(
                        onClick = { flashlightOn = !flashlightOn },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = if (flashlightOn) Icons.Default.FlashOn else Icons.Default.FlashOff,
                            contentDescription = "Flash Toggle",
                            tint = if (flashlightOn) WarningYellow else Color.White
                        )
                    }

                    // Shutter button (Visual white sphere ring)
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .border(4.dp, Color.White, CircleShape)
                            .padding(4.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .clickable { onCapture(beforeRepairImagesMocks[mockIdx]) }
                    )

                    // Dismiss Camera
                    IconButton(
                        onClick = onCancel,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Dismiss Camera",
                            tint = Color.White
                        )
                    }
                }
            }
        }
    }
}

/**
 * 4. OVERDUE PROGRESS SLA PROGRESSION COUNTDOWN RINGS
 */
@Composable
fun SLAEscalationTimer(
    createdAtMillis: Long,
    escalationLevel: Int,
    modifier: Modifier = Modifier
) {
    val durationLimitMillis = 15 * 24 * 3600000L // 15 days benchmark
    val elapsed = System.currentTimeMillis() - createdAtMillis
    val fraction = (elapsed.toFloat() / durationLimitMillis.toFloat()).coerceIn(0f, 1f)

    val (glowColor, label) = when (escalationLevel) {
        0 -> Pair(SuccessGreen, "SLA Level 0 (Normal - Under 3 Days)")
        1 -> Pair(WarningYellow, "SLA Level 1 (Warning Overdue 3 Days)")
        2 -> Pair(SafetyOrange, "SLA Level 2 (Escalated Overdue 7 Days)")
        else -> Pair(HazardRed, "CRITICAL OVERDUE SLA (15 Days Limits!)")
    }

    Box(
        modifier = modifier
            .background(SlateLight.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
            .border(1.dp, glowColor.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(48.dp)
            ) {
                // Background Track ring
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        color = SlateMedium,
                        style = Stroke(width = 8f)
                    )
                    drawArc(
                        color = glowColor,
                        startAngle = -90f,
                        sweepAngle = fraction * 360f,
                        useCenter = false,
                        style = Stroke(width = 8f, cap = StrokeCap.Round)
                    )
                }
                Text(
                    text = "${(fraction * 100).toInt()}%",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column {
                Text(
                    text = "Automatic SLA Overdue Monitor",
                    color = Color.LightGray,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = label,
                    color = glowColor,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black
                )
                Text(
                    text = "Elapsed Time: ${elapsed / 3600000L} hours since submission",
                    color = Color.White,
                    fontSize = 11.sp
                )
            }
        }
    }
}
