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
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.elormov.adapters.MeetingTimetableAdapter
import com.example.elormov.adapters.TimetableStudentAdapter
import com.example.elormov.client.RetrofitClient
import com.example.elormov.database.entities.Meeting
import com.example.elormov.database.entities.Module
import com.example.elormov.database.entities.Schedule
import com.example.elormov.preferences.SessionManager
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class TeacherStudentTimetable : AppCompatActivity() {
    val apiSchedule = RetrofitClient.scheduleInterface
    val apiModule = RetrofitClient.moduleInterface
    val apiMeeting = RetrofitClient.meetingInterface
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_teacher_student_timetable)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        if (SessionManager.getUser()!!.teacher == true) {
            val timetablerecycler = findViewById<RecyclerView>(R.id.timetablerecycler)
            timetablerecycler.layoutManager = GridLayoutManager(this, 6)
            filterTable(1)
            findViewById<Button>(R.id.weekfilterbutton).setOnClickListener {
                val weekText = findViewById<EditText>(R.id.weekfilter).text.toString()
                val week = weekText.toIntOrNull() ?: 1
                filterTable(week)
            }
        } else {
            val timetablerecycler = findViewById<RecyclerView>(R.id.timetablerecycler)
            timetablerecycler.layoutManager = GridLayoutManager(this, 6)
            filterStudentTable(1)
            findViewById<Button>(R.id.weekfilterbutton).setOnClickListener {
                val weekText = findViewById<EditText>(R.id.weekfilter).text.toString()
                val week = weekText.toIntOrNull() ?: 1
                filterStudentTable(week)
            }
        }
        findViewById< ImageButton>(R.id.back).setOnClickListener {
            startActivity(Intent(this, ProfileInfo::class.java))
            finish()
        }
    }

    private fun filterStudentTable(week: Int) {
        val timetablerecycler = findViewById<RecyclerView>(R.id.timetablerecycler)
        timetablerecycler.layoutManager = GridLayoutManager(this, 6)
        apiSchedule.getByStudentId(SessionManager.getUser()!!.id).enqueue(object : Callback<List<Schedule>> {
            override fun onResponse(
                call: Call<List<Schedule>?>,
                response: Response<List<Schedule>?>
            ) {
                if (response.isSuccessful) {
                    val allschedules = response.body()
                    if (!allschedules.isNullOrEmpty()) {
                        apiModule.getAll().enqueue(object : Callback<List<Module>> {
                            override fun onResponse(
                                call: Call<List<Module>?>,
                                response: Response<List<Module>?>
                            ) {
                                if(response.isSuccessful) {
                                    val allmodules = response.body()
                                    if (!allmodules.isNullOrEmpty()) {
                                        apiMeeting.getByStudentId(SessionManager.getUser()!!.id).enqueue(object : Callback<List<Meeting>>{
                                            override fun onResponse(
                                                call: Call<List<Meeting>?>,
                                                response: Response<List<Meeting>?>
                                            ) {
                                                if(response.isSuccessful){
                                                    val allmeetings = response.body()
                                                    if(!allmeetings.isNullOrEmpty()){
                                                        timetablerecycler.adapter =
                                                            TimetableStudentAdapter(allschedules, allmodules, allmeetings, week)
                                                    } else {
                                                        val meetings = allmeetings ?: emptyList()
                                                        timetablerecycler.adapter =
                                                            TimetableStudentAdapter(allschedules, allmodules, meetings, week)
                                                        Toast.makeText(this@TeacherStudentTimetable, "No hay reuniones",
                                                            Toast.LENGTH_SHORT).show()
                                                    }
                                                } else {
                                                    Toast.makeText(
                                                        this@TeacherStudentTimetable,
                                                        "Error GET: ${response.code()}",
                                                        Toast.LENGTH_SHORT
                                                    ).show()
                                                }
                                            }

                                            override fun onFailure(
                                                call: Call<List<Meeting>?>,
                                                t: Throwable
                                            ) {
                                                Toast.makeText(this@TeacherStudentTimetable, "Error en la red",
                                                    Toast.LENGTH_SHORT).show()
                                            }

                                        })

                                    } else {
                                        Toast.makeText(
                                            this@TeacherStudentTimetable, "No hay modulos",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                } else {
                                    Toast.makeText(
                                        this@TeacherStudentTimetable,
                                        "Error GET: ${response.code()}",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }

                            override fun onFailure(
                                call: Call<List<Module>?>,
                                t: Throwable
                            ) {
                                Toast.makeText(this@TeacherStudentTimetable, "Error en la red",
                                    Toast.LENGTH_SHORT).show()
                            }

                        })

                    } else {
                        Toast.makeText(
                            this@TeacherStudentTimetable,
                            "No hay horarios que mostrar",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                } else {
                    Toast.makeText(
                        this@TeacherStudentTimetable,
                        "Error GET: ${response.code()}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            override fun onFailure(
                call: Call<List<Schedule>?>,
                t: Throwable
            ) {
                Toast.makeText(this@TeacherStudentTimetable, "Error en la red", Toast.LENGTH_SHORT)
                    .show()
            }
        })
    }

    fun filterTable(week: Int) {
        val timetablerecycler = findViewById<RecyclerView>(R.id.timetablerecycler)
        timetablerecycler.layoutManager = GridLayoutManager(this, 6)
        apiSchedule.getAll().enqueue(object : Callback<List<Schedule>> {
            override fun onResponse(
                call: Call<List<Schedule>?>,
                response: Response<List<Schedule>?>
            ) {
                if (response.isSuccessful) {
                    val allschedules = response.body()
                    if (!allschedules.isNullOrEmpty()) {
                        apiModule.getAll().enqueue(object : Callback<List<Module>> {
                            override fun onResponse(
                                call: Call<List<Module>?>,
                                response: Response<List<Module>?>
                            ) {
                                if(response.isSuccessful) {
                                    val allmodules = response.body()
                                    if (!allmodules.isNullOrEmpty()) {
                                        apiMeeting.getAll().enqueue(object : Callback<List<Meeting>>{
                                            override fun onResponse(
                                                call: Call<List<Meeting>?>,
                                                response: Response<List<Meeting>?>
                                            ) {
                                                if(response.isSuccessful){
                                                    val allmeetings = response.body()
                                                    if(!allmeetings.isNullOrEmpty()){
                                                        timetablerecycler.adapter =
                                                            MeetingTimetableAdapter(allschedules, allmodules, allmeetings, week,SessionManager.getUser()!!.id){
                                                                    meeting->

                                                            }
                                                    } else {
                                                        val meetings = allmeetings ?: emptyList()
                                                        timetablerecycler.adapter =
                                                            MeetingTimetableAdapter(allschedules, allmodules, meetings, week, SessionManager.getUser()!!.id){
                                                                    meeting->

                                                            }
                                                        Toast.makeText(this@TeacherStudentTimetable, "No hay reuniones",
                                                            Toast.LENGTH_SHORT).show()
                                                    }
                                                } else {
                                                    Toast.makeText(
                                                        this@TeacherStudentTimetable,
                                                        "Error GET: ${response.code()}",
                                                        Toast.LENGTH_SHORT
                                                    ).show()
                                                }
                                            }

                                            override fun onFailure(
                                                call: Call<List<Meeting>?>,
                                                t: Throwable
                                            ) {
                                                Toast.makeText(this@TeacherStudentTimetable, "Error en la red",
                                                    Toast.LENGTH_SHORT).show()
                                            }

                                        })

                                    } else {
                                        Toast.makeText(
                                            this@TeacherStudentTimetable, "No hay modulos",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                } else {
                                    Toast.makeText(
                                        this@TeacherStudentTimetable,
                                        "Error GET: ${response.code()}",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }

                            override fun onFailure(
                                call: Call<List<Module>?>,
                                t: Throwable
                            ) {
                                Toast.makeText(this@TeacherStudentTimetable, "Error en la red",
                                    Toast.LENGTH_SHORT).show()
                            }

                        })

                    } else {
                        Toast.makeText(
                            this@TeacherStudentTimetable,
                            "No hay horarios que mostrar",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                } else {
                    Toast.makeText(
                        this@TeacherStudentTimetable,
                        "Error GET: ${response.code()}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            override fun onFailure(
                call: Call<List<Schedule>?>,
                t: Throwable
            ) {
                Toast.makeText(this@TeacherStudentTimetable, "Error en la red", Toast.LENGTH_SHORT)
                    .show()
            }
        })
    }
}