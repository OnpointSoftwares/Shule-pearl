package com.shulepearl.app.presentation.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.shulepearl.app.R
import com.shulepearl.app.domain.model.UserType
import com.shulepearl.app.presentation.theme.*

@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var isSignUp by remember { mutableStateOf(false) }
    var usePhoneAuth by remember { mutableStateOf(false) }
    
    // Handle authentication success
    LaunchedEffect(uiState.isAuthenticated) {
        if (uiState.isAuthenticated) {
            onAuthSuccess()
        }
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        InstagramGradientStart,
                        InstagramGradientMiddle,
                        InstagramGradientEnd
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Logo and App Name
            Spacer(modifier = Modifier.height(48.dp))
            
            Text(
                text = "ShulePearl",
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center
            )
            
            Text(
                text = "Connect • Learn • Grow",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White.copy(alpha = 0.8f),
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(48.dp))
            
            // Auth Form Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Toggle between Sign In and Sign Up
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Text(
                            text = "Sign In",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = if (!isSignUp) FontWeight.Bold else FontWeight.Normal,
                            color = if (!isSignUp) ShulePearlPrimary else TextSecondary,
                            modifier = Modifier
                                .clickable { isSignUp = false }
                                .padding(8.dp)
                        )
                        
                        Text(
                            text = "Sign Up",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = if (isSignUp) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSignUp) ShulePearlPrimary else TextSecondary,
                            modifier = Modifier
                                .clickable { isSignUp = true }
                                .padding(8.dp)
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    // Auth method toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        FilterChip(
                            onClick = { usePhoneAuth = false },
                            label = { Text("Email") },
                            selected = !usePhoneAuth,
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ShulePearlPrimary,
                                selectedLabelColor = Color.White
                            )
                        )
                        
                        FilterChip(
                            onClick = { usePhoneAuth = true },
                            label = { Text("Phone") },
                            selected = usePhoneAuth,
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ShulePearlPrimary,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    // Auth Forms
                    if (usePhoneAuth) {
                        PhoneAuthForm(
                            isSignUp = isSignUp,
                            uiState = uiState,
                            onSignIn = viewModel::signInWithPhone,
                            onVerifyCode = viewModel::verifyPhoneCode
                        )
                    } else {
                        EmailAuthForm(
                            isSignUp = isSignUp,
                            uiState = uiState,
                            onSignIn = viewModel::signInWithEmail,
                            onSignUp = viewModel::signUpWithEmail
                        )
                    }
                    
                    // Error Display
                    if (uiState.error != null) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = ShulePearlError.copy(alpha = 0.1f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = uiState.error!!,
                                style = MaterialTheme.typography.bodyMedium,
                                color = ShulePearlError,
                                modifier = Modifier.padding(12.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Footer
            Text(
                text = "By continuing, you agree to our Terms of Service and Privacy Policy",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.7f),
                textAlign = TextAlign.Center
            )
        }
        
        // Loading Overlay
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.5f)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = Color.White,
                    modifier = Modifier.size(48.dp)
                )
            }
        }
    }
}

