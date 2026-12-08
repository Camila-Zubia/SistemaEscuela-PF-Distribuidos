package zubia.camila.sistemaescuela.model.websocket

import com.google.gson.Gson
import com.google.gson.JsonObject
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import zubia.camila.sistemaescuela.model.retrofit.GatewayNetwork
import java.util.concurrent.TimeUnit

/**
 * Chat en vivo con MensajeriaService por WebSocket: ws://.../ws/chat/{idUsuario}.
 * Mensajes del contrato (docs/contrato-api.md): el cliente manda ENVIAR y LEIDO;
 * el servidor manda MENSAJE, ESTADO, ALERTA y ERROR.
 */
class ChatSocketClient(
    private val alRecibir: (EventoChat) -> Unit
) {
    sealed class EventoChat {
        data class Mensaje(
            val idMensaje: String?, val idConversacion: String?, val emisor: String?,
            val contenido: String, val fechaHora: String?
        ) : EventoChat()
        data class Estado(val idMensaje: String?, val idTemporal: String?, val estadoMensaje: String?) : EventoChat()
        data class Alerta(val matricula: String?, val mensaje: String?) : EventoChat()
        data class Error(val mensaje: String) : EventoChat()
        data class Conexion(val conectado: Boolean) : EventoChat()
    }

    private val gson = Gson()
    @Volatile
    private var socket: WebSocket? = null

    private val cliente by lazy {
        GatewayNetwork.okHttpClient.newBuilder()
            .readTimeout(0, TimeUnit.MILLISECONDS)
            .pingInterval(20, TimeUnit.SECONDS)
            .build()
    }

    fun conectar(idUsuario: String) {
        desconectar()
        val request = Request.Builder().url(GatewayNetwork.WS_CHAT_URL + idUsuario).build()
        // Se ignoran los avisos de una conexión vieja (por ejemplo, la del tutor
        // anterior después de "Salir"), para que no pisen el estado de la actual.
        socket = cliente.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                if (webSocket === socket) alRecibir(EventoChat.Conexion(true))
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                if (webSocket === socket) interpretar(text)?.let(alRecibir)
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                if (webSocket === socket) alRecibir(EventoChat.Conexion(false))
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                if (webSocket === socket) alRecibir(EventoChat.Conexion(false))
            }
        })
    }

    /** Regresa false si no hay conexión abierta. */
    fun enviar(idConversacion: String, contenido: String, idTemporal: String): Boolean {
        val json = JsonObject().apply {
            addProperty("tipo", "ENVIAR")
            addProperty("idConversacion", idConversacion)
            addProperty("contenido", contenido)
            addProperty("idTemporal", idTemporal)
        }
        return socket?.send(json.toString()) ?: false
    }

    fun marcarLeida(idConversacion: String) {
        val json = JsonObject().apply {
            addProperty("tipo", "LEIDO")
            addProperty("idConversacion", idConversacion)
        }
        socket?.send(json.toString())
    }

    fun desconectar() {
        socket?.close(1000, "Fin de sesión")
        socket = null
    }

    private fun interpretar(text: String): EventoChat? {
        val o = runCatching { gson.fromJson(text, JsonObject::class.java) }.getOrNull() ?: return null
        fun s(campo: String) = o.get(campo)?.takeIf { !it.isJsonNull }?.asString
        return when (s("tipo")) {
            "MENSAJE" -> EventoChat.Mensaje(s("idMensaje"), s("idConversacion"), s("emisor"), s("contenido") ?: "", s("fechaHora"))
            "ESTADO" -> EventoChat.Estado(s("idMensaje"), s("idTemporal"), s("estadoMensaje"))
            "ALERTA" -> EventoChat.Alerta(s("matricula"), s("mensaje"))
            "ERROR" -> EventoChat.Error(s("mensaje") ?: s("error") ?: "Error en el chat")
            else -> null
        }
    }
}
