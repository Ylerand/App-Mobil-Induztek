package com.example.induztek_ingeniera.data.local

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File

/**
 * Guarda la foto o logo de perfil dentro del almacenamiento privado de la app
 * (carpeta "perfil"). Se reduce de tamaño para no ocupar memoria ni espacio de más.
 */
class FotoPerfilStorage(private val context: Context) {

    private val carpeta: File get() = File(context.filesDir, "perfil").apply { mkdirs() }

    /** Copia la imagen elegida en la galería y devuelve la ruta del archivo guardado. */
    fun guardar(usuarioId: Long, uri: Uri): String {
        val bitmap = decodificarReducida(uri, LADO_MAXIMO)
            ?: throw IllegalArgumentException("No se pudo leer la imagen elegida")
        val archivo = File(carpeta, "usuario_${usuarioId}_${System.currentTimeMillis()}.jpg")
        archivo.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, 85, it) }
        bitmap.recycle()
        return archivo.absolutePath
    }

    /**
     * Archivo temporal donde la app de cámara guarda la foto tomada.
     * Se entrega a la cámara como content:// mediante FileProvider (no necesita permisos de almacenamiento).
     */
    fun uriParaCamara(): Uri {
        val archivo = File(File(context.cacheDir, "camara").apply { mkdirs() }, "foto_perfil.jpg")
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", archivo)
    }

    /** Borra la foto anterior (solo si está dentro de la carpeta de la app). */
    fun borrar(ruta: String?) {
        if (ruta == null) return
        val archivo = File(ruta)
        if (archivo.parentFile == carpeta) archivo.delete()
    }

    /** Lee la imagen en una versión pequeña (inSampleSize) para evitar errores de memoria. */
    private fun decodificarReducida(uri: Uri, ladoMaximo: Int): Bitmap? {
        val limites = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, limites) }
        if (limites.outWidth <= 0 || limites.outHeight <= 0) return null
        var escala = 1
        while (limites.outWidth / (escala * 2) >= ladoMaximo && limites.outHeight / (escala * 2) >= ladoMaximo) escala *= 2
        val opciones = BitmapFactory.Options().apply { inSampleSize = escala }
        val bitmap = context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opciones) }
            ?: return null
        return enderezar(bitmap, uri)
    }

    /** Las fotos de la cámara pueden venir giradas: se corrige según la orientación EXIF. */
    private fun enderezar(bitmap: Bitmap, uri: Uri): Bitmap {
        val orientacion = try {
            context.contentResolver.openInputStream(uri)?.use {
                ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
            } ?: ExifInterface.ORIENTATION_NORMAL
        } catch (e: Exception) {
            ExifInterface.ORIENTATION_NORMAL
        }
        val grados = when (orientacion) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> return bitmap
        }
        val matriz = Matrix().apply { postRotate(grados) }
        val girado = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matriz, true)
        if (girado != bitmap) bitmap.recycle()
        return girado
    }

    companion object {
        private const val LADO_MAXIMO = 512                 // Píxeles: suficiente para un avatar
    }
}
