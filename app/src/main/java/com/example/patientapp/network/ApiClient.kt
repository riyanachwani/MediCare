package com.example.patientapp.network

import android.os.Handler
import android.os.Looper
import com.example.patientapp.Constants
import okhttp3.Call
import okhttp3.Callback
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit

/** Outcome of a backend call, delivered on the main thread. */
sealed class ApiResult {
    data class Success(val code: Int, val body: String) : ApiResult()
    data class HttpError(val code: Int, val message: String) : ApiResult()
    data class NetworkError(val message: String) : ApiResult()
}

/**
 * One shared OkHttp client for the REST backend, with timeouts so a slow
 * server can't leave a screen spinning forever. Response bodies are read on
 * OkHttp's background thread and only the result is posted to the main thread.
 */
object ApiClient {

    private val JSON = "application/json; charset=utf-8".toMediaType()
    private val mainHandler = Handler(Looper.getMainLooper())

    val http: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .callTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    /**
     * POSTs [jsonBody] to [path] on the backend. Returns the [Call] so a screen
     * can cancel it when it is destroyed; cancelled calls never report back.
     */
    fun postJson(
        path: String,
        jsonBody: String,
        token: String? = null,
        onResult: (ApiResult) -> Unit,
    ): Call {
        val builder = Request.Builder()
            .url(Constants.BASE_URL + path)
            .post(jsonBody.toRequestBody(JSON))
        if (!token.isNullOrEmpty()) builder.header("Authorization", "Bearer $token")

        val call = http.newCall(builder.build())
        call.enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                if (call.isCanceled()) return
                val result = ApiResult.NetworkError(networkMessage(e))
                mainHandler.post { onResult(result) }
            }

            override fun onResponse(call: Call, response: Response) {
                val result = response.use {
                    val body = try {
                        it.body?.string().orEmpty()
                    } catch (e: IOException) {
                        ""
                    }
                    if (it.isSuccessful) {
                        ApiResult.Success(it.code, body)
                    } else {
                        ApiResult.HttpError(it.code, ApiResponseParser.errorMessage(body, it.code))
                    }
                }
                if (!call.isCanceled()) mainHandler.post { onResult(result) }
            }
        })
        return call
    }

    private fun networkMessage(e: IOException): String = when (e) {
        is UnknownHostException -> "Couldn't reach the server. Check your internet connection."
        is SocketTimeoutException -> "The server took too long to respond. Please try again."
        else -> "Network error. Please check your connection and try again."
    }
}
