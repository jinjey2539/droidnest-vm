package dev.droidnest.vm

import android.app.Activity
import android.app.ActivityManager
import android.content.Context
import android.os.Build
import android.os.StatFs
import java.io.File
import java.util.Locale

data class HostDiagnostics(
    val supportedAbis: String,
    val totalMemory: String,
    val availableMemory: String,
    val appStorageAvailable: String,
    val canAccessKvmDevice: Boolean
) {
    companion object {
        fun read(activity: Activity): HostDiagnostics {
            val memory = ActivityManager.MemoryInfo()
            val activityManager =
                activity.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
            activityManager.getMemoryInfo(memory)

            val storage = StatFs(activity.filesDir.absolutePath)
            return HostDiagnostics(
                supportedAbis = Build.SUPPORTED_ABIS.joinToString(),
                totalMemory = formatBytes(memory.totalMem),
                availableMemory = formatBytes(memory.availMem),
                appStorageAvailable = formatBytes(storage.availableBytes),
                canAccessKvmDevice = File("/dev/kvm").canRead()
            )
        }

        private fun formatBytes(bytes: Long): String {
            val gibibytes = bytes.toDouble() / (1024 * 1024 * 1024)
            return String.format(Locale.getDefault(), "%.1f GiB", gibibytes)
        }
    }
}
