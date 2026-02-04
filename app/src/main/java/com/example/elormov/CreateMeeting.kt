package com.example.elormov

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.elormov.client.RetrofitClient
import com.example.elormov.database.entities.Meeting
import com.example.elormov.preferences.SessionManager
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.Date

class CreateMeeting : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_create_meeting)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        SessionManager.init(this)
        val apiMeeting = RetrofitClient.meetingInterface
        findViewById<ImageButton>(R.id.back).setOnClickListener {
            startActivity(Intent(this, SeeMeetings::class.java))
        }
        if (SessionManager.getUser()!!.teacher == true) {
            findViewById<EditText>(R.id.teacherid).setText(SessionManager.getUser()!!.id.toString())
        } else {
            findViewById<EditText>(R.id.studentid).setText(SessionManager.getUser()!!.id.toString())
        }
        findViewById<Button>(R.id.createbutton).setOnClickListener {
            val classroom = findViewById<EditText>(R.id.classroom).text.toString()
            val day = findViewById<EditText>(R.id.day).text.toString()
            val hour = findViewById<EditText>(R.id.hour).text.toString()
            val title = findViewById<EditText>(R.id.titlenewmeeting).text.toString()
            val subject = findViewById<EditText>(R.id.subjectnewmeeting).text.toString()
            val week = findViewById<EditText>(R.id.week).text.toString()
            val schoolid = findViewById<EditText>(R.id.schoolid).text.toString()
            val studentid = findViewById<EditText>(R.id.studentid).text.toString()
            val teacherid = findViewById<EditText>(R.id.teacherid).text.toString()
            if (!classroom.isEmpty() && !day.isEmpty() && !hour.isEmpty() && !title.isEmpty() && !subject.isEmpty()
                && !schoolid.isEmpty() && !studentid.isEmpty() && !teacherid.isEmpty() && hour.toInt() >= 1 && hour.toInt() <= 6
                && day.toInt() > 0 && !week.isEmpty() && week.toInt() >= 1 && week.toInt() <= 52
            ) {
                val newmeeting = Meeting(
                    id = null,
                    state = 0,
                    teacherId = teacherid.toLong(),
                    studentId = studentid.toLong(),
                    schoolId = schoolid,
                    title = title,
                    subject = subject,
                    classRoom = classroom,
                    day = day.toInt(),
                    week = week.toInt(),
                    hour = hour.toInt(),
                    creationDate = Date(),
                    updateDate = Date(),
                )
                apiMeeting.insertMeeting(newmeeting).enqueue(object : Callback<Void> {
                    override fun onResponse(
                        call: Call<Void?>,
                        response: Response<Void?>
                    ) {
                        if (response.isSuccessful) {
                            Toast.makeText(
                                this@CreateMeeting,
                                "Reunion añadida",
                                Toast.LENGTH_SHORT
                            ).show()
                        } else {
                            Toast.makeText(
                                this@CreateMeeting,
                                "La reunion no se añadio",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }

                    override fun onFailure(
                        call: Call<Void?>,
                        t: Throwable
                    ) {
                        Toast.makeText(this@CreateMeeting, "Error en la red", Toast.LENGTH_SHORT)
                            .show()
                    }
                })
            } else {
                Toast.makeText(this, "Alguno de los campos es incorrecto", Toast.LENGTH_SHORT)
                    .show()
            }
        }
    }
}