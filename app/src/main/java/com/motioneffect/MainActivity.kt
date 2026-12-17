package com.motioneffect

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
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
    MaterialTheme(colorScheme = darkColorScheme(primary = Accent, background = Bg, surface = Panel)) {
        Surface(Modifier.fillMaxSize(), color = Bg) {
            Column(Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 20.dp)) {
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
                Button(onClick = { selectedTab = "New project" }, modifier = Modifier.fillMaxWidth().height(54.dp), shape = RoundedCornerShape(16.dp)) {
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
        }
    }
}
