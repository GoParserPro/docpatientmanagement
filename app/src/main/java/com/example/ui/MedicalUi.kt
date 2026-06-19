package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.*
import com.example.ui.theme.*
import com.example.viewmodel.MedicalViewModel
import com.example.viewmodel.Screen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedicalAppContent(viewModel: MedicalViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val toastMsg by viewModel.toastMessage.collectAsState(initial = "")
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(toastMsg) {
        if (toastMsg.isNotEmpty()) {
            snackbarHostState.showSnackbar(
                message = toastMsg,
                duration = SnackbarDuration.Short
            )
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            if (currentScreen != Screen.Welcome) {
                TopAppBar(
                    title = {
                        Text(
                            text = when (currentScreen) {
                                is Screen.PatientDashboard -> "Patient Workspace"
                                is Screen.DoctorDashboard -> "Doctor Workspace"
                                is Screen.BookAppointment -> "Request Appointment"
                                is Screen.DoctorPatientHistory -> "Patient Registries"
                                is Screen.DoctorUpdateHistory -> "Add Clinic Diagnosis"
                                is Screen.DoctorGenerateBill -> "Generate Hospital Bill"
                                is Screen.PatientLogin -> "Patient Sign In"
                                is Screen.PatientRegister -> "Register Patient Profile"
                                is Screen.DoctorLogin -> "Doctor Sign In"
                                is Screen.DoctorRegister -> "Register Doctor Profile"
                                else -> "CareFlow Medical"
                            },
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = TealPrimary,
                        titleContentColor = Color.White,
                        navigationIconContentColor = Color.White,
                        actionIconContentColor = Color.White
                    ),
                    navigationIcon = {
                        IconButton(
                            onClick = { viewModel.navigateBack() },
                            modifier = Modifier.testTag("app_bar_back_button")
                        ) {
                            Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Go Back")
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = { viewModel.logout() },
                            modifier = Modifier.testTag("app_bar_logout_button")
                        ) {
                            Icon(imageVector = Icons.Default.ExitToApp, contentDescription = "Log Out")
                        }
                    }
                )
            }
        },
        contentWindowInsets = WindowInsets.safeDrawing
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
        ) {
            when (val screen = currentScreen) {
                is Screen.Welcome -> WelcomeScreen(viewModel)
                is Screen.PatientLogin -> PatientLoginScreen(viewModel)
                is Screen.PatientRegister -> PatientRegisterScreen(viewModel)
                is Screen.DoctorLogin -> DoctorLoginScreen(viewModel)
                is Screen.DoctorRegister -> DoctorRegisterScreen(viewModel)
                is Screen.PatientDashboard -> PatientDashboardScreen(viewModel)
                is Screen.DoctorDashboard -> DoctorDashboardScreen(viewModel)
                is Screen.BookAppointment -> BookAppointmentScreen(viewModel)
                is Screen.DoctorUpdateHistory -> DoctorUpdateHistoryScreen(viewModel, screen.appointmentId)
                is Screen.DoctorGenerateBill -> DoctorGenerateBillScreen(viewModel, screen.appointmentId)
                is Screen.DoctorPatientHistory -> DoctorPatientHistoryScreen(viewModel)
                else -> WelcomeScreen(viewModel)
            }
        }
    }
}

// ---------------------------------------------------------------------------------------------------------------------
// 1. WELCOME SCREEN
// ---------------------------------------------------------------------------------------------------------------------
@Composable
fun WelcomeScreen(viewModel: MedicalViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // App Hero Banner Image
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .clip(RoundedCornerShape(16.dp))
                .border(2.dp, TealSecondary.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_medical_banner),
                contentDescription = "CareFlow Medical Banner",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.60f))
                        )
                    )
            )
            Text(
                text = "CareFlow Medical",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Modern Clinic Management System",
            fontSize = 22.sp,
            fontWeight = FontWeight.ExtraBold,
            color = TealPrimary,
            textAlign = TextAlign.Center
        )

        Text(
            text = "An offline-first clinic ecosystem structured with high-performance digital patient registries, treatment logs, and transparent invoicing.",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp, bottom = 32.dp)
        )

        // Database Onboarding Help Notice Description (Runs easily out of the box)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp),
            colors = CardDefaults.cardColors(containerColor = TealSecondary.copy(alpha = 0.08f)),
            border = BorderStroke(1.dp, TealPrimary.copy(alpha = 0.2f))
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "Database Mode Info",
                    tint = TealPrimary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Self-Contained SQLite Active: The app operates completely offline out of the box. No external cloud keys required!",
                    fontSize = 12.sp,
                    color = TealPrimary,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        // Action Options
        Text(
            text = "SELECT YOUR WORKSPACE",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            modifier = Modifier.padding(bottom = 16.dp)
        )

        Button(
            onClick = { viewModel.navigateTo(Screen.PatientLogin) },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("welcome_patient_workspace"),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = TealPrimary)
        ) {
            Icon(Icons.Default.Person, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(10.dp))
            Text("Patient Workspace", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }

        Spacer(modifier = Modifier.height(14.dp))

        Button(
            onClick = { viewModel.navigateTo(Screen.DoctorLogin) },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("welcome_doctor_workspace"),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = BlueSecondary)
        ) {
            Icon(Icons.Default.AccountBox, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(10.dp))
            Text("Doctor Workspace", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
    }
}

