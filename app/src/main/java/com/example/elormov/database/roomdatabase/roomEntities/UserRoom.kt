package com.example.elormov.database.roomdatabase.roomEntities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
class UserRoom (
    @PrimaryKey
    val id: Long,
    val login: String?,
    val password: String?
)