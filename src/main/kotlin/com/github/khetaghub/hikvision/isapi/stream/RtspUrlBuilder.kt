package com.github.khetaghub.hikvision.isapi.stream

import com.github.khetaghub.hikvision.isapi.HikvisionClientConfig
import java.net.URI

internal object RtspUrlBuilder {

    fun build(config: HikvisionClientConfig, channelId: String, rtspPort: Int): String {
        val baseUri = URI.create(normalizeBaseUrl(config.baseUrl))
        return URI(
            "rtsp",
            "${config.username}:${config.password}",
            baseUri.host,
            rtspPort,
            "/Streaming/Channels/$channelId",
            null,
            null,
        ).toASCIIString()
    }

    private fun normalizeBaseUrl(baseUrl: String): String {
        return if (baseUrl.startsWith("http://") || baseUrl.startsWith("https://")) {
            baseUrl
        } else {
            "http://$baseUrl"
        }
    }

}
