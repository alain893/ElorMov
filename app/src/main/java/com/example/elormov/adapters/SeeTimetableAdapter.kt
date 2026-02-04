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

class SeeTimetableAdapter(
    private val teacherId: Long,
    schedules: List<Schedule>,
    modules: List<Module>,
    meetings: List<Meeting>,
    private val weekday: Int
) : RecyclerView.Adapter<SeeTimetableAdapter.CellViewHolder>() {

    class CellViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val txt: TextView = view.findViewById(R.id.txtCelda)
    }

    private val moduleNameMap = modules.associate { it.id.toInt() to (it.name ?: "") }
    private val data = mutableListOf<Cell>()

    init {
        val meetingsFiltered = meetings.filter { m ->
            m.teacherId == teacherId &&
                    m.day != null &&
                    m.week == weekday
        }

        val schedulesFiltered = schedules.filter { s ->
            s.teacherId == teacherId
        }

        data.addAll(
            listOf(
                Cell(""),
                Cell("L"),
                Cell("M"),
                Cell("X"),
                Cell("J"),
                Cell("V")
            )
        )

        val hours = listOf("9:00", "10:00", "11:00", "12:00", "13:00", "14:00")

        for (h in 1..6) {
            data.add(Cell(hours[h - 1]))

            for (day in 1..5) {
                data.add(getCellText(schedulesFiltered, meetingsFiltered, day, h))
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CellViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.timetable_item, parent, false)
        return CellViewHolder(view)
    }

    override fun onBindViewHolder(holder: CellViewHolder, position: Int) {
        val cell = data[position]
        holder.txt.text = cell.text
        
        val meeting = cell.meeting

        if (meeting != null) {
            val hasModule = cell.text.lines().size > 2
            Log.d("MEETING", "id=${meeting.id} state=${meeting.state}")

            if (hasModule) {
                holder.itemView.setBackgroundResource(R.color.grey_background)
            } else {
                when (meeting.state) {
                    0 -> holder.itemView.setBackgroundResource(R.color.warning)
                    1 -> holder.itemView.setBackgroundResource(R.color.success)
                    2 -> holder.itemView.setBackgroundResource(R.color.error)
                    else -> holder.itemView.setBackgroundResource(android.R.color.transparent)
                }
            }
        } else {
            holder.itemView.setBackgroundResource(android.R.color.transparent)
        }

    }

    override fun getItemCount(): Int = data.size

    private fun getCellText(
        schedules: List<Schedule>,
        meetings: List<Meeting>,
        day: Int,
        hour: Int
    ): Cell {

        val meeting = meetings.find { m ->
            ((m.day!! - 1) % 5) + 1 == day && (m.hour ?: 0) == hour
        }

        val schedule = schedules.find { s -> s.day == day && s.hour == hour }

        val moduleText = schedule?.moduleId?.let { moduleNameMap[it] } ?: ""

        val text = when {
            meeting != null && moduleText.isNotEmpty() -> "Reunión\n${meeting.title ?: ""}\n$moduleText"
            meeting != null -> "Reunión\n${meeting.title ?: ""}"
            moduleText.isNotEmpty() -> moduleText
            else -> ""
        }

        return Cell(text, meeting)
    }

}
