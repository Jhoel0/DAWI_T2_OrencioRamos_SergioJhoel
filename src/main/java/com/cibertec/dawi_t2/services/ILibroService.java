package com.cibertec.dawi_t2.services;

import com.cibertec.dawi_t2.dtos.LibroDTO;
import com.cibertec.dawi_t2.dtos.LibroRequest;
import com.cibertec.dawi_t2.dtos.ReservaRequest;

import java.util.List;

public interface ILibroService {
    List<LibroDTO> listarLibros();
    LibroDTO buscarLibro(Integer id);
    LibroDTO registrarLibro(LibroRequest request);
    LibroDTO actualizarLibro(Integer id, LibroRequest request);
    void eliminarLibro(Integer id);
    LibroDTO reservarLibro(Integer id, ReservaRequest request);
    List<LibroDTO> filtrarTitulo(String titulo);
}
