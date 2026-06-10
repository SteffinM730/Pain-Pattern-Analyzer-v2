package com.steff.painpatternanalyzer.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import coil.compose.rememberAsyncImagePainter
import com.steff.painpatternanalyzer.ui.components.bodyAreas
import com.steff.painpatternanalyzer.viewmodel.AddEntryViewModel
import java.io.File

val painTypes = listOf("Dull", "Sharp", "Burning", "Throbbing", "Aching", "Stabbing", "Other")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEntryScreen(viewModel: AddEntryViewModel) {
    val state by viewModel.state.collectAsState()
    val scrollState = rememberScrollState()
    val context = LocalContext.current
    var tempCameraUri by remember { mutableStateOf<Uri?>(null) }

    fun createImageUri(): Uri {
        val imageFile = File(context.cacheDir, "photo_${System.currentTimeMillis()}.jpg")
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.provider",
            imageFile
        )
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            viewModel.updatePhotoUri(tempCameraUri?.toString())
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val uri = createImageUri()
            tempCameraUri = uri
            cameraLauncher.launch(uri)
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        viewModel.updatePhotoUri(uri?.toString())
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Log Pain Entry") }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {

            // Pain Level
            Text("Pain Level: ${state.painLevel}/10", style = MaterialTheme.typography.titleSmall)
            Slider(
                value = state.painLevel.toFloat(),
                onValueChange = { viewModel.updatePainLevel(it.toInt()) },
                valueRange = 1f..10f,
                steps = 8
            )

            // Stress Level
            Text("Stress Level: ${state.stressLevel}/10", style = MaterialTheme.typography.titleSmall)
            Slider(
                value = state.stressLevel.toFloat(),
                onValueChange = { viewModel.updateStressLevel(it.toInt()) },
                valueRange = 1f..10f,
                steps = 8
            )

            // Sleep Hours
            Text("Sleep Hours: ${"%.1f".format(state.sleepHours)}h", style = MaterialTheme.typography.titleSmall)
            Slider(
                value = state.sleepHours,
                onValueChange = { viewModel.updateSleepHours(it) },
                valueRange = 0f..12f,
                steps = 23
            )

            // Body Area Dropdown
            DropdownField(
                label = "Body Area",
                options = bodyAreas.drop(1), // drop "All"
                selected = state.bodyArea,
                onSelected = { viewModel.updateBodyArea(it) }
            )

            // Pain Type Dropdown
            DropdownField(
                label = "Pain Type",
                options = painTypes,
                selected = state.painType,
                onSelected = { viewModel.updatePainType(it) }
            )

            // Notes
            OutlinedTextField(
                value = state.notes,
                onValueChange = { viewModel.updateNotes(it) },
                label = { Text("Notes (optional)") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )

            Text(text = "Attach Photo (Optional)", style = MaterialTheme.typography.labelLarge)

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = {
                    if (ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.CAMERA
                        ) == PackageManager.PERMISSION_GRANTED
                    ) {
                        val uri = createImageUri()
                        tempCameraUri = uri
                        cameraLauncher.launch(uri)
                    } else {
                        cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                    }
                }) {
                    Text("Take Photo")
                }

                OutlinedButton(onClick = {
                    galleryLauncher.launch("image/*")
                }) {
                    Text("Choose from Gallery")
                }
            }

            state.photoUri?.let { photoUri ->
                Image(
                    painter = rememberAsyncImagePainter(photoUri),
                    contentDescription = "Selected photo",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop
                )

                TextButton(onClick = { viewModel.updatePhotoUri(null) }) {
                    Text("Remove Photo")
                }
            }

            // Save Button
            Button(
                onClick = { viewModel.saveEntry() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save Entry")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DropdownField(
    label: String,
    options: List<String>,
    selected: String,
    onSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            value = selected,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth()
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}
