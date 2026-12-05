package dlp.android.ma7moud3ly.managers

import android.content.Context
import android.util.Log
import com.chaquo.python.Python
import dlp.android.ma7moud3ly.BuildConfig
import dlp.android.ma7moud3ly.model.DlpUpdate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URI

/**
 * Updates yt-dlp at runtime: downloads the latest release from GitHub into app storage,
 * and (dlp_updater.py) loads it ahead of the bundled copy from the next app start.
 *
 * @property python The Python interpreter instance.
 * @property baseDir Where downloaded releases are stored.
 */
class YtDlpUpdater private constructor(
    private val python: Python,
    private val baseDir: File
) {
    private val module get() = python.getModule("dlp_updater")

    companion object {
        private const val TAG = "YtDlpUpdater"
        private const val LATEST_RELEASE =
            "https://api.github.com/repos/yt-dlp/yt-dlp/releases/latest"
        private const val RELEASE_ASSET =
            "https://github.com/yt-dlp/yt-dlp/releases/download/%s/yt-dlp"

        lateinit var instance: YtDlpUpdater
            private set

        /**
         * Creates the static instance and loads the installed yt-dlp release, if any.
         * Must run before (downloader.py) is loaded.
         */
        fun init(context: Context, python: Python) {
            if (::instance.isInitialized) return
            instance = YtDlpUpdater(python, File(context.filesDir, "yt-dlp"))
            val active = instance.module.callAttr(
                "activate",
                instance.baseDir.path,
                BuildConfig.VERSION_CODE
            )
            Log.i(TAG, "installed release = $active")
        }
    }

    /**
     * Compares the latest GitHub release with the loaded yt-dlp.
     * @return [DlpUpdate.Available], [DlpUpdate.Installed] if it is already installed
     * and waits for a restart, or [DlpUpdate.UpToDate].
     */
    suspend fun check(): DlpUpdate = withContext(Dispatchers.IO) {
        val latest = open(LATEST_RELEASE).bufferedReader().use {
            JSONObject(it.readText()).getString("tag_name")
        }
        val loaded = module.callAttr("loaded_version").toString()
        val installed = module.callAttr("installed_version", baseDir.path)?.toString()
        Log.i(TAG, "latest = $latest, loaded = $loaded, installed = $installed")
        when {
            !isNewer(latest, loaded) -> DlpUpdate.UpToDate
            latest == installed -> DlpUpdate.Installed(latest)
            else -> DlpUpdate.Available(latest)
        }
    }

    /**
     * Downloads and installs the given yt-dlp release; it loads on the next app start.
     * @return The installed version.
     */
    suspend fun install(version: String): String = withContext(Dispatchers.IO) {
        baseDir.mkdirs()
        val zip = File(baseDir, "download.zip")
        open(RELEASE_ASSET.format(version)).use { input ->
            zip.outputStream().use { input.copyTo(it) }
        }
        module.callAttr("install", zip.path, baseDir.path, BuildConfig.VERSION_CODE).toString()
    }

    private fun open(url: String): InputStream {
        val connection = URI(url).toURL().openConnection() as HttpURLConnection
        connection.connectTimeout = 15_000
        connection.readTimeout = 30_000
        connection.setRequestProperty("User-Agent", "dlp-android")
        val code = connection.responseCode
        if (code != HttpURLConnection.HTTP_OK) {
            connection.disconnect()
            throw IOException("HTTP $code")
        }
        return connection.inputStream
    }

    // Compares dotted versions such as "2026.11.30" and "2026.11.30.1".
    private fun isNewer(latest: String, current: String): Boolean {
        val a = latest.split('.').map { it.toIntOrNull() ?: 0 }
        val b = current.split('.').map { it.toIntOrNull() ?: 0 }
        for (i in 0 until maxOf(a.size, b.size)) {
            val diff = a.getOrElse(i) { 0 } - b.getOrElse(i) { 0 }
            if (diff != 0) return diff > 0
        }
        return false
    }
}
