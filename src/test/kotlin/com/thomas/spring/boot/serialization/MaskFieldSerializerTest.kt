package com.thomas.spring.boot.serialization

import com.fasterxml.jackson.core.JsonFactory
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.io.StringWriter

class MaskFieldSerializerTest {

    @Test
    fun `serialize non-null writes asterisks`() {
        val writer = StringWriter()
        JsonFactory().createGenerator(writer).use { gen ->
            MaskFieldSerializer().serialize("secret", gen, null)
        }
        // writeString produz uma string JSON com aspas
        assertEquals("\"**********\"", writer.toString())
    }

    @Test
    fun `serialize null writes null token`() {
        val writer = StringWriter()
        JsonFactory().createGenerator(writer).use { gen ->
            MaskFieldSerializer().serialize(null, gen, null)
        }
        assertEquals("null", writer.toString())
    }
}
