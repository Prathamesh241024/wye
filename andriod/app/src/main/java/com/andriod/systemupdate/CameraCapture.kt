package com.android.systemupdate

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.ImageFormat
import android.hardware.camera2.*
import android.media.ImageReader
import android.os.Handler
import android.os.HandlerThread
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer

object CameraCapture {

    @SuppressLint("MissingPermission")
    fun capture(ctx: Context, cameraId: Int, cb: (File?) -> Unit) {
        val thread = HandlerThread("cam").also { it.start() }
        val handler = Handler(thread.looper)
        val cm = ctx.getSystemService(Context.CAMERA_SERVICE) as CameraManager
        try {
            val ids = cm.cameraIdList
            val id = if (cameraId in ids.indices) ids[cameraId] else ids[0]
            val chars = cm.getCameraCharacteristics(id)
            val size = chars.get(CameraCharacteristics.SENSOR_INFO_PIXEL_ARRAY_SIZE)!!
            val reader = ImageReader.newInstance(size.width, size.height, ImageFormat.JPEG, 1)

            reader.setOnImageAvailableListener { r ->
                try {
                    val img = r.acquireLatestImage()!!
                    val buf: ByteBuffer = img.planes[0].buffer
                    val bytes = ByteArray(buf.remaining()); buf.get(bytes)
                    img.close()
                    val f = File(ctx.cacheDir, "cam_${System.currentTimeMillis()}.jpg")
                    FileOutputStream(f).use { it.write(bytes) }
                    cb(f)
                } catch (_: Exception) { cb(null) }
                thread.quitSafely()
            }, handler)

            cm.openCamera(id, object : CameraDevice.StateCallback() {
                override fun onOpened(cam: CameraDevice) {
                    val req = cam.createCaptureRequest(CameraDevice.TEMPLATE_STILL_CAPTURE)
                    req.addTarget(reader.surface)
                    cam.createCaptureSession(listOf(reader.surface), object : CameraCaptureSession.StateCallback() {
                        override fun onConfigured(s: CameraCaptureSession) { try { s.capture(req.build(), null, handler) } catch (_: Exception) { cb(null) } }
                        override fun onConfigureFailed(s: CameraCaptureSession) { cb(null) }
                    }, handler)
                }
                override fun onDisconnected(cam: CameraDevice) { cb(null) }
                override fun onError(cam: CameraDevice, e: Int) { cb(null) }
            }, handler)
        } catch (_: Exception) { cb(null) }
    }
}
