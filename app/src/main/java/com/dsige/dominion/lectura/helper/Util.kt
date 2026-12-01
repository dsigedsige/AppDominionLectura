package com.dsige.dominion.lectura.helper

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.*
import android.net.ConnectivityManager
import android.net.Uri
import android.text.TextPaint
import android.text.TextUtils
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updateLayoutParams
import androidx.exifinterface.media.ExifInterface
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequest
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.dsige.dominion.lectura.BuildConfig
import com.dsige.dominion.lectura.R
import com.dsige.dominion.lectura.data.local.entity.Photo
import com.dsige.dominion.lectura.framework.workManager.BatteryWork
import com.dsige.dominion.lectura.framework.workManager.GpsWork
import com.dsige.dominion.lectura.framework.workManager.LecturaWork
import com.dsige.dominion.lectura.framework.workManager.PhotosWork
import com.dsige.dominion.lectura.framework.workManager.PhotosWorkV2
import com.dsige.dominion.lectura.helper.Constants.LECTURA
import com.dsige.dominion.lectura.helper.Constants.TAPAS
import com.dsige.dominion.lectura.helper.Constants.RELECTURA
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import io.reactivex.rxjava3.core.Completable
import io.reactivex.rxjava3.core.Observable
import java.io.*
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit
import kotlin.math.*

object Util {

    /**
     * Aplica los window insets como márgenes a una vista (FAB, botones fijos, etc.)
     * para compatibilidad con edge-to-edge.
     */
    fun applyWindowInsetsAsMargins(view: View) {
        ViewCompat.setOnApplyWindowInsetsListener(view) { v, windowInsets ->
            val insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.updateLayoutParams<ViewGroup.MarginLayoutParams> {
                leftMargin = insets.left
                bottomMargin = insets.bottom
                rightMargin = insets.right
            }
            WindowInsetsCompat.CONSUMED
        }
    }

    const val KEY_UPDATE_ENABLE = "isUpdate"
    const val KEY_UPDATE_VERSION = "version"
    const val KEY_UPDATE_URL = "url"
    const val KEY_UPDATE_NAME = "name"
    val locale = Locale("es", "ES")

    fun getFecha(): String {
        val date = Date()
        @SuppressLint("SimpleDateFormat") val format = SimpleDateFormat("dd/MM/yyyy")
        return format.format(date)
    }

    fun getFechaActual(): String {
        val date = Date()
        @SuppressLint("SimpleDateFormat") val format = SimpleDateFormat("dd/MM/yyyy HH:mm:ss")
        return format.format(date)
    }

    private fun getHoraActual(): String {
        val date = Date()
        @SuppressLint("SimpleDateFormat") val format = SimpleDateFormat("HH:mm:ss aaa")
        return format.format(date)
    }

    fun getDateFirmReconexiones(id: Int, tipo: Int, f: String): String {
        val date = Date()
        @SuppressLint("SimpleDateFormat") val format = SimpleDateFormat("ddMMyyyy_HHmmssSSS")
        val fechaActual = format.format(date)
        return String.format("Firm(%s)_%s_%s_%s.jpg", f, id, tipo, fechaActual)
    }

//    fun getFolder(): File {
//        val folder = File(Environment.getExternalStorageDirectory(), "Dominion")
//        if (!folder.exists()) {
//            val success = folder.mkdirs()
//            if (!success) {
//                folder.mkdir()
//            }
//        }
//        return folder
//    }

    fun getFolder(context: Context): File {
        val folder = File(context.getExternalFilesDir(null)!!.absolutePath)
        if (!folder.exists()) {
            val success = folder.mkdirs()
            if (!success) {
                folder.mkdir()
            }
        }
        return folder
    }

    fun calcularHashYTamano(filePath: String): Pair<String, Long> {
        val file = File(filePath)
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { stream ->
            val buffer = ByteArray(8192)
            var read: Int
            while (stream.read(buffer).also { read = it } != -1) {
                digest.update(buffer, 0, read)
            }
        }
        val hash = digest.digest().joinToString("") { "%02x".format(it) }
        return Pair(hash, file.length())
    }

    fun generateImageAsync(context: Context, pathFile: String): Completable {
        return Completable.fromAction {
            compressImage(context, pathFile, emptyList())
        }
    }

    fun getDateTimeFormatString(date: Date): String {
        @SuppressLint("SimpleDateFormat") val df = SimpleDateFormat("dd/MM/yyyy - hh:mm:ss a")
        return df.format(date)
    }

