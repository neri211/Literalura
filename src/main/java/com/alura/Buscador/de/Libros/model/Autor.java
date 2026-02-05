package com.alura.Buscador.de.Libros.model;

import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "autores")
public class Autor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String nombre;
    private Integer fechaNacimiento;
    private Integer fechaFallecimiento;

    // --- REQUISITO LAZY AQUÍ ---
    @OneToMany(mappedBy = "autor", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Libro> libros;

    public Autor(){} // Constructor vacío obligatorio para JPA

    public Autor(DatosAutor datosAutor){
        this.nombre = datosAutor.nombre();
        this.fechaNacimiento = datosAutor.fechaNacimiento();
        this.fechaFallecimiento = datosAutor.fechaFallecimiento();
    }

    // Getters, Setters y toString (puedes generarlos con Alt+Insert)
    // Omití el toString de la lista 'libros' para evitar bucles infinitos
    @Override
    public String toString() {
        return "Autor: " + nombre + " (" + fechaNacimiento + "-" + fechaFallecimiento + ")";
    }

    // ... (Agrega los Getters y Setters aquí si no usas Lombok)
}