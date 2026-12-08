package zubia.camila.sistemaescuela.navigation

import kotlinx.serialization.Serializable

@Serializable
object Login

@Serializable
object Principal

@Serializable
data class Avales(val matriculaFiltro: String? = null)

@Serializable
object Mensajeria

@Serializable
object Buzon