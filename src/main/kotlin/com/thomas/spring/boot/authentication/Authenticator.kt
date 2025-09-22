package com.thomas.spring.boot.authentication

import com.thomas.core.model.security.SecurityUser

interface Authenticator {

    fun authenticate(token: String): SecurityUser

}
