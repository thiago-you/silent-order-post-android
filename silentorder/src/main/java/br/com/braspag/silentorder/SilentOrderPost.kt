package br.com.braspag.silentorder

import br.com.braspag.silentorder.data.CardValidation
import br.com.braspag.silentorder.data.RemoteDatasource
import br.com.braspag.silentorder.enums.CardFields
import br.com.braspag.silentorder.enums.Environment
import br.com.braspag.silentorder.enums.Provider
import br.com.braspag.silentorder.model.ApiResult
import br.com.braspag.silentorder.model.SilentOrderResult
import br.com.braspag.silentorder.model.ValidationResults

class SilentOrderPost(
    private val environment: Environment
) {
    private var accessToken: String = ""
    private var enableBinQuery = false
    private var logResponse = false
    private var provider: Provider = Provider.BRASPAG

    private val remoteDatasource by lazy { RemoteDatasource(environment, provider) }

    fun withAccessToken(accessToken: String) = this.apply {
        this.accessToken = accessToken
    }

    fun withBinQuery(enable: Boolean) = this.apply {
        this.enableBinQuery = enable
    }

    fun withProvider(provider: Provider) = this.apply {
        this.provider = provider
    }

    fun withResponseLog(log: Boolean) = this.apply {
        this.logResponse = log
    }

    fun sendCardData(
        cardHolderName: String = "",
        cardNumber: String = "",
        cardExpirationDate: String = "",
        cardCvv: String = "",
        onResult: SilentOrderResult,
    ) {
        val validationErrors = validate(cardHolderName, cardNumber, cardExpirationDate, cardCvv)

        if (validationErrors.isNotEmpty()) {
            return onResult.onValidation(validationErrors)
        }

        try {
            remoteDatasource.silentOrder(
                accessToken = accessToken,
                enableBinQuery = enableBinQuery,
                logResponse = logResponse,
                cardHolderName = cardHolderName,
                cardNumber = cardNumber,
                cardExpiration = cardExpirationDate,
                cardCvv = cardCvv,
                onResult = onResult,
            )
        } catch (e: Exception) {
            onResult.onResult(
                ApiResult(
                    code = NETWORK_ERROR_CODE,
                    message = e.message ?: UNKNOWN_ERROR_MESSAGE,
                    data = null,
                ),
            )
        }
    }

    private fun validate(
        cardHolderName: String,
        cardNumber: String,
        cardExpirationDate: String,
        cardCvv: String,
    ): List<ValidationResults> {
        val fieldChecks = mapOf(
            CardFields.ACCESS_TOKEN to accessToken,
            CardFields.CARD_HOLDER_NAME to cardHolderName,
            CardFields.CARD_NUMBER to cardNumber,
            CardFields.CARD_EXPIRATION to cardExpirationDate,
            CardFields.CARD_CVV to cardCvv,
        )

        return fieldChecks
            .filter { (_, value) -> value.isBlank() }
            .map { (cardField, _) -> CardValidation.getValidationResult(cardField) }
    }

    private companion object {
        const val NETWORK_ERROR_CODE = "-1"
        const val UNKNOWN_ERROR_MESSAGE = "Unknown error"
    }
}
