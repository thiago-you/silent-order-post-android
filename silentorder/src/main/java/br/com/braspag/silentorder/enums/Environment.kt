package br.com.braspag.silentorder.enums

enum class Environment(val baseUrl: String) {
    SANDBOX("https://transactionsandbox.pagador.com.br/post/api/public/v1/card"),
    PRODUCTION("https://www.pagador.com.br/post/api/public/v1/card"),
}
