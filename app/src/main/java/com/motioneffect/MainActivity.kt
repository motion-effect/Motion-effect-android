package com.motioneffect

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.motioneffect.core.model.*
import com.motioneffect.data.project.ProjectInterchange

private val Bg = Color(0xFF090B10)
private val Panel = Color(0xFF151922)
private val Panel2 = Color(0xFF202838)
private val Accent = Color(0xFF9B8CFF)

private data class ImportedMedia(val uri: Uri, val name: String, val kind: String)


private fun buildEditorProject(name: String, media: List<ImportedMedia>): EditorProject {
    val groups = media.groupBy { item ->
        when (item.kind) {
            "Video" -> TrackType.VIDEO
            "Image" -> TrackType.IMAGE
            "Audio" -> TrackType.AUDIO
            else -> TrackType.OVERLAY
        }
    }
    val tracks = groups.map { (type, items) ->
        Track(
            name = type.name.lowercase().replaceFirstChar { it.uppercase() },
            type = type,
            clips = items.mapIndexed { index, item ->
                Clip(
                    sourceUri = item.uri.toString(),
                    displayName = item.name,
                    startMs = index * 3000L,
                    durationMs = 3000L
                )
            }
        )
    }
    return EditorProject(name = name, tracks = tracks, durationMs = (media.size * 3000L))
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MotionEffectApp() }
    }
}

@Composable
fun MotionEffectApp() {
    val context = androidx.compose.ui.platform.LocalContext.current
    var selectedTab by remember { mutableStateOf("Projects") }
    var showCreate by remember { mutableStateOf(false) }
    var projectName by remember { mutableStateOf("My first project") }
    var createdProject by remember { mutableStateOf<String?>(null) }
    var pendingKind by remember { mutableStateOf("Media") }
    var importedMedia by remember { mutableStateOf(listOf<ImportedMedia>()) }
    var exportPayload by remember { mutableStateOf<String?>(null) }
    var availableUpdate by remember { mutableStateOf<MotionEffectUpdate?>(null) }
    val installedVersion = remember {
        context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "0.1.0"
    }

    LaunchedEffect(Unit) {
        availableUpdate = UpdateChecker.check(installedVersion)
    }

    val exportProjectLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null && exportPayload != null) {
            try {
                context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { it.write(exportPayload!!) }
            } catch (error: Exception) {
                android.widget.Toast.makeText(context, "Export failed: ${error.message}", android.widget.Toast.LENGTH_LONG).show()
            }
        }
        exportPayload = null
    }

    val importProjectLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            try {
                val json = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                    ?: error("Cannot read selected project file")
                val project = ProjectInterchange.decode(json)
                projectName = project.name
                createdProject = project.name
                importedMedia = project.tracks.flatMap { track ->
                    track.clips.mapNotNull { clip ->
                        clip.sourceUri?.let { source ->
                            val kind = when (track.type) {
                                TrackType.VIDEO -> "Video"
                                TrackType.IMAGE -> "Image"
                                TrackType.AUDIO -> "Audio"
                                else -> "Media"
                            }
                            ImportedMedia(Uri.parse(source), clip.displayName, kind)
                        }
                    }
                }
            } catch (error: Exception) {
                android.widget.Toast.makeText(context, "Import failed: ${error.message}", android.widget.Toast.LENGTH_LONG).show()
            }
        }
    }

    val mediaPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_: SecurityException) { }
            val displayName = context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor -> if (cursor.moveToFirst()) cursor.getString(0) else null }
                ?: uri.lastPathSegment?.substringAfterLast('/') ?: "Imported media"
            importedMedia = importedMedia + ImportedMedia(uri, displayName, pendingKind)
        }
    }

    MaterialTheme(colorScheme = darkColorScheme(primary = Accent, background = Bg, surface = Panel)) {
        Surface(Modifier.fillMaxSize(), color = Bg) {
            if (createdProject == null) {
                HomeScreen(onCreate = { showCreate = true }, selectedTab = selectedTab, onTabChange = { selectedTab = it })
            } else {
                EditorWorkspace(
                    projectName = createdProject!!,
                    media = importedMedia,
                    onBack = { createdProject = null },
                    onExport = {
                        try {
                            exportPayload = ProjectInterchange.encode(buildEditorProject(createdProject!!, importedMedia))
                            val safeName = createdProject!!.replace(Regex("[^a-zA-Z0-9-_]"), "-")
                            exportProjectLauncher.launch("$safeName.meproject")
                        } catch (error: Exception) {
                            android.widget.Toast.makeText(context, "Export failed: ${error.message}", android.widget.Toast.LENGTH_LONG).show()
                        }
                    },
                    onImportProject = { importProjectLauncher.launch(arrayOf("application/json", "application/octet-stream")) },
                    onImport = { kind ->
                        pendingKind = kind
                        val mimeTypes = when (kind) {
                            "Image" -> arrayOf("image/*")
                            "Video" -> arrayOf("video/*")
                            "Audio" -> arrayOf("audio/*")
                            else -> arrayOf("image/*", "video/*", "audio/*")
                        }
                        mediaPicker.launch(mimeTypes)
                    }
                )
            }
            availableUpdate?.let { update ->
                AlertDialog(
                    onDismissRequest = { availableUpdate = null },
                    title = { Text("Update tersedia · v${update.version}", color = Color.White) },
                    text = {
                        Column {
                            Text("Versi baru Motion Effect sudah tersedia.", color = Color.White)
                            Spacer(Modifier.height(10.dp))
                            Text(update.notes, color = Color.LightGray)
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = {
                            availableUpdate = null
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(update.downloadUrl)))
                        }) { Text("Download update", color = Accent) }
                    },
                    dismissButton = {
                        TextButton(onClick = { availableUpdate = null }) { Text("Nanti", color = Color.LightGray) }
                    },
                    containerColor = Panel
                )
            }
            if (showCreate) {
                AlertDialog(
                    onDismissRequest = { showCreate = false },
                    title = { Text("New project", color = Color.White) },
                    text = { OutlinedTextField(value = projectName, onValueChange = { projectName = it }, label = { Text("Project name") }, singleLine = true) },
                    confirmButton = {
                        TextButton(onClick = {
                            if (projectName.isNotBlank()) {
                                createdProject = projectName.trim()
                                importedMedia = emptyList()
                                showCreate = false
                            }
                        }) { Text("Create") }
                    },
                    dismissButton = { TextButton(onClick = { showCreate = false }) { Text("Cancel") } },
                    containerColor = Panel
                )
            }
        }
    }
}

