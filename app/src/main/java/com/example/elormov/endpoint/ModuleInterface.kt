package com.example.elormov.endpoint

import com.example.elormov.database.entities.Module
import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Path

interface ModuleInterface {
    @GET("/modules")
    fun getAll(): Call<List<Module>>
}