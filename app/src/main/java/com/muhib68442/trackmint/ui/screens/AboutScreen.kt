package com.muhib68442.trackmint.ui.screens

import android.content.Intent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.muhib68442.trackmint.BuildConfig
import com.muhib68442.trackmint.R

private const val REPO_URL = "https://github.com/Muhib68442/TrackMint"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("About") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_trackmint_logo),
                    contentDescription = null,
                    modifier = Modifier.size(56.dp),
                    tint = androidx.compose.ui.graphics.Color.Unspecified,
                )
                Column {
                    Text("TrackMint", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "Version ${BuildConfig.VERSION_NAME}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Text(
                "A simple, offline-first tracker for deposits and expenses. " +
                    "Your data stays on this device in a local database.",
                style = MaterialTheme.typography.bodyMedium,
            )

            Card {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text("What's new in v2", style = MaterialTheme.typography.titleSmall)
                    listOf(
                        "Rebuilt as a native Android app with a local SQLite database.",
                        "Records with deposits, expenses and a running balance.",
                        "Dashboard, statistics and a refreshed Material 3 design.",
                        "Backup and restore, including migration from v1 backups.",
                        "Light, dark and dynamic color themes.",
                    ).forEach { line ->
                        Text("•  $line", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            Card {
                Column {
                    ListItem(
                        headlineContent = { Text("Source code") },
                        supportingContent = { Text("View the project on GitHub") },
                        leadingContent = { Icon(Icons.Filled.Code, contentDescription = null) },
                        modifier = Modifier.clickable { uriHandler.openUri(REPO_URL) },
                    )
                    HorizontalDivider()
                    ListItem(
                        headlineContent = { Text("Share TrackMint") },
                        supportingContent = { Text("Send the project link to a friend") },
                        leadingContent = { Icon(Icons.Filled.Share, contentDescription = null) },
                        modifier = Modifier.clickable {
                            val share = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(
                                    Intent.EXTRA_TEXT,
                                    "TrackMint — a simple offline tracker for deposits and expenses.\n$REPO_URL",
                                )
                            }
                            context.startActivity(Intent.createChooser(share, "Share TrackMint"))
                        },
                    )
                }
            }

            Spacer(Modifier.size(8.dp))
            Text(
                "Built with Kotlin, Jetpack Compose and Room.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                "Uses the Poppins typeface (SIL Open Font License).",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
