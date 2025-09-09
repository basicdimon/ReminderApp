package com.reminderapp.data.export

import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerializationException
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.descriptors.buildClassSerialDescriptor
import kotlinx.serialization.descriptors.element
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.*

object AnySerializer : KSerializer<Any?> {
    override val descriptor: SerialDescriptor = buildClassSerialDescriptor("Any") {
        element<String>("type")
        element<JsonElement>("value")
    }

    override fun serialize(encoder: Encoder, value: Any?) {
        val jsonEncoder = encoder as? JsonEncoder
            ?: throw SerializationException("AnySerializer can only be used with Json")
        
        when (value) {
            null -> jsonEncoder.encodeJsonElement(JsonNull)
            is String -> jsonEncoder.encodeJsonElement(JsonPrimitive(value))
            is Int -> jsonEncoder.encodeJsonElement(JsonPrimitive(value))
            is Long -> jsonEncoder.encodeJsonElement(JsonPrimitive(value))
            is Float -> jsonEncoder.encodeJsonElement(JsonPrimitive(value))
            is Double -> jsonEncoder.encodeJsonElement(JsonPrimitive(value))
            is Boolean -> jsonEncoder.encodeJsonElement(JsonPrimitive(value))
            else -> throw SerializationException("Unsupported type: ${value::class}")
        }
    }

    override fun deserialize(decoder: Decoder): Any? {
        val jsonDecoder = decoder as? JsonDecoder
            ?: throw SerializationException("AnySerializer can only be used with Json")
        
        val element = jsonDecoder.decodeJsonElement()
        
        return when (element) {
            is JsonNull -> null
            is JsonPrimitive -> {
                when {
                    element.isString -> element.content
                    element.booleanOrNull != null -> element.boolean
                    element.intOrNull != null -> element.int
                    element.longOrNull != null -> element.long
                    element.floatOrNull != null -> element.float
                    element.doubleOrNull != null -> element.double
                    else -> element.content
                }
            }
            else -> throw SerializationException("Unsupported JsonElement type: ${element::class}")
        }
    }
}