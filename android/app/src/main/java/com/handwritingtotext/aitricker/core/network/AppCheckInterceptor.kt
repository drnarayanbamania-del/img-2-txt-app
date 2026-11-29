package com.handwritingtotext.aitricker.core.network

import okhttp3.Interceptor
import okhttp3.Response

/**
 * Attaches the App Check token to every outgoing request. Without a token the request is
 * sent unchanged: the backend then answers 403, which surfaces as a normal API error
 * instead of a client-side crash.
 */
class AppCheckInterceptor : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val token = AppCheck.token()
        val request = if (token.isNullOrBlank()) {
            chain.request()
        } else {
            chain.request().newBuilder()
                .header(AppCheck.headerName(), token)
                .build()
        }
        return chain.proceed(request)
    }
}
