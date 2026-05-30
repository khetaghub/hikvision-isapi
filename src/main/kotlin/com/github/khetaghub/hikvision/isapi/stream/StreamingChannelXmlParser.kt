package com.github.khetaghub.hikvision.isapi.stream

import com.github.khetaghub.hikvision.isapi.transport.IsapiException
import org.w3c.dom.Document
import org.w3c.dom.Element
import org.w3c.dom.Node
import java.io.StringReader
import javax.xml.XMLConstants
import javax.xml.parsers.DocumentBuilderFactory
import org.xml.sax.InputSource

internal class StreamingChannelXmlParser {

    fun parse(xml: String): List<StreamingChannel> {
        val document = parseDocument(xml)
        return document.elementsByTagName("StreamingChannel")
            .map { element ->
                val id = element.requiredChildText("id")
                StreamingChannel(
                    id = id,
                    cameraId = element.descendantText("dynVideoInputChannelID")
                        ?: id.toCameraIdFromStreamingChannelId(),
                    enabled = element.booleanChildText("enabled") ?: true,
                )
            }
            .toList()
    }

    private fun parseDocument(xml: String): Document {
        return try {
            val factory = DocumentBuilderFactory.newInstance().apply {
                isNamespaceAware = true
                setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true)
                setFeature("http://apache.org/xml/features/disallow-doctype-decl", true)
                setFeature("http://xml.org/sax/features/external-general-entities", false)
                setFeature("http://xml.org/sax/features/external-parameter-entities", false)
            }
            factory.newDocumentBuilder().parse(InputSource(StringReader(xml)))
        } catch (exception: Exception) {
            throw IsapiException(
                message = "Failed to parse ISAPI streaming channels XML: ${exception.message}",
                responseBody = xml,
            )
        }
    }

    private fun Element.childText(vararg names: String): String? {
        return childNodes
            .asSequence()
            .filterIsInstance<Element>()
            .firstOrNull { child -> names.any { child.matchesTagName(it) } }
            ?.textContent
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
    }

    private fun Element.requiredChildText(name: String): String {
        return childText(name)
            ?: throw IsapiException("Failed to parse ISAPI streaming channels XML: missing required <$name> field")
    }

    private fun Element.booleanChildText(vararg names: String): Boolean? {
        return childText(*names)?.toBooleanStrictOrNull()
    }

    private fun Element.descendantText(name: String): String? {
        return getElementsByTagName("*")
            .asSequence()
            .filterIsInstance<Element>()
            .firstOrNull { it.matchesTagName(name) }
            ?.textContent
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
    }

    private fun org.w3c.dom.NodeList.asSequence(): Sequence<Node> {
        return (0 until length).asSequence().map { item(it) }
    }

    private fun Document.elementsByTagName(vararg names: String): Sequence<Element> {
        return getElementsByTagName("*")
            .asSequence()
            .filterIsInstance<Element>()
            .filter { element -> names.any { element.matchesTagName(it) } }
    }

    private fun Element.matchesTagName(name: String): Boolean {
        return tagName == name || localName == name
    }

    private fun String.toCameraIdFromStreamingChannelId(): String {
        // Hikvision обычно кодирует 101/102 как main/sub камеры 1, 201/202 как камеру 2 и так далее.
        val value = toIntOrNull() ?: return this
        if (value < 100) {
            return this
        }
        return (value / 100).toString()
    }

}

internal data class StreamingChannel(
    val id: String,
    val cameraId: String,
    val enabled: Boolean,
)
