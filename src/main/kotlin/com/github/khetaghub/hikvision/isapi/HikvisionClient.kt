package com.github.khetaghub.hikvision.isapi

import com.github.khetaghub.hikvision.isapi.adminaccess.AdminAccessApi
import com.github.khetaghub.hikvision.isapi.adminaccess.DefaultAdminAccessApi
import com.github.khetaghub.hikvision.isapi.channel.ChannelApi
import com.github.khetaghub.hikvision.isapi.channel.DefaultChannelApi
import com.github.khetaghub.hikvision.isapi.stream.DefaultStreamApi
import com.github.khetaghub.hikvision.isapi.stream.StreamApi
import com.github.khetaghub.hikvision.isapi.transport.HttpIsapiTransport

/**
 * Точка входа в read-only Hikvision и HiWatch ISAPI API, которые предоставляет библиотека.
 *
 * Клиент владеет одним HTTP-транспортом и переиспользует его между API каналов,
 * admin access и потоков. Создавайте один экземпляр на одну конфигурацию устройства.
 */
class HikvisionClient(config: HikvisionClientConfig) {

    private val transport = HttpIsapiTransport(config)

    private val channelApi: ChannelApi =
        DefaultChannelApi(
            transport = transport,
        )
    private val adminAccessApi: AdminAccessApi =
        DefaultAdminAccessApi(
            transport = transport,
        )
    private val streamApi: StreamApi =
        DefaultStreamApi(
            config = config,
            transport = transport,
            adminAccessApi = adminAccessApi,
        )

    /** Возвращает API для чтения настроенных видеовходов. */
    fun channels(): ChannelApi = channelApi

    /** Возвращает API для чтения протоколов доступа и портов устройства. */
    fun adminAccesses(): AdminAccessApi = adminAccessApi

    /** Возвращает API для получения RTSP-ссылок на потоки камеры. */
    fun streams(): StreamApi = streamApi

}