@Composable
private fun HomeScreen(onCreate: () -> Unit, selectedTab: String, onTabChange: (String) -> Unit) {
    Column(Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 20.dp)) {
        Row(Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 30.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text("MOTION EFFECT", color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Black, letterSpacing = 1.5.sp)
                Text("Creative motion studio", color = Color.Gray, fontSize = 12.sp)
            }
            Surface(color = Panel, shape = RoundedCornerShape(14.dp)) { Text("ME", Modifier.padding(13.dp), color = Accent, fontWeight = FontWeight.Bold) }
        }
        Text("Workspace", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text("Turn your ideas into motion.", color = Color.Gray, modifier = Modifier.padding(top = 5.dp, bottom = 22.dp))
        Surface(Modifier.fillMaxWidth().height(180.dp), color = Panel, shape = RoundedCornerShape(24.dp)) {
            Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.PlayArrow, null, tint = Accent, modifier = Modifier.size(42.dp))
                Text("Your creative space", color = Color.White, fontWeight = FontWeight.SemiBold)
                Text("Motion graphics · Video · Animation", color = Color.Gray, fontSize = 11.sp)
            }
        }
        Spacer(Modifier.height(18.dp))
        Button(onClick = onCreate, modifier = Modifier.fillMaxWidth().height(54.dp), shape = RoundedCornerShape(16.dp)) {
            Icon(Icons.Default.Add, null); Spacer(Modifier.width(8.dp)); Text("Create project")
        }
        Spacer(Modifier.height(30.dp))
        Text("Recent projects", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Spacer(Modifier.height(12.dp))
        Surface(Modifier.fillMaxWidth(), color = Panel, shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.padding(16.dp)) {
                Text("No saved projects yet", color = Color.White, fontWeight = FontWeight.SemiBold)
                Text("Project saving will be connected in the next stage.", color = Color.Gray, fontSize = 12.sp)
            }
        }
        Spacer(Modifier.weight(1f))
        NavigationBar(containerColor = Bg) {
            listOf("Projects", "Templates", "Profile").forEach { item ->
                NavigationBarItem(selected = selectedTab == item, onClick = { onTabChange(item) }, icon = { Text(when(item) { "Projects" -> "▦"; "Templates" -> "◇"; else -> "○" }) }, label = { Text(item) })
            }
        }
    }
}

