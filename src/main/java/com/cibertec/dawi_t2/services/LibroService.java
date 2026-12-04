package com.cibertec.dawi_t2.services;

import com.cibertec.dawi_t2.dtos.LibroDTO;
import com.cibertec.dawi_t2.dtos.LibroRequest;
import com.cibertec.dawi_t2.dtos.ReservaRequest;
import com.cibertec.dawi_t2.entity.LibroEntity;
import com.cibertec.dawi_t2.repositories.ILibroRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LibroService implements ILibroService {
    private final ILibroRepository iLibroRepository;

    @Override
    public List<LibroDTO> listarLibros() {
        return iLibroRepository.findAll().stream()
                .map(this::convertirDTO)
                .toList();
    }

    @Override
    public LibroDTO buscarLibro(Integer id) {
        return convertirDTO(obtenerLibro(id));
    }

    @Override
    public LibroDTO registrarLibro(LibroRequest request) {
        if (iLibroRepository.existsByIsbn(request.getIsbn())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El ISBN ya esta registrado");
        }

        LibroEntity libro = new LibroEntity();
        copiarDatos(request, libro);
        return convertirDTO(iLibroRepository.save(libro));
    }

    @Override
    @Transactional
    public LibroDTO actualizarLibro(Integer id, LibroRequest request) {
        LibroEntity libro = obtenerLibro(id);
        if (iLibroRepository.existsByIsbnAndIdNot(request.getIsbn(), id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El ISBN pertenece a otro libro");
        }
        copiarDatos(request, libro);
        return convertirDTO(iLibroRepository.save(libro));
    }

    @Override
    public void eliminarLibro(Integer id) {
        LibroEntity libro = obtenerLibro(id);
        iLibroRepository.delete(libro);
    }

    @Override
    @Transactional
    public LibroDTO reservarLibro(Integer id, ReservaRequest request) {
        if (request == null || request.getCantidad() == null || request.getCantidad() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La cantidad debe ser mayor que cero");
        }

        LibroEntity libro = iLibroRepository.buscarParaReserva(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Libro no encontrado"));

        if (libro.getStock() == 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El libro no tiene stock disponible");
        }

        if (request.getCantidad() > libro.getStock()) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "La cantidad supera el stock disponible");
        }

        libro.setStock(libro.getStock() - request.getCantidad());
        return convertirDTO(iLibroRepository.save(libro));
    }

    @Override
    public List<LibroDTO> filtrarTitulo(String titulo) {
        return iLibroRepository.filtrarTitulo(titulo).stream()
                .map(this::convertirDTO)
                .toList();
    }

    private LibroEntity obtenerLibro(Integer id) {
        return iLibroRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Libro no encontrado"));
    }

    private void copiarDatos(LibroRequest request, LibroEntity libro) {
        libro.setTitulo(request.getTitulo());
        libro.setAutor(request.getAutor());
        libro.setIsbn(request.getIsbn());
        libro.setStock(request.getStock());
    }

    private LibroDTO convertirDTO(LibroEntity libro) {
        LibroDTO dto = new LibroDTO();
        dto.setId(libro.getId());
        dto.setTitulo(libro.getTitulo());
        dto.setAutor(libro.getAutor());
        dto.setIsbn(libro.getIsbn());
        dto.setStock(libro.getStock());
        return dto;
    }
}
