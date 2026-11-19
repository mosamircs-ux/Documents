@file:OptIn(ExperimentalMaterial3Api::class)

package org.fossify.documents.activities

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.fossify.commons.activities.BaseComposeActivity
import org.fossify.commons.compose.extensions.enableEdgeToEdgeSimple
import org.fossify.commons.compose.theme.SimpleTheme
import org.fossify.documents.BuildConfig
import org.fossify.documents.R
import org.fossify.documents.ui.theme.DocumentsAppThemeSurface
import org.fossify.documents.ui.theme.LocalDocPulseColors

class AboutDocPulseActivity : BaseComposeActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdgeSimple()
        setContent {
            DocumentsAppThemeSurface {
                AboutDocPulseScreen(onBack = ::finish)
            }
        }
    }
}

@Composable
private fun AboutDocPulseScreen(onBack: () -> Unit) {
    val palette = LocalDocPulseColors.current

    Scaffold(
        containerColor = SimpleTheme.colorScheme.surface,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(id = org.fossify.commons.R.string.about),
                        style = SimpleTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(id = org.fossify.commons.R.string.back),
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = SimpleTheme.colorScheme.surface,
                    titleContentColor = SimpleTheme.colorScheme.onSurface,
                    navigationIconContentColor = SimpleTheme.colorScheme.onSurface,
                ),
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(palette.headerStart, palette.headerEnd),
                        ),
                        shape = RoundedCornerShape(24.dp),
                    )
                    .padding(24.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Surface(
                        modifier = Modifier.size(64.dp),
                        shape = RoundedCornerShape(18.dp),
                        color = Color.White.copy(alpha = 0.14f),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_launcher_foreground),
                                contentDescription = stringResource(id = R.string.app_name),
                                modifier = Modifier.size(56.dp),
                                tint = Color.Unspecified,
                            )
                        }
                    }
                    Column {
                        Text(
                            text = stringResource(id = R.string.app_name),
                            style = SimpleTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                        )
                        Text(
                            text = stringResource(id = R.string.docpulse_tagline),
                            style = SimpleTheme.typography.bodyMedium,
                            color = Color(0xFF99F6E4),
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stringResource(id = R.string.about_version_label, BuildConfig.VERSION_NAME),
                            style = SimpleTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.82f),
                        )
                        Text(
                            text = stringResource(id = R.string.about_package_label, BuildConfig.APPLICATION_ID),
                            style = SimpleTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.68f),
                        )
                    }
                }
            }

            AboutInfoCard(
                icon = Icons.Filled.Description,
                title = stringResource(id = R.string.about_supported_formats_title),
                body = stringResource(id = R.string.about_supported_formats_body),
            )

            AboutInfoCard(
                icon = Icons.Filled.Gavel,
                title = stringResource(id = R.string.about_license_title),
                body = stringResource(id = R.string.about_license_body),
            )
        }
    }
}

@Composable
private fun AboutInfoCard(
    icon: ImageVector,
    title: String,
    body: String,
) {
    val palette = LocalDocPulseColors.current

    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.outlinedCardColors(containerColor = palette.cardContainer),
        border = BorderStroke(1.dp, palette.cardBorder),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = palette.tealAccent,
                    modifier = Modifier.size(22.dp),
                )
                Text(
                    text = title,
                    style = SimpleTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = SimpleTheme.colorScheme.onSurface,
                )
            }
            Text(
                text = body,
                style = SimpleTheme.typography.bodyMedium,
                color = palette.subtleText,
            )
        }
    }
}
