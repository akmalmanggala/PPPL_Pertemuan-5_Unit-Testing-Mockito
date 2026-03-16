import org.example.Book;
import org.example.BookController;
import org.example.BookRepository;
import org.example.NotificationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class BookTest {

    @Mock
    private BookRepository bookRepository;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private BookController bookController;

    @Test
    void testCheckAvailability_Success() {
        Book book = new Book("B01", "Clean Code", true);
        when(bookRepository.findById("B01")).thenReturn(Optional.of(book));

        boolean available = bookController.checkAvailability("B01");

        assertTrue(available);
        verify(bookRepository).findById("B01");
    }

    @Test
    void testBorrowBook_WhenAvailable_ShouldCallPeminjamanAndNotify() {
        String id = "B01";
        String username = "bangjan";
        Book book = new Book(id, "Clean Code", true);

        when(bookRepository.findAll()).thenReturn(Collections.singletonList(book));
        when(bookRepository.findById(id)).thenReturn(Optional.of(book));

        bookController.borrowBook(id, username);

        InOrder inOrder = inOrder(bookRepository, notificationService);
        inOrder.verify(bookRepository).findAll();
        inOrder.verify(bookRepository).peminjaman("Clean Code", username);
        inOrder.verify(notificationService).sendNotification(username, "Clean Code");
    }

    @Test
    void testBorrowBook_WhenNotAvailable_ShouldNotCallPeminjaman() {
        String id = "B02";
        String username = "bangjan";
        Book book = new Book(id, "Design Patterns", false);

        when(bookRepository.findAll()).thenReturn(Collections.singletonList(book));
        when(bookRepository.findById(id)).thenReturn(Optional.of(book));

        bookController.borrowBook(id, username);

        verify(bookRepository).findAll();
        verify(bookRepository, never()).peminjaman(anyString(), anyString());
        verify(notificationService, never()).sendNotification(anyString(), anyString());
    }
}