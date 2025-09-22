package com.thomas.spring.boot

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication(
    scanBasePackages = ["com.thomas"]
)
open class SpringApplicationTest

fun main(args: Array<String>) {
    runApplication<SpringApplicationTest>(*args)
}
