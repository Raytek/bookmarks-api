package com.jetbrains.bookmarks;

import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class BookmarkService {
    private final BookmarkRepository bookmarkRepository;

    BookmarkService(BookmarkRepository bookmarkRepository) {
        this.bookmarkRepository = bookmarkRepository;
    }

    List<BookmarkInfo> getBookmarks() {
        return bookmarkRepository.findAllByOrderByCreatedAtDesc();
    }

    BookmarkInfo getBookmarkById(Long id) {
        return bookmarkRepository.findBookmarkById(id)
                .orElseThrow(() -> new BookmarkNotFoundException("Bookmark not found"));
    }

    Bookmark createBookmark(String title, String url) {
        var bookmark = new Bookmark();
        bookmark.setTitle(title);
        bookmark.setUrl(url);
        bookmark.setCreatedAt(Instant.now());
        return bookmarkRepository.save(bookmark);
    }

    void updateBookmark(Long id, String title, String url) {
        var bookmark = bookmarkRepository.findById(id)
                .orElseThrow(() -> new BookmarkNotFoundException("Bookmark not found"));
        bookmark.setTitle(title);
        bookmark.setUrl(url);
        bookmark.setUpdatedAt(Instant.now());
        bookmarkRepository.save(bookmark);
    }

    void deleteBookmark(Long id) {
        var bookmark = bookmarkRepository.findById(id)
                .orElseThrow(() -> new BookmarkNotFoundException("Bookmark not found"));
        bookmarkRepository.delete(bookmark);
    }
}
