package br.com.braspag.silentorder.enums

enum class Environment {
    SANDBOX,
    PRODUCTION;

    fun getBaseUrl(provider: Provider = Provider.BRASPAG): String = when (this) {
        SANDBOX -> when (provider) {
            Provider.BRASPAG -> "https://transactionsandbox.pagador.com.br/post/api/public/v1/card"
            Provider.CIELO -> "https://transactionsandbox.cieloecommerce.cielo.com.br/post/api/public/v1/card"
        }
        PRODUCTION -> when (provider) {
            Provider.BRASPAG -> "https://www.pagador.com.br/post/api/public/v1/card"
            Provider.CIELO -> "https://transaction.cieloecommerce.cielo.com.br/post/api/public/v1/card"
        }
    }
}
