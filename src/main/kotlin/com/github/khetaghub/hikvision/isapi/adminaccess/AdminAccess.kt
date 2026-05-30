package com.github.khetaghub.hikvision.isapi.adminaccess

/**
 * Запись сетевого протокола из admin-access конфигурации устройства.
 *
 * @property id идентификатор записи доступа на устройстве.
 * @property protocol имя протокола, которое сообщает устройство, например `RTSP`.
 * @property port TCP-порт, настроенный для протокола.
 * @property enabled включен ли протокол. Если устройство не вернуло флаг, протокол считается включенным.
 */
data class AdminAccess(
    val id: String,
    val protocol: String,
    val port: Int,
    val enabled: Boolean,
)
