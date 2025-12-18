package com.example.litlist

import Book
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Toast
import com.example.litlist.databinding.ActivityBookDetailBinding

class BookDetailActivity : AppCompatActivity(), EditBookDialog.OnBookUpdatedListener {

    private lateinit var binding: ActivityBookDetailBinding
    private lateinit var bookJsonManager: BookJsonManager
    private var currentBook: Book? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBookDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        bookJsonManager = BookJsonManager(this)

        val bookId = intent.getIntExtra("BOOK_ID", -1)
        if (bookId != -1) {
            loadBookDetails(bookId)
        } else {
            finish()
        }

        setupButtons()
    }

    private fun loadBookDetails(bookId: Int) {
        val books = bookJsonManager.loadBooks()
        currentBook = books.find { it.id == bookId }

        currentBook?.let { book ->
            binding.tvDetailTitle.text = book.title
            binding.tvDetailRating.text = book.rating.toString()
            binding.tvDetailDate.text = book.createdDate
            binding.tvDetailDescription.text = book.description
            binding.tvDetailOpinion.text = book.opinion
        }
    }

    private fun setupButtons() {
        binding.btnEditBook.setOnClickListener {
            currentBook?.let { book ->
                // Открываем диалог редактирования
                val dialog = EditBookDialog.newInstance(book)
                dialog.setOnBookUpdatedListener(this)
                dialog.show(supportFragmentManager, "EditBookDialog")
            }
        }

        binding.btnDeleteBook.setOnClickListener {
            currentBook?.let { book ->
                // Диалог подтверждения удаления
                android.app.AlertDialog.Builder(this)
                    .setTitle("Удаление книги")
                    .setMessage("Вы уверены, что хотите удалить книгу \"${book.title}\"?")
                    .setPositiveButton("Удалить") { _, _ ->
                        bookJsonManager.deleteBook(book.id)
                        Toast.makeText(this, "Книга удалена", Toast.LENGTH_SHORT).show()
                        finish() // Возвращаемся к списку
                    }
                    .setNegativeButton("Отмена", null)
                    .show()
            }
        }
    }

    // Обновляем данные после редактирования
    override fun onBookUpdated() {
        currentBook?.let { book ->
            loadBookDetails(book.id) // Перезагружаем данные книги
            Toast.makeText(this, "Книга обновлена", Toast.LENGTH_SHORT).show()
        }
    }
}