package zubia.camila.sistemaescuela.model.retrofit

import com.google.gson.Gson
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import zubia.camila.sistemaescuela.model.ErrorApiDTO
import java.util.concurrent.TimeUnit

sealed class ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>()
    data class HttpError(val code: Int, val error: ErrorApiDTO?) : ApiResult<Nothing>()
    data class NetworkError(val message: String) : ApiResult<Nothing>()
}

object GatewayNetwork {

    // Emulador Android -> "http://10.0.2.2:8080/api/"
    // Celular físico en misma red -> "http://<IP_DE_TU_PC>:8080/api/"
    private const val BASE_URL = "http://10.0.2.2:8080/api/"

    // El chat en vivo va directo a MensajeriaService (no pasa por el Gateway).
    // Celular físico -> "ws://<IP_DE_TU_PC>:8085/ws/chat/"
    const val WS_CHAT_URL = "ws://10.0.2.2:8085/ws/chat/"

    private val gson = Gson()

    val okHttpClient: OkHttpClient by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        OkHttpClient.Builder()
            .addInterceptor(logging)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    val api: GatewayApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
            .create(GatewayApiService::class.java)
    }

    suspend fun <T> safeCall(call: suspend () -> Response<T>): ApiResult<T> {
        return try {
            val response = call()
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) {
                    ApiResult.Success(body)
                } else {
                    ApiResult.NetworkError("Respuesta vacía del servidor (HTTP ${response.code()})")
                }
            } else {
                val rawError = response.errorBody()?.charStream()?.use { reader ->
                    gson.fromJson(reader, ErrorApiDTO::class.java)
                }
                ApiResult.HttpError(response.code(), rawError)
            }
        } catch (ex: Exception) {
            ApiResult.NetworkError(ex.localizedMessage ?: "Error de conexión")
        }
    }
}