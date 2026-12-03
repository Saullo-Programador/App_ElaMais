package com.example.ela.ui.screens.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.ela.domain.model.User
import com.example.ela.ui.screens.auth.AuthViewModel
import com.example.ela.ui.screens.settings.SettingClickableItem
import com.example.ela.ui.screens.settings.SettingsSection
import com.example.ela.ui.theme.ElaTheme

@Composable
fun ProfileScreen(
    authViewModel: AuthViewModel = hiltViewModel(),
    onOpenSettings: () -> Unit
) {
    ProfileContent(
        user = authViewModel.currentUser,
        onOpenSettings = onOpenSettings
    )
}

@Composable
fun ProfileContent(
    user: User?,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val displayName = user?.displayName
        ?.takeIf { it.isNotBlank() }
        ?: user?.email
            ?.substringBefore('@')
            ?.takeIf { it.isNotBlank() }
            ?.replaceFirstChar { it.uppercase() }
        ?: "Usuária Ela+"

    val email = user?.email?.takeIf { it.isNotBlank() } ?: "Conta não identificada"
    val initial = displayName.firstOrNull()?.uppercase() ?: "E"

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Text(
            text = "Perfil",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = "Sua conta e preferências no Ela+",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            border = BorderStroke(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = initial,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = displayName,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = email,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = "Conta Ela+",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        SettingsSection(title = "Conta") {
            SettingClickableItem(
                icon = Icons.Default.Settings,
                title = "Configurações",
                description = "Notificações, aparência, privacidade e mais",
                onClick = onOpenSettings
            )
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Preview(showBackground = true)
@Composable
fun ProfileScreenPreview() {
    ElaTheme {
        ProfileContent(
            user = User(
                uid = "preview",
                email = "usuaria@email.com",
                displayName = "Ana"
            ),
            onOpenSettings = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ProfileScreenPreviewDark() {
    ElaTheme(darkTheme = true) {
        ProfileContent(
            user = User(
                uid = "preview",
                email = "usuaria@email.com",
                displayName = "Ana"
            ),
            onOpenSettings = {}
        )
    }
}
