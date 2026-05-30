package com.github.khetaghub.hikvision.isapi.stream

/**
 * Описание RTSP-потока для видеовхода камеры.
 *
 * @property cameraId физический id видеовхода.
 * @property channelId id streaming-канала, используемый в `/Streaming/Channels/{channelId}`.
 * @property type роль потока, определенная по соглашению Hikvision об id каналов.
 * @property url RTSP URL с учетными данными, хостом, портом и путем потока.
 * @property enabled включен ли поток. Если устройство не вернуло флаг, поток считается включенным.
 */
data class RtspStream(
    val cameraId: String,
    val channelId: String,
    val type: RtspStreamType,
    val url: String,
    val enabled: Boolean,
)

/** Известные роли Hikvision-потоков, определяемые по id streaming-канала. */
enum class RtspStreamType {
    /** Основной поток, обычно с наивысшим качеством. */
    MAIN,
    /** Вторичный поток, обычно с меньшим битрейтом или разрешением. */
    SUB,
    /** Дополнительный поток, который не совпадает со стандартным соглашением main/sub. */
    OTHER,
}