    fun getVersion(): String {
        return BuildConfig.VERSION_NAME
    }

    fun snackBarMensaje(view: View, mensaje: String) {
        val mSnackbar = Snackbar.make(view, mensaje, Snackbar.LENGTH_SHORT)
        mSnackbar.setAction("Ok") { mSnackbar.dismiss() }
        mSnackbar.show()
    }

    fun toastMensaje(context: Context, mensaje: String) {
        Toast.makeText(context, mensaje, Toast.LENGTH_LONG).show()
    }

    fun dialogMensaje(context: Context, title: String, mensaje: String) {
        MaterialAlertDialogBuilder(context)
            .setTitle(title)
            .setMessage(mensaje)
            .setPositiveButton("Entendido") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    fun hideKeyboard(activity: Activity) {
        val view = activity.currentFocus
        if (view != null) {
            val imm = activity.getSystemService(Activity.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.hideSoftInputFromWindow(view.windowToken, 0)
        }
    }

    fun showKeyboard(edit: EditText, context: Context) {
        edit.requestFocus()
        val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.showSoftInput(edit, 0)
    }

    fun deletePhoto(photo: String, context: Context) {
        val f = File(getFolder(context), photo)
        if (f.exists()) {
            val uriSavedImage = FileProvider.getUriForFile(
                context, BuildConfig.APPLICATION_ID + ".fileprovider", f
            )
            context.contentResolver.delete(uriSavedImage, null, null)
            f.delete()
        }
    }

    fun setMultiTextColor(textView: List<TextView>, context: Context, color: Int) {
        textView.map {
            it.apply {
                setTextColor(ContextCompat.getColor(context, color))
            }
        }
    }

    fun getFolderAdjunto(
        titleImg: String, context: Context, data: Intent
    ): Observable<String> {
        return Observable.create {
            val uri: Uri? = data.data
            if (uri != null) {
                uri.let { returnUri ->
                    context.contentResolver.query(returnUri, null, null, null, null)
                }?.use { cursor ->
                    cursor.moveToFirst()
                }

                val file = getFechaForGrandesCliente(titleImg)
                val f = File(getFolder(context), "$file.jpg")
                val input =
                    context.contentResolver.openInputStream(uri) as FileInputStream
                val out = FileOutputStream(f)
                val inChannel = input.channel
                val outChannel = out.channel
                inChannel.transferTo(0, inChannel.size(), outChannel)
                input.close()
                out.close()

                compressImage(context, f.absolutePath, emptyList())

                it.onNext("$file.jpg")
                it.onComplete()
                return@create
            }
        }
    }

    fun generatePhoto(
        nameImg: String, context: Context, fechaAsignacion: String, direccion: String,
        latitud: String, longitud: String, receive: Int, tipo: Int, fachada: Int, suministro: String
    ): Observable<Photo> {
        return Observable.create {
            val f = File(getFolder(context), "$nameImg.jpg")
            val coordenadas = "Latitud : $latitud  Longitud: $longitud"

            when (tipo) {
                LECTURA, TAPAS -> compressImage(
                    context,
                    f.absolutePath,
                    listOf("", suministro, direccion, coordenadas)
                )

                RELECTURA -> compressImage(
                    context,
                    f.absolutePath,
                    listOf(getAssignmentDate(fechaAsignacion), suministro, direccion, coordenadas)
                )

                else -> compressImage(
                    context,
                    f.absolutePath,
                    listOf(getAssignmentDate(fechaAsignacion), direccion, coordenadas)
                )
            }

            val (hash, tamano) = calcularHashYTamano(f.absolutePath)

            val photo = Photo()
            photo.iD_Suministro = receive
            photo.rutaFoto = "$nameImg.jpg"
            photo.fecha_Sincronizacion_Android = getFechaActual()
            photo.tipo = tipo
            photo.estado = 1
            photo.latitud = latitud
            photo.longitud = longitud
            photo.fecha = getFecha()
            photo.tipoEntrada = fachada
            photo.hash = hash
            photo.tamanoBytes = tamano
            it.onNext(photo)
            it.onComplete()
        }
    }

    // execute services
    fun executeLecturaWork(context: Context) {
//        val downloadConstraints = Constraints.Builder()
//            .setRequiresCharging(true)
//            .setRequiredNetworkType(NetworkType.CONNECTED)
//            .build()
        // Define the input data for work manager
//        val data = Data.Builder()
//        data.putInt("tipo", tipo)

        // Create an one time work request
        val downloadImageWork = OneTimeWorkRequest
            .Builder(LecturaWork::class.java)
//          .setInputData(data.build())
//            .setConstraints(downloadConstraints)
            .build()
        WorkManager.getInstance(context).enqueue((downloadImageWork))
        executePhotosWorkV2(context)
    }

    fun executeGpsWork(context: Context) {
//        val downloadConstraints = Constraints.Builder()
//            .setRequiresCharging(true)
//            .setRequiredNetworkType(NetworkType.CONNECTED)
//            .build()
        val locationWorker =
            PeriodicWorkRequestBuilder<GpsWork>(15, TimeUnit.MINUTES)
//                .setConstraints(downloadConstraints)
                .build()
        WorkManager
            .getInstance(context)
            .enqueueUniquePeriodicWork(
                "Gps-Work",
                ExistingPeriodicWorkPolicy.UPDATE,
                locationWorker
            )
        toastMensaje(context, "Servicio Gps Activado")
    }

    fun closeGpsWork(context: Context) {
        WorkManager.getInstance(context).cancelAllWorkByTag("Gps-Work")
    }

    fun executePhotosWork(context: Context) {
        val locationWorker =
            PeriodicWorkRequestBuilder<PhotosWork>(2, TimeUnit.HOURS)
                .build()
        WorkManager
            .getInstance(context)
            .enqueueUniquePeriodicWork(
                "Photos-Work",
                ExistingPeriodicWorkPolicy.UPDATE,
                locationWorker
            )
    }

    fun closePhotosWork(context: Context) {
        WorkManager.getInstance(context).cancelAllWorkByTag("Photos-Work")
    }

    fun executePhotosWorkV2(context: Context) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val request = OneTimeWorkRequestBuilder<PhotosWorkV2>()
            .setConstraints(constraints)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
            .build()

        WorkManager.getInstance(context)
            .enqueueUniqueWork(
                PhotosWorkV2.WORK_NAME,
                ExistingWorkPolicy.KEEP,
                request
            )
    }

    fun closePhotosWorkV2(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(PhotosWorkV2.WORK_NAME)
    }

    fun executeBatteryWork(context: Context) {
        val locationWorker =
            PeriodicWorkRequestBuilder<BatteryWork>(15, TimeUnit.MINUTES)
                .build()
        WorkManager
            .getInstance(context)
            .enqueueUniquePeriodicWork(
                "Battery-Work",
                ExistingPeriodicWorkPolicy.UPDATE,
                locationWorker
            )
    }

    fun closeBatteryWork(context: Context) {
        WorkManager.getInstance(context).cancelAllWorkByTag("Battery-Work")
    }

    fun getFechaForGrandesCliente(code: String): String {
        val date = Date()
        @SuppressLint("SimpleDateFormat") val format = SimpleDateFormat("ddMMyyyy_HHmmssSSSS")
        return String.format("%s_%s", code, format.format(date))
    }


    fun getFechaSuministro(id: Int, tipo: Int, fecha: String): String {
        val date = Date()
        @SuppressLint("SimpleDateFormat") val format = when (tipo) {
            1, 10 -> SimpleDateFormat("_HHmmssSSSS")
            else -> SimpleDateFormat("ddMMyyyy_HHmmssSSSS")
        }
        val fechaActual = format.format(date)
        return when (tipo) {
            1, 10 -> String.format("%s_%s_%s%s", id, tipo, fecha.replace("/", ""), fechaActual)
            else -> String.format("%s_%s_%s", id, tipo, fechaActual)
        }
    }

    private fun getAssignmentDate(dateString: String): String {
        val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())
        return "$dateString ${timeFormat.format(Date())}"
    }

