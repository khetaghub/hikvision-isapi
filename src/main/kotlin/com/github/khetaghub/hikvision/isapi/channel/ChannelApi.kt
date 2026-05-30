package com.github.khetaghub.hikvision.isapi.channel

import com.github.khetaghub.hikvision.isapi.transport.IsapiTransport

/** API для чтения видеовходов, настроенных на регистраторе или камере. */
interface ChannelApi {
    /** Возвращает видеоканалы из device input-proxy ISAPI endpoint. */
    fun list(): List<VideoChannel>
}

internal class DefaultChannelApi(
    private val transport: IsapiTransport,
    private val parser: ChannelXmlParser = ChannelXmlParser(),
) : ChannelApi {

    override fun list(): List<VideoChannel> {
        val xml = transport.get(INPUT_PROXY_CHANNELS_PATH)
        return parser.parse(xml)
    }

    private companion object {
        const val INPUT_PROXY_CHANNELS_PATH = "/ISAPI/ContentMgmt/InputProxy/channels"
    }

}
