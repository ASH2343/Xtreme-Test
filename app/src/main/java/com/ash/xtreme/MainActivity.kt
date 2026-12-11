package com.ash.xtreme

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCallback
import android.bluetooth.BluetoothGattCharacteristic
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanResult
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.fadeOut
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.compose.ui.layout.ContentScale
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale
import kotlinx.coroutines.delay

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
    var page by rememberSaveable { mutableStateOf("Home") }
    var showSplash by rememberSaveable { mutableStateOf(true) }
    LaunchedEffect(Unit) { if (showSplash) { delay(1200); showSplash = false } }
    BackHandler(enabled = page != "Home") { page = if (page == "Bluetooth" || page == "Bike care" || page == "About") "More" else "Home" }
    MaterialTheme(colorScheme = darkColorScheme(primary = Red, secondary = Cyan, background = Bg, surface = Panel)) {
        Box(Modifier.fillMaxSize()) {
            Scaffold(containerColor = Bg, bottomBar = {
                NavigationBar(containerColor = Color(0xFF0D131B)) {
                    listOf("Home", "Ride", "Garage", "More").forEach { item ->
                        val icon = when (item) { "Home" -> Icons.Filled.Home; "Ride" -> Icons.Filled.Speed; "Garage" -> Icons.Filled.Build; else -> Icons.Filled.GridView }
                        NavigationBarItem(selected = page == item, onClick = { page = item }, icon = { Icon(icon, item) }, label = { Text(item) },
                            colors = NavigationBarItemDefaults.colors(selectedIconColor = Red, selectedTextColor = Red, indicatorColor = Color(0xFF2B1720), unselectedIconColor = Muted, unselectedTextColor = Muted))
                    }
                }
            }) { padding ->
                when (page) {
                    "Home" -> HomeScreen(Modifier.padding(padding), onPage = { page = it })
                    "Ride" -> RideScreen(Modifier.padding(padding))
                    "Garage" -> GarageScreen(Modifier.padding(padding))
                    "Bluetooth" -> BluetoothScreen(Modifier.padding(padding))
                    "Navigation" -> NavigationScreen(Modifier.padding(padding))
                    "More" -> MoreScreen(Modifier.padding(padding), onPage = { page = it })
                    "Bike care" -> BikeCareScreen(Modifier.padding(padding))
                    else -> SimpleDetailScreen(Modifier.padding(padding), "ABOUT ASH'S XTREME", "Version 1.5 · Functional alpha", listOf("Bike: Hero Xtreme 125R · 2024 · Stallion Black", "GPS speed is estimated by your phone, not read from the cluster.", "No ride recording or trip history.", "No Ajjas integration."))
                }
            }
            AnimatedVisibility(visible = showSplash, enter = EnterTransition.None, exit = fadeOut()) { SplashScreen() }
        }
    }
}

@Composable
fun SplashScreen() {
    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF0D131B), Bg))), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Image(painter = painterResource(R.drawable.bike_hero), contentDescription = null, contentScale = ContentScale.Fit, modifier = Modifier.fillMaxWidth().padding(horizontal = 28.dp))
            Spacer(Modifier.height(18.dp))
            Text("ASH'S", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
            Text("XTREME", color = Red, fontSize = 34.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
        }
    }
}

@Composable
fun HomeScreen(modifier: Modifier = Modifier, onPage: (String) -> Unit) {
    LazyColumn(modifier.fillMaxSize().padding(horizontal = 18.dp), contentPadding = PaddingValues(top = 20.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(15.dp)) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column { Text("ASH'S", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp); Text("XTREME", color = Red, fontSize = 28.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp) }
                IconButton(onClick = { onPage("More") }) { Icon(Icons.Filled.Settings, "Settings", tint = Cyan) }
            }
        }
        item { BikeHeroCard() }
        item { Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("QUICK OVERVIEW", color = Color.White, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp, fontSize = 12.sp); Text("GPS · NOT CLUSTER DATA", color = Muted, fontSize = 10.sp) } }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ClickMetric("LIVE SPEED", "Open GPS speedometer", Icons.Filled.Speed, Modifier.weight(1f)) { onPage("Ride") }
                ClickMetric("BLUETOOTH", "Connect to console", Icons.Filled.Bluetooth, Modifier.weight(1f)) { onPage("Bluetooth") }
            }
        }
        item { BluetoothHomeCard { onPage("Bluetooth") } }
        item { Text("YOUR GARAGE", color = Color.White, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp, fontSize = 12.sp) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                FeatureTile("Maintenance", Icons.Filled.Build, Modifier.weight(1f)) { onPage("Garage") }
                FeatureTile("Bike care", Icons.Filled.Favorite, Modifier.weight(1f)) { onPage("Bike care") }
                FeatureTile("Navigation", Icons.Filled.Navigation, Modifier.weight(1f)) { onPage("Navigation") }
            }
        }
    }
}

