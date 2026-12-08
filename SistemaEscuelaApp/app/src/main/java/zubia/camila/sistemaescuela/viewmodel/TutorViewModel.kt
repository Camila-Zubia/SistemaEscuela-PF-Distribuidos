package zubia.camila.sistemaescuela.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import zubia.camila.sistemaescuela.model.AlertaBuzonDTO
import zubia.camila.sistemaescuela.model.ConversacionDTO
import zubia.camila.sistemaescuela.model.CrearConversacionRequestDTO
import zubia.camila.sistemaescuela.model.HijoDTO
import zubia.camila.sistemaescuela.model.MensajeDTO
import zubia.camila.sistemaescuela.model.ResolverAvalRequestDTO
import zubia.camila.sistemaescuela.model.repository.TutorRepository
import zubia.camila.sistemaescuela.model.retrofit.ApiResult
import zubia.camila.sistemaescuela.model.websocket.ChatSocketClient
import zubia.camila.sistemaescuela.model.websocket.ChatSocketClient.EventoChat
import java.util.UUID
import zubia.camila.sistemaescuela.view.screens.AvalesUiState
import zubia.camila.sistemaescuela.view.screens.BuzonUiState
import zubia.camila.sistemaescuela.view.screens.LoginUiState
import zubia.camila.sistemaescuela.view.screens.MensajeriaUiState
import zubia.camila.sistemaescuela.view.screens.MenuPrincipalUiState

