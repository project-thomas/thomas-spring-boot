package com.thomas.spring.boot.properties

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.boot.context.properties.bind.ConstructorBinding

@ConfigurationProperties(prefix = "security.jwt")
data class JWTProperties @ConstructorBinding constructor(
    val privateKey: String,
    val publicKey: String,
    val issuerName: String,
    val jwtAudience: String,
    val jwtRealm: String,
    val jwtAlgorithm: String,
)
