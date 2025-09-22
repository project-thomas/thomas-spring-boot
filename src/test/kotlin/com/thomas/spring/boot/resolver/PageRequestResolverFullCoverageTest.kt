package com.thomas.spring.boot.resolver

import com.thomas.core.model.pagination.PageRequest
import com.thomas.core.model.pagination.PageRequestData
import com.thomas.core.model.pagination.PageRequestPeriod
import com.thomas.core.model.pagination.PageSort
import com.thomas.core.model.pagination.PageSortDirection
import com.thomas.spring.boot.exception.RequestException
import java.time.OffsetDateTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter.ISO_OFFSET_DATE_TIME
import java.time.temporal.ChronoUnit
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.springframework.core.MethodParameter
import org.springframework.mock.web.MockHttpServletRequest
import org.springframework.web.context.request.NativeWebRequest
import org.springframework.web.context.request.ServletWebRequest

class PageRequestResolverFullCoverageTest {

    private val defaultPageNumber = 1L
    private val defaultPageSize = 10L
    private val resolver = PageRequestResolver(defaultPageNumber, defaultPageSize)

    private class DummyController {
        @Suppress("unused")
        fun handle(
            pr: PageRequest,
            prp: PageRequestPeriod,
            other: String
        ) {

        }
    }

    private fun methodParameterFor(index: Int): MethodParameter {
        val method = DummyController::class.java.getDeclaredMethod(
            "handle",
            PageRequest::class.java,
            PageRequestPeriod::class.java,
            String::class.java
        )
        return MethodParameter(method, index)
    }

    private fun requestOf(
        pageNumber: String? = null,
        pageSize: String? = null,
        sorts: Array<String>? = null,
        createdStart: String? = null,
        createdEnd: String? = null,
        updatedStart: String? = null,
        updatedEnd: String? = null,
    ): NativeWebRequest {
        val req = MockHttpServletRequest()
        pageNumber?.let { req.addParameter("p", it) }
        pageSize?.let { req.addParameter("s", it) }
        createdStart?.let { req.addParameter("cs", it) }
        createdEnd?.let { req.addParameter("ce", it) }
        updatedStart?.let { req.addParameter("us", it) }
        updatedEnd?.let { req.addParameter("ue", it) }
        sorts?.let { req.addParameter("o", *it) }
        return ServletWebRequest(req)
    }

    @Test
    fun `supportsParameter should supports PageRequest`() {
        assertTrue(resolver.supportsParameter(methodParameterFor(0)))
    }

    @Test
    fun `supportsParameter should supports PageRequestPeriod`() {
        assertTrue(resolver.supportsParameter(methodParameterFor(1)))
    }

    @Test
    fun `supportsParameter should not supports another class besides PageRequest class`() {
        assertFalse(resolver.supportsParameter(methodParameterFor(2)))
    }

    @Test
    fun `resolve PageRequest with all parameters`() {
        val parameter = methodParameterFor(0)
        val sorts = arrayOf(" name,desc ", " age , asc ")
        val webRequest = requestOf(
            pageNumber = "5",
            pageSize = "15",
            sorts = sorts
        )

        val result = resolver.resolveArgument(parameter, null, webRequest, null) as PageRequest

        assertEquals(5L, result.pageNumber)
        assertEquals(15L, result.pageSize)
        assertEquals(
            listOf(
                PageSort("name", PageSortDirection.DESC),
                PageSort("age", PageSortDirection.ASC),
            ),
            result.pageSort
        )
    }

    @Test
    fun `resolve PageRequest with default values`() {
        val parameter = methodParameterFor(0)
        val webRequest = requestOf()

        val result = resolver.resolveArgument(parameter, null, webRequest, null) as PageRequest

        assertEquals(defaultPageNumber, result.pageNumber)
        assertEquals(defaultPageSize, result.pageSize)
        assertEquals(emptyList<PageSort>(), result.pageSort)
    }

    @Test
    fun `resolve PageRequest with sort field only`() {
        val parameter = methodParameterFor(0)
        val webRequest = requestOf(sorts = arrayOf("  field  "))

        val result = resolver.resolveArgument(parameter, null, webRequest, null) as PageRequest

        assertEquals(listOf(PageSort("field", PageSortDirection.ASC)), result.pageSort)
    }

    @Test
    fun `resolve PageRequest without direction`() {
        val parameter = methodParameterFor(0)
        val webRequest = requestOf(sorts = arrayOf("field,"))

        val result = resolver.resolveArgument(parameter, null, webRequest, null) as PageRequest

        assertEquals(listOf(PageSort("field", PageSortDirection.ASC)), result.pageSort)
    }

