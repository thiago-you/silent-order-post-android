package br.com.braspag.silentorder.network

import br.com.braspag.silentorder.enums.Environment
import br.com.braspag.silentorder.enums.Provider
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.logging.HttpLoggingInterceptor
import java.util.concurrent.TimeUnit

internal class ApiClient(
    private val environment: Environment,
    private val provider: Provider = Provider.BRASPAG,
) {
    fun sendRequest(formBody: FormBody): Response {
        val url = environment.getBaseUrl(provider)

        val request = Request
            .Builder()
            .url(url)
            .post(formBody)
            .build()

        return client.newCall(request).execute()
    }

    companion object {
        private val client: OkHttpClient by lazy {
            OkHttpClient
                .Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .addInterceptor(getLogInterceptor())
                .addInterceptor(RetryInterceptor.create())
                .build()
        }

        private fun getLogInterceptor() = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.HEADERS
        }
    }
}
