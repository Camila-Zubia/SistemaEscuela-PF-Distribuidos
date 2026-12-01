package zubia.camila.sistemaescuela.model.repository

import zubia.camila.sistemaescuela.model.AlertaBuzonDTO
import zubia.camila.sistemaescuela.model.ConversacionDTO
import zubia.camila.sistemaescuela.model.CrearConversacionRequestDTO
import zubia.camila.sistemaescuela.model.HijoDTO
import zubia.camila.sistemaescuela.model.MarcarLeidaRequestDTO
import zubia.camila.sistemaescuela.model.MensajeDTO
import zubia.camila.sistemaescuela.model.ResolverAvalRequestDTO
import zubia.camila.sistemaescuela.model.SolicitudAvalDTO
import zubia.camila.sistemaescuela.model.TotalNoLeidasDTO
import zubia.camila.sistemaescuela.model.retrofit.ApiResult
import zubia.camila.sistemaescuela.model.retrofit.GatewayApiService
import zubia.camila.sistemaescuela.model.retrofit.GatewayNetwork

class TutorRepository(
    private val api: GatewayApiService = GatewayNetwork.api
) {
    suspend fun getHijos(idTutor: String): ApiResult<List<HijoDTO>> =
        GatewayNetwork.safeCall { api.obtenerHijos(idTutor) }

    suspend fun getAvalesPendientes(idTutor: String): ApiResult<List<SolicitudAvalDTO>> =
        GatewayNetwork.safeCall { api.obtenerAvalesPendientes(idTutor) }

    suspend fun getSolicitudAval(idEntrega: String): ApiResult<SolicitudAvalDTO> =
        GatewayNetwork.safeCall { api.obtenerSolicitudAval(idEntrega) }

    suspend fun resolverAval(request: ResolverAvalRequestDTO): ApiResult<Unit> =
        GatewayNetwork.safeCall { api.resolverAval(request) }

    suspend fun getConversaciones(idUsuario: String): ApiResult<List<ConversacionDTO>> =
        GatewayNetwork.safeCall { api.obtenerConversaciones(idUsuario) }

    suspend fun crearConversacion(request: CrearConversacionRequestDTO): ApiResult<ConversacionDTO> =
        GatewayNetwork.safeCall { api.crearConversacion(request) }

    suspend fun getMensajes(
        idConversacion: String,
        desde: String? = null
    ): ApiResult<List<MensajeDTO>> =
        GatewayNetwork.safeCall { api.obtenerMensajes(idConversacion, desde) }

    suspend fun getBuzon(
        idTutor: String,
        matricula: String? = null,
        soloNoLeidas: Boolean? = null
    ): ApiResult<List<AlertaBuzonDTO>> =
        GatewayNetwork.safeCall { api.obtenerBuzon(idTutor, matricula, soloNoLeidas) }

    suspend fun marcarAlertaLeida(
        idAlerta: String,
        leida: Boolean = true
    ): ApiResult<Unit> =
        GatewayNetwork.safeCall { api.marcarAlertaLeida(idAlerta, MarcarLeidaRequestDTO(leida)) }

    suspend fun getTotalNoLeidas(idTutor: String): ApiResult<TotalNoLeidasDTO> =
        GatewayNetwork.safeCall { api.obtenerTotalNoLeidas(idTutor) }
}