@Composable
fun BikeHeroCard() {
    Box(Modifier.fillMaxWidth().height(250.dp).clip(RoundedCornerShape(25.dp)).background(Brush.radialGradient(listOf(Color(0xFF2A2230), Panel, Bg))).border(1.dp, Color(0xFF34313A), RoundedCornerShape(25.dp))) {
        Image(painter = painterResource(R.drawable.bike_hero), contentDescription = "Black Hero Xtreme 125R", contentScale = ContentScale.Fit, alignment = Alignment.BottomCenter, modifier = Modifier.fillMaxSize().padding(start = 12.dp, end = 12.dp, top = 62.dp, bottom = 34.dp))
        Column(Modifier.align(Alignment.TopStart).padding(18.dp)) {
            Text("YOUR MACHINE", color = Cyan, fontSize = 10.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
            Text("XTREME 125R", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Black)
            Text("2024  /  STALLION BLACK", color = Color(0xFFD0D6DF), fontSize = 10.sp, letterSpacing = 1.sp)
        }
        Text("ASH'S XTREME · V1.5  ·  Ride beyond limits.", color = Color(0xFFD1D8E2), fontSize = 10.sp, letterSpacing = 1.sp, modifier = Modifier.align(Alignment.BottomStart).padding(horizontal = 18.dp, vertical = 12.dp))
    }
}

@Composable
fun ClickMetric(title: String, subtitle: String, icon: ImageVector, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Column(modifier.clip(RoundedCornerShape(17.dp)).background(Panel).border(1.dp, Color(0xFF253140), RoundedCornerShape(17.dp)).clickable { onClick() }.padding(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) { Icon(icon, null, tint = Cyan, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(8.dp)); Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 10.sp) }
        Spacer(Modifier.height(12.dp)); Text(subtitle, color = Muted, fontSize = 9.sp)
    }
}

@Composable
fun BluetoothHomeCard(onClick: () -> Unit) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Panel).border(1.dp, Color(0xFF263442), RoundedCornerShape(18.dp)).clickable { onClick() }.padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Filled.Bluetooth, null, tint = Cyan); Spacer(Modifier.width(10.dp)); Column(Modifier.weight(1f)) { Text("CLUSTER CONNECTION", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp); Text(if (BikeBle.connected) "Connected · ${BikeBle.deviceName ?: "bike"}" else "Tap to scan and connect", color = if (BikeBle.connected) Cyan else Muted, fontSize = 10.sp) }; Text("OPEN", color = Cyan, fontSize = 9.sp, fontWeight = FontWeight.Bold) }
        Spacer(Modifier.height(10.dp)); Text("Your console's confirmed functions are limited to calls, messages and phone battery notifications. Data access depends on the console protocol.", color = Muted, fontSize = 9.sp)
    }
}

@Composable
fun FeatureTile(label: String, icon: ImageVector, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Column(modifier.clip(RoundedCornerShape(14.dp)).background(Panel).border(1.dp, Color(0xFF253140), RoundedCornerShape(14.dp)).clickable { onClick() }.padding(vertical = 14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, null, tint = Red, modifier = Modifier.size(21.dp)); Spacer(Modifier.height(8.dp)); Text(label, color = Color.White, fontSize = 9.sp)
    }
}

