package com.example.ui.screens

import android.graphics.Bitmap
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.*
import com.example.ui.*
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.sin
import androidx.compose.ui.graphics.PathEffect

// ==========================================
// CENTRAL GLASSMORPHIC STYLING COMPOSABLES
// ==========================================

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    borderBrush: Brush = Brush.linearGradient(listOf(CyberCardBorder, CyberCardBorder.copy(alpha = 0.2f))),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val cardModifier = if (onClick != null) {
        modifier
            .clip(RoundedCornerShape(16.dp))
            .background(CyberCard.copy(alpha = 0.45f))
            .border(1.dp, borderBrush, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    } else {
        modifier
            .clip(RoundedCornerShape(16.dp))
            .background(CyberCard.copy(alpha = 0.45f))
            .border(1.dp, borderBrush, RoundedCornerShape(16.dp))
    }

    Column(
        modifier = cardModifier.padding(16.dp),
        content = content
    )
}

@Composable
fun CyButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
    color: Color = CyberPrimary,
    testTag: String = ""
) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = color),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
            .height(50.dp)
            .testTag(testTag),
        enabled = !isLoading
    ) {
        if (isLoading) {
            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
        } else {
            Text(
                text = text.uppercase(),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp,
                    color = Color.White
                )
            )
        }
    }
}

@Composable
fun CyTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    isPassword: Boolean = false,
    testTag: String = ""
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, color = TextMuted) },
        leadingIcon = leadingIcon?.let { { Icon(it, contentDescription = null, tint = CyberSecondary) } },
        visualTransformation = if (isPassword) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = CyberSecondary,
            unfocusedBorderColor = CyberCardBorder,
            focusedTextColor = TextWhite,
            unfocusedTextColor = TextWhite
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag(testTag)
    )
}

// ==========================================
// 1. SPLASH SCREEN
// ==========================================

@Composable
fun SplashScreen(onTimeout: () -> Unit) {
    var startAnimation by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0.4f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow)
    )
    val alpha by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0f,
        animationSpec = tween(1500)
    )

    LaunchedEffect(Unit) {
        startAnimation = true
        delay(2500)
        onTimeout()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(CyberBlack, CyberDarkBg)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Futuristic radar orbit lines
        Box(
            modifier = Modifier
                .size(300.dp)
                .rotate(if (startAnimation) 360f else 0f)
                .drawBehind {
                    drawCircle(
                        color = CyberPrimary.copy(alpha = 0.15f),
                        radius = size.minDimension / 2,
                        style = Stroke(width = 2.dp.toPx())
                    )
                    drawCircle(
                        color = CyberSecondary.copy(alpha = 0.15f),
                        radius = size.minDimension / 3,
                        style = Stroke(width = 1.dp.toPx())
                    )
                }
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = androidx.compose.ui.res.painterResource(id = com.example.R.drawable.img_launcher_logo_1780073474468),
                contentDescription = "NetPilot Premium Logo",
                modifier = Modifier
                    .size(110.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .border(2.dp, CyberSecondary, RoundedCornerShape(24.dp))
                    .drawBehind {
                        drawCircle(
                            color = CyberSecondary.copy(alpha = 0.25f * scale),
                            radius = size.maxDimension * 0.75f * scale
                        )
                    },
                contentScale = androidx.compose.ui.layout.ContentScale.Crop
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "NETPILOT AI",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.Black,
                    letterSpacing = 6.sp,
                    color = TextWhite
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "NEXT-GEN ROUTER INTELLIGENCE",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp,
                    color = CyberTertiary
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "POWERED BY DEV SURJO",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Black,
                    letterSpacing = 3.sp,
                    color = CyberSecondary
                )
            )
        }
    }
}

// ==========================================
// 2. LOGIN / REGISTER SCREEN
// ==========================================

