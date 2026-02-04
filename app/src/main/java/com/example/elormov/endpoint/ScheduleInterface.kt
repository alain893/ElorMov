package com.example.elormov.endpoint

import com.example.elormov.database.entities.Schedule
import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Path

interface ScheduleInterface {
    @GET("/schedules")
    fun getAll(): Call<List<Schedule>>
    @GET("/schedule/{id}")
    fun getByStudentId(@Path("id")id: Long): Call<List<Schedule>>
}