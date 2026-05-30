package com.github.khetaghub.hikvision.isapi.transport

/** Минимальная транспортная абстракция, через которую API-модули получают ISAPI XML-ресурсы. */
interface IsapiTransport {
    /** Выполняет аутентифицированный GET-запрос по пути относительно base URL устройства. */
    fun get(path: String): String
}
