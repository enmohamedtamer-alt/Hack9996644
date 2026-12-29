package com.bullettrackpro.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.random.Random

private val Bg = Color(0xFF080A0E)
private val Panel = Color(0xFF141820)
private val Red = Color(0xFFFF3B45)
private val Blue = Color(0xFF168BFF)
private val Muted = Color(0xFF9AA4B2)
private val Green = Color(0xFF28D17C)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { BulletApp() }
    }
}

@Composable
fun BulletApp() {
    var page by remember { mutableStateOf("Main") }
    var hits by remember { mutableIntStateOf(0) }
    var shots by remember { mutableIntStateOf(0) }
    var targetX by remember { mutableFloatStateOf(.5f) }
    var targetY by remember { mutableFloatStateOf(.5f) }
    var running by remember { mutableStateOf(false) }
    val accuracy = if (shots == 0) 0 else hits * 100 / shots

    MaterialTheme(colorScheme = darkColorScheme(
        background = Bg, surface = Panel, primary = Red,
        onBackground = Color.White, onSurface = Color.White
    )) {
        Row(Modifier.fillMaxSize().background(Bg)) {
            Column(
                Modifier.width(76.dp).fillMaxHeight().background(Color(0xFF0D1118))
                    .padding(vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("BT", color = Red, fontSize = 23.sp, fontWeight = FontWeight.Black)
                listOf("Main", "Aim", "Recoil", "Stats", "About").forEach { item ->
                    val icon = when(item) {
                        "Main" -> Icons.Default.Home
                        "Aim" -> Icons.Default.GpsFixed
                        "Recoil" -> Icons.Default.Timeline
                        "Stats" -> Icons.Default.BarChart
                        else -> Icons.Default.Info
                    }
                    Column(
                        Modifier.fillMaxWidth().clickable { page = item }
                            .background(if(page == item) Color(0xFF25202A) else Color.Transparent)
                            .padding(vertical = 11.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(icon, null, tint = if(page == item) Red else Muted)
                        Text(item, color = if(page == item) Color.White else Muted, fontSize = 10.sp)
                    }
                }
                Spacer(Modifier.weight(1f))
                Icon(Icons.Default.Settings, null, tint = Muted)
            }
            Column(Modifier.fillMaxSize().padding(14.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("BULLET TRACK PRO", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Black)
                        Text("TRAINING & VISUAL ANALYSIS", color = Muted, fontSize = 9.sp, letterSpacing = 1.4.sp)
                    }
                    Text("● READY", color = Green, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(18.dp))
                when(page) {
                    "Main" -> MainPage(hits, shots, accuracy) { page = "Aim" }
                    "Aim" -> AimPage(running, targetX, targetY, hits, shots,
                        onStart = { running = true; hits = 0; shots = 0 },
                        onTap = {
                            if(running) {
                                shots++
                                if(Random.nextFloat() > .25f) hits++
                                targetX = Random.nextFloat() * .72f + .14f
                                targetY = Random.nextFloat() * .65f + .17f
                            }
                        },
                        onStop = { running = false }
                    )
                    "Recoil" -> RecoilPage()
                    "Stats" -> StatsPage(hits, shots, accuracy)
                    else -> AboutPage()
                }
            }
        }
    }
}

@Composable
fun PanelCard(title: String, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier.background(Panel, RoundedCornerShape(16.dp)).padding(14.dp)) {
        Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Spacer(Modifier.height(12.dp))
        content()
    }
}

@Composable
fun MainPage(hits: Int, shots: Int, accuracy: Int, goAim: () -> Unit) {
    Text("Welcome back, Player", color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
    Text("Practice tools that work independently from PUBG Mobile.", color = Muted, fontSize = 11.sp)
    Spacer(Modifier.height(14.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Metric("ACCURACY", "$accuracy%", Modifier.weight(1f))
        Metric("HITS", "$hits", Modifier.weight(1f))
        Metric("SHOTS", "$shots", Modifier.weight(1f))
    }
    Spacer(Modifier.height(12.dp))
    PanelCard("TRAINING MODULES", Modifier.fillMaxWidth()) {
        FeatureRow("Aim Trainer", "Tap moving targets and track your accuracy", Icons.Default.GpsFixed)
        FeatureRow("Recoil Analyzer", "Review a sample recoil pattern", Icons.Default.Timeline)
        FeatureRow("Session Statistics", "Track hits, shots and accuracy", Icons.Default.BarChart)
        Button(onClick = goAim, colors = ButtonDefaults.buttonColors(containerColor = Red),
            modifier = Modifier.fillMaxWidth()) { Text("START AIM TRAINING") }
    }
    Spacer(Modifier.height(12.dp))
    PanelCard("IMPORTANT") {
        Text("This app does not read PUBG memory, reveal hidden players, modify game files, or bypass anti-cheat. It is a standalone practice and analysis tool.", color = Muted, fontSize = 11.sp)
    }
}

@Composable
fun Metric(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier.background(Panel, RoundedCornerShape(12.dp)).padding(11.dp)) {
        Text(label, color = Muted, fontSize = 9.sp)
        Text(value, color = Red, fontSize = 22.sp, fontWeight = FontWeight.Black)
    }
}

@Composable
fun FeatureRow(title: String, desc: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(Modifier.fillMaxWidth().padding(vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = Red, modifier = Modifier.size(24.dp))
        Spacer(Modifier.width(10.dp))
        Column {
            Text(title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            Text(desc, color = Muted, fontSize = 10.sp)
        }
    }
}

@Composable
fun AimPage(running: Boolean, x: Float, y: Float, hits: Int, shots: Int,
            onStart: () -> Unit, onTap: () -> Unit, onStop: () -> Unit) {
    Text("AIM TRAINER", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Black)
    Text("Standalone reaction and accuracy practice", color = Muted, fontSize = 11.sp)
    Spacer(Modifier.height(12.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Metric("HITS", "$hits", Modifier.weight(1f))
        Metric("SHOTS", "$shots", Modifier.weight(1f))
        Metric("ACCURACY", "${if(shots == 0) 0 else hits*100/shots}%", Modifier.weight(1f))
    }
    Spacer(Modifier.height(12.dp))
    Box(Modifier.fillMaxWidth().weight(1f).background(Color(0xFF10151D), RoundedCornerShape(16.dp))) {
        Text(if(running) "TAP THE TARGET" else "PRESS START TO BEGIN", color = Muted,
            modifier = Modifier.align(Alignment.TopCenter).padding(12.dp), fontSize = 10.sp)
        if(running) {
            BoxWithConstraints(Modifier.fillMaxSize().clickable { onTap() }) {
                Canvas(Modifier.fillMaxSize()) {
                    val cx = size.width * x
                    val cy = size.height * y
                    drawCircle(Red, radius = 25.dp.toPx(), center = Offset(cx, cy), style = androidx.compose.ui.graphics.drawscope.Stroke(3.dp.toPx()))
                    drawCircle(Red, radius = 4.dp.toPx(), center = Offset(cx, cy))
                    drawCircle(Color.White.copy(alpha=.6f), radius = 12.dp.toPx(), center = Offset(cx, cy), style = androidx.compose.ui.graphics.drawscope.Stroke(1.dp.toPx()))
                }
            }
        } else {
            Icon(Icons.Default.GpsFixed, null, tint = Red, modifier = Modifier.align(Alignment.Center).size(54.dp))
        }
    }
    Spacer(Modifier.height(12.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(onClick = onStart, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = Red)) { Text("START") }
        OutlinedButton(onClick = onStop, modifier = Modifier.weight(1f)) { Text("STOP") }
    }
}

@Composable
fun RecoilPage() {
    Text("RECOIL ANALYZER", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Black)
    Text("Illustrative pattern for training review only", color = Muted, fontSize = 11.sp)
    Spacer(Modifier.height(14.dp))
    PanelCard("SAMPLE PATTERN", Modifier.fillMaxWidth()) {
        Canvas(Modifier.fillMaxWidth().height(230.dp)) {
            val pts = listOf(.52f to .92f, .48f to .78f, .56f to .65f, .43f to .52f, .55f to .40f, .47f to .29f, .59f to .17f, .51f to .08f)
            for(i in 0 until pts.size-1) {
                drawLine(Blue, Offset(size.width*pts[i].first, size.height*pts[i].second),
                    Offset(size.width*pts[i+1].first, size.height*pts[i+1].second), 4.dp.toPx())
            }
            pts.forEach { drawCircle(Red, 4.dp.toPx(), Offset(size.width*it.first, size.height*it.second)) }
        }
        Text("Example visualization — not connected to the game or weapon telemetry.", color = Muted, fontSize = 10.sp)
    }
}

@Composable
fun StatsPage(hits: Int, shots: Int, accuracy: Int) {
    Text("PLAYER STATISTICS", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Black)
    Spacer(Modifier.height(14.dp))
    Metric("SESSION ACCURACY", "$accuracy%", Modifier.fillMaxWidth())
    Spacer(Modifier.height(8.dp))
    Metric("SUCCESSFUL TAPS", "$hits", Modifier.fillMaxWidth())
    Spacer(Modifier.height(8.dp))
    Metric("TOTAL ATTEMPTS", "$shots", Modifier.fillMaxWidth())
    Spacer(Modifier.height(14.dp))
    Text("Statistics are calculated locally for this practice session.", color = Muted, fontSize = 11.sp)
}

@Composable
fun AboutPage() {
    Text("ABOUT", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Black)
    Spacer(Modifier.height(12.dp))
    PanelCard("BULLET TRACK PRO 1.0") {
        Text("A dark-themed Android practice dashboard with an aim trainer, sample recoil visualization and session statistics.", color = Muted, fontSize = 12.sp)
        Spacer(Modifier.height(8.dp))
        Text("No PUBG integration • No game-file changes • No hidden-player radar • No anti-cheat bypass", color = Green, fontSize = 11.sp)
    }
}
