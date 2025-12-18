package com.example.litlist

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.litlist.databinding.ActivityProfileBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class ProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProfileBinding
    private lateinit var bookJsonManager: BookJsonManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        try {
            binding = ActivityProfileBinding.inflate(layoutInflater)
            setContentView(binding.root)

            // Инициализация
            bookJsonManager = BookJsonManager(this)

            // Загружаем данные профиля
            loadProfileData()

            // Настраиваем кнопки
            setupButtons()

            Toast.makeText(this, "Профиль загружен", Toast.LENGTH_SHORT).show()

        } catch (e: Exception) {
            Toast.makeText(this, "Ошибка загрузки профиля", Toast.LENGTH_SHORT).show()
        }
    }

    private fun loadProfileData() {
        try {
            // Загружаем имя пользователя из SharedPreferences
            val sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE)
            val username = sharedPreferences.getString("username", null)

            if (username.isNullOrEmpty()) {
                // Если имени нет, запрашиваем его
                showNameInputDialog()
            } else {
                // Если имя есть, отображаем его
                binding.tvUsername.text = username
                binding.tvWelcome.text = "Добро пожаловать, $username!"
            }

            // Cтатистик книг
            loadUserStats()

        } catch (e: Exception) {
            binding.tvUsername.text = "Читатель"
            binding.tvWelcome.text = "Добро пожаловать!"
        }
    }

    private fun loadUserStats() {
        try {
            val books = bookJsonManager.loadBooks()
            val totalBooks = books.size
            binding.tvTotalBooks.text = totalBooks.toString()

            val averageRating = if (books.isNotEmpty()) {
                books.map { it.rating }.average()
            } else {
                0.0
            }
            binding.tvAverageRating.text = String.format("%.1f", averageRating)
        } catch (e: Exception) {
            binding.tvTotalBooks.text = "0"
            binding.tvAverageRating.text = "0.0"
        }
    }

    private fun setupButtons() {
        // Кнопка редактирования имени
        binding.btnEditProfile.setOnClickListener {
            showEditNameDialog()
        }
        // Кнопка выхода
        binding.btnLogout.setOnClickListener {
            showLogoutConfirmation()
        }
    }

    private fun showNameInputDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_edit_name, null)
        val editText = dialogView.findViewById<android.widget.EditText>(R.id.etNewName)

        MaterialAlertDialogBuilder(this)
            .setTitle("Приветствуем!")
            .setMessage("Введите ваше имя для профиля:")
            .setView(dialogView)
            .setPositiveButton("Сохранить") { dialog, _ ->
                val name = editText.text.toString().trim()
                if (name.isNotEmpty()) {
                    saveUserName(name)
                    binding.tvUsername.text = name
                    binding.tvWelcome.text = "Добро пожаловать, $name!"
                    Toast.makeText(this, "Имя сохранено!", Toast.LENGTH_SHORT).show()
                }
                dialog.dismiss()
            }
            .setCancelable(false) // Нельзя закрыть без ввода имени
            .show()
    }

    private fun showEditNameDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_edit_name, null)
        val editText = dialogView.findViewById<android.widget.EditText>(R.id.etNewName)

        // Устанавливаем текущее имя
        val currentName = binding.tvUsername.text.toString()
        editText.setText(currentName)

        MaterialAlertDialogBuilder(this)
            .setTitle("Изменить имя")
            .setMessage("Введите новое имя:")
            .setView(dialogView)
            .setPositiveButton("Сохранить") { dialog, _ ->
                val newName = editText.text.toString().trim()
                if (newName.isNotEmpty()) {
                    saveUserName(newName)
                    binding.tvUsername.text = newName
                    binding.tvWelcome.text = "Добро пожаловать, $newName!"
                    Toast.makeText(this, "Имя изменено!", Toast.LENGTH_SHORT).show()
                }
                dialog.dismiss()
            }
            .setNegativeButton("Отмена") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun saveUserName(name: String) {
        // Сохраняем имя в SharedPreferences
        val sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE)
        sharedPreferences.edit().putString("username", name).apply()
    }

    private fun showLogoutConfirmation() {
        MaterialAlertDialogBuilder(this)
            .setTitle("Выход из аккаунта")
            .setMessage("Вы уверены, что хотите выйти? Ваши книги останутся сохраненными.")
            .setPositiveButton("Выйти") { dialog, _ ->
                logout()
                dialog.dismiss()
            }
            .setNegativeButton("Отмена") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun logout() {
        try {
            // Очищаем имя пользователя из SharedPreferences
            val sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE)
            sharedPreferences.edit().remove("username").apply()

            // Возвращаемся на экран приветствия
            val intent = Intent(this, WelcomeActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()

            Toast.makeText(this, "Вы вышли из аккаунта", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            finish()
        }
    }

    override fun onResume() {
        super.onResume()
        // Обновляем статистику при возвращении на экран
        loadUserStats()
    }
}