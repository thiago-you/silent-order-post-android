package br.com.braspag.silentorder.network

import android.util.Log
import br.com.braspag.silentorder.model.SuccessResult
import com.google.gson.Gson
import okhttp3.Response

internal class ApiResultHandler(
    private val logResponse: Boolean,
) {
    fun fromResponse(response: Response): SuccessResult? {
        val body = response.body?.string().orEmpty()

        if (logResponse) {
            Log.d(TAG, "Response [${response.code}]: $body")
        }

        if (!response.isSuccessful) {
            return null
        }

        return runCatching {
            gson.fromJson(body, SuccessResult::class.java)
        }.getOrNull()
    }

    companion object {
        private const val TAG = "SilentOrderPost"
        private val gson = Gson()
    }
}