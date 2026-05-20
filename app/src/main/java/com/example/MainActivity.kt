package com.example

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.database.DeviceEntity
import com.example.data.database.FileEntity
import com.example.data.database.LogEntity
import com.example.ui.theme.*
import com.example.ui.viewmodel.*
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MainScreen()
            }
        }
    }
}

@Composable
fun MainScreen(viewModel: SecureViewModel = viewModel()) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = when (viewModel.currentScreen) {
            ScreenState.CALCULATOR -> Color(0xFF1C1C1E)
            ScreenState.CONTROL_ROOM -> CyberBlack
            ScreenState.SECURITY_SETTINGS -> DeepBlueVoid
        }
    ) {
        Crossfade(
            targetState = viewModel.currentScreen,
            animationSpec = tween(400, easing = LinearEasing),
            label = "ScreenTransition"
        ) { screen ->
            when (screen) {
                ScreenState.CALCULATOR -> CalculatorScreen(viewModel)
                ScreenState.CONTROL_ROOM -> ControlRoomScreen(viewModel)
                ScreenState.SECURITY_SETTINGS -> SecuritySettingsScreen(viewModel)
            }
        }
    }
}

// ==========================================
// 1. CALCULATOR SCREEN (CAMOUFLAGE)
// ==========================================
@Composable
fun CalculatorScreen(viewModel: SecureViewModel) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .background(Color(0xFF101012))
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Uncompromising Display Area
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1.2f)
                    .padding(8.dp),
                contentAlignment = Alignment.BottomEnd
            ) {
                Column(
                    horizontalAlignment = Alignment.End,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = viewModel.calcDisplay.ifEmpty { "0" },
                        fontSize = 48.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Light,
                        textAlign = TextAlign.End,
                        maxLines = 2,
                        minLines = 1,
                        lineHeight = 54.sp,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("calculator_display")
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    if (viewModel.calcResult.isNotEmpty()) {
                        Text(
                            text = viewModel.calcResult,
                            fontSize = 32.sp,
                            color = Color.Gray,
                            fontWeight = FontWeight.Normal,
                            textAlign = TextAlign.End,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("calculator_result")
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Standard calculator layout: 4 columns, 5 rows
            val buttons = listOf(
                listOf("C", "DEL", "%", "÷"),
                listOf("7", "8", "9", "×"),
                listOf("4", "5", "6", "-"),
                listOf("1", "2", "3", "+"),
                listOf("0", ".", "=")
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(3f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                buttons.forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        row.forEach { buttonLabel ->
                            val buttonWeight = if (buttonLabel == "0") 2f else 1f
                            val isOperator = buttonLabel in listOf("÷", "×", "-", "+", "=")
                            val isUtility = buttonLabel in listOf("C", "DEL", "%")
                            val btnBg = when {
                                isOperator -> Color(0xFFFF9500)
                                isUtility -> Color(0xFFA5A5A5)
                                else -> Color(0xFF333333)
                            }
                            val btnTint = when {
                                isUtility -> Color.Black
                                else -> Color.White
                            }

                            Box(
                                modifier = Modifier
                                    .weight(buttonWeight)
                                    .aspectRatio(if (buttonLabel == "0") 2f else 1f)
                                    .clip(RoundedCornerShape(50))
                                    .background(btnBg)
                                    .clickable { viewModel.onCalculatorKey(buttonLabel) }
                                    .testTag("calc_btn_$buttonLabel"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = buttonLabel,
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = btnTint
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 2. CONTROL ROOM SCREEN (NEON GREEN SCI-FI)
// ==========================================
@Composable
fun ControlRoomScreen(viewModel: SecureViewModel) {
    var activeTab by remember { mutableStateOf(0) }
    val tabs = listOf("الأجهزة", "الملفات", "أوامر Terminal", "التعقب GPS", "رمز QR")

    Scaffold(
        containerColor = CyberBlack,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CyberGrey)
                    .drawBehind {
                        // Hacker Grid Background Effect on top block
                        drawLine(
                            color = CyberGreen.copy(alpha = 0.15f),
                            start = Offset(0f, size.height),
                            end = Offset(size.width, size.height),
                            strokeWidth = 2.dp.toPx()
                        )
                    }
                    .statusBarsPadding()
                    .padding(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "SECURE HUB // غرفة التحكم",
                            color = CyberGreen,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.testTag("control_room_title")
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(CyberGreen)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "حالة الاتصال: معبر عالي التشفير",
                                color = CyberGreen.copy(alpha = 0.7f),
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }

                    // Emergency Panic Button
                    Button(
                        onClick = { viewModel.triggerEmergency() },
                        colors = ButtonDefaults.buttonColors(containerColor = AccentRed),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        modifier = Modifier
                            .height(40.dp)
                            .testTag("emergency_panic_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "تمويه فوري / إغلاق الغرفة",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "PANIC",
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Connection mode selectors
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ProtocolBadge(
                        label = "شبكة السحاب البعيدة [SYR <-> DE]",
                        active = viewModel.connectionProtocol == ConnectionProtocol.CLOUD,
                        onClick = { viewModel.setProtocol(ConnectionProtocol.CLOUD) },
                        modifier = Modifier.weight(1f)
                    )
                    ProtocolBadge(
                        label = "اتصال مباشر [WiFi / RF]",
                        active = viewModel.connectionProtocol == ConnectionProtocol.LOCAL,
                        onClick = { viewModel.setProtocol(ConnectionProtocol.LOCAL) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        bottomBar = {
            ScrollableTabRow(
                selectedTabIndex = activeTab,
                containerColor = CyberGrey,
                contentColor = CyberGreen,
                edgePadding = 8.dp,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[activeTab]),
                        color = CyberGreen
                    )
                },
                modifier = Modifier
                    .navigationBarsPadding()
                    .testTag("control_room_tab_bar")
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = activeTab == index,
                        onClick = { activeTab = index },
                        text = {
                            Text(
                                text = title,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                color = if (activeTab == index) CyberGreen else CyberGreen.copy(alpha = 0.5f)
                            )
                        },
                        modifier = Modifier.testTag("tab_$index")
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .drawBehind {
                    // Futuristic Cyber Hex Grid Matrix Simulation
                    val sizeX = 40.dp.toPx()
                    val sizeY = 40.dp.toPx()
                    for (x in 0..size.width.toInt() step sizeX.toInt()) {
                        drawLine(
                            color = CyberGreen.copy(alpha = 0.05f),
                            start = Offset(x.toFloat(), 0f),
                            end = Offset(x.toFloat(), size.height),
                            strokeWidth = 1f
                        )
                    }
                    for (y in 0..size.height.toInt() step sizeY.toInt()) {
                        drawLine(
                            color = CyberGreen.copy(alpha = 0.05f),
                            start = Offset(0f, y.toFloat()),
                            end = Offset(size.width, y.toFloat()),
                            strokeWidth = 1f
                        )
                    }
                }
                .padding(16.dp)
        ) {
            when (activeTab) {
                0 -> DevicesManagerTab(viewModel)
                1 -> FileManagerTab(viewModel)
                2 -> TerminalTab(viewModel)
                3 -> GpsTrackerTab(viewModel)
                4 -> QrTransferTab(viewModel)
            }
        }
    }
}

@Composable
fun ProtocolBadge(label: String, active: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(if (active) CyberGreenDark else Color(0xFF121C15))
            .border(
                1.dp,
                if (active) CyberGreen else CyberGreen.copy(alpha = 0.2f),
                RoundedCornerShape(6.dp)
            )
            .clickable { onClick() }
            .padding(6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = if (active) CyberGreen else CyberGreen.copy(alpha = 0.6f),
            fontFamily = FontFamily.Monospace,
            textAlign = TextAlign.Center
        )
    }
}

// ==========================================
// CONTROL ROOM TABS IMPLEMENTATION
// ==========================================

// TAB 0: DEVICES MANAGER
@Composable
fun DevicesManagerTab(viewModel: SecureViewModel) {
    val devices by viewModel.devices.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "📡 الأجهزة المتصلة المرخصة:",
            color = CyberGreen,
            fontFamily = FontFamily.Monospace,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1.5f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(devices, key = { it.id }) { device ->
                val isSelected = viewModel.selectedDevice?.id == device.id
                DeviceItemCard(
                    device = device,
                    isSelected = isSelected,
                    onClick = { viewModel.selectedDevice = device }
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Actions panel for selected device
        viewModel.selectedDevice?.let { device ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(CyberGrey)
                    .border(1.dp, CyberGreen.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                    .padding(14.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "التحكم في: ${device.name}",
                            color = CyberGreen,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (device.status == "Online") CyberGreenDark else Color(0xFF331111))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "ID: ${device.id}",
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                color = if (device.status == "Online") CyberGreen else AccentRed
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "الموقع الحالي: ${device.location}",
                        color = Color.LightGray,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = "البطارية: ${device.batteryPercent}% (${device.type})",
                        color = Color.Gray,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Deploy commands row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CommandActionButton(
                            label = "PING",
                            icon = Icons.Default.NetworkPing,
                            active = viewModel.devicePulseActive,
                            onClick = { scope.launch { viewModel.sendDeviceCommand("PING") } },
                            modifier = Modifier.weight(1f)
                        )
                        CommandActionButton(
                            label = "LOCK",
                            icon = Icons.Default.LockOpen,
                            active = viewModel.deviceLockActive,
                            onClick = { scope.launch { viewModel.sendDeviceCommand("LOCK") } },
                            modifier = Modifier.weight(1f)
                        )
                        CommandActionButton(
                            label = "HAP VIB",
                            icon = Icons.Default.Vibration,
                            active = viewModel.deviceVibrateActive,
                            onClick = { scope.launch { viewModel.sendDeviceCommand("VIBRATE") } },
                            modifier = Modifier.weight(1f)
                        )
                        CommandActionButton(
                            label = "REFRESH GPS",
                            icon = Icons.Default.MyLocation,
                            active = false,
                            onClick = { scope.launch { viewModel.sendDeviceCommand("UP_LOC") } },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DeviceItemCard(
    device: DeviceEntity,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "Pulse")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "Alpha"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(if (isSelected) Color(0xFF0F2B18) else CyberGrey)
            .border(
                1.dp,
                if (isSelected) CyberGreen else CyberGreen.copy(alpha = 0.15f),
                RoundedCornerShape(8.dp)
            )
            .clickable { onClick() }
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                val icon = when (device.type) {
                    "PC" -> Icons.Default.Computer
                    "Phone" -> Icons.Default.Smartphone
                    "Tablet" -> Icons.Default.TabletAndroid
                    else -> Icons.Default.Dns
                }
                Icon(
                    imageVector = icon,
                    contentDescription = device.type,
                    tint = if (device.status == "Online") CyberGreen else Color.Gray,
                    modifier = Modifier.size(28.dp)
                )

                Spacer(modifier = Modifier.width(10.dp))

                Column {
                    Text(
                        text = device.name,
                        color = if (device.status == "Online") Color.White else Color.Gray,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = "Battery: ${device.batteryPercent}%  |  Type: ${device.type}",
                        color = Color.LightGray.copy(alpha = 0.6f),
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (device.status == "Online") "ONLINE" else "OFFLINE",
                    color = if (device.status == "Online") CyberGreen else AccentRed,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.drawBehind {
                        if (device.status == "Online") {
                            drawCircle(
                                color = CyberGreen.copy(alpha = alpha * 0.4f),
                                radius = 24f,
                                style = Stroke(width = 2f)
                            )
                        }
                    }
                )
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(if (device.status == "Online") CyberGreen else AccentRed)
                )
            }
        }
    }
}

@Composable
fun CommandActionButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(if (active) CyberGreen else Color(0xFF141F17))
            .border(1.dp, CyberGreen.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
            .clickable { onClick() }
            .padding(vertical = 8.dp, horizontal = 4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (active) CyberBlack else CyberGreen,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            color = if (active) CyberBlack else CyberGreen,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            textAlign = TextAlign.Center
        )
    }
}

// TAB 1: FILE MANAGER
@Composable
fun FileManagerTab(viewModel: SecureViewModel) {
    val files by viewModel.files.collectAsStateWithLifecycle()
    var inputFileName by remember { mutableStateOf("") }
    val selectedDevice = viewModel.selectedDevice

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "📂 مستودع الملفات المُشفر:",
                color = CyberGreen,
                fontFamily = FontFamily.Monospace,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )

            // Button to pre-generate simulation payload inside the database
            Button(
                onClick = {
                    if (inputFileName.isNotBlank()) {
                        viewModel.addLocalFile(inputFileName)
                        inputFileName = ""
                    } else {
                        viewModel.addLocalFile("local_trace_" + (100..999).random() + ".log")
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = CyberGreenDark),
                shape = RoundedCornerShape(6.dp),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                modifier = Modifier.height(30.dp)
            ) {
                Text(
                    text = "أضف ملف محلي",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    color = CyberGreen
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Inline payload generator input
        TextField(
            value = inputFileName,
            onValueChange = { inputFileName = it },
            placeholder = {
                Text(
                    "اسم الملف (مثال: secret_keys.txt)",
                    color = CyberGreen.copy(alpha = 0.4f),
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace
                )
            },
            colors = TextFieldDefaults.colors(
                focusedContainerColor = CyberGrey,
                unfocusedContainerColor = CyberGrey,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.LightGray,
                focusedIndicatorColor = CyberGreen,
                unfocusedIndicatorColor = CyberGreen.copy(alpha = 0.2f)
            ),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 10.dp)
                .border(1.dp, CyberGreen.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                .testTag("file_input_field")
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(files, key = { it.id }) { file ->
                FileItemCard(
                    file = file,
                    onDelete = { viewModel.deleteFile(file) },
                    onEncrypt = { viewModel.encryptFile(file) },
                    onZip = { viewModel.zipFile(file) },
                    onDownload = { viewModel.downloadRemoteFile(file) }
                )
            }
        }
    }
}

@Composable
fun FileItemCard(
    file: FileEntity,
    onDelete: () -> Unit,
    onEncrypt: () -> Unit,
    onZip: () -> Unit,
    onDownload: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(CyberGrey)
            .border(1.dp, CyberGreen.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
            .padding(10.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val fileIcon = when {
                        file.isZip -> Icons.Default.Folder
                        file.isEncrypted -> Icons.Default.VpnKey
                        else -> Icons.Default.InsertDriveFile
                    }
                    Icon(
                        imageVector = fileIcon,
                        contentDescription = "File icon",
                        tint = if (file.isEncrypted) CyberLime else CyberGreen,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = file.name,
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "الحافظة: ${file.path} | الحجم: ${file.size}",
                            color = Color.Gray,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (file.sourceDevice == "Local") CyberGreenDark else Color(0xFF1E152B))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = if (file.sourceDevice == "Local") "مُخزّن محلي" else "عن بُعد",
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace,
                        color = if (file.sourceDevice == "Local") CyberGreen else Color(0xFFB580F6)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // File operations buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // If remote file, allow "download"
                if (file.sourceDevice != "Local") {
                    FileActionButton(
                        label = "سحب للجهاز",
                        icon = Icons.Default.Download,
                        onClick = onDownload,
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    FileActionButton(
                        label = if (file.isEncrypted) "فك التشفير" else "تشفير AES",
                        icon = if (file.isEncrypted) Icons.Default.LockOpen else Icons.Default.Lock,
                        onClick = onEncrypt,
                        modifier = Modifier.weight(1f)
                    )

                    if (!file.isZip) {
                        FileActionButton(
                            label = "ضغط ZIP",
                            icon = Icons.Default.Compress,
                            onClick = onZip,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Delete payload
                FileActionButton(
                    label = "حذف السجل",
                    icon = Icons.Default.Delete,
                    onClick = onDelete,
                    tint = AccentRed,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun FileActionButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    tint: Color = CyberGreen,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(Color(0xFF111E16))
            .border(1.dp, tint.copy(alpha = 0.25f), RoundedCornerShape(4.dp))
            .clickable { onClick() }
            .padding(vertical = 5.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(12.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                color = tint,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}

// TAB 2: TECH TERMINAL (GREEN GREEN MONOSPACE)
@Composable
fun TerminalTab(viewModel: SecureViewModel) {
    val logs by viewModel.terminalConsole.collectAsStateWithLifecycle()
    val scrollState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    // AutoScroll to bottom of terminal when logs expand
    LaunchedEffect(logs.size) {
        if (logs.isNotEmpty()) {
            scrollState.animateScrollToItem(logs.size - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF030704))
            .border(1.dp, CyberGreen.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
            .padding(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "⌨️ TERMINAL CONSOLE",
                color = CyberGreen,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )

            Text(
                text = "CLEAR BUFFER",
                color = AccentRed,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier
                    .clickable { viewModel.clearTerminal() }
                    .padding(4.dp)
            )
        }

        Divider(color = CyberGreen.copy(alpha = 0.2f), modifier = Modifier.padding(vertical = 6.dp))

        LazyColumn(
            state = scrollState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items(logs) { line ->
                Text(
                    text = line,
                    color = if (line.startsWith("sh@")) CyberLime else CyberGreen,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    lineHeight = 14.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Input bash executor
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "sh_hub:~$ ",
                color = CyberLime,
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )

            TextField(
                value = viewModel.terminalInput,
                onValueChange = { viewModel.onTerminalInputChanged(it) },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedTextColor = CyberGreen,
                    unfocusedTextColor = CyberGreen,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Go,
                    keyboardType = KeyboardType.Ascii
                ),
                keyboardActions = KeyboardActions(
                    onGo = { viewModel.executeTerminalCommand() }
                ),
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .testTag("terminal_input")
            )

            IconButton(
                onClick = { viewModel.executeTerminalCommand() },
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Send,
                    contentDescription = "Send",
                    tint = CyberGreen,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

// TAB 3: TRIPLE CONSTELLATION GPS TRACKER
@Composable
fun GpsTrackerTab(viewModel: SecureViewModel) {
    val context = LocalContext.current
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            viewModel.updateLocalGps()
        } else {
            Toast.makeText(context, "الرجاء منح الصلاحية لمحاذاة إشارات GPS", Toast.LENGTH_SHORT).show()
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "📍 تعقب إحداثيات GPS",
            color = CyberGreen,
            fontFamily = FontFamily.Monospace,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.Start)
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Virtual Map Canvas Visualizer
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF020904))
                .border(2.dp, CyberGreen.copy(alpha = 0.3f), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val gridGap = 20.dp.toPx()
                for (x in 0..size.width.toInt() step gridGap.toInt()) {
                    drawLine(
                        color = CyberGreen.copy(alpha = 0.08f),
                        start = Offset(x.toFloat(), 0f),
                        end = Offset(x.toFloat(), size.height)
                    )
                }
                for (y in 0..size.height.toInt() step gridGap.toInt()) {
                    drawLine(
                        color = CyberGreen.copy(alpha = 0.08f),
                        start = Offset(0f, y.toFloat()),
                        end = Offset(size.width, y.toFloat())
                    )
                }

                // Cyber compass rings
                drawCircle(
                    color = CyberGreen.copy(alpha = 0.15f),
                    radius = 120f,
                    style = Stroke(width = 2f)
                )

                drawCircle(
                    color = CyberGreen.copy(alpha = 0.25f),
                    radius = 30f,
                    style = Stroke(width = 1f)
                )

                // Sweep radar lines
                drawLine(
                    color = CyberGreen.copy(alpha = 0.2f),
                    start = Offset(size.width / 2, size.height / 2),
                    end = Offset(size.width / 2, 0f),
                    strokeWidth = 3f
                )

                // Pulsing dot at center of target
                drawCircle(
                    color = CyberGreen,
                    radius = 10f
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "TARGET REF",
                    color = CyberLime,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                )
                Text(
                    text = "HUB SYSTEM COORDINATES",
                    color = CyberGreen,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Coordinates status report card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(CyberGrey)
                .border(1.dp, CyberGreen.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                .padding(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("خط العرض (Latitude):", color = Color.Gray, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                    Text(
                        text = viewModel.gpsLatitude?.toString() ?: "غير معين",
                        color = if (viewModel.gpsLatitude != null) CyberGreen else AccentRed,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("خط الطول (Longitude):", color = Color.Gray, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                    Text(
                        text = viewModel.gpsLongitude?.toString() ?: "غير معين",
                        color = if (viewModel.gpsLongitude != null) CyberGreen else AccentRed,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("دقة التبويب (Accuracy):", color = Color.Gray, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                    Text(
                        text = if (viewModel.gpsAccuracy != null) "±${viewModel.gpsAccuracy}m" else "---",
                        color = CyberGreen,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = {
                    val status = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
                    if (status == PackageManager.PERMISSION_GRANTED) {
                        viewModel.updateLocalGps()
                    } else {
                        permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = CyberGreen),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Refresh GPS",
                    tint = CyberBlack
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "تحديث الموقع",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = CyberBlack
                )
            }

            Button(
                onClick = {
                    val lat = viewModel.gpsLatitude ?: 33.5138
                    val lng = viewModel.gpsLongitude ?: 36.2913
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, "Secure Hub Tracker")
                        putExtra(Intent.EXTRA_TEXT, "Secure Hub location logs:\nLat: $lat\nLng: $lng\nAccuracy: ±12m")
                    }
                    context.startActivity(Intent.createChooser(shareIntent, "مشاركة إحداثيات Hub"))
                },
                colors = ButtonDefaults.buttonColors(containerColor = CyberGreenDark),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .border(1.dp, CyberGreen, RoundedCornerShape(50))
            ) {
                Icon(
                    imageVector = Icons.Default.Share,
                    contentDescription = "Share Location",
                    tint = CyberGreen
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "مشاركة الموقع",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = CyberGreen
                )
            }
        }
    }
}

// TAB 4: QR TRANSFER SIMULATOR
@Composable
fun QrTransferTab(viewModel: SecureViewModel) {
    var isInputExpanded by remember { mutableStateOf(false) }
    var userQrText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "📲 ربط سري ونقل بـ QR Code",
            color = CyberGreen,
            fontFamily = FontFamily.Monospace,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.Start)
        )

        Spacer(modifier = Modifier.height(14.dp))

        // HighTech Custom Drawn Vector QR Code Simulator
        Box(
            modifier = Modifier
                .size(160.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White)
                .clickable { isInputExpanded = !isInputExpanded }
                .padding(14.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val boxSize = size.width / 16f
                // We draw simulated QR patterns in standard black blocks
                // Draw 3 corner anchors (standard QR markers)
                fun drawAnchor(x: Float, y: Float) {
                    drawRect(Color.Black, Offset(x, y), androidx.compose.ui.geometry.Size(boxSize * 5, boxSize * 5))
                    drawRect(Color.White, Offset(x + boxSize, y + boxSize), androidx.compose.ui.geometry.Size(boxSize * 3, boxSize * 3))
                    drawRect(Color.Black, Offset(x + boxSize * 2, y + boxSize * 2), androidx.compose.ui.geometry.Size(boxSize, boxSize))
                }

                drawAnchor(0f, 0f) // TOP LEFT
                drawAnchor(size.width - boxSize * 5, 0f) // TOP RIGHT
                drawAnchor(0f, size.height - boxSize * 5) // BOTTOM LEFT

                // Draw random hash-matrix dots based on Content
                val keySeed = viewModel.qrContent.hashCode()
                val random = java.util.Random(keySeed.toLong())

                for (row in 0 until 16) {
                    for (col in 0 until 16) {
                        // Avoid standard corner markers
                        if (row < 5 && col < 5) continue
                        if (row < 5 && col > 10) continue
                        if (row > 10 && col < 5) continue

                        if (random.nextBoolean()) {
                            drawRect(
                                color = Color.Black,
                                topLeft = Offset(col * boxSize, row * boxSize),
                                size = androidx.compose.ui.geometry.Size(boxSize, boxSize)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "المحتوى المرمز: ${viewModel.qrContent}",
            color = Color.LightGray,
            fontSize = 11.sp,
            fontFamily = FontFamily.Monospace,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(14.dp))

        IconButton(
            onClick = { isInputExpanded = !isInputExpanded },
            modifier = Modifier
                .clip(CircleShape)
                .background(CyberGrey)
        ) {
            Icon(
                imageVector = if (isInputExpanded) Icons.Default.ExpandLess else Icons.Default.Edit,
                contentDescription = "تعديل المحتوى المرمز",
                tint = CyberGreen
            )
        }

        if (isInputExpanded) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextField(
                    value = userQrText,
                    onValueChange = { userQrText = it },
                    placeholder = { Text("أدخل رمز الاتصال السحابي المخصص", fontSize = 11.sp, color = Color.Gray) },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = CyberGrey,
                        unfocusedContainerColor = CyberGrey,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.LightGray
                    ),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Button(
                    onClick = {
                        viewModel.updateQrContent(userQrText)
                        userQrText = ""
                        isInputExpanded = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberGreen)
                ) {
                    Text("حفظ", color = CyberBlack, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Simulated Scanner Section
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(CyberGrey)
                .border(1.dp, CyberGreen.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                .padding(14.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "مسح كاميرا QR لاستيراد جهاز",
                    color = CyberGreen,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.height(8.dp))

                if (viewModel.isScanningQr) {
                    // Camera pulsing radar line overlay
                    val scanTransition = rememberInfiniteTransition(label = "RadarSweep")
                    val progress by scanTransition.animateFloat(
                        initialValue = 0f,
                        targetValue = 1f,
                        animationSpec = infiniteRepeatable(tween(2000, easing = LinearEasing), RepeatMode.Restart),
                        label = "RadarProg"
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(80.dp)
                            .background(Color.Black)
                            .border(1.dp, CyberGreen),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val scanY = size.height * progress
                            drawLine(
                                color = CyberGreen,
                                start = Offset(0f, scanY),
                                end = Offset(size.width, scanY),
                                strokeWidth = 5f
                            )
                        }
                        Text(
                            text = "جاري مسح ومعايرة العدسة التلقائية...",
                            color = CyberGreen,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else {
                    Button(
                        onClick = { viewModel.simulateScanQr() },
                        colors = ButtonDefaults.buttonColors(containerColor = CyberGreen),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(imageVector = Icons.Default.QrCodeScanner, contentDescription = "Scan", tint = CyberBlack)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("مسح الآن", color = CyberBlack, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// ==========================================
// 3. SECURITY & PERMISSIONS SETTINGS SCREEN (BLUE CYAN THEME)
// ==========================================
@Composable
fun SecuritySettingsScreen(viewModel: SecureViewModel) {
    val context = LocalContext.current

    val locationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        Toast.makeText(context, if (isGranted) "صلاحية الموقع مقبولة" else "صلاحية الموقع مرفوضة", Toast.LENGTH_SHORT).show()
    }
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        Toast.makeText(context, if (isGranted) "صلاحية الكاميرا مقبولة" else "صلاحية الكاميرا مرفوضة", Toast.LENGTH_SHORT).show()
    }
    val micLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        Toast.makeText(context, if (isGranted) "صلاحية الميكروفون مقبولة" else "صلاحية الميكروفون مرفوضة", Toast.LENGTH_SHORT).show()
    }

    Scaffold(
        containerColor = DeepBlueVoid,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CleanBlueCard)
                    .drawBehind {
                        drawLine(
                            color = DefiantBlue.copy(alpha = 0.2f),
                            start = Offset(0f, size.height),
                            end = Offset(size.width, size.height),
                            strokeWidth = 2.dp.toPx()
                        )
                    }
                    .statusBarsPadding()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "SECURE HUB // إعدادات التدريع",
                        color = DefiantBlue,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.testTag("security_settings_title")
                    )
                    Text(
                        text = "بوابة الرمز: 111200",
                        color = DefiantBlue.copy(alpha = 0.6f),
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }

                // Emergency Panic Button (Critical)
                Button(
                    onClick = { viewModel.triggerEmergency() },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentRed),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    modifier = Modifier
                        .height(40.dp)
                        .testTag("emergency_panic_btn_settings")
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "تمويه فوري / إغلاق الغرفة",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "PANIC",
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .drawBehind {
                    // Futuristic Matrix Grid Simulation Blue
                    val sizeX = 40.dp.toPx()
                    val sizeY = 40.dp.toPx()
                    for (x in 0..size.width.toInt() step sizeX.toInt()) {
                        drawLine(
                            color = DefiantBlue.copy(alpha = 0.05f),
                            start = Offset(x.toFloat(), 0f),
                            end = Offset(x.toFloat(), size.height),
                            strokeWidth = 1f
                        )
                    }
                    for (y in 0..size.height.toInt() step sizeY.toInt()) {
                        drawLine(
                            color = DefiantBlue.copy(alpha = 0.05f),
                            start = Offset(0f, y.toFloat()),
                            end = Offset(size.width, y.toFloat()),
                            strokeWidth = 1f
                        )
                    }
                }
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Section 1: Permission switches
            item {
                Text(
                    text = "⚙️ إدارة الأذونات والصلاحيات المباشرة",
                    color = DefiantBlue,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
                Spacer(modifier = Modifier.height(10.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(CleanBlueCard)
                        .border(1.dp, DefiantBlue.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        PermissionToggleItem(
                            label = "خدمات تعقب الموقع (GPS)",
                            description = "صلاحيات الوصول لإحداثيات الاندماج وربط التعقب",
                            granted = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED,
                            onRequest = { locationLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION) }
                        )
                        PermissionToggleItem(
                            label = "حشوة عدسة الكاميرا (Camera Scanner)",
                            description = "استعمال الكاميرات لمسح رمز QR الخاص بالربط",
                            granted = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED,
                            onRequest = { cameraLauncher.launch(Manifest.permission.CAMERA) }
                        )
                        PermissionToggleItem(
                            label = "التقاط الصوت للمصفوفة (Microphone Audio)",
                            description = "استماع وتشفير مصفوفة الصوت الممنوحة",
                            granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED,
                            onRequest = { micLauncher.launch(Manifest.permission.RECORD_AUDIO) }
                        )
                        PermissionToggleItem(
                            label = "تخزين الملفات والمستندات المشفرة",
                            description = "الكتابة والقراءة بداخل المستودعات التخزينية المباشرة",
                            granted = true, // Normal Room DB has internal sandbox storage permissions natively!
                            onRequest = { Toast.makeText(context, "الوصول الداخلي المباشر مضمون", Toast.LENGTH_SHORT).show() }
                        )
                    }
                }
            }

            // Section 2: Machine Core Hardware Diagnostics
            item {
                Text(
                    text = "🛠️ بطاقة تشخيص الجهاز والمضيف الرئيسي",
                    color = DefiantBlue,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
                Spacer(modifier = Modifier.height(10.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(CleanBlueCard)
                        .border(1.dp, DefiantBlue.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                        .padding(14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        DiagnosticMetricRow("UUID الفريد للمضيف", viewModel.deviceUUID)
                        DiagnosticMetricRow("النظام المشغل", "Android System (Core SDK)")
                        DiagnosticMetricRow("إصدار النواة / API", "API " + android.os.Build.VERSION.SDK_INT + " (v" + viewModel.deviceAndroidVersion + ")")
                        DiagnosticMetricRow("الشركة المصنعة", viewModel.deviceManufacturer)
                        DiagnosticMetricRow("طراز الجهاز الفرعي", viewModel.deviceModel)

                        // Real live local battery reading!
                        val liveBatt = viewModel.getBatteryPercentage()
                        DiagnosticMetricRow("سعة مخزون البطارية الحالي", "$liveBatt% (مشحونة)")
                    }
                }
            }

            // Section 3: OpSec Shield Grade
            item {
                Text(
                    text = "🛡️ مستوى التدريع والحماية المفروض",
                    color = DefiantBlue,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SecurityLevelBadge(
                        label = "LOW",
                        desc = "تشفير محايد",
                        active = viewModel.securityLevel == SecurityLevel.LOW,
                        onClick = { viewModel.setSecurity(SecurityLevel.LOW) },
                        modifier = Modifier.weight(1f)
                    )
                    SecurityLevelBadge(
                        label = "MEDIUM",
                        desc = "حماية قياسية",
                        active = viewModel.securityLevel == SecurityLevel.MEDIUM,
                        onClick = { viewModel.setSecurity(SecurityLevel.MEDIUM) },
                        modifier = Modifier.weight(1f)
                    )
                    SecurityLevelBadge(
                        label = "HIGH",
                        desc = "تدريع عسكري",
                        active = viewModel.securityLevel == SecurityLevel.HIGH,
                        onClick = { viewModel.setSecurity(SecurityLevel.HIGH) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Bottom Lockdown notice
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF131920))
                        .border(1.dp, DefiantBlue.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                        .padding(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(imageVector = Icons.Default.Shield, contentDescription = "Security Status", tint = DefiantBlue, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "بوابة 111200 مشفرة بـ RSA 4096-bit.",
                            color = DefiantBlue.copy(alpha = 0.7f),
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PermissionToggleItem(
    label: String,
    description: String,
    granted: Boolean,
    onRequest: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onRequest() }
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
            Text(
                text = description,
                color = Color.Gray,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace
            )
        }

        Switch(
            checked = granted,
            onCheckedChange = { onRequest() },
            colors = SwitchDefaults.colors(
                checkedThumbColor = DefiantBlue,
                checkedTrackColor = DefiantBlue.copy(alpha = 0.3f),
                uncheckedThumbColor = Color.LightGray,
                uncheckedTrackColor = Color.DarkGray
            ),
            modifier = Modifier.scale(0.85f)
        )
    }
}

@Composable
fun DiagnosticMetricRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = Color.LightGray,
            fontSize = 11.sp,
            fontFamily = FontFamily.Monospace
        )
        Text(
            text = value,
            color = DefiantBlue,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace
        )
    }
}

@Composable
fun SecurityLevelBadge(
    label: String,
    desc: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (active) CleanBlueCard else Color(0xFF07111A))
            .border(
                1.dp,
                if (active) DefiantBlue else DefiantBlue.copy(alpha = 0.15f),
                RoundedCornerShape(8.dp)
            )
            .clickable { onClick() }
            .padding(10.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = label,
                color = if (active) DefiantBlue else Color.Gray,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                fontFamily = FontFamily.Monospace
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = desc,
                color = if (active) DefiantBlue.copy(alpha = 0.7f) else Color.DarkGray,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(text = "Hello $name!", modifier = modifier)
}


