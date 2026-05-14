package com.ajklaw.casemanager.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ajklaw.casemanager.ui.theme.Blue600
import com.ajklaw.casemanager.ui.theme.Slate50
import com.ajklaw.casemanager.ui.theme.Slate400
import com.ajklaw.casemanager.ui.theme.Slate500
import com.ajklaw.casemanager.ui.theme.Slate900
import com.ajklaw.casemanager.ui.viewmodel.AuthViewModel

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import com.ajklaw.casemanager.model.UserRole
import com.ajklaw.casemanager.ui.theme.Slate200
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape

@Composable
fun LoginScreen(
    viewModel: AuthViewModel,
    onLoginSuccess: () -> Unit,
    onNavigateToRegister: () -> Unit,
    onNavigateToReset: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val error by viewModel.error.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    Surface(color = Slate50, modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.padding(24.dp).fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("AJK JUSTICE PORTAL", color = Blue600, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text("Welcome Back, Counselor", color = Slate500, fontSize = 14.sp)
            
            Spacer(modifier = Modifier.height(48.dp))
            
            SleekTextField(value = email, onValueChange = { email = it }, label = "Email Address")
            Spacer(modifier = Modifier.height(16.dp))
            SleekTextField(value = password, onValueChange = { password = it }, label = "Password")
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onNavigateToReset) {
                    Text("Forgot Password?", fontSize = 12.sp, color = Blue600)
                }
            }

            error?.let {
                Spacer(modifier = Modifier.height(8.dp))
                Text(it, color = Color.Red, fontSize = 12.sp)
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Button(
                onClick = { viewModel.login(email, password, onLoginSuccess) },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = MaterialTheme.shapes.medium,
                colors = ButtonDefaults.buttonColors(containerColor = Blue600),
                enabled = !isLoading
            ) {
                if (isLoading) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                else Text("Login to Dashboard")
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            TextButton(onClick = onNavigateToRegister) {
                Text("Don't have an account? Register")
            }
        }
    }
}

@Composable
fun RegisterScreen(
    viewModel: AuthViewModel,
    onRegisterSuccess: () -> Unit,
    onNavigateToLogin: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var fullName by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf(UserRole.LAWYER) }
    var showRoleMenu by remember { mutableStateOf(false) }

    val error by viewModel.error.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    Surface(color = Slate50, modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.padding(24.dp).fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("AJK JUSTICE PORTAL", color = Blue600, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text("Create Legal Workspace", color = Slate500, fontSize = 14.sp)
            
            Spacer(modifier = Modifier.height(48.dp))
            
            SleekTextField(value = fullName, onValueChange = { fullName = it }, label = "Full Name")
            Spacer(modifier = Modifier.height(16.dp))
            SleekTextField(value = email, onValueChange = { email = it }, label = "Email Address")
            Spacer(modifier = Modifier.height(16.dp))
            SleekTextField(value = password, onValueChange = { password = it }, label = "Password")
            Spacer(modifier = Modifier.height(16.dp))
            
            Column(modifier = Modifier.fillMaxWidth()) {
                Text("ASSIGNED ROLE", style = MaterialTheme.typography.labelSmall, color = Slate500, modifier = Modifier.padding(bottom = 6.dp))
                Box {
                    Surface(
                        onClick = { showRoleMenu = true },
                        modifier = Modifier.fillMaxWidth().height(52.dp).border(1.dp, Slate200, RoundedCornerShape(10.dp)),
                        shape = RoundedCornerShape(10.dp),
                        color = Color.White
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(selectedRole.displayName, style = MaterialTheme.typography.bodyMedium, color = Slate900, modifier = Modifier.weight(1f))
                            Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = Slate400)
                        }
                    }
                    DropdownMenu(expanded = showRoleMenu, onDismissRequest = { showRoleMenu = false }) {
                        UserRole.values().forEach { role ->
                            DropdownMenuItem(
                                text = { Text(role.displayName) },
                                onClick = { selectedRole = role; showRoleMenu = false }
                            )
                        }
                    }
                }
            }

            error?.let {
                Spacer(modifier = Modifier.height(16.dp))
                Text(it, color = Color.Red, fontSize = 12.sp)
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Button(
                onClick = { viewModel.register(email, password, fullName, selectedRole, onRegisterSuccess) },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = MaterialTheme.shapes.medium,
                colors = ButtonDefaults.buttonColors(containerColor = Blue600),
                enabled = !isLoading
            ) {
                if (isLoading) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                else Text("Register and Join")
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            TextButton(onClick = onNavigateToLogin) {
                Text("Already have an account? Login")
            }
        }
    }
}

@Composable
fun PasswordResetScreen(
    viewModel: AuthViewModel,
    onSuccess: () -> Unit,
    onBack: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    val error by viewModel.error.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    Surface(color = Slate50, modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.padding(24.dp).fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                }
                Text("Reset Access", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Slate900)
            }

            Spacer(modifier = Modifier.height(60.dp))
            Text("SECURE RECOVERY", color = Blue600, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text("Enter your account details to set a new password", color = Slate500, fontSize = 12.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            
            Spacer(modifier = Modifier.height(48.dp))
            
            SleekTextField(value = email, onValueChange = { email = it }, label = "Registered Email")
            Spacer(modifier = Modifier.height(16.dp))
            SleekTextField(value = newPassword, onValueChange = { newPassword = it }, label = "New Secure Password")
            
            error?.let {
                Spacer(modifier = Modifier.height(16.dp))
                Text(it, color = Color.Red, fontSize = 12.sp)
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Button(
                onClick = { viewModel.resetPassword(email, newPassword, onSuccess) },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = MaterialTheme.shapes.medium,
                colors = ButtonDefaults.buttonColors(containerColor = Blue600),
                enabled = !isLoading
            ) {
                if (isLoading) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                else Text("Update Password")
            }
        }
    }
}
