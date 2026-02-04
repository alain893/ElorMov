package com.example.elormov

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Bundle
import android.util.Base64
import android.util.Log
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.elormov.client.RetrofitClient
import com.example.elormov.database.entities.User
import com.example.elormov.preferences.LanguageManager
import com.example.elormov.preferences.SessionManager
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.ByteArrayOutputStream
import java.util.Locale


class ProfileInfo : AppCompatActivity() {

    private val cameraPermissionCode = 100
    private lateinit var takeFullPictureLauncher: ActivityResultLauncher<Void?>

    override fun onCreate(savedInstanceState: Bundle?) {
        val lang = LanguageManager.getLanguage(this)
        setLocaleWithoutRestart(lang)
        super.onCreate(savedInstanceState)

        SessionManager.init(this)

        enableEdgeToEdge()
        setContentView(R.layout.activity_profile_info)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val dotsButton = findViewById<ImageButton>(R.id.back)
        dotsButton.setOnClickListener {
            val popupMenu = androidx.appcompat.widget.PopupMenu(this, dotsButton)
            popupMenu.menuInflater.inflate(R.menu.profile_options_menu, popupMenu.menu)

            val user = SessionManager.getUser()!!

            val consultar = popupMenu.menu.findItem(R.id.consult)
            if (user.teacher == true) {
                consultar.title = getString(R.string.seestudents)
            } else {
                consultar.title = getString(R.string.seeteachers)
            }

            popupMenu.setOnMenuItemClickListener { item ->
                when (item.itemId) {
                    R.id.main_page -> {
                        startActivity(Intent(this, TeacherStudentTimetable::class.java))
                        true
                    }

                    R.id.consult -> {
                        startActivity(Intent(this, SeeTeacherStudent::class.java))
                        true
                    }

                    R.id.meetings -> {
                        startActivity(Intent(this, SeeMeetings::class.java))
                        true
                    }

                    R.id.logout -> {
                        SessionManager.clearSession()
                        startActivity(Intent(this, MainActivity::class.java))
                        true
                    }

                    else -> false
                }
            }
            popupMenu.show()
        }

        val api = RetrofitClient.userInterface
        val currentUser = SessionManager.getUser()
        if (currentUser == null) {
            startActivity(Intent(this, Login::class.java))
            finish()
            return
        }

        api.getUserById(currentUser.id).enqueue(object : Callback<User> {
            override fun onResponse(call: Call<User?>, response: Response<User?>) {
                val user = response.body() ?: return

                findViewById<TextView>(R.id.emailuser).text = user.email
                findViewById<TextView>(R.id.nameuser).text = user.fname
                findViewById<TextView>(R.id.surnameluser).text = user.lname
                SessionManager.getUser()?.apply {
                    address = user.address
                    id = user.id
                    creationdate = user.creationdate
                    dni = user.dni
                    email = user.email
                    fname = user.fname
                    lname = user.lname
                    teacher = user.teacher
                    login = user.login
                    phone1 = user.phone1
                    phone2 = user.phone2
                    photoURL = user.photoURL
                    updateDate = user.updateDate
                    userType = user.userType
                    passwordHash = user.passwordHash
                }

                if (!user.photoURL.isNullOrEmpty()) {
                    val imageBytes = Base64.decode(user.photoURL, Base64.DEFAULT)
                    val bitmap = android.graphics.BitmapFactory.decodeByteArray(
                        imageBytes,
                        0,
                        imageBytes.size
                    )
                    findViewById<ImageView>(R.id.studentimage).setImageBitmap(bitmap)
                }
            }

            override fun onFailure(call: Call<User?>, t: Throwable) {
                Toast.makeText(this@ProfileInfo, "Error en la red", Toast.LENGTH_SHORT).show()
            }
        })

        takeFullPictureLauncher = registerForActivityResult(
            ActivityResultContracts.TakePicturePreview()
        ) { bitmap ->
            if (bitmap != null) {
                val imageView = findViewById<ImageView>(R.id.studentimage)
                imageView.setImageBitmap(bitmap)

                val base64Photo = bitmapToBase64(bitmap)

                val user = SessionManager.getUser()!!
                user.photoURL = base64Photo
                updateUserPhoto(user)

                Log.d("ProfileInfo", "Foto guardada y mostrada desde Bitmap")
            } else {
                Log.e("ProfileInfo", "Error al tomar la foto")
            }
        }

        findViewById<Button>(R.id.camerabutton).setOnClickListener {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.CAMERA),
                    cameraPermissionCode
                )
                return@setOnClickListener
            }

            takeFullPictureLauncher.launch(null)
        }

        val spinner = findViewById<Spinner>(R.id.spinnerlanguajes)
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            resources.getStringArray(R.array.languages)
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter
        val currentLang = LanguageManager.getLanguage(this)
        val langPosition = when (currentLang) {
            "es" -> 1
            "eu" -> 2
            "en" -> 3
            else -> 0
        }
        spinner.setSelection(langPosition, false)
        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>,
                view: View?,
                position: Int,
                id: Long
            ) {
                val selectedLang = when (position) {
                    1 -> "es"
                    2 -> "eu"
                    3 -> "en"
                    else -> return
                }

                val currentLang = LanguageManager.getLanguage(this@ProfileInfo)

                if (selectedLang != currentLang) {
                    setLocale(selectedLang)
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>) {}
        }
    }

    private fun bitmapToBase64(bitmap: Bitmap): String {
        val byteArrayOutputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 90, byteArrayOutputStream)
        val bytes = byteArrayOutputStream.toByteArray()
        return Base64.encodeToString(bytes, Base64.DEFAULT)
    }

    private fun updateUserPhoto(user: User) {
        RetrofitClient.userInterface.updatePhoto(user)
            .enqueue(object : Callback<Void> {
                override fun onResponse(call: Call<Void>, response: Response<Void>) {
                    if (response.isSuccessful) {
                        Log.d("ProfileInfo", "Foto actualizada en BD")
                    }
                }

                override fun onFailure(call: Call<Void>, t: Throwable) {
                    Log.e("ProfileInfo", "Error al actualizar foto", t)
                }
            })
    }

    private fun setLocale(lang: String) {
        val locale = Locale(lang)
        Locale.setDefault(locale)

        val config = resources.configuration
        config.setLocale(locale)

        resources.updateConfiguration(config, resources.displayMetrics)

        LanguageManager.saveLanguage(this, lang)

        recreate()
    }

    private fun setLocaleWithoutRestart(lang: String) {
        val locale = Locale(lang)
        Locale.setDefault(locale)

        val config = resources.configuration
        config.setLocale(locale)

        resources.updateConfiguration(config, resources.displayMetrics)
    }
}