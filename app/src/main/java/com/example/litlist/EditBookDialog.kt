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

class EditBookDialog : DialogFragment() {

    // Интерфейс для передачи данных обратно
    interface OnBookUpdatedListener {
        fun onBookUpdated()
    }

    private var listener: OnBookUpdatedListener? = null
    private lateinit var book: Book

    // Фабричный метод для передачи книги в диалог
    companion object {
        fun newInstance(book: Book): EditBookDialog {
            val dialog = EditBookDialog()
            dialog.book = book
            return dialog
        }
    }

    fun setOnBookUpdatedListener(listener: OnBookUpdatedListener) {
        this.listener = listener
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val view = requireActivity().layoutInflater.inflate(R.layout.dialog_edit_book, null)

        // Находим все элементы
        val etTitle = view.findViewById<EditText>(R.id.etTitle)
        val ratingBar = view.findViewById<RatingBar>(R.id.ratingBar)
        val etDescription = view.findViewById<EditText>(R.id.etDescription)
        val etOpinion = view.findViewById<EditText>(R.id.etOpinion)
        val btnCancel = view.findViewById<Button>(R.id.btnCancel)
        val btnUpdate = view.findViewById<Button>(R.id.btnUpdate)

        // Заполняем поля данными из книги
        etTitle.setText(book.title)
        ratingBar.rating = book.rating.toFloat()
        etDescription.setText(book.description)
        etOpinion.setText(book.opinion)

        // Создаем диалог
        val builder = AlertDialog.Builder(requireContext())
            .setView(view)

        val dialog = builder.create()
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        // Обработчик кнопки Отмена
        btnCancel.setOnClickListener {
            dialog.dismiss()
        }

        // Обработчик кнопки Обновить
        btnUpdate.setOnClickListener {
            val title = etTitle.text.toString().trim()
            val rating: Int = ratingBar.rating.toInt()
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

            // Обновляем книгу
            val updatedBook = book.copy(
                title = title,
                rating = rating,
                description = description,
                opinion = opinion
                // createdDate остается прежней
            )

            // Сохраняем обновленную книгу
            val bookJsonManager = BookJsonManager(requireContext())
            val success = bookJsonManager.updateBook(updatedBook)

            if (success) {
                Toast.makeText(requireContext(), "Книга обновлена!", Toast.LENGTH_SHORT).show()
                listener?.onBookUpdated() // Уведомляем слушателя
                dialog.dismiss()
            } else {
                Toast.makeText(requireContext(), "Ошибка при обновлении", Toast.LENGTH_SHORT).show()
            }
        }

        return dialog
    }
}