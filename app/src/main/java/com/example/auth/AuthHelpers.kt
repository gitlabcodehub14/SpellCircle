package com.example.auth

import android.util.Log
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.ArcaneOutline
import com.example.ui.theme.ArcaneOutlineSubtle
import com.example.ui.theme.AstralCyan
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.CyanContainer
import com.example.ui.theme.DimRuneGray
import com.example.ui.theme.MistLavender
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.StarlightWhite
import com.example.ui.theme.TwilightSurface
import com.example.ui.theme.VelvetSurfaceVariant
import com.google.firebase.Firebase
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

private val EMAIL_REGEX = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")

private enum class AuthMode {
    SIGN_IN,
    CREATE_ACCOUNT,
}

fun signOutUser(onSignOutComplete: () -> Unit = {}) {
    Firebase.auth.signOut()
    onSignOutComplete()
}

internal fun friendlyAuthError(error: Throwable): String {
    return when (error) {
        is FirebaseAuthWeakPasswordException ->
            "Password must be at least 6 characters."
        is FirebaseAuthUserCollisionException ->
            "An account already exists for that email. Try signing in instead."
        is FirebaseAuthInvalidUserException ->
            "No wizard account was found for that email."
        is FirebaseAuthInvalidCredentialsException -> when (error.errorCode) {
            "ERROR_INVALID_EMAIL" -> "Please enter a valid email address."
            else -> "Incorrect email or password. Please try again."
        }
        is FirebaseNetworkException ->
            "Network error. Check your connection and try again."
        is FirebaseAuthException -> when (error.errorCode) {
            "ERROR_OPERATION_NOT_ALLOWED" ->
                "Email/Password sign-in is not enabled yet in Firebase Authentication."
            "ERROR_TOO_MANY_REQUESTS" ->
                "Too many attempts. Please wait a moment and try again."
            "ERROR_INVALID_EMAIL" ->
                "Please enter a valid email address."
            "ERROR_WRONG_PASSWORD", "ERROR_INVALID_CREDENTIAL" ->
                "Incorrect email or password. Please try again."
            "ERROR_USER_DISABLED" ->
                "This account has been disabled."
            else -> error.localizedMessage ?: "Authentication failed. Please try again."
        }
        else -> error.localizedMessage ?: "Authentication failed. Please try again."
    }
}

private fun validateEmailPassword(
    mode: AuthMode,
    email: String,
    password: String,
    confirmPassword: String,
    wizardName: String,
): String? {
    if (email.isBlank() || !EMAIL_REGEX.matches(email)) {
        return "Please enter a valid email address."
    }
    if (mode == AuthMode.SIGN_IN) {
        if (password.isBlank()) {
            return "Please enter your password."
        }
    } else {
        if (wizardName.isNotBlank() && wizardName.length !in 2..24) {
            return "Wizard name must be 2 to 24 characters."
        }
        if (password.length < 6) {
            return "Password must be at least 6 characters."
        }
        if (password != confirmPassword) {
            return "Passwords do not match."
        }
    }
    return null
}

