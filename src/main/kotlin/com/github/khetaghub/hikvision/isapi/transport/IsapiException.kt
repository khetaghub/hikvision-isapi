package com.github.khetaghub.hikvision.isapi.transport

import com.github.khetaghub.hikvision.isapi.HikvisionException

/**
 * Ошибка, которую вернул ISAPI-транспорт или XML-парсер.
 *
 * @property statusCode HTTP-статус, если ошибка пришла из HTTP-ответа.
 * @property responseBody тело ответа или XML, который вызвал ошибку, если они доступны.
 */
class IsapiException(
    message: String,
    val statusCode: Int? = null,
    val responseBody: String? = null,
) : HikvisionException(message)