@Composable
fun RideScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val lm = remember { context.getSystemService(Context.LOCATION_SERVICE) as LocationManager }
    var permitted by remember { mutableStateOf(hasLocationPermission(context)) }
    var running by remember { mutableStateOf(false) }
    var speed by remember { mutableStateOf<Double?>(null) }
    var accuracy by remember { mutableStateOf<Float?>(null) }
    var status by remember { mutableStateOf("GPS is off") }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        permitted = result.values.any { it }; status = if (permitted) "Permission granted · ready" else "Location permission denied"
    }
    DisposableEffect(running, permitted) {
        if (!running || !permitted) return@DisposableEffect onDispose { }
        val listener = object : LocationListener {
            override fun onLocationChanged(location: Location) { speed = if (location.hasSpeed()) (if (location.speed < 0.7f) 0.0 else location.speed * 3.6) else null; accuracy = location.accuracy; status = if (location.accuracy < 35f) "GPS signal good" else "Acquiring GPS accuracy" }
            @Deprecated("Deprecated") override fun onStatusChanged(provider: String?, statusCode: Int, extras: Bundle?) {}
            override fun onProviderEnabled(provider: String) { status = "GPS enabled · waiting for fix" }
            override fun onProviderDisabled(provider: String) { status = "Enable device location"; speed = null }
        }
        try { lm.requestLocationUpdates(LocationManager.GPS_PROVIDER, 1000L, 1f, listener, Looper.getMainLooper()); status = "Waiting for GPS fix…" } catch (_: SecurityException) { status = "Location permission required" }
        onDispose { lm.removeUpdates(listener); speed = null }
    }
    Column(modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        ScreenTitle("LIVE SPEED", "Phone GPS · no ride recording")
        Box(Modifier.fillMaxWidth().weight(1f).clip(RoundedCornerShape(28.dp)).background(Brush.radialGradient(listOf(Color(0xFF29202A), Panel, Bg))).border(1.dp, Color(0xFF263442), RoundedCornerShape(28.dp)), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("CURRENT SPEED", color = Muted, fontSize = 10.sp, letterSpacing = 2.sp)
                Text(speed?.let { String.format(Locale.getDefault(), "%.0f", it) } ?: "--", color = Color.White, fontSize = 82.sp, fontWeight = FontWeight.Black)
                Text("KM/H", color = Cyan, letterSpacing = 3.sp, fontSize = 13.sp)
                Spacer(Modifier.height(14.dp)); Text(status, color = Muted, fontSize = 10.sp)
                accuracy?.let { Text("Accuracy ±${it.toInt()} m", color = Muted, fontSize = 9.sp) }
                Text("GPS estimate · not cluster speed", color = Muted, fontSize = 9.sp)
            }
        }
        Button(onClick = { if (!permitted) permissionLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)) else { running = !running; if (!running) status = "GPS is off" } }, modifier = Modifier.fillMaxWidth().height(54.dp), colors = ButtonDefaults.buttonColors(containerColor = if (running) Color(0xFF39414D) else Red)) {
            Icon(if (running) Icons.Filled.Pause else Icons.Filled.PlayArrow, null); Spacer(Modifier.width(8.dp)); Text(if (!permitted) "ALLOW GPS ACCESS" else if (running) "TURN OFF LIVE GPS" else "TURN ON LIVE GPS")
        }
        Text("GPS runs only while this screen is open and Live GPS is enabled. No rides, routes or history are saved.", color = Muted, fontSize = 10.sp)
    }
}

private fun hasLocationPermission(context: Context) = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED || ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED

