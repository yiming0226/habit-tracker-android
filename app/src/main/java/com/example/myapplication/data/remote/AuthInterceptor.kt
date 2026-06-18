package com.example.myapplication.data.remote

import okhttp3.Interceptor
import okhttp3.Response

/**
 * 给每个请求加上鉴权头。OkHttp 的 Interceptor 链就是责任链模式。
 * token 为空时不加头（开发期无鉴权也能用）。
 */
class AuthInterceptor(
    private val tokenProvider: () -> String
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val token = tokenProvider()
        val request = if (token.isBlank()) {
            chain.request()
        } else {
            chain.request().newBuilder()
                .addHeader("Authorization", "Bearer $token")
                .build()
        }
        return chain.proceed(request)
    }
}
