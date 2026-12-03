package com.mrskillfull.gelatostock.presentation

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import android.util.Log
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.ViewModelStoreOwner
import com.mrskillfull.gelatostock.TwoLopesApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

internal data class AppRelease(val version: String, val notes: String, val apkUrl: String)

internal fun parseReleaseJson(content: String): AppRelease {
    val json = JSONObject(content)
    val version = json.getString("tag_name").removePrefix("v").removePrefix("V")
    val assets = json.getJSONArray("assets")
    var apkUrl: String? = null
    for (index in 0 until assets.length()) {
        val asset = assets.getJSONObject(index)
        if (asset.getString("name").matches(Regex("(?i)gelato-?stock-v\\d+[._-]\\d+[._-]\\d+\\.apk"))) {
            apkUrl = asset.getString("browser_download_url")
            break
        }
    }
    if (apkUrl == null) {
        for (index in 0 until assets.length()) {
            val asset = assets.getJSONObject(index)
            if (asset.getString("name").endsWith(".apk", ignoreCase = true)) {
                apkUrl = asset.getString("browser_download_url")
                break
            }
        }
    }
    return AppRelease(version, json.optString("body"), checkNotNull(apkUrl) {
        "APK não encontrado nos assets da release."
    })
}

internal fun compareVersions(first: String, second: String): Int {
    fun parts(value: String) = value.removePrefix("v").removePrefix("V")
        .split('.', '-', '_').map { it.toIntOrNull() ?: 0 }
    val left = parts(first)
    val right = parts(second)
    for (index in 0 until maxOf(left.size, right.size)) {
        val difference = left.getOrElse(index) { 0 }.compareTo(right.getOrElse(index) { 0 })
        if (difference != 0) return difference
    }
    return 0
}

private class UpdateViewModel(application: android.app.Application) : ViewModel() {
    private val appContext = application.applicationContext
    private val _release = MutableStateFlow<AppRelease?>(null)
    val release = _release.asStateFlow()
    private val _downloading = MutableStateFlow(false)
    val downloading = _downloading.asStateFlow()
    private val _notice = MutableStateFlow<String?>(null)
    val notice = _notice.asStateFlow()
    private val _downloadedVersion = MutableStateFlow<String?>(null)
    val downloadedVersion = _downloadedVersion.asStateFlow()

    init {
        if ((application as TwoLopesApplication).tryStartUpdateCheck()) {
            viewModelScope.launch {
                try {
                    val latest = withContext(Dispatchers.IO) { fetchLatestRelease() }
                    val installed = appContext.packageManager.getPackageInfo(appContext.packageName, 0).versionName.orEmpty()
                    if (compareVersions(latest.version, installed) > 0) _release.value = latest
                    else _notice.value = "Você já está usando a versão mais recente."
                } catch (exception: Exception) {
                    Log.e("GelatoStockUpdate", "Falha ao consultar release do GitHub", exception)
                    _notice.value = "Não foi possível verificar atualizações agora."
                }
            }
        }
    }

    fun dismissRelease() { if (!_downloading.value) _release.value = null }
    fun consumeNotice() { _notice.value = null }
    fun consumeDownloadedVersion() { _downloadedVersion.value = null }

    fun download(release: AppRelease) {
        if (_downloading.value) return
        _downloading.value = true
        viewModelScope.launch {
            val success = withContext(Dispatchers.IO) { downloadApk(release.apkUrl, apkFile(appContext, release.version)) }
            _downloading.value = false
            if (success) _downloadedVersion.value = release.version
            else _notice.value = "Não foi possível baixar a atualização. Tente novamente."
        }
    }

    class Factory(private val application: android.app.Application) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = UpdateViewModel(application) as T
    }
}