@Composable
fun AuthScreen(
    onPrepareDisplayName: (String?) -> Unit = {},
    onAuthSuccess: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    val scrollState = rememberScrollState()

    var mode by rememberSaveable { mutableStateOf(AuthMode.SIGN_IN) }
    var wizardName by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var confirmPasswordVisible by rememberSaveable { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var infoMessage by remember { mutableStateOf<String?>(null) }

    fun submit() {
        focusManager.clearFocus()
        val cleanEmail = email.trim()
        val cleanName = wizardName.trim()
        val validationError = validateEmailPassword(
            mode = mode,
            email = cleanEmail,
            password = password,
            confirmPassword = confirmPassword,
            wizardName = cleanName,
        )
        if (validationError != null) {
            infoMessage = null
            errorMessage = validationError
            return
        }

        errorMessage = null
        infoMessage = null
        isLoading = true

        scope.launch {
            try {
                if (mode == AuthMode.SIGN_IN) {
                    onPrepareDisplayName(null)
                    Firebase.auth.signInWithEmailAndPassword(cleanEmail, password).await()
                } else {
                    val chosenName = cleanName.takeIf { it.length >= 2 }
                    onPrepareDisplayName(chosenName)
                    val result = Firebase.auth
                        .createUserWithEmailAndPassword(cleanEmail, password)
                        .await()
                    val user = result.user
                    if (user != null && chosenName != null) {
                        try {
                            val req = UserProfileChangeRequest.Builder()
                                .setDisplayName(chosenName)
                                .build()
                            user.updateProfile(req).await()
                        } catch (e: CancellationException) {
                            throw e
                        } catch (e: Exception) {
                            Log.w("Auth", "Failed to save display name on auth profile", e)
                        }
                    }
                }
                isLoading = false
                onAuthSuccess()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                onPrepareDisplayName(null)
                Log.e("Auth", "Email/password auth failed", e)
                isLoading = false
                errorMessage = friendlyAuthError(e)
            }
        }
    }

    fun sendPasswordReset() {
        focusManager.clearFocus()
        val cleanEmail = email.trim()
        if (cleanEmail.isBlank() || !EMAIL_REGEX.matches(cleanEmail)) {
            infoMessage = null
            errorMessage = "Enter your email address above to receive a reset link."
            return
        }
        errorMessage = null
        infoMessage = null
        isLoading = true
        scope.launch {
            try {
                Firebase.auth.sendPasswordResetEmail(cleanEmail).await()
                isLoading = false
                infoMessage = "Password reset link sent to $cleanEmail."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("Auth", "Password reset failed", e)
                isLoading = false
                errorMessage = friendlyAuthError(e)
            }
        }
    }

    val heroPreview = if (LocalInspectionMode.current) painterResource(R.drawable.img_hero_citadel) else null
    val crestPreview = if (LocalInspectionMode.current) painterResource(R.drawable.ic_spellcircle_fg) else null

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = BurnishedGold,
        unfocusedBorderColor = ArcaneOutline,
        focusedLabelColor = BurnishedGold,
        unfocusedLabelColor = MistLavender,
        focusedLeadingIconColor = BurnishedGold,
        unfocusedLeadingIconColor = DimRuneGray,
        focusedTrailingIconColor = BurnishedGold,
        unfocusedTrailingIconColor = DimRuneGray,
        focusedTextColor = StarlightWhite,
        unfocusedTextColor = StarlightWhite,
        cursorColor = BurnishedGold,
        focusedContainerColor = VelvetSurfaceVariant,
        unfocusedContainerColor = ObsidianNight.copy(alpha = 0.65f),
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianNight),
    ) {
        AsyncImage(
            model = R.drawable.img_hero_citadel,
            contentDescription = "Floating wizard duel citadel at dusk",
            placeholder = heroPreview,
            error = heroPreview,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(340.dp)
                .align(Alignment.TopCenter),
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to ObsidianNight.copy(alpha = 0.25f),
                        0.32f to ObsidianNight.copy(alpha = 0.78f),
                        0.58f to ObsidianNight,
                        1.0f to ObsidianNight,
                    )
                ),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp, vertical = 20.dp)
                .widthIn(max = 480.dp)
                .align(Alignment.TopCenter),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Spacer(Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .size(84.dp)
                    .clip(CircleShape)
                    .border(2.dp, BurnishedGold.copy(alpha = 0.75f), CircleShape)
                    .background(TwilightSurface),
                contentAlignment = Alignment.Center,
            ) {
                AsyncImage(
                    model = R.drawable.ic_spellcircle_fg,
                    contentDescription = "SpellCircle rune emblem",
                    placeholder = crestPreview,
                    error = crestPreview,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(84.dp),
                )
            }

            Spacer(Modifier.height(14.dp))

            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(4.dp))

            Text(
                text = stringResource(R.string.tagline).uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary,
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = stringResource(R.string.auth_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MistLavender,
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(20.dp))

            Surface(
                shape = RoundedCornerShape(24.dp),
                color = TwilightSurface.copy(alpha = 0.96f),
                border = BorderStroke(1.dp, ArcaneOutline.copy(alpha = 0.7f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    // Segmented Sign In / Create Account switch
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = ObsidianNight,
                        border = BorderStroke(1.dp, ArcaneOutlineSubtle),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            AuthModeSegment(
                                label = stringResource(R.string.auth_mode_sign_in),
                                selected = mode == AuthMode.SIGN_IN,
                                enabled = !isLoading,
                                onClick = {
                                    mode = AuthMode.SIGN_IN
                                    errorMessage = null
                                    infoMessage = null
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("auth_mode_sign_in"),
                            )
                            AuthModeSegment(
                                label = stringResource(R.string.auth_mode_create_account),
                                selected = mode == AuthMode.CREATE_ACCOUNT,
                                enabled = !isLoading,
                                onClick = {
                                    mode = AuthMode.CREATE_ACCOUNT
                                    errorMessage = null
                                    infoMessage = null
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("auth_mode_create_account"),
                            )
                        }
                    }

                    Spacer(Modifier.height(18.dp))

                    AnimatedVisibility(visible = mode == AuthMode.CREATE_ACCOUNT) {
                        Column {
                            OutlinedTextField(
                                value = wizardName,
                                onValueChange = { if (it.length <= 24) wizardName = it },
                                label = { Text(stringResource(R.string.auth_wizard_name_label)) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Filled.Person,
                                        contentDescription = null,
                                    )
                                },
                                singleLine = true,
                                enabled = !isLoading,
                                keyboardOptions = KeyboardOptions(
                                    capitalization = KeyboardCapitalization.Words,
                                    imeAction = ImeAction.Next,
                                ),
                                shape = RoundedCornerShape(14.dp),
                                colors = fieldColors,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("auth_wizard_name_input"),
                            )
                            Spacer(Modifier.height(12.dp))
                        }
                    }

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text(stringResource(R.string.auth_email_label)) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.Email,
                                contentDescription = null,
                            )
                        },
                        singleLine = true,
                        enabled = !isLoading,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next,
                        ),
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_email_input"),
                    )

                    Spacer(Modifier.height(12.dp))

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text(stringResource(R.string.auth_password_label)) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.Lock,
                                contentDescription = null,
                            )
                        },
                        trailingIcon = {
                            IconButton(
                                onClick = { passwordVisible = !passwordVisible },
                                modifier = Modifier.testTag("auth_toggle_password_visibility"),
                            ) {
                                Icon(
                                    imageVector = if (passwordVisible) {
                                        Icons.Filled.VisibilityOff
                                    } else {
                                        Icons.Filled.Visibility
                                    },
                                    contentDescription = stringResource(
                                        if (passwordVisible) R.string.auth_hide_password
                                        else R.string.auth_show_password
                                    ),
                                )
                            }
                        },
                        visualTransformation = if (passwordVisible) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        singleLine = true,
                        enabled = !isLoading,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = if (mode == AuthMode.CREATE_ACCOUNT) {
                                ImeAction.Next
                            } else {
                                ImeAction.Done
                            },
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = { if (mode == AuthMode.SIGN_IN) submit() }
                        ),
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_password_input"),
                    )

                    AnimatedVisibility(visible = mode == AuthMode.CREATE_ACCOUNT) {
                        Column {
                            Spacer(Modifier.height(12.dp))
                            OutlinedTextField(
                                value = confirmPassword,
                                onValueChange = { confirmPassword = it },
                                label = { Text(stringResource(R.string.auth_confirm_password_label)) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Filled.Lock,
                                        contentDescription = null,
                                    )
                                },
                                trailingIcon = {
                                    IconButton(
                                        onClick = { confirmPasswordVisible = !confirmPasswordVisible },
                                        modifier = Modifier.testTag("auth_toggle_confirm_visibility"),
                                    ) {
                                        Icon(
                                            imageVector = if (confirmPasswordVisible) {
                                                Icons.Filled.VisibilityOff
                                            } else {
                                                Icons.Filled.Visibility
                                            },
                                            contentDescription = stringResource(
                                                if (confirmPasswordVisible) R.string.auth_hide_password
                                                else R.string.auth_show_password
                                            ),
                                        )
                                    }
                                },
                                visualTransformation = if (confirmPasswordVisible) {
                                    VisualTransformation.None
                                } else {
                                    PasswordVisualTransformation()
                                },
                                singleLine = true,
                                enabled = !isLoading,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Password,
                                    imeAction = ImeAction.Done,
                                ),
                                keyboardActions = KeyboardActions(onDone = { submit() }),
                                shape = RoundedCornerShape(14.dp),
                                colors = fieldColors,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("auth_confirm_password_input"),
                            )
                        }
                    }

                    if (mode == AuthMode.SIGN_IN) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                        ) {
                            TextButton(
                                onClick = ::sendPasswordReset,
                                enabled = !isLoading,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("auth_forgot_password_button"),
                            ) {
                                Text(
                                    text = stringResource(R.string.auth_forgot_password),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = AstralCyan,
                                )
                            }
                        }
                    } else {
                        Spacer(Modifier.height(16.dp))
                    }

                    if (errorMessage != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = errorMessage!!,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(12.dp),
                                textAlign = TextAlign.Center,
                            )
                        }
                        Spacer(Modifier.height(14.dp))
                    }

                    if (infoMessage != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = CyanContainer,
                            border = BorderStroke(1.dp, AstralCyan.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = infoMessage!!,
                                style = MaterialTheme.typography.bodySmall,
                                color = AstralCyan,
                                modifier = Modifier.padding(12.dp),
                                textAlign = TextAlign.Center,
                            )
                        }
                        Spacer(Modifier.height(14.dp))
                    }

                    Button(
                        onClick = ::submit,
                        enabled = !isLoading,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BurnishedGold,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("auth_submit_button"),
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.5.dp,
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = stringResource(
                                    if (mode == AuthMode.SIGN_IN) R.string.auth_signing_in
                                    else R.string.auth_creating_account
                                ),
                                style = MaterialTheme.typography.labelLarge,
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = stringResource(
                                    if (mode == AuthMode.SIGN_IN) R.string.auth_submit_sign_in
                                    else R.string.auth_submit_create
                                ),
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = TwilightSurface.copy(alpha = 0.8f),
                border = BorderStroke(1.dp, ArcaneOutline.copy(alpha = 0.6f)),
            ) {
                Text(
                    text = "4 Schools • Custom Decks • Solo Bosses • Friend Room Codes",
                    style = MaterialTheme.typography.bodySmall,
                    color = MistLavender,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    textAlign = TextAlign.Center,
                )
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun AuthModeSegment(
    label: String,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) BurnishedGold else ObsidianNight,
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(enabled = enabled, onClick = onClick),
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) MaterialTheme.colorScheme.onPrimary else MistLavender,
                maxLines = 1,
            )
        }
    }
}
