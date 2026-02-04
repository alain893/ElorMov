package com.example.elormov.adapters

import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.elormov.R
import com.example.elormov.database.entities.Meeting
import com.example.elormov.database.entities.Module
import com.example.elormov.database.entities.Schedule
import com.example.elormov.preferences.SessionManager

class TimetableAdapter(
    schedules: List<Schedule>,
    modules: List<Module>,
    meetings: List<Meeting>,
    weekday: Int,
) :
    RecyclerView.Adapter<TimetableAdapter.HorarioViewHolder>() {

    class HorarioViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val texto: TextView = view.findViewById(R.id.txtCelda)
    }

    private val monday = mutableListOf<Schedule>()
    private val tuesday = mutableListOf<Schedule>()
    private val wednesday = mutableListOf<Schedule>()
    private val thursday = mutableListOf<Schedule>()
    private val friday = mutableListOf<Schedule>()
    private val data = mutableListOf<String>()
    val moduleNameMap: Map<Int, String> =
        modules.associate { it.id.toInt() to (it.name ?: "") }

    init {

        val currentUser = SessionManager.getUser()

        val meetingsFiltered = meetings.filter { m ->
            currentUser != null &&
                    m.teacherId == currentUser.id &&
                    m.day != null &&
                    m.week == weekday
        }
        val mondayMeetings = mutableListOf<Meeting>()
        val tuesdayMeetings = mutableListOf<Meeting>()
        val wednesdayMeetings = mutableListOf<Meeting>()
        val thursdayMeetings = mutableListOf<Meeting>()
        val fridayMeetings = mutableListOf<Meeting>()

        meetingsFiltered.forEach { m ->
            val dayOfWeek = m.day!!
            val tableHour = (m.hour ?: return@forEach)

            if (tableHour !in 1..6) return@forEach
            when (dayOfWeek) {
                1 -> mondayMeetings.add(m)
                2 -> tuesdayMeetings.add(m)
                3 -> wednesdayMeetings.add(m)
                4 -> thursdayMeetings.add(m)
                5 -> fridayMeetings.add(m)
            }
        }

        Log.d("TimetableAdapter", "CurrentUser = $currentUser")
        val filtered = schedules.filter { s ->
            currentUser != null && s.teacherId == currentUser.id
        }
        filtered.forEach { s ->
            when (s.day) {
                1 -> monday.add(s)
                2 -> tuesday.add(s)
                3 -> wednesday.add(s)
                4 -> thursday.add(s)
                5 -> friday.add(s)
            }
        }
        Log.d("TimetableAdapter", "Filtered size = ${filtered.size}")

        data.addAll(listOf(
            "", "L", "M", "X", "J", "V"))

        val hours = listOf("9:00", "10:00", "11:00", "12:00", "13:00", "14:00")

        for ((index, hour) in hours.withIndex()) {
            val currentHour = index + 1
            data.add(hour)

            data.add(getCellText(monday, mondayMeetings, currentHour))
            data.add(getCellText(tuesday, tuesdayMeetings, currentHour))
            data.add(getCellText(wednesday, wednesdayMeetings, currentHour))
            data.add(getCellText(thursday, thursdayMeetings, currentHour))
            data.add(getCellText(friday, fridayMeetings, currentHour))
        }

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HorarioViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.timetable_item, parent, false)
        return HorarioViewHolder(view)
    }

    override fun onBindViewHolder(holder: HorarioViewHolder, position: Int) {
        holder.texto.text = data[position]
        val text = data[position]
        val hasMeeting = text.contains("Reunión")
        val hasOther = text.replace("Reunión", "").trim().isNotEmpty()

        if (hasMeeting && hasOther) {
            holder.itemView.setBackgroundResource(R.color.grey_background)
        } else {
            holder.itemView.setBackgroundResource(android.R.color.transparent)
        }
    }

    override fun getItemCount(): Int = data.size

    private fun getCellText(
        schedules: List<Schedule>,
        meetings: List<Meeting>,
        hour: Int
    ): String {

        val meeting = meetings.find { (it.hour ?: 0) == hour }
        val schedule = schedules.find { it.hour == hour }

        val moduleText = if (schedule != null) {
            val moduleId = schedule.moduleId ?: return ""
            moduleNameMap[moduleId] ?: ""
        } else {
            ""
        }

        return if (meeting != null && moduleText.isNotEmpty()) {
            "Reunión\n${meeting.title ?: ""}\n$moduleText"
        } else if (meeting != null) {
            "Reunión\n${meeting.title ?: ""}"
        } else {
            moduleText
        }
    }


}