@Composable
fun UpdateChecker(context: Context, snackbarHostState: SnackbarHostState) {
    val app = context.applicationContext as TwoLopesApplication
    val updateModel = ViewModelProvider(
        context as ViewModelStoreOwner,
        UpdateViewModel.Factory(app)
    )[UpdateViewModel::class.java]
    val release by updateModel.release.collectAsStateWithLifecycle()
    val downloading by updateModel.downloading.collectAsStateWithLifecycle()
    val notice by updateModel.notice.collectAsStateWithLifecycle()
    val downloadedVersion by updateModel.downloadedVersion.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()

    LaunchedEffect(notice) {
        notice?.let {
            snackbarHostState.showSnackbar(it, duration = SnackbarDuration.Short)
            updateModel.consumeNotice()
        }
    }

    LaunchedEffect(downloadedVersion) {
        downloadedVersion?.let { version ->
            updateModel.consumeDownloadedVersion()
            beginInstall(context, apkFile(context, version), snackbarHostState, scope)
        }
    }

    LaunchedEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val prefs = context.getSharedPreferences("updates", Context.MODE_PRIVATE)
                val version = prefs.getString("awaiting_install_permission", null) ?: return@LifecycleEventObserver
                prefs.edit().remove("awaiting_install_permission").apply()
                try {
                    if (Build.VERSION.SDK_INT < 26 || context.packageManager.canRequestPackageInstalls()) {
                        installApk(context, apkFile(context, version), snackbarHostState, scope)
                    }
                } catch (exception: Exception) {
                    Log.e("GelatoStockUpdate", "Falha ao verificar permissão de instalação", exception)
                    showInstallError(snackbarHostState, scope)
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        try { awaitCancellation() } finally { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    release?.let { target ->
        AlertDialog(
            onDismissRequest = { updateModel.dismissRelease() },
            title = { Text("Atualização disponível: ${target.version}") },
            text = {
                Column(Modifier.heightIn(max = 360.dp).verticalScroll(rememberScrollState())) {
                    Text(target.notes.ifBlank { "Uma nova versão está disponível." }, Modifier.padding(bottom = 8.dp))
                    if (downloading) Text("Baixando atualização…")
                }
            },
            confirmButton = {
                Button(enabled = !downloading, onClick = {
                    val file = apkFile(context, target.version)
                    if (file.isFile && file.length() > 0L) beginInstall(context, file, snackbarHostState, scope)
                    else updateModel.download(target)
                }) { Text(if (downloading) "Baixando…" else "Instalar agora") }
            },
            dismissButton = {
                TextButton(enabled = !downloading, onClick = { updateModel.dismissRelease() }) { Text("Deixar para depois") }
            }
        )
    }
}

private fun fetchLatestRelease(): AppRelease {
    val connection = URL("https://api.github.com/repos/MrSkillFull/gelato-stock/releases/latest")
        .openConnection() as HttpURLConnection
    connection.connectTimeout = 12000
    connection.readTimeout = 12000
    connection.setRequestProperty("Accept", "application/vnd.github+json")
    connection.setRequestProperty("User-Agent", "GelatoStock-Android")
    try {
        check(connection.responseCode == HttpURLConnection.HTTP_OK)
        return parseReleaseJson(connection.inputStream.bufferedReader().use { it.readText() })
    } finally {
        connection.disconnect()
    }
}

private fun apkFile(context: Context, version: String) =
    File(context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), "gelatostock-v$version.apk")

private fun downloadApk(url: String, destination: File): Boolean {
    val temporary = File(destination.parentFile, destination.name + ".part")
    return try {
        destination.parentFile?.mkdirs()
        val connection = URL(url).openConnection() as HttpURLConnection
        connection.connectTimeout = 15000
        connection.readTimeout = 30000
        connection.setRequestProperty("User-Agent", "GelatoStock-Android")
        try {
            check(connection.responseCode == HttpURLConnection.HTTP_OK)
            connection.inputStream.use { input -> temporary.outputStream().use(input::copyTo) }
            check(temporary.length() > 0L)
            if (destination.exists()) check(destination.delete())
            check(temporary.renameTo(destination))
            true
        } finally {
            connection.disconnect()
        }
    } catch (exception: Exception) {
        Log.e("GelatoStockUpdate", "Falha ao baixar APK", exception)
        temporary.delete()
        false
    }
}

private fun showInstallError(host: SnackbarHostState, scope: CoroutineScope) {
    scope.launch { host.showSnackbar("Não foi possível abrir a instalação. Tente novamente.") }
}

private fun beginInstall(context: Context, file: File, host: SnackbarHostState, scope: CoroutineScope) {
    if (!file.isFile || file.length() == 0L) {
        showInstallError(host, scope)
        return
    }
    try {
        if (Build.VERSION.SDK_INT >= 26 && !context.packageManager.canRequestPackageInstalls()) {
            context.getSharedPreferences("updates", Context.MODE_PRIVATE).edit()
                .putString("awaiting_install_permission", file.nameWithoutExtension.removePrefix("gelatostock-v"))
                .apply()
            val intent = Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${context.packageName}"))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            try {
                context.startActivity(intent)
            } catch (exception: Exception) {
                Log.w("GelatoStockUpdate", "Tela de permissão específica indisponível", exception)
                context.startActivity(Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }
            return
        }
        installApk(context, file, host, scope)
    } catch (exception: Exception) {
        Log.e("GelatoStockUpdate", "Falha ao iniciar instalação", exception)
        showInstallError(host, scope)
    }
}

private fun installApk(context: Context, file: File, host: SnackbarHostState, scope: CoroutineScope) {
    try {
        check(file.isFile && file.length() > 0L)
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        context.startActivity(
            Intent(Intent.ACTION_VIEW).setDataAndType(uri, "application/vnd.android.package-archive")
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    } catch (exception: Exception) {
        Log.e("GelatoStockUpdate", "Falha ao abrir instalador do APK", exception)
        showInstallError(host, scope)
    }
}
