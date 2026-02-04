package com.example.elormov

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.elormov.adapters.MeetingStudentTimetableAdapter
import com.example.elormov.adapters.MeetingTimetableAdapter
import com.example.elormov.client.RetrofitClient
import com.example.elormov.database.entities.Meeting
import com.example.elormov.database.entities.Module
import com.example.elormov.database.entities.Schedule
import com.example.elormov.json.CentroResponse
import com.example.elormov.preferences.SessionManager
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.google.gson.Gson
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class SeeMeetings : AppCompatActivity(), OnMapReadyCallback {
    val apiSchedule = RetrofitClient.scheduleInterface
    val apiModule = RetrofitClient.moduleInterface
    val apiMeeting = RetrofitClient.meetingInterface
    private lateinit var schoolMap: GoogleMap

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_see_meetings)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.mapFragment) as SupportMapFragment
        mapFragment.getMapAsync(this)
        if (SessionManager.getUser()!!.teacher == true) {
            filterTable(1)
            findViewById<Button>(R.id.weekfilterbuttonmeetings).setOnClickListener {
                val weekText = findViewById<EditText>(R.id.weekfiltermeetings).text.toString()
                val week = weekText.toIntOrNull() ?: 1
                filterTable(week)
            }
        } else {
            filterStudentTable(1)
            findViewById<Button>(R.id.weekfilterbuttonmeetings).setOnClickListener {
                val weekText = findViewById<EditText>(R.id.weekfiltermeetings).text.toString()
                val week = weekText.toIntOrNull() ?: 1
                filterStudentTable(week)
            }
        }

        findViewById<ImageButton>(R.id.createmeeting).setOnClickListener {
            startActivity(Intent(this, CreateMeeting::class.java))
        }
        findViewById<ImageButton>(R.id.back).setOnClickListener {
            startActivity(Intent(this, ProfileInfo::class.java))
        }


    }

    private fun filterStudentTable(week: Int) {
        val userId = SessionManager.getUser()!!.id
        val timetablerecycler = findViewById<RecyclerView>(R.id.meetingrecycler)
        timetablerecycler.layoutManager = GridLayoutManager(this, 6)
        apiSchedule.getByStudentId(SessionManager.getUser()!!.id)
            .enqueue(object : Callback<List<Schedule>> {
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
                                    if (response.isSuccessful) {
                                        val allmodules = response.body()
                                        if (!allmodules.isNullOrEmpty()) {
                                            apiMeeting.getByStudentId(SessionManager.getUser()!!.id)
                                                .enqueue(object : Callback<List<Meeting>> {
                                                    override fun onResponse(
                                                        call: Call<List<Meeting>?>,
                                                        response: Response<List<Meeting>?>
                                                    ) {
                                                        if (response.isSuccessful) {
                                                            val allmeetings = response.body()
                                                            val meetingtitle =
                                                                findViewById<TextView>(R.id.titletextview)
                                                            val meetingsubject =
                                                                findViewById<TextView>(R.id.subject)

                                                            if (!allmeetings.isNullOrEmpty()) {
                                                                timetablerecycler.adapter =
                                                                    MeetingStudentTimetableAdapter(
                                                                        allschedules,
                                                                        allmodules,
                                                                        allmeetings,
                                                                        week,
                                                                        userId
                                                                    ) { meeting ->
                                                                        val json =
                                                                            assets.open("EuskadiLatLon.json")
                                                                                .bufferedReader()
                                                                                .use { it.readText() }
                                                                        val centrosResponse =
                                                                            Gson().fromJson(
                                                                                json,
                                                                                CentroResponse::class.java
                                                                            )
                                                                        val items =
                                                                            centrosResponse.CENTROS
                                                                        val item =
                                                                            items.find { it.CCEN.toLong() == meeting.schoolId!!.toLong() }
                                                                        item?.let {
                                                                            val lon = it.LATITUD
                                                                            val lat =
                                                                                it.LONGITUD   //El Json tiene los parametros invertidos
                                                                            val position =
                                                                                LatLng(lat, lon)

                                                                            schoolMap.clear()
                                                                            schoolMap.addMarker(
                                                                                MarkerOptions()
                                                                                    .position(
                                                                                        position
                                                                                    )
                                                                                    .title(meeting.title)
                                                                            )
                                                                            schoolMap.animateCamera(
                                                                                CameraUpdateFactory.newLatLngZoom(
                                                                                    position,
                                                                                    16f
                                                                                )
                                                                            )

                                                                            findViewById<CardView>(R.id.cardViewMap).visibility =
                                                                                View.VISIBLE
                                                                        }
                                                                        meetingtitle.text =
                                                                            meeting.title
                                                                        meetingsubject.text =
                                                                            meeting.subject
                                                                        meetingtitle.visibility =
                                                                            View.VISIBLE
                                                                        meetingsubject.visibility =
                                                                            View.VISIBLE


                                                                    }
                                                            } else {
                                                                val meetings =
                                                                    allmeetings ?: emptyList()
                                                                timetablerecycler.adapter =
                                                                    MeetingStudentTimetableAdapter(
                                                                        allschedules,
                                                                        allmodules,
                                                                        meetings,
                                                                        week,
                                                                        userId
                                                                    ) { meeting ->
                                                                        val json =
                                                                            assets.open("EuskadiLatLon.json")
                                                                                .bufferedReader()
                                                                                .use { it.readText() }
                                                                        val centrosResponse =
                                                                            Gson().fromJson(
                                                                                json,
                                                                                CentroResponse::class.java
                                                                            )
                                                                        val items =
                                                                            centrosResponse.CENTROS
                                                                        val item =
                                                                            items.find { it.CCEN.toLong() == meeting.schoolId!!.toLong() }
                                                                        item?.let {
                                                                            val lon = it.LATITUD
                                                                            val lat = it.LONGITUD
                                                                            val position =
                                                                                LatLng(lat, lon)

                                                                            schoolMap.clear()
                                                                            schoolMap.addMarker(
                                                                                MarkerOptions()
                                                                                    .position(
                                                                                        position
                                                                                    )
                                                                                    .title(meeting.title)
                                                                            )
                                                                            schoolMap.animateCamera(
                                                                                CameraUpdateFactory.newLatLngZoom(
                                                                                    position,
                                                                                    16f
                                                                                )
                                                                            )

                                                                            findViewById<CardView>(R.id.cardViewMap).visibility =
                                                                                View.VISIBLE
                                                                        }
                                                                        meetingtitle.text =
                                                                            meeting.title
                                                                        meetingsubject.text =
                                                                            meeting.subject
                                                                        meetingtitle.visibility =
                                                                            View.VISIBLE
                                                                        meetingsubject.visibility =
                                                                            View.VISIBLE
                                                                    }
                                                                Toast.makeText(
                                                                    this@SeeMeetings,
                                                                    "No hay reuniones",
                                                                    Toast.LENGTH_SHORT
                                                                ).show()
                                                            }
                                                        } else {
                                                            Toast.makeText(
                                                                this@SeeMeetings,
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
                                                            this@SeeMeetings, "Error en la red",
                                                            Toast.LENGTH_SHORT
                                                        ).show()
                                                    }

                                                })

                                        } else {
                                            Toast.makeText(
                                                this@SeeMeetings, "No hay modulos",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    } else {
                                        Toast.makeText(
                                            this@SeeMeetings,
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
                                        this@SeeMeetings, "Error en la red",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }

                            })

                        } else {
                            Toast.makeText(
                                this@SeeMeetings,
                                "No hay horarios que mostrar",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    } else {
                        Toast.makeText(
                            this@SeeMeetings,
                            "Error GET: ${response.code()}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                override fun onFailure(
                    call: Call<List<Schedule>?>,
                    t: Throwable
                ) {
                    Toast.makeText(this@SeeMeetings, "Error en la red", Toast.LENGTH_SHORT)
                        .show()
                }
            })
    }

    fun filterTable(week: Int) {
        val userId = SessionManager.getUser()!!.id
        val timetablerecycler = findViewById<RecyclerView>(R.id.meetingrecycler)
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
                                                        val meetingtitle =
                                                            findViewById<TextView>(R.id.titletextview)
                                                        val meetingsubject =
                                                            findViewById<TextView>(R.id.subject)
                                                        val allmeetings = response.body()
                                                        if (!allmeetings.isNullOrEmpty()) {
                                                            timetablerecycler.adapter =
                                                                MeetingTimetableAdapter(
                                                                    allschedules,
                                                                    allmodules,
                                                                    allmeetings,
                                                                    week,
                                                                    userId
                                                                ) { meeting ->
                                                                    val json =
                                                                        assets.open("EuskadiLatLon.json")
                                                                            .bufferedReader()
                                                                            .use { it.readText() }
                                                                    val centrosResponse =
                                                                        Gson().fromJson(
                                                                            json,
                                                                            CentroResponse::class.java
                                                                        )
                                                                    val items =
                                                                        centrosResponse.CENTROS
                                                                    val item =
                                                                        items.find { it.CCEN.toLong() == meeting.schoolId!!.toLong() }
                                                                    item?.let {
                                                                        val lon = it.LATITUD
                                                                        val lat = it.LONGITUD
                                                                        val position =
                                                                            LatLng(lat, lon)

                                                                        schoolMap.clear()
                                                                        schoolMap.addMarker(
                                                                            MarkerOptions()
                                                                                .position(position)
                                                                                .title(meeting.title)
                                                                        )
                                                                        schoolMap.animateCamera(
                                                                            CameraUpdateFactory.newLatLngZoom(
                                                                                position,
                                                                                16f
                                                                            )
                                                                        )
                                                                        findViewById<CardView>(R.id.cardViewMap).visibility =
                                                                            View.VISIBLE
                                                                    }
                                                                    meetingtitle.text =
                                                                        meeting.title
                                                                    meetingsubject.text =
                                                                        meeting.subject
                                                                    meetingtitle.visibility =
                                                                        View.VISIBLE
                                                                    meetingsubject.visibility =
                                                                        View.VISIBLE

                                                                    val statebutton: Button =
                                                                        findViewById(R.id.changestate)
                                                                    if (SessionManager.getUser()!!.teacher == true) {
                                                                        statebutton.visibility =
                                                                            View.VISIBLE
                                                                        statebutton.setOnClickListener {
                                                                            AlertDialog.Builder(this@SeeMeetings)
                                                                                .setTitle("Estado de la reunion")
                                                                                .setMessage("¿A que estado quieres cambiar la reunion?")
                                                                                .setNeutralButton("Pendiente") { dialog, which ->
                                                                                    updateMeetingState(
                                                                                        0,
                                                                                        meeting
                                                                                    )
                                                                                }
                                                                                .setPositiveButton("Aceptar") { dialog, which ->
                                                                                    updateMeetingState(
                                                                                        1,
                                                                                        meeting
                                                                                    )
                                                                                }
                                                                                .setNegativeButton("Rechazar") { dialog, which ->
                                                                                    updateMeetingState(
                                                                                        2,
                                                                                        meeting
                                                                                    )
                                                                                }
                                                                                .show()
                                                                        }
                                                                    } else {
                                                                        statebutton.visibility =
                                                                            View.INVISIBLE
                                                                    }
                                                                }
                                                        } else {
                                                            val meetings =
                                                                allmeetings ?: emptyList()
                                                            timetablerecycler.adapter =
                                                                MeetingTimetableAdapter(
                                                                    allschedules,
                                                                    allmodules,
                                                                    meetings,
                                                                    week,
                                                                    userId
                                                                ) { meeting ->
                                                                    val json =
                                                                        assets.open("EuskadiLatLon.json")
                                                                            .bufferedReader()
                                                                            .use { it.readText() }
                                                                    val centrosResponse =
                                                                        Gson().fromJson(
                                                                            json,
                                                                            CentroResponse::class.java
                                                                        )
                                                                    val items =
                                                                        centrosResponse.CENTROS
                                                                    val item =
                                                                        items.find { it.CCEN.toLong() == meeting.schoolId!!.toLong() }
                                                                    item?.let {
                                                                        val lon = it.LATITUD
                                                                        val lat = it.LONGITUD
                                                                        val position =
                                                                            LatLng(lat, lon)

                                                                        schoolMap.clear()
                                                                        schoolMap.addMarker(
                                                                            MarkerOptions()
                                                                                .position(position)
                                                                                .title(meeting.title)
                                                                        )
                                                                        schoolMap.animateCamera(
                                                                            CameraUpdateFactory.newLatLngZoom(
                                                                                position,
                                                                                16f
                                                                            )
                                                                        )
                                                                        findViewById<CardView>(R.id.cardViewMap).visibility =
                                                                            View.VISIBLE
                                                                    }
                                                                    meetingtitle.text =
                                                                        meeting.title
                                                                    meetingsubject.text =
                                                                        meeting.subject
                                                                    meetingtitle.visibility =
                                                                        View.VISIBLE
                                                                    meetingsubject.visibility =
                                                                        View.VISIBLE
                                                                }
                                                            Toast.makeText(
                                                                this@SeeMeetings,
                                                                "No hay reuniones",
                                                                Toast.LENGTH_SHORT
                                                            ).show()
                                                        }
                                                    } else {
                                                        Toast.makeText(
                                                            this@SeeMeetings,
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
                                                        this@SeeMeetings, "Error en la red",
                                                        Toast.LENGTH_SHORT
                                                    ).show()
                                                }

                                            })

                                    } else {
                                        Toast.makeText(
                                            this@SeeMeetings, "No hay modulos",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                } else {
                                    Toast.makeText(
                                        this@SeeMeetings,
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
                                    this@SeeMeetings, "Error en la red",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }

                        })

                    } else {
                        Toast.makeText(
                            this@SeeMeetings,
                            "No hay horarios que mostrar",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                } else {
                    Toast.makeText(
                        this@SeeMeetings,
                        "Error GET: ${response.code()}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            override fun onFailure(
                call: Call<List<Schedule>?>,
                t: Throwable
            ) {
                Toast.makeText(this@SeeMeetings, "Error en la red", Toast.LENGTH_SHORT)
                    .show()
            }
        })
    }

    override fun onMapReady(p0: GoogleMap) {
        schoolMap = p0

        val defaultPosition = LatLng(
            43.28373304443252,
            -2.964892584792879
        )
        schoolMap.addMarker(
            MarkerOptions()
                .position(defaultPosition)
                .title("Ubicación por defecto")
        )

        schoolMap.moveCamera(
            CameraUpdateFactory.newLatLngZoom(defaultPosition, 14f)
        )
    }

    fun updateMeetingState(meetingState: Int, meeting: Meeting) {
        meeting.state = meetingState
        apiMeeting.updateMeeting(meeting).enqueue(object : Callback<Void> {
            override fun onResponse(
                call: Call<Void?>,
                response: Response<Void?>
            ) {
                if (response.isSuccessful) {
                    Toast.makeText(
                        this@SeeMeetings,
                        "Reunion actualizada correctamente",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    Toast.makeText(
                        this@SeeMeetings,
                        "La reunion no se ha actulizado",
                        Toast.LENGTH_SHORT
                    ).show()
                }
                recreate()
            }

            override fun onFailure(call: Call<Void?>, t: Throwable) {
                Toast.makeText(this@SeeMeetings, "Error en la red", Toast.LENGTH_SHORT).show()
            }

        })
    }
}