@Composable
fun BluetoothScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val manager = remember { context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager }
    val adapter = manager.adapter
    val devices = remember { mutableStateListOf<BluetoothDevice>() }
    val deviceLabels = remember { mutableStateMapOf<String, String>() }
    var scanning by remember { mutableStateOf(false) }
    var scanStatus by remember { mutableStateOf("Tap scan to look for your bike") }
    var error by remember { mutableStateOf<String?>(null) }
    var pendingScan by remember { mutableStateOf(false) }
    var showServices by rememberSaveable { mutableStateOf(false) }
    val notifLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }

    val scanCallback = remember {
        object : ScanCallback() {
            override fun onScanResult(callbackType: Int, result: ScanResult) {
                val d = result.device
                val key = d.address
                if (devices.none { it.address == key }) devices.add(d)
                try { deviceLabels[key] = (d.name ?: result.scanRecord?.deviceName ?: "Unnamed BLE device") + " · " + key } catch (_: SecurityException) { deviceLabels[key] = "BLE device · $key" }
            }
            override fun onScanFailed(errorCode: Int) { scanning = false; error = "BLE scan failed (code $errorCode). Check Bluetooth and permissions." }
        }
    }
    fun stopScan() { try { adapter?.bluetoothLeScanner?.stopScan(scanCallback) } catch (_: SecurityException) {}; scanning = false }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        val ok = if (Build.VERSION.SDK_INT >= 31) result[Manifest.permission.BLUETOOTH_SCAN] == true && result[Manifest.permission.BLUETOOTH_CONNECT] == true else result[Manifest.permission.ACCESS_FINE_LOCATION] == true
        if (ok) { error = null; pendingScan = true } else error = "Bluetooth permission denied. Allow Nearby devices in Android settings."
    }
    fun requestOrScan() {
        val needed = if (Build.VERSION.SDK_INT >= 31) arrayOf(Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT) else arrayOf(Manifest.permission.ACCESS_FINE_LOCATION)
        if (needed.any { ContextCompat.checkSelfPermission(context, it) != PackageManager.PERMISSION_GRANTED }) permissionLauncher.launch(needed)
        else {
            if (adapter == null) { error = "This phone does not support Bluetooth."; return }
            if (!adapter.isEnabled) { error = "Turn on Bluetooth in Android quick settings, then scan again."; return }
            devices.clear(); deviceLabels.clear(); error = null
            try { adapter.bluetoothLeScanner?.startScan(scanCallback); scanning = true; scanStatus = "Scanning for nearby BLE devices…" } catch (e: SecurityException) { error = "Bluetooth permission missing: ${e.message}" }
        }
    }
    // After the permission dialog is accepted, start scanning straight away.
    LaunchedEffect(pendingScan) { if (pendingScan) { pendingScan = false; requestOrScan() } }
    // Only the scan stops when you leave this screen. The bike connection stays alive (see BikeBle).
    DisposableEffect(Unit) { onDispose { try { adapter?.bluetoothLeScanner?.stopScan(scanCallback) } catch (_: Exception) {} } }

    val sorted = devices.sortedBy { deviceLabels[it.address]?.startsWith("Unnamed") == true }
    val linked = BikeBle.connected || BikeBle.connecting

    Column(modifier.fillMaxSize().padding(18.dp)) {
        ScreenTitle("CLUSTER BLUETOOTH", "BLE discovery · connection test")
        Spacer(Modifier.height(14.dp))
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Bluetooth, null, tint = Cyan); Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(if (linked || !scanning) BikeBle.status else scanStatus, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(BikeBle.deviceName ?: "Hero Xtreme 125R console", color = Muted, fontSize = 11.sp)
                    }
                    if (linked) TextButton(onClick = { BikeBle.disconnect() }) { Text("DISCONNECT", color = Red, fontSize = 10.sp) }
                }
                Spacer(Modifier.height(12.dp))
                Button(onClick = { if (scanning) stopScan() else requestOrScan() }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = if (scanning) Color(0xFF39414D) else Red)) { Icon(if (scanning) Icons.Filled.Stop else Icons.Filled.Search, null); Spacer(Modifier.width(8.dp)); Text(if (scanning) "STOP SCAN" else "SCAN FOR BIKE") }
                error?.let { Text(it, color = Red, fontSize = 11.sp, modifier = Modifier.padding(top = 8.dp)) }
            }
        }
        Spacer(Modifier.height(14.dp))
        Text("NEARBY DEVICES (${devices.size})", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 1.sp)
        Spacer(Modifier.height(8.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
            items(sorted, key = { it.address }) { device ->
                val isThis = BikeBle.address == device.address && linked
                Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(14.dp)) {
                    Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) { Text(deviceLabels[device.address] ?: "BLE device", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold); Text(if (isThis) "Connected" else "Tap Connect to link to this device", color = if (isThis) Cyan else Muted, fontSize = 10.sp) }
                        if (!isThis) TextButton(onClick = {
                            stopScan(); error = null
                            if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            val name = try { device.name } catch (_: SecurityException) { null }
                            BikeBle.connect(context, device, name ?: device.address)
                        }) { Text("CONNECT", color = Cyan, fontSize = 11.sp) }
                    }
                }
            }
            if (BikeBle.services.isNotEmpty()) {
                item {
                    Row(Modifier.fillMaxWidth().clickable { showServices = !showServices }.padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("GATT SERVICES (${BikeBle.services.size} lines)", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 1.sp, modifier = Modifier.weight(1f))
                        Icon(if (showServices) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, null, tint = Muted)
                    }
                }
                if (showServices) items(BikeBle.services) { Text(it, color = Muted, fontSize = 10.sp) }
            }
        }
        Text("This screen scans and connects, then lists advertised GATT services. The connection stays active while you use other screens and while Google Maps is open (a small notification shows while linked). It does not send commands or claim call/message/battery notification support until the console protocol is verified.", color = Muted, fontSize = 10.sp)
    }
}

private val bikeSpecs = listOf(
    "Model" to "Hero Xtreme 125R",
    "Colour" to "Stallion Black",
    "Model year" to "2024",
    "Engine" to "124.7 cc, air-cooled, single cylinder",
    "Max power" to "11.4 hp",
    "Max torque" to "10.5 Nm @ 6,000 rpm",
    "Gearbox" to "5-speed",
    "Mileage (claimed)" to "66 km/l",
    "Fuel tank" to "10 litres",
    "Kerb weight" to "136 kg",
    "Seat height" to "794 mm",
    "Wheelbase" to "1,319 mm"
)

