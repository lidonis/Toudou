package fr.lidonis.toudou.acceptance.serverktor

import fr.lidonis.toudou.server.module
import io.cucumber.java8.En
import io.kotest.assertions.assertSoftly
import io.kotest.assertions.json.shouldContainJsonKey
import io.kotest.assertions.json.shouldContainJsonKeyValue
import io.kotest.matchers.shouldBe
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType.Application.Json
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.HttpStatusCode.Companion.OK
import io.ktor.server.testing.testApplication
import kotlinx.coroutines.runBlocking

class ToudouSteps : En {

    private lateinit var status: HttpStatusCode
    private var contentType: String? = null
    private lateinit var content: String

    init {
        Given("Empty/A toudous") {
        }

        When("I list all toudous") {
            call { client -> client.get("/") }
        }
        When("I add a toudou with label {string}") { label: String ->
            call { client ->
                client.post("/") {
                    header(HttpHeaders.ContentType, Json.toString())
                    setBody("{ \"label\": \"$label\" }")
                }
            }
        }

        Then("my toudous are empty") {
            assertSoftly {
                status shouldBe OK
                contentType shouldBe Json.toString()
                content shouldBe "[]"
            }
        }
        Then("a toudou should be created") {
            assertSoftly {
                status shouldBe OK
                contentType shouldBe Json.toString()
            }
        }

        Then("the toudou should have an Id") {
            content.shouldContainJsonKey("toudouId")
        }

        Then("the toudou should have a label {string}") { label: String ->
            content.shouldContainJsonKeyValue("label", label)
        }
    }

    private fun call(request: suspend (io.ktor.client.HttpClient) -> HttpResponse) = runBlocking {
        testApplication {
            application { module() }
            val response = request(client)
            status = response.status
            contentType = response.headers[HttpHeaders.ContentType]
            content = response.bodyAsText()
        }
    }
}
