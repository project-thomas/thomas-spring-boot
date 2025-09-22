package com.thomas.spring.boot.authority

import com.thomas.core.model.security.SecurityRole
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.EnumSource

class ApplicationGrantedAuthorityTest {

    @ParameterizedTest
    @EnumSource(SecurityRole::class)
    fun `Granted Authority should returns role name`(role: SecurityRole) {
        val authority = ApplicationGrantedAuthority(role)
        assertEquals(role.name, authority.authority)
    }

}
