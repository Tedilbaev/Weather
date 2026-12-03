package com.example.weather.app.presentation

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputEditText
import com.example.weather.R
import com.example.weather.app.viewmodel.AppAuthState
import com.example.weather.app.viewmodel.AppAuthViewModel

class AppLoginActivity : AppCompatActivity() {
    private val viewModel: AppAuthViewModel by viewModels()

    override fun attachBaseContext(newBase: android.content.Context) {
        super.attachBaseContext(AppPreferences.withFontScale(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        AppPreferences.apply(this)
        super.onCreate(savedInstanceState)
        setContentView(R.layout.app_activity_login)
        title = getString(R.string.app_login_title)
        val login = findViewById<TextInputEditText>(R.id.etAppLogin)
        val password = findViewById<TextInputEditText>(R.id.etAppPassword)
        val result = findViewById<TextView>(R.id.tvAppAuthResult)
        findViewById<Button>(R.id.btnAppLogin).setOnClickListener { viewModel.login(login.text.toString(), password.text.toString()) }
        findViewById<Button>(R.id.btnAppRegister).setOnClickListener { startActivity(Intent(this, AppRegisterActivity::class.java)) }
        viewModel.state.observe(this) { state ->
            when (state) {
                AppAuthState.Idle, AppAuthState.Loading -> Unit
                is AppAuthState.Success -> {
                    startActivity(Intent(this, AppCityListActivity::class.java).putExtra(AppCityListActivity.EXTRA_USER_ID, state.userId))
                    finish()
                }
                is AppAuthState.Error -> {
                    val text = getString(state.message, 4)
                    result.text = text
                    Toast.makeText(this, text, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}
