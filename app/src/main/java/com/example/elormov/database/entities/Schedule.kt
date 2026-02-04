package com.example.elormov.database.entities

import java.util.Date

class Schedule(
    var id: Long,
    var week: Int?,
    var day: Int?,
    var hour: Int?,
    var teacherId: Long,
    var moduleId: Int?,
    var classRoom: String?,
    var observations: String?,
    var creationDate: Date?,
    var updateDate: Date?
)