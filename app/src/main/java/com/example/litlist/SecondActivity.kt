package com.example.litlist

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.litlist.databinding.ActivitySecondBinding

class SecondActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySecondBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySecondBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Кнопка Профиль
        // Временно используем упрощенную версию
        binding.buttonProfile.setOnClickListener {
            val intent = Intent(this, ProfileActivity::class.java)
            startActivity(intent)
        }

        // Кнопка Мои книги
        binding.buttonMyBooks.setOnClickListener {
            val intent = Intent(this, MyBooksActivity::class.java)
            startActivity(intent)
        }

        // Кнопка Группы
        binding.buttonGroups.setOnClickListener {
            val intent = Intent(this, AllGroupsActivity::class.java)
            startActivity(intent)
        }
    }
}