    @Test
    fun `resolve PageRequest with blank direction`() {
        val parameter = methodParameterFor(0)
        val webRequest = requestOf(sorts = arrayOf("field,   "))

        val result = resolver.resolveArgument(parameter, null, webRequest, null) as PageRequest

        assertEquals(listOf(PageSort("field", PageSortDirection.ASC)), result.pageSort)
    }

    @Test
    fun `resolve PageRequest with valid sorting direction and lowercase`() {
        val parameter = methodParameterFor(0)
        val webRequest = requestOf(sorts = arrayOf("name, desc  "))

        val result = resolver.resolveArgument(parameter, null, webRequest, null) as PageRequest

        assertEquals(listOf(PageSort("name", PageSortDirection.DESC)), result.pageSort)
    }

    @Test
    fun `resolve PageRequest with multiple sorting parameters`() {
        val parameter = methodParameterFor(0)
        val webRequest = requestOf(sorts = arrayOf("a,asc", "b,desc"))

        val result = resolver.resolveArgument(parameter, null, webRequest, null) as PageRequest

        assertEquals(
            listOf(
                PageSort("a", PageSortDirection.ASC),
                PageSort("b", PageSortDirection.DESC)
            ),
            result.pageSort
        )
    }

    @Test
    fun `resolve PageRequest throws exception when page number is not a number`() {
        val parameter = methodParameterFor(0)
        val webRequest = requestOf(pageNumber = "x")

        assertThrows(RequestException::class.java) {
            resolver.resolveArgument(parameter, null, webRequest, null)
        }
    }

    @Test
    fun `resolve PageRequest throws exception when page size is not a number`() {
        val parameter = methodParameterFor(0)
        val webRequest = requestOf(pageSize = "zzz")

        assertThrows(RequestException::class.java) {
            resolver.resolveArgument(parameter, null, webRequest, null)
        }
    }

    @Test
    fun `resolve PageRequest throws exception when sort field contains more than 2 values`() {
        val parameter = methodParameterFor(0)
        val webRequest = requestOf(sorts = arrayOf("a,b,c"))

        assertThrows(RequestException::class.java) {
            resolver.resolveArgument(parameter, null, webRequest, null)
        }
    }

    @Test
    fun `resolve PageRequest when sort field empty`() {
        val parameter = methodParameterFor(0)
        val webRequest = requestOf(sorts = arrayOf(""))

        assertThrows(RequestException::class.java) {
            resolver.resolveArgument(parameter, null, webRequest, null)
        }
    }

    @Test
    fun `resolve PageRequest when sort field blank`() {
        val parameter = methodParameterFor(0)
        val webRequest = requestOf(sorts = arrayOf("   "))

        assertThrows(RequestException::class.java) {
            resolver.resolveArgument(parameter, null, webRequest, null)
        }
    }

    @Test
    fun `resolve PageRequest throws exception when sort direction invalid`() {
        val parameter = methodParameterFor(0)
        val webRequest = requestOf(sorts = arrayOf("field,wrong"))

        assertThrows(RequestException::class.java) {
            resolver.resolveArgument(parameter, null, webRequest, null)
        }
    }

    @Test
    fun `resolve PageRequestPeriod with all dates valid`() {
        val parameter = methodParameterFor(1)
        val cs = OffsetDateTime.now(ZoneOffset.UTC).truncatedTo(ChronoUnit.SECONDS)
        val ce = cs.plusDays(1)
        val us = cs.minusDays(2)
        val ue = cs.plusDays(2)

        val webRequest = requestOf(
            createdStart = cs.format(ISO_OFFSET_DATE_TIME),
            createdEnd = ce.format(ISO_OFFSET_DATE_TIME),
            updatedStart = us.format(ISO_OFFSET_DATE_TIME),
            updatedEnd = ue.format(ISO_OFFSET_DATE_TIME),
            pageNumber = "2",
            pageSize = "20",
            sorts = arrayOf("x,asc")
        )

        val result = resolver.resolveArgument(parameter, null, webRequest, null) as PageRequestPeriod

        assertEquals(cs, result.createdStart)
        assertEquals(ce, result.createdEnd)
        assertEquals(us, result.updatedStart)
        assertEquals(ue, result.updatedEnd)
        assertEquals(2L, result.pageNumber)
        assertEquals(20L, result.pageSize)
        assertEquals(listOf(PageSort("x", PageSortDirection.ASC)), result.pageSort)
    }

    @Test
    fun `resolve PageRequestPeriod throws RequestException when parameter is not a date`() {
        val parameter = methodParameterFor(1)
        val webRequest = requestOf(
            createdStart = "not-a-date"
        )

        assertThrows(RequestException::class.java) {
            resolver.resolveArgument(parameter, null, webRequest, null)
        }
    }

