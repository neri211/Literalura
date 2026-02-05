package com.alura.Buscador.de.Libros.model;

import jakarta.persistence.*;

@Entity
@Table(name = "libros")
public class Libro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String titulo;

    @ManyToOne
    private Autor autor;

    private String idioma;
    private Double numeroDeDescargas;

    public Libro(){} // Constructor vacío obligatorio

    // Este constructor convierte tu RECORD (DatosLibro) a ENTIDAD (Libro)
    public Libro(DatosLibro datosLibro){
        this.titulo = datosLibro.titulo();
        this.idioma = datosLibro.idiomas().get(0); // Tomamos el primer idioma
        this.numeroDeDescargas = datosLibro.numeroDeDescargas();
    }

    // Getters, Setters y toString
    @Override
    public String toString() {
        return "Libro: " + titulo + " | Autor: " + (autor != null ? autor.toString() : "N/A");
    }

    public void setAutor(Autor autor) {
        this.autor = autor;
    }

    // ... (Agrega los Getters y Setters que faltan)
}