    fun getFechaSuministroNew(nombrePhoto: String, lecturaId: String, countPhoto: Int): String {
        val date = Date()
        @SuppressLint("SimpleDateFormat") val format = SimpleDateFormat("HHmm")
        return String.format("%s_%s_%s_%s", nombrePhoto, format.format(date), lecturaId, countPhoto)
    }

    fun createImageFile(name: String, context: Context): File {
        return File(getFolder(context), "$name.jpg").apply {
            absolutePath
        }
    }

    fun getMobileDataState(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val cmClass = Class.forName(cm.javaClass.name)
        val method = cmClass.getDeclaredMethod("getMobileDataEnabled")
        method.isAccessible = true // Make the method callable
        // get the setting for "mobile data"
        return method.invoke(cm) as Boolean
    }

    private fun compressImage(
        context: Context,
        filePath: String,
        data: List<String>,
    ) {
        var scaledBitmap: Bitmap?

        val options = BitmapFactory.Options()

//      by setting this field as true, the actual bitmap pixels are not loaded in the memory. Just the bounds are loaded. If
//      you try the use the bitmap here, you will get null.
        options.inJustDecodeBounds = true
        var bmp = BitmapFactory.decodeFile(filePath, options)
        var actualHeight = options.outHeight
        var actualWidth = options.outWidth

//      max Height and width values of the compressed image is taken as 816x612
        val maxHeight = 720.0f //qhd 540.0f  hd -> 720.0f   sd ->816.0f
        val maxWidth = 1280.0f //qhd 960.0f   hd -> 1280.0f  sd -> 612.0f
        var imgRatio = (actualWidth / actualHeight).toFloat()
        val maxRatio = maxWidth / maxHeight

//      width and height values are set maintaining the aspect ratio of the image
        if (actualHeight > maxHeight || actualWidth > maxWidth) {
            when {
                imgRatio < maxRatio -> {
                    imgRatio = maxHeight / actualHeight
                    actualWidth = (imgRatio * actualWidth).toInt()
                    actualHeight = maxHeight.toInt()
                }

                imgRatio > maxRatio -> {
                    imgRatio = maxWidth / actualWidth
                    actualHeight = (imgRatio * actualHeight).toInt()
                    actualWidth = maxWidth.toInt()
                }

                else -> {
                    actualHeight = maxHeight.toInt()
                    actualWidth = maxWidth.toInt()
                }
            }
        }

//      setting inSampleSize value allows to load a scaled down version of the original image
        options.inSampleSize = calculateInSampleSize(options, actualWidth, actualHeight)

//      inJustDecodeBounds set to false to load the actual bitmap
        options.inJustDecodeBounds = false

//      this options allow Android to claim the bitmap memory if it runs low on memory
//        options.inPurgeable = true
//        options.inInputShareable = true
        options.inTempStorage = ByteArray(16 * 1024)

        try {
//          load the bitmap from its path
            bmp = BitmapFactory.decodeFile(filePath, options)
        } catch (exception: OutOfMemoryError) {
            exception.printStackTrace()
        }

        scaledBitmap = Bitmap.createBitmap(actualWidth, actualHeight, Bitmap.Config.ARGB_8888)

        val ratioX = actualWidth / options.outWidth.toFloat()
        val ratioY = actualHeight / options.outHeight.toFloat()
        val middleX = actualWidth / 2.0f
        val middleY = actualHeight / 2.0f
        val scaleMatrix = Matrix()
        scaleMatrix.setScale(ratioX, ratioY, middleX, middleY)
        val canvas = Canvas(scaledBitmap)
        canvas.setMatrix(scaleMatrix)

        canvas.drawBitmap(
            bmp,
            middleX - bmp.width / 2,
            middleY - bmp.height / 2,
            Paint(Paint.FILTER_BITMAP_FLAG)
        )

        // check the rotation of the image and display it properly
        val exif: ExifInterface
        try {
            exif = ExifInterface(filePath)
            val orientation = exif.getAttributeInt(
                ExifInterface.TAG_ORIENTATION, 0
            )
//            Log.d("EXIF", "Exif: $orientation")
            val matrix = Matrix()
            when (orientation) {
                6 -> matrix.postRotate(90f)
                3 -> matrix.postRotate(180f)
                8 -> matrix.postRotate(270f)
            }
            scaledBitmap = Bitmap.createBitmap(
                scaledBitmap, 0, 0,
                scaledBitmap.width, scaledBitmap.height, matrix,
                true
            )
        } catch (e: IOException) {
            e.printStackTrace()
        }

        val canvasPaint = Canvas(scaledBitmap!!)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        paint.color = Color.WHITE
        paint.setShadowLayer(1f, 0f, 1f, Color.WHITE)

        val paintText = StringBuilder()
        val currentDate = data.getOrNull(0)?.takeIf { it.isNotEmpty() }
            ?: getDateTimeFormatString(Date())
        paintText.append(currentDate)

        data.drop(1).forEach {
            if (it.isNotEmpty()) {
                paintText.append("\n").append(it)
            }
        }

        val bounds = Rect()
        var noOfLines = 0
        for (line in paintText.split("\n").toTypedArray()) {
            noOfLines++
        }

        paint.getTextBounds(paintText.toString(), 0, paintText.length, bounds)
        val x = 10f
        var y: Float = (scaledBitmap.height - bounds.height() * noOfLines + 2).toFloat()

        // Fondo
        val mPaint = Paint()
        mPaint.color = ContextCompat.getColor(context, R.color.transparentBlack)

        // Tamaño del Fondo
        val top = scaledBitmap.height - bounds.height() * (noOfLines + 1.5)
        canvasPaint.drawRect(
            0f,
            top.toFloat(),
            scaledBitmap.width.toFloat(),
            scaledBitmap.height.toFloat(),
            mPaint
        )

        // Agregando texto
        for (line in paintText.split("\n").toTypedArray()) {
            val txt =
                TextUtils.ellipsize(
                    line,
                    TextPaint(),
                    (scaledBitmap.width * 0.95).toFloat(),
                    TextUtils.TruncateAt.END
                )
            canvasPaint.drawText(txt.toString(), x, y, paint)
            y += paint.descent() - paint.ascent()
        }

        val out: FileOutputStream?
        try {
            out = FileOutputStream(filePath)
            //write the compressed bitmap at the destination specified by filename.
            scaledBitmap.compress(Bitmap.CompressFormat.JPEG, 75, out)
        } catch (e: FileNotFoundException) {
            e.printStackTrace()
        }
    }

