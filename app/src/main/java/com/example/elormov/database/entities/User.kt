package com.example.elormov.database.entities

import java.util.Date

class User(
    var id: Long,
    var teacher: Boolean?,
    var passwordHash: Long,
    var email: String?,
    var login: String?,
    var fname: String?,
    var lname: String?,
    var dni: String?,
    var address: String?,
    var phone1: String?,
    var phone2: String?,
    var userType: Long?,
    var photoURL: String?,
    var creationdate: Date?,
    var updateDate: Date?
)