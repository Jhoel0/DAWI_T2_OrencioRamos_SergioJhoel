package com.cibertec.dawi_t2.dtos;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import jakarta.validation.ValidatorFactory;

import static org.junit.jupiter.api.Assertions.*;

class ValidacionesTest {
    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void iniciar() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void cerrar() {
        factory.close();
    }

    private LibroRequest datos() {
        LibroRequest request = new LibroRequest();
        request.setTitulo("Clean Code");
        request.setAutor("Robert C. Martin");
        request.setIsbn("9780132350884");
        request.setStock(10);
        return request;
    }

    @Test
    void libroCorrecto() {
        assertTrue(validator.validate(datos()).isEmpty());
    }

    @Test
    void tituloVacio() {
        LibroRequest request = datos();
        request.setTitulo("  ");
        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void autorVacio() {
        LibroRequest request = datos();
        request.setAutor("");
        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void isbnInvalido() {
        LibroRequest request = datos();
        request.setIsbn("1234");
        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void stockNegativo() {
        LibroRequest request = datos();
        request.setStock(-1);
        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void stockNulo() {
        LibroRequest request = datos();
        request.setStock(null);
        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void reservaCorrecta() {
        ReservaRequest request = new ReservaRequest();
        request.setCantidad(2);
        assertTrue(validator.validate(request).isEmpty());
    }

    @Test
    void reservaInvalida() {
        ReservaRequest request = new ReservaRequest();
        request.setCantidad(0);
        assertFalse(validator.validate(request).isEmpty());
    }
}
