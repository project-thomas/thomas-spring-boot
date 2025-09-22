package com.thomas.spring.boot.extension

import com.thomas.core.context.SessionContextHolder.currentLocale
import com.thomas.core.context.SessionContextHolder.currentToken
import com.thomas.core.context.SessionContextHolder.currentUser
import com.thomas.core.extension.toUUIDOrNull
import com.thomas.core.model.security.SecurityUser
import com.thomas.spring.boot.authentication.Authenticator
import com.thomas.spring.boot.authority.ApplicationGrantedAuthority
import com.thomas.spring.boot.exception.JWTTokenException
import com.thomas.spring.boot.i18n.SpringMessageI18N.authenticationTokenValidateTokenInvalidToken
import jakarta.servlet.http.HttpServletRequest
import java.util.Locale
import org.springframework.context.i18n.LocaleContextHolder
import org.springframework.http.HttpHeaders.ACCEPT_LANGUAGE
import org.springframework.http.HttpHeaders.AUTHORIZATION
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.GrantedAuthority
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.core.context.SecurityContextImpl
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource

const val BEARER_PREFIX = "Bearer"

internal fun HttpServletRequest.handleLocale() = this.requestLocale().apply {
    currentLocale = this
    LocaleContextHolder.setLocale(this)
}

internal fun HttpServletRequest.handleAuthentication(
    authenticator: Authenticator
): Boolean = this.bearerToken()?.let {
    val user = authenticator.authenticate(it)
    user.applySpringAuthentication(this@handleAuthentication)
    currentUser = user
    currentToken = it
    true
} ?: false


internal fun SecurityUser.applySpringAuthentication(request: HttpServletRequest) {
    val authentication = UsernamePasswordAuthenticationToken(this, this, this.grantedAuthorities())
    authentication.details = WebAuthenticationDetailsSource().buildDetails(request)
    SecurityContextHolder.getContext().authentication = authentication
    SecurityContextHolder.setDeferredContext {
        SecurityContextImpl(authentication)
    }
}

internal fun SecurityUser.grantedAuthorities():List<GrantedAuthority> = this.securityRoles.map {
    ApplicationGrantedAuthority(it)
}

internal fun HttpServletRequest.requestLocale() =
    this.getHeader(ACCEPT_LANGUAGE)?.let { tag ->
        Locale.forLanguageTag(tag).takeIf {
            it.isO3Country.isNotEmpty()
        }
    } ?: Locale.ROOT

internal fun HttpServletRequest.bearerToken() =
    this.getHeader(AUTHORIZATION)?.let {
        if (!it.startsWith(BEARER_PREFIX)) {
            throw JWTTokenException(authenticationTokenValidateTokenInvalidToken())
        }
        it.replaceFirst(BEARER_PREFIX, "").trim()
    }

