package com.example.elormov.database.roomdatabase

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.elormov.database.roomdatabase.roomEntities.UserRoom
@Dao
interface UserDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserRoom)
    @Query("SELECT * FROM users LIMIT 1")
    suspend fun getUser(): UserRoom?
    @Query("DELETE FROM users")
    suspend fun deleteAllUsers()
}