@Composable
private fun EmailAuthForm(
    isSignUp: Boolean,
    uiState: AuthUiState,
    onSignIn: (String, String) -> Unit,
    onSignUp: (String, String, String, String, String, UserType, String, String) -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var displayName by remember { mutableStateOf("") }
    var phoneNumber by remember { mutableStateOf("") }
    var selectedUserType by remember { mutableStateOf(UserType.LEARNER) }
    var schoolId by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    
    Column {
        // Email Field
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Password Field
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            trailingIcon = {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(
                        imageVector = if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                        contentDescription = if (passwordVisible) "Hide password" else "Show password"
                    )
                }
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        
        if (isSignUp) {
            Spacer(modifier = Modifier.height(16.dp))
            
            // Confirm Password
            OutlinedTextField(
                value = confirmPassword,
                onValueChange = { confirmPassword = it },
                label = { Text("Confirm Password") },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Additional Sign Up Fields
            SignUpFields(
                username = username,
                onUsernameChange = { username = it },
                displayName = displayName,
                onDisplayNameChange = { displayName = it },
                phoneNumber = phoneNumber,
                onPhoneNumberChange = { phoneNumber = it },
                selectedUserType = selectedUserType,
                onUserTypeChange = { selectedUserType = it },
                schoolId = schoolId,
                onSchoolIdChange = { schoolId = it }
            )
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Submit Button
        Button(
            onClick = {
                if (isSignUp) {
                    onSignUp(email, password, confirmPassword, username, displayName, selectedUserType, phoneNumber, schoolId)
                } else {
                    onSignIn(email, password)
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = ShulePearlPrimary
            ),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text(
                text = if (isSignUp) "Create Account" else "Sign In",
                modifier = Modifier.padding(8.dp)
            )
        }
    }
}

@Composable
private fun PhoneAuthForm(
    isSignUp: Boolean,
    uiState: AuthUiState,
    onSignIn: (String) -> Unit,
    onVerifyCode: (String) -> Unit
) {
    var phoneNumber by remember { mutableStateOf("") }
    var verificationCode by remember { mutableStateOf("") }
    
    Column {
        if (!uiState.isPhoneVerificationSent) {
            OutlinedTextField(
                value = phoneNumber,
                onValueChange = { phoneNumber = it },
                label = { Text("Phone Number") },
                placeholder = { Text("+254712345678") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Button(
                onClick = { onSignIn(phoneNumber) },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ShulePearlPrimary
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "Send Verification Code",
                    modifier = Modifier.padding(8.dp)
                )
            }
        } else {
            Text(
                text = "Enter the 6-digit code sent to $phoneNumber",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            OutlinedTextField(
                value = verificationCode,
                onValueChange = { verificationCode = it },
                label = { Text("Verification Code") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Button(
                onClick = { onVerifyCode(verificationCode) },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ShulePearlPrimary
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "Verify Code",
                    modifier = Modifier.padding(8.dp)
                )
            }
        }
    }
}

@Composable
private fun SignUpFields(
    username: String,
    onUsernameChange: (String) -> Unit,
    displayName: String,
    onDisplayNameChange: (String) -> Unit,
    phoneNumber: String,
    onPhoneNumberChange: (String) -> Unit,
    selectedUserType: UserType,
    onUserTypeChange: (UserType) -> Unit,
    schoolId: String,
    onSchoolIdChange: (String) -> Unit
) {
    OutlinedTextField(
        value = username,
        onValueChange = onUsernameChange,
        label = { Text("Username") },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true
    )
    
    Spacer(modifier = Modifier.height(16.dp))
    
    OutlinedTextField(
        value = displayName,
        onValueChange = onDisplayNameChange,
        label = { Text("Full Name") },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true
    )
    
    Spacer(modifier = Modifier.height(16.dp))
    
    OutlinedTextField(
        value = phoneNumber,
        onValueChange = onPhoneNumberChange,
        label = { Text("Phone Number") },
        placeholder = { Text("+254712345678") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
        modifier = Modifier.fillMaxWidth(),
        singleLine = true
    )
    
    Spacer(modifier = Modifier.height(16.dp))
    
    // User Type Selection
    Text(
        text = "I am a:",
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold
    )
    
    Spacer(modifier = Modifier.height(8.dp))
    
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        UserType.values().forEach { userType ->
            FilterChip(
                onClick = { onUserTypeChange(userType) },
                label = { 
                    Text(
                        text = when(userType) {
                            UserType.LEARNER -> "Student"
                            UserType.PARENT -> "Parent"
                            UserType.TEACHER -> "Teacher"
                            UserType.ADMIN -> "Admin"
                        }
                    ) 
                },
                selected = selectedUserType == userType,
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = ShulePearlPrimary,
                    selectedLabelColor = Color.White
                )
            )
        }
    }
    
    Spacer(modifier = Modifier.height(16.dp))
    
    OutlinedTextField(
        value = schoolId,
        onValueChange = onSchoolIdChange,
        label = { Text("School Code") },
        placeholder = { Text("Enter your school code") },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true
    )
}
