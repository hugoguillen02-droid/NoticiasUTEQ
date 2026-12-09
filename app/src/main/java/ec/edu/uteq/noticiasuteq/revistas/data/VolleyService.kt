package ec.edu.uteq.noticiasuteq.revistas.data

import android.content.Context
import com.android.volley.AuthFailureError
import com.android.volley.DefaultRetryPolicy
import com.android.volley.NetworkError
import com.android.volley.NetworkResponse
import com.android.volley.NoConnectionError
import com.android.volley.ParseError
import com.android.volley.Request
import com.android.volley.RequestQueue
import com.android.volley.Response
import com.android.volley.ServerError
import com.android.volley.TimeoutError
import com.android.volley.VolleyError
import com.android.volley.toolbox.HttpHeaderParser
import com.android.volley.toolbox.Volley
import org.json.JSONArray
import org.json.JSONException

/** Direcciones de los servicios web de revistas científicas de la UTEQ. */
object ApiRevistas {
    private const val BASE = "https://revistas.uteq.edu.ec/ws/"

    fun revistas() = BASE + "journals.php"
    fun ediciones(journalId: String) = BASE + "issues.php?j_id=" + journalId
    fun articulos(issueId: String) = BASE + "pubs.php?i_id=" + issueId
}

/**
 * Servicio común de Volley: una sola RequestQueue para toda la app.
 * Las tres pantallas lo usan para pedir listas JSON, así no se repite código.
 */
class VolleyService private constructor(context: Context) {

    private val cola: RequestQueue = Volley.newRequestQueue(context.applicationContext)

    /**
     * Pide una URL que devuelve un arreglo JSON y lo convierte en una lista de modelos.
     * @param etiqueta permite cancelar las peticiones cuando se cierra la pantalla.
     */
    fun <T> obtenerLista(
        url: String,
        etiqueta: Any,
        convertir: (JSONArray) -> List<T>,
        alTerminar: (List<T>) -> Unit,
        alFallar: (String) -> Unit
    ) {
        val peticion = PeticionJsonUtf8(
            url,
            { arreglo ->
                try {
                    alTerminar(convertir(arreglo))
                } catch (e: JSONException) {
                    alFallar("La respuesta del servidor no tiene el formato esperado.")
                }
            },
            { error -> alFallar(mensajeDeError(error)) }
        )
        peticion.setTag(etiqueta)
        peticion.setRetryPolicy(DefaultRetryPolicy(15_000, 1, 1.5f))
        cola.add(peticion)
    }

    fun cancelar(etiqueta: Any) = cola.cancelAll(etiqueta)

    private fun mensajeDeError(error: VolleyError): String = when (error) {
        is NoConnectionError -> "Sin conexión a Internet. Revisa tu red e inténtalo de nuevo."
        is TimeoutError -> "El servidor de revistas tardó demasiado en responder."
        is NetworkError -> "Problema de conexión con el servidor de revistas."
        is ServerError -> "El servidor respondió con un error (${error.networkResponse?.statusCode ?: "?"})."
        is AuthFailureError -> "El servidor rechazó la consulta."
        is ParseError -> "La respuesta del servidor no se pudo leer."
        else -> error.message ?: "Error desconocido al consultar el servidor."
    }

    companion object {
        @Volatile
        private var instancia: VolleyService? = null

        fun get(context: Context): VolleyService =
            instancia ?: synchronized(this) {
                instancia ?: VolleyService(context).also { instancia = it }
            }
    }
}

/**
 * Petición que siempre lee la respuesta como UTF-8 (para que las tildes y la ñ
 * se vean bien) y la convierte en JSONArray. Si el servidor devuelve un objeto
 * o un texto, se trata como lista vacía o como error de formato.
 */
private class PeticionJsonUtf8(
    url: String,
    private val listener: Response.Listener<JSONArray>,
    errorListener: Response.ErrorListener
) : Request<JSONArray>(Request.Method.GET, url, errorListener) {

    override fun parseNetworkResponse(response: NetworkResponse): Response<JSONArray> {
        return try {
            val texto = String(response.data, Charsets.UTF_8).trim().removePrefix("﻿")
            val arreglo = when {
                texto.startsWith("[") -> JSONArray(texto)
                texto.isEmpty() || texto == "null" || texto.startsWith("{") -> JSONArray()
                else -> return Response.error(ParseError(Exception(texto.take(120))))
            }
            Response.success(arreglo, HttpHeaderParser.parseCacheHeaders(response))
        } catch (e: JSONException) {
            Response.error(ParseError(e))
        }
    }

    override fun deliverResponse(response: JSONArray) = listener.onResponse(response)
}