@Composable
fun GarageScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("garage", Context.MODE_PRIVATE) }
    val care = remember { context.getSharedPreferences("care", Context.MODE_PRIVATE) }
    var regNo by remember { mutableStateOf(prefs.getString("reg", "") ?: "") }
    var odo by remember { mutableStateOf(prefs.getString("odo", "") ?: "") }
    var oilNote by remember { mutableStateOf(prefs.getString("oil", "") ?: "") }
    var chainNote by remember { mutableStateOf(prefs.getString("chain", "") ?: "") }
    var dialog by remember { mutableStateOf<String?>(null) }
    val puc = care.getLong("puc", NO_DATE)
    val insurance = care.getLong("insurance", NO_DATE)

    LazyColumn(modifier.fillMaxSize().padding(horizontal = 20.dp), contentPadding = PaddingValues(vertical = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { ScreenTitle("MY GARAGE", "Your bike · stored only on this phone") }
        item { InfoCard("Hero Xtreme 125R", "2024 · Stallion Black", Icons.Filled.TwoWheeler) }
        item { SectionLabel("MY BIKE") }
        item { ReminderCard("Registration number", regNo.ifBlank { "Not set" }, Icons.Filled.Badge) { dialog = "reg" } }
        item { ReminderCard("Odometer", if (odo.isBlank()) "Not set · enter it yourself" else "$odo km", Icons.Filled.Speed) { dialog = "odo" } }
        item { SectionLabel("DOCUMENTS") }
        item { InfoCard("PUC certificate", if (puc == NO_DATE) "Not set · add it in Bike care" else LocalDate.ofEpochDay(puc).format(dateFmt) + " · " + expiryText(puc), Icons.Filled.Eco) }
        item { InfoCard("Insurance", if (insurance == NO_DATE) "Not set · add it in Bike care" else LocalDate.ofEpochDay(insurance).format(dateFmt) + " · " + expiryText(insurance), Icons.Filled.VerifiedUser) }
        item { SectionLabel("SPECIFICATIONS") }
        item {
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(15.dp)).background(Panel).border(1.dp, Color(0xFF263442), RoundedCornerShape(15.dp)).padding(horizontal = 15.dp, vertical = 9.dp)) {
                bikeSpecs.forEach { (label, value) ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.Top) {
                        Text(label, color = Muted, fontSize = 11.sp, modifier = Modifier.weight(0.42f))
                        Text(value, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.End, modifier = Modifier.weight(0.58f))
                    }
                }
            }
        }
        item { SectionLabel("REMINDERS") }
        item { ReminderCard("Engine oil reminder", oilNote.ifBlank { "Not set" }) { dialog = "oil" } }
        item { ReminderCard("Chain care reminder", chainNote.ifBlank { "Not set" }) { dialog = "chain" } }
        item { Text("Specifications are the manufacturer's claimed figures and may vary by variant. Odometer and reminders are entered by you, not read from the bike.", color = Muted, fontSize = 10.sp) }
    }

    dialog?.let { key ->
        var value by remember(key) { mutableStateOf(when (key) { "oil" -> oilNote; "chain" -> chainNote; "reg" -> regNo; else -> odo }) }
        val title = when (key) { "oil" -> "Engine oil reminder"; "chain" -> "Chain care reminder"; "reg" -> "Registration number"; else -> "Odometer (km)" }
        AlertDialog(
            onDismissRequest = { dialog = null },
            title = { Text(title) },
            text = {
                OutlinedTextField(
                    value = value,
                    onValueChange = { value = if (key == "odo") it.filter { c -> c.isDigit() } else it },
                    label = { Text(if (key == "odo") "Kilometres" else "Value") },
                    singleLine = true,
                    keyboardOptions = if (key == "odo") KeyboardOptions(keyboardType = KeyboardType.Number) else KeyboardOptions.Default
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val v = if (key == "reg") value.trim().uppercase() else value.trim()
                    when (key) { "oil" -> oilNote = v; "chain" -> chainNote = v; "reg" -> regNo = v; else -> odo = v }
                    prefs.edit().putString(key, v).apply()
                    dialog = null
                }) { Text("SAVE") }
            },
            dismissButton = { TextButton(onClick = { dialog = null }) { Text("CANCEL") } }
        )
    }
}

@Composable
fun SectionLabel(text: String) {
    Text(text, color = Color.White, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp, fontSize = 12.sp)
}

