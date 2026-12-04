package com.cibertec.dawi_t2.controllers;

import com.cibertec.dawi_t2.dtos.LibroDTO;
import com.cibertec.dawi_t2.dtos.LibroRequest;
import com.cibertec.dawi_t2.dtos.ReservaRequest;
import com.cibertec.dawi_t2.services.ILibroService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/libros")
@RequiredArgsConstructor
public class LibroController {
    private final ILibroService iLibroService;

    @GetMapping
    public ResponseEntity<List<LibroDTO>> listarLibros() {
        return ResponseEntity.ok(iLibroService.listarLibros());
    }

    @GetMapping("/{id}")
    public ResponseEntity<LibroDTO> buscarLibro(@PathVariable Integer id) {
        return ResponseEntity.ok(iLibroService.buscarLibro(id));
    }

    @PostMapping
    public ResponseEntity<LibroDTO> registrarLibro(@RequestBody @Valid LibroRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(iLibroService.registrarLibro(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<LibroDTO> actualizarLibro(@PathVariable Integer id,
                                                     @RequestBody @Valid LibroRequest request) {
        return ResponseEntity.ok(iLibroService.actualizarLibro(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarLibro(@PathVariable Integer id) {
        iLibroService.eliminarLibro(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/reservas")
    public ResponseEntity<LibroDTO> reservarLibro(@PathVariable Integer id,
                                                   @RequestBody @Valid ReservaRequest request) {
        return ResponseEntity.ok(iLibroService.reservarLibro(id, request));
    }

    @GetMapping("/filtrar")
    public ResponseEntity<List<LibroDTO>> filtrarTitulo(@RequestParam String titulo) {
        return ResponseEntity.ok(iLibroService.filtrarTitulo(titulo));
    }
}
