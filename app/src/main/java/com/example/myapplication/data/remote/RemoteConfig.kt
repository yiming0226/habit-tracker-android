package com.example.myapplication.data.remote

/**
 * 远程后端配置。
 *
 * 后端就绪后：
 * 1. 把 ENABLED 改成 true
 * 2. 填上你的 BASE_URL（注意以 / 结尾）
 * 3. 如有鉴权，填 AUTH_TOKEN（或改成登录后动态注入）
 *
 * ENABLED 为 false 时，App 完全使用本地 Room，不会发起任何网络请求。
 */
object RemoteConfig {
    const val ENABLED: Boolean = true

    // Android 模拟器访问开发机本机的后端要用 10.0.2.2（等于电脑的 localhost）。
    // 真机调试请改成电脑在局域网的 IP，例如 "http://192.168.1.20:8080/api/"。
    const val BASE_URL: String = "http://10.0.2.2:8080/api/"

    // 后端 .env 的 API_TOKEN 留空时这里也留空；若设了 token，填同一个值。
    const val AUTH_TOKEN: String = ""
}