@Composable
fun ReminderCard(title: String, note: String, icon: ImageVector = Icons.Filled.Event, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(15.dp)).background(Panel).border(1.dp, Color(0xFF263442), RoundedCornerShape(15.dp)).clickable { onClick() }.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = Cyan); Spacer(Modifier.width(12.dp)); Column(Modifier.weight(1f)) { Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp); Text(note, color = Muted, fontSize = 11.sp) }; Icon(Icons.Filled.Edit, null, tint = Muted)
    }
}

// ---------- Bike care: PUC, insurance and checklist ----------

private const val NO_DATE = Long.MIN_VALUE
private val dateFmt: DateTimeFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH)

private val careItems = listOf(
    "Check tyre pressure and tread",
    "Inspect chain slack and lubrication",
    "Check lights, horn and indicators",
    "Check brake feel and fluid",
    "Check engine oil level as specified in the owner's manual",
    "Check fuel level",
    "Check battery and wiring connections",
    "Check mirrors, number plate and fasteners"
)

private fun daysLeft(epochDay: Long): Long = ChronoUnit.DAYS.between(LocalDate.now(), LocalDate.ofEpochDay(epochDay))

private fun expiryText(epochDay: Long): String {
    val d = daysLeft(epochDay)
    return when {
        d < 0L -> { val n = -d; "Expired $n " + (if (n == 1L) "day" else "days") + " ago" }
        d == 0L -> "Expires today"
        d == 1L -> "Expires tomorrow"
        else -> "$d days left"
    }
}

private fun expiryColor(epochDay: Long): Color {
    val d = daysLeft(epochDay)
    return when { d <= 0L -> Red; d <= 30L -> Color(0xFFFFB020); else -> Cyan }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickDialog(initialEpochDay: Long, onDismiss: () -> Unit, onPick: (Long) -> Unit) {
    val start = if (initialEpochDay == NO_DATE) LocalDate.now().toEpochDay() else initialEpochDay
    val state = rememberDatePickerState(initialSelectedDateMillis = start * 86_400_000L)
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = { TextButton(onClick = { state.selectedDateMillis?.let { onPick(it / 86_400_000L) }; onDismiss() }) { Text("OK") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("CANCEL") } }
    ) { DatePicker(state = state) }
}

@Composable
fun DocCard(title: String, epochDay: Long, icon: ImageVector, onClick: () -> Unit) {
    val isSet = epochDay != NO_DATE
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(15.dp)).background(Panel).border(1.dp, Color(0xFF263442), RoundedCornerShape(15.dp)).clickable { onClick() }.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = Cyan); Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Text(if (isSet) LocalDate.ofEpochDay(epochDay).format(dateFmt) else "Tap to set expiry date", color = Muted, fontSize = 11.sp)
        }
        if (isSet) Text(expiryText(epochDay), color = expiryColor(epochDay), fontWeight = FontWeight.Bold, fontSize = 11.sp) else Icon(Icons.Filled.Edit, null, tint = Muted)
    }
}

@Composable
fun BikeCareScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("care", Context.MODE_PRIVATE) }
    var puc by remember { mutableLongStateOf(prefs.getLong("puc", NO_DATE)) }
    var insurance by remember { mutableLongStateOf(prefs.getLong("insurance", NO_DATE)) }
    var checked by remember { mutableStateOf<Set<String>>(prefs.getStringSet("checked", emptySet()) ?: emptySet()) }
    var picking by remember { mutableStateOf<String?>(null) }

    LazyColumn(modifier.fillMaxSize().padding(horizontal = 20.dp), contentPadding = PaddingValues(vertical = 20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { ScreenTitle("BIKE CARE", "Documents and a quick checklist for your Xtreme 125R") }
        item { Spacer(Modifier.height(4.dp)); SectionLabel("DOCUMENTS") }
        item { DocCard("PUC certificate expiry", puc, Icons.Filled.Eco) { picking = "puc" } }
        item { DocCard("Insurance expiry", insurance, Icons.Filled.VerifiedUser) { picking = "insurance" } }
        item {
            Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    SectionLabel("CHECKLIST")
                    Text("${checked.size} of ${careItems.size} done", color = Muted, fontSize = 11.sp)
                }
                TextButton(onClick = { checked = emptySet(); prefs.edit().remove("checked").apply() }) { Text("RESET", color = Red, fontSize = 11.sp) }
            }
        }
        items(careItems.size) { i ->
            val id = i.toString()
            val done = id in checked
            val toggle = {
                val n = if (done) checked - id else checked + id
                checked = n
                prefs.edit().putStringSet("checked", n).apply()
            }
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(15.dp)).background(Panel).border(1.dp, Color(0xFF263442), RoundedCornerShape(15.dp)).clickable { toggle() }.padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = done, onCheckedChange = { toggle() }, colors = CheckboxDefaults.colors(checkedColor = Red, uncheckedColor = Muted, checkmarkColor = Color.White))
                Text(careItems[i], color = if (done) Muted else Color.White, fontSize = 12.sp, textDecoration = if (done) TextDecoration.LineThrough else TextDecoration.None, modifier = Modifier.weight(1f).padding(end = 8.dp))
            }
        }
        item { Text("Dates and ticks are stored only on this phone. Colours: cyan is fine, amber is within 30 days, red is expired.", color = Muted, fontSize = 10.sp) }
    }

    picking?.let { which ->
        DatePickDialog(
            initialEpochDay = if (which == "puc") puc else insurance,
            onDismiss = { picking = null },
            onPick = { day ->
                if (which == "puc") puc = day else insurance = day
                prefs.edit().putLong(which, day).apply()
            }
        )
    }
}

