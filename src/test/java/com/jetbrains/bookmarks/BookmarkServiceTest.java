package com.jetbrains.bookmarks;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class BookmarkServiceTest {

    @Mock
    private BookmarkRepository bookmarkRepository;

    @InjectMocks
    private BookmarkService bookmarkService;

    @Test
    void shouldGetBookmarks() {
        // Given
        var bookmark1 = mock(BookmarkInfo.class);
        when(bookmark1.getTitle()).thenReturn("First bookmark");

        var bookmark2 = mock(BookmarkInfo.class);
        when(bookmark2.getTitle()).thenReturn("Second bookmark");

        when(bookmarkRepository.findAllByOrderByCreatedAtDesc())
                .thenReturn(List.of(bookmark1, bookmark2));

        // When
        var result = bookmarkService.getBookmarks();

        // Then
        assertEquals(2, result.size());
        assertEquals("First bookmark", result.get(0).getTitle());
        assertEquals("Second bookmark", result.get(1).getTitle());

        verify(bookmarkRepository).findAllByOrderByCreatedAtDesc();
    }

    @Test
    void shouldGetBookmarksEmpty() {
        // Given
        when(bookmarkRepository.findAllByOrderByCreatedAtDesc())
                .thenReturn(List.of());

        // When
        var result = bookmarkService.getBookmarks();

        // Then
        assertTrue(result.isEmpty());

        verify(bookmarkRepository).findAllByOrderByCreatedAtDesc();
    }

    @Test
    void shouldReturnBookmarkById() {
        // Given
        var id = 1L;
        var bookmark = mock(BookmarkInfo.class);
        when(bookmark.getId()).thenReturn(id);

        when(bookmarkRepository.findBookmarkById(id))
                .thenReturn(Optional.of(bookmark));

        // When
        var result = bookmarkService.getBookmarkById(id);

        // Then
        assertEquals(id, result.getId());

        verify(bookmarkRepository).findBookmarkById(id);
    }

    @Test
    void shouldThrowWhenBookmarkNotFoundById() {
        // Given
        var id = 1L;
        when(bookmarkRepository.findBookmarkById(id))
                .thenReturn(Optional.empty());

        // Then
        assertThrows(BookmarkNotFoundException.class, () ->
                bookmarkService.getBookmarkById(id)
        );

        verify(bookmarkRepository).findBookmarkById(id);
    }

    @Test
    void shouldCreateBookmark() {
        // Given
        var title = "YouTube";
        var url = "https://www.youtube.com";

        var savedBookmark = new Bookmark();
        savedBookmark.setId(1L);

        when(bookmarkRepository.save(any(Bookmark.class)))
                .thenReturn(savedBookmark);

        // When
        var result = bookmarkService.createBookmark(title, url);

        // Then
        ArgumentCaptor<Bookmark> captor = ArgumentCaptor.forClass(Bookmark.class);

        verify(bookmarkRepository).save(captor.capture());

        var captured = captor.getValue();

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals(title, captured.getTitle());
        assertEquals(url, captured.getUrl());
        assertNotNull(captured.getCreatedAt());
    }

    @Test
    void shouldUpdateBookmark() {
        // Given
        var id = 1L;
        var title = "New title";
        var url = "https://www.newurl.com";

        var existingBookmark = new Bookmark();
        existingBookmark.setId(id);
        existingBookmark.setTitle("Old title");
        existingBookmark.setUrl("https://www.oldurl.com");

        when(bookmarkRepository.findById(id))
                .thenReturn(Optional.of(existingBookmark));

        when(bookmarkRepository.save(any(Bookmark.class)))
                .thenReturn(existingBookmark);

        // When
        bookmarkService.updateBookmark(id, title, url);

        // Then
        ArgumentCaptor<Bookmark> captor = ArgumentCaptor.forClass(Bookmark.class);

        verify(bookmarkRepository).save(captor.capture());

        var captured = captor.getValue();

        assertEquals(title, captured.getTitle());
        assertEquals(url, captured.getUrl());
        assertNotNull(captured.getUpdatedAt());
    }

    @Test
    void shouldThrowWhenBookmarkNotFoundOnUpdate() {
        // Given
        var id = 1L;

        when(bookmarkRepository.findById(id))
                .thenReturn(Optional.empty());

        // Then
        assertThrows(BookmarkNotFoundException.class, () ->
                bookmarkService.updateBookmark(id, "Any title", "https://www.anyurl.com")
        );

        verify(bookmarkRepository, never()).save(any(Bookmark.class));
    }

    @Test
    void shouldDeleteBookmark() {
        // Given
        var id = 1L;
        var existingBookmark = new Bookmark();
        existingBookmark.setId(id);
        existingBookmark.setTitle("Dummy");
        existingBookmark.setUrl("https://www.dummy.com");

        when(bookmarkRepository.findById(id))
                .thenReturn(Optional.of(existingBookmark));

        // When
        bookmarkService.deleteBookmark(id);

        // Then
        verify(bookmarkRepository).delete(existingBookmark);
    }

    @Test
    void shouldThrowWhenBookmarkNotFoundOnDelete() {
        // Given
        var id = 1L;

        when(bookmarkRepository.findById(id))
                .thenReturn(Optional.empty());

        // Then
        assertThrows(BookmarkNotFoundException.class, () ->
                bookmarkService.deleteBookmark(id)
        );

        verify(bookmarkRepository, never()).delete(any(Bookmark.class));
    }
}
