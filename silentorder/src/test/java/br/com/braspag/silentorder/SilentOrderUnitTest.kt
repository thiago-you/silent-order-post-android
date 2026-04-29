package br.com.braspag.silentorder

import br.com.braspag.silentorder.enums.Environment
import br.com.braspag.silentorder.model.ApiResult
import br.com.braspag.silentorder.model.SilentOrderResult
import br.com.braspag.silentorder.model.ValidationResults
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class SilentOrderUnitTest {

    private lateinit var sdk: SilentOrderPost
    private var validationErrors: List<ValidationResults> = emptyList()
    private var apiResult: ApiResult? = null

    private val result = object : SilentOrderResult {
        override fun onValidation(errors: List<ValidationResults>) {
            validationErrors = errors
        }

        override fun onResult(result: ApiResult) {
            apiResult = result
        }
    }

    @Before
    fun setup() {
        sdk = SilentOrderPost(Environment.SANDBOX)
        validationErrors = emptyList()
        apiResult = null
    }

    @Test
    fun `sendCardData with all empty fields returns validation errors for all fields`() {
        sdk.withAccessToken("")

        sdk.sendCardData(onResult = result)

        assertEquals(5, validationErrors.size)
        assertTrue(validationErrors.any { it.field == "AccessToken" })
        assertTrue(validationErrors.any { it.field == "HolderName" })
        assertTrue(validationErrors.any { it.field == "RawNumber" })
        assertTrue(validationErrors.any { it.field == "Expiration" })
        assertTrue(validationErrors.any { it.field == "SecurityCode" })
    }

    @Test
    fun `sendCardData with only missing card fields returns card validation errors`() {
        sdk.withAccessToken("valid-token")

        sdk.sendCardData(
            cardCvv = "123",
            onResult = result,
        )

        assertEquals(3, validationErrors.size)
        assertTrue(validationErrors.any { it.field == "HolderName" })
        assertTrue(validationErrors.any { it.field == "RawNumber" })
        assertTrue(validationErrors.any { it.field == "Expiration" })
    }

    @Test
    fun `sendCardData with blank accessToken returns validation error`() {
        sdk.withAccessToken("   ")

        sdk.sendCardData(
            cardHolderName = "Test Holder",
            cardNumber = "4000000000001091",
            cardExpirationDate = "10/2029",
            cardCvv = "621",
            onResult = result,
        )

        assertEquals(1, validationErrors.size)
        assertEquals("AccessToken", validationErrors.first().field)
    }

    @Test
    fun `sendCardData with all valid fields does not trigger validation`() {
        sdk.withAccessToken("valid-token")

        sdk.sendCardData(
            cardHolderName = "Test Holder",
            cardNumber = "4000000000001091",
            cardExpirationDate = "10/2029",
            cardCvv = "621",
            onResult = result,
        )

        assertTrue(validationErrors.isEmpty())
    }

    @Test
    fun `sendCardData with blank card holder name returns validation error`() {
        sdk.withAccessToken("valid-token")

        sdk.sendCardData(
            cardHolderName = "",
            cardNumber = "4000000000001091",
            cardExpirationDate = "10/2029",
            cardCvv = "621",
            onResult = result,
        )

        assertEquals(1, validationErrors.size)
        assertEquals("HolderName", validationErrors.first().field)
    }

    @Test
    fun `sendCardData with whitespace-only fields triggers validation`() {
        sdk.withAccessToken("valid-token")

        sdk.sendCardData(
            cardHolderName = "   ",
            cardNumber = "4000000000001091",
            cardExpirationDate = "10/2029",
            cardCvv = "621",
            onResult = result,
        )

        assertEquals(1, validationErrors.size)
        assertEquals("HolderName", validationErrors.first().field)
    }

    @Test
    fun `builder pattern returns same instance`() {
        val instance = sdk.withAccessToken("token")
            .withBinQuery(true)
            .withResponseLog(false)

        assertTrue(instance === sdk)
    }
}