    @Test
    fun `resolve PageRequestPeriod with some data`() {
        val parameter = methodParameterFor(1)
        val cs = OffsetDateTime.now(ZoneOffset.UTC).truncatedTo(ChronoUnit.SECONDS)
        val ue = cs.plusDays(2)

        val webRequest = requestOf(
            createdStart = cs.format(ISO_OFFSET_DATE_TIME),
            updatedEnd = ue.format(ISO_OFFSET_DATE_TIME),
        )

        val result = resolver.resolveArgument(parameter, null, webRequest, null) as PageRequestPeriod

        assertEquals(cs, result.createdStart)
        assertEquals(null, result.createdEnd)
        assertEquals(null, result.updatedStart)
        assertEquals(ue, result.updatedEnd)
    }

    @Test
    fun `resolve PageRequestPeriod without any data`() {
        val parameter = methodParameterFor(1)
        val webRequest = requestOf()

        val result = resolver.resolveArgument(parameter, null, webRequest, null) as PageRequestPeriod

        assertEquals(null, result.createdStart)
        assertEquals(null, result.createdEnd)
        assertEquals(null, result.updatedStart)
        assertEquals(null, result.updatedEnd)
    }

    @Test
    fun `toSortDirectionParameter should covers all paths`() {
        val parameter = methodParameterFor(0)

        val webRequestValid = requestOf(sorts = arrayOf("field,ASC"))
        val resultValid = resolver.resolveArgument(parameter, null, webRequestValid, null) as PageRequest
        assertEquals(PageSortDirection.ASC, resultValid.pageSort[0].sortDirection)

        val webRequestEmpty = requestOf(sorts = arrayOf("field,"))
        val resultEmpty = resolver.resolveArgument(parameter, null, webRequestEmpty, null) as PageRequest
        assertEquals(PageSortDirection.ASC, resultEmpty.pageSort[0].sortDirection)

        val webRequestNone = requestOf(sorts = arrayOf("field"))
        val resultNone = resolver.resolveArgument(parameter, null, webRequestNone, null) as PageRequest
        assertEquals(PageSortDirection.ASC, resultNone.pageSort[0].sortDirection)

        val webRequestInvalid = requestOf(sorts = arrayOf("field,INVALID"))
        assertThrows(RequestException::class.java) {
            resolver.resolveArgument(parameter, null, webRequestInvalid, null)
        }
    }

    @Test
    fun `resolve PageRequest with multiple sorting fields`() {
        val parameter = methodParameterFor(0)

        val webRequest = requestOf(sorts = arrayOf("name,ASC", "age,DESC"))

        val result = resolver.resolveArgument(parameter, null, webRequest, null) as PageRequest

        assertEquals(2, result.pageSort.size)
        assertEquals("name", result.pageSort[0].sortField)
        assertEquals(PageSortDirection.ASC, result.pageSort[0].sortDirection)
        assertEquals("age", result.pageSort[1].sortField)
        assertEquals(PageSortDirection.DESC, result.pageSort[1].sortDirection)
    }

    @Test
    fun `resolve PageRequest testing all sorting directions`() {
        val parameter = methodParameterFor(0)

        val webRequestAsc = requestOf(sorts = arrayOf("field,ASC"))
        val resultAsc = resolver.resolveArgument(parameter, null, webRequestAsc, null) as PageRequest
        assertEquals(PageSortDirection.ASC, resultAsc.pageSort[0].sortDirection)

        val webRequestDesc = requestOf(sorts = arrayOf("field,DESC"))
        val resultDesc = resolver.resolveArgument(parameter, null, webRequestDesc, null) as PageRequest
        assertEquals(PageSortDirection.DESC, resultDesc.pageSort[0].sortDirection)

        val webRequestLower = requestOf(sorts = arrayOf("field,asc", "field2,desc"))
        val resultLower = resolver.resolveArgument(parameter, null, webRequestLower, null) as PageRequest
        assertEquals(PageSortDirection.ASC, resultLower.pageSort[0].sortDirection)
        assertEquals(PageSortDirection.DESC, resultLower.pageSort[1].sortDirection)
    }

    @Test
    fun `resolve PageRequestPeriod with all sorting directions`() {
        val parameter = methodParameterFor(1)
        val webRequest = requestOf(sorts = arrayOf("created,ASC", "updated,DESC"))

        val result = resolver.resolveArgument(parameter, null, webRequest, null) as PageRequestPeriod

        assertEquals(2, result.pageSort.size)
        assertEquals(PageSortDirection.ASC, result.pageSort[0].sortDirection)
        assertEquals(PageSortDirection.DESC, result.pageSort[1].sortDirection)
    }

}
