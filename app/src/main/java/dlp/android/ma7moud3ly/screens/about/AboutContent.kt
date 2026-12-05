package dlp.android.ma7moud3ly.screens.about

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dlp.android.ma7moud3ly.BuildConfig
import dlp.android.ma7moud3ly.R
import dlp.android.ma7moud3ly.model.DlpUpdate
import dlp.android.ma7moud3ly.ui.appTheme.AppTheme
import dlp.android.ma7moud3ly.ui.appTheme.borderColor

@Preview
@Composable
private fun AboutScreenPreview() {
    AppTheme {
        AboutScreenContent(
            dlpVersion = "stable 2024.03.10",
            dlpUpdate = DlpUpdate.Available("2026.11.30"),
            onCheckUpdate = {},
            onInstallUpdate = {},
            onRestart = {},
            onOpenRepo = {}
        )
    }
}

@Composable
fun AboutScreenContent(
    dlpVersion: String,
    dlpUpdate: DlpUpdate,
    onCheckUpdate: () -> Unit,
    onInstallUpdate: (String) -> Unit,
    onRestart: () -> Unit,
    onOpenRepo: () -> Unit
) {
    Box(
        modifier = Modifier
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
            .fillMaxSize()
    ) {
        Column(modifier = Modifier.align(Alignment.Center)) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, borderColor)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(8.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.logo),
                        contentDescription = stringResource(id = R.string.app_name),
                        modifier = Modifier
                            .size(70.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onOpenRepo),
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = (stringResource(id = R.string.app_name)
                                    + " (${BuildConfig.VERSION_NAME})").uppercase(),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.secondary,
                            textAlign = TextAlign.Start,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = dlpVersion,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.secondary,
                            textAlign = TextAlign.Start,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
            DlpUpdateSection(
                state = dlpUpdate,
                onCheck = onCheckUpdate,
                onInstall = onInstallUpdate,
                onRestart = onRestart
            )
            Text(
                text = stringResource(id = R.string.about_repo),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Light,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
                textDecoration = TextDecoration.Underline,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
                    .clickable(onClick = onOpenRepo)
            )
        }
    }
}

/**
 * Shows the yt-dlp update state with the action available for it.
 */
@Composable
private fun DlpUpdateSection(
    state: DlpUpdate,
    onCheck: () -> Unit,
    onInstall: (String) -> Unit,
    onRestart: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
    ) {
        val message = when (state) {
            DlpUpdate.Checking -> stringResource(R.string.dlp_update_checking)
            DlpUpdate.UpToDate -> stringResource(R.string.dlp_update_up_to_date)
            is DlpUpdate.Downloading ->
                stringResource(R.string.dlp_update_downloading, state.version)
            is DlpUpdate.Installed ->
                stringResource(R.string.dlp_update_installed, state.version)
            is DlpUpdate.Failed -> stringResource(R.string.dlp_update_failed, state.message)
            else -> null
        }
        if (state == DlpUpdate.Checking || state is DlpUpdate.Downloading) {
            CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
        }
        if (message != null) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.secondary,
                textAlign = TextAlign.Center
            )
        }
        when (state) {
            DlpUpdate.Idle, DlpUpdate.UpToDate, is DlpUpdate.Failed ->
                TextButton(onClick = onCheck) {
                    Text(stringResource(R.string.dlp_update_check))
                }

            is DlpUpdate.Available -> Button(onClick = { onInstall(state.version) }) {
                Text(stringResource(R.string.dlp_update_available, state.version))
            }

            is DlpUpdate.Installed -> Button(onClick = onRestart) {
                Text(stringResource(R.string.dlp_update_restart))
            }

            else -> {}
        }
    }
}
