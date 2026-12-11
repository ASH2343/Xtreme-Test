package com.ash.xtreme

import android.os.Bundle
import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Looper
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import java.util.Locale
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Bg = Color(0xFF080B10)
private val Panel = Color(0xFF121923)
private val Red = Color(0xFFFF334F)
private val Cyan = Color(0xFF35D8F2)
private val Muted = Color(0xFF8995A5)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { AshXtremeApp() }
    }
}

@Composable
fun AshXtremeApp() {
    var selected by remember { mutableStateOf("Home") }
    MaterialTheme(colorScheme = darkColorScheme(primary = Red, secondary = Cyan, background = Bg, surface = Panel)) {
        Scaffold(containerColor = Bg, bottomBar = {
            NavigationBar(containerColor = Color(0xFF0D131B), contentColor = Color.White) {
                val items = listOf("Home", "Ride", "Garage", "More")
                val icons = listOf(Icons.Filled.Home, Icons.Filled.Speed, Icons.Filled.Build, Icons.Filled.GridView)
                items.forEachIndexed { index, item ->
                    NavigationBarItem(selected = selected == item, onClick = { selected = item },
                        icon = { Icon(icons[index], contentDescription = item) },
                        label = { Text(item, fontSize = 10.sp) },
                        colors = NavigationBarItemDefaults.colors(selectedIconColor = Red, selectedTextColor = Red,
                            indicatorColor = Color(0xFF2B1720), unselectedIconColor = Muted, unselectedTextColor = Muted))
                }
            }
        }) { padding ->
            when (selected) {
                "Home" -> HomeScreen(Modifier.padding(padding))
                "Ride" -> RideScreen(Modifier.padding(padding))
                "Garage" -> GarageScreen(Modifier.padding(padding))
                else -> MoreScreen(Modifier.padding(padding))
            }
        }
    }
}

@Composable
fun HomeScreen(modifier: Modifier = Modifier) {
    LazyColumn(modifier.fillMaxSize().padding(horizontal = 18.dp), contentPadding = PaddingValues(top = 22.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Column {
                    Text("ASH'S", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
                    Text("XTREME", color = Red, fontSize = 28.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                }
                Box(Modifier.size(42.dp).clip(CircleShape).background(Panel).border(1.dp, Color(0xFF293442), CircleShape), contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.Person, null, tint = Cyan)
                }
            }
        }
        item { BikeHeroCard() }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("QUICK OVERVIEW", color = Color.White, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp, fontSize = 12.sp)
                Text("GPS DATA · NOT CLUSTER DATA", color = Muted, fontSize = 8.sp)
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MetricCard("LIVE SPEED", "--", "km/h · GPS", Icons.Filled.Speed, Modifier.weight(1f))
                MetricCard("CLUSTER", "4", "phone features", Icons.Filled.Bluetooth, Modifier.weight(1f))
            }
        }
        item { BluetoothCard() }
        item {
            Text("YOUR GARAGE", color = Color.White, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp, fontSize = 12.sp)
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FeatureTile("Maintenance", Icons.Filled.Build, Modifier.weight(1f))
                FeatureTile("Bike care", Icons.Filled.Favorite, Modifier.weight(1f))
                FeatureTile("Navigation", Icons.Filled.Navigation, Modifier.weight(1f))
            }
        }
    }
}

@Composable
fun BikeHeroCard() {
    Box(Modifier.fillMaxWidth().height(208.dp).clip(RoundedCornerShape(24.dp)).background(Brush.linearGradient(listOf(Color(0xFF25202A), Color(0xFF111821), Color(0xFF10151C)))).border(1.dp, Color(0xFF34313A), RoundedCornerShape(24.dp)).padding(18.dp)) {
        Column(Modifier.align(Alignment.TopStart)) {
            Text("YOUR MACHINE", color = Cyan, fontSize = 9.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(5.dp))
            Text("XTREME 125R", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Black)
            Text("2024  /  STALLION BLACK", color = Muted, fontSize = 9.sp, letterSpacing = 1.sp)
        }
        Column(Modifier.align(Alignment.BottomStart)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(7.dp).clip(CircleShape).background(Red))
                Spacer(Modifier.width(7.dp))
                Text("BIKE PROFILE", color = Color.White, fontSize = 9.sp, letterSpacing = 1.5.sp)
            }
            Text("Ride beyond limits.", color = Muted, fontSize = 11.sp)
        }
        // Placeholder silhouette area: replace with a licensed Hero Xtreme 125R image asset in the next visual pass.
        Icon(Icons.Filled.TwoWheeler, null, tint = Color(0xFFB8C2CF), modifier = Modifier.align(Alignment.CenterEnd).size(126.dp))
        Box(Modifier.align(Alignment.CenterEnd).offset(x = (-18).dp, y = 57.dp).width(105.dp).height(2.dp).background(Brush.horizontalGradient(listOf(Color.Transparent, Red, Cyan, Color.Transparent))))
    }
}

