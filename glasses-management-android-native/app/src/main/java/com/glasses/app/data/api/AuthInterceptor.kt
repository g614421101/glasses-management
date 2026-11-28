package com.glasses.app.data.api

import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor : Interceptor {

    companion object {
        @Volatile
        var token: String? = null

        private val PUBLIC_PATHS = setOf(
            "/api/auth/login",
            "/api/auth/register",
            "/api/system/lan-info",
            "/api/system/setup-status",
            "/api/system/setup"
        )
    }

    override fun intercept(chain: Interceptor.Chain): Response {
        val currentToken = token
        val original = chain.request()
        val request = if (!currentToken.isNullOrEmpty()) {
            original.newBuilder()
                .header("Authorization", currentToken)
                .build()
        } else {
            original
        }

        val response = chain.proceed(request)
        if (response.code == 401 && !currentToken.isNullOrEmpty() && original.url.encodedPath !in PUBLIC_PATHS) {
            SessionEventBus.notifyUnauthorized()
        }
        return response
    }
}
