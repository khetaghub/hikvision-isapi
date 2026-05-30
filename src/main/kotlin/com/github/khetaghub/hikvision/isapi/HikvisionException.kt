package com.github.khetaghub.hikvision.isapi

/** Базовое исключение для ошибок, которые отдает этот клиент. */
open class HikvisionException(
    message: String,
    cause: Throwable? = null,
) : RuntimeException(message, cause)
