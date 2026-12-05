package dlp.android.ma7moud3ly

import android.util.Log
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dlp.android.ma7moud3ly.managers.YtDlpUpdater
import dlp.android.ma7moud3ly.model.DlpUpdate
import dlp.android.ma7moud3ly.model.DownloadInfo
import dlp.android.ma7moud3ly.model.MediaInfo
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.launch

private const val TAG = "MainViewModel"

class MainViewModel : ViewModel() {
    val snackbarMessage = MutableSharedFlow<String>(replay = 0)
    val selectedTabIndex = MutableSharedFlow<Int>(replay = 0)
    val downloadList = mutableStateListOf<DownloadInfo>()
    val mediaInfo = mutableStateOf<MediaInfo?>(null)
    val dlpUpdate = mutableStateOf<DlpUpdate>(DlpUpdate.Idle)

    /**
     * Checks GitHub for a newer yt-dlp release.
     */
    fun checkDlpUpdate() {
        dlpUpdate.value = DlpUpdate.Checking
        viewModelScope.launch {
            dlpUpdate.value = try {
                YtDlpUpdater.instance.check()
            } catch (e: Exception) {
                Log.e(TAG, "checkDlpUpdate", e)
                DlpUpdate.Failed(e.message.orEmpty())
            }
        }
    }

    /**
     * Downloads and installs the given yt-dlp release.
     */
    fun installDlpUpdate(version: String) {
        dlpUpdate.value = DlpUpdate.Downloading(version)
        viewModelScope.launch {
            dlpUpdate.value = try {
                DlpUpdate.Installed(YtDlpUpdater.instance.install(version))
            } catch (e: Exception) {
                Log.e(TAG, "installDlpUpdate", e)
                DlpUpdate.Failed(e.message.orEmpty())
            }
        }
    }
}
