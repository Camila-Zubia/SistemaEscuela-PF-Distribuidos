package zubia.camila.sistemaescuela.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import zubia.camila.sistemaescuela.model.ConversacionDTO
import zubia.camila.sistemaescuela.model.CrearConversacionRequestDTO
import zubia.camila.sistemaescuela.model.HijoDTO
import zubia.camila.sistemaescuela.model.ResolverAvalRequestDTO
import zubia.camila.sistemaescuela.model.repository.TutorRepository
import zubia.camila.sistemaescuela.model.retrofit.ApiResult
import zubia.camila.sistemaescuela.view.screens.AvalesUiState
import zubia.camila.sistemaescuela.view.screens.MensajeriaUiState
import zubia.camila.sistemaescuela.view.screens.MenuPrincipalUiState

class TutorViewModel(
    private val repository: TutorRepository = TutorRepository()
) : ViewModel() {

    private val _idTutor = MutableStateFlow("T001")
    val idTutor: StateFlow<String> = _idTutor.asStateFlow()

    private val _menuState = MutableStateFlow(MenuPrincipalUiState())
    val menuState: StateFlow<MenuPrincipalUiState> = _menuState.asStateFlow()

    private val _avalesState = MutableStateFlow(AvalesUiState())
    val avalesState: StateFlow<AvalesUiState> = _avalesState.asStateFlow()

    private val _mensajeriaState = MutableStateFlow(MensajeriaUiState())
    val mensajeriaState: StateFlow<MensajeriaUiState> = _mensajeriaState.asStateFlow()

    fun iniciarSesion(tutorId: String = "T001") {
        _idTutor.value = tutorId
        cargarHijos()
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
                is ApiResult.NetworkError -> _menuState.update {
                    it.copy(cargandoHijos = false)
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
                is ApiResult.Success -> _mensajeriaState.update {
                    it.copy(cargando = false, mensajes = res.data)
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

    fun enviarMensaje(request: CrearConversacionRequestDTO) {
        viewModelScope.launch {
            _mensajeriaState.update { it.copy(enviando = true, errorApi = null, errorRed = null) }
            when (val res = repository.crearConversacion(request)) {
                is ApiResult.Success -> {
                    _mensajeriaState.update { it.copy(enviando = false) }
                    val activa = _mensajeriaState.value.conversacionActiva
                    if (activa != null) {
                        abrirConversacion(activa)
                    } else {
                        cargarConversaciones()
                    }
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
}