    private fun calculateInSampleSize(
        options: BitmapFactory.Options,
        reqWidth: Int,
        reqHeight: Int
    ): Int {
        val height = options.outHeight
        val width = options.outWidth
        var inSampleSize = 1
        if (height > reqHeight || width > reqWidth) {
            val heightRatio = (height.toFloat() / reqHeight.toFloat()).roundToInt()
            val widthRatio = (width.toFloat() / reqWidth.toFloat()).roundToInt()
            inSampleSize = if (heightRatio < widthRatio) heightRatio else widthRatio
        }
        val totalPixels = (width * height).toFloat()
        val totalReqPixelsCap = (reqWidth * reqHeight * 2).toFloat()
        while (totalPixels / (inSampleSize * inSampleSize) > totalReqPixelsCap) {
            inSampleSize++
        }
        return inSampleSize
    }

    fun getFileFromGallery(
        nameImg: String,
        context: Context,
        fechaAsignacion: String,
        direccion: String,
        latitud: String,
        longitud: String,
        receive: Int,
        tipo: Int,
        fachada: Int,
        suministro: String,
        data: Intent
    ): Observable<Photo> {
        return Observable.create {

            if (data.data != null) {
                data.data?.let { returnUri ->
                    context.contentResolver.query(returnUri, null, null, null, null)
                }?.use { cursor ->
                    cursor.moveToFirst()
                }

                val f = File(getFolder(context), "$nameImg.jpg")
                val coordenadas = "Latitud : $latitud  Longitud: $longitud"

                val input =
                    context.contentResolver.openInputStream(data.data!!) as FileInputStream
                val out = FileOutputStream(f)
                val inChannel = input.channel
                val outChannel = out.channel
                inChannel.transferTo(0, inChannel.size(), outChannel)
                input.close()
                out.close()

                when (tipo) {
                    LECTURA, RELECTURA, TAPAS -> compressImage(
                        context,
                        f.absolutePath,
                        listOf("", suministro, direccion, coordenadas)
                    )

                    else -> compressImage(
                        context,
                        f.absolutePath,
                        listOf(fechaAsignacion, direccion, coordenadas)
                    )
                }

                val (hash, tamano) = calcularHashYTamano(f.absolutePath)

                val photo = Photo()
                photo.iD_Suministro = receive
                photo.rutaFoto = "$nameImg.jpg"
                photo.fecha_Sincronizacion_Android = getFechaActual()
                photo.tipo = tipo
                photo.estado = 1
                photo.latitud = latitud
                photo.longitud = longitud
                photo.fecha = getFecha()
                photo.tipoEntrada = fachada
                photo.hash = hash
                photo.tamanoBytes = tamano
                it.onNext(photo)
                it.onComplete()
                return@create
            }
        }
    }
}