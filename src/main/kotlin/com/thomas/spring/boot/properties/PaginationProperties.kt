package com.thomas.spring.boot.properties

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.boot.context.properties.bind.ConstructorBinding

@ConfigurationProperties(prefix = "pageable")
data class PaginationProperties @ConstructorBinding constructor(
    val pageNumber: Long,
    val pageSize: Long,
)
