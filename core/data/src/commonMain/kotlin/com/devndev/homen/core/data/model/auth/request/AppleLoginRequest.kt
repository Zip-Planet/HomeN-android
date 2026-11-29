package com.devndev.homen.core.data.model.auth.request

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AppleLoginRequest(
    @SerialName("code")
    val code: String,
    @SerialName("id_token")
    val idToken: String?
)
