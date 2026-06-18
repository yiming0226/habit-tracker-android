package com.example.myapplication.data.remote

import com.example.myapplication.data.remote.dto.HabitDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

/** 后端接口，方法全部 suspend，配合协程。 */
interface HabitApi {

    @GET("habits")
    suspend fun listHabits(): List<HabitDto>

    @POST("habits")
    suspend fun createHabit(@Body body: HabitDto): HabitDto

    @PUT("habits/{id}")
    suspend fun updateHabit(@Path("id") id: String, @Body body: HabitDto): HabitDto

    @DELETE("habits/{id}")
    suspend fun deleteHabit(@Path("id") id: String)

    @PUT("habits/{id}/checkins/{day}")
    suspend fun addCheckIn(@Path("id") id: String, @Path("day") epochDay: Long)

    @DELETE("habits/{id}/checkins/{day}")
    suspend fun removeCheckIn(@Path("id") id: String, @Path("day") epochDay: Long)
}
