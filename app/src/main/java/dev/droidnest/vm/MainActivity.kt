package dev.droidnest.vm

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private lateinit var imageStatus: TextView
    private var selectedImage: Uri? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showHome()
    }

    private fun showHome() {
        val padding = (24 * resources.displayMetrics.density).toInt()
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(padding, padding, padding, padding)
        }

        content.addView(TextView(this).apply {
            text = "DroidNest"
            textSize = 30f
        })
        content.addView(TextView(this).apply {
            text = "Android 虚拟机实验项目"
            textSize = 16f
            setPadding(0, padding / 3, 0, padding)
        })
        content.addView(TextView(this).apply {
            text = "目前是项目骨架：虚拟机执行引擎尚未集成。计划先支持通用 AOSP 测试镜像；不能直接启动 vivo 原厂系统。"
            textSize = 14f
        })
        content.addView(TextView(this).apply {
            val diagnostics = HostDiagnostics.read(this@MainActivity)
            text = buildString {
                appendLine("设备信息（仅供初步判断）")
                appendLine("CPU 架构：${diagnostics.supportedAbis}")
                appendLine("内存：可用 ${diagnostics.availableMemory} / 总量 ${diagnostics.totalMemory}")
                appendLine("应用可读 /dev/kvm：${if (diagnostics.canAccessKvmDevice) "是" else "否"}")
                appendLine("应用存储可用：${diagnostics.appStorageAvailable}")
                append("注：无法读取 /dev/kvm 不等于硬件一定不支持虚拟化。")
            }
            textSize = 14f
            setPadding(0, padding, 0, padding / 2)
        })

        val chooseImageButton = Button(this).apply {
            text = "选择来宾系统镜像"
            setOnClickListener { chooseImage() }
        }
        content.addView(chooseImageButton, buttonLayoutParams())

        imageStatus = TextView(this).apply {
            text = "尚未选择镜像"
            textSize = 14f
        }
        content.addView(imageStatus)

        content.addView(Button(this).apply {
            text = "启动虚拟机（尚未实现）"
            isEnabled = false
        }, buttonLayoutParams())

        setContentView(ScrollView(this).apply {
            isFillViewport = true
            addView(content)
        })
        selectedImage?.let(::showSelectedImage)
    }

    private fun buttonLayoutParams() =
        LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            topMargin = (16 * resources.displayMetrics.density).toInt()
            bottomMargin = (8 * resources.displayMetrics.density).toInt()
        }

    private fun chooseImage() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "*/*"
        }
        startActivityForResult(intent, REQUEST_IMAGE)
    }

    @Deprecated("Retained for compatibility with the platform-only starter app.")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != REQUEST_IMAGE || resultCode != RESULT_OK) return

        val uri = data?.data ?: return
        try {
            contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        } catch (error: SecurityException) {
            Toast.makeText(this, "无法保留镜像读取权限：${error.message}", Toast.LENGTH_LONG).show()
            return
        }
        selectedImage = uri
        showSelectedImage(uri)
    }

    private fun showSelectedImage(uri: Uri) {
        val displayName = contentResolver.query(
            uri,
            arrayOf(OpenableColumns.DISPLAY_NAME),
            null,
            null,
            null
        )?.use { cursor ->
            if (cursor.moveToFirst()) {
                cursor.getString(cursor.getColumnIndexOrThrow(OpenableColumns.DISPLAY_NAME))
            } else {
                null
            }
        }
        imageStatus.text = displayName ?: uri.lastPathSegment ?: uri.toString()
    }

    private companion object {
        const val REQUEST_IMAGE = 1
    }
}
