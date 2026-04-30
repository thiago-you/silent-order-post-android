package br.com.braspag.silentorder.data

import br.com.braspag.silentorder.enums.Environment
import br.com.braspag.silentorder.enums.Provider
import br.com.braspag.silentorder.model.ApiResult
import br.com.braspag.silentorder.model.SilentOrderResult
import br.com.braspag.silentorder.network.ApiClient
import br.com.braspag.silentorder.network.ApiFormBuilder
import br.com.braspag.silentorder.network.ApiResultHandler

internal class RemoteDatasource(
    private val environment: Environment,
    private val provider: Provider = Provider.BRASPAG,
) {
    private val apiClient by lazy { ApiClient(environment, provider) }
    private val resultHandler = ApiResultHandler(logResponse = false)

    fun silentOrder(
        accessToken: String,
        enableBinQuery: Boolean,
        logResponse: Boolean,
        cardHolderName: String,
        cardNumber: String,
        cardExpiration: String,
        cardCvv: String,
        onResult: SilentOrderResult,
    ) {
        val formBody = ApiFormBuilder.getForm(
            accessToken = accessToken,
            enableBinQuery = enableBinQuery,
            cardHolderName = cardHolderName,
            cardNumber = cardNumber,
            cardExpiration = cardExpiration,
            cardCvv = cardCvv,
        )

        val response = apiClient.sendRequest(formBody)

        response.use {
            val handler = if (logResponse) ApiResultHandler(logResponse = true) else resultHandler

            val successResult = handler.fromResponse(it)

            val message = when {
                it.isSuccessful -> it.message
                else -> it.message.ifEmpty { "Request failed" }
            }

            val apiResult = ApiResult(
                code = it.code.toString(),
                message = message,
                data = successResult,
            )

            onResult.onResult(apiResult)
        }
    }
}
