package com.github.khetaghub.hikvision.isapi.stream

import com.github.khetaghub.hikvision.isapi.HikvisionClientConfig
import com.github.khetaghub.hikvision.isapi.adminaccess.AdminAccessApi
import com.github.khetaghub.hikvision.isapi.transport.IsapiException
import com.github.khetaghub.hikvision.isapi.transport.IsapiTransport

/** API для обнаружения RTSP-потоков, доступных для видеоканалов. */
interface StreamApi {
    /**
     * Строит RTSP-ссылки для запрошенного видеовхода камеры.
     *
     * [cameraId] — физический id видеовхода, например `1`. Возвращаемый список может содержать
     * main, sub или дополнительные потоки устройства, в зависимости от ответа
     * `/ISAPI/Streaming/channels`.
     */
    fun rtsp(cameraId: String): List<RtspStream>
}

internal class DefaultStreamApi(
    private val config: HikvisionClientConfig,
    private val transport: IsapiTransport,
    private val adminAccessApi: AdminAccessApi,
    private val parser: StreamingChannelXmlParser = StreamingChannelXmlParser(),
) : StreamApi {

    override fun rtsp(cameraId: String): List<RtspStream> {
        val normalizedCameraId = cameraId.trim()
        val rtspPort = resolveRtspPort()
        val xml = transport.get(STREAMING_CHANNELS_PATH)
        return parser.parse(xml)
            .filter { it.cameraId == normalizedCameraId }
            .map { channel ->
                RtspStream(
                    cameraId = channel.cameraId,
                    channelId = channel.id,
                    type = when (channel.id) {
                        "${channel.cameraId}01" -> RtspStreamType.MAIN
                        "${channel.cameraId}02" -> RtspStreamType.SUB
                        else -> RtspStreamType.OTHER
                    },
                    url = RtspUrlBuilder.build(
                        config = config,
                        channelId = channel.id,
                        rtspPort = rtspPort,
                    ),
                    enabled = channel.enabled,
                )
            }
    }

    private fun resolveRtspPort(): Int {
        return runCatching { adminAccessApi.rtspPort() }
            .getOrElse { exception ->
                when (exception) {
                    is IsapiException,
                    is NoSuchElementException -> config.rtspPort
                    else -> throw exception
                }
            }
    }

    private companion object {
        const val STREAMING_CHANNELS_PATH = "/ISAPI/Streaming/channels"
    }

}