@Composable
private fun EditorWorkspace(
    projectName: String,
    media: List<ImportedMedia>,
    onBack: () -> Unit,
    onExport: () -> Unit,
    onImportProject: () -> Unit,
    onImport: (String) -> Unit
) {
    var playing by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().statusBarsPadding().padding(top = 6.dp)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back", tint = Color.White) }
            Column(Modifier.weight(1f)) {
                Text(projectName, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1)
                Text("1080 × 1920  •  30 FPS", color = Color.Gray, fontSize = 10.sp)
            }
            TextButton(onClick = onImportProject) { Text("Open", color = Color.LightGray) }
            TextButton(onClick = onExport) { Text("Export", color = Accent) }
        }
        Box(Modifier.fillMaxWidth().weight(1f).padding(horizontal = 24.dp, vertical = 12.dp), contentAlignment = Alignment.Center) {
            Surface(Modifier.fillMaxHeight().aspectRatio(9f / 16f), color = Color(0xFF111722), shape = RoundedCornerShape(12.dp)) {
                Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    Icon(Icons.Default.PlayArrow, null, tint = Accent, modifier = Modifier.size(36.dp))
                    Text(if (media.isEmpty()) "Preview" else "${media.size} media imported", color = Color.White, fontWeight = FontWeight.SemiBold)
                    Text("Canvas preview", color = Color.Gray, fontSize = 10.sp)
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Text("00:00:00", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            IconButton(onClick = { playing = !playing }) { Icon(Icons.Default.PlayArrow, if (playing) "Pause" else "Play", tint = Accent, modifier = Modifier.size(30.dp)) }
            Text("00:00:00", color = Color.Gray, fontSize = 12.sp)
        }
        HorizontalDivider(color = Panel2)
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 9.dp), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            listOf("Video", "Image", "Audio", "Media").forEach { kind ->
                FilledTonalButton(onClick = { onImport(kind) }, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)) {
                    Icon(Icons.Default.Add, null, modifier = Modifier.size(15.dp)); Spacer(Modifier.width(4.dp)); Text(kind, fontSize = 12.sp)
                }
            }
        }
        Column(Modifier.fillMaxWidth().height(205.dp).background(Color(0xFF0D1118)).verticalScroll(rememberScrollState()).padding(12.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("TIMELINE", color = Color.Gray, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Text("${media.size} clips", color = Color.Gray, fontSize = 10.sp)
            }
            Spacer(Modifier.height(10.dp))
            if (media.isEmpty()) {
                Text("Import video, image, or audio to add clips here.", color = Color.Gray, fontSize = 11.sp, modifier = Modifier.padding(vertical = 18.dp))
            } else {
                media.forEachIndexed { index, item ->
                    Row(Modifier.fillMaxWidth().padding(bottom = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(item.kind, color = Color.LightGray, fontSize = 10.sp, modifier = Modifier.width(48.dp))
                        Surface(Modifier.weight(1f), color = when (item.kind) {
                            "Video" -> Color(0xFF343B70)
                            "Image" -> Color(0xFF285B55)
                            "Audio" -> Color(0xFF6A4B31)
                            else -> Color(0xFF493A69)
                        }, shape = RoundedCornerShape(7.dp)) {
                            Text(item.name, color = Color.White, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(horizontal = 9.dp, vertical = 11.dp))
                        }
                    }
                }
            }
        }
    }
}
