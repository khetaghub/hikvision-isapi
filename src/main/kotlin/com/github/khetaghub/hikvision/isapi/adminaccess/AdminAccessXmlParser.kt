package com.github.khetaghub.hikvision.isapi.adminaccess

import com.github.khetaghub.hikvision.isapi.transport.IsapiException
import org.w3c.dom.Document
import org.w3c.dom.Element
import org.w3c.dom.Node
import java.io.StringReader
import javax.xml.XMLConstants
import javax.xml.parsers.DocumentBuilderFactory
import org.xml.sax.InputSource

internal class AdminAccessXmlParser {

    fun parse(xml: String): List<AdminAccess> {
        val document = parseDocument(xml)
        return document.elementsByTagName("AdminAccessProtocol")
            .map { element ->
                AdminAccess(
                    id = element.requiredChildText("id"),
                    protocol = element.requiredChildText("protocol"),
                    port = element.requiredChildText("portNo").toIntOrNull()
                        ?: throw IsapiException("Failed to parse admin accesses XML: invalid <portNo> field"),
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
                message = "Failed to parse admin accesses XML: ${exception.message}",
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
            ?: throw IsapiException("Failed to parse admin accesses XML: missing required <$name> field")
    }

    private fun Element.booleanChildText(vararg names: String): Boolean? {
        return childText(*names)?.toBooleanStrictOrNull()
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

}
