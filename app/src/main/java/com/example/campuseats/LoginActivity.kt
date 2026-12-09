package com.example.campuseats

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.tasks.OnCompleteListener
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.AuthResult

class LoginActivity : AppCompatActivity() {
    private lateinit var emailInput: EditText
    private lateinit var passwordInput: EditText
    private lateinit var loginButton: Button
    private lateinit var registerButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        emailInput = findViewById(R.id.emailInput)
        passwordInput = findViewById(R.id.passwordInput)
        loginButton = findViewById(R.id.loginButton)
        registerButton = findViewById(R.id.registerButton)

        val handler: ButtonHandler = ButtonHandler()

        loginButton.setOnClickListener(handler)
        registerButton.setOnClickListener(handler)
    }

    inner class ButtonHandler : View.OnClickListener {
        override fun onClick(view: View) {
            val email: String = emailInput.text.toString().trim()
            val password: String = passwordInput.text.toString()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(
                    this@LoginActivity,
                    "Please enter an email and password",
                    Toast.LENGTH_SHORT
                ).show()

                return
            }

            loginButton.isEnabled = false
            registerButton.isEnabled = false

            val listener: AuthHandler = AuthHandler()

            if (view.id == R.id.loginButton) {
                Model.login(email, password, listener)
            } else if (view.id == R.id.registerButton) {
                Model.register(email, password, listener)
            }
        }
    }

    inner class AuthHandler : OnCompleteListener<AuthResult> {
        override fun onComplete(task: Task<AuthResult>) {
            loginButton.isEnabled = true
            registerButton.isEnabled = true

            if (task.isSuccessful) {
                val intent: Intent = Intent(this@LoginActivity, MainActivity::class.java)
                startActivity(intent)
                finish()
            } else {
                Toast.makeText(
                    this@LoginActivity,
                    task.exception?.message ?: "Authentication failed",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
}