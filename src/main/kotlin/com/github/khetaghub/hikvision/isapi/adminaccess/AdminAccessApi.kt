package com.github.khetaghub.hikvision.isapi.adminaccess

import com.github.khetaghub.hikvision.isapi.transport.IsapiTransport

/** API для чтения протоколов доступа устройства: HTTP, HTTPS, RTSP, SDK и других портов. */
interface AdminAccessApi {

    /** Возвращает протоколы доступа из `/ISAPI/Security/adminAccesses`. */
    fun list(): List<AdminAccess>

    /** Возвращает первый включенный RTSP-порт, который сообщает устройство. */
    fun rtspPort(): Int

}

internal class DefaultAdminAccessApi(
    private val transport: IsapiTransport,
    private val parser: AdminAccessXmlParser = AdminAccessXmlParser(),
) : AdminAccessApi {

    override fun list(): List<AdminAccess> {
        val xml = transport.get(ADMIN_ACCESSES_PATH)
        return parser.parse(xml)
    }

    override fun rtspPort(): Int {
        return list()
            .first { it.protocol.equals("RTSP", ignoreCase = true) && it.enabled }
            .port
    }

    private companion object {
        const val ADMIN_ACCESSES_PATH = "/ISAPI/Security/adminAccesses"
    }

}
