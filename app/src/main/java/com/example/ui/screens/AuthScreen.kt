package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.data.AppLanguage
import com.example.data.HimJodiStrings
import com.example.data.attemptAutoSignIn
import com.example.data.onGoogleSignInClicked
import com.example.game.NepaliTileType
import com.example.ui.components.AnimatedHimalayanAtmosphere
import com.example.ui.components.LanguagePickerDialog
import com.example.ui.components.NepaliTile3DCard
import com.example.ui.theme.AlpineJade
import com.example.ui.theme.AlpineSlate
import com.example.ui.theme.HimalayanCrimson
import com.example.ui.theme.MarigoldGold
import com.example.ui.theme.MistSilver
import com.example.ui.theme.RhododendronRose
import com.example.ui.theme.SacredIndigo
import com.example.ui.theme.SnowWhite

@Composable
fun AuthScreen(
    language: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    onAuthSuccess: () -> Unit,
    onContinueWithoutLogin: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val isNepali = language != AppLanguage.ENGLISH
    var showLanguagePicker by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(500L)
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = { onAuthSuccess() },
            onUnauthenticated = {},
            scope = scope
        )
    }

    val infinite = rememberInfiniteTransition(label = "auth_tile_sway")
    val sway by infinite.animateFloat(
        initialValue = -14f,
        targetValue = 14f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sway"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(SacredIndigo)
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_himalaya_hero_1796463021382),
            contentDescription = "Himalayan mountains at golden sunrise",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xA60E172B),
                            Color(0xBF0E172B),
                            Color(0xF50E172B)
                        )
                    )
                )
        )

        AnimatedHimalayanAtmosphere(
            showPrayerFlags = true,
            showPetalMotes = true
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Language Toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 20.dp),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(
                    onClick = { showLanguagePicker = true },
                    modifier = Modifier.testTag("auth_language_toggle")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Language,
                        contentDescription = "Choose Language",
                        tint = MarigoldGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${language.nativeName} ▾",
                        color = SnowWhite,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            // Centerpiece Brand & 3D Nepali Tile Showcase
            Column(
                modifier = Modifier.widthIn(max = 520.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xCC5E0D1B),
                    modifier = Modifier.border(1.dp, MarigoldGold.copy(alpha = 0.7f), RoundedCornerShape(50))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Verified,
                            contentDescription = null,
                            tint = MarigoldGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = HimJodiStrings.madeInNepalBadge(language, isGuest = false),
                            style = MaterialTheme.typography.labelMedium,
                            color = SnowWhite
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = HimJodiStrings.appTitle(language),
                    style = MaterialTheme.typography.displayLarge,
                    color = MarigoldGold
                )
                Text(
                    text = HimJodiStrings.subtitleTagline(language),
                    style = MaterialTheme.typography.titleMedium,
                    color = SnowWhite,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(22.dp))

                // Rotating 3D Tile Trio Preview (Himal, Nepal Flag, Dhaka Topi, Yeti)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NepaliTile3DCard(
                        type = NepaliTileType.NEPAL_FLAG,
                        size = 64.dp,
                        rotationYDegrees = sway
                    )
                    NepaliTile3DCard(
                        type = NepaliTileType.HIMAL,
                        size = 82.dp,
                        highlighted = true,
                        rotationYDegrees = -sway * 0.8f
                    )
                    NepaliTile3DCard(
                        type = NepaliTileType.DHAKA_TOPI,
                        size = 64.dp,
                        rotationYDegrees = sway
                    )
                    NepaliTile3DCard(
                        type = NepaliTileType.YETI,
                        size = 64.dp,
                        rotationYDegrees = -sway
                    )
                }

                Spacer(modifier = Modifier.height(26.dp))

                // Glassmorphic Sign-In Card
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = AlpineSlate.copy(alpha = 0.90f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MarigoldGold.copy(alpha = 0.45f), RoundedCornerShape(24.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = MarigoldGold,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = if (isNepali) "१–१०० स्टेज क्लाउड सुरक्षा" else "1–100 Stage Cloud Sync",
                                style = MaterialTheme.typography.titleMedium,
                                color = MarigoldGold
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = if (isNepali) {
                                "आफ्नो १–१०० स्टेजको प्रगति, तारा र उत्कृष्ट स्कोर क्लाउडमा सुरक्षित राख्न Google खाताबाट साइन इन गर्नुहोस्।"
                            } else {
                                "Sign in with Google to safely sync your 1–100 stage journey, stars, and high scores across devices."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MistSilver,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        // Direct Instant Play (Continue without Login — Test / Demo Mode)
                        Button(
                            onClick = onContinueWithoutLogin,
                            enabled = !isLoading,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AlpineJade,
                                contentColor = SacredIndigo,
                                disabledContainerColor = AlpineJade.copy(alpha = 0.5f)
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .border(1.5.dp, MarigoldGold, RoundedCornerShape(16.dp))
                                .testTag("continue_without_login_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = "Continue without Login",
                                tint = SacredIndigo,
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = HimJodiStrings.continueWithoutLogin(language),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (isNepali) "टेस्ट / डेमो मोड — प्रगति यही फोनमा सुरक्षित रहन्छ"
                            else "Test / Demo Mode — Progress saved locally on device",
                            style = MaterialTheme.typography.labelSmall,
                            color = MistSilver.copy(alpha = 0.85f),
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            HorizontalDivider(
                                modifier = Modifier.weight(1f),
                                color = MistSilver.copy(alpha = 0.25f)
                            )
                            Text(
                                text = if (isNepali) "वा" else "OR",
                                style = MaterialTheme.typography.labelSmall,
                                color = MistSilver
                            )
                            HorizontalDivider(
                                modifier = Modifier.weight(1f),
                                color = MistSilver.copy(alpha = 0.25f)
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))

                        OutlinedButton(
                            onClick = {
                                errorMessage = null
                                isLoading = true
                                onGoogleSignInClicked(
                                    context = context,
                                    credentialManager = credentialManager,
                                    onAuthSuccess = {
                                        isLoading = false
                                        onAuthSuccess()
                                    },
                                    onAuthError = { msg ->
                                        isLoading = false
                                        errorMessage = msg
                                    },
                                    scope = scope,
                                    onAuthCancelled = {
                                        isLoading = false
                                    }
                                )
                            },
                            enabled = !isLoading,
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = HimalayanCrimson.copy(alpha = 0.85f),
                                contentColor = SnowWhite
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .border(1.dp, MarigoldGold.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
                                .testTag("google_sign_in_button")
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = MarigoldGold,
                                    strokeWidth = 2.5.dp
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = if (isNepali) "प्रतीक्षा गर्नुहोस्..." else "Signing in...",
                                    style = MaterialTheme.typography.titleSmall
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.AccountCircle,
                                    contentDescription = "Google Sign In",
                                    tint = MarigoldGold,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = HimJodiStrings.signInWithGoogle(language),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        if (errorMessage != null) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = errorMessage!!,
                                style = MaterialTheme.typography.bodySmall,
                                color = RhododendronRose,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            // MindSpark Education & Technology Footer
            Column(
                modifier = Modifier.padding(top = 24.dp, bottom = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (isNepali) "माइन्डस्पार्क एजुकेशन एण्ड टेक्नोलोजीद्वारा निर्मित"
                    else "Crafted by MindSpark Education & Technology",
                    style = MaterialTheme.typography.labelLarge,
                    color = MarigoldGold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "MindSpark Education & Technology • Nepal",
                    style = MaterialTheme.typography.labelSmall,
                    color = MistSilver.copy(alpha = 0.8f),
                    textAlign = TextAlign.Center
                )
            }
        }

        if (showLanguagePicker) {
            LanguagePickerDialog(
                currentLanguage = language,
                onSelectLanguage = onSelectLanguage,
                onDismiss = { showLanguagePicker = false }
            )
        }
    }
}
