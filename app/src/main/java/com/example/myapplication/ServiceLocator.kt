package com.example.myapplication

import android.content.Context
import com.example.myapplication.data.datastore.ProfilePreferences
import com.example.myapplication.data.local.AppDatabase
import com.example.myapplication.data.remote.AuthInterceptor
import com.example.myapplication.data.remote.HabitApi
import com.example.myapplication.data.remote.RemoteConfig
import com.example.myapplication.data.repository.HabitRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * 不用 Hilt 时的手写依赖容器。
 * 用 lazy 保证单例，供各页面的 ViewModelFactory 取依赖。
 */
object ServiceLocator {

    @Volatile
    private var appContext: Context? = null

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    private fun requireContext(): Context =
        requireNotNull(appContext) { "ServiceLocator.init() 未在 Application 中调用" }

    // App 级作用域：承载仓库里「即发即忘」的远程推送，随进程存活。
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val habitRepository: HabitRepository by lazy {
        val db = AppDatabase.getInstance(requireContext())
        HabitRepository(db.habitDao(), db.checkInDao(), habitApi, applicationScope)
    }

    val profilePreferences: ProfilePreferences by lazy {
        ProfilePreferences(requireContext())
    }

    // OkHttp：责任链（鉴权 + 日志）+ 超时。
    private val okHttpClient: OkHttpClient by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor { RemoteConfig.AUTH_TOKEN })
            .addInterceptor(logging)
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .build()
    }

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(RemoteConfig.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val habitApi: HabitApi by lazy { retrofit.create(HabitApi::class.java) }
}
