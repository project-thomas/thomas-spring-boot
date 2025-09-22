package com.thomas.spring.boot.exception

import com.thomas.spring.boot.i18n.SpringMessageI18N.authenticationManagerValidateAuthenticationNoAuthentication
import org.springframework.security.core.AuthenticationException

class NoAuthenticationException : AuthenticationException(
    authenticationManagerValidateAuthenticationNoAuthentication()
)
