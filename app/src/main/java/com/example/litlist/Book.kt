data class BookLibrary(
    val books: List<Book>
)

data class Book(
    val id: Int,
    val title: String,
    val rating: Int,
    val description: String,
    val opinion: String,
    val createdDate: String
)