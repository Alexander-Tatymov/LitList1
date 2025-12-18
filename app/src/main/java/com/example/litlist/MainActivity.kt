package com.example.litlist

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.litlist.databinding.ActivityWelcomeBinding

class WelcomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityWelcomeBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityWelcomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // ПРОВЕРКА: Есть ли уже сохраненное имя?
        val sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE)
        val savedName = sharedPreferences.getString("username", null)

        if (!savedName.isNullOrEmpty()) {
            // Если имя уже сохранено, сразу переходим в приложение
            val intent = Intent(this, SecondActivity::class.java)
            startActivity(intent)
            finish()
            return // Выходим из метода, дальше код не выполняется
        }

        // Если имени нет, показываем экран ввода
        binding.okButton.setOnClickListener {
            val username = binding.editTextUsername.text.toString().trim()

            if (username.isEmpty()) {
                Toast.makeText(this, "Введите имя пользователя", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Сохраняем имя пользователя в SharedPreferences
            sharedPreferences.edit().putString("username", username).apply()

            // Переходим на SecondActivity
            val intent = Intent(this, SecondActivity::class.java)
            startActivity(intent)
            finish()
        }
    }
}