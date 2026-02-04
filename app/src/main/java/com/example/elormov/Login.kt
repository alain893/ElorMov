package com.example.elormov

import android.content.Intent
import android.media.ImageWriter
import android.os.Bundle
import android.util.Log
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.elormov.client.RetrofitClient
import com.example.elormov.database.roomdatabase.AppDatabase
import com.example.elormov.database.roomdatabase.roomEntities.UserRoom
import com.example.elormov.database.entities.User
import com.example.elormov.preferences.LanguageManager
import com.example.elormov.preferences.SessionManager
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.Locale

class Login : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        val lang = LanguageManager.getLanguage(this)
        setLocaleWithoutRestart(lang)

        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val api = RetrofitClient.userInterface
        val room = AppDatabase.invoke(this)

        val usernameEt = findViewById<EditText>(R.id.login_name)
        val passwordEt = findViewById<EditText>(R.id.login_password)
        val rememberMeChk = findViewById<CheckBox>(R.id.remembermechk)
        val loginBtn = findViewById<MaterialButton>(R.id.login_button)

        SessionManager.init(this)

        Log.d("New pass", djb2("7Uwf!aE2".encodeToByteArray()).toString())


        lifecycleScope.launch {
            val rememberedUser = room.userDao().getUser()
            if (rememberedUser != null) {
                usernameEt.setText(rememberedUser.login)
                passwordEt.setText(rememberedUser.password)
                rememberMeChk.isChecked = true
            }
        }

        findViewById<TextView>(R.id.forgetpass).setOnClickListener {
            val builder = AlertDialog.Builder(this)
            builder.setTitle("Ingresa su correo.")

            val input = EditText(this)
            input.hint = "Type something..."
            builder.setView(input)

            builder.setPositiveButton("Resetear") { dialog, which ->
                val text = input.text.toString()
                if (text.isBlank()) {
                    Toast.makeText(this, "Hay que insertar el correo", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(
                        this,
                        "Solicitud de reinicio de contraseña para este correo: $text",
                        Toast.LENGTH_SHORT
                    ).show()
                    api.updatePass(text).enqueue(object : Callback<Void> {
                        override fun onResponse(
                            call: Call<Void?>,
                            response: Response<Void?>
                        ) {
                            if (response.isSuccessful) {
                                Toast.makeText(
                                    this@Login,
                                    "Contraseña actualizada correctamente",
                                    Toast.LENGTH_SHORT
                                ).show()
                            } else {
                                Toast.makeText(
                                    this@Login,
                                    "Error: ${response.code()}",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }

                        override fun onFailure(
                            call: Call<Void?>,
                            t: Throwable
                        ) {
                            Toast.makeText(
                                this@Login,
                                "Error en la red",
                                Toast.LENGTH_SHORT
                            ).show()
                        }

                    })
                }
            }
            builder.setNegativeButton("Cancel") { dialog, which ->
                dialog.cancel()
            }
            builder.show()
        }

        loginBtn.setOnClickListener {
            val userLogin = usernameEt.text.toString()
            val password = passwordEt.text.toString()
            if (userLogin.isBlank() || password.isBlank()) {
                Toast.makeText(this, "Campos obligatorios", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val hashPass = djb2(password.toByteArray(Charsets.UTF_8))

            api.getUserLogin(userLogin, hashPass.toString())
                .enqueue(object : Callback<User> {

                    override fun onResponse(
                        call: Call<User>,
                        response: Response<User>
                    ) {
                        if (response.isSuccessful) {
                            val usuario = response.body()

                            if (usuario == null) {
                                Toast.makeText(
                                    this@Login,
                                    "Usuario no registrado",
                                    Toast.LENGTH_SHORT
                                ).show()
                                return
                            }

                            SessionManager.saveUser(usuario)

                            lifecycleScope.launch {
                                room.userDao().deleteAllUsers()

                                if (rememberMeChk.isChecked) {
                                    val roomUser = UserRoom(
                                        id = usuario.id,
                                        login = usuario.login,
                                        password = password
                                    )
                                    room.userDao().insertUser(roomUser)
                                }
                            }

                            startActivity(
                                Intent(this@Login, ProfileInfo::class.java)
                            )
                            finish()

                        } else {
                            Toast.makeText(this@Login, "Error", Toast.LENGTH_SHORT).show()
                        }
                    }

                    override fun onFailure(call: Call<User>, t: Throwable) {
                        Toast.makeText(
                            this@Login,
                            "Error en la red",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                })
        }
        val themeButton = findViewById<ImageView>(R.id.themeChanger)

        themeButton.setOnClickListener {
            val isDarkMode =
                AppCompatDelegate.getDefaultNightMode() == AppCompatDelegate.MODE_NIGHT_YES

            if (isDarkMode) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            }
            recreate()
        }
    }

    private fun djb2(bytes: ByteArray): Int {
        var hash = 5381
        for (b in bytes) {
            hash = ((hash shl 5) + hash) + b
        }
        return hash
    }


    private fun setLocaleWithoutRestart(lang: String) {
        val locale = Locale(lang)
        Locale.setDefault(locale)

        val config = resources.configuration
        config.setLocale(locale)
        resources.updateConfiguration(config, resources.displayMetrics)
    }
}
