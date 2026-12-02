/*
    Arquivo: DenunciaRepository.kt
    Autor: Lucas Alexandre da Silva
    Data: 01/12/2026
    Descrição: Repositório responsável por gerenciar a comunicação com a API de
               Denúncias, validar evidências localmente antes do envio (limite de
               4 arquivos, 15MB por arquivo e MIME types permitidos) e converter
               URIs do Android em MultipartBody.Part ("arquivos").
*/

package com.bloom.mobile.data.local

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.bloom.mobile.estadoUI.network.denuncia.DenunciaApiService
import com.bloom.mobile.model.denuncia.BloomApiResponse
import com.bloom.mobile.model.denuncia.CatalogosDenunciaResponse
import com.bloom.mobile.model.denuncia.DenunciaItem
import com.bloom.mobile.model.denuncia.EncerrarDenunciaRequest
import com.bloom.mobile.model.denuncia.EnviarMensagemDenunciaRequest
import com.bloom.mobile.model.denuncia.IdentificarDenunciaRequest
import com.bloom.mobile.model.denuncia.MensagemDenunciaItem
import com.bloom.mobile.model.denuncia.RegrasUploadDenuncia
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.ResponseBody
import retrofit2.Response

class DenunciaRepository(
    private val apiService: DenunciaApiService,
    private val context: Context,
    private val gson: Gson = Gson()
) {

    suspend fun listarCatalogos(): Result<CatalogosDenunciaResponse> = withContext(Dispatchers.IO) {
        executarChamada { apiService.listarCatalogosDenuncia() }
    }

    suspend fun listarDenuncias(): Result<List<DenunciaItem>> = withContext(Dispatchers.IO) {
        executarChamada { apiService.listarDenuncias() }
    }

    suspend fun obterDenuncia(id: String): Result<DenunciaItem> = withContext(Dispatchers.IO) {
        executarChamada { apiService.obterDenuncia(id) }
    }

    suspend fun criarDenuncia(
        titulo: String,
        descricao: String,
        tipoId: Int? = null,
        urgencia: String? = null,
        localOcorrencia: String? = null,
        dataOcorrencia: String? = null,
        envolvidos: String? = null,
        anonima: Boolean = true,
        evidenciasUris: List<Uri> = emptyList()
    ): Result<DenunciaItem> = withContext(Dispatchers.IO) {
        try {
            // Validação prévia alinhada ao middleware receberEvidencias (máx. 4 arquivos)
            if (evidenciasUris.size > RegrasUploadDenuncia.MAX_ARQUIVOS) {
                return@withContext Result.failure(
                    IllegalArgumentException("Você pode anexar no máximo ${RegrasUploadDenuncia.MAX_ARQUIVOS} evidências.")
                )
            }

            val partesArquivos = mutableListOf<MultipartBody.Part>()
            for ((index, uri) in evidenciasUris.withIndex()) {
                val parte = converterUriParaMultipart(uri, index)
                    .getOrElse { erro -> return@withContext Result.failure(erro) }
                partesArquivos.add(parte)
            }

            val camposTexto = buildMap<String, RequestBody> {
                put("titulo", titulo.trim().toTextRequestBody())
                put("descricao", descricao.trim().toTextRequestBody())
                put("anonima", anonima.toString().toTextRequestBody())
                tipoId?.let { put("tipo_id", it.toString().toTextRequestBody()) }
                urgencia?.takeIf { it.isNotBlank() }?.let { put("urgencia", it.trim().toTextRequestBody()) }
                localOcorrencia?.takeIf { it.isNotBlank() }?.let { put("local_ocorrencia", it.trim().toTextRequestBody()) }
                dataOcorrencia?.takeIf { it.isNotBlank() }?.let { put("data_ocorrencia", it.trim().toTextRequestBody()) }
                envolvidos?.takeIf { it.isNotBlank() }?.let { put("envolvidos", it.trim().toTextRequestBody()) }
            }

            executarChamada {
                apiService.criarDenuncia(
                    campos = camposTexto,
                    arquivos = partesArquivos
                )
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun baixarEvidencia(
        idDenuncia: String,
        idEvidencia: String
    ): Result<ResponseBody> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.obterEvidenciaDenunciaEstudante(idDenuncia, idEvidencia)
            val body = response.body()
            if (response.isSuccessful && body != null) {
                Result.success(body)
            } else {
                Result.failure(Exception(extrairMensagemErro(response)))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun identificarDenuncia(
        id: String,
        observacao: String? = null
    ): Result<DenunciaItem> = withContext(Dispatchers.IO) {
        executarChamada {
            apiService.identificarDenuncia(
                id = id,
                body = IdentificarDenunciaRequest(
                    confirmarIdentificacao = true,
                    observacao = observacao
                )
            )
        }
    }

    suspend fun encerrarDenuncia(
        id: String,
        motivo: String? = null
    ): Result<DenunciaItem> = withContext(Dispatchers.IO) {
        executarChamada {
            apiService.encerrarDenuncia(
                id = id,
                body = EncerrarDenunciaRequest(motivo = motivo)
            )
        }
    }

    suspend fun listarMensagens(idDenuncia: String): Result<List<MensagemDenunciaItem>> =
        withContext(Dispatchers.IO) {
            executarChamada { apiService.listarMensagensDenuncia(idDenuncia) }
        }

    suspend fun enviarMensagem(
        idDenuncia: String,
        conteudo: String
    ): Result<MensagemDenunciaItem> = withContext(Dispatchers.IO) {
        if (conteudo.isBlank()) {
            return@withContext Result.failure(
                IllegalArgumentException("A mensagem não pode estar vazia.")
            )
        }
        executarChamada {
            apiService.enviarMensagemDenuncia(
                id = idDenuncia,
                body = EnviarMensagemDenunciaRequest(conteudo = conteudo.trim())
            )
        }
    }

    // ---| Helpers Internos de Multipart e Tratamento de Erros |---

    private fun converterUriParaMultipart(uri: Uri, indice: Int): Result<MultipartBody.Part> {
        val contentResolver = context.contentResolver
        val mimeType = contentResolver.getType(uri)?.lowercase()?.trim().orEmpty()

        if (mimeType !in RegrasUploadDenuncia.TIPOS_MIME_PERMITIDOS) {
            return Result.failure(
                IllegalArgumentException("Formato de evidência não permitido ($mimeType).")
            )
        }

        val (nomeArquivo, tamanhoBytes) = obterMetadadosArquivo(uri, indice)
        if (tamanhoBytes > RegrasUploadDenuncia.MAX_TAMANHO_BYTES) {
            return Result.failure(
                IllegalArgumentException("O arquivo \"$nomeArquivo\" ultrapassa o limite de ${RegrasUploadDenuncia.MAX_TAMANHO_MB} MB.")
            )
        }

        val bytes = contentResolver.openInputStream(uri)?.use { it.readBytes() }
            ?: return Result.failure(IllegalStateException("Não foi possível ler o arquivo selecionado."))

        if (bytes.size.toLong() > RegrasUploadDenuncia.MAX_TAMANHO_BYTES) {
            return Result.failure(
                IllegalArgumentException("O arquivo \"$nomeArquivo\" ultrapassa o limite de ${RegrasUploadDenuncia.MAX_TAMANHO_MB} MB.")
            )
        }

        val requestBody = bytes.toRequestBody(mimeType.toMediaTypeOrNull())
        // O campo precisa se chamar exatamente "arquivos" conforme upload.array('arquivos', 4)
        val part = MultipartBody.Part.createFormData(
            name = "arquivos",
            filename = nomeArquivo,
            body = requestBody
        )
        return Result.success(part)
    }

    private fun obterMetadadosArquivo(uri: Uri, indice: Int): Pair<String, Long> {
        var nome = "evidencia_${indice + 1}"
        var tamanho = 0L

        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val indexNome = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            val indexTamanho = cursor.getColumnIndex(OpenableColumns.SIZE)
            if (cursor.moveToFirst()) {
                if (indexNome >= 0) {
                    cursor.getString(indexNome)?.takeIf { it.isNotBlank() }?.let { nome = it }
                }
                if (indexTamanho >= 0 && !cursor.isNull(indexTamanho)) {
                    tamanho = cursor.getLong(indexTamanho)
                }
            }
        }
        return nome to tamanho
    }

    private suspend fun <T> executarChamada(
        chamada: suspend () -> Response<BloomApiResponse<T>>
    ): Result<T> {
        return try {
            val response = chamada()
            val envelope = response.body()
            if (response.isSuccessful && envelope != null && envelope.dados != null) {
                Result.success(envelope.dados)
            } else {
                val msg = envelope?.mensagem ?: extrairMensagemErro(response)
                Result.failure(Exception(msg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun extrairMensagemErro(response: Response<*>): String {
        return try {
            val rawError = response.errorBody()?.string()
            if (!rawError.isNullOrBlank()) {
                val parsed = gson.fromJson(rawError, BloomApiResponse::class.java)
                parsed?.mensagem ?: "Erro HTTP ${response.code()}"
            } else {
                "Erro HTTP ${response.code()}"
            }
        } catch (_: Exception) {
            "Erro inesperado ao comunicar com o servidor (${response.code()})"
        }
    }

    private fun String.toTextRequestBody(): RequestBody =
        this.toRequestBody("text/plain".toMediaTypeOrNull())
}