@Composable
fun MoreScreen(modifier: Modifier = Modifier, onPage: (String) -> Unit) {
    Column(modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ScreenTitle("MORE", "Ash's Xtreme · Version 1.5")
        ActionInfoCard("Bluetooth & cluster", "Scan and connect to your console", Icons.Filled.Bluetooth) { onPage("Bluetooth") }
        ActionInfoCard("Navigation", "Turn-by-turn directions for two-wheelers", Icons.Filled.Navigation) { onPage("Navigation") }
        ActionInfoCard("Bike care checklist", "PUC, insurance and checklist", Icons.Filled.Favorite) { onPage("Bike care") }
        ActionInfoCard("About", "App details and data behaviour", Icons.Filled.Info) { onPage("About") }
    }
}

@Composable
fun ActionInfoCard(title: String, subtitle: String, icon: ImageVector, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(15.dp)).background(Panel).border(1.dp, Color(0xFF263442), RoundedCornerShape(15.dp)).clickable { onClick() }.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = Cyan); Spacer(Modifier.width(12.dp)); Column(Modifier.weight(1f)) { Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp); Text(subtitle, color = Muted, fontSize = 10.sp) }; Icon(Icons.Filled.ChevronRight, null, tint = Muted)
    }
}

@Composable
fun SimpleDetailScreen(modifier: Modifier = Modifier, title: String, subtitle: String, items: List<String>) {
    Column(modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ScreenTitle(title, subtitle)
        items.forEach { InfoCard(it, "", Icons.Filled.CheckCircle) }
    }
}

@Composable
fun InfoCard(title: String, subtitle: String, icon: ImageVector) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(15.dp)).background(Panel).border(1.dp, Color(0xFF263442), RoundedCornerShape(15.dp)).padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = Cyan); Spacer(Modifier.width(12.dp)); Column { Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp); if (subtitle.isNotBlank()) Text(subtitle, color = Muted, fontSize = 10.sp) }
    }
}

@Composable
fun ScreenTitle(title: String, subtitle: String) {
    Column { Text(title, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Black, letterSpacing = 1.3.sp); Text(subtitle, color = Muted, fontSize = 11.sp) }
}

private const val MAPS_PACKAGE = "com.google.android.apps.maps"

/** Opens Google Maps in two-wheeler turn-by-turn mode. Falls back to the browser if Maps isn't installed. */
private fun startNavigation(context: Context, destination: String, avoidTolls: Boolean, avoidHighways: Boolean): Boolean {
    val dest = destination.trim()
    if (dest.isEmpty()) return false
    val avoid = buildString { if (avoidTolls) append('t'); if (avoidHighways) append('h') }
    val q = Uri.encode(dest)
    val navUri = Uri.parse("google.navigation:q=$q&mode=l" + (if (avoid.isNotEmpty()) "&avoid=$avoid" else ""))
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, navUri).setPackage(MAPS_PACKAGE))
        return true
    } catch (_: ActivityNotFoundException) { }
    val webUri = Uri.parse("https://www.google.com/maps/dir/?api=1&destination=$q&travelmode=two-wheeler&dir_action=navigate")
    return try { context.startActivity(Intent(Intent.ACTION_VIEW, webUri)); true } catch (_: Exception) { false }
}