// ---------------------------------------------------------------------------------------------------------------------
// 2. PATIENT LOGIN SCREEN
// ---------------------------------------------------------------------------------------------------------------------
@Composable
fun PatientLoginScreen(viewModel: MedicalViewModel) {
    var email by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.Person,
            contentDescription = null,
            tint = TealPrimary,
            modifier = Modifier.size(64.dp)
        )
        
        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Welcome Back, Patient",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = TealPrimary
        )
        Text(
            text = "Enter your registered email to view your profiles, book appointments, and check treatment logs.",
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            modifier = Modifier.padding(vertical = 8.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Log In Email Address") },
            placeholder = { Text("e.g. rehan@patient.com") },
            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = TealPrimary) },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("patient_login_email_input"),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                if (email.isBlank()) {
                    viewModel.showMessage("Please fill in email!")
                    return@Button
                }
                loading = true
                viewModel.loginPatient(email) {
                    loading = false
                }
            },
            enabled = !loading,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("patient_login_submit_button"),
            colors = ButtonDefaults.buttonColors(containerColor = TealPrimary)
        ) {
            if (loading) {
                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
            } else {
                Text("Verify Identity", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        TextButton(
            onClick = { viewModel.navigateTo(Screen.PatientRegister) },
            modifier = Modifier.testTag("link_patient_register_screen")
        ) {
            Text("Don't have an profile yet? Register Patient Profile here", color = TealPrimary)
        }
    }
}

// ---------------------------------------------------------------------------------------------------------------------
// 3. PATIENT REGISTER SCREEN
// ---------------------------------------------------------------------------------------------------------------------
@Composable
fun PatientRegisterScreen(viewModel: MedicalViewModel) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("Male") }
    var bloodGroup by remember { mutableStateOf("O+") }
    var loading by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Create Patient Profile",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = TealPrimary,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
        Text(
            text = "Please enter correctly to compile medical charts securely.",
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            modifier = Modifier.padding(bottom = 24.dp),
            textAlign = TextAlign.Center
        )

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Full Name") },
            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = TealPrimary) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
                .testTag("patient_reg_name_input"),
            singleLine = true
        )

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email Address") },
            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = TealPrimary) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
                .testTag("patient_reg_email_input"),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            singleLine = true
        )

        OutlinedTextField(
            value = phone,
            onValueChange = { phone = it },
            label = { Text("Phone Number") },
            leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = TealPrimary) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
                .testTag("patient_reg_phone_input"),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            singleLine = true
        )

        OutlinedTextField(
            value = age,
            onValueChange = { age = it },
            label = { Text("Age (Years)") },
            leadingIcon = { Icon(Icons.Default.DateRange, contentDescription = null, tint = TealPrimary) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
                .testTag("patient_reg_age_input"),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true
        )

        // Gender Selection (Horizontal Scroll Row)
        Text(
            text = "Gender Profile",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = TealPrimary,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            listOf("Male", "Female", "Other").forEach { g ->
                val isSelected = gender == g
                OutlinedButton(
                    onClick = { gender = g },
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 4.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (isSelected) TealPrimary.copy(alpha = 0.12f) else Color.Transparent
                    ),
                    border = BorderStroke(1.5.dp, if (isSelected) TealPrimary else LightSlate200)
                ) {
                    Text(
                        text = g,
                        color = if (isSelected) TealPrimary else MaterialTheme.colorScheme.onSurface,
                        fontSize = 13.sp
                    )
                }
            }
        }

        // Blood Group Selection Spinner / Options Row
        Text(
            text = "Blood Group",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = TealPrimary,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(bottom = 24.dp)
        ) {
            listOf("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-").forEach { bg ->
                val isSelected = bloodGroup == bg
                Box(
                    modifier = Modifier
                        .padding(end = 8.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isSelected) TealPrimary else LightSlate200)
                        .border(1.dp, if (isSelected) TealPrimary else Color.Transparent, RoundedCornerShape(8.dp))
                        .clickable { bloodGroup = bg }
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = bg,
                        color = if (isSelected) Color.White else DarkSlate600,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
        }

        Button(
            onClick = {
                loading = true
                viewModel.registerPatient(name, email, phone, age, gender, bloodGroup) {
                    loading = false
                }
            },
            enabled = !loading,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("patient_reg_submit"),
            colors = ButtonDefaults.buttonColors(containerColor = TealPrimary)
        ) {
            if (loading) {
                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
            } else {
                Text("Register Profile", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        TextButton(
            onClick = { viewModel.navigateTo(Screen.PatientLogin) }
        ) {
            Text("Already registered Patient? Log in directly", color = TealPrimary)
        }
    }
}

// ---------------------------------------------------------------------------------------------------------------------
// 4. DOCTOR LOGIN SCREEN
// ---------------------------------------------------------------------------------------------------------------------
@Composable
fun DoctorLoginScreen(viewModel: MedicalViewModel) {
    var email by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.AccountBox,
            contentDescription = null,
            tint = BlueSecondary,
            modifier = Modifier.size(64.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Welcome Back, Physician",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = BlueSecondary
        )
        Text(
            text = "Enter your credentialed doctor email code to access your schedule registries and clinical treatment loggers.",
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            modifier = Modifier.padding(vertical = 8.dp)
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            colors = CardDefaults.cardColors(containerColor = BlueSecondary.copy(alpha = 0.08f)),
            border = BorderStroke(1.dp, BlueSecondary.copy(alpha = 0.2f))
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "Demo Doctor Accounts for Instant Testing:",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = BlueSecondary
                )
                Text(text = "• sophia@hospital.com (Dr. Sophia Vance)", fontSize = 11.sp, color = DarkSlate600)
                Text(text = "• marcus@hospital.com (Dr. Marcus Thorne)", fontSize = 11.sp, color = DarkSlate600)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Physician Log In Email") },
            placeholder = { Text("e.g. sophia@hospital.com") },
            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = BlueSecondary) },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("doctor_login_email_input"),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                if (email.isBlank()) {
                    viewModel.showMessage("Please fill in email!")
                    return@Button
                }
                loading = true
                viewModel.loginDoctor(email) {
                    loading = false
                }
            },
            enabled = !loading,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("doctor_login_submit_button"),
            colors = ButtonDefaults.buttonColors(containerColor = BlueSecondary)
        ) {
            if (loading) {
                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
            } else {
                Text("Access Doctor Workspace", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        TextButton(
            onClick = { viewModel.navigateTo(Screen.DoctorRegister) },
            modifier = Modifier.testTag("link_doctor_register_screen")
        ) {
            Text("Register a NEW Doctor Profile", color = BlueSecondary)
        }
    }
}

// ---------------------------------------------------------------------------------------------------------------------
// 5. DOCTOR REGISTER SCREEN
// ---------------------------------------------------------------------------------------------------------------------
@Composable
fun DoctorRegisterScreen(viewModel: MedicalViewModel) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var specialization by remember { mutableStateOf("") }
    var experience by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Register Doctor Profile",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = BlueSecondary,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
        Text(
            text = "Sponsor registration into clinical workspace directories to enable patient scheduling.",
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            modifier = Modifier.padding(bottom = 24.dp),
            textAlign = TextAlign.Center
        )

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Full Name (with Title)") },
            placeholder = { Text("Dr. Robert Croft") },
            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = BlueSecondary) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
                .testTag("doctor_reg_name"),
            singleLine = true
        )

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Primary Email Address") },
            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = BlueSecondary) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
                .testTag("doctor_reg_email"),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            singleLine = true
        )

        OutlinedTextField(
            value = specialization,
            onValueChange = { specialization = it },
            label = { Text("Medical Specialization") },
            placeholder = { Text("e.g. Cardiologist") },
            leadingIcon = { Icon(Icons.Default.Star, contentDescription = null, tint = BlueSecondary) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
                .testTag("doctor_reg_spec"),
            singleLine = true
        )

        OutlinedTextField(
            value = experience,
            onValueChange = { experience = it },
            label = { Text("Clinical Experience Duration") },
            placeholder = { Text("e.g. 10 Years") },
            leadingIcon = { Icon(Icons.Default.Info, contentDescription = null, tint = BlueSecondary) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
                .testTag("doctor_reg_exp"),
            singleLine = true
        )

        OutlinedTextField(
            value = phone,
            onValueChange = { phone = it },
            label = { Text("Primary Doctor Contact Mobile") },
            leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = BlueSecondary) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp)
                .testTag("doctor_reg_phone"),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            singleLine = true
        )

        Button(
            onClick = {
                loading = true
                viewModel.registerDoctor(name, email, specialization, experience, phone) {
                    loading = false
                }
            },
            enabled = !loading,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("doctor_reg_submit"),
            colors = ButtonDefaults.buttonColors(containerColor = BlueSecondary)
        ) {
            if (loading) {
                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
            } else {
                Text("Register Profile", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        TextButton(
            onClick = { viewModel.navigateTo(Screen.DoctorLogin) }
        ) {
            Text("Back to Doctor Sign In", color = BlueSecondary)
        }
    }
}

// ---------------------------------------------------------------------------------------------------------------------
// 6. PATIENT DASHBOARD SCREEN
// ---------------------------------------------------------------------------------------------------------------------
@Composable
fun PatientDashboardScreen(viewModel: MedicalViewModel) {
    val patient by viewModel.currentPatient.collectAsState()
    val appointments by viewModel.patientAppointments.collectAsState()
    val bills by viewModel.patientBills.collectAsState()
    val treatments by viewModel.patientTreatments.collectAsState()

    var activeTab by remember { mutableStateOf("Appointments") } // "Appointments", "Treatments", "Bills"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Patient Profile View (Patient Home requirements)
        patient?.let { pat ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                colors = CardDefaults.cardColors(containerColor = TealPrimary),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "PATIENT HEALTH CARD",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White.copy(alpha = 0.7f)
                            )
                            Text(
                                text = pat.name,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.White.copy(alpha = 0.2f))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "Blood: " + pat.bloodGroup,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }

                    Divider(color = Color.White.copy(alpha = 0.2f), modifier = Modifier.padding(vertical = 12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(text = "Email Address", fontSize = 11.sp, color = Color.White.copy(alpha = 0.7f))
                            Text(text = pat.email, fontSize = 13.sp, color = Color.White, fontWeight = FontWeight.Medium)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(text = "Primary Contact phone", fontSize = 11.sp, color = Color.White.copy(alpha = 0.7f))
                            Text(text = pat.phone, fontSize = 13.sp, color = Color.White, fontWeight = FontWeight.Medium)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(text = "Chronological Age", fontSize = 11.sp, color = Color.White.copy(alpha = 0.7f))
                            Text(text = "${pat.age} Years Old", fontSize = 13.sp, color = Color.White, fontWeight = FontWeight.Medium)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(text = "Gender Profile", fontSize = 11.sp, color = Color.White.copy(alpha = 0.7f))
                            Text(text = pat.gender, fontSize = 13.sp, color = Color.White, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        }

        // Action FAB row for schedules booking
        Button(
            onClick = { viewModel.navigateTo(Screen.BookAppointment) },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .padding(bottom = 8.dp)
                .testTag("patient_book_appointment_nav"),
            colors = ButtonDefaults.buttonColors(containerColor = TealSecondary)
        ) {
            Icon(Icons.Default.Add, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Request Diagnostics Appointment", fontWeight = FontWeight.Bold, color = Color.White)
        }

        // Tabs Section
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
        ) {
            listOf("Appointments", "Treatments", "Bills").forEach { tab ->
                val isSelected = activeTab == tab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { activeTab = tab }
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = when (tab) {
                                "Appointments" -> "Schedules"
                                "Treatments" -> "Medic History"
                                "Bills" -> "Billing Bills"
                                else -> tab
                            },
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) TealPrimary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .width(36.dp)
                                .height(2.dp)
                                .background(if (isSelected) TealPrimary else Color.Transparent)
                        )
                    }
                }
            }
        }

        // DISPLAY CORRESPONDING VIEW LISTS
        Box(modifier = Modifier.weight(1f)) {
            when (activeTab) {
                "Appointments" -> {
                    if (appointments.isEmpty()) {
                        EmptyStatePlaceholder(
                            title = "No Appointment History",
                            description = "You don't have any consultation bookings recorded in our clinical database yet."
                        )
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(appointments) { apt ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, LightSlate200)
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = apt.doctorName,
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = TealPrimary
                                            )
                                            StatusChip(apt.status)
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "Schedule: ${apt.dateTime}",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = DarkSlate600
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "Presented Symptoms: ${apt.symptoms}",
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                "Treatments" -> {
                    // Treatment History View of appointment completed
                    if (treatments.isEmpty()) {
                        EmptyStatePlaceholder(
                            title = "No Treatment Logs Found",
                            description = "No finalized clinical diagnostics or prescriptions found yet."
                        )
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(treatments) { record ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, LightSlate200)
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "Disease: ${record.disease}",
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = BluePrimary
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .background(TealPrimary.copy(alpha = 0.1f))
                                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                                            ) {
                                                Text(text = "Treated Log", fontSize = 10.sp, color = TealPrimary, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = "Prescribing Physician: ${record.doctorName}",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = DarkSlate600
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = "Prescription Drugs: " + record.prescription,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = TealPrimary
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = "Dynamic Progress: " + record.progress,
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                "Bills" -> {
                    // Bills History View of appointment completed
                    if (bills.isEmpty()) {
                        EmptyStatePlaceholder(
                            title = "Bills Ledger Clean",
                            description = "No billing calculations found associated with finalized checkups."
                        )
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(bills) { bill ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, LightSlate200)
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "Invoice Receipt #${bill.id}",
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = DarkSlate600
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .background(
                                                        if (bill.isPaid) GreenSuccess.copy(alpha = 0.12f)
                                                        else AmberWarning.copy(alpha = 0.12f)
                                                    )
                                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    text = if (bill.isPaid) "PAID" else "UNPAID",
                                                    fontSize = 10.sp,
                                                    color = if (bill.isPaid) GreenSuccess else AmberWarning,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(8.dp))

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(text = "Consultation subtotal", fontSize = 12.sp, color = DarkSlate600)
                                            Text(text = "$${bill.consultationFee}", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(text = "Pharmacy subtotal", fontSize = 12.sp, color = DarkSlate600)
                                            Text(text = "$${bill.medicineFee}", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(text = "Other Clinic charges", fontSize = 12.sp, color = DarkSlate600)
                                            Text(text = "$${bill.otherCharges}", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                        }

                                        Divider(color = LightSlate200, modifier = Modifier.padding(vertical = 8.dp))

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text(text = "TOTAL AGGREGATE FEE", fontSize = 11.sp, color = DarkSlate600)
                                                Text(
                                                    text = "$${bill.totalAmount}",
                                                    fontSize = 18.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = TealPrimary
                                                )
                                            }

                                            if (!bill.isPaid) {
                                                Button(
                                                    onClick = { viewModel.simulateBillPayment(bill) },
                                                    modifier = Modifier
                                                        .height(36.dp)
                                                        .testTag("pay_invoice_btn_${bill.id}"),
                                                    colors = ButtonDefaults.buttonColors(containerColor = GreenSuccess),
                                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp)
                                                ) {
                                                    Text("Pay Now", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                                }
                                            } else {
                                                Text(
                                                    text = "Cleared successfully",
                                                    fontSize = 11.sp,
                                                    color = GreenSuccess,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------------------------------------------------
// 7. BOOK APPOINTMENT SCREEN
// ---------------------------------------------------------------------------------------------------------------------
@Composable
fun BookAppointmentScreen(viewModel: MedicalViewModel) {
    val doctors by viewModel.allDoctors.collectAsState()
    var selectedDoctorId by remember { mutableStateOf(-1) }
    var dateTime by remember { mutableStateOf("") }
    var symptoms by remember { mutableStateOf("") }
    var isBooking by remember { mutableStateOf(false) }

    LaunchedEffect(doctors) {
        if (doctors.isNotEmpty() && selectedDoctorId == -1) {
            selectedDoctorId = doctors.first().id
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        Text(
            text = "Book Diagnostics Appointment",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = TealPrimary,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Text(
            text = "Complete details below. Clinic directories of licensed physicians review incoming slot requests.",
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            modifier = Modifier.padding(bottom = 20.dp)
        )

        Text(
            text = "Select Specialized Physician Consultant",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = TealPrimary,
            modifier = Modifier.padding(bottom = 10.dp)
        )

        if (doctors.isEmpty()) {
            Text("No active doctor entries found in clinic registries.", fontSize = 13.sp, color = Color.Red)
        } else {
            doctors.forEach { dr ->
                val isSelected = selectedDoctorId == dr.id
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                        .border(
                            2.dp,
                            if (isSelected) TealPrimary else Color.Transparent,
                            RoundedCornerShape(12.dp)
                        )
                        .clickable { selectedDoctorId = dr.id },
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) TealPrimary.copy(alpha = 0.05f) else MaterialTheme.colorScheme.surface
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(22.dp))
                                .background(if (isSelected) TealPrimary else LightSlate200),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "MD",
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else DarkSlate600
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Text(text = dr.name, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TealPrimary)
                            Text(text = dr.specialization, fontSize = 12.sp, color = DarkSlate600)
                            Text(text = "Exp: ${dr.experience}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Schedule details Info",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = TealPrimary,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        OutlinedTextField(
            value = dateTime,
            onValueChange = { dateTime = it },
            label = { Text("Consultation Date & Time Slot") },
            placeholder = { Text("e.g. July 24 at 10:30 AM") },
            leadingIcon = { Icon(Icons.Default.DateRange, contentDescription = null, tint = TealPrimary) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
                .testTag("appointment_datetime_input"),
            singleLine = true
        )

        OutlinedTextField(
            value = symptoms,
            onValueChange = { symptoms = it },
            label = { Text("Document Clinical Symptoms") },
            placeholder = { Text("e.g. persistent cough, fever since 2 days, mild dehydration") },
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
                .padding(bottom = 24.dp)
                .testTag("appointment_symptoms_input")
        )

        Button(
            onClick = {
                if (selectedDoctorId == -1) {
                    viewModel.showMessage("Please select a physician first!")
                    return@Button
                }
                isBooking = true
                viewModel.bookAppointment(selectedDoctorId, dateTime, symptoms) {
                    isBooking = false
                }
            },
            enabled = !isBooking && selectedDoctorId != -1,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("appointment_submit_btn"),
            colors = ButtonDefaults.buttonColors(containerColor = TealPrimary)
        ) {
            if (isBooking) {
                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
            } else {
                Text("Lock In Appointment Slot", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ---------------------------------------------------------------------------------------------------------------------
// 8. DOCTOR DASHBOARD SCREEN
// ---------------------------------------------------------------------------------------------------------------------
@Composable
fun DoctorDashboardScreen(viewModel: MedicalViewModel) {
    val doctor by viewModel.currentDoctor.collectAsState()
    val appointments by viewModel.doctorAppointments.collectAsState()

    var activeTab by remember { mutableStateOf("Pending") } // "Pending", "Today Approved", "Completed"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Doctor profile (DoctorProfile see own profile requirement)
        doctor?.let { doc ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                colors = CardDefaults.cardColors(containerColor = BlueSecondary),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(26.dp))
                            .background(Color.White.copy(alpha = 0.25f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "MD", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column {
                        Text(text = doc.name, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Text(text = doc.specialization, fontSize = 13.sp, color = Color.White.copy(alpha = 0.9f))
                        Text(text = "Experience: ${doc.experience} | Mob: ${doc.phone}", fontSize = 11.sp, color = Color.White.copy(alpha = 0.8f))
                        Text(text = doc.email, fontSize = 11.sp, color = Color.White.copy(alpha = 0.8f))
                    }
                }
            }
        }

        // Subnavigation view registries button leading to clinical logs
        Button(
            onClick = { viewModel.navigateTo(Screen.DoctorPatientHistory) },
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .padding(bottom = 8.dp)
                .testTag("doctor_nav_patient_history_btn"),
            colors = ButtonDefaults.buttonColors(containerColor = TealSecondary)
        ) {
            Icon(Icons.Default.List, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Treatments histories registries", fontWeight = FontWeight.Bold, color = Color.White)
        }

        // Segmented header tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
        ) {
            listOf("Pending", "Today Approved", "Completed").forEach { tab ->
                val isSelected = activeTab == tab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { activeTab = tab }
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = when (tab) {
                                "Pending" -> "Pending apt"
                                "Today Approved" -> "Today approved"
                                else -> "Completed"
                            },
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) BlueSecondary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                            fontSize = 13.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .width(36.dp)
                                .height(2.dp)
                                .background(if (isSelected) BlueSecondary else Color.Transparent)
                        )
                    }
                }
            }
        }

        // Filter worklist
        val filteredApts = appointments.filter { apt ->
            when (activeTab) {
                "Pending" -> apt.status == "Pending" // PendingAppointments requirement
                "Today Approved" -> apt.status == "Approved" // TodaysAppointments requirement
                else -> apt.status == "Completed"
            }
        }

        Box(modifier = Modifier.weight(1f)) {
            if (filteredApts.isEmpty()) {
                EmptyStatePlaceholder(
                    title = "Worklist sanitized",
                    description = "No schedules listed under $activeTab at present."
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredApts) { apt ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("appt_card_${apt.id}"),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, LightSlate200)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = apt.patientName,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = BluePrimary
                                    )
                                    StatusChip(apt.status)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Date/Time: ${apt.dateTime}",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = DarkSlate600
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Symptoms: ${apt.symptoms}",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                when (apt.status) {
                                    "Pending" -> {
                                        // PendingAppointments selecting/rejecting actions
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.End
                                        ) {
                                            OutlinedButton(
                                                onClick = { viewModel.updateAppointmentStatus(apt.id, "Rejected") },
                                                modifier = Modifier
                                                    .padding(end = 8.dp)
                                                    .height(36.dp)
                                                    .testTag("reject_apt_${apt.id}"),
                                                colors = ButtonDefaults.outlinedButtonColors(contentColor = RedError),
                                                border = BorderStroke(1.dp, RedError)
                                            ) {
                                                Text("Reject", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            }
                                            Button(
                                                onClick = { viewModel.updateAppointmentStatus(apt.id, "Approved") },
                                                modifier = Modifier
                                                    .height(36.dp)
                                                    .testTag("approve_apt_${apt.id}"),
                                                colors = ButtonDefaults.buttonColors(containerColor = GreenSuccess)
                                            ) {
                                                Text("Approve Today", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                    "Approved" -> {
                                        // TodaysAppointments select/reject actions + navigate to history update & generate bill
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            OutlinedButton(
                                                onClick = { viewModel.updateAppointmentStatus(apt.id, "Rejected") },
                                                modifier = Modifier
                                                    .height(36.dp)
                                                    .weight(1f)
                                                    .testTag("cancel_today_apt_${apt.id}"),
                                                colors = ButtonDefaults.outlinedButtonColors(contentColor = RedError),
                                                border = BorderStroke(1.dp, RedError)
                                            ) {
                                                Text("Reject", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                            }

                                            Button(
                                                onClick = { viewModel.navigateTo(Screen.DoctorUpdateHistory(apt.id)) },
                                                modifier = Modifier
                                                    .height(36.dp)
                                                    .weight(1.5f)
                                                    .testTag("update_history_today_apt_${apt.id}"),
                                                colors = ButtonDefaults.buttonColors(containerColor = BlueSecondary)
                                            ) {
                                                Text("Write Diagnostics", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                    "Completed" -> {
                                        // GenerateBill button
                                        Button(
                                            onClick = { viewModel.navigateTo(Screen.DoctorGenerateBill(apt.id)) },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(36.dp)
                                                .testTag("gen_bill_completed_apt_${apt.id}"),
                                            colors = ButtonDefaults.buttonColors(containerColor = AmberWarning)
                                        ) {
                                            Text("Generate Invoicing Bill Receiver", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = DarkSlate900)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------------------------------------------------
// 9. DOCTOR HISTORY UPDATE SCREEN
// ---------------------------------------------------------------------------------------------------------------------
@Composable
fun DoctorUpdateHistoryScreen(viewModel: MedicalViewModel, appointmentId: Int) {
    var disease by remember { mutableStateOf("") }
    var prescription by remember { mutableStateOf("") }
    var progress by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        Text(
            text = "Write Treatment Record (HistoryUpdate)",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = BlueSecondary,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Text(
            text = "Publish disease categorization, drug prescription regimens, and diagnostic update logs to proceed to billing compilation.",
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            modifier = Modifier.padding(bottom = 20.dp)
        )

        OutlinedTextField(
            value = disease,
            onValueChange = { disease = it },
            label = { Text("Categorized Malady / Disease Name") },
            placeholder = { Text("e.g. Acute Gastritis, Migraine Episode") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
                .testTag("diag_disease_input"),
            singleLine = true
        )

        OutlinedTextField(
            value = prescription,
            onValueChange = { prescription = it },
            label = { Text("Drug Prescription regimen") },
            placeholder = { Text("e.g. Omeprazole 20mg daily AC x 14 Days") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
                .testTag("diag_rx_input")
        )

        OutlinedTextField(
            value = progress,
            onValueChange = { progress = it },
            label = { Text("Prognosis & Patient Progress Updates") },
            placeholder = { Text("e.g. Stable progress. Safe outpatient discharge. Advised hydration.") },
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
                .padding(bottom = 24.dp)
                .testTag("diag_progress_input")
        )

        Button(
            onClick = {
                loading = true
                viewModel.saveTreatmentAndComplete(appointmentId, disease, prescription, progress) { success ->
                    loading = false
                    if (success) {
                        viewModel.navigateTo(Screen.DoctorGenerateBill(appointmentId))
                    }
                }
            },
            enabled = !loading,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("diag_submit_btn"),
            colors = ButtonDefaults.buttonColors(containerColor = BlueSecondary)
        ) {
            if (loading) {
                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
            } else {
                Text("Lock In Diagnostics Diagnosis", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ---------------------------------------------------------------------------------------------------------------------
// 10. DOCTOR GENERATE BILL SCREEN
// ---------------------------------------------------------------------------------------------------------------------
@Composable
fun DoctorGenerateBillScreen(viewModel: MedicalViewModel, appointmentId: Int) {
    var consultFee by remember { mutableStateOf("50.00") }
    var medicineFee by remember { mutableStateOf("30.00") }
    var otherCharges by remember { mutableStateOf("0.00") }
    var loading by remember { mutableStateOf(false) }

    val cVal = consultFee.toDoubleOrNull() ?: 0.0
    val mVal = medicineFee.toDoubleOrNull() ?: 0.0
    val oVal = otherCharges.toDoubleOrNull() ?: 0.0
    val totalAmount = cVal + mVal + oVal

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        Text(
            text = "Generate Clinic Invoicing (GenerateBill)",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = AmberWarning,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Text(
            text = "Lock in session fees. The compiled invoice receipt publishes instantly to the patient's record charts.",
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            modifier = Modifier.padding(bottom = 24.dp)
        )

        OutlinedTextField(
            value = consultFee,
            onValueChange = { consultFee = it },
            label = { Text("Consultation/Checkup Fee ($)") },
            leadingIcon = { Text("$", fontWeight = FontWeight.Bold, color = BlueSecondary, modifier = Modifier.padding(start = 8.dp)) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
                .testTag("bill_consult_input"),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true
        )

        OutlinedTextField(
            value = medicineFee,
            onValueChange = { medicineFee = it },
            label = { Text("Pharmacy Medication Fee ($)") },
            leadingIcon = { Text("$", fontWeight = FontWeight.Bold, color = BlueSecondary, modifier = Modifier.padding(start = 8.dp)) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
                .testTag("bill_meds_input"),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true
        )

        OutlinedTextField(
            value = otherCharges,
            onValueChange = { otherCharges = it },
            label = { Text("Lab & Other Facility Fee ($)") },
            leadingIcon = { Text("$", fontWeight = FontWeight.Bold, color = BlueSecondary, modifier = Modifier.padding(start = 8.dp)) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp)
                .testTag("bill_other_input"),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true
        )

        // recap card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.5.dp, LightSlate200)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "BILL SUMMARY SEGMENTS", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DarkSlate600)
                Spacer(modifier = Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(text = "Physician consultation", fontSize = 13.sp, color = DarkSlate600)
                    Text(text = "$$cVal", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(text = "Pharmacy dispense", fontSize = 13.sp, color = DarkSlate600)
                    Text(text = "$$mVal", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(text = "Facilities & other assets", fontSize = 13.sp, color = DarkSlate600)
                    Text(text = "$$oVal", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
                Divider(color = LightSlate200, modifier = Modifier.padding(vertical = 10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "TOTAL LIABILITY BILL", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = DarkSlate900)
                    Text(text = "$$totalAmount", fontSize = 20.sp, fontWeight = FontWeight.Black, color = TealPrimary)
                }
            }
        }

        Button(
            onClick = {
                loading = true
                viewModel.generateBillForAppointment(appointmentId, consultFee, medicineFee, otherCharges) {
                    loading = false
                }
            },
            enabled = !loading,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("bill_submit_btn"),
            colors = ButtonDefaults.buttonColors(containerColor = AmberWarning)
        ) {
            if (loading) {
                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
            } else {
                Text("Authorize & Send Invoicing", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = DarkSlate900)
            }
        }
    }
}

// ---------------------------------------------------------------------------------------------------------------------
// 11. DOCTOR PATIENT HISTORY SCREEN
// ---------------------------------------------------------------------------------------------------------------------
@Composable
fun DoctorPatientHistoryScreen(viewModel: MedicalViewModel) {
    val logs by viewModel.allTreatmentRecords.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Clinic Diagnosis registries (PatientHistory requirement)",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = TealPrimary,
            modifier = Modifier.padding(bottom = 6.dp)
        )
        Text(
            text = "Examine a historic timeline backlog of treated patient records across this database workspace.",
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            modifier = Modifier.padding(bottom = 16.dp)
        )

        if (logs.isEmpty()) {
            EmptyStatePlaceholder(
                title = "Therapies Registry Empty",
                description = "No treatment entries have been processed in this workspace yet."
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(logs) { record ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, LightSlate200)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Patient: " + record.patientName,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BluePrimary
                                )
                                Text(
                                    text = "Log #${record.id}",
                                    fontSize = 12.sp,
                                    color = DarkSlate600,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Diagnosed Disease: " + record.disease,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = TealPrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Regime Rx Drugs: " + record.prescription,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = DarkSlate600
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Session Physician: " + record.doctorName,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Prognosis update comments: " + record.progress,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                            )
                        }
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------------------------------------------------
// REUSABLE PRESENTATION VIEWS & CHIPS
// ---------------------------------------------------------------------------------------------------------------------
@Composable
fun StatusChip(status: String) {
    val containerColor = when (status) {
        "Pending" -> AmberWarning.copy(alpha = 0.12f)
        "Approved" -> GreenSuccess.copy(alpha = 0.12f)
        "Completed" -> TealPrimary.copy(alpha = 0.12f)
        else -> RedError.copy(alpha = 0.12f)
    }

    val contentColor = when (status) {
        "Pending" -> AmberWarning
        "Approved" -> GreenSuccess
        "Completed" -> TealPrimary
        else -> RedError
    }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(containerColor)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = status.uppercase(),
            fontSize = 10.sp,
            color = contentColor,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun EmptyStatePlaceholder(title: String, description: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(32.dp))
                .background(LightSlate200),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = null,
                tint = DarkSlate600,
                modifier = Modifier.size(32.dp)
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = title,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = DarkSlate900,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = description,
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            textAlign = TextAlign.Center
        )
    }
}
