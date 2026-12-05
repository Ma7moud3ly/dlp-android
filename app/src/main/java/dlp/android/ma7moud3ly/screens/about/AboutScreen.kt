package dlp.android.ma7moud3ly.screens.about

import android.app.Activity
import android.content.Intent
import androidx.activity.compose.LocalActivity
import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import dlp.android.ma7moud3ly.MainViewModel
import dlp.android.ma7moud3ly.managers.DownloadManager
import androidx.core.net.toUri


@Composable
fun AboutScreen() {
    val activity = LocalActivity.current as ComponentActivity
    val viewModel: MainViewModel = viewModel(activity)
    val downloadManager = remember { DownloadManager.instance }
    val dlpVersion = remember { downloadManager.dlpVersion() }
    val dlpUpdate by viewModel.dlpUpdate


    AboutScreenContent(
        dlpVersion = dlpVersion,
        dlpUpdate = dlpUpdate,
        onCheckUpdate = viewModel::checkDlpUpdate,
        onInstallUpdate = viewModel::installDlpUpdate,
        onRestart = { restartApp(activity) },
        onOpenRepo = {
            try {
                val url = "https://github.com/Ma7moud3ly/dlp-android"
                val browserIntent = Intent(Intent.ACTION_VIEW, url.toUri())
                activity.startActivity(browserIntent)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    )
}

/**
 * Relaunches the app in a new process, so Python loads the updated yt-dlp.
 */
private fun restartApp(activity: Activity) {
    val component = activity.packageManager
        .getLaunchIntentForPackage(activity.packageName)?.component ?: return
    activity.startActivity(Intent.makeRestartActivityTask(component))
    Runtime.getRuntime().exit(0)
}
