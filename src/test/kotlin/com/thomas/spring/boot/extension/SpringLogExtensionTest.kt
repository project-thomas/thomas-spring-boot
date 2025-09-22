package com.thomas.spring.boot.extension

import ch.qos.logback.classic.Level
import ch.qos.logback.classic.Logger
import ch.qos.logback.classic.spi.ILoggingEvent
import ch.qos.logback.core.read.ListAppender
import com.thomas.core.exception.ApplicationException
import com.thomas.core.exception.ErrorType.INVALID_ENTITY
import io.github.oshai.kotlinlogging.KLogger
import io.github.oshai.kotlinlogging.KotlinLogging
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertNotNull
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus

class SpringLogExtensionTest {

    private val logger: KLogger = KotlinLogging.logger {}
    private lateinit var logCapture: TestLogCapture

    @BeforeEach
    fun beforeEach() {
        logCapture = TestLogCapture()
        logCapture.startCapturing()
    }

    @AfterEach
    fun afterEach() {
        logCapture.stopCapturing()
    }

    @Test
    fun `Log by status application exception should log server error`() {
        val exception = object : ApplicationException("Test exception") {}
        logger.logByStatus(exception)
        val lastLog = logCapture.lastLog()
        assertNotNull(lastLog)
        assertEquals(Level.ERROR, lastLog.level)
        assertEquals(exception.message, lastLog.logMessage())
    }

    @Test
    fun `Log by status application exception should log warn`() {
        val exception = object : ApplicationException("Test exception", INVALID_ENTITY) {}
        logger.logByStatus(exception)
        val lastLog = logCapture.lastLog()
        assertNotNull(lastLog)
        assertEquals(Level.WARN, lastLog.level)
        assertEquals(exception.message, lastLog.logMessage())
    }

    @Test
    fun `Log by status non application exception should log server error`() {
        val exception = RuntimeException("Non application exception")
        logger.logByStatus(exception)
        val lastLog = logCapture.lastLog()
        assertNotNull(lastLog)
        assertEquals(Level.ERROR, lastLog.level)
        assertEquals("Non application exception", lastLog.message)
    }

    @Test
    fun `Log by status with provided code should log debug`() {
        val exception = RuntimeException("Debug exception")
        logger.logByStatus(exception, HttpStatus.OK)
        val lastLog = logCapture.lastLog()
        assertNotNull(lastLog)
        assertEquals(Level.DEBUG, lastLog.level)
        assertEquals("Debug exception", lastLog.message)
    }

    @Test
    fun `Log message application exception with details should include structured details`() {
        val exception = object : ApplicationException(
            "Exception with details",
            INVALID_ENTITY,
            linkedMapOf(
                "field1" to listOf("err1", "err2"),
                "field2" to listOf("err3"),
            )
        ){}
        logger.logByStatus(exception)
        val lastLog = logCapture.lastLog()
        assertNotNull(lastLog)
        assertEquals(Level.WARN, lastLog.level)
        val expected = "Exception with details\n\tfield1\n\t\terr1\n\t\terr2\n\tfield2\n\t\terr3"
        assertEquals(expected, lastLog.message)
    }

    @Test
    fun `Log by status with null message should log empty message on debug`() {
        val exception = NullPointerException()
        logger.logByStatus(exception, HttpStatus.OK)
        val lastLog = logCapture.lastLog()
        assertNotNull(lastLog)
        assertEquals(Level.DEBUG, lastLog.level)
        assertEquals("", lastLog.message)
    }

    private fun ILoggingEvent.logMessage() = this.message
        .replace("\n", "")
        .replace("\r", "")

    private class TestLogCapture {
        private val listAppender = ListAppender<ILoggingEvent>()
        private val rootLogger = LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME) as Logger
        private var originalLevel: Level? = null

        fun startCapturing() {
            listAppender.start()
            rootLogger.addAppender(listAppender)
            originalLevel = rootLogger.level
            rootLogger.level = Level.DEBUG
        }

        fun stopCapturing() {
            rootLogger.level = originalLevel
            rootLogger.detachAppender(listAppender)
            clear()
            listAppender.stop()
        }

        fun lastLog(): ILoggingEvent? =
            listAppender.list.lastOrNull()

        fun clear() {
            listAppender.list.clear()
        }

    }

}
