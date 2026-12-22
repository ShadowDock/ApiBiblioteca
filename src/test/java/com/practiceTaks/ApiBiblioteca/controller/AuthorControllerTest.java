package com.practiceTaks.ApiBiblioteca.controller;

import com.practiceTaks.ApiBiblioteca.domain.Author;
import com.practiceTaks.ApiBiblioteca.dtos.request.AuthorRequest;
import com.practiceTaks.ApiBiblioteca.dtos.response.AuthorResponse;
import com.practiceTaks.ApiBiblioteca.exception.BusinessException;
import com.practiceTaks.ApiBiblioteca.exception.ResourceNotFoundException;
import com.practiceTaks.ApiBiblioteca.service.AuthorService;
import com.practiceTaks.ApiBiblioteca.service.BookService;
import org.springframework.http.MediaType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;


import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthorController.class)
class AuthorControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthorService authorService;

    @MockitoBean
    private BookService bookService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void findById_shouldReturn404_whenAuthorDoesNotExists() throws Exception {
        // Arrange
        when(authorService.findById(99L)).thenThrow(new ResourceNotFoundException("Author 99 not found"));

        //Act + Assert
        mockMvc.perform(get("/authors/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Author 99 not found"));
    }

    @Test
    void create_shouldReturn400_whenAuthorIsInvalid() throws Exception {
        mockMvc.perform(post("/authors")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        { "name": "" }
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").exists());


        //Outra forma de fazer:

//        // Arrange
//        AuthorRequest request = new AuthorRequest("", null, null);
//
//        // Act + Assert
//        mockMvc.perform(post("/authors")
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(objectMapper.writeValueAsString(request)))
//                .andExpect(status().isBadRequest())
//                .andExpect(jsonPath("$.errors.name").exists());
    }

    @Test
    void create_shouldReturn201_whenAuthorIsValid() throws Exception {
        AuthorRequest authorRequest = new AuthorRequest("Ruby Rose", "Brazillian", null);

        AuthorResponse authorResponse = new AuthorResponse(1L, "Ruby Rose", "Brazillian", null);

        when(authorService.create(any())).thenReturn(authorResponse);

        mockMvc.perform(post("/authors")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(authorRequest)))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Ruby Rose"))
                .andExpect(jsonPath("$.nationality").value("Brazillian"))
                .andExpect(jsonPath("$.birthDate").isEmpty());

        verify(authorService).create(any());

    }

    @Test
    void delete_shouldReturn409_whenAuthorHasBooks() throws Exception {
        doThrow(new BusinessException("Author has book and cannot be deleted"))
                .when(authorService).deleteById(1L);

        mockMvc.perform(delete("/authors/1"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Author has book and cannot be deleted"));
    }


}
