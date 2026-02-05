package com.alura.Buscador.de.Libros.repository;

import com.alura.Buscador.de.Libros.model.Libro;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LibroRepository extends JpaRepository<Libro, Long> {
    Optional<Libro> findByTitulo(String titulo);

    List<Libro> findByIdioma(String idioma);
}