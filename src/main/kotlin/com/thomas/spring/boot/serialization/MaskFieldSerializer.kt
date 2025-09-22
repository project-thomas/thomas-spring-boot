package com.thomas.spring.boot.serialization

import com.fasterxml.jackson.core.JsonGenerator
import com.fasterxml.jackson.databind.SerializerProvider
import com.fasterxml.jackson.databind.ser.std.StdSerializer
import com.thomas.spring.boot.serialization.AspectJsonSerializer.Companion.MASK_LENGTH

class MaskFieldSerializer : StdSerializer<Any>(Any::class.java) {

    override fun serialize(value: Any?, gen: JsonGenerator, provider: SerializerProvider?) {
        value?.let {
            gen.writeString("*".repeat(MASK_LENGTH))
        } ?: gen.writeNull()
    }

}
