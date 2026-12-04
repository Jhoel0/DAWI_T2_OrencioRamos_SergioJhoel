package com.cibertec.dawi_t2.services;

import com.cibertec.dawi_t2.dtos.LibroDTO;
import com.cibertec.dawi_t2.dtos.LibroRequest;
import com.cibertec.dawi_t2.dtos.ReservaRequest;
import com.cibertec.dawi_t2.entity.LibroEntity;
import com.cibertec.dawi_t2.repositories.ILibroRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LibroServiceTest {
    @Mock
    private ILibroRepository iLibroRepository;

    private LibroService libroService;

    @BeforeEach
    void iniciar() {
        libroService = new LibroService(iLibroRepository);
    }

    private LibroEntity libro() {
        LibroEntity libro = new LibroEntity();
        libro.setId(1);
        libro.setTitulo("Clean Code");
        libro.setAutor("Robert C. Martin");
        libro.setIsbn("9780132350884");
        libro.setStock(10);
        return libro;
    }

    private LibroRequest datos(String isbn, int stock) {
        LibroRequest request = new LibroRequest();
        request.setTitulo("Clean Code");
        request.setAutor("Robert C. Martin");
        request.setIsbn(isbn);
        request.setStock(stock);
        return request;
    }

    private ReservaRequest reserva(int cantidad) {
        ReservaRequest request = new ReservaRequest();
        request.setCantidad(cantidad);
        return request;
    }

    @Test
    void listarLibros() {
        when(iLibroRepository.findAll()).thenReturn(List.of(libro(), libro()));
        List<LibroDTO> resultado = libroService.listarLibros();
        assertEquals(2, resultado.size());
        assertEquals("Clean Code", resultado.getFirst().getTitulo());
        verify(iLibroRepository).findAll();
    }

    @Test
    void buscarLibroExistente() {
        when(iLibroRepository.findById(1)).thenReturn(Optional.of(libro()));
        assertEquals("9780132350884", libroService.buscarLibro(1).getIsbn());
    }

    @Test
    void buscarLibroInexistente() {
        when(iLibroRepository.findById(50)).thenReturn(Optional.empty());
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> libroService.buscarLibro(50));
        assertEquals(404, ex.getStatusCode().value());
    }

    @Test
    void registrarLibroCorrecto() {
        LibroRequest request = datos("9780132350884", 10);
        when(iLibroRepository.save(any(LibroEntity.class))).thenAnswer(inv -> {
            LibroEntity entity = inv.getArgument(0);
            entity.setId(1);
            return entity;
        });
        LibroDTO resultado = libroService.registrarLibro(request);
        assertEquals(1, resultado.getId());
        assertEquals(10, resultado.getStock());
        verify(iLibroRepository).existsByIsbn("9780132350884");
    }

    @Test
    void registrarIsbnRepetido() {
        LibroRequest request = datos("9780132350884", 10);
        when(iLibroRepository.existsByIsbn("9780132350884")).thenReturn(true);
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> libroService.registrarLibro(request));
        assertEquals(409, ex.getStatusCode().value());
        verify(iLibroRepository, never()).save(any());
    }

    @Test
    void actualizarLibroCorrecto() {
        LibroEntity libro = libro();
        when(iLibroRepository.findById(1)).thenReturn(Optional.of(libro));
        when(iLibroRepository.save(libro)).thenReturn(libro);
        LibroRequest nuevos = datos("9780132350884", 5);
        nuevos.setTitulo("Libro actualizado");
        LibroDTO resultado = libroService.actualizarLibro(1, nuevos);
        assertEquals("Libro actualizado", resultado.getTitulo());
        assertEquals(5, resultado.getStock());
        verify(iLibroRepository).existsByIsbnAndIdNot("9780132350884", 1);
    }

    @Test
    void actualizarLibroInexistente() {
        when(iLibroRepository.findById(99)).thenReturn(Optional.empty());
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> libroService.actualizarLibro(99, datos("9780132350884", 5)));
        assertEquals(404, ex.getStatusCode().value());
    }

    @Test
    void actualizarConIsbnRepetido() {
        when(iLibroRepository.findById(1)).thenReturn(Optional.of(libro()));
        when(iLibroRepository.existsByIsbnAndIdNot("9781234567897", 1)).thenReturn(true);
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> libroService.actualizarLibro(1, datos("9781234567897", 10)));
        assertEquals(409, ex.getStatusCode().value());
        verify(iLibroRepository, never()).save(any());
    }

    @Test
    void eliminarLibroExistente() {
        LibroEntity libro = libro();
        when(iLibroRepository.findById(1)).thenReturn(Optional.of(libro));
        libroService.eliminarLibro(1);
        verify(iLibroRepository).delete(libro);
    }

    @Test
    void eliminarLibroInexistente() {
        when(iLibroRepository.findById(88)).thenReturn(Optional.empty());
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> libroService.eliminarLibro(88));
        assertEquals(404, ex.getStatusCode().value());
        verify(iLibroRepository, never()).delete(any());
    }

    @Test
    void reservarLibroCorrecto() {
        LibroEntity libro = libro();
        when(iLibroRepository.buscarParaReserva(1)).thenReturn(Optional.of(libro));
        when(iLibroRepository.save(libro)).thenReturn(libro);
        LibroDTO resultado = libroService.reservarLibro(1, reserva(3));
        assertEquals(7, resultado.getStock());
        verify(iLibroRepository).save(libro);
    }

    @Test
    void reservarLibroSinStock() {
        LibroEntity libro = libro();
        libro.setStock(0);
        when(iLibroRepository.buscarParaReserva(1)).thenReturn(Optional.of(libro));
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> libroService.reservarLibro(1, reserva(2)));
        assertEquals(409, ex.getStatusCode().value());
        verify(iLibroRepository, never()).save(any());
    }

    @Test
    void reservarMasDelStock() {
        when(iLibroRepository.buscarParaReserva(1)).thenReturn(Optional.of(libro()));
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> libroService.reservarLibro(1, reserva(12)));
        assertEquals(422, ex.getStatusCode().value());
        verify(iLibroRepository, never()).save(any());
    }

    @Test
    void reservarLibroInexistente() {
        when(iLibroRepository.buscarParaReserva(55)).thenReturn(Optional.empty());
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> libroService.reservarLibro(55, reserva(1)));
        assertEquals(404, ex.getStatusCode().value());
    }

    @Test
    void reservarCantidadIncorrecta() {
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> libroService.reservarLibro(1, reserva(0)));
        assertEquals(400, ex.getStatusCode().value());
        verifyNoInteractions(iLibroRepository);
    }

    @Test
    void reservarCantidadNula() {
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> libroService.reservarLibro(1, new ReservaRequest()));
        assertEquals(400, ex.getStatusCode().value());
    }

    @Test
    void filtrarLibros() {
        when(iLibroRepository.filtrarTitulo("Clean")).thenReturn(List.of(libro()));
        List<LibroDTO> resultado = libroService.filtrarTitulo("Clean");
        assertEquals(1, resultado.size());
        assertEquals("Clean Code", resultado.getFirst().getTitulo());
    }
}
