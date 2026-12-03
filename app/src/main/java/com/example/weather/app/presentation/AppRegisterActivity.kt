package com.example.weather.app.presentation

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

class AppRegisterActivity : AppCompatActivity() {
    private val viewModel: AppAuthViewModel by viewModels()

    override fun attachBaseContext(newBase: android.content.Context) {
        super.attachBaseContext(AppPreferences.withFontScale(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.app_activity_register)
        title = getString(R.string.app_register_title)
        val login = findViewById<TextInputEditText>(R.id.etAppRegLogin)
        val password = findViewById<TextInputEditText>(R.id.etAppRegPassword)
        val confirm = findViewById<TextInputEditText>(R.id.etAppRegConfirm)
        val result = findViewById<TextView>(R.id.tvAppRegisterResult)
        findViewById<Button>(R.id.btnAppRegisterConfirm).setOnClickListener { viewModel.register(login.text.toString(), password.text.toString(), confirm.text.toString()) }
        findViewById<Button>(R.id.btnAppBackToLogin).setOnClickListener { finish() }
        viewModel.state.observe(this) { state ->
            when (state) {
                AppAuthState.Idle, AppAuthState.Loading -> Unit
                is AppAuthState.Success -> { Toast.makeText(this, R.string.register_success, Toast.LENGTH_SHORT).show(); finish() }
                is AppAuthState.Error -> { val text = getString(state.message, 4); result.text = text; Toast.makeText(this, text, Toast.LENGTH_SHORT).show() }
            }
        }
    }
}
