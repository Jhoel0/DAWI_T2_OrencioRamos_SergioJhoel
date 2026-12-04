package com.cibertec.dawi_t2.dtos;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class LibroDTO {
    private Integer id;
    private String titulo;
    private String autor;
    private String isbn;
    private Integer stock;
}
