package com.cibertec.dawi_t2.configuration;

import com.cibertec.dawi_t2.dtos.ErrorResponse;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;

class GlobalExceptionHandlerTest {
    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    private MockHttpServletRequest peticion() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/api/libros/8");
        return request;
    }

    @Test
    void error404() {
        var response = handler.errorEstado(
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Libro no encontrado"), peticion());
        assertEquals(404, response.getStatusCode().value());
        assertEquals("/api/libros/8", response.getBody().getPath());
        assertNotNull(response.getBody().getTimestamp());
    }

    @Test
    void error409() {
        var response = handler.errorDuplicado(new DataIntegrityViolationException("duplicado"), peticion());
        assertEquals(409, response.getStatusCode().value());
        assertTrue(response.getBody().getMessage().contains("ISBN"));
    }

    @Test
    void error500() {
        var response = handler.errorGeneral(new IllegalStateException("prueba"), peticion());
        ErrorResponse error = response.getBody();
        assertEquals(500, response.getStatusCode().value());
        assertEquals("Internal Server Error", error.getError());
    }
}
