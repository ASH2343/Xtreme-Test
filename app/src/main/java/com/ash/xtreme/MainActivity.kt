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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.compose.ui.layout.ContentScale
import java.util.Locale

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
    BackHandler(enabled = page != "Home") { page = if (page == "Bluetooth" || page == "Bike care" || page == "About") "More" else "Home" }
    MaterialTheme(colorScheme = darkColorScheme(primary = Red, secondary = Cyan, background = Bg, surface = Panel)) {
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
                "Bike care" -> SimpleDetailScreen(Modifier.padding(padding), "BIKE CARE", "A quick checklist for your Xtreme 125R", listOf("Check tyre pressure and tread", "Inspect chain slack and lubrication", "Check lights, horn and indicators", "Check brake feel and fluid", "Check engine oil level as specified in the owner's manual"))
                else -> SimpleDetailScreen(Modifier.padding(padding), "ABOUT ASH'S XTREME", "Version 1.3 · Functional alpha", listOf("Bike: Hero Xtreme 125R · 2024 · Stallion Black", "GPS speed is estimated by your phone, not read from the cluster.", "No ride recording or trip history.", "No Ajjas integration."))
            }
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
    Box(Modifier.fillMaxWidth().height(265.dp).clip(RoundedCornerShape(25.dp)).background(Panel).border(1.dp, Color(0xFF34313A), RoundedCornerShape(25.dp))) {
        Image(painter = painterResource(R.drawable.bike_hero), contentDescription = "Black Hero Xtreme 125R", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        Box(Modifier.fillMaxSize().background(Brush.horizontalGradient(listOf(Color(0xEE080B10), Color(0x99080B10), Color(0x22080B10)))))
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0x33080B10), Color.Transparent, Color(0xDD080B10)))))
        Column(Modifier.align(Alignment.TopStart).padding(18.dp)) {
            Text("YOUR MACHINE", color = Cyan, fontSize = 9.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
            Text("XTREME 125R", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Black)
            Text("2024  /  STALLION BLACK", color = Color(0xFFD0D6DF), fontSize = 9.sp, letterSpacing = 1.sp)
        }
        Column(Modifier.align(Alignment.BottomStart).padding(18.dp)) {
            Text("ASH'S XTREME · V1.3", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
            Text("Ride beyond limits.", color = Color(0xFFD1D8E2), fontSize = 11.sp)
        }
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
        Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Filled.Bluetooth, null, tint = Cyan); Spacer(Modifier.width(10.dp)); Column(Modifier.weight(1f)) { Text("CLUSTER CONNECTION", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp); Text("Tap to scan and connect", color = Muted, fontSize = 10.sp) }; Text("OPEN", color = Cyan, fontSize = 9.sp, fontWeight = FontWeight.Bold) }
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
    var status by remember { mutableStateOf("Not connected") }
    var connectedName by remember { mutableStateOf<String?>(null) }
    var gatt by remember { mutableStateOf<BluetoothGatt?>(null) }
    val services = remember { mutableStateListOf<String>() }
    var error by remember { mutableStateOf<String?>(null) }

    val callback = remember {
        object : BluetoothGattCallback() {
            override fun onConnectionStateChange(g: BluetoothGatt, statusCode: Int, newState: Int) {
                (context as? ComponentActivity)?.runOnUiThread {
                    if (newState == BluetoothProfile.STATE_CONNECTED) { status = "Connected · discovering services"; g.discoverServices() }
                    else { status = if (newState == BluetoothProfile.STATE_DISCONNECTED) "Disconnected" else "Connection state: $newState"; connectedName = null; services.clear(); if (gatt == g) gatt = null; g.close() }
                }
            }
            
override fun onServicesDiscovered(g: BluetoothGatt, statusCode: Int) {
    (context as? ComponentActivity)?.runOnUiThread {
        services.clear()

        if (statusCode == BluetoothGatt.GATT_SUCCESS) {
            var characteristicCount = 0

            g.services.forEach { service ->
                services.add("SERVICE: ${service.uuid}")

                service.characteristics.forEach { characteristic ->
                    characteristicCount++

                    val properties = characteristic.properties
                    val supported = mutableListOf<String>()

                    if (properties and BluetoothGattCharacteristic.PROPERTY_READ != 0)
                        supported.add("READ")

                    if (properties and BluetoothGattCharacteristic.PROPERTY_WRITE != 0)
                        supported.add("WRITE")

                    if (properties and BluetoothGattCharacteristic.PROPERTY_WRITE_NO_RESPONSE != 0)
                        supported.add("WRITE WITHOUT RESPONSE")

                    if (properties and BluetoothGattCharacteristic.PROPERTY_NOTIFY != 0)
                        supported.add("NOTIFY")

                    if (properties and BluetoothGattCharacteristic.PROPERTY_INDICATE != 0)
                        supported.add("INDICATE")

                    services.add(
                        "CHARACTERISTIC: ${characteristic.uuid} | " +
                        (supported.joinToString(", ").ifEmpty { "NO SUPPORTED PROPERTIES" })
                    )
                }
            }

            status = "Connected · ${g.services.size} services · $characteristicCount characteristics"
        } else {
            status = "Connected · service discovery failed (code $statusCode)"
        }
    }
}
        }
    }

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
        if (ok) { status = "Permissions granted · tap Scan again" } else error = "Bluetooth permission denied. Allow Nearby devices in Android settings."
    }
    fun requestOrScan() {
        val needed = if (Build.VERSION.SDK_INT >= 31) arrayOf(Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT) else arrayOf(Manifest.permission.ACCESS_FINE_LOCATION)
        if (needed.any { ContextCompat.checkSelfPermission(context, it) != PackageManager.PERMISSION_GRANTED }) permissionLauncher.launch(needed)
        else {
            if (adapter == null) { error = "This phone does not support Bluetooth."; return }
            if (!adapter.isEnabled) { error = "Turn on Bluetooth in Android quick settings, then scan again."; return }
            devices.clear(); deviceLabels.clear(); error = null
            try { adapter.bluetoothLeScanner?.startScan(scanCallback); scanning = true; status = "Scanning for nearby BLE devices…" } catch (e: SecurityException) { error = "Bluetooth permission missing: ${e.message}" }
        }
    }
    DisposableEffect(Unit) { onDispose { try { adapter?.bluetoothLeScanner?.stopScan(scanCallback) } catch (_: Exception) {}; try { gatt?.close() } catch (_: Exception) {} } }

    Column(modifier.fillMaxSize().padding(18.dp)) {
        ScreenTitle("CLUSTER BLUETOOTH", "BLE discovery · connection test")
        Spacer(Modifier.height(14.dp))
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Filled.Bluetooth, null, tint = Cyan); Spacer(Modifier.width(10.dp)); Column(Modifier.weight(1f)) { Text(status, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp); Text(connectedName ?: "Hero Xtreme 125R console", color = Muted, fontSize = 10.sp) }; if (gatt != null) TextButton(onClick = { try { gatt?.disconnect() } catch (_: SecurityException) {} }) { Text("DISCONNECT", color = Red, fontSize = 9.sp) } }
                Spacer(Modifier.height(12.dp))
                Button(onClick = { if (scanning) stopScan() else requestOrScan() }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = if (scanning) Color(0xFF39414D) else Red)) { Icon(if (scanning) Icons.Filled.Stop else Icons.Filled.Search, null); Spacer(Modifier.width(8.dp)); Text(if (scanning) "STOP SCAN" else "SCAN FOR BIKE") }
                error?.let { Text(it, color = Red, fontSize = 10.sp, modifier = Modifier.padding(top = 8.dp)) }
            }
        }
        Spacer(Modifier.height(14.dp))
        Text("NEARBY DEVICES (${devices.size})", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 1.sp)
        Spacer(Modifier.height(8.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
            if (services.isNotEmpty()) {
                item { Text("DISCOVERED GATT SERVICES", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp) }
                items(services) { Text(it, color = Muted, fontSize = 10.sp) }
            }
            items(devices, key = { it.address }) { device ->
                Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(14.dp)) {
                    Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) { Text(deviceLabels[device.address] ?: "BLE device", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold); Text("Tap Connect to inspect supported GATT services", color = Muted, fontSize = 9.sp) }
                        TextButton(onClick = {
                            stopScan(); error = null
                            try {
                                if (Build.VERSION.SDK_INT >= 31 && ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) { error = "Allow Nearby devices permission first." }
                                else { status = "Connecting…"; connectedName = device.name ?: device.address; gatt?.close(); gatt = device.connectGatt(context, false, callback, BluetoothDevice.TRANSPORT_LE) }
                            } catch (e: SecurityException) { error = "Bluetooth connect permission missing." }
                        }) { Text("CONNECT", color = Cyan, fontSize = 10.sp) }
                    }
                }
            }
        }
        Text("This screen scans and connects, then lists advertised GATT services. It does not send commands or claim call/message/battery notification support until the console protocol is verified.", color = Muted, fontSize = 9.sp)
    }
}

