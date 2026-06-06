package com.ashish.briefly.ui.auth

import android.app.Activity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.ashish.briefly.BuildConfig
import com.ashish.briefly.ui.components.BrieflyPrimaryButton
import com.ashish.briefly.ui.theme.Coral
import com.ashish.briefly.ui.theme.DeepNavy
import com.ashish.briefly.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthBottomSheet(
    uiState: AuthUiState,
    onDismiss: () -> Unit,
    onGoogleSignInClick: () -> Unit,
    onPhoneSubmit: (String, Activity) -> Unit,
    onOtpVerify: (String) -> Unit,
    onContinueAsGuest: () -> Unit,
    onDemoSignIn: (() -> Unit)? = null
) {
    if (!uiState.showAuthSheet) return

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var phone by remember { mutableStateOf("") }
    var otp by remember { mutableStateOf("") }
    val context = LocalContext.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Sign in to continue",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = DeepNavy
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Bookmarks, comments, and expert features require an account.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(24.dp))

            if (uiState.isLoading) {
                CircularProgressIndicator(color = Coral)
                Spacer(modifier = Modifier.height(16.dp))
            } else {
                BrieflyPrimaryButton(text = "Continue with Google", onClick = onGoogleSignInClick)
                Spacer(modifier = Modifier.height(16.dp))

                if (!BuildConfig.USE_FIREBASE && onDemoSignIn != null) {
                    BrieflyPrimaryButton(text = "Demo Sign In", onClick = onDemoSignIn)
                    Spacer(modifier = Modifier.height(16.dp))
                }

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Phone (+91...)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(8.dp))

                if (uiState.phoneVerificationId == null) {
                    BrieflyPrimaryButton(
                        text = "Send OTP",
                        onClick = {
                            val activity = context as? Activity ?: return@BrieflyPrimaryButton
                            onPhoneSubmit(phone, activity)
                        },
                        enabled = phone.length >= 10
                    )
                } else {
                    OutlinedTextField(
                        value = otp,
                        onValueChange = { otp = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Enter OTP") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    BrieflyPrimaryButton(
                        text = "Verify OTP",
                        onClick = { onOtpVerify(otp) },
                        enabled = otp.length >= 4
                    )
                }
            }

            uiState.errorMessage?.let { error ->
                Spacer(modifier = Modifier.height(12.dp))
                Text(text = error, color = Coral, style = MaterialTheme.typography.bodySmall)
            }

            Spacer(modifier = Modifier.height(16.dp))
            TextButton(onClick = onContinueAsGuest) {
                Text("Continue browsing as guest", color = TextSecondary)
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
