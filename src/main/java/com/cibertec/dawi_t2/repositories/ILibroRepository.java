package com.cibertec.dawi_t2.repositories;

import com.cibertec.dawi_t2.entity.LibroEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ILibroRepository extends JpaRepository<LibroEntity, Integer> {
    boolean existsByIsbn(String isbn);

    boolean existsByIsbnAndIdNot(String isbn, Integer id);

    @Query("select l from LibroEntity l where lower(l.titulo) like lower(concat('%', :titulo, '%'))")
    List<LibroEntity> filtrarTitulo(@Param("titulo") String titulo);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select l from LibroEntity l where l.id = :id")
    Optional<LibroEntity> buscarParaReserva(@Param("id") Integer id);
}
