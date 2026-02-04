package com.example.elormov

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import android.util.Base64
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.elormov.adapters.SeeTimetableAdapter
import com.example.elormov.adapters.StudentListAdapter
import com.example.elormov.adapters.TimetableAdapter
import com.example.elormov.client.RetrofitClient
import com.example.elormov.database.entities.Meeting
import com.example.elormov.database.entities.Module
import com.example.elormov.database.entities.Schedule
import com.example.elormov.database.entities.User
import com.example.elormov.preferences.SessionManager
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class SeeTeacherStudent : AppCompatActivity() {
    val apiUser = RetrofitClient.userInterface
    val apiMeeting = RetrofitClient.meetingInterface
    val apiModule = RetrofitClient.moduleInterface
    val apiSchedule = RetrofitClient.scheduleInterface
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_see_teacher_student)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        showTeachersStudents()
        findViewById<Button>(R.id.buttonfilter).setOnClickListener {
            showTeachersStudents()
        }

        findViewById<ImageButton>(R.id.back).setOnClickListener {
            startActivity(Intent(this, ProfileInfo::class.java))
            finish()
        }
    }

    fun showTeachersStudents() {
        val nameFilter = findViewById<EditText>(R.id.filtername).text.toString()
        val lastnameFilter = findViewById<EditText>(R.id.filterlastname).text.toString()

        if (SessionManager.getUser()!!.teacher == true) {
            val studentlistRecycler = findViewById<RecyclerView>(R.id.studentlist)
            studentlistRecycler.layoutManager = LinearLayoutManager(this)

            apiUser.getStudentsByTeacherId(SessionManager.getUser()!!.id)
                .enqueue(object : Callback<List<User>> {
                    override fun onResponse(
                        call: Call<List<User>?>,
                        response: Response<List<User>?>
                    ) {
                        if (response.isSuccessful) {
                            val data = response.body()
                            if (!data.isNullOrEmpty()) {
                                studentlistRecycler.adapter = StudentListAdapter(
                                    data,
                                    nameFilter,
                                    lastnameFilter
                                ) { student ->
                                    val tvNombre =
                                        findViewById<TextView>(R.id.selectedstudentname)
                                    val tvApellido =
                                        findViewById<TextView>(R.id.selectedstudentsurname)
                                    val imgStudent =
                                        findViewById<ImageView>(R.id.studentimage)
                                    val imgStudentContainer =
                                        findViewById<CardView>(R.id.studentimagecontainer)

                                    tvNombre.text = student.fname
                                    tvApellido.text = student.lname
                                    tvNombre.visibility = View.VISIBLE
                                    tvApellido.visibility = View.VISIBLE

                                    if (!student.photoURL.isNullOrEmpty()) {
                                        val bitmap =
                                            base64ToBitmap(student.photoURL!!)
                                        if (bitmap != null) {
                                            imgStudent.setImageBitmap(bitmap)
                                            imgStudent.visibility = View.VISIBLE
                                            imgStudentContainer.visibility = View.VISIBLE
                                        } else {
                                            imgStudent.visibility = View.GONE
                                        }
                                    } else {
                                        imgStudent.visibility = View.GONE
                                    }

                                }

                            } else {
                                Toast.makeText(
                                    this@SeeTeacherStudent, "No tiene ningun estudiante",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        } else {
                            Toast.makeText(
                                this@SeeTeacherStudent, "Error GET: ${response.code()}",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }

                    override fun onFailure(
                        call: Call<List<User>?>,
                        t: Throwable
                    ) {
                        Toast.makeText(
                            this@SeeTeacherStudent, "Error en la red",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                })

        } else {
            val teacherlistRecycler = findViewById<RecyclerView>(R.id.studentlist)
            teacherlistRecycler.layoutManager = LinearLayoutManager(this)

            apiUser.getAllTeachers().enqueue(object : Callback<List<User>> {
                override fun onResponse(
                    call: Call<List<User>?>,
                    response: Response<List<User>?>
                ) {
                    if (response.isSuccessful) {
                        val data = response.body()
                        if (!data.isNullOrEmpty()) {
                            teacherlistRecycler.adapter = StudentListAdapter(
                                data,
                                nameFilter,
                                lastnameFilter
                            ) { teacher ->
                                val timetablerecycler =
                                    findViewById<RecyclerView>(R.id.teachertimetable)
                                timetablerecycler.layoutManager =
                                    GridLayoutManager(this@SeeTeacherStudent, 6)
                                filterTable(1, teacher.id)
                            }

                        } else {
                            Toast.makeText(
                                this@SeeTeacherStudent, "No tiene ningun profesor",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    } else {
                        Toast.makeText(
                            this@SeeTeacherStudent, "Error GET: ${response.code()}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                override fun onFailure(
                    call: Call<List<User>?>,
                    t: Throwable
                ) {
                    Toast.makeText(
                        this@SeeTeacherStudent, "Error en la red",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
        }
    }

    fun base64ToBitmap(base64: String): Bitmap? {
        return try {
            val cleanBase64 = base64
                .replace("\n", "")
                .replace("\r", "")
                .substringAfter(",")

            val bytes = Base64.decode(cleanBase64, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun filterTable(week: Int, id: Long) {
        val timetablerecycler = findViewById<RecyclerView>(R.id.teachertimetable)
        val timetablerecyclerContainer = findViewById<CardView>(R.id.teachertimetablecontainer)
        timetablerecycler.visibility = View.VISIBLE
        timetablerecyclerContainer.visibility = View.VISIBLE
        timetablerecycler.layoutManager = GridLayoutManager(this, 6)
        apiSchedule.getAll().enqueue(object : Callback<List<Schedule>> {
            override fun onResponse(
                call: Call<List<Schedule>?>,
                response: Response<List<Schedule>?>
            ) {
                if (response.isSuccessful) {
                    val allschedules = response.body()
                    if (!allschedules.isNullOrEmpty()) {
                        val schedulesFiltered = allschedules.filter { it.teacherId == id }
                        apiModule.getAll().enqueue(object : Callback<List<Module>> {
                            override fun onResponse(
                                call: Call<List<Module>?>,
                                response: Response<List<Module>?>
                            ) {
                                if (response.isSuccessful) {
                                    val allmodules = response.body()
                                    if (!allmodules.isNullOrEmpty()) {
                                        apiMeeting.getAll()
                                            .enqueue(object : Callback<List<Meeting>> {
                                                override fun onResponse(
                                                    call: Call<List<Meeting>?>,
                                                    response: Response<List<Meeting>?>
                                                ) {
                                                    if (response.isSuccessful) {
                                                        val allmeetings = response.body()
                                                        if (!allmeetings.isNullOrEmpty()) {
                                                            timetablerecycler.adapter =
                                                                SeeTimetableAdapter(
                                                                    id,
                                                                    schedulesFiltered,
                                                                    allmodules,
                                                                    allmeetings,
                                                                    week
                                                                )
                                                        } else {
                                                            val meetings =
                                                                allmeetings ?: emptyList()
                                                            timetablerecycler.adapter =
                                                                TimetableAdapter(
                                                                    allschedules,
                                                                    allmodules,
                                                                    meetings,
                                                                    week
                                                                )
                                                            Toast.makeText(
                                                                this@SeeTeacherStudent,
                                                                "No hay reuniones",
                                                                Toast.LENGTH_SHORT
                                                            ).show()
                                                        }
                                                    } else {
                                                        Toast.makeText(
                                                            this@SeeTeacherStudent,
                                                            "Error GET: ${response.code()}",
                                                            Toast.LENGTH_SHORT
                                                        ).show()
                                                    }
                                                }

                                                override fun onFailure(
                                                    call: Call<List<Meeting>?>,
                                                    t: Throwable
                                                ) {
                                                    Toast.makeText(
                                                        this@SeeTeacherStudent, "Error en la red",
                                                        Toast.LENGTH_SHORT
                                                    ).show()
                                                }

                                            })

                                    } else {
                                        Toast.makeText(
                                            this@SeeTeacherStudent, "No hay modulos",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                } else {
                                    Toast.makeText(
                                        this@SeeTeacherStudent,
                                        "Error GET: ${response.code()}",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }

                            override fun onFailure(
                                call: Call<List<Module>?>,
                                t: Throwable
                            ) {
                                Toast.makeText(
                                    this@SeeTeacherStudent, "Error en la red",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }

                        })

                    } else {
                        Toast.makeText(
                            this@SeeTeacherStudent,
                            "No hay horarios que mostrar",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                } else {
                    Toast.makeText(
                        this@SeeTeacherStudent,
                        "Error GET: ${response.code()}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            override fun onFailure(
                call: Call<List<Schedule>?>,
                t: Throwable
            ) {
                Toast.makeText(this@SeeTeacherStudent, "Error en la red", Toast.LENGTH_SHORT)
                    .show()
            }
        })
    }

}