@Composable
fun GarageScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("garage", Context.MODE_PRIVATE) }
    var oilNote by remember { mutableStateOf(prefs.getString("oil", "Not set") ?: "Not set") }
    var chainNote by remember { mutableStateOf(prefs.getString("chain", "Not set") ?: "Not set") }
    var dialog by remember { mutableStateOf<String?>(null) }
    Column(modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ScreenTitle("MY GARAGE", "Local reminders · stored only on this phone")
        InfoCard("Hero Xtreme 125R", "2024 · Stallion Black", Icons.Filled.TwoWheeler)
        ReminderCard("Engine oil reminder", oilNote) { dialog = "oil" }
        ReminderCard("Chain care reminder", chainNote) { dialog = "chain" }
        Text("Set your own reminder note or date. These are personal reminders, not vehicle sensor readings.", color = Muted, fontSize = 10.sp)
    }
    dialog?.let { key ->
        var value by remember(key) { mutableStateOf(if (key == "oil") oilNote else chainNote) }
        AlertDialog(onDismissRequest = { dialog = null }, title = { Text(if (key == "oil") "Engine oil reminder" else "Chain care reminder") }, text = { OutlinedTextField(value = value, onValueChange = { value = it }, label = { Text("Reminder note or date") }, singleLine = true) },
            confirmButton = { TextButton(onClick = { if (key == "oil") { oilNote = value; prefs.edit().putString("oil", value).apply() } else { chainNote = value; prefs.edit().putString("chain", value).apply() }; dialog = null }) { Text("SAVE") } }, dismissButton = { TextButton(onClick = { dialog = null }) { Text("CANCEL") } })
    }
}

@Composable
fun ReminderCard(title: String, note: String, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(15.dp)).background(Panel).border(1.dp, Color(0xFF263442), RoundedCornerShape(15.dp)).clickable { onClick() }.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Filled.Event, null, tint = Cyan); Spacer(Modifier.width(12.dp)); Column(Modifier.weight(1f)) { Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp); Text(note, color = Muted, fontSize = 10.sp) }; Icon(Icons.Filled.Edit, null, tint = Muted)
    }
}

@Composable
fun MoreScreen(modifier: Modifier = Modifier, onPage: (String) -> Unit) {
    Column(modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ScreenTitle("MORE", "Ash's Xtreme · Version 1.3")
        ActionInfoCard("Bluetooth & cluster", "Scan and connect to your console", Icons.Filled.Bluetooth) { onPage("Bluetooth") }
        ActionInfoCard("Navigation", "Turn-by-turn directions for two-wheelers", Icons.Filled.Navigation) { onPage("Navigation") }
        ActionInfoCard("Bike care checklist", "Tyres, chain, brakes and lights", Icons.Filled.Favorite) { onPage("Bike care") }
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
