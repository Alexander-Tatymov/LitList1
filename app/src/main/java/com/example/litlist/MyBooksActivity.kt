package com.example.litlist

import Book
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog  // Правильный импорт!
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MyBooksActivity : AppCompatActivity(),
    AddBookDialog.OnBookAddedListener,
    EditBookDialog.OnBookUpdatedListener {

    private lateinit var bookJsonManager: BookJsonManager
    private lateinit var booksAdapter: BooksAdapter
    private lateinit var rvBooks: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_mybooks)

        // Находим элементы
        rvBooks = findViewById(R.id.rvBooks)
        val fabAddBook = findViewById<FloatingActionButton>(R.id.fabAddBook)

        bookJsonManager = BookJsonManager(this)

        setupRecyclerView()
        loadBooks()

        // Кнопка добавления новой книги
        fabAddBook.setOnClickListener {
            showAddBookDialog()
        }
    }

    override fun onResume() {
        super.onResume()
        loadBooks()
    }

    private fun setupRecyclerView() {
        booksAdapter = BooksAdapter(
            books = emptyList(),
            onItemClick = { book -> openBookDetail(book) },
            onEditClick = { book -> editBook(book) },
            onDeleteClick = { book -> showDeleteConfirmation(book) }
        )

        rvBooks.layoutManager = LinearLayoutManager(this)
        rvBooks.adapter = booksAdapter
    }

    private fun loadBooks() {
        val books = bookJsonManager.loadBooks()
        booksAdapter.updateBooks(books)
    }

    private fun showAddBookDialog() {
        val dialog = AddBookDialog()
        dialog.setOnBookAddedListener(this)
        dialog.show(supportFragmentManager, "AddBookDialog")
    }

    private fun editBook(book: Book) {
        // Открываем диалог редактирования
        showEditBookDialog(book)
    }

    private fun showEditBookDialog(book: Book) {
        val dialog = EditBookDialog.newInstance(book)
        dialog.setOnBookUpdatedListener(this)
        dialog.show(supportFragmentManager, "EditBookDialog")
    }

    private fun showDeleteConfirmation(book: Book) {
        AlertDialog.Builder(this)
            .setTitle("Удаление книги")
            .setMessage("Вы уверены, что хотите удалить книгу \"${book.title}\"?")
            .setPositiveButton("Удалить") { dialog, _ ->
                bookJsonManager.deleteBook(book.id)
                loadBooks()
                Toast.makeText(this, "Книга удалена: ${book.title}", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            }
            .setNegativeButton("Отмена") { dialog, _ ->
                dialog.dismiss()
            }
            .create()
            .show()
    }

    // Этот метод вызывается после успешного добавления книги
    override fun onBookAdded() {
        loadBooks()
    }

    // Этот метод вызывается после успешного обновления книги
    override fun onBookUpdated() {
        loadBooks()
    }

    private fun openBookDetail(book: Book) {
        val intent = Intent(this, BookDetailActivity::class.java)
        intent.putExtra("BOOK_ID", book.id)
        startActivity(intent)
    }
}