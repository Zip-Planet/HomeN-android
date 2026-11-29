package com.devndev.homen.core.domain.auth.model

/**
 * 애플 사용자 정보
 */
data class AppleUser(
    val code: String,
    val idToken: String?
)
