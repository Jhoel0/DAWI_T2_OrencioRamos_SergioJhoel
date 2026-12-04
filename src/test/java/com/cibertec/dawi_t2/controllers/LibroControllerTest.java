package com.cibertec.dawi_t2.controllers;

import com.cibertec.dawi_t2.dtos.LibroDTO;
import com.cibertec.dawi_t2.dtos.LibroRequest;
import com.cibertec.dawi_t2.dtos.ReservaRequest;
import com.cibertec.dawi_t2.services.ILibroService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LibroControllerTest {
    @Mock
    private ILibroService iLibroService;
    private LibroController libroController;

    @BeforeEach
    void iniciar() {
        libroController = new LibroController(iLibroService);
    }

    @Test
    void listar() {
        when(iLibroService.listarLibros()).thenReturn(List.of(new LibroDTO()));
        assertEquals(200, libroController.listarLibros().getStatusCode().value());
        assertEquals(1, libroController.listarLibros().getBody().size());
    }

    @Test
    void buscar() {
        when(iLibroService.buscarLibro(1)).thenReturn(new LibroDTO());
        assertEquals(200, libroController.buscarLibro(1).getStatusCode().value());
    }

    @Test
    void registrar() {
        LibroRequest request = new LibroRequest();
        when(iLibroService.registrarLibro(request)).thenReturn(new LibroDTO());
        ResponseEntity<LibroDTO> response = libroController.registrarLibro(request);
        assertEquals(201, response.getStatusCode().value());
    }

    @Test
    void actualizar() {
        LibroRequest request = new LibroRequest();
        when(iLibroService.actualizarLibro(1, request)).thenReturn(new LibroDTO());
        assertEquals(200, libroController.actualizarLibro(1, request).getStatusCode().value());
    }

    @Test
    void eliminar() {
        assertEquals(204, libroController.eliminarLibro(1).getStatusCode().value());
        verify(iLibroService).eliminarLibro(1);
    }

    @Test
    void reservar() {
        ReservaRequest request = new ReservaRequest();
        when(iLibroService.reservarLibro(1, request)).thenReturn(new LibroDTO());
        assertEquals(200, libroController.reservarLibro(1, request).getStatusCode().value());
    }

    @Test
    void filtrar() {
        when(iLibroService.filtrarTitulo("Java")).thenReturn(List.of());
        assertEquals(200, libroController.filtrarTitulo("Java").getStatusCode().value());
        verify(iLibroService).filtrarTitulo("Java");
    }
}