class TutorViewModel(
    private val repository: TutorRepository = TutorRepository()
) : ViewModel() {

    private val _idTutor = MutableStateFlow("")
    val idTutor: StateFlow<String> = _idTutor.asStateFlow()

    private val _menuState = MutableStateFlow(MenuPrincipalUiState())
    val menuState: StateFlow<MenuPrincipalUiState> = _menuState.asStateFlow()

    private val _avalesState = MutableStateFlow(AvalesUiState())
    val avalesState: StateFlow<AvalesUiState> = _avalesState.asStateFlow()

    private val _mensajeriaState = MutableStateFlow(MensajeriaUiState())
    val mensajeriaState: StateFlow<MensajeriaUiState> = _mensajeriaState.asStateFlow()

    private val _loginState = MutableStateFlow(LoginUiState())
    val loginState: StateFlow<LoginUiState> = _loginState.asStateFlow()

    private val _buzonState = MutableStateFlow(BuzonUiState())
    val buzonState: StateFlow<BuzonUiState> = _buzonState.asStateFlow()

    private val chat = ChatSocketClient { evento -> alRecibirDelChat(evento) }

    /**
     * No hay servicio de autenticación: el ID del tutor se valida pidiendo sus hijos
     * al Gateway (404 TUTOR_NO_ENCONTRADO si no existe).
     */
    fun iniciarSesion(tutorId: String, alEntrar: () -> Unit) {
        viewModelScope.launch {
            _loginState.value = LoginUiState(cargando = true)
            when (val res = repository.getHijos(tutorId)) {
                is ApiResult.Success -> {
                    _idTutor.value = tutorId
                    _menuState.value = MenuPrincipalUiState(
                        hijos = res.data,
                        hijoSeleccionado = res.data.firstOrNull()
                    )
                    _mensajeriaState.value = MensajeriaUiState()
                    _buzonState.value = BuzonUiState()
                    _loginState.value = LoginUiState()
                    chat.conectar(tutorId)
                    cargarTotalNoLeidas()
                    alEntrar()
                }
                is ApiResult.HttpError -> _loginState.value = LoginUiState(
                    error = if (res.code == 404) "No existe el tutor $tutorId"
                    else res.error?.mensaje ?: "Error ${res.code} al iniciar sesión"
                )
                is ApiResult.NetworkError -> _loginState.value = LoginUiState(
                    error = "No se pudo conectar con el servidor: ${res.message}"
                )
            }
        }
    }

    fun cerrarSesion() {
        chat.desconectar()
        _idTutor.value = ""
    }

    fun cargarTotalNoLeidas() {
        viewModelScope.launch {
            val res = repository.getTotalNoLeidas(_idTutor.value)
            if (res is ApiResult.Success) _menuState.update { it.copy(alertasNoLeidas = res.data.noLeidas) }
        }
    }

    fun cargarBuzon(soloNoLeidas: Boolean = _buzonState.value.soloNoLeidas) {
        viewModelScope.launch {
            _buzonState.update {
                it.copy(cargando = true, soloNoLeidas = soloNoLeidas, errorApi = null, errorRed = null)
            }
            when (val res = repository.getBuzon(_idTutor.value, null, if (soloNoLeidas) true else null)) {
                is ApiResult.Success -> _buzonState.update { it.copy(cargando = false, alertas = res.data) }
                is ApiResult.HttpError -> _buzonState.update { it.copy(cargando = false, errorApi = res.error) }
                is ApiResult.NetworkError -> _buzonState.update { it.copy(cargando = false, errorRed = res.message) }
            }
        }
    }

    fun marcarAlertaLeida(alerta: AlertaBuzonDTO) {
        viewModelScope.launch {
            when (val res = repository.marcarAlertaLeida(alerta.idAlerta, true)) {
                is ApiResult.Success -> {
                    _buzonState.update { estado ->
                        estado.copy(
                            alertas = if (estado.soloNoLeidas) estado.alertas.filter { it.idAlerta != alerta.idAlerta }
                            else estado.alertas.map { if (it.idAlerta == alerta.idAlerta) it.copy(leida = true) else it }
                        )
                    }
                    cargarTotalNoLeidas()
                }
                is ApiResult.HttpError -> _buzonState.update { it.copy(errorApi = res.error) }
                is ApiResult.NetworkError -> _buzonState.update { it.copy(errorRed = res.message) }
            }
        }
    }

    override fun onCleared() {
        chat.desconectar()
        super.onCleared()
    }

    fun cargarHijos() {
        viewModelScope.launch {
            _menuState.update { it.copy(cargandoHijos = true, errorApi = null, errorRed = null) }
            when (val res: ApiResult<List<HijoDTO>> = repository.getHijos(_idTutor.value)) {
                is ApiResult.Success -> _menuState.update {
                    it.copy(
                        cargandoHijos = false,
                        hijos = res.data,
                        hijoSeleccionado = it.hijoSeleccionado ?: res.data.firstOrNull()
                    )
                }
                is ApiResult.HttpError -> _menuState.update {
                    it.copy(cargandoHijos = false, errorApi = res.error)
                }
                is ApiResult.NetworkError -> _menuState.update {
                    it.copy(cargandoHijos = false, errorRed = res.message)
                }
            }
        }
    }

    fun seleccionarHijo(hijo: HijoDTO) {
        _menuState.update { it.copy(hijoSeleccionado = hijo) }
    }

    fun cargarAvales(matriculaFiltro: String? = null) {
        viewModelScope.launch {
            _avalesState.update {
                it.copy(cargando = true, errorApi = null, errorRed = null, mensajeFeedback = null)
            }
            when (val res = repository.getAvalesPendientes(_idTutor.value)) {
                is ApiResult.Success -> {
                    val lista = if (matriculaFiltro.isNullOrBlank()) {
                        res.data
                    } else {
                        res.data.filter { solicitud ->
                            solicitud.matricula == matriculaFiltro || solicitud.matricula == null
                        }
                    }
                    _avalesState.update { it.copy(cargando = false, solicitudes = lista) }
                }
                is ApiResult.HttpError -> _avalesState.update {
                    it.copy(cargando = false, errorApi = res.error)
                }
                is ApiResult.NetworkError -> _avalesState.update {
                    it.copy(cargando = false, errorRed = res.message)
                }
            }
        }
    }

    fun resolverAval(request: ResolverAvalRequestDTO, matriculaFiltro: String? = null) {
        viewModelScope.launch {
            _avalesState.update { it.copy(enviandoResolucion = true, mensajeFeedback = null) }
            when (val res = repository.resolverAval(request)) {
                is ApiResult.Success<*> -> {
                    _avalesState.update {
                        it.copy(
                            enviandoResolucion = false,
                            mensajeFeedback = if (request.aprobado) {
                                "Aval aprobado correctamente"
                            } else {
                                "Aval rechazado correctamente"
                            }
                        )
                    }
                    cargarAvales(matriculaFiltro)
                }
                is ApiResult.HttpError -> _avalesState.update {
                    it.copy(enviandoResolucion = false, errorApi = res.error)
                }
                is ApiResult.NetworkError -> _avalesState.update {
                    it.copy(enviandoResolucion = false, errorRed = res.message)
                }
            }
        }
    }

    fun cargarConversaciones() {
        viewModelScope.launch {
            _mensajeriaState.update {
                it.copy(cargando = true, conversacionActiva = null, errorApi = null, errorRed = null)
            }
            when (val res = repository.getConversaciones(_idTutor.value)) {
                is ApiResult.Success -> _mensajeriaState.update {
                    it.copy(cargando = false, conversaciones = res.data)
                }
                is ApiResult.HttpError -> _mensajeriaState.update {
                    it.copy(cargando = false, errorApi = res.error)
                }
                is ApiResult.NetworkError -> _mensajeriaState.update {
                    it.copy(cargando = false, errorRed = res.message)
                }
            }
        }
    }

    fun abrirConversacion(conversacion: ConversacionDTO) {
        viewModelScope.launch {
            _mensajeriaState.update {
                it.copy(cargando = true, conversacionActiva = conversacion, errorApi = null, errorRed = null)
            }
            when (val res = repository.getMensajes(conversacion.idConversacion)) {
                is ApiResult.Success -> {
                    _mensajeriaState.update { it.copy(cargando = false, mensajes = res.data) }
                    chat.marcarLeida(conversacion.idConversacion)
                }
                is ApiResult.HttpError -> _mensajeriaState.update {
                    it.copy(cargando = false, errorApi = res.error)
                }
                is ApiResult.NetworkError -> _mensajeriaState.update {
                    it.copy(cargando = false, errorRed = res.message)
                }
            }
        }
    }

    /** Abre (o recupera) el chat con un profesor y, si hay texto, lo manda por el WebSocket. */
    fun nuevaConversacion(numEmpleado: String, matricula: String, textoInicial: String) {
        viewModelScope.launch {
            _mensajeriaState.update { it.copy(enviando = true, errorApi = null, errorRed = null) }
            val request = CrearConversacionRequestDTO(
                idTutor = _idTutor.value,
                numEmpleado = numEmpleado,
                matricula = matricula
            )
            when (val res = repository.crearConversacion(request)) {
                is ApiResult.Success -> {
                    val conversacion = res.data
                    // Primero el historial (por si el chat ya existía) y luego el mensaje nuevo.
                    val historial = (repository.getMensajes(conversacion.idConversacion)
                        as? ApiResult.Success)?.data ?: emptyList()
                    _mensajeriaState.update {
                        it.copy(enviando = false, conversacionActiva = conversacion, mensajes = historial)
                    }
                    chat.marcarLeida(conversacion.idConversacion)
                    if (textoInicial.isNotBlank()) enviarMensaje(textoInicial, conversacion.idConversacion)
                }
                is ApiResult.HttpError -> _mensajeriaState.update {
                    it.copy(enviando = false, errorApi = res.error)
                }
                is ApiResult.NetworkError -> _mensajeriaState.update {
                    it.copy(enviando = false, errorRed = res.message)
                }
            }
        }
    }

    /** Manda un mensaje en la conversación abierta por el WebSocket. */
    fun enviarMensaje(
        texto: String,
        idConversacion: String? = _mensajeriaState.value.conversacionActiva?.idConversacion
    ) {
        if (idConversacion == null || texto.isBlank()) return
        val idTemporal = "tmp-" + UUID.randomUUID().toString().take(8)
        if (!chat.enviar(idConversacion, texto.trim(), idTemporal)) {
            _mensajeriaState.update { it.copy(aviso = "Sin conexión con el chat. Intenta de nuevo.") }
            chat.conectar(_idTutor.value)
            return
        }
        // Se muestra de inmediato; el servidor confirma con un ESTADO.
        val propio = MensajeDTO(
            idMensaje = idTemporal,
            idConversacion = idConversacion,
            emisor = _idTutor.value,
            contenido = texto.trim(),
            estadoMensaje = "ENVIANDO"
        )
        _mensajeriaState.update { it.copy(mensajes = it.mensajes + propio, aviso = null) }
    }

    private fun alRecibirDelChat(evento: EventoChat) {
        when (evento) {
            is EventoChat.Conexion -> _mensajeriaState.update { it.copy(chatConectado = evento.conectado) }
            is EventoChat.Mensaje -> {
                val esDeLaAbierta =
                    _mensajeriaState.value.conversacionActiva?.idConversacion == evento.idConversacion
                if (esDeLaAbierta) evento.idConversacion?.let { chat.marcarLeida(it) }
                _mensajeriaState.update { estado ->
                    if (estado.conversacionActiva?.idConversacion == evento.idConversacion) {
                        estado.copy(
                            mensajes = estado.mensajes + MensajeDTO(
                                idMensaje = evento.idMensaje,
                                idConversacion = evento.idConversacion,
                                emisor = evento.emisor,
                                contenido = evento.contenido,
                                fechaHora = evento.fechaHora
                            )
                        )
                    } else {
                        estado.copy(aviso = "Nuevo mensaje de ${evento.emisor ?: "un profesor"}")
                    }
                }
            }
            is EventoChat.Estado -> _mensajeriaState.update { estado ->
                estado.copy(
                    mensajes = estado.mensajes.map { m ->
                        val esEste = (evento.idTemporal != null && m.idMensaje == evento.idTemporal) ||
                            (evento.idMensaje != null && m.idMensaje == evento.idMensaje)
                        if (esEste) m.copy(idMensaje = evento.idMensaje ?: m.idMensaje, estadoMensaje = evento.estadoMensaje)
                        else m
                    },
                    aviso = if (evento.estadoMensaje == "FALLIDO") "No se pudo enviar el mensaje" else estado.aviso
                )
            }
            is EventoChat.Alerta -> {
                _mensajeriaState.update {
                    it.copy(aviso = "Alerta${evento.matricula?.let { m -> " ($m)" } ?: ""}: ${evento.mensaje ?: ""}")
                }
                _menuState.update { it.copy(alertasNoLeidas = it.alertasNoLeidas + 1) }
            }
            is EventoChat.Error -> _mensajeriaState.update { it.copy(aviso = evento.mensaje) }
        }
    }
}
