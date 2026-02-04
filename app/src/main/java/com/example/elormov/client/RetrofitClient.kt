package com.example.elormov.client

import com.example.elormov.endpoint.MeetingInterface
import com.example.elormov.endpoint.ModuleInterface
import com.example.elormov.endpoint.ScheduleInterface
import com.example.elormov.endpoint.UserInterface
import com.google.gson.GsonBuilder
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    val gson = GsonBuilder()
        .setDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
        .create()
    private val retrofit = Retrofit.Builder()
        .baseUrl("http://10.0.2.2:8080/")
        .addConverterFactory(GsonConverterFactory.create(gson))
        .build()

    val userInterface: UserInterface = retrofit.create(UserInterface::class.java)
    val scheduleInterface: ScheduleInterface = retrofit.create(ScheduleInterface::class.java)
    val moduleInterface: ModuleInterface = retrofit.create(ModuleInterface::class.java)
    val meetingInterface: MeetingInterface = retrofit.create(MeetingInterface::class.java)
}