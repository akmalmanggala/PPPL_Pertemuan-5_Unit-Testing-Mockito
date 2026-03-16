package org.example;

import java.util.List;

public class BookController {
    private final BookRepository repository;
    private final NotificationService notificationService;

    public BookController(BookRepository repository, NotificationService notificationService) {
        this.repository = repository;
        this.notificationService = notificationService;
    }

    public boolean checkAvailability(String id) {
        return repository.findById(id)
                .map(Book::isAvailable)
                .orElse(false);
    }

    public void borrowBook(String id, String username) {
        List<Book> books = repository.findAll(); // Urutan 1

        Book book = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Book not found"));

        if (book.isAvailable()) {
            repository.peminjaman(book.getTitle(), username); // Urutan 2
            notificationService.sendNotification(username, book.getTitle()); // Urutan 3
        }
    }
}