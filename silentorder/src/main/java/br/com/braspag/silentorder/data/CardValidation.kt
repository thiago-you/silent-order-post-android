package br.com.braspag.silentorder.data

import br.com.braspag.silentorder.enums.CardFields
import br.com.braspag.silentorder.model.ValidationResults

internal object CardValidation {
    fun getValidationResult(cardField: CardFields) = ValidationResults(
        field = cardField.toString(),
        message = getValidationMessage(cardField),
    )

    private fun getValidationMessage(cardField: CardFields) = when (cardField) {
        CardFields.ACCESS_TOKEN -> "AccessToken é um campo obrigatório!"
        CardFields.CARD_HOLDER_NAME -> "Nome do portador é um campo obrigatório!"
        CardFields.CARD_NUMBER -> "Número do cartão é um campo obrigatório!"
        CardFields.CARD_EXPIRATION -> "Data de expiração do cartão é um campo obrigatório!"
        CardFields.CARD_CVV -> "CVV é um campo obrigatório!"
        CardFields.ENABLE_BIN_QUERY -> ""
    }
}