package com.example.elormov.endpoint

import com.example.elormov.database.entities.User
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Path

interface UserInterface {
    @GET("/user/find/{id}")
    fun getUserById(@Path("id") id: Long): Call<User>

    @GET("/user/login/{name}/{hashpass}")
    fun getUserLogin(
        @Path("name") name: String,
        @Path("hashpass") hashpass: String
    ): Call<User>

    @GET("/user/teacher/{id}")
    fun getStudentsByTeacherId(@Path("id") id: Long): Call<List<User>>

    @GET("/user/teachers")
    fun getAllTeachers(): Call<List<User>>

    @PUT("/user/update/photo")
    fun updatePhoto(@Body user: User): Call<Void>

    @PUT("/user/update/pass/{email}")
    fun updatePass(@Path("email") email: String): Call<Void>

}