package com.github.khetaghub.hikvision.isapi.channel

/**
 * Видеовход, который сообщает устройство.
 *
 * @property id идентификатор канала из ISAPI-ответов.
 * @property name отображаемое имя, настроенное на устройстве.
 * @property enabled включен ли канал. Если устройство не вернуло флаг, канал считается включенным.
 */
data class VideoChannel(
    val id: String,
    val name: String,
    val enabled: Boolean,
)
