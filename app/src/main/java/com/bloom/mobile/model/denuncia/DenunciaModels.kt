
/*
    Arquivo: DenunciaModels.kt
    Autor: Lucas Alexandre da Silva
    Data: 01/12/2026
    Descrição: Modelos de dados e DTOs do módulo de Denúncias e Evidências,
               mapeados para as rotas Express do Bloom (catálogos, criação com
               até 4 evidências, listagem, detalhes, identificação, encerramento
               e mensagens de acompanhamento).
*/
package com.bloom.mobile.model.denuncia


import com.google.gson.annotations.SerializedName

// ---| Envelope Padrão de Resposta da API Bloom |---
data class BloomApiResponse<T>(
    @SerializedName("status") val status: Boolean = false,
    @SerializedName("status_code") val statusCode: Int = 200,
    @SerializedName("codigo") val codigo: String? = null,
    @SerializedName("mensagem") val mensagem: String? = null,
    @SerializedName("dados") val dados: T? = null
)

// ---| Catálogos Auxiliares (GET /catalogos) |---
data class CatalogosDenunciaResponse(
    @SerializedName("tipos") val tipos: List<ItemCatalogoDenuncia> = emptyList(),
    @SerializedName("categorias") val categorias: List<ItemCatalogoDenuncia> = emptyList(),
    @SerializedName("urgencias") val urgencias: List<ItemCatalogoDenuncia> = emptyList(),
    @SerializedName("locais") val locais: List<ItemCatalogoDenuncia> = emptyList(),
    @SerializedName("status") val status: List<ItemCatalogoDenuncia> = emptyList()
)

data class ItemCatalogoDenuncia(
    @SerializedName("id") val id: Int,
    @SerializedName("nome") val nome: String,
    @SerializedName("descricao") val descricao: String? = null,
    @SerializedName("icone") val icone: String? = null
)

// ---| Denúncias e Evidências (POST /, GET /, GET /:id) |---
data class DenunciaItem(
    @SerializedName("id") val id: String,
    @SerializedName("protocolo") val protocolo: String? = null,
    @SerializedName("titulo") val titulo: String = "",
    @SerializedName("descricao") val descricao: String = "",
    @SerializedName("tipo_id") val tipoId: Int? = null,
    @SerializedName("tipo_nome") val tipoNome: String? = null,
    @SerializedName("urgencia") val urgencia: String? = null,
    @SerializedName("local_ocorrencia") val localOcorrencia: String? = null,
    @SerializedName("data_ocorrencia") val dataOcorrencia: String? = null,
    @SerializedName("envolvidos") val envolvidos: String? = null,
    @SerializedName("anonima") val anonima: Boolean = true,
    @SerializedName("identificada_em") val identificadaEm: String? = null,
    @SerializedName("status") val status: String = "aberta",
    @SerializedName("criado_em") val criadoEm: String = "",
    @SerializedName("atualizado_em") val atualizadoEm: String? = null,
    @SerializedName("evidencias") val evidencias: List<EvidenciaDenunciaItem> = emptyList(),
    @SerializedName("total_mensagens") val totalMensagens: Int = 0
)

data class EvidenciaDenunciaItem(
    @SerializedName("id") val id: String,
    @SerializedName("nome_original") val nomeOriginal: String,
    @SerializedName("mimetype") val mimeType: String,
    @SerializedName("tamanho_bytes") val tamanhoBytes: Long = 0L,
    @SerializedName("url") val url: String? = null,
    @SerializedName("criado_em") val criadoEm: String? = null
)

// ---| Mensagens de Acompanhamento (GET /:id/mensagens, POST /:id/mensagens) |---
data class MensagemDenunciaItem(
    @SerializedName("id") val id: String,
    @SerializedName("denuncia_id") val denunciaId: String,
    @SerializedName("remetente_tipo") val remetenteTipo: String, // "estudante" ou "instituicao"
    @SerializedName("remetente_nome") val remetenteNome: String? = null,
    @SerializedName("conteudo") val conteudo: String,
    @SerializedName("lida") val lida: Boolean = false,
    @SerializedName("criado_em") val criadoEm: String = ""
)

data class EnviarMensagemDenunciaRequest(
    @SerializedName("conteudo") val conteudo: String
)

// ---| Ações de Status (PATCH /:id/identificar, PATCH /:id/encerrar) |---
data class IdentificarDenunciaRequest(
    @SerializedName("confirmar_identificacao") val confirmarIdentificacao: Boolean = true,
    @SerializedName("observacao") val observacao: String? = null
)

data class EncerrarDenunciaRequest(
    @SerializedName("motivo") val motivo: String? = null
)

// ---| Constantes de Validação Espelhadas do Multer (Back-end) |---
object RegrasUploadDenuncia {
    const val MAX_ARQUIVOS = 4
    const val MAX_TAMANHO_MB = 15L
    const val MAX_TAMANHO_BYTES = MAX_TAMANHO_MB * 1024L * 1024L

    val TIPOS_MIME_PERMITIDOS = setOf(
        "image/jpeg",
        "image/png",
        "image/webp",
        "image/gif",
        "application/pdf",
        "video/mp4",
        "audio/mpeg",
        "audio/mp4",
        "audio/wav"
    )
}