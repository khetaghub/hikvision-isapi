package com.github.khetaghub.hikvision.isapi

/**
 * Настройки подключения к одному Hikvision или HiWatch ISAPI-устройству.
 *
 * @property baseUrl HTTP или HTTPS base URL устройства, например `http://192.168.1.64`.
 * @property username учетная запись устройства для ISAPI и RTSP-доступа.
 * @property password пароль для [username].
 * @property rtspPort резервный RTSP-порт, если устройство не сообщает включенный RTSP-порт.
 * @property connectTimeoutMillis таймаут установки TCP-соединения.
 * @property requestTimeoutMillis таймаут полного ISAPI-запроса.
 */
data class HikvisionClientConfig(
    val baseUrl: String,
    val username: String,
    val password: String,
    val rtspPort: Int = 554,
    val connectTimeoutMillis: Long = 5_000,
    val requestTimeoutMillis: Long = 10_000,
)
