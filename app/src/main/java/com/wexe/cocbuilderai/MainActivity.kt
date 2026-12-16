package com.wexe.cocbuilderai

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage

private val Bg = Color(0xFF0A111D)
private val Panel = Color(0xFF152235)
private val Cyan = Color(0xFF5BC8FF)
private val Muted = Color(0xFF9BAEC5)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { WexeApp() }
    }
}

@Composable
private fun WexeApp(vm: MainViewModel = viewModel()) {
    val state by vm.state.collectAsState()
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        vm.setImage(uri)
    }
    MaterialTheme(colorScheme = darkColorScheme(
        background = Bg, surface = Panel, primary = Cyan,
        onBackground = Color.White, onSurface = Color.White
    )) {
        Scaffold(
            containerColor = Bg,
            bottomBar = {
                NavigationBar(containerColor = Panel) {
                    NavigationBarItem(
                        selected = state.tab == "Home",
                        onClick = { vm.setTab("Home") },
                        icon = { Icon(Icons.Default.Dashboard, null) },
                        label = { Text("Home") }
                    )
                    NavigationBarItem(
                        selected = state.tab == "Analyze",
                        onClick = { vm.setTab("Analyze") },
                        icon = { Icon(Icons.Default.CenterFocusStrong, null) },
                        label = { Text("Analyze") }
                    )
                    NavigationBarItem(
                        selected = state.tab == "Settings",
                        onClick = { vm.setTab("Settings") },
                        icon = { Icon(Icons.Default.Settings, null) },
                        label = { Text("Settings") }
                    )
                }
            }
        ) { padding ->
            when (state.tab) {
                "Analyze" -> AnalyzeScreen(
                    Modifier.padding(padding), state, vm,
                    onPick = { picker.launch("image/*") }
                )
                "Settings" -> SettingsScreen(Modifier.padding(padding), state, vm)
                else -> HomeScreen(Modifier.padding(padding), state) {
                    vm.setTab("Analyze")
                    picker.launch("image/*")
                }
            }
        }
    }
}

@Composable
private fun HomeScreen(modifier: Modifier, state: UiState, onScan: () -> Unit) {
    LazyColumn(
        modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("WEXE BUILDER", fontSize = 23.sp, fontWeight = FontWeight.Black)
                    Text("BUILDER BASE INTELLIGENCE", color = Muted, fontSize = 10.sp, letterSpacing = 2.sp)
                }
                Text("V1.0", color = Cyan, fontWeight = FontWeight.Bold)
            }
        }
        item {
            Column(
                Modifier.fillMaxWidth().background(
                    Brush.linearGradient(listOf(Color(0xFF164C70), Color(0xFF17243A), Color(0xFF33234D))),
                    RoundedCornerShape(22.dp)
                ).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("BUILDER BASE 2.0", color = Cyan, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                Text("Understand the base.\nPlan your next move.", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
                Text("AI-assisted screenshot analysis and strategy notes.", color = Color.LightGray, fontSize = 12.sp)
                Button(onClick = onScan) { Icon(Icons.Default.ImageSearch, null); Spacer(Modifier.width(8.dp)); Text("ANALYZE BASE") }
            }
        }
        item { StatusCard("Cloud AI", if (state.backendUrl.isBlank()) "Backend URL not set" else "Backend URL configured") }
        item { StatusCard("Screenshot", if (state.imageUri == null) "No image selected" else "Image selected") }
        item {
            Text(
                "This companion analyzes images only. You review recommendations and perform all in-game actions yourself.",
                color = Muted, fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun StatusCard(title: String, detail: String) {
    Row(
        Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(14.dp)).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Default.CheckCircleOutline, null, tint = Cyan)
        Spacer(Modifier.width(12.dp))
        Column {
            Text(title, fontWeight = FontWeight.SemiBold)
            Text(detail, color = Muted, fontSize = 11.sp)
        }
    }
}

@Composable
private fun AnalyzeScreen(modifier: Modifier, state: UiState, vm: MainViewModel, onPick: () -> Unit) {
    LazyColumn(
        modifier.fillMaxSize(),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { Text("BASE ANALYSIS", fontSize = 22.sp, fontWeight = FontWeight.Black) }
        item { Text("Choose a clear Builder Base screenshot. Analysis runs only after you tap the button.", color = Muted, fontSize = 12.sp) }
        item {
            Column(
                Modifier.fillMaxWidth().heightIn(min = 190.dp).background(Panel, RoundedCornerShape(18.dp)).padding(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                if (state.imageUri != null) {
                    AsyncImage(state.imageUri, contentDescription = "Selected screenshot", modifier = Modifier.fillMaxWidth().heightIn(max = 300.dp))
                } else {
                    Icon(Icons.Default.AddPhotoAlternate, null, tint = Cyan, modifier = Modifier.size(48.dp))
                    Text("No screenshot selected", fontWeight = FontWeight.SemiBold)
                }
            }
        }
        item { OutlinedButton(onClick = onPick, modifier = Modifier.fillMaxWidth()) { Text("SELECT SCREENSHOT") } }
        item {
            OutlinedTextField(
                value = state.backendUrl,
                onValueChange = vm::setBackendUrl,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Backend HTTPS URL") },
                placeholder = { Text("https://your-server.example") },
                singleLine = true
            )
        }
        item {
            OutlinedTextField(
                value = state.question,
                onValueChange = vm::setQuestion,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Optional question") },
                placeholder = { Text("Describe defensive layout and uncertain areas") }
            )
        }
        item {
            Button(
                onClick = vm::analyze,
                enabled = state.imageUri != null && state.backendUrl.startsWith("https://") && !state.loading,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (state.loading) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                else Icon(Icons.Default.Psychology, null)
                Spacer(Modifier.width(8.dp))
                Text(if (state.loading) "ANALYZING..." else "ANALYZE SCREENSHOT")
            }
        }
        if (state.error.isNotBlank()) item { Text(state.error, color = Color(0xFFFF8A80), fontSize = 12.sp) }
        if (state.analysis.isNotBlank()) item {
            Column(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(16.dp)).padding(16.dp)) {
                Text("AI ANALYSIS", color = Cyan, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text(state.analysis, fontSize = 13.sp, lineHeight = 19.sp)
            }
        }
    }
}

@Composable
private fun SettingsScreen(modifier: Modifier, state: UiState, vm: MainViewModel) {
    Column(modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("SETTINGS", fontSize = 22.sp, fontWeight = FontWeight.Black)
        Text("Cloud API credentials stay on your backend, never inside this APK.", color = Muted, fontSize = 12.sp)
        Text("Backend URL", color = Cyan, fontWeight = FontWeight.Bold)
        OutlinedTextField(
            value = state.backendUrl,
            onValueChange = vm::setBackendUrl,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("https://your-server.example") },
            singleLine = true
        )
        Text("Use an HTTPS backend URL. Do not paste an OpenAI API key here.", color = Muted, fontSize = 11.sp)
    }
}
