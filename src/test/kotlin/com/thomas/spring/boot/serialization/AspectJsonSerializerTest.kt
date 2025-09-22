package com.thomas.spring.boot.serialization

import com.fasterxml.jackson.databind.ObjectMapper
import com.thomas.core.util.BooleanUtils.randomBoolean
import com.thomas.core.util.NumberUtils.randomBigDecimal
import com.thomas.core.util.NumberUtils.randomBigInteger
import com.thomas.core.util.NumberUtils.randomDouble
import com.thomas.core.util.NumberUtils.randomInteger
import com.thomas.core.util.NumberUtils.randomLong
import com.thomas.core.util.StringUtils.randomString
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.MethodSource

class AspectJsonSerializerTest {

    companion object {

        @JvmStatic
        private fun simpleValues() = listOf(
            Arguments.of(randomString()),
            Arguments.of(randomInteger()),
            Arguments.of(randomLong()),
            Arguments.of(randomDouble()),
            Arguments.of(randomDouble().toFloat()),
            Arguments.of(randomBoolean()),
            Arguments.of(Char(randomInteger(Char.MIN_VALUE.code, Char.MAX_VALUE.code))),
            Arguments.of(randomString(1).toCharArray().first().code.toByte()),
            Arguments.of(randomInteger().toShort()),
            Arguments.of(randomBigInteger()),
            Arguments.of(randomBigDecimal()),
        )

    }

    private val mapper = ObjectMapper()

    @Test
    fun `serialize null returns placeholder`() {
        val serializer = AspectJsonSerializer(mapper)
        val result = serializer.serialize(null, masked = false)
        assertEquals("null", result)
    }

    @Test
    fun `serialize throwable returns formatted string`() {
        val serializer = AspectJsonSerializer(mapper)
        val ex = IllegalArgumentException("bad input")
        val result = serializer.serialize(ex, masked = false)
        assertEquals("IllegalArgumentException(bad input)", result)
    }

    @Test
    fun `serialize with masked true returns masked placeholder regardless of value`() {
        val serializer = AspectJsonSerializer(mapper)
        val result = serializer.serialize("any value", masked = true)
        assertEquals("**********", result)
    }

    @ParameterizedTest
    @MethodSource("simpleValues")
    fun `serialize simple type returns its toString`(value: Any) {
        val serializer = AspectJsonSerializer(mapper)
        val result = serializer.serialize(value, masked = false)
        assertEquals(value.toString(), result, "expected $result to be serialized as $value (${value::class.simpleName})")
    }

    @Test
    fun `serialize complex object delegates to ObjectMapper`() {
        data class Person(val name: String, val age: Int)
        val person = Person("Ana", 30)

        val serializer = AspectJsonSerializer(mapper)

        val expected = mapper.writeValueAsString(person)
        val result = serializer.serialize(person, masked = false)

        assertEquals(expected, result)
    }
}
