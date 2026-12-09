package ec.edu.uteq.noticiasuteq.revistas

import android.content.Context
import com.android.volley.AuthFailureError
import com.android.volley.DefaultRetryPolicy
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
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import org.json.JSONArray

/**
 * Paso 11. Servicio común de Volley.
 * Una sola RequestQueue para las tres pantallas, con tiempo de espera,
 * un reintento y mensajes de error entendibles para el usuario.
 */
object Api {

    private const val BASE = "https://revistas.uteq.edu.ec/ws/"
    private var cola: RequestQueue? = null

    private fun queue(c: Context) =
        cola ?: Volley.newRequestQueue(c.applicationContext).also { cola = it }

    fun get(
        c: Context,
        tag: Any,
        ruta: String,
        ok: (JSONArray) -> Unit,
        fallo: (String) -> Unit
    ) {
        val req = object : StringRequest(Request.Method.GET, BASE + ruta,
            { texto ->
                try {
                    ok(JSONArray(texto.removePrefix("﻿").trim()))
                } catch (e: Exception) {
                    fallo("Respuesta JSON no válida")
                }
            },
            { error -> fallo(mensaje(error)) }
        ) {
            // Se lee siempre como UTF-8 para que las tildes y la ñ se muestren bien
            override fun parseNetworkResponse(response: NetworkResponse): Response<String> =
                Response.success(
                    String(response.data, Charsets.UTF_8),
                    HttpHeaderParser.parseCacheHeaders(response)
                )
        }
        req.setTag(tag)
        req.setRetryPolicy(DefaultRetryPolicy(12000, 1, 1f))
        queue(c).add(req)
    }

    fun cancelar(c: Context, tag: Any) {
        queue(c).cancelAll(tag)
    }

    private fun mensaje(e: VolleyError): String = when (e) {
        is TimeoutError -> "Tiempo de espera agotado"
        is NoConnectionError -> "Sin conexión a Internet"
        is AuthFailureError -> "Acceso denegado (401/403)"
        is ServerError -> "Error del servidor: ${e.networkResponse?.statusCode ?: 500}"
        is ParseError -> "Respuesta no compatible"
        else -> "No se pudo consultar el servicio"
    }
}
