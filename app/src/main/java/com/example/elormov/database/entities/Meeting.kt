package com.example.elormov.database.entities

import java.util.Date

class Meeting(
    var id: Long?,
    var state: Int?,
    var teacherId: Long,
    var studentId: Long,
    var schoolId: String?,
    var title: String?,
    var subject: String?,
    var classRoom: String?,
    var day: Int?,
    var week: Int?,
    var hour: Int?,
    var creationDate: Date,
    var updateDate: Date
)