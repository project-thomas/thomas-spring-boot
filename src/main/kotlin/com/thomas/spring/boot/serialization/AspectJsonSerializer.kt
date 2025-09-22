package com.thomas.spring.boot.serialization

import com.fasterxml.jackson.databind.ObjectMapper
import com.thomas.core.aspect.AspectSerializer
import java.math.BigDecimal
import java.math.BigInteger

internal class AspectJsonSerializer(
    private val mapper: ObjectMapper
) : AspectSerializer {

    companion object {
        private const val MASKED_VALUE_PLACEHOLDER = "**********"
        private const val NULL_VALUE_PLACEHOLDER = "null"
        internal const val MASK_LENGTH = 10
        private val SIMPLE_TYPES = setOf(
            String::class,
            Int::class,
            Long::class,
            Double::class,
            Float::class,
            Boolean::class,
            Char::class,
            Byte::class,
            Short::class,
            BigInteger::class,
            BigDecimal::class,
        )
    }

    override fun serialize(
        value: Any?,
        masked: Boolean,
    ): String = when {
        value == null -> NULL_VALUE_PLACEHOLDER
        value is Throwable -> formatThrowable(value)
        masked -> MASKED_VALUE_PLACEHOLDER
        SIMPLE_TYPES.contains(value::class) -> value.toString()
        else -> mapper.writeValueAsString(value)
    }

    private fun formatThrowable(
        throwable: Throwable
    ): String = "${throwable.javaClass.simpleName}(${throwable.message})"

}