@Composable
fun MetricCard(title: String, value: String, unit: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier = Modifier) {
    Column(modifier.clip(RoundedCornerShape(18.dp)).background(Panel).border(1.dp, Color(0xFF253140), RoundedCornerShape(18.dp)).padding(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) { Icon(icon, null, tint = Cyan, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(7.dp)); Text(title, color = Muted, fontSize = 9.sp, letterSpacing = 1.sp) }
        Spacer(Modifier.height(13.dp))
        Row(verticalAlignment = Alignment.Bottom) { Text(value, color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold); Spacer(Modifier.width(5.dp)); Text(unit, color = Muted, fontSize = 9.sp, modifier = Modifier.padding(bottom = 4.dp)) }
    }
}

@Composable
fun BluetoothCard() {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Panel).border(1.dp, Color(0xFF263442), RoundedCornerShape(18.dp)).padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Bluetooth, null, tint = Cyan)
            Spacer(Modifier.width(9.dp))
            Column(Modifier.weight(1f)) { Text("CLUSTER CONNECTION", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp); Text("Hero Xtreme 125R console", color = Muted, fontSize = 10.sp) }
            Text("NOT CONNECTED", color = Red, fontSize = 8.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(13.dp))
        Text("Supported functions planned", color = Muted, fontSize = 10.sp)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("Calls", "Messages", "Battery").forEach { label -> Box(Modifier.weight(1f).clip(RoundedCornerShape(8.dp)).background(Color(0xFF1B2732)).padding(vertical = 9.dp), contentAlignment = Alignment.Center) { Text(label, color = Color.White, fontSize = 9.sp) } }
        }
        Text("Cluster support is limited to the functions confirmed for your console.", color = Muted, fontSize = 9.sp, modifier = Modifier.padding(top = 9.dp))
    }
}

@Composable
fun FeatureTile(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier = Modifier) {
    Column(modifier.clip(RoundedCornerShape(14.dp)).background(Panel).border(1.dp, Color(0xFF253140), RoundedCornerShape(14.dp)).padding(vertical = 14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, null, tint = Red, modifier = Modifier.size(21.dp)); Spacer(Modifier.height(8.dp)); Text(label, color = Color.White, fontSize = 9.sp)
    }
}

