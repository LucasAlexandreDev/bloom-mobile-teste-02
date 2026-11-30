/*
    Arquivo: MultipartHelper.kt
    Autor: Lucas Alexandre da Silva
    Data: 29/11/2026
    Descrição: Utilitário para converter Uri selecionada da galeria em MultipartBody.Part
               compatível com o campo 'icone' do multer (uploadCompromisso).
*/

package com.bloom.mobile.estadoUI.network

import android.content.Context
import android.net.Uri
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody

object MultipartHelper {

    fun textoParaRequestBody(valor: String): RequestBody {
        return valor.toRequestBody("text/plain".toMediaTypeOrNull())
    }

    fun uriParaMultipart(
        context: Context,
        uri: Uri,
        nomeCampo: String = "icone"
    ): MultipartBody.Part? {
        return try {
            val contentResolver = context.contentResolver
            val mimeType = contentResolver.getType(uri) ?: "image/png"
            val bytes = contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: return null
            val requestFile = bytes.toRequestBody(mimeType.toMediaTypeOrNull())
            val extensao = when {
                mimeType.contains("jpeg") || mimeType.contains("jpg") -> "jpg"
                mimeType.contains("webp") -> "webp"
                else -> "png"
            }
            MultipartBody.Part.createFormData(
                name = nomeCampo,
                filename = "icone_tarefa_${System.currentTimeMillis()}.$extensao",
                body = requestFile
            )
        } catch (_: Exception) {
            null
        }
    }
}