package com.example.litlist

import Book
import BookLibrary
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import android.content.Context
import java.io.*

class BookJsonManager(private val context: Context) {

    private val gson = Gson()
    private val fileName = "books.json"

    fun loadBooks(): List<Book> {
        return try {
            val file = File(context.filesDir, fileName)
            if (!file.exists()) {
                saveBooks(emptyList())
                return emptyList()
            }

            val jsonString = file.readText()
            val libraryType = object : TypeToken<BookLibrary>() {}.type
            val library: BookLibrary = gson.fromJson(jsonString, libraryType)
            library.books
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    fun saveBooks(books: List<Book>): Boolean {
        return try {
            val library = BookLibrary(books)
            val jsonString = gson.toJson(library)

            val file = File(context.filesDir, fileName)
            file.writeText(jsonString)
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    fun addBook(book: Book): Boolean {
        val currentBooks = loadBooks().toMutableList()
        val newId = if (currentBooks.isEmpty()) 1 else currentBooks.maxOf { it.id } + 1
        val bookWithId = book.copy(id = newId)
        currentBooks.add(bookWithId)
        return saveBooks(currentBooks)
    }

    fun deleteBook(bookId: Int): Boolean {
        val currentBooks = loadBooks().toMutableList()
        currentBooks.removeAll { it.id == bookId }
        return saveBooks(currentBooks)
    }

    fun updateBook(updatedBook: Book): Boolean {
        val currentBooks = loadBooks().toMutableList()
        val index = currentBooks.indexOfFirst { it.id == updatedBook.id }
        if (index != -1) {
            currentBooks[index] = updatedBook
            return saveBooks(currentBooks)
        }
        return false
    }
}