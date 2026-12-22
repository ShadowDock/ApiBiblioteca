package com.practiceTaks.ApiBiblioteca.controller;

import com.practiceTaks.ApiBiblioteca.dtos.request.BookRequest;
import com.practiceTaks.ApiBiblioteca.dtos.response.BookResponse;
import org.springframework.http.MediaType;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import tools.jackson.databind.ObjectMapper;
import com.practiceTaks.ApiBiblioteca.service.BookService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BookController.class)
class BookControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private BookService bookService;

    @Test
    void findAll_shouldPassFiltersToService() throws Exception {
        when(bookService.findAll(any(), any(), any(), any()))
                .thenReturn(Page.empty());

        mockMvc.perform(get("/books")
                .param("title", "DOM")
                .param("authorId", "1")
                .param("categoryId", "2"))
                .andExpect(status().isOk());

        verify(bookService).findAll(eq("DOM"), eq(1L), eq(2L), any(Pageable.class));
    }

    @Test
    void findAll_shouldReturnPageInJsonFormat() throws Exception {
        BookResponse bookResponse = new BookResponse(1L, "Memorias postumas", "99999", 1899,
                "Casmurro", Set.of("Classic"));

        Page<BookResponse> page = new PageImpl<>(
                List.of(bookResponse),
                PageRequest.of(0, 2),
                5
        );

        when(bookService.findAll(any(), any(), any(), any()))
                .thenReturn(page);

        mockMvc.perform(get("/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].title").value("Memorias postumas"))
                .andExpect(jsonPath("$.totalElements").value(5))
                .andExpect(jsonPath("$.totalPages").value(3));
    }

    @Test
    void create_shouldReturn400_whenCategoryIdIsNull() throws Exception {
        BookRequest bookRequest = new BookRequest("Memorias postumas", "99999", 1899, 3L,
                Set.of());

        mockMvc.perform(post("/books")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(bookRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.categoryId").exists());

        verify(bookService, never()).create(any());
    }
}
