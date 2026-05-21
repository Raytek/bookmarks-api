package com.jetbrains.bookmarks;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;

import static org.hamcrest.Matchers.endsWith;
import static org.mockito.Mockito.*;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BookmarkController.class)
public class BookmarkControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BookmarkService bookmarkService;

    record BookmarkInfoStub(Long id, String title, String url) implements BookmarkInfo {
        @Override
        public Long getId() {
            return 0L;
        }

        @Override
        public String getTitle() {
            return "";
        }

        @Override
        public String getUrl() {
            return "";
        }

        @Override
        public Instant getCreatedAt() {
            return null;
        }
    }

    @Test
    void shouldReturnBookmarks() throws Exception {
        // Given
        var id = 1L;
        var title = "YouTube";
        var url = "https://www.youtube.com";
        var bookmark = new BookmarkInfoStub(
                id,
                title,
                url
        );

        when(bookmarkService.getBookmarks())
                .thenReturn(List.of(bookmark));

        // Then
        mockMvc.perform(get("/api/bookmarks"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(id))
                .andExpect(jsonPath("$[0].title").value(title))
                .andExpect(jsonPath("$[0].url").value(url));

        verify(bookmarkService).getBookmarks();
    }

    @Test
    void shouldReturnBookmarkById() throws Exception {
        // Given
        var id = 1L;
        var title = "YouTube";
        var url = "https://www.youtube.com";
        var bookmark = new BookmarkInfoStub(
                id,
                title,
                url
        );

        when(bookmarkService.getBookmarkById(id))
                .thenReturn(bookmark);

        // Then
        mockMvc.perform(get("/api/bookmarks/{id}", id))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().contentType(APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.title").value(title))
                .andExpect(jsonPath("$.url").value(url));

        verify(bookmarkService).getBookmarkById(id);
    }

    @Test
    void shouldReturnNotFoundWhenBookmarkDoesNotExist() throws Exception {
        // Given
        var id = 999L;

        when(bookmarkService.getBookmarkById(id))
                .thenThrow(new BookmarkNotFoundException("Bookmark not found"));

        // Then
        mockMvc.perform(get("/api/bookmarks/{id}", id))
                .andDo(print())
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Bookmark not found"));

        verify(bookmarkService).getBookmarkById(id);
    }

    @Test
    void shouldCreateBookmark() throws Exception {
        // Given
        var title = "YouTube";
        var url = "https://www.youtube.com";

        var bookmark = new Bookmark();
        bookmark.setId(1L);

        when(bookmarkService.createBookmark(title, url))
                .thenReturn(bookmark);

        var requestJson = """
            {
                "title": "YouTube",
                "url": "https://www.youtube.com"
            }
        """;

        // Then
        mockMvc.perform(post("/api/bookmarks")
                .contentType(APPLICATION_JSON)
                .content(requestJson))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/api/bookmarks/1")));

        verify(bookmarkService).createBookmark(title, url);
    }

    @Test
    void shouldReturnBadRequestWhenPayloadInvalid() throws Exception {
        var invalidJson = """
            {
                "title": "",
                "url": ""
            }
        """;

        // Given
        mockMvc.perform(post("/api/bookmarks")
                .contentType(APPLICATION_JSON)
                .content(invalidJson))
                .andDo(print())
                // Then
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());

        verifyNoInteractions(bookmarkService);
    }

    @Test
    void shouldUpdateBookmarkSuccessfully() throws Exception {
        // Given
        var id = 1L;
        var title = "YouTube";
        var url = "https://www.youtube.com";

        var requestJson = """
            {
                "title": "YouTube",
                "url": "https://www.youtube.com"
            }
        """;

        // Then
        mockMvc.perform(put("/api/bookmarks/{id}", id)
                        .contentType(APPLICATION_JSON)
                        .content(requestJson))
                .andDo(print())
                .andExpect(status().isNoContent());

        verify(bookmarkService).updateBookmark(id, title, url);
    }

    @Test
    void shouldReturnBadRequestWhenUpdatePayloadIsInvalid() throws Exception {
        var id = 1L;
        var invalidJson = """
            {
                "title": "",
                "url": ""
            }
        """;

        // Given
        mockMvc.perform(put("/api/bookmarks/{id}", id)
                        .contentType(APPLICATION_JSON)
                        .content(invalidJson))
                .andDo(print())
                // Then
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());

        verifyNoInteractions(bookmarkService);
    }

    @Test
    void shouldDeleteBookmark() throws Exception {
        // Given
        var id = 1L;

        // Then
        mockMvc.perform(delete("/api/bookmarks/{id}", id))
                .andExpect(status().isNoContent());

        verify(bookmarkService).deleteBookmark(id);
    }

    @Test
    void shouldReturnNotFoundWhenDeletingNonExistingBookmark() throws Exception {
        // Given
        var id = 999L;

        doThrow(new BookmarkNotFoundException("Bookmark not found"))
                .when(bookmarkService).deleteBookmark(id);

        // Then
        mockMvc.perform(delete("/api/bookmarks/{id}", id))
                .andExpect(status().isNotFound());

        verify(bookmarkService).deleteBookmark(id);
    }
}
