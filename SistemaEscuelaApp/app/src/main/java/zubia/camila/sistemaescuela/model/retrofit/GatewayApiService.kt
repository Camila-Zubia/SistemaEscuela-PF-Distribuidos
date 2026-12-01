package zubia.camila.sistemaescuela.model.retrofit

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query
import zubia.camila.sistemaescuela.model.AlertaBuzonDTO
import zubia.camila.sistemaescuela.model.ConversacionDTO
import zubia.camila.sistemaescuela.model.CrearConversacionRequestDTO
import zubia.camila.sistemaescuela.model.HijoDTO
import zubia.camila.sistemaescuela.model.MarcarLeidaRequestDTO
import zubia.camila.sistemaescuela.model.MensajeDTO
import zubia.camila.sistemaescuela.model.ResolverAvalRequestDTO
import zubia.camila.sistemaescuela.model.SolicitudAvalDTO
import zubia.camila.sistemaescuela.model.TotalNoLeidasDTO

interface GatewayApiService {

    @GET("tutores/{idTutor}/hijos")
    suspend fun obtenerHijos(
        @Path("idTutor") idTutor: String
    ): Response<List<HijoDTO>>

    @GET("aval/pendientes/{idTutor}")
    suspend fun obtenerAvalesPendientes(
        @Path("idTutor") idTutor: String
    ): Response<List<SolicitudAvalDTO>>

    @GET("aval/solicitudes/{idEntrega}")
    suspend fun obtenerSolicitudAval(
        @Path("idEntrega") idEntrega: String
    ): Response<SolicitudAvalDTO>

    @POST("aval/resolver")
    suspend fun resolverAval(
        @Body request: ResolverAvalRequestDTO
    ): Response<Unit>

    @GET("mensajeria/conversaciones/{idUsuario}")
    suspend fun obtenerConversaciones(
        @Path("idUsuario") idUsuario: String
    ): Response<List<ConversacionDTO>>

    @POST("mensajeria/conversaciones")
    suspend fun crearConversacion(
        @Body request: CrearConversacionRequestDTO
    ): Response<ConversacionDTO>

    @GET("mensajeria/conversaciones/{idConversacion}/mensajes")
    suspend fun obtenerMensajes(
        @Path("idConversacion") idConversacion: String,
        @Query("desde") desde: String? = null
    ): Response<List<MensajeDTO>>

    @GET("notificar/buzon/{idTutor}")
    suspend fun obtenerBuzon(
        @Path("idTutor") idTutor: String,
        @Query("matricula") matricula: String? = null,
        @Query("soloNoLeidas") soloNoLeidas: Boolean? = null
    ): Response<List<AlertaBuzonDTO>>

    @PATCH("notificar/buzon/{idAlerta}")
    suspend fun marcarAlertaLeida(
        @Path("idAlerta") idAlerta: String,
        @Body request: MarcarLeidaRequestDTO = MarcarLeidaRequestDTO(true)
    ): Response<Unit>

    @GET("notificar/buzon/{idTutor}/no-leidas/total")
    suspend fun obtenerTotalNoLeidas(
        @Path("idTutor") idTutor: String
    ): Response<TotalNoLeidasDTO>
}