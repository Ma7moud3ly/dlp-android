package dlp.android.ma7moud3ly.model

/**
 * State of the in-app yt-dlp update.
 */
sealed interface DlpUpdate {
    data object Idle : DlpUpdate
    data object Checking : DlpUpdate
    data object UpToDate : DlpUpdate
    data class Available(val version: String) : DlpUpdate
    data class Downloading(val version: String) : DlpUpdate

    // Installed, loads on the next app start.
    data class Installed(val version: String) : DlpUpdate
    data class Failed(val message: String) : DlpUpdate
}
