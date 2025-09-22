package com.thomas.spring.boot.authority

import com.thomas.core.model.security.SecurityRole
import org.springframework.security.core.GrantedAuthority

class ApplicationGrantedAuthority(
    private val securityRole: SecurityRole
) : GrantedAuthority {

    override fun getAuthority(): String = securityRole.name

}
