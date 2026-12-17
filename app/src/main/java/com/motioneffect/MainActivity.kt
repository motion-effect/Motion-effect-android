package com.motioneffect

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Bg = Color(0xFF090B10)
private val Panel = Color(0xFF151922)
private val Accent = Color(0xFF8B7CFF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MotionEffectApp() }
    }
}

@Composable
fun MotionEffectApp() {
    var selectedTab by remember { mutableStateOf("Projects") }
    var showCreate by remember { mutableStateOf(false) }
    var projectName by remember { mutableStateOf("My first project") }
    var createdProject by remember { mutableStateOf<String?>(null) }
    MaterialTheme(colorScheme = darkColorScheme(primary = Accent, background = Bg, surface = Panel)) {
        Surface(Modifier.fillMaxSize(), color = Bg) {
            if (createdProject == null) Column(Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 20.dp)) {
                Row(Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 24.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("MOTION EFFECT", color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Black, letterSpacing = 1.5.sp)
                        Text("Creative motion studio", color = Color.Gray, fontSize = 12.sp)
                    }
                    Surface(color = Panel, shape = RoundedCornerShape(14.dp)) { Text("ME", Modifier.padding(13.dp), color = Accent, fontWeight = FontWeight.Bold) }
                }
                Text("Workspace", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                Text("Your next idea starts here.", color = Color.Gray, modifier = Modifier.padding(top = 5.dp, bottom = 22.dp))
                Surface(Modifier.fillMaxWidth().height(170.dp), color = Panel, shape = RoundedCornerShape(22.dp)) {
                    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.PlayArrow, null, tint = Accent, modifier = Modifier.size(42.dp))
                        Text("Create your first project", color = Color.White, fontWeight = FontWeight.SemiBold)
                        Text("Motion graphics · Video · Animation", color = Color.Gray, fontSize = 11.sp)
                    }
                }
                Spacer(Modifier.height(20.dp))
                Button(onClick = { showCreate = true }, modifier = Modifier.fillMaxWidth().height(54.dp), shape = RoundedCornerShape(16.dp)) {
                    Icon(Icons.Default.Add, null); Spacer(Modifier.width(8.dp)); Text("New project")
                }
                Spacer(Modifier.height(28.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Recent projects", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text("See all", color = Accent, fontSize = 13.sp)
                }
                Spacer(Modifier.height(12.dp))
                Surface(Modifier.fillMaxWidth(), color = Panel, shape = RoundedCornerShape(16.dp)) {
                    Column(Modifier.padding(16.dp)) {
                        Text("No projects yet", color = Color.White, fontWeight = FontWeight.SemiBold)
                        Text("Create a project to start editing.", color = Color.Gray, fontSize = 12.sp)
                    }
                }
                Spacer(Modifier.weight(1f))
                NavigationBar(containerColor = Bg) {
                    listOf("Projects", "Templates", "Profile").forEach { item ->
                        NavigationBarItem(selected = selectedTab == item, onClick = { selectedTab = item }, icon = { Text(when(item) { "Projects" -> "▦"; "Templates" -> "◇"; else -> "○" }) }, label = { Text(item) })
                    }
                }
            }
            else EditorWorkspace(projectName = createdProject!!, onBack = { createdProject = null })
            if (showCreate) AlertDialog(onDismissRequest = { showCreate = false }, title = { Text("New project") }, text = { OutlinedTextField(value = projectName, onValueChange = { projectName = it }, label = { Text("Project name") }) }, confirmButton = { TextButton(onClick = { if (projectName.isNotBlank()) { createdProject = projectName.trim(); showCreate = false } }) { Text("Create") } }, dismissButton = { TextButton(onClick = { showCreate = false }) { Text("Cancel") } }, containerColor = Panel)
        }
    }
}

@Composable
private fun EditorWorkspace(projectName: String, onBack: () -> Unit) {
    var layers by remember { mutableStateOf(listOf<String>()) }
    Column(Modifier.fillMaxSize().statusBarsPadding().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back", tint = Color.White) }; Text(projectName, color = Color.White, fontWeight = FontWeight.Bold) }
        Spacer(Modifier.weight(1f))
        Box(Modifier.fillMaxWidth().weight(3f).background(Panel, RoundedCornerShape(18.dp)), contentAlignment = Alignment.Center) { Column(horizontalAlignment = Alignment.CenterHorizontally) { Icon(Icons.Default.PlayArrow, null, tint = Accent, modifier = Modifier.size(40.dp)); Text("Preview", color = Color.White); Text("Canvas  •  1080 × 1920", color = Color.Gray, fontSize = 11.sp) } }
        Spacer(Modifier.height(16.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("TIMELINE", color = Color.White, fontWeight = FontWeight.Bold); Text("${layers.size} layers", color = Color.Gray, fontSize = 12.sp) }
        Spacer(Modifier.height(8.dp))
        if (layers.isEmpty()) Text("Belum ada layer. Tambahkan elemen untuk mulai.", color = Color.Gray, fontSize = 12.sp, modifier = Modifier.padding(vertical = 20.dp))
        layers.forEach { layer -> Surface(Modifier.fillMaxWidth().padding(vertical = 3.dp), color = Panel, shape = RoundedCornerShape(9.dp)) { Text(layer, color = Color.White, modifier = Modifier.padding(12.dp)) } }
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) { listOf("Video", "Image", "Text", "Audio", "Shape").forEach { item -> FilledTonalButton(onClick = { layers = layers + item + " ${layers.size + 1}" }) { Icon(Icons.Default.Add, null); Text(item) } } }
    }
}
