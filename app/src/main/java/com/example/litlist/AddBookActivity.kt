package com.example.litlist

import Book
import android.app.AlertDialog
import android.app.Dialog
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.RatingBar
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AddBookDialog : DialogFragment() {

    // Интерфейс для передачи данных обратно в Activity
    interface OnBookAddedListener {
        fun onBookAdded()
    }

    private var listener: OnBookAddedListener? = null

    fun setOnBookAddedListener(listener: OnBookAddedListener) {
        this.listener = listener
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        // Надуваем макет
        val view = requireActivity().layoutInflater.inflate(R.layout.dialog_add_book, null)

        // Находим все элементы
        val etTitle = view.findViewById<EditText>(R.id.etTitle)
        val ratingBar = view.findViewById<RatingBar>(R.id.ratingBar)
        val etDescription = view.findViewById<EditText>(R.id.etDescription)
        val etOpinion = view.findViewById<EditText>(R.id.etOpinion)
        val btnCancel = view.findViewById<Button>(R.id.btnCancel)
        val btnSave = view.findViewById<Button>(R.id.btnSave)

        // Создаем диалог
        val builder = AlertDialog.Builder(requireContext())
            .setView(view)

        val dialog = builder.create()

        // Настраиваем прозрачный фон для скругленных углов
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        // Обработчик кнопки Отмена
        btnCancel.setOnClickListener {
            dialog.dismiss()
        }

        // Обработчик кнопки Сохранить
        btnSave.setOnClickListener {
            val title = etTitle.text.toString().trim()
            val rating = ratingBar.rating.toInt()
            val description = etDescription.text.toString().trim()
            val opinion = etOpinion.text.toString().trim()

            // Валидация
            if (title.isEmpty()) {
                Toast.makeText(requireContext(), "Введите название книги", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (rating == 0) {
                Toast.makeText(requireContext(), "Укажите оценку", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Создаем новую книгу
            val dateFormat = SimpleDateFormat("dd.mm.yyyy", Locale.getDefault())
            val currentDate = dateFormat.format(Date())

            val newBook = Book(
                id = 0, // Временный ID, реальный в BookJsonManager
                title = title,
                rating = rating,
                description = description,
                opinion = opinion,
                createdDate = currentDate
            )

            // Сохраняем книгу
            val bookJsonManager = BookJsonManager(requireContext())
            val success = bookJsonManager.addBook(newBook)

            if (success) {
                Toast.makeText(requireContext(), "Книга добавлена!", Toast.LENGTH_SHORT).show()
                listener?.onBookAdded()
                dialog.dismiss()
            } else {
                Toast.makeText(requireContext(), "Ошибка при сохранении", Toast.LENGTH_SHORT).show()
            }
        }

        return dialog
    }
}