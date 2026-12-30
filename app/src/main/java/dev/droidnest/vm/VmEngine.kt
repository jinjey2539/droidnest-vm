package dev.droidnest.vm

import android.net.Uri

/**
 * Boundary for a future native virtualization backend.
 * The starter app intentionally provides no fake or success-shaped implementation.
 */
interface VmEngine {
    fun start(systemImage: Uri)
    fun stop()
}
