package com.thomas.spring.boot.serialization

import com.fasterxml.jackson.databind.ObjectMapper
import com.thomas.core.aspect.MaskField
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class AspectAnnotationIntrospectorTest {

    data class Sample(
        @field:MaskField
        val masked: String,
        val plain: String
    )

    @Test
    fun `should mask annotated field and keep plain field`() {
        val mapper = ObjectMapper().setAnnotationIntrospector(AspectAnnotationIntrospector())
        val json = mapper.writeValueAsString(Sample(masked = "secret", plain = "visible"))

        val tree = mapper.readTree(json)
        assertEquals("**********", tree.get("masked").asText())
        assertEquals("visible", tree.get("plain").asText())
    }
}
