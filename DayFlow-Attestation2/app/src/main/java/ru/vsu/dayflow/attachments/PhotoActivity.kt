package ru.vsu.dayflow.attachments

import android.content.ActivityNotFoundException
import android.graphics.Bitmap
import android.graphics.Matrix
import android.graphics.BitmapFactory
import android.os.Bundle
import android.system.ErrnoException
import android.system.Os
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider
import androidx.exifinterface.media.ExifInterface
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ru.vsu.dayflow.planner.PlannerScreen
import java.io.File
import java.io.IOException
import kotlin.math.max

class PhotoActivity : PlannerScreen() {
    private val directory by lazy { File(filesDir, "pictures") }
    private val lastPhoto by lazy { File(directory, "task-${taskId}.jpg") }
    private var pendingName: String? = null
    private lateinit var photo: ImageView

    private val capture = registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        val name = pendingName ?: return@registerForActivityResult
        val pending = File(directory, name)
        pendingName = null
        if (success && pending.length() > 0L) {
            try {
                Os.rename(pending.path, lastPhoto.path)
                showPhoto()
            } catch (_: ErrnoException) {
                message("Не удалось сохранить снимок")
            }
        } else if (success) {
            message("Камера вернула пустой файл")
        }
        pending.delete()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (taskId <= 0) { finish(); return }
        pendingName = savedInstanceState?.getString("pendingPhoto")
        screen("Фотография задачи")
        button("Сделать снимок", primary = true) { takePhoto() }
        photo = ImageView(this).apply {
            contentDescription = "Последний сохранённый снимок"
            scaleType = ImageView.ScaleType.FIT_CENTER
            body.addView(this, LinearLayout.LayoutParams(-1, dp(360)))
        }
        showPhoto()
    }

    private fun takePhoto() {
        if (pendingName != null) return
        try {
            directory.mkdirs()
            val target = File.createTempFile("capture-", ".jpg", directory)
            pendingName = target.name
            val uri = FileProvider.getUriForFile(this, "$packageName.photos", target)
            capture.launch(uri)
        } catch (_: ActivityNotFoundException) {
            discardPending("На устройстве нет приложения камеры")
        } catch (_: SecurityException) {
            discardPending("Устройство запретило запуск камеры")
        } catch (_: IOException) {
            discardPending("Не удалось создать файл для снимка")
        }
    }

    private fun discardPending(reason: String) {
        pendingName?.let { File(directory, it).delete() }
        pendingName = null
        message(reason)
    }

    private var previewJob: Job? = null

    private fun showPhoto() {
        previewJob?.cancel()
        previewJob = lifecycleScope.launch {
            val bitmap = withContext(Dispatchers.IO) {
                if (!lastPhoto.isFile) return@withContext null
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeFile(lastPhoto.path, bounds)
                var sample = 1
                while (max(bounds.outWidth, bounds.outHeight) / sample > 1600) sample *= 2
                val options = BitmapFactory.Options().apply { inSampleSize = sample }
                val image = BitmapFactory.decodeFile(lastPhoto.path, options) ?: return@withContext null
                val orientation = try {
                    ExifInterface(lastPhoto.absolutePath)
                } catch (_: IOException) {
                    return@withContext image
                }
                val matrix = Matrix()
                if (orientation.isFlipped) matrix.postScale(-1f, 1f)
                matrix.postRotate(orientation.rotationDegrees.toFloat())
                if (matrix.isIdentity) image
                else Bitmap.createBitmap(image, 0, 0, image.width, image.height, matrix, true)
            }
            photo.setImageBitmap(bitmap)
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString("pendingPhoto", pendingName)
        super.onSaveInstanceState(outState)
    }
}
