package com.github.khetaghub.hikvision.isapi.transport

import com.github.khetaghub.hikvision.isapi.HikvisionClientConfig
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.security.MessageDigest
import java.time.Duration
import java.util.Base64
import java.util.UUID

/** HTTP-транспорт, выполняющий аутентифицированные GET-запросы к ISAPI endpoint-ам. */
class HttpIsapiTransport(
    private val config: HikvisionClientConfig,
) : IsapiTransport {

    private val httpClient: HttpClient = HttpClient.newBuilder()
        .connectTimeout(Duration.ofMillis(config.connectTimeoutMillis))
        .build()

    override fun get(path: String): String {
        val uri = buildUri(path)
        val request = buildGetRequest(uri, basicAuthHeader())
        val response = httpClient.send(request, HttpResponse.BodyHandlers.ofString())

        if (response.statusCode() == 401) {
            val digestChallenge = response.headers()
                .allValues("WWW-Authenticate")
                .firstOrNull { it.startsWith("Digest", ignoreCase = true) }

            if (digestChallenge != null) {
                val digestRequest = buildGetRequest(
                    uri = uri,
                    authorization = digestAuthHeader(
                        method = "GET",
                        uri = uri,
                        challenge = digestChallenge,
                    ),
                )
                val digestResponse = httpClient.send(digestRequest, HttpResponse.BodyHandlers.ofString())
                return bodyOrThrow(path, digestResponse)
            }
        }

        return bodyOrThrow(path, response)
    }

    private fun buildGetRequest(uri: URI, authorization: String): HttpRequest {
        return HttpRequest.newBuilder()
            .uri(uri)
            .timeout(Duration.ofMillis(config.requestTimeoutMillis))
            .header("Authorization", authorization)
            .GET()
            .build()
    }

    private fun bodyOrThrow(path: String, response: HttpResponse<String>): String {
        if (response.statusCode() !in 200..299) {
            throw IsapiException(
                message = "ISAPI GET $path failed with HTTP ${response.statusCode()}",
                statusCode = response.statusCode(),
                responseBody = response.body(),
            )
        }

        return response.body()
    }

    private fun buildUri(path: String): URI {
        val normalizedBaseUrl = config.baseUrl.trimEnd('/')
        val normalizedPath = if (path.startsWith('/')) path else "/$path"
        return URI.create(normalizedBaseUrl + normalizedPath)
    }

    private fun basicAuthHeader(): String {
        val credentials = "${config.username}:${config.password}"
        val encoded = Base64.getEncoder().encodeToString(credentials.toByteArray(Charsets.UTF_8))
        return "Basic $encoded"
    }

    private fun digestAuthHeader(method: String, uri: URI, challenge: String): String {
        val values = parseDigestChallenge(challenge)
        val realm = values.getValue("realm")
        val nonce = values.getValue("nonce")
        val qop = values["qop"]?.split(',')?.map { it.trim() }?.firstOrNull { it == "auth" }
        val opaque = values["opaque"]
        val algorithm = values["algorithm"] ?: "MD5"

        if (!algorithm.equals("MD5", ignoreCase = true)) {
            throw IsapiException("Unsupported Digest auth algorithm: $algorithm")
        }

        val digestUri = uri.rawPath + (uri.rawQuery?.let { "?$it" } ?: "")
        val ha1 = md5("${config.username}:$realm:${config.password}")
        val ha2 = md5("$method:$digestUri")
        val nonceCount = "00000001"
        val clientNonce = UUID.randomUUID().toString().replace("-", "")
        val response = if (qop != null) {
            md5("$ha1:$nonce:$nonceCount:$clientNonce:$qop:$ha2")
        } else {
            md5("$ha1:$nonce:$ha2")
        }

        val parts = mutableListOf(
            "username=\"${config.username}\"",
            "realm=\"$realm\"",
            "nonce=\"$nonce\"",
            "uri=\"$digestUri\"",
            "response=\"$response\"",
            "algorithm=MD5",
        )
        if (qop != null) {
            parts += "qop=$qop"
            parts += "nc=$nonceCount"
            parts += "cnonce=\"$clientNonce\""
        }
        if (opaque != null) {
            parts += "opaque=\"$opaque\""
        }

        return "Digest ${parts.joinToString(", ")}"
    }

    private fun parseDigestChallenge(challenge: String): Map<String, String> {
        // Challenge разделен запятыми, но quoted-значения могут содержать пробелы.
        val challengeBody = challenge.removePrefix("Digest").trim()
        val result = mutableMapOf<String, String>()
        var index = 0

        while (index < challengeBody.length) {
            while (index < challengeBody.length && (challengeBody[index] == ',' || challengeBody[index].isWhitespace())) {
                index++
            }
            val keyStart = index
            while (index < challengeBody.length && challengeBody[index] != '=') {
                index++
            }
            if (index >= challengeBody.length) {
                break
            }
            val key = challengeBody.substring(keyStart, index).trim()
            index++

            val value = if (index < challengeBody.length && challengeBody[index] == '"') {
                index++
                val valueStart = index
                while (index < challengeBody.length && challengeBody[index] != '"') {
                    index++
                }
                challengeBody.substring(valueStart, index).also {
                    if (index < challengeBody.length) {
                        index++
                    }
                }
            } else {
                val valueStart = index
                while (index < challengeBody.length && challengeBody[index] != ',') {
                    index++
                }
                challengeBody.substring(valueStart, index).trim()
            }

            result[key] = value
        }

        return result
    }

    private fun md5(value: String): String {
        val digest = MessageDigest.getInstance("MD5").digest(value.toByteArray(Charsets.ISO_8859_1))
        return digest.joinToString("") { "%02x".format(it.toInt() and 0xff) }
    }

}