@Composable
fun RideScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val locationManager = remember { context.getSystemService(Context.LOCATION_SERVICE) as LocationManager }
    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        )
    }
    var liveGps by remember { mutableStateOf(false) }
    var speedKmh by remember { mutableStateOf<Double?>(null) }
    var accuracy by remember { mutableStateOf<Float?>(null) }
    var status by remember { mutableStateOf("GPS is off") }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        hasPermission = result[Manifest.permission.ACCESS_FINE_LOCATION] == true || result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        status = if (hasPermission) "Permission granted · ready" else "Location permission denied"
    }

    DisposableEffect(liveGps, hasPermission) {
        if (!liveGps || !hasPermission) return@DisposableEffect onDispose { }
        val listener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                speedKmh = if (location.hasSpeed()) location.speed * 3.6 else null
                accuracy = location.accuracy
                status = if (location.accuracy <= 35f) "GPS signal good" else "GPS signal acquiring"
            }
            @Deprecated("Deprecated in Java") override fun onStatusChanged(provider: String?, statusCode: Int, extras: android.os.Bundle?) {}
            override fun onProviderEnabled(provider: String) { status = "GPS enabled · waiting for fix" }
            override fun onProviderDisabled(provider: String) { status = "Enable device location"; speedKmh = null }
        }
        try {
            if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 1000L, 1f, listener, Looper.getMainLooper())
                status = "Waiting for GPS fix…"
            } else status = "Enable device location"
        } catch (_: SecurityException) { status = "Location permission required" }
        onDispose {
            locationManager.removeUpdates(listener)
            speedKmh = null
        }
    }

    Column(modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        ScreenTitle("LIVE SPEED", "Phone GPS · no ride recording")
        Box(
            Modifier.fillMaxWidth().weight(1f).clip(RoundedCornerShape(28.dp))
                .background(Brush.radialGradient(listOf(Color(0xFF25202A), Panel, Bg)))
                .border(1.dp, Color(0xFF263442), RoundedCornerShape(28.dp)),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("CURRENT SPEED", color = Muted, fontSize = 10.sp, letterSpacing = 2.sp)
                Text(speedKmh?.let { String.format(Locale.getDefault(), "%.0f", it) } ?: "--", color = Color.White, fontSize = 82.sp, fontWeight = FontWeight.Black)
                Text("KM/H", color = Cyan, letterSpacing = 3.sp, fontSize = 13.sp)
                Spacer(Modifier.height(16.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(7.dp).clip(CircleShape).background(if (liveGps && speedKmh != null) Cyan else Red))
                    Spacer(Modifier.width(8.dp))
                    Text(status, color = Muted, fontSize = 10.sp)
                }
                accuracy?.let { Text("Accuracy ±${it.toInt()} m", color = Muted, fontSize = 9.sp, modifier = Modifier.padding(top = 5.dp)) }
                Text("GPS estimate · not cluster speed", color = Muted, fontSize = 9.sp, modifier = Modifier.padding(top = 10.dp))
            }
        }
        if (!hasPermission) {
            Button(onClick = { permissionLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)) }, modifier = Modifier.fillMaxWidth().height(54.dp), colors = ButtonDefaults.buttonColors(containerColor = Cyan), shape = RoundedCornerShape(14.dp)) {
                Icon(Icons.Filled.MyLocation, null); Spacer(Modifier.width(8.dp)); Text("ALLOW GPS ACCESS", color = Bg, fontWeight = FontWeight.Bold)
            }
        } else {
            Button(onClick = {
                if (liveGps) { liveGps = false; status = "GPS is off"; speedKmh = null }
                else { liveGps = true }
            }, modifier = Modifier.fillMaxWidth().height(54.dp), colors = ButtonDefaults.buttonColors(containerColor = if (liveGps) Color(0xFF343B47) else Red), shape = RoundedCornerShape(14.dp)) {
                Icon(if (liveGps) Icons.Filled.Pause else Icons.Filled.PlayArrow, null)
                Spacer(Modifier.width(8.dp))
                Text(if (liveGps) "TURN OFF LIVE GPS" else "TURN ON LIVE GPS", fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            }
        }
        Text("Location is used only while Live GPS is on and this screen is open. No rides, routes, distance or history are recorded or saved.", color = Muted, fontSize = 10.sp)
    }
}

@Composable
fun GarageScreen(modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        ScreenTitle("MY GARAGE", "Your motorcycle, your records")
        InfoCard("Hero Xtreme 125R", "2024 · Stallion Black", Icons.Filled.TwoWheeler)
        InfoCard("Service reminders", "Track oil, chain, tyres and scheduled maintenance", Icons.Filled.Build)
        InfoCard("Bike details", "2024 · Hero Xtreme 125R · Stallion Black", Icons.Filled.TwoWheeler)
    }
}

@Composable
fun MoreScreen(modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        ScreenTitle("MORE", "Ash's Xtreme settings")
        InfoCard("Bluetooth & cluster", "Pairing and notification settings", Icons.Filled.Bluetooth)
        InfoCard("Navigation", "Map provider and ride preferences", Icons.Filled.Navigation)
        InfoCard("App appearance", "Futuristic dark theme", Icons.Filled.Palette)
        InfoCard("About", "Ash's Xtreme · Version 1.0-alpha", Icons.Filled.Info)
    }
}

@Composable
fun ScreenTitle(title: String, subtitle: String) {
    Column { Text(title, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Black, letterSpacing = 1.5.sp); Text(subtitle, color = Muted, fontSize = 11.sp) }
}

@Composable
fun InfoCard(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Panel).border(1.dp, Color(0xFF263442), RoundedCornerShape(16.dp)).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = Cyan, modifier = Modifier.size(24.dp)); Spacer(Modifier.width(14.dp)); Column { Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp); Text(subtitle, color = Muted, fontSize = 10.sp) }; Spacer(Modifier.weight(1f)); Icon(Icons.Filled.ChevronRight, null, tint = Muted)
    }
}
