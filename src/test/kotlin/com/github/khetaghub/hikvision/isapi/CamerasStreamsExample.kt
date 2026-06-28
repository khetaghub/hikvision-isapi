package com.github.khetaghub.hikvision.isapi

fun main(args: Array<String>) {
    val baseUrl = args.getOrNull(0) ?: ""
    val username = args.getOrNull(1) ?: ""
    val password = args.getOrNull(2) ?: ""

    val client = HikvisionClient(
        config = HikvisionClientConfig(
            baseUrl = baseUrl,
            username = username,
            password = password
        )
    )

    val channels = client.channels().list()
    channels.forEach { channel ->
        println("Camera: ${channel.name} (id=${channel.id}, enabled=${channel.enabled}):")
        val rtspStreams = client.streams().rtsp(channel.id)
        rtspStreams.forEach { rtspStream ->
            println("Stream ${rtspStream.type} (enabled=${channel.enabled}): ${rtspStream.url}")
        }
        println()
    }

}