@Composable
fun NavigationScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("nav", Context.MODE_PRIVATE) }
    var destination by rememberSaveable { mutableStateOf("") }
    var avoidTolls by rememberSaveable { mutableStateOf(false) }
    var avoidHighways by rememberSaveable { mutableStateOf(false) }
    var home by remember { mutableStateOf(prefs.getString("home", "") ?: "") }
    var work by remember { mutableStateOf(prefs.getString("work", "") ?: "") }
    var recents by remember { mutableStateOf((prefs.getString("recents", "") ?: "").split("\n").filter { it.isNotBlank() }) }
    var error by remember { mutableStateOf<String?>(null) }
    var editing by remember { mutableStateOf<String?>(null) }

    fun go(place: String) {
        val p = place.trim()
        if (p.isEmpty()) { error = "Enter a destination first."; return }
        if (startNavigation(context, p, avoidTolls, avoidHighways)) {
            error = null
            val updated = (listOf(p) + recents.filterNot { it.equals(p, ignoreCase = true) }).take(5)
            recents = updated
            prefs.edit().putString("recents", updated.joinToString("\n")).apply()
        } else error = "Couldn't open a maps app. Install Google Maps and try again."
    }

    LazyColumn(modifier.fillMaxSize().padding(horizontal = 20.dp), contentPadding = PaddingValues(vertical = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { ScreenTitle("NAVIGATION", "Turn-by-turn in Google Maps · two-wheeler mode") }
        item {
            OutlinedTextField(
                value = destination, onValueChange = { destination = it }, label = { Text("Where to?") }, singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                keyboardActions = KeyboardActions(onGo = { go(destination) })
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = avoidTolls, onClick = { avoidTolls = !avoidTolls }, label = { Text("Avoid tolls") })
                FilterChip(selected = avoidHighways, onClick = { avoidHighways = !avoidHighways }, label = { Text("Avoid highways") })
            }
        }
        item {
            Button(onClick = { go(destination) }, modifier = Modifier.fillMaxWidth().height(54.dp), colors = ButtonDefaults.buttonColors(containerColor = Red)) {
                Icon(Icons.Filled.Navigation, null); Spacer(Modifier.width(8.dp)); Text("START NAVIGATION")
            }
        }
        error?.let { msg -> item { Text(msg, color = Red, fontSize = 11.sp) } }
        item { Text("SAVED PLACES", color = Color.White, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp, fontSize = 12.sp) }
        item { PlaceRow("Home", home.ifBlank { "Tap to set your home address" }, Icons.Filled.Home, onClick = { if (home.isBlank()) editing = "home" else go(home) }, onEdit = { editing = "home" }) }
        item { PlaceRow("Work", work.ifBlank { "Tap to set your work address" }, Icons.Filled.Work, onClick = { if (work.isBlank()) editing = "work" else go(work) }, onEdit = { editing = "work" }) }
        if (recents.isNotEmpty()) {
            item { Text("RECENT", color = Color.White, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp, fontSize = 12.sp) }
            items(recents) { place -> PlaceRow(place, "", Icons.Filled.History, onClick = { destination = place; go(place) }, onEdit = null) }
        }
        item { Text("Navigation opens in Google Maps using its two-wheeler mode. Saved places and recent destinations are stored only on this phone.", color = Muted, fontSize = 10.sp) }
    }

    editing?.let { key ->
        var value by remember(key) { mutableStateOf(if (key == "home") home else work) }
        AlertDialog(
            onDismissRequest = { editing = null },
            title = { Text(if (key == "home") "Home address" else "Work address") },
            text = { OutlinedTextField(value = value, onValueChange = { value = it }, label = { Text("Address or place name") }, singleLine = true) },
            confirmButton = {
                TextButton(onClick = {
                    val v = value.trim()
                    if (key == "home") home = v else work = v
                    prefs.edit().putString(key, v).apply()
                    editing = null
                }) { Text("SAVE") }
            },
            dismissButton = { TextButton(onClick = { editing = null }) { Text("CANCEL") } }
        )
    }
}

@Composable
fun PlaceRow(title: String, subtitle: String, icon: ImageVector, onClick: () -> Unit, onEdit: (() -> Unit)?) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(15.dp)).background(Panel).border(1.dp, Color(0xFF263442), RoundedCornerShape(15.dp)).clickable { onClick() }.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = Cyan); Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            if (subtitle.isNotBlank()) Text(subtitle, color = Muted, fontSize = 11.sp)
        }
        if (onEdit != null) IconButton(onClick = onEdit) { Icon(Icons.Filled.Edit, "Edit", tint = Muted) }
    }
}
