package com.example.elormov.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.elormov.R
import com.example.elormov.database.entities.User


class StudentListAdapter(
    items: List<User>,
    private val nameFilter: String,
    private val lastnameFilter: String,
    private val onStudentClick: (User) -> Unit
) : RecyclerView.Adapter<StudentListAdapter.HorarioViewHolder>() {

    private var filteredItems: List<User>

    init {
        filteredItems = filterByName(items)
    }

    class HorarioViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val texto: TextView = view.findViewById(R.id.txtCelda)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HorarioViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.studentlist_item, parent, false)
        return HorarioViewHolder(view)
    }

    override fun onBindViewHolder(holder: HorarioViewHolder, position: Int) {
        val user = filteredItems[position]
        holder.texto.text = "${user.fname} ${user.lname}"
        holder.texto.setOnClickListener {
            onStudentClick(user)
        }
    }

    override fun getItemCount(): Int = filteredItems.size

    private fun filterByName(users: List<User>): List<User> {
        val name = nameFilter.trim().lowercase()
        val lastname = lastnameFilter.trim().lowercase()

        return users.filter { user ->
            val fn = user.fname!!.trim().lowercase()
            val ln = user.lname!!.trim().lowercase()

            val nameMatches = name.isEmpty() || fn.startsWith(name)
            val lastnameMatches = lastname.isEmpty() || ln.startsWith(lastname)

            nameMatches && lastnameMatches
        }
    }
}