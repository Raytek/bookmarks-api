package com.jetbrains.bookmarks;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Testcontainers
@ActiveProfiles("test")
@Transactional
public class BookmarkIntegrationTest {

    @Container
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17-alpine");

    @Autowired
    BookmarkService bookmarkService;

    @Autowired
    BookmarkRepository bookmarkRepository;

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Test
    void shouldCreateAndRetrieveBookmark() {
        // Given
        var title = "YouTube";
        var url = "https://www.youtube.com";

        // When
        var created = bookmarkService.createBookmark(title, url);

        // Then
        assertNotNull(created.getId());

        var found = bookmarkService.getBookmarkById(created.getId());

        assertEquals(title, found.getTitle());
        assertEquals(url, found.getUrl());
        assertNotNull(found.getCreatedAt());
    }

    @Test
    void shouldDeleteBookmarkFromDatabase() {
        // Given
        var title = "YouTube";
        var url = "https://www.youtube.com";

        var created = bookmarkService.createBookmark(title, url);

        // When
        bookmarkService.deleteBookmark(created.getId());

        // Then
        assertThrows(BookmarkNotFoundException.class, () ->
            bookmarkService.getBookmarkById(created.getId())
        );
    }

    @Test
    void shouldUpdateExistingBookmark() {
        // Given
        var title = "YouTube";
        var url = "https://www.youtube.com";

        var created = bookmarkService.createBookmark(
                "Google",
                "https://www.google.com"
        );

        assertNull(created.getUpdatedAt());

        // When
        bookmarkService.updateBookmark(created.getId(), title, url);

        // Then
        var updated = bookmarkService.getBookmarkById(created.getId());
        var entity = bookmarkRepository.findById(created.getId()).orElseThrow(() ->
                new AssertionError("Entity not found in database")
        );

        assertEquals(title, updated.getTitle());
        assertEquals(url, updated.getUrl());
        assertNotNull(entity.getUpdatedAt());
        assertTrue(entity.getUpdatedAt().isAfter(entity.getCreatedAt()));
    }
}