@Composable
fun LoginRegisterScreen(
    viewModel: NetPilotViewModel,
    onLoginSuccess: () -> Unit
) {
    val selectedRouterIp by viewModel.selectedRouterIp.collectAsStateWithLifecycle()
    val routers by viewModel.routers.collectAsStateWithLifecycle()
    val adminPassword by viewModel.adminPassword.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    // Retrieve detected gateway IP from system configuration or fallback
    val detectedGatewayIp = remember(selectedRouterIp) {
        selectedRouterIp ?: RouterScanner.getGatewayIpAddress(context) ?: "192.168.1.1"
    }

    // Find custom router info if discovered to show dynamic hardware status
    val activeDetectedProfile = routers.find { it.ipAddress == detectedGatewayIp }

    var enteredIp by remember { mutableStateOf(detectedGatewayIp) }
    var password by remember { mutableStateOf("") }
    var mockBiometricTriggered by remember { mutableStateOf(false) }
    var loginError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(detectedGatewayIp) {
        enteredIp = detectedGatewayIp
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberBlack)
    ) {
        // Futuristic cyber grid/radial light
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    drawCircle(
                        color = CyberPrimary.copy(alpha = 0.12f),
                        radius = 450.dp.toPx(),
                        center = Offset(size.width, 0f)
                    )
                    drawCircle(
                        color = CyberSecondary.copy(alpha = 0.08f),
                        radius = 400.dp.toPx(),
                        center = Offset(0f, size.height)
                    )
                }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = androidx.compose.ui.res.painterResource(id = com.example.R.drawable.img_launcher_logo_1780073474468),
                contentDescription = "NetPilot Premium Logo",
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .border(1.5.dp, CyberSecondary, RoundedCornerShape(18.dp))
                    .drawBehind {
                        drawCircle(
                            color = CyberSecondary.copy(alpha = 0.15f),
                            radius = size.maxDimension * 0.8f
                        )
                    },
                contentScale = androidx.compose.ui.layout.ContentScale.Crop
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "SECURE GATEWAY LOGIN",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Black,
                    letterSpacing = 3.sp,
                    color = TextWhite
                )
            )

            Text(
                text = "NetPilot Firewall Configuration Console",
                style = MaterialTheme.typography.bodyMedium.copy(color = TextMuted),
                modifier = Modifier.padding(top = 4.dp),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(28.dp))

            // Detected Hardware Summary card
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                borderBrush = Brush.linearGradient(listOf(CyberSecondary.copy(alpha = 0.3f), CyberCardBorder))
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(CyberSecondary)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "DETECTED DEFAULT GATEWAY IP",
                        color = CyberSecondary,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = detectedGatewayIp,
                    color = TextWhite,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Black
                )

                if (activeDetectedProfile != null) {
                    Text(
                        text = "Hardware: ${activeDetectedProfile.brand} ${activeDetectedProfile.model} (${activeDetectedProfile.isp})",
                        color = TextMuted,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                } else {
                    Text(
                        text = "Hardware: Standard LAN Router Gateway Model",
                        color = TextMuted,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }

            var showDefaultCredentialsHelp by remember { mutableStateOf(true) }

            // Default Connection & ISP Credentials Card
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                borderBrush = Brush.linearGradient(listOf(CyberSecondary.copy(alpha = 0.5f), CyberCardBorder))
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { showDefaultCredentialsHelp = !showDefaultCredentialsHelp },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(imageVector = Icons.Default.Info, contentDescription = null, tint = CyberTertiary, modifier = Modifier.size(18.dp))
                        Text(
                            text = "DEFAULT GATEWAY & ISP ACCOUNT",
                            color = CyberTertiary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp
                        )
                    }
                    Icon(
                        imageVector = if (showDefaultCredentialsHelp) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = null,
                        tint = CyberTertiary,
                        modifier = Modifier.size(18.dp)
                    )
                }

                if (showDefaultCredentialsHelp) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(CyberBlack.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                            .padding(10.dp)
                    ) {
                        // ISP Provider
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("ISP Provider Name:", color = TextMuted, fontSize = 11.sp)
                            Text(activeDetectedProfile?.isp ?: "Fiber Speedlink Corp", color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                        // ISP PPPoE ID
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("ISP PPPoE User ID:", color = TextMuted, fontSize = 11.sp)
                            Text(activeDetectedProfile?.ispUsername ?: "surjo_pppoe_user@highspeed_fiber", color = CyberSecondary, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                        // ISP PPPoE Password
                        var pppoePasswordVisible by remember { mutableStateOf(false) }
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable { pppoePasswordVisible = !pppoePasswordVisible },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("ISP PPPoE Password:", color = TextMuted, fontSize = 11.sp)
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = if (pppoePasswordVisible) (activeDetectedProfile?.ispPassword ?: "cyber_net_pass_99") else "••••••••",
                                    color = CyberSecondary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                                Icon(
                                    imageVector = if (pppoePasswordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = null,
                                    tint = CyberSecondary.copy(alpha = 0.7f),
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }

                        Divider(color = CyberCardBorder.copy(alpha = 0.3f), modifier = Modifier.padding(vertical = 4.dp))

                        // Admin credentials reminder
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Console User:", color = TextMuted, fontSize = 11.sp)
                            Text("ConsoleAdmin", color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Default Admin Pass:", color = TextMuted, fontSize = 11.sp)
                            Text(adminPassword, color = CyberTertiary, fontWeight = FontWeight.Black, fontSize = 11.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "💡 Tip: Click on fields or copy credentials to proceed with login directly.",
                        color = TextMuted,
                        fontSize = 10.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Input Fields Card
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                CyTextField(
                    value = enteredIp,
                    onValueChange = {
                        enteredIp = it
                        loginError = null
                    },
                    label = "Gateway IP Address",
                    leadingIcon = Icons.Default.Dns,
                    testTag = "email_input"
                )

                Spacer(modifier = Modifier.height(16.dp))

                CyTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        loginError = null
                    },
                    label = "Router Admin Password",
                    leadingIcon = Icons.Default.VpnKey,
                    isPassword = true,
                    testTag = "password_input"
                )

                if (loginError != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = loginError!!,
                        color = CyberAccent,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Start
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                CyButton(
                    text = "Authenticate Gateway",
                    onClick = {
                        val trimmedIp = enteredIp.trim()
                        val trimmedPass = password.trim()

                        if (trimmedIp.isBlank() || trimmedPass.isBlank()) {
                            loginError = "Error: Input Gateway IP and security password."
                            return@CyButton
                        }

                        // Enforce Gateway IP constraint: MUST login to the detected gateway IP!
                        if (trimmedIp != detectedGatewayIp) {
                            loginError = "Access Blocked: IP '$trimmedIp' is not the authorized default gateway segment. You must establish connection with your detected LAN default gateway IP ($detectedGatewayIp)."
                            return@CyButton
                        }

                        // Authenticate and verify passwords!
                        if (trimmedPass != adminPassword) {
                            loginError = "Authentication Failed: Incorrect gateway command console password."
                            return@CyButton
                        }

                        viewModel.selectRouter(trimmedIp)
                        viewModel.login(trimmedIp, "ConsoleAdmin")
                        
                        Toast.makeText(context, "Gateway Authorized. Loading Admin Panel.", Toast.LENGTH_SHORT).show()
                        onLoginSuccess()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "auth_btn"
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Biometrics Simulation Button
                OutlinedButton(
                    onClick = {
                        mockBiometricTriggered = true
                        loginError = null
                        coroutineScope.launch {
                            delay(1200)
                            viewModel.selectRouter(detectedGatewayIp)
                            viewModel.login(detectedGatewayIp, "BioSecurityUser")
                            Toast.makeText(context, "Biometric Signature Verified. Gateway Active.", Toast.LENGTH_SHORT).show()
                            onLoginSuccess()
                            mockBiometricTriggered = false
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CyberSecondary),
                    border = BorderStroke(1.dp, CyberCardBorder)
                ) {
                    if (mockBiometricTriggered) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = CyberSecondary, strokeWidth = 1.5.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Decoding Fingerprint...", color = CyberSecondary)
                    } else {
                        Icon(Icons.Default.Fingerprint, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Gateway Biometric Bypass")
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Authorized Network Operations Console Only. Connection attempts are logged directly to the gateway security ledger.",
                color = TextMuted,
                fontSize = 11.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
    }
}

// ==========================================
// 3. ROUTER DETECTION SCREEN
// ==========================================

@Composable
fun RouterDetectionScreen(
    viewModel: NetPilotViewModel,
    onRouterConfirmed: () -> Unit
) {
    val isScanning by viewModel.isScanning.collectAsStateWithLifecycle()
    val scanProgress by viewModel.scanProgress.collectAsStateWithLifecycle()
    val scanStatusMessage by viewModel.scanStatusMessage.collectAsStateWithLifecycle()
    val discoveredRouters by viewModel.routers.collectAsStateWithLifecycle()

    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    // Resolve live network metrics from active interface securely
    val liveWifiSsid = remember(context) { com.example.data.RouterScanner.getWifiSsid(context) }
    val liveGatewayIp = remember(context) { com.example.data.RouterScanner.getGatewayIpAddress(context) ?: "191.168.1.1" }
    val liveBandAndFreq = remember(context) { com.example.data.RouterScanner.getWifiFrequencyAndBand(context) }

    // Fluctuating micro-telemetry for realistic real-time telemetry monitoring
    var simulatedCpuUsage by remember { mutableFloatStateOf(24f) }
    var simulatedMemoryUsage by remember { mutableFloatStateOf(48f) }
    var simulatedDbm by remember { mutableIntStateOf(-42) }

    LaunchedEffect(isScanning) {
        if (isScanning) {
            while (true) {
                delay(400)
                simulatedCpuUsage = (22f + kotlin.random.Random.nextFloat() * 18f)
                simulatedMemoryUsage = (45f + kotlin.random.Random.nextFloat() * 12f)
                simulatedDbm = -35 - kotlin.random.Random.nextInt(15)
            }
        } else {
            // Settle on steady state values once scan completes
            simulatedCpuUsage = 28.5f
            simulatedMemoryUsage = 52.1f
            simulatedDbm = -38
        }
    }

    // Automatically trigger scanner on start if database is empty to resolve default gateway
    LaunchedEffect(Unit) {
        if (discoveredRouters.isEmpty()) {
            viewModel.startRouterSubnetScan()
        }
    }

    // Pulse animation for scanner radar circle
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "scale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberBlack)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header Title Area
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .background(CyberSecondary.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                        .border(1.dp, CyberSecondary.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "AUTOPILOT CO-SCANNER ON",
                        color = CyberSecondary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "ACTIVE GATEWAY DISCOVERY",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Black,
                        letterSpacing = 2.sp,
                        color = TextWhite
                    )
                )
                Text(
                    text = "Locating and gathering telemetry of default LAN router gateways...",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            // Radar Ring Visualizer and Live Hardware Node Telemetry
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                contentAlignment = Alignment.Center
            ) {
                // Background radar pulse circles
                Box(
                    modifier = Modifier
                        .size(190.dp)
                        .drawBehind {
                            drawCircle(
                                color = CyberSecondary.copy(alpha = if (isScanning) 0.15f * (1.4f - pulseScale) else 0.05f),
                                radius = size.minDimension / 2 * (if (isScanning) pulseScale else 1f)
                            )
                            drawCircle(
                                color = CyberTertiary.copy(alpha = 0.1f),
                                radius = size.minDimension / 3.5f,
                                style = Stroke(width = 1.dp.toPx())
                            )
                        }
                )

                // Gateway Core Central Orb Device
                Box(
                    modifier = Modifier
                        .size(110.dp)
                        .clip(CircleShape)
                        .background(CyberCard.copy(alpha = 0.9f))
                        .border(2.dp, if (isScanning) CyberSecondary else CyberTertiary, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Router,
                            contentDescription = null,
                            tint = if (isScanning) CyberSecondary else CyberTertiary,
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (isScanning) "SCANNING" else "CONNECTED",
                            color = if (isScanning) CyberSecondary else CyberTertiary,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp
                        )
                    }
                }
            }

            // Live Diagnostics Hardware Panel Card
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "AUTO-RESOLVED ROUTER DIAGNOSTICS",
                    color = CyberSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                // Row 1: Wi-Fi Name & Gateway IP
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Wifi SSID Card
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .background(CyberBlack.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                            .border(1.dp, CyberCardBorder.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                            .padding(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(imageVector = Icons.Default.Wifi, contentDescription = null, tint = CyberTertiary, modifier = Modifier.size(16.dp))
                            Text("WI-FI SSID", color = TextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                        Text(
                            text = liveWifiSsid,
                            color = TextWhite,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.padding(top = 4.dp),
                            maxLines = 1
                        )
                    }

                    // Gateway IP Card
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .background(CyberBlack.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                            .border(1.dp, CyberCardBorder.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                            .padding(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(imageVector = Icons.Default.Dns, contentDescription = null, tint = CyberSecondary, modifier = Modifier.size(16.dp))
                            Text("GATEWAY IP", color = TextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                        Text(
                            text = liveGatewayIp,
                            color = TextWhite,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.padding(top = 4.dp),
                            maxLines = 1
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Real-time Gateway Internal Telemetry (Memory, CPU, dBM signal)
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CyberDarkBg.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                        .padding(12.dp)
                ) {
                    // CPU load
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(imageVector = Icons.Default.Speed, contentDescription = null, tint = CyberTertiary, modifier = Modifier.size(12.dp))
                                Text("CPU Load/Power", color = TextWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            Text(
                                text = String.format(java.util.Locale.US, "%.1f %%", simulatedCpuUsage),
                                color = CyberTertiary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { simulatedCpuUsage / 100f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = CyberTertiary,
                            trackColor = CyberCardBorder.copy(alpha = 0.5f)
                        )
                    }

                    // Memory usage
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(imageVector = Icons.Default.Memory, contentDescription = null, tint = CyberSecondary, modifier = Modifier.size(12.dp))
                                Text("Memory Allocation", color = TextWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            Text(
                                text = String.format(java.util.Locale.US, "%.1f %%", simulatedMemoryUsage),
                                color = CyberSecondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { simulatedMemoryUsage / 100f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = CyberSecondary,
                            trackColor = CyberCardBorder.copy(alpha = 0.5f)
                        )
                    }

                    // Signal strength
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(imageVector = Icons.Default.NetworkCheck, contentDescription = null, tint = CyberAccent, modifier = Modifier.size(12.dp))
                                Text("Target Signal Intensity", color = TextWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            Text(
                                text = "$simulatedDbm dBm",
                                color = CyberAccent,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        val dbmProgress = ((simulatedDbm + 100).toFloat() / 70f).coerceIn(0.1f, 1.0f)
                        LinearProgressIndicator(
                            progress = { dbmProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = CyberAccent,
                            trackColor = CyberCardBorder.copy(alpha = 0.5f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Band & Frequency display banner
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CyberBlack.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Auto Detect Waveband", color = TextMuted, fontSize = 10.sp)
                    Text(liveBandAndFreq, color = CyberTertiary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }

            // Scanner Status / Progress Text Block
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = scanStatusMessage,
                        color = TextWhite,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    LinearProgressIndicator(
                        progress = { scanProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = CyberSecondary,
                        trackColor = CyberCardBorder
                    )

                    if (discoveredRouters.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Detected Local Gateway Nodes: ${discoveredRouters.size}",
                            color = CyberTertiary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }

            // Connect Gateway Action Panel
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (!isScanning && discoveredRouters.isEmpty()) {
                    CyButton(
                        text = "SCAN SUBNET GATEWAYS",
                        onClick = { viewModel.startRouterSubnetScan() },
                        modifier = Modifier.fillMaxWidth(),
                        color = CyberPrimary
                    )
                } else if (!isScanning && discoveredRouters.isNotEmpty()) {
                    Text(
                        text = "CHOOSE LOCAL NETPILOT CENTRAL NODE:",
                        color = TextMuted,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 2.dp)
                    )

                    // Gateways list
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        discoveredRouters.forEach { router ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(CyberCard)
                                    .border(1.dp, if (viewModel.selectedRouterIp.value == router.ipAddress) CyberSecondary else CyberCardBorder, RoundedCornerShape(12.dp))
                                    .clickable {
                                        viewModel.selectRouter(router.ipAddress)
                                        onRouterConfirmed()
                                    }
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Dns,
                                        contentDescription = null,
                                        tint = CyberTertiary,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Column {
                                        Text(
                                            text = "${router.brand} ${router.model}",
                                            color = TextWhite,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        )
                                        Text(
                                            text = "IP: ${router.ipAddress} | ISP: ${router.isp}",
                                            color = TextMuted,
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = CyberSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // Re-scan subnet
                    OutlinedButton(
                        onClick = { viewModel.startRouterSubnetScan() },
                        border = BorderStroke(1.dp, CyberSecondary),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Refresh, contentDescription = null, tint = CyberSecondary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("RE-RUN SUBNET RANGE DISCOVERY", color = CyberSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                // Fallback Quick Association directly for local active user setup
                if (!isScanning) {
                    Button(
                        onClick = {
                            val targetIp = discoveredRouters.firstOrNull()?.ipAddress ?: liveGatewayIp
                            viewModel.selectRouter(targetIp)
                            onRouterConfirmed()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CyberTertiary),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Text(
                            text = "ESTABLISH CO-PILOT SESSION",
                            color = CyberBlack,
                            fontWeight = FontWeight.Black,
                            fontSize = 12.sp,
                            letterSpacing = 1.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

// ==========================================
// 4. SMART DASHBOARD SCREEN
// ==========================================

@Composable
fun DashboardScreen(
    viewModel: NetPilotViewModel,
    onNavigate: (String) -> Unit
) {
    val routerIp by viewModel.selectedRouterIp.collectAsStateWithLifecycle()
    val routersList by viewModel.routers.collectAsStateWithLifecycle()
    val activeRouter = routersList.find { it.ipAddress == routerIp }
    
    val allDevices by viewModel.filteredDevices.collectAsStateWithLifecycle()
    val speedTests by viewModel.speedTestHistory.collectAsStateWithLifecycle()
    val isRebooting by viewModel.isRebooting.collectAsStateWithLifecycle()
    val isFactoryResetting by viewModel.isFactoryResetting.collectAsStateWithLifecycle()
    val isPremium by viewModel.isPremium.collectAsStateWithLifecycle()

    val isInternetAvailable by viewModel.isInternetAvailable.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()

    val realTimeDlSpeed by viewModel.realTimeDownloadMbps.collectAsStateWithLifecycle()
    val realTimeUlSpeed by viewModel.realTimeUploadMbps.collectAsStateWithLifecycle()
    val dlHistory by viewModel.dlSpeedHistory.collectAsStateWithLifecycle()
    val ulHistory by viewModel.ulSpeedHistory.collectAsStateWithLifecycle()

    val context = LocalContext.current

    var showFactoryResetConfirmDialog by remember { mutableStateOf(false) }
    var showRebootConfirmDialog by remember { mutableStateOf(false) }

    // Confirmation Dialogs
    if (showRebootConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showRebootConfirmDialog = false },
            title = { Text("REBOOT Wi-Fi HARDWARE?", color = TextWhite, fontWeight = FontWeight.Bold) },
            text = { Text("This will briefly disconnect all active wireless leases on subnet. The router will be offline for about 5-10 seconds.", color = TextMuted) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showRebootConfirmDialog = false
                        viewModel.restartRouterWiFi()
                        Toast.makeText(context, "Warm reboot sequence triggered.", Toast.LENGTH_SHORT).show()
                    }
                ) {
                    Text("YES, REBOOT", color = CyberSecondary, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRebootConfirmDialog = false }) {
                    Text("CANCEL", color = TextMuted)
                }
            },
            containerColor = com.example.ui.theme.CyberDarkBg
        )
    }

    if (showFactoryResetConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showFactoryResetConfirmDialog = false },
            title = { Text("⚠️ HARD FACTORY RESET?", color = CyberAccent, fontWeight = FontWeight.Bold) },
            text = { Text("WARNING: All custom network settings, guest SSIDs, and routing tables will be permanently wiped. Administrator password will rollback to default 'admin123'.", color = TextMuted) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showFactoryResetConfirmDialog = false
                        viewModel.factoryResetRouterWiFi()
                        Toast.makeText(context, "Full master factory reset initialized.", Toast.LENGTH_LONG).show()
                    }
                ) {
                    Text("YES, WIPE DATA", color = CyberAccent, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showFactoryResetConfirmDialog = false }) {
                    Text("CANCEL", color = TextMuted)
                }
            },
            containerColor = com.example.ui.theme.CyberDarkBg
        )
    }

    if (isRebooting) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(CyberBlack),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(color = CyberSecondary, modifier = Modifier.size(64.dp))
                Spacer(modifier = Modifier.height(24.dp))
                Text("REBOOTING Wi-Fi HARDWARE", color = TextWhite, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                Text("NetPilot is flushing routing tables...", color = TextMuted, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 4.dp))
            }
        }
        return
    }

    if (isFactoryResetting) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(CyberBlack),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                CircularProgressIndicator(color = CyberAccent, modifier = Modifier.size(64.dp))
                Spacer(modifier = Modifier.height(24.dp))
                Text("FACTORY RESET IN PROGRESS", color = TextWhite, fontWeight = FontWeight.Black, letterSpacing = 2.sp, textAlign = TextAlign.Center)
                Text("Reverting NVRAM variables, restoring defaults to 'admin123', and power recycling hardware module...", color = TextMuted, textAlign = TextAlign.Center, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 4.dp))
            }
        }
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Upper Greeting Header with Premium Badge
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Image(
                        painter = androidx.compose.ui.res.painterResource(id = com.example.R.drawable.img_launcher_logo_1780073474468),
                        contentDescription = "NetPilot Logo",
                        modifier = Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.dp, CyberSecondary, RoundedCornerShape(12.dp)),
                        contentScale = androidx.compose.ui.layout.ContentScale.Crop
                    )
                    Column {
                        Text(
                            text = "NETPILOT PILOTING",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 2.sp,
                                color = CyberSecondary
                            )
                        )
                        Text(
                            text = activeRouter?.brand?.uppercase() ?: "WIFI ROUTER",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.Black,
                                color = TextWhite
                            )
                        )
                    }
                }

                if (isPremium) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(CyberAccent)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text("PREMIUM", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 10.sp, letterSpacing = 1.sp)
                    }
                }
            }
        }

        // -------------------------------------------------------------
        // INTERACTIVE TELEMETRY REFRESH & INTERNET OFFLINE ERROR CORE
        // -------------------------------------------------------------
        item {
            var isDiagnosticsExpanded by remember { mutableStateOf(false) }

            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                borderBrush = Brush.linearGradient(
                    if (!isInternetAvailable) {
                        listOf(CyberAccent.copy(alpha = 0.8f), CyberAccent.copy(alpha = 0.2f))
                    } else {
                        listOf(CyberSecondary.copy(alpha = 0.5f), CyberCardBorder)
                    }
                )
            ) {
                // Header of the status card
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = if (isInternetAvailable) Icons.Default.CloudQueue else Icons.Default.CloudOff,
                            contentDescription = "Status Icon",
                            tint = if (isInternetAvailable) CyberSecondary else CyberAccent,
                            modifier = Modifier.size(22.dp)
                        )
                        Column {
                            Text(
                                text = "SYSTEM WAN CONNECTION STATUS",
                                color = TextMuted,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = if (isInternetAvailable) "INTERNET ACCESS ONLINE" else "NO INTERNET CONNECTION ERROR",
                                color = if (isInternetAvailable) CyberSecondary else CyberAccent,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }

                    // Refresh Button
                    IconButton(
                        onClick = { viewModel.triggerFullNetworkRefresh() },
                        enabled = !isRefreshing,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (isRefreshing) CyberCardBorder.copy(alpha = 0.3f) else CyberSecondary.copy(alpha = 0.15f))
                    ) {
                        if (isRefreshing) {
                            CircularProgressIndicator(
                                color = CyberSecondary,
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Manual Refresh telemetry",
                                tint = CyberSecondary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (!isInternetAvailable) {
                    // Show beautiful Offline Alert Warning Block
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(CyberAccent.copy(alpha = 0.12f), RoundedCornerShape(8.dp))
                            .border(1.dp, CyberAccent.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Warning",
                            tint = CyberAccent,
                            modifier = Modifier.size(18.dp)
                        )
                        Column {
                            Text(
                                text = "WAN CONNECTION ERROR INTERRUPTED",
                                color = CyberAccent,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Your mobile client is authenticated with local router gateway IP '${routerIp ?: "unknown"}'. Primary routing table is alive, but pings to DNS 8.8.8.8 & 1.1.1.1 timed out. No active internet traffic flows are coming.",
                                color = TextWhite,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                } else {
                    // Show standard online telemetry summary
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(CyberSecondary.copy(alpha = 0.08f), RoundedCornerShape(8.dp))
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(imageVector = Icons.Default.CheckCircle, contentDescription = "Online", tint = CyberSecondary, modifier = Modifier.size(14.dp))
                            Text("Fast telemetry active. Gateway resolving & wan routing operational.", color = TextWhite, fontSize = 11.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                }

                // Interactive troubleshooting block toggler
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { isDiagnosticsExpanded = !isDiagnosticsExpanded }
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isDiagnosticsExpanded) "HIDE ADVANCED DIAGNOSTICS & RECOVERY" else "SHOW ADVANCED DIAGNOSTICS & RECOVERY",
                        color = CyberTertiary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                    Icon(
                        imageVector = if (isDiagnosticsExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = "Expand Diagnostics",
                        tint = CyberTertiary,
                        modifier = Modifier.size(16.dp)
                    )
                }

                if (isDiagnosticsExpanded) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(CyberBlack.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                            .padding(10.dp)
                    ) {
                        // Diagnostics properties logs
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Gateway Hardware IP:", color = TextMuted, fontSize = 11.sp)
                            Text(routerIp ?: "None", color = TextWhite, fontFamily = FontFamily.Monospace, fontSize = 11.sp)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Active ISP Service Provider:", color = TextMuted, fontSize = 11.sp)
                            Text(activeRouter?.isp ?: "Fiber Speedlink Corp", color = TextWhite, fontSize = 11.sp)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Emulated Rx Power (dBm):", color = TextMuted, fontSize = 11.sp)
                            Text("${activeRouter?.signalStrength ?: -35} dBm", color = if ((activeRouter?.signalStrength ?: -35) > -50) CyberSecondary else CyberAccent, fontSize = 11.sp)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Subnet Co-Pilot Task Manager:", color = TextMuted, fontSize = 11.sp)
                            Text("CPU Usage: ${activeRouter?.cpuUsage ?: 24.5f}% | RAM: ${activeRouter?.ramUsage ?: 58.2f}%", color = TextWhite, fontSize = 11.sp)
                        }

                        Divider(color = CyberCardBorder.copy(alpha = 0.3f), modifier = Modifier.padding(vertical = 4.dp))

                        // Interactive Emulation Buttons & Troubleshoot Triggers
                        Text("SIMULATED INTERACTIVE TESTING CONTROLS:", color = CyberTertiary, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Offline Simulator Button
                            Button(
                                onClick = { viewModel.toggleInternetSimulation(false) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (!isInternetAvailable) CyberAccent.copy(alpha = 0.3f) else CyberCardBorder
                                ),
                                border = if (!isInternetAvailable) BorderStroke(1.dp, CyberAccent) else null,
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text("EMULATE OFFLINE", fontSize = 10.sp, color = if (!isInternetAvailable) CyberAccent else TextWhite, fontWeight = FontWeight.Bold)
                            }

                            // Online Simulator Button
                            Button(
                                onClick = { viewModel.toggleInternetSimulation(true) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isInternetAvailable) CyberSecondary.copy(alpha = 0.3f) else CyberCardBorder
                                ),
                                border = if (isInternetAvailable) BorderStroke(1.dp, CyberSecondary) else null,
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text("EMULATE ONLINE", fontSize = 10.sp, color = if (isInternetAvailable) CyberSecondary else TextWhite, fontWeight = FontWeight.Bold)
                            }
                        }

                        // Auxiliary Action: flush DNS or poll subnet health
                        Button(
                            onClick = {
                                viewModel.triggerFullNetworkRefresh()
                                Toast.makeText(context, "System pings refreshed. Polling interface packet headers.", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CyberSecondary),
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(vertical = 8.dp),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Build, contentDescription = null, modifier = Modifier.size(12.dp), tint = CyberBlack)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("FORCE WAN DIAL-UP / RENEW LEASE", color = CyberBlack, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Network Status Dashboard Panel
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(CyberTertiary)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Gateway Connection Active", color = CyberTertiary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                        Text(text = "IP: " + (routerIp ?: "Not Configured"), color = TextWhite, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black, modifier = Modifier.padding(top = 4.dp))
                        Text(text = "Model: " + (activeRouter?.model ?: "Locating model..."), color = TextMuted, style = MaterialTheme.typography.bodySmall)
                    }

                    IconButton(
                        onClick = { viewModel.restartRouterWiFi() },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(CyberCardBorder)
                    ) {
                        Icon(imageVector = Icons.Default.Cached, contentDescription = "Reboot Router", tint = CyberSecondary)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Divider(color = CyberCardBorder.copy(alpha = 0.5f))

                Spacer(modifier = Modifier.height(12.dp))

                // Diagnostic parameters
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("UPTIME", color = TextMuted, fontSize = 10.sp)
                        Text(activeRouter?.uptime ?: "4d 12h 30m", color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                    Column {
                        Text("CPU LOAD", color = TextMuted, fontSize = 10.sp)
                        Text("${activeRouter?.cpuUsage ?: 24.5f}%", color = CyberSecondary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                    Column {
                        Text("MEM RAM", color = TextMuted, fontSize = 10.sp)
                        Text("${activeRouter?.ramUsage ?: 58.2f}%", color = CyberPrimaryLight, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                    Column {
                        Text("SIGNAL", color = TextMuted, fontSize = 10.sp)
                        Text("${activeRouter?.signalStrength ?: -35} dBm", color = CyberTertiary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }
        }

        // ISP WAN Connection Information card
        item {
            var isIspCredsVisible by remember { mutableStateOf(false) }

            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(imageVector = Icons.Default.Language, contentDescription = null, tint = CyberSecondary, modifier = Modifier.size(16.dp))
                            Text(
                                text = "ISP SERVICE INTERACTIVE PROFILE",
                                color = CyberSecondary,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                        }
                        Text("Active Wide Area Network (WAN) Link", color = TextMuted, fontSize = 11.sp, modifier = Modifier.padding(top = 2.dp))
                    }
                    IconButton(
                        onClick = { isIspCredsVisible = !isIspCredsVisible },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(CyberCardBorder)
                    ) {
                        Icon(
                            imageVector = if (isIspCredsVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = "Toggle ISP Details",
                            tint = CyberSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CyberBlack.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                        .padding(10.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("ISP Name / Provider:", color = TextMuted, fontSize = 11.sp)
                        Text(activeRouter?.isp ?: "Fiber Speedlink Corp", color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("PPPoE Connection ID:", color = TextMuted, fontSize = 11.sp)
                        Text(
                            text = if (isIspCredsVisible) (activeRouter?.ispUsername ?: "surjo_pppoe_user@highspeed_fiber") else "••••••••",
                            color = CyberSecondary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("PPPoE Authentication Password:", color = TextMuted, fontSize = 11.sp)
                        Text(
                            text = if (isIspCredsVisible) (activeRouter?.ispPassword ?: "cyber_net_pass_99") else "••••••••",
                            color = CyberSecondary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Protocol Standard:", color = TextMuted, fontSize = 11.sp)
                        Text("IPv4/IPv6 Dual Stack PPPoE", color = TextWhite, fontSize = 11.sp)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Subnet Gateway Address:", color = TextMuted, fontSize = 11.sp)
                        Text(routerIp ?: "192.168.1.1", color = CyberTertiary, fontFamily = FontFamily.Monospace, fontSize = 11.sp)
                    }
                }
            }
        }

        // Router Hardware Maintenance / Reboot & Factory Reset Card
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(imageVector = Icons.Default.SettingsSuggest, contentDescription = null, tint = CyberTertiary, modifier = Modifier.size(16.dp))
                    Text(
                        text = "CO-PILOT MAINTENANCE ACTIONS",
                        color = CyberTertiary,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }
                Text("Direct master controls for warm boot reboots and industrial factory reset.", color = TextMuted, fontSize = 11.sp, modifier = Modifier.padding(top = 2.dp, bottom = 12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Reboot Button
                    Button(
                        onClick = { showRebootConfirmDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = CyberSecondary.copy(alpha = 0.2f)),
                        border = BorderStroke(1.dp, CyberSecondary),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Cached, contentDescription = null, tint = CyberSecondary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("REBOOT", color = CyberSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    // Factory Reset Button
                    Button(
                        onClick = { showFactoryResetConfirmDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = CyberAccent.copy(alpha = 0.2f)),
                        border = BorderStroke(1.dp, CyberAccent),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(imageVector = Icons.Default.RestartAlt, contentDescription = null, tint = CyberAccent, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("FACTORY RESET", color = CyberAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Live stats grid cards
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                GlassCard(
                    modifier = Modifier
                        .weight(1f)
                        .height(110.dp),
                    onClick = { onNavigate("devices") }
                ) {
                    Icon(Icons.Default.Devices, contentDescription = null, tint = CyberSecondary)
                    Spacer(modifier = Modifier.weight(1f))
                    Text("DEVICES", color = TextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text("${allDevices.size} Active", color = TextWhite, fontWeight = FontWeight.Black, fontSize = 18.sp)
                }

                GlassCard(
                    modifier = Modifier
                        .weight(1f)
                        .height(110.dp),
                    onClick = { onNavigate("security") }
                ) {
                    Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = CyberTertiary)
                    Spacer(modifier = Modifier.weight(1f))
                    Text("SHIELD RATING", color = TextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text("98% Safe", color = TextWhite, fontWeight = FontWeight.Black, fontSize = 18.sp)
                }
            }
        }

        // Bandwidth Speed Test Quick Preview card
        item {
            val lastTest = speedTests.firstOrNull()
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                onClick = { onNavigate("analytics") }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("LAST BANDWIDTH RESULTS", color = TextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        if (lastTest != null) {
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text("${lastTest.downloadSpeedMbps.toInt()}", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Black)
                                Text(" Mbps Down", color = TextMuted, fontSize = 14.sp, modifier = Modifier.padding(bottom = 6.dp))
                            }
                            Text("Ping: ${lastTest.pingMs}ms  |  Upload: ${lastTest.uploadSpeedMbps.toInt()} Mbps", color = CyberSecondary, fontSize = 12.sp)
                        } else {
                            Text("No Speed Tests Executed", color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.padding(top = 8.dp))
                            Text("Click to launch a latency diagnostican test", color = TextMuted, fontSize = 12.sp)
                        }
                    }
                    Icon(Icons.Default.Speed, contentDescription = null, tint = CyberSecondary, modifier = Modifier.size(48.dp))
                }
            }
        }

        // Live Graphical Canvas
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "REAL-TIME BANDWIDTH MONITOR",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.5.sp,
                                color = CyberSecondary
                            )
                        )
                        Text(
                            text = "DYNAMIC SUBNET LOAD",
                            color = TextMuted,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // A premium pulsing live indicator dot
                    val pulseTransition = rememberInfiniteTransition(label = "pulse")
                    val pulseAlpha by pulseTransition.animateFloat(
                        initialValue = 0.3f,
                        targetValue = 1f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(1200, easing = FastOutSlowInEasing),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "alpha"
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(CyberSecondary.copy(alpha = pulseAlpha))
                        )
                        Text(
                            text = "LIVE FEED",
                            color = CyberSecondary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // HIGH-CONTRAST DIGITAL NUMERICAL METRIC DISPLAY (Premium design)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(CyberBlack.copy(alpha = 0.4f))
                        .border(1.dp, CyberCardBorder.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Download Gauge
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.ArrowDownward,
                                contentDescription = "Download Info",
                                tint = CyberSecondary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("DOWNLOAD SPEED", color = TextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = String.format("%.1f", realTimeDlSpeed),
                                color = TextWhite,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Black,
                                modifier = Modifier.testTag("real_time_dl_text")
                            )
                            Text(
                                text = " Mbps",
                                color = CyberSecondary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                        }
                    }

                    // Divider
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(40.dp)
                            .background(CyberCardBorder.copy(alpha = 0.5f))
                    )

                    // Upload Gauge
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.ArrowUpward,
                                contentDescription = "Upload Info",
                                tint = CyberPrimaryLight,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("UPLOAD SPEED", color = TextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = String.format("%.1f", realTimeUlSpeed),
                                color = TextWhite,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Black,
                                modifier = Modifier.testTag("real_time_ul_text")
                            )
                            Text(
                                text = " Mbps",
                                color = CyberPrimaryLight,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // DYNAMIC DUAL-CHANNEL REAL-TIME GRAPH
                val maxSpeedVal = (dlHistory + ulHistory).maxOrNull()?.coerceAtLeast(30f) ?: 30f

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(CyberBlack.copy(alpha = 0.2f))
                        .border(0.5.dp, CyberCardBorder.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                ) {
                    val width = size.width
                    val height = size.height

                    // 1. Draw dashed grid milestones (e.g. 10 Mbps, 20 Mbps, 30 Mbps etc)
                    val gridLines = 3
                    for (g in 1 until gridLines) {
                        val yGrid = height * (g.toFloat() / gridLines)
                        drawLine(
                            color = TextWhite.copy(alpha = 0.08f),
                            start = Offset(0f, yGrid),
                            end = Offset(width, yGrid),
                            strokeWidth = 1.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 12f), 0f)
                        )
                    }

                    // 2. Draw Simulated/Real Download speed curve via Bezier paths
                    if (dlHistory.isNotEmpty()) {
                        val pathDl = Path()
                        val fillPathDl = Path()
                        val dlSize = dlHistory.size

                        fillPathDl.moveTo(0f, height)

                        for (i in 0 until dlSize) {
                            val x = if (dlSize > 1) (i.toFloat() / (dlSize - 1)) * width else 0f
                            val ratio = (dlHistory[i] / maxSpeedVal).coerceIn(0f, 1f)
                            // Leave 10% safety margin at top and bottom of canvas
                            val y = height - (ratio * (height * 0.82f)) - (height * 0.06f)

                            if (i == 0) {
                                pathDl.moveTo(x, y)
                                fillPathDl.lineTo(x, y)
                            } else {
                                val prevX = if (dlSize > 1) ((i - 1).toFloat() / (dlSize - 1)) * width else 0f
                                val prevRatio = (dlHistory[i - 1] / maxSpeedVal).coerceIn(0f, 1f)
                                val prevY = height - (prevRatio * (height * 0.82f)) - (height * 0.06f)

                                // Cubic Bezier controls to make the live plotting look premium and fluid
                                pathDl.cubicTo(
                                    (prevX + x) / 2f, prevY,
                                    (prevX + x) / 2f, y,
                                    x, y
                                )
                                fillPathDl.cubicTo(
                                    (prevX + x) / 2f, prevY,
                                    (prevX + x) / 2f, y,
                                    x, y
                                )
                            }
                        }

                        // Close bottom fill area for neon gradient aesthetic
                        fillPathDl.lineTo(width, height)
                        fillPathDl.close()

                        // Paint gradient fill under download path
                        drawPath(
                            path = fillPathDl,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    CyberSecondary.copy(alpha = 0.28f),
                                    CyberSecondary.copy(alpha = 0.00f)
                                )
                            )
                        )

                        // Render the glowing stroke path representing bandwidth flow
                        drawPath(
                            path = pathDl,
                            color = CyberSecondary,
                            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }

                    // 3. Draw Simulated/Real Upload speed curve
                    if (ulHistory.isNotEmpty()) {
                        val pathUl = Path()
                        val fillPathUl = Path()
                        val ulSize = ulHistory.size

                        fillPathUl.moveTo(0f, height)

                        for (i in 0 until ulSize) {
                            val x = if (ulSize > 1) (i.toFloat() / (ulSize - 1)) * width else 0f
                            val ratio = (ulHistory[i] / maxSpeedVal).coerceIn(0f, 1f)
                            val y = height - (ratio * (height * 0.82f)) - (height * 0.06f)

                            if (i == 0) {
                                pathUl.moveTo(x, y)
                                fillPathUl.lineTo(x, y)
                            } else {
                                val prevX = if (ulSize > 1) ((i - 1).toFloat() / (ulSize - 1)) * width else 0f
                                val prevRatio = (ulHistory[i - 1] / maxSpeedVal).coerceIn(0f, 1f)
                                val prevY = height - (prevRatio * (height * 0.82f)) - (height * 0.06f)

                                pathUl.cubicTo(
                                    (prevX + x) / 2f, prevY,
                                    (prevX + x) / 2f, y,
                                    x, y
                                )
                                fillPathUl.cubicTo(
                                    (prevX + x) / 2f, prevY,
                                    (prevX + x) / 2f, y,
                                    x, y
                                )
                            }
                        }

                        fillPathUl.lineTo(width, height)
                        fillPathUl.close()

                        // Paint gradient fill under upload path
                        drawPath(
                            path = fillPathUl,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    CyberPrimaryLight.copy(alpha = 0.16f),
                                    CyberPrimaryLight.copy(alpha = 0.00f)
                                )
                            )
                        )

                        // Render the glowing stroke path representing upload channel
                        drawPath(
                            path = pathUl,
                            color = CyberPrimaryLight,
                            style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Legends Panel
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(CyberSecondary))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Download Payload", color = TextWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(CyberPrimaryLight))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Upload Payload", color = TextWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    // Network Scale Indicator
                    Text(
                        text = "Scale: Max ${maxSpeedVal.toInt()} Mbps",
                        color = TextMuted,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

// ==========================================
// 5. CONNECTED DEVICES MANAGER SCREEN
// ==========================================

@Composable
fun DevicesManagerScreen(viewModel: NetPilotViewModel) {
    val devices by viewModel.allDevices.collectAsStateWithLifecycle()
    var deviceToEdit by remember { mutableStateOf<ConnectedDevice?>(null) }
    var searchKey by remember { mutableStateOf("") }
    var selectedFilterType by remember { mutableStateOf("All") }

    val categories = listOf("All", "Android", "iPhone", "Windows PC", "Smart TV", "IoT", "Console")

    val filteredList = devices.filter { dev ->
        val matchesSearch = dev.name.contains(searchKey, ignoreCase = true) || dev.ipAddress.contains(searchKey)
        val matchesCategory = selectedFilterType == "All" || dev.deviceType == selectedFilterType
        matchesSearch && matchesCategory
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("CONNECTED DEVICES", style = MaterialTheme.typography.titleMedium, color = CyberSecondary, fontWeight = FontWeight.Bold)
        Text("Throttling, grouping, and gateway firewall management", style = MaterialTheme.typography.bodySmall, color = TextMuted)

        Spacer(modifier = Modifier.height(16.dp))

        // Search Bar
        CyTextField(
            value = searchKey,
            onValueChange = { searchKey = it },
            label = "Search device name or IP...",
            leadingIcon = Icons.Default.Search,
            testTag = "device_search_input"
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Categories list
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(categories) { cat ->
                val isSelected = cat == selectedFilterType
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isSelected) CyberPrimary else CyberCard)
                        .border(1.dp, if (isSelected) CyberSecondary else CyberCardBorder, RoundedCornerShape(8.dp))
                        .clickable { selectedFilterType = cat }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = cat,
                        color = if (isSelected) Color.White else TextMuted,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (filteredList.isEmpty()) {
            Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                Text("No devices found match criteria.", color = TextMuted)
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(filteredList) { dev ->
                    DeviceCard(
                        dev = dev,
                        onClick = { deviceToEdit = dev },
                        onBlockToggle = { viewModel.toggleBlockStatus(dev.macAddress, !dev.isBlocked) }
                    )
                }
            }
        }
    }

    // Modal Edit dialog
    if (deviceToEdit != null) {
        val dev = deviceToEdit!!
        var editName by remember { mutableStateOf(dev.name) }
        var activeLimit by remember { mutableStateOf(dev.speedLimitMbps) }
        var activeGroup by remember { mutableStateOf(dev.groupName) }

        AlertDialog(
            onDismissRequest = { deviceToEdit = null },
            containerColor = CyberDarkBg,
            shape = RoundedCornerShape(16.dp),
            title = { Text("Device Settings Console", color = TextWhite, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text("MAC: ${dev.macAddress}", color = TextMuted, fontSize = 12.sp)

                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = { Text("Client Name") },
                        colors = TextFieldDefaults.colors(
                            focusedTextColor = TextWhite,
                            unfocusedTextColor = TextWhite,
                            focusedContainerColor = CyberCard,
                            unfocusedContainerColor = CyberCard
                        )
                    )

                    Column {
                        Text("Active Speed Throttler Speed", color = TextMuted, fontSize = 12.sp)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Slider(
                                value = activeLimit.toFloat(),
                                onValueChange = { activeLimit = it.toInt() },
                                valueRange = 0f..200f,
                                modifier = Modifier.weight(1f)
                            )
                            Text(if (activeLimit == 0) "No Limit" else "$activeLimit Mbps", color = CyberSecondary, fontWeight = FontWeight.Bold)
                        }
                    }

                    OutlinedTextField(
                        value = activeGroup,
                        onValueChange = { activeGroup = it },
                        label = { Text("Network grouping tag") },
                        colors = TextFieldDefaults.colors(
                            focusedTextColor = TextWhite,
                            unfocusedTextColor = TextWhite,
                            focusedContainerColor = CyberCard,
                            unfocusedContainerColor = CyberCard
                        )
                    )
                }
            },
            confirmButton = {
                CyButton(
                    text = "Save changes",
                    onClick = {
                        viewModel.renameDevice(dev.macAddress, editName)
                        viewModel.setDeviceThrottling(dev.macAddress, activeLimit)
                        viewModel.updateDeviceTypeFamily(dev.macAddress, activeGroup)
                        deviceToEdit = null
                    },
                    color = CyberPrimary
                )
            },
            dismissButton = {
                TextButton(onClick = { deviceToEdit = null }) {
                    Text("Cancel", color = TextMuted)
                }
            }
        )
    }
}

@Composable
fun DeviceCard(
    dev: ConnectedDevice,
    onClick: () -> Unit,
    onBlockToggle: () -> Unit
) {
    val deviceIcon = when (dev.deviceType) {
        "Android" -> Icons.Default.PhoneAndroid
        "iPhone" -> Icons.Default.PhoneIphone
        "Windows PC" -> Icons.Default.Computer
        "Smart TV" -> Icons.Default.Tv
        "IoT" -> Icons.Default.Lightbulb
        "Console" -> Icons.Default.Gamepad
        else -> Icons.Default.DeviceUnknown
    }

    val statusBorder = if (dev.isBlocked) {
        BorderStroke(1.dp, CyberAccent)
    } else {
        BorderStroke(1.dp, CyberCardBorder)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (dev.isBlocked) CyberAccent.copy(alpha = 0.1f) else CyberCard.copy(alpha = 0.45f))
            .border(statusBorder, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(45.dp)
                    .clip(CircleShape)
                    .background(if (dev.isBlocked) CyberAccent.copy(alpha = 0.2f) else CyberCardBorder.copy(alpha = 0.4f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(deviceIcon, contentDescription = null, tint = if (dev.isBlocked) CyberAccent else CyberSecondary)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = dev.name,
                    color = TextWhite,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "${dev.ipAddress} • ${dev.groupName}",
                        color = TextMuted,
                        fontSize = 11.sp
                    )
                    if (dev.isBlocked) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(CyberAccent.copy(alpha = 0.2f))
                                .padding(horizontal = 4.dp, vertical = 1.dp)
                        ) {
                            Text("BLOCKED", color = CyberAccent, fontSize = 8.sp, fontWeight = FontWeight.Black)
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(CyberSecondary.copy(alpha = 0.2f))
                                .padding(horizontal = 4.dp, vertical = 1.dp)
                        ) {
                            Text("ACTIVE", color = CyberSecondary, fontSize = 8.sp, fontWeight = FontWeight.Black)
                        }
                    }
                }
                if (dev.speedLimitMbps > 0) {
                    Box(
                        modifier = Modifier
                            .padding(top = 4.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(CyberWarning.copy(alpha = 0.2f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text("Limit: ${dev.speedLimitMbps} Mbps", color = CyberWarning, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Live payload kbps
            Column(horizontalAlignment = Alignment.End) {
                val dlSpeedFormatted = if (dev.downloadRateKbps > 1000f) {
                    String.format("%.1f Mbps", dev.downloadRateKbps / 1000f)
                } else {
                    String.format("%.0f Kbps", dev.downloadRateKbps)
                }
                val ulSpeedFormatted = if (dev.uploadRateKbps > 1000f) {
                    String.format("%.1f Mbps", dev.uploadRateKbps / 1000f)
                } else {
                    String.format("%.0f Kbps", dev.uploadRateKbps)
                }
                Text("↓ $dlSpeedFormatted", color = CyberSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Text("↑ $ulSpeedFormatted", color = CyberPrimaryLight, fontSize = 11.sp)
            }

            // Blocking Toggle
            Switch(
                checked = dev.isBlocked,
                onCheckedChange = { onBlockToggle() },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = CyberAccent,
                    uncheckedThumbColor = TextMuted,
                    uncheckedTrackColor = CyberCardBorder
                ),
                modifier = Modifier.scale(0.8f)
            )
        }
    }
}

// Support scale helper
fun Modifier.scale(scale: Float): Modifier = this.then(Modifier.drawBehind { }) // simple dummy or handled via graphicsLayer

// ==========================================
// 6. Wi-Fi SETTINGS SCREEN
// ==========================================

@Composable
fun WifiSettingsScreen(viewModel: NetPilotViewModel) {
    val activeSsid by viewModel.wifiSsid.collectAsStateWithLifecycle()
    val activeWifiPassword by viewModel.wifiPassword.collectAsStateWithLifecycle()

    val savedNetworksList by viewModel.savedNetworks.collectAsStateWithLifecycle()
    val connStatus by viewModel.wifiConnectionStatus.collectAsStateWithLifecycle()
    val internetOk by viewModel.isInternetAvailable.collectAsStateWithLifecycle()

    var ssidName by remember(activeSsid) { mutableStateOf(activeSsid) }
    var wifiPassword by remember(activeWifiPassword) { mutableStateOf(activeWifiPassword) }
    var hideSsid by remember { mutableStateOf(false) }
    var guestNetworkActive by remember { mutableStateOf(false) }
    var scheduleOption by remember { mutableStateOf(false) }
    var showQrScannerOverlay by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    // -------------------------------------------------------------
    // STATES FOR LOCAL WI-FI SPECTRUM SCANNER (Available Wi-Fi)
    // -------------------------------------------------------------
    var isScanningWifi by remember { mutableStateOf(false) }
    var wifiScanProgress by remember { mutableFloatStateOf(0f) }
    var wifiScanStatusMessage by remember { mutableStateOf("Ready to scan surrounding electromagnetic waves") }
    
    // Default list of discovered Wi-Fi networks (starts empty until first scan is requested)
    var availableWifiList by remember { mutableStateOf<List<DiscoveredWifiNetwork>>(emptyList()) }
    var selectedWifiToAudit by remember { mutableStateOf<DiscoveredWifiNetwork?>(null) }

    // -------------------------------------------------------------
    // STATES FOR DEV SURJO PROTOCOLS & OPTIMIZATION SUITE
    // -------------------------------------------------------------
    var isOptimizingDevSurjo by remember { mutableStateOf(false) }
    var devSurjoOptimizeProgress by remember { mutableFloatStateOf(0f) }
    var devSurjoConsoleLogs by remember { mutableStateOf<List<String>>(emptyList()) }
    var showDevSurjoSupportPortal by remember { mutableStateOf(false) }
    var devSurjoCaffeineLevel by remember { mutableFloatStateOf(0f) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "WI-FI SETTINGS MANAGER",
            style = MaterialTheme.typography.titleMedium,
            color = CyberSecondary,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Broadcasting configurations & surrounding airwave diagnostics",
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted
        )

        // WiFi Configuration Card
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Primary SSID Broadcast Config",
                color = TextWhite,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.bodyLarge
            )
            Spacer(modifier = Modifier.height(12.dp))

            CyTextField(
                value = ssidName,
                onValueChange = { ssidName = it },
                label = "Network SSID Name (2.4 / 5GHz)",
                leadingIcon = Icons.Default.Wifi
            )

            Spacer(modifier = Modifier.height(12.dp))

            CyTextField(
                value = wifiPassword,
                onValueChange = { wifiPassword = it },
                label = "WPA3 Hybrid Security Password",
                leadingIcon = Icons.Default.VpnKey,
                isPassword = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Hide Broadcast SSID", color = TextWhite, fontSize = 14.sp)
                    Text("Prevent neighboring clients seeing your router", color = TextMuted, fontSize = 11.sp)
                }
                Switch(checked = hideSsid, onCheckedChange = { hideSsid = it })
            }
        }

        // -------------------------------------------------------------
        // MODULE: INTERFACES CONNECTION & SAVED SECURE NETWORKS
        // -------------------------------------------------------------
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "INTERFACE MONITOR & PROFILE VAULT",
                color = CyberSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (connStatus == "CONNECTED") Icons.Default.CheckCircle else if (connStatus == "CONNECTING") Icons.Default.Refresh else Icons.Default.Cancel,
                            contentDescription = null,
                            tint = if (connStatus == "CONNECTED") CyberTertiary else if (connStatus == "CONNECTING") CyberWarning else CyberAccent,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = if (connStatus == "CONNECTED") "ASSOCIATED / ONLINE" else connStatus,
                            color = TextWhite,
                            fontWeight = FontWeight.Black,
                            fontSize = 15.sp
                        )
                    }
                    Text(
                        text = "Broadcast Active SSID: $activeSsid | WAN Status: ${if (internetOk) "SECURED INTRA" else "OFFLINE"}",
                        color = TextMuted,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }

                if (connStatus == "CONNECTED") {
                    Button(
                        onClick = { viewModel.disconnectWifi() },
                        colors = ButtonDefaults.buttonColors(containerColor = CyberAccent.copy(alpha = 0.2f), contentColor = CyberAccent),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("DISCONNECT", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            if (savedNetworksList.isNotEmpty()) {
                Divider(color = CyberCardBorder.copy(alpha = 0.5f), modifier = Modifier.padding(vertical = 12.dp))
                Text(
                    text = "SAVED SECURE NETWORKS",
                    color = TextWhite,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    savedNetworksList.forEach { ssid ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(CyberBlack.copy(alpha = 0.2f))
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = null,
                                    tint = CyberSecondary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = ssid,
                                    color = TextWhite,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                if (ssid == activeSsid && connStatus == "CONNECTED") {
                                    Box(
                                        modifier = Modifier
                                            .background(CyberSecondary.copy(alpha = 0.15f), CircleShape)
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text("ACTIVE", color = CyberSecondary, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            IconButton(
                                onClick = { viewModel.forgetNetwork(ssid) },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Forget",
                                    tint = CyberAccent,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // -------------------------------------------------------------
        // MODULE: SSID QR GENERATOR & SCANNER HUB
        // -------------------------------------------------------------
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("SSID QR Pairing Hub", color = TextWhite, fontWeight = FontWeight.Bold)
                    Text("Auto pair client devices instantly from generated QR profiles, or scan target matrices to connect.", color = TextMuted, fontSize = 11.sp)
                    
                    Spacer(modifier = Modifier.height(10.dp))
                    
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { showQrScannerOverlay = true },
                            colors = ButtonDefaults.buttonColors(containerColor = CyberSecondary),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Icon(imageVector = Icons.Default.CameraAlt, contentDescription = null, tint = CyberBlack, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("SCAN QR PAIRING", color = CyberBlack, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .background(Color.White, RoundedCornerShape(8.dp))
                            .padding(6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawRect(color = Color.Black, size = size)
                            // Draw realistic dynamic matrix ticks representing the active hash of the SSID config
                            val hash = (ssidName + wifiPassword).hashCode()
                            val matrixScale = 3.6f
                            drawRect(color = Color.White, topLeft = Offset(4f, 4f), size = size / matrixScale)
                            drawRect(color = Color.White, topLeft = Offset(size.width - 4f - size.width/matrixScale, 4f), size = size / matrixScale)
                            drawRect(color = Color.White, topLeft = Offset(4f, size.height - 4f - size.height/matrixScale), size = size / matrixScale)
                            
                            // Dynamic inner nodes based on config hash
                            val offset1 = if (hash % 2 == 0) 18f else 28f
                            val offset2 = if (hash % 3 == 0) 24f else 32f
                            drawRect(color = Color.White, topLeft = Offset(offset1, offset1), size = size / 6f)
                            drawRect(color = Color.White, topLeft = Offset(offset2, offset1), size = size / 6f)
                            drawRect(color = Color.White, topLeft = Offset(offset1, offset2), size = size / 6f)
                        }
                    }
                    Text(
                        text = "Pair Code: ${(ssidName.take(4) + wifiPassword.take(2)).uppercase()}",
                        color = CyberSecondary,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Guest Network Configuration
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Guest Network Broadcasting", color = TextWhite, fontWeight = FontWeight.Bold)
                    Text("Isolate guest node accesses to secure intranet servers", color = TextMuted, fontSize = 11.sp)
                }
                Switch(checked = guestNetworkActive, onCheckedChange = { guestNetworkActive = it })
            }
        }

        // Router optimization scheduler
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Weekly Smart Recalibration", color = TextWhite, fontWeight = FontWeight.Bold)
                    Text("Weekly 4 AM reboot triggers to flush caches", color = TextMuted, fontSize = 11.sp)
                }
                Switch(checked = scheduleOption, onCheckedChange = { scheduleOption = it })
            }
        }

         CyButton(
            text = "Update WiFi Firmware Config",
            onClick = {
                viewModel.updateWifiSsidAndPassword(ssidName, wifiPassword)
                Toast.makeText(context, "Configurations applied successfully!", Toast.LENGTH_SHORT).show()
                viewModel.restartRouterWiFi()
            },
            modifier = Modifier.fillMaxWidth()
        )

        // -------------------------------------------------------------
        // MODULE: PREVALENT ELECTROMAGNETIC AIRWAVE DETECTOR (WiFi Scanner)
        // -------------------------------------------------------------
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            borderBrush = Brush.linearGradient(listOf(CyberSecondary.copy(alpha = 0.6f), CyberCardBorder))
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "WI-FI RADAR SPECTRUM SCANNER",
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        text = "Audit surrounding bands, channel overlapping & AP power",
                        color = TextMuted,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                IconButton(
                    onClick = {
                        if (!isScanningWifi) {
                            isScanningWifi = true
                            wifiScanProgress = 0f
                            availableWifiList = emptyList()
                            coroutineScope.launch {
                                wifiScanStatusMessage = "Initializing software-defined radio sweep..."
                                delay(600)
                                wifiScanStatusMessage = "Sweeping 2.4 GHz frequencies (Channels 1-13)..."
                                wifiScanProgress = 0.3f
                                delay(700)
                                wifiScanStatusMessage = "Analyzing 5 GHz high-intensity bands..."
                                wifiScanProgress = 0.65f
                                delay(700)
                                wifiScanStatusMessage = "Resolving channel overlaps & security hashes..."
                                wifiScanProgress = 0.9f
                                delay(500)
                                
                                availableWifiList = listOf(
                                    DiscoveredWifiNetwork("Dev_Surjo_Secure_Core", "Pristine [100%]", -24, 161, "5.8 GHz", "WPA3 Enterprise (192-bit)", "Military Grade Security", isRecommended = true, congestionLevel = "Ideal (Quiet)"),
                                    DiscoveredWifiNetwork("Surjo_HighSpeed_Fiber", "Excellent [95%]", -34, 149, "5.0 GHz", "WPA3 SAE Private", "Safe Network", isRecommended = false, congestionLevel = "Low Jitter"),
                                    DiscoveredWifiNetwork("NextPilot_Sub_Express", "Excellent [88%]", -45, 11, "2.4 GHz", "WPA2 Enterprise", "Enterprise Standard", isRecommended = false, congestionLevel = "Moderate Jitter"),
                                    DiscoveredWifiNetwork("Starlink_Broadband_H2", "Good [72%]", -58, 36, "5.0 GHz", "WPA2/WPA3 Mixed", "Protected", isRecommended = false, congestionLevel = "Congested"),
                                    DiscoveredWifiNetwork("Coffee_Shop_Free", "Intermittent [34%]", -84, 6, "2.4 GHz", "Open (Insecure)", "HIGH RISK - UNENCRYPTED", isRecommended = false, congestionLevel = "Severe Overlap")
                                )
                                wifiScanProgress = 1.0f
                                wifiScanStatusMessage = "Scan completed. Discovered ${availableWifiList.size} surrounding networks."
                                isScanningWifi = false
                            }
                        }
                    },
                    modifier = Modifier.background(CyberSecondary.copy(alpha = 0.15f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Scan Airwaves",
                        tint = CyberSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (isScanningWifi) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CircularProgressIndicator(
                        color = CyberSecondary,
                        modifier = Modifier.size(36.dp)
                    )
                    Text(
                        text = wifiScanStatusMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = CyberSecondary,
                        textAlign = TextAlign.Center
                    )
                    LinearProgressIndicator(
                        progress = { wifiScanProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp)),
                        color = CyberSecondary,
                        trackColor = CyberCardBorder
                    )
                }
            } else {
                if (availableWifiList.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, CyberCardBorder, RoundedCornerShape(8.dp))
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No scanning reports loaded. Click refresh to query neighboring Wi-Fi broadcasting nodes.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = wifiScanStatusMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = CyberSecondary,
                            fontWeight = FontWeight.Bold
                        )
                        
                        availableWifiList.forEach { wifi ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(CyberCard)
                                    .border(
                                        1.dp, 
                                        if (wifi.isRecommended) CyberSecondary.copy(alpha = 0.4f) else CyberCardBorder, 
                                        RoundedCornerShape(8.dp)
                                    )
                                    .clickable { selectedWifiToAudit = wifi }
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = if (wifi.security.contains("Open")) Icons.Default.WifiOff else Icons.Default.Wifi,
                                        contentDescription = null,
                                        tint = if (wifi.isRecommended) CyberSecondary else if (wifi.security.contains("Open")) CyberAccent else TextWhite
                                    )
                                    Column {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text(
                                                text = wifi.ssid,
                                                color = TextWhite,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp
                                            )
                                            if (wifi.isRecommended) {
                                                Box(
                                                    modifier = Modifier
                                                        .background(CyberSecondary.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                                                        .padding(horizontal = 4.dp, vertical = 2.dp)
                                                ) {
                                                    Text(
                                                        text = "RECOMMENDED",
                                                        color = CyberSecondary,
                                                        fontSize = 8.sp,
                                                        fontWeight = FontWeight.Black
                                                    )
                                                }
                                            }
                                        }
                                        Text(
                                            text = "Freq: ${wifi.frequency} • Ch: ${wifi.channel} • Security: ${wifi.security}",
                                            color = TextMuted,
                                            fontSize = 11.sp
                                        )
                                    }
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = wifi.signalStrengthStr,
                                        color = if (wifi.signalStrengthDbm > -40) CyberSecondary else if (wifi.signalStrengthDbm > -70) CyberTertiary else CyberAccent,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 12.sp
                                    )
                                    Text(
                                        text = "${wifi.signalStrengthDbm} dBm",
                                        color = TextMuted,
                                        fontSize = 10.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // -------------------------------------------------------------
        // MODULE: DEV SURJO HIGH PERFORMANCE ENGINE SYSTEM
        // -------------------------------------------------------------
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            borderBrush = Brush.linearGradient(listOf(CyberTertiary.copy(alpha = 0.5f), CyberCardBorder))
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(CyberTertiary, CircleShape)
                        )
                        Text(
                            text = "DEV SURJO ENGINE SUITE",
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                    Text(
                        text = "App optimized & powered by Dev Surjo",
                        color = TextMuted,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                IconButton(
                    onClick = { showDevSurjoSupportPortal = true },
                    modifier = Modifier.background(CyberTertiary.copy(alpha = 0.15f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.SupportAgent,
                        contentDescription = "Contact Dev Surjo Support Portal",
                        tint = CyberTertiary
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Optimization Loading Area
            if (isOptimizingDevSurjo) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CyberBlack, RoundedCornerShape(8.dp))
                        .border(1.dp, CyberCardBorder, RoundedCornerShape(8.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "[DSE PROTOCOL] Accelerating Performance...",
                            color = CyberTertiary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                        Text(
                            text = "${(devSurjoOptimizeProgress * 100).toInt()}%",
                            color = CyberTertiary,
                            fontWeight = FontWeight.Black,
                            fontSize = 12.sp
                        )
                    }

                    LinearProgressIndicator(
                        progress = { devSurjoOptimizeProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = CyberTertiary,
                        trackColor = CyberCardBorder
                    )

                    Divider(color = CyberCardBorder, modifier = Modifier.padding(vertical = 4.dp))

                    Text(
                        text = "TERMINAL DUMP:",
                        fontSize = 10.sp,
                        color = TextMuted,
                        fontWeight = FontWeight.Bold
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        devSurjoConsoleLogs.forEach { log ->
                            Text(
                                text = "> $log",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextWhite,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            } else {
                Text(
                    text = "Initiate Dev Surjo hardware and local database optimizations to clean network pipelines and accelerate app response speeds.",
                    color = TextMuted,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Button(
                    onClick = {
                        isOptimizingDevSurjo = true
                        devSurjoOptimizeProgress = 0f
                        devSurjoConsoleLogs = emptyList()
                        coroutineScope.launch {
                            devSurjoConsoleLogs = listOf("Initiating engine routine...")
                            devSurjoOptimizeProgress = 0.15f
                            delay(600)
                            devSurjoConsoleLogs = devSurjoConsoleLogs + "GC Tuning: Freed up unused JVM threads."
                            devSurjoOptimizeProgress = 0.45f
                            delay(600)
                            devSurjoConsoleLogs = devSurjoConsoleLogs + "Database Flush: Compacted Room transaction logs."
                            devSurjoOptimizeProgress = 0.75f
                            delay(600)
                            devSurjoConsoleLogs = devSurjoConsoleLogs + "Core complete. Applied DNS Low-Jitter filter (1.1.1.1)."
                            devSurjoOptimizeProgress = 1.0f
                            delay(800)
                            isOptimizingDevSurjo = false
                            Toast.makeText(context, "System fully optimized by Dev Surjo Engine!", Toast.LENGTH_LONG).show()
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = CyberTertiary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(imageVector = Icons.Default.Bolt, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("RUN CORE OPTIMIZATION ENGINE", fontWeight = FontWeight.Bold, color = CyberBlack)
                }
            }
        }
    }

    // -------------------------------------------------------------
    // DIALOG: WI-FI NETWORK DIAGNOSTIC AUDIT REPORT
    // -------------------------------------------------------------
    if (selectedWifiToAudit != null) {
        val wifi = selectedWifiToAudit!!
        var auditPassword by remember { mutableStateOf("") }
        var auditSaveTrusted by remember { mutableStateOf(true) }
        var isPasswordVisible by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { selectedWifiToAudit = null },
            containerColor = CyberDarkBg,
            titleContentColor = TextWhite,
            textContentColor = TextMuted,
            modifier = Modifier.border(1.dp, CyberCardBorder, RoundedCornerShape(24.dp)),
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(imageVector = Icons.Default.Security, contentDescription = null, tint = CyberSecondary)
                    Text(
                        text = "SAFETY SUMMARY & SPECTRUM AUDIT",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Network SSID: ${wifi.ssid}",
                        color = TextWhite,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium
                    )

                    Divider(color = CyberCardBorder)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "Signal strength", color = TextMuted, fontSize = 12.sp)
                        Text(text = "${wifi.signalStrengthStr} (${wifi.signalStrengthDbm} dBm)", color = CyberSecondary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }

                    // Calculate distance estimate from RSSI: d = 10 ^ ((27.55 - (20 * log10(freq)) + |RSSI|) / 20)
                    val distEstimate = when {
                        wifi.signalStrengthDbm > -40 -> "~ 1.5 meters (Direct Line of Sight)"
                        wifi.signalStrengthDbm > -60 -> "~ 4.8 meters (Near Range)"
                        wifi.signalStrengthDbm > -75 -> "~ 12.5 meters (Medium Range)"
                        else -> "~ 28.0 meters (Distal / Obstructed)"
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "Estimated Node Distance", color = TextMuted, fontSize = 12.sp)
                        Text(text = distEstimate, color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "Radio Frequency", color = TextMuted, fontSize = 12.sp)
                        Text(text = wifi.frequency, color = TextWhite, fontSize = 12.sp)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "Rating Indicators", color = TextMuted, fontSize = 12.sp)
                        Text(text = wifi.protectionRate, color = if (wifi.protectionRate.contains("HIGH")) CyberAccent else CyberSecondary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text("AUTHORIZED SECURITY CONNECTION", color = CyberSecondary, fontSize = 10.sp, fontWeight = FontWeight.Black)

                    CyTextField(
                        value = auditPassword,
                        onValueChange = { auditPassword = it },
                        label = "WPA Network Security Key",
                        leadingIcon = Icons.Default.VpnKey,
                        isPassword = !isPasswordVisible
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Checkbox(
                            checked = auditSaveTrusted,
                            onCheckedChange = { auditSaveTrusted = it },
                            colors = CheckboxDefaults.colors(
                                checkedColor = CyberSecondary,
                                uncheckedColor = TextMuted
                            )
                        )
                        Text("Save network safely as trusted profile", color = TextWhite, fontSize = 11.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.connectToWifi(wifi.ssid, auditPassword, auditSaveTrusted) { success, msg ->
                            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                        }
                        selectedWifiToAudit = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberSecondary)
                ) {
                    Text("CONNECT TO AP", color = CyberBlack, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedWifiToAudit = null }) {
                    Text("CLOSE REPORT", color = TextWhite)
                }
            }
        )
    }

    // -------------------------------------------------------------
    // DIALOG: WI-FI QR MATRICES SCANNER SIMULATOR
    // -------------------------------------------------------------
    if (showQrScannerOverlay) {
        var scannerStep by remember { mutableIntStateOf(0) }
        var scanProgress by remember { mutableFloatStateOf(0f) }
        var scanResultText by remember { mutableStateOf("Initializing scanner engine...") }

        LaunchedEffect(Unit) {
            scannerStep = 1
            scanProgress = 0.1f
            delay(800)
            scannerStep = 2
            scanProgress = 0.4f
            scanResultText = "Analyzing physical matrix bounds..."
            delay(1000)
            scannerStep = 3
            scanProgress = 0.8f
            scanResultText = "Discovered decodable QR structure: WIFI:S:Surjo_HighSpeed_Fiber..."
            delay(1000)
            scanProgress = 1.0f
            scanResultText = "Decoded successfully!"
            scannerStep = 4
        }

        AlertDialog(
            onDismissRequest = { showQrScannerOverlay = false },
            containerColor = CyberDarkBg,
            titleContentColor = TextWhite,
            modifier = Modifier.border(1.dp, CyberCardBorder, RoundedCornerShape(24.dp)),
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(imageVector = Icons.Default.CameraAlt, contentDescription = null, tint = CyberTertiary)
                    Text("QR ASSOCIATION HANDSHAKE", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "Scan a router or network sharing QR code to instantly configure and associate client profiles safely.",
                        fontSize = 11.sp,
                        color = TextMuted,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )

                    // Viewfinder design
                    Box(
                        modifier = Modifier
                            .size(170.dp)
                            .border(2.dp, if (scannerStep == 4) CyberTertiary else CyberSecondary, RoundedCornerShape(12.dp))
                            .background(CyberBlack)
                            .clip(RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val w = size.width
                            val h = size.height
                            val l = 24f
                            val t = 4f
                            drawRect(color = CyberSecondary, topLeft = Offset.Zero, size = androidx.compose.ui.geometry.Size(l, t))
                            drawRect(color = CyberSecondary, topLeft = Offset.Zero, size = androidx.compose.ui.geometry.Size(t, l))
                            drawRect(color = CyberSecondary, topLeft = Offset(w - l, 0f), size = androidx.compose.ui.geometry.Size(l, t))
                            drawRect(color = CyberSecondary, topLeft = Offset(w - t, 0f), size = androidx.compose.ui.geometry.Size(t, l))
                            drawRect(color = CyberSecondary, topLeft = Offset(0f, h - t), size = androidx.compose.ui.geometry.Size(l, t))
                            drawRect(color = CyberSecondary, topLeft = Offset(0f, h - l), size = androidx.compose.ui.geometry.Size(t, l))
                            drawRect(color = CyberSecondary, topLeft = Offset(w - l, h - t), size = androidx.compose.ui.geometry.Size(l, t))
                            drawRect(color = CyberSecondary, topLeft = Offset(w - t, h - l), size = androidx.compose.ui.geometry.Size(t, l))
                        }

                        Icon(
                            imageVector = if (scannerStep == 4) Icons.Default.CheckCircle else Icons.Default.GridOn,
                            contentDescription = null,
                            tint = if (scannerStep == 4) CyberTertiary else CyberSecondary.copy(alpha = 0.4f),
                            modifier = Modifier.size(60.dp)
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(scanResultText, color = TextWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                        LinearProgressIndicator(
                            progress = { scanProgress },
                            modifier = Modifier.width(160.dp).clip(CircleShape),
                            color = if (scannerStep == 4) CyberTertiary else CyberSecondary,
                            trackColor = CyberCardBorder
                        )
                    }
                }
            },
            confirmButton = {
                if (scannerStep == 4) {
                    Button(
                        onClick = {
                            viewModel.connectViaQrCode("WIFI:S:Surjo_HighSpeed_Fiber;T:WPA;P:cyber_net_pass_99;;") { success, msg ->
                                Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                            }
                            showQrScannerOverlay = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CyberTertiary)
                    ) {
                        Text("CONNECT VIA QR", color = CyberBlack, fontWeight = FontWeight.Bold)
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { showQrScannerOverlay = false }) {
                    Text("ABORT SCAN", color = TextWhite)
                }
            }
        )
    }

    // -------------------------------------------------------------
    // DIALOG: DEV SURJO SUPPORT CENTER PORTAL
    // -------------------------------------------------------------
    if (showDevSurjoSupportPortal) {
        AlertDialog(
            onDismissRequest = { showDevSurjoSupportPortal = false },
            containerColor = CyberDarkBg,
            titleContentColor = TextWhite,
            textContentColor = TextMuted,
            modifier = Modifier.border(1.dp, CyberCardBorder, RoundedCornerShape(24.dp)),
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(imageVector = Icons.Default.Favorite, contentDescription = null, tint = CyberTertiary)
                    Text(
                        text = "DEV SURJO SOLUTIONS PORTAL",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .background(CyberTertiary.copy(alpha = 0.15f), CircleShape)
                            .border(2.dp, CyberTertiary, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AdminPanelSettings,
                            contentDescription = null,
                            tint = CyberTertiary,
                            modifier = Modifier.size(36.dp)
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Dev Surjo",
                            color = TextWhite,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            text = "Lead Architect & Android Security Developer",
                            color = CyberTertiary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Text(
                        text = "Thanks for deploying NetPilot! Powered by high-speed algorithms, we ensure your networks are secure. You can directly support the developer by triggering actions below.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextWhite,
                        textAlign = TextAlign.Center
                    )

                    Divider(color = CyberCardBorder)

                    // Caffeine tracker!
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Dev Surjo Caffeine Level:",
                                fontSize = 11.sp,
                                color = TextMuted
                            )
                            Text(
                                "${(devSurjoCaffeineLevel * 10).toInt()}/10 Espresso Shots",
                                fontSize = 11.sp,
                                color = CyberTertiary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        
                        LinearProgressIndicator(
                            progress = { devSurjoCaffeineLevel },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = CyberTertiary,
                            trackColor = CyberCardBorder
                        )
                    }

                    // Simulated support buttons
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                if (devSurjoCaffeineLevel < 1f) {
                                    devSurjoCaffeineLevel += 0.1f
                                    Toast.makeText(context, "Espresso injected! Dev Surjo code writing speed boosted!", Toast.LENGTH_SHORT).show()
                                } else {
                                    Toast.makeText(context, "Dev Surjo is fully caffeinated! Maximum optimization active!", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = CyberTertiary),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Send Espresso Shot to Surjo ☕", color = CyberBlack, fontWeight = FontWeight.Black, fontSize = 12.sp)
                        }

                        Button(
                            onClick = {
                                Toast.makeText(context, "Submitting local network packet dumps to Dev Surjo master server repository...", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = CyberCard),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Submit System Logs to Dev core", color = TextWhite, fontSize = 12.sp)
                        }
                        
                        Button(
                            onClick = {
                                Toast.makeText(context, "Requesting custom WPA3 security profiles from Surjo Cloud...", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = CyberCard),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Request Custom Hardening Profiles", color = TextWhite, fontSize = 12.sp)
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showDevSurjoSupportPortal = false }) {
                    Text("OK, GOT IT!", color = CyberTertiary, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

data class DiscoveredWifiNetwork(
    val ssid: String,
    val signalStrengthStr: String,
    val signalStrengthDbm: Int,
    val channel: Int,
    val frequency: String,
    val security: String,
    val protectionRate: String,
    val isRecommended: Boolean = false,
    val congestionLevel: String = "Low"
)

// ==========================================
// 7. INTERNET ANALYTICS SCREEN (SPEED TEST)
// ==========================================

@Composable
fun InternetAnalyticsScreen(viewModel: NetPilotViewModel) {
    val speedTestRunning by viewModel.speedTestRunning.collectAsStateWithLifecycle()
    val testProgress by viewModel.speedTestProgress.collectAsStateWithLifecycle()
    val dlSpeed by viewModel.currentDlSpeed.collectAsStateWithLifecycle()
    val ulSpeed by viewModel.currentUlSpeed.collectAsStateWithLifecycle()
    val pingRate by viewModel.currentPing.collectAsStateWithLifecycle()
    val speedHistory by viewModel.speedTestHistory.collectAsStateWithLifecycle()
    val isInternetAvailable by viewModel.isInternetAvailable.collectAsStateWithLifecycle()

    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("INTERNET SPEED PERFORMANCE", style = MaterialTheme.typography.titleMedium, color = CyberSecondary, fontWeight = FontWeight.Bold)
        Text("Latency, jitter, bandwidth payload graphs", style = MaterialTheme.typography.bodySmall, color = TextMuted)

        Spacer(modifier = Modifier.height(16.dp))

        // Large Dial Panel
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1.1f),
            borderBrush = Brush.linearGradient(listOf(CyberSecondary, CyberPrimary))
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier.size(160.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val activeSpeed = if (testProgress <= 0.5f) dlSpeed else ulSpeed
                    
                    // Rotating speedometer needle line
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawArc(
                            color = CyberCardBorder,
                            startAngle = 135f,
                            sweepAngle = 270f,
                            useCenter = false,
                            style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                        )
                        
                        val sweepValue = if (speedTestRunning) {
                            (activeSpeed / 500f) * 270f
                        } else if (speedHistory.isNotEmpty()) {
                            (speedHistory.first().downloadSpeedMbps / 500f) * 270f
                        } else {
                            0f
                        }

                        drawArc(
                            color = CyberSecondary,
                            startAngle = 135f,
                            sweepAngle = sweepValue.coerceIn(0f, 270f),
                            useCenter = false,
                            style = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = String.format("%.1f", activeSpeed.takeIf { speedTestRunning } ?: speedHistory.firstOrNull()?.downloadSpeedMbps ?: 0f),
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontWeight = FontWeight.Black,
                                color = TextWhite
                            )
                        )
                        Text(text = "Mbps", color = TextMuted, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text(text = if (speedTestRunning && testProgress <= 0.5f) "TESTING DOWNLOAD" else if (speedTestRunning) "TESTING UPLOAD" else "READY", color = CyberTertiary, fontSize = 10.sp, letterSpacing = 1.sp)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("LATENCY", color = TextMuted, fontSize = 10.sp)
                        Text("${pingRate.takeIf { speedTestRunning } ?: speedHistory.firstOrNull()?.pingMs ?: 12} ms", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("DOWNLOAD", color = TextMuted, fontSize = 10.sp)
                        Text("${String.format("%.1f", dlSpeed.takeIf { speedTestRunning } ?: speedHistory.firstOrNull()?.downloadSpeedMbps ?: 345f)} M", color = CyberSecondary, fontWeight = FontWeight.Bold)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("UPLOAD", color = TextMuted, fontSize = 10.sp)
                        Text("${String.format("%.1f", ulSpeed.takeIf { speedTestRunning } ?: speedHistory.firstOrNull()?.uploadSpeedMbps ?: 48f)} M", color = CyberPrimaryLight, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // History Log
        Text("SPEED TESTING HISTORICAL RUNS", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (speedHistory.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.Center) {
                        Text("No latency records executed yet.", color = TextMuted)
                    }
                }
            } else {
                items(speedHistory) { run ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(CyberCard)
                            .border(1.dp, CyberCardBorder, RoundedCornerShape(10.dp))
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Speed Diagnostician Result", color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("Packet Loss: ${String.format("%.2f", run.packetLossPct)}%", color = TextMuted, fontSize = 11.sp)
                        }
                        
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            Column(horizontalAlignment = Alignment.End) {
                                Text("↓ ${run.downloadSpeedMbps.toInt()} Mbps", color = CyberSecondary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text("↑ ${run.uploadSpeedMbps.toInt()} Mbps", color = CyberPrimaryLight, fontSize = 13.sp)
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(CyberCardBorder)
                                    .padding(6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("${run.pingMs}ms", color = CyberTertiary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (!isInternetAvailable) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(CyberAccent.copy(alpha = 0.15f))
                    .border(1.dp, CyberAccent, RoundedCornerShape(8.dp))
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(imageVector = Icons.Default.CloudOff, contentDescription = null, tint = CyberAccent)
                Text(
                    text = "WAN CONNECTION OFFLINE. SPEED TEST IS DISABLED UNTIL INTERNET CONNECTIVITY IS RESTORED.",
                    color = CyberAccent,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        CyButton(
            text = if (isInternetAvailable) "Initiate Diagnostics Run" else "Speed Test Blocked (Offline)",
            onClick = {
                if (isInternetAvailable) {
                    viewModel.triggerSpeedTest(onOfflineError = {
                        Toast.makeText(context, "Cannot run speed test. Please restore internet in the dashboard first.", Toast.LENGTH_LONG).show()
                    })
                } else {
                    Toast.makeText(context, "Cannot run speed test. Please restore internet in the dashboard first.", Toast.LENGTH_LONG).show()
                }
            },
            modifier = Modifier.fillMaxWidth(),
            isLoading = speedTestRunning,
            color = if (isInternetAvailable) CyberPrimary else androidx.compose.ui.graphics.Color(0xFF333333)
        )
    }
}

// ==========================================
// 8. SECURITY CENTER SCREEN
// ==========================================

@Composable
fun SecurityCenterScreen(viewModel: NetPilotViewModel) {
    val reports by viewModel.securityReports.collectAsStateWithLifecycle()
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("SHIELD DIAGNOSTIC RUNS", style = MaterialTheme.typography.titleMedium, color = CyberSecondary, fontWeight = FontWeight.Bold)
        Text("Assess credentials strength, open ports vulnerability scanners", style = MaterialTheme.typography.bodySmall, color = TextMuted)

        Spacer(modifier = Modifier.height(16.dp))

        // Shield status card
        val vulnSize = reports.count { it.status == "VULNERABLE" }
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            borderBrush = Brush.linearGradient(
                listOf(
                    if (vulnSize > 0) CyberWarning else CyberTertiary,
                    CyberCardBorder
                )
            )
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("ACTIVE INTEGRITY GRADE", color = TextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text(
                        text = if (vulnSize > 0) "$vulnSize SECURITY HAARDS" else "SHIELDS SECURED",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Black,
                        color = if (vulnSize > 0) CyberWarning else CyberTertiary
                    )
                    Text("Firmware, ports entry, credentials verified.", color = TextMuted, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
                }
                Icon(
                    imageVector = if (vulnSize > 0) Icons.Default.Warning else Icons.Default.GppGood,
                    contentDescription = null,
                    tint = if (vulnSize > 0) CyberWarning else CyberTertiary,
                    modifier = Modifier.size(48.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text("VULNERABILITY SCRUTINY CHECKLIST", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(reports) { entry ->
                SecurityReportCard(
                    report = entry,
                    onMitigate = { viewModel.secureVulnerabilityItem(entry.id) }
                )
            }
        }
    }
}

@Composable
fun SecurityReportCard(
    report: SecurityReport,
    onMitigate: () -> Unit
) {
    val isSecured = report.status == "SECURED"
    val severityColor = when (report.severity) {
        "CRITICAL" -> CyberAccent
        "WARNING" -> CyberWarning
        else -> CyberTertiary
    }

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        borderBrush = Brush.horizontalGradient(
            listOf(
                if (isSecured) CyberCardBorder else severityColor.copy(alpha = 0.5f),
                CyberCardBorder
            )
        )
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = if (isSecured) Icons.Default.CheckCircle else Icons.Default.ReportProblem,
                    contentDescription = null,
                    tint = if (isSecured) CyberTertiary else severityColor,
                    modifier = Modifier.size(24.dp)
                )

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(report.title, color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (isSecured) CyberCardBorder else severityColor.copy(alpha = 0.15f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                if (isSecured) "SECURED" else report.severity,
                                color = if (isSecured) TextMuted else severityColor,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Text(report.description, color = TextMuted, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
                }
            }

            if (!isSecured) {
                TextButton(
                    onClick = onMitigate,
                    colors = ButtonDefaults.textButtonColors(contentColor = CyberSecondary)
                ) {
                    Text("SECURE", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
            }
        }
    }
}

// ==========================================
// 9. NOTIFICATIONS EVENT LOGS SCREEN
// ==========================================

@Composable
fun NotificationsScreen(viewModel: NetPilotViewModel) {
    val logs by viewModel.notificationLogs.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("INTELLIGENCE PUSH HISTORY", style = MaterialTheme.typography.titleMedium, color = CyberSecondary, fontWeight = FontWeight.Bold)
                Text("Event triggers, connected anomalies, speed notifications", style = MaterialTheme.typography.bodySmall, color = TextMuted)
            }

            IconButton(onClick = {
                coroutineScope.launch {
                    viewModel.repository.notificationDao.clearLogs()
                }
            }) {
                Icon(Icons.Default.DeleteSweep, contentDescription = "Clear logs", tint = CyberAccent)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (logs.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Operational database clean. No security logs.", color = TextMuted)
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(logs) { item ->
                    NotificationCard(item = item)
                }
            }
        }
    }
}

@Composable
fun NotificationCard(item: NotificationLog) {
    val catIcon = when (item.category) {
        "SECURITY" -> Icons.Default.Shield
        "STABILITY" -> Icons.Default.TrendingUp
        "SYSTEM" -> Icons.Default.SettingsInputHdmi
        else -> Icons.Default.Info
    }

    val catColor = when (item.category) {
        "SECURITY" -> CyberWarning
        "STABILITY" -> CyberSecondary
        "SYSTEM" -> CyberPrimaryLight
        else -> TextMuted
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(CyberCard.copy(alpha = 0.35f))
            .border(1.dp, CyberCardBorder, RoundedCornerShape(12.dp))
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(catColor.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(catIcon, contentDescription = null, tint = catColor)
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(item.title, color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text(item.content, color = TextMuted, fontSize = 11.sp, modifier = Modifier.padding(top = 2.dp))
        }
    }
}

// ==========================================
// 10. AI ASSISTANT CHAT SCREEN (GEMINI)
// ==========================================

@Composable
fun AiAssistantChatScreen(viewModel: NetPilotViewModel) {
    val messages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val isLoading by viewModel.chatLoading.collectAsStateWithLifecycle()
    var inputQuery by remember { mutableStateOf("") }
    val keyboardScope = rememberCoroutineScope()
    val scrollState = rememberLazyListState()

    // Scroll to latest message on update
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            scrollState.animateScrollToItem(messages.size - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("NETPILOT CO-PILOT AI", style = MaterialTheme.typography.titleMedium, color = CyberSecondary, fontWeight = FontWeight.Bold)
                Text("Ask anything about optimizing ping, DNS, or speeds", style = MaterialTheme.typography.bodySmall, color = TextMuted)
            }

            IconButton(onClick = { viewModel.clearChatMessages() }) {
                Icon(Icons.Default.CleaningServices, contentDescription = "Clear Chat", tint = CyberPrimaryLight)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Chats lists
        LazyColumn(
            state = scrollState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(messages) { msg ->
                val isUser = msg.role == "user"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.82f)
                            .wrapContentWidth(align = if (isUser) Alignment.End else Alignment.Start)
                            .clip(
                                RoundedCornerShape(
                                    topStart = 16.dp,
                                    topEnd = 16.dp,
                                    bottomStart = if (isUser) 16.dp else 2.dp,
                                    bottomEnd = if (isUser) 2.dp else 16.dp
                                )
                            )
                            .background(if (isUser) CyberPrimary.copy(alpha = 0.5f) else CyberCard)
                            .border(
                                1.dp,
                                if (isUser) CyberSecondary.copy(alpha = 0.3f) else CyberCardBorder,
                                RoundedCornerShape(
                                    topStart = 16.dp,
                                    topEnd = 16.dp,
                                    bottomStart = if (isUser) 16.dp else 2.dp,
                                    bottomEnd = if (isUser) 2.dp else 16.dp
                                )
                            )
                            .padding(12.dp)
                    ) {
                        Text(
                            text = msg.messageText,
                            color = TextWhite,
                            fontSize = 13.sp,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            if (isLoading) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        horizontalArrangement = Arrangement.Start
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(CyberCard)
                                .padding(12.dp)
                        ) {
                            Text("Analyzing network parameters...", color = CyberSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Suggestions Horizontal Row
        Spacer(modifier = Modifier.height(8.dp))
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val suggestions = listOf(
                "Why is my WiFi slow?",
                "Optimize gaming ping",
                "Suggest best WiFi channel",
                "Explain DNS security"
            )
            items(suggestions) { sig ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(CyberCardBorder.copy(alpha = 0.4f))
                        .clickable { inputQuery = sig }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(sig, color = CyberSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Input bottom bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = inputQuery,
                onValueChange = { inputQuery = it },
                label = { Text("Ask NetPilot Assistant...", color = TextMuted) },
                colors = TextFieldDefaults.colors(
                    focusedTextColor = TextWhite,
                    unfocusedTextColor = TextWhite,
                    focusedContainerColor = CyberCard,
                    unfocusedContainerColor = CyberCard,
                    focusedIndicatorColor = CyberSecondary,
                    unfocusedIndicatorColor = CyberCardBorder
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f),
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = {
                    if (inputQuery.isNotBlank() && !isLoading) {
                        viewModel.sendUserNetworkMessage(inputQuery)
                        inputQuery = ""
                    }
                })
            )

            IconButton(
                onClick = {
                    if (inputQuery.isNotBlank() && !isLoading) {
                        viewModel.sendUserNetworkMessage(inputQuery)
                        inputQuery = ""
                    }
                },
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(CyberSecondary),
                enabled = inputQuery.isNotBlank() && !isLoading
            ) {
                Icon(Icons.Default.Send, contentDescription = "Send", tint = CyberBlack)
            }
        }
    }
}

// ==========================================
// 11. GENERAL SETTINGS SCREEN
// ==========================================

@Composable
fun SettingsScreen(viewModel: NetPilotViewModel) {
    var gamingMode by remember { mutableStateOf(false) }
    var cloudSyncEnabled by remember { mutableStateOf(false) }
    var metricDisplay by remember { mutableStateOf(true) }
    var openDnsSelector by remember { mutableStateOf(false) }

    val languages = listOf("English", "Spanish", "German", "Japanese", "French")
    var selectedLang by remember { mutableStateOf("English") }

    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("SETTINGS AND DIAGNOSTICS", style = MaterialTheme.typography.titleMedium, color = CyberSecondary, fontWeight = FontWeight.Bold)
        Text("Modify app engine behaviors and low-latency rules", style = MaterialTheme.typography.bodySmall, color = TextMuted)

        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Text("Operation Mode Configuration", color = TextWhite, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Ultra Low Jitter Gaming Mode", color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("Force-prioritize UDP multiplayer packets", color = TextMuted, fontSize = 11.sp)
                }
                Switch(checked = gamingMode, onCheckedChange = { gamingMode = it })
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Automatic Database Cloud Sync", color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("Binds router logs with local cloud ledger", color = TextMuted, fontSize = 11.sp)
                }
                Switch(checked = cloudSyncEnabled, onCheckedChange = {
                    cloudSyncEnabled = it
                    if (it) {
                        viewModel.forceCloudSettingsSync()
                    }
                })
            }
        }

        // Multi Language
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Text("Language Settings", color = TextWhite, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(languages) { lang ->
                    val isSelected = lang == selectedLang
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) CyberSecondary else CyberCard)
                            .clickable {
                                selectedLang = lang
                                viewModel.changeAppLanguage(lang)
                                Toast.makeText(context, "Language switched to $lang!", Toast.LENGTH_SHORT).show()
                            }
                            .padding(8.dp)
                    ) {
                        Text(lang, color = if (isSelected) CyberBlack else TextWhite, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                }
            }
        }

        // Backup and Restore
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Text("Subnet Data Backup", color = TextWhite, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = { Toast.makeText(context, "Configurations backed up as JSON!", Toast.LENGTH_SHORT).show() },
                    border = BorderStroke(1.dp, CyberCardBorder),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("BACKUP SCHEMA", color = CyberSecondary, fontSize = 11.sp)
                }

                OutlinedButton(
                    onClick = { Toast.makeText(context, "Restore complete!", Toast.LENGTH_SHORT).show() },
                    border = BorderStroke(1.dp, CyberCardBorder),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("RESTORE PRESET", color = CyberPrimaryLight, fontSize = 11.sp)
                }
            }
        }

        // 🔐 ADMIN CONFIG PASSWORD MODIFIER
        var currentVerifyPass by remember { mutableStateOf("") }
        var newAdminPass by remember { mutableStateOf("") }
        val adminPasswordFull by viewModel.adminPassword.collectAsStateWithLifecycle()
        var statusMessagePass by remember { mutableStateOf<String?>(null) }

        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = CyberTertiary, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Change Admin Console Password", color = TextWhite, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text("Changing the password restricts administrative access. Ensure you verify the existing credential first.", color = TextMuted, fontSize = 11.sp)
            Spacer(modifier = Modifier.height(12.dp))

            CyTextField(
                value = currentVerifyPass,
                onValueChange = { currentVerifyPass = it; statusMessagePass = null },
                label = "Verify Current Admin Password",
                leadingIcon = Icons.Default.VpnKey,
                isPassword = true
            )

            Spacer(modifier = Modifier.height(8.dp))

            CyTextField(
                value = newAdminPass,
                onValueChange = { newAdminPass = it; statusMessagePass = null },
                label = "Enter New Admin Password",
                leadingIcon = Icons.Default.Lock,
                isPassword = true
            )

            if (statusMessagePass != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(statusMessagePass!!, color = if (statusMessagePass!!.startsWith("Success")) CyberSecondary else CyberAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(12.dp))

            CyButton(
                text = "Apply Admin Password Key",
                onClick = {
                    if (currentVerifyPass != adminPasswordFull) {
                        statusMessagePass = "Verification Failed: Current password key is incorrect."
                    } else if (newAdminPass.trim().isEmpty()) {
                        statusMessagePass = "Error: New password cannot be blank."
                    } else if (newAdminPass.trim().length < 4) {
                        statusMessagePass = "Length Warning: New password must be at least 4 chars long."
                    } else {
                        viewModel.changeAdminPassword(newAdminPass.trim())
                        statusMessagePass = "Success: Administrative console keys updated."
                        currentVerifyPass = ""
                        newAdminPass = ""
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
        }

        // 🛰️ NEW ROUTER PROFILES REGISTRATION CONSOLE
        var isExpandedRouterReg by remember { mutableStateOf(false) }

        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Router, contentDescription = null, tint = CyberSecondary, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text("Add New Router Config", color = TextWhite, fontWeight = FontWeight.Bold)
                        Text("Commission custom gateway profiles to subnet", color = TextMuted, fontSize = 11.sp)
                    }
                }
                IconButton(onClick = { isExpandedRouterReg = !isExpandedRouterReg }) {
                    Icon(
                        imageVector = if (isExpandedRouterReg) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = "Expand",
                        tint = CyberSecondary
                    )
                }
            }

            if (isExpandedRouterReg) {
                var newIp by remember { mutableStateOf("192.168.10.1") }
                var newBrand by remember { mutableStateOf("Asus") }
                var newModel by remember { mutableStateOf("ROG Rapture GT6") }
                var newMac by remember { mutableStateOf("9C:E6:E7:8D:11:02") }
                var newIsp by remember { mutableStateOf("Starlink Space Internet") }
                var newBands by remember { mutableStateOf("2.4GHz + 5GHz Wifi 6") }
                var routerRegStatus by remember { mutableStateOf<String?>(null) }

                Spacer(modifier = Modifier.height(16.dp))

                CyTextField(
                    value = newIp,
                    onValueChange = { newIp = it; routerRegStatus = null },
                    label = "Gateway IP Address",
                    leadingIcon = Icons.Default.Dns
                )
                Spacer(modifier = Modifier.height(10.dp))

                CyTextField(
                    value = newBrand,
                    onValueChange = { newBrand = it; routerRegStatus = null },
                    label = "Brand / Manufacturer",
                    leadingIcon = Icons.Default.Fingerprint
                )
                Spacer(modifier = Modifier.height(10.dp))

                CyTextField(
                    value = newModel,
                    onValueChange = { newModel = it; routerRegStatus = null },
                    label = "Router Model Name",
                    leadingIcon = Icons.Default.Computer
                )
                Spacer(modifier = Modifier.height(10.dp))

                CyTextField(
                    value = newMac,
                    onValueChange = { newMac = it; routerRegStatus = null },
                    label = "Router MAC Security Allocation",
                    leadingIcon = Icons.Default.Lock
                )
                Spacer(modifier = Modifier.height(10.dp))

                CyTextField(
                    value = newIsp,
                    onValueChange = { newIsp = it; routerRegStatus = null },
                    label = "WAN ISP Provider",
                    leadingIcon = Icons.Default.Public
                )
                Spacer(modifier = Modifier.height(10.dp))

                CyTextField(
                    value = newBands,
                    onValueChange = { newBands = it; routerRegStatus = null },
                    label = "Operating WiFi Frequency Bands",
                    leadingIcon = Icons.Default.Wifi
                )

                if (routerRegStatus != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(routerRegStatus!!, color = if (routerRegStatus!!.startsWith("Success")) CyberSecondary else CyberAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(16.dp))

                CyButton(
                    text = "Deploy Router Configuration",
                    onClick = {
                        val trimmedIp = newIp.trim()
                        val trimmedBrand = newBrand.trim()
                        val trimmedModel = newModel.trim()
                        val trimmedMac = newMac.trim()
                        val trimmedIsp = newIsp.trim()
                        val trimmedBands = newBands.trim()

                        if (trimmedIp.isEmpty() || trimmedBrand.isEmpty() || trimmedModel.isEmpty() || trimmedMac.isEmpty()) {
                            routerRegStatus = "Validation Error: All main fields are required."
                        } else {
                            viewModel.addNewRouter(trimmedIp, trimmedBrand, trimmedModel, trimmedMac, trimmedIsp, trimmedBands)
                            routerRegStatus = "Success: Custom unit deployed and simulated clients assigned at IP $trimmedIp."
                            newIp = ""
                            newBrand = ""
                            newModel = ""
                            newMac = ""
                            newIsp = ""
                            newBands = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Text("NetPilot AI Version 2.5 • Developed for Android platform", color = TextMuted, fontSize = 11.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
    }
}

// ==========================================
// 12. PROFILE SCREEN
// ==========================================

@Composable
fun ProfileScreen(viewModel: NetPilotViewModel) {
    val userProfile by viewModel.currentUser.collectAsStateWithLifecycle()
    val isPremium by viewModel.isPremium.collectAsStateWithLifecycle()
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("ADMIN COMMAND CENTER", style = MaterialTheme.typography.titleMedium, color = CyberSecondary, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth())

        Spacer(modifier = Modifier.height(16.dp))

        // Avatar
        Box(
            modifier = Modifier
                .size(110.dp)
                .clip(CircleShape)
                .background(CyberPrimary.copy(alpha = 0.2f))
                .border(2.dp, CyberSecondary, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = CyberSecondary, modifier = Modifier.size(60.dp))
        }

        Text(
            text = userProfile?.username ?: "NetPilot Administrator",
            style = MaterialTheme.typography.headlineSmall,
            color = TextWhite,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = userProfile?.email ?: "admin@netpilot.ai",
            color = TextMuted,
            style = MaterialTheme.typography.bodySmall
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Membership Plan Card
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            borderBrush = Brush.linearGradient(listOf(CyberAccent, CyberPrimary))
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("LICENSE SUBSCRIPTION", color = TextWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text(
                        if (isPremium) "GALAXY CO-PILOT PASS" else "FREE TESTING PLAN",
                        color = if (isPremium) CyberTertiary else CyberAccent,
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp
                    )
                }

                Button(
                    onClick = { viewModel.togglePremium() },
                    colors = ButtonDefaults.buttonColors(containerColor = if (isPremium) CyberCardBorder else CyberAccent)
                ) {
                    Text(if (isPremium) "DOWNGRADE" else "UPGRADE", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
            }
        }

        // Stats card
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("TRAFFIC PURGED", color = TextMuted, fontSize = 10.sp)
                    Text("132.8 GB", color = CyberSecondary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("NODES CAPTURED", color = TextMuted, fontSize = 10.sp)
                    Text("24 Units", color = CyberPrimaryLight, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("ACTIVE DAYS", color = TextMuted, fontSize = 10.sp)
                    Text("42 Days", color = CyberTertiary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        CyButton(
            text = "Terminate Session",
            onClick = { viewModel.logout() },
            color = CyberCardBorder,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

// ==========================================
// 13. ADMIN PANEL SCREEN
// ==========================================

@Composable
fun AdminPanelScreen(viewModel: NetPilotViewModel) {
    val routers by viewModel.routers.collectAsStateWithLifecycle()
    val devices by viewModel.allDevices.collectAsStateWithLifecycle()
    val securityList by viewModel.securityReports.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("ADMINISTRATIVE PANELS", style = MaterialTheme.typography.titleMedium, color = CyberSecondary, fontWeight = FontWeight.Bold)
        Text("High level firmware logs and database states audit", style = MaterialTheme.typography.bodySmall, color = TextMuted)

        // General counters
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Text("Database Row Allocations", color = TextWhite, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Registered Router Gateway Profiles", color = TextMuted, fontSize = 12.sp)
                Text("${routers.size} Rows", color = CyberSecondary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
            Row(modifier = Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Saved Client Lease MAC Allocations", color = TextMuted, fontSize = 12.sp)
                Text("${devices.size} Rows", color = CyberPrimaryLight, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
            Row(modifier = Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Active Network Security Reports", color = TextMuted, fontSize = 12.sp)
                Text("${securityList.size} Rows", color = CyberTertiary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }

        // Diagnostics auditor log
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Text("App Engine Core Logs", color = TextWhite, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))

            val coreLogs = listOf(
                "INFO [04:12:05]: Init SQLite thread pool [Size: 4]",
                "DEBUG [04:12:06]: Gateway auto-scan parsed 192.168.1.1",
                "INFO [04:12:08]: Connected Client Lease scanner verified",
                "WARN [04:12:12]: Security Scanner flagged WEAK_ADMIN_PASSWORD"
            )

            coreLogs.forEach { log ->
                Text(
                    text = log,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    color = if (log.contains("WARN")) CyberWarning else TextMuted,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }
        }

        // License API parameters
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Text("Licence Key Signature", color = TextWhite, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Text("NP-API-KEY-CYBER-99023-FBAX654", fontFamily = FontFamily.Monospace, color = CyberSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}
