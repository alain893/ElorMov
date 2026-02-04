package com.example.elormov.endpoint

import com.example.elormov.database.entities.Meeting
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface MeetingInterface {
    @GET("/meetings")
    fun getAll(): Call<List<Meeting>>

    @GET("/meeting/student/{id}")
    fun getByStudentId(@Path("id") id: Long): Call<List<Meeting>>

    @POST("/meeting/new")
    fun insertMeeting(@Body meeting: Meeting): Call<Void>

    @PUT("/meeting/update")
    fun updateMeeting(@Body meeting: Meeting): Call<Void>
}