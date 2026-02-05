package com.alura.Buscador.de.Libros.principal;

import com.alura.Buscador.de.Libros.model.Autor;
import com.alura.Buscador.de.Libros.model.DatosGutendex;
import com.alura.Buscador.de.Libros.model.DatosLibro;
import com.alura.Buscador.de.Libros.model.Libro;
import com.alura.Buscador.de.Libros.repository.AutorRepository;
import com.alura.Buscador.de.Libros.repository.LibroRepository;
import com.alura.Buscador.de.Libros.service.ConsumoAPI;
import com.alura.Buscador.de.Libros.service.ConvierteDatos;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class Principal {

    private static final String URL_BASE = "https://gutendex.com/books/";
    private ConsumoAPI consumoAPI = new ConsumoAPI();
    private ConvierteDatos conversor = new ConvierteDatos();
    private Scanner teclado = new Scanner(System.in);
    private LibroRepository libroRepository;
    private AutorRepository autorRepository;

    public Principal(LibroRepository libroRepository, AutorRepository autorRepository) {
        this.libroRepository = libroRepository;
        this.autorRepository = autorRepository;
    }

    public void muestraElMenu() {
        var opcion = -1;
        while (opcion != 0) {
            var menu = """
                    
                    ---------------------------------
                    ELIGE UNA OPCIÓN:
                    1 - Buscar libro por título
                    2 - Listar libros registrados
                    3 - Listar autores registrados
                    4 - Listar autores vivos en un determinado año
                    5 - Listar libros por idioma
                    0 - Salir
                    ---------------------------------
                    """;
            System.out.println(menu);
            try {
                opcion = teclado.nextInt();
                teclado.nextLine();
            } catch (Exception e) {
                System.out.println("Opción inválida (ingrese un número)");
                teclado.nextLine();
                continue;
            }

            switch (opcion) {
                case 1:
                    buscarLibroWeb();
                    break;
                case 2:
                    listarLibrosRegistrados();
                    break;
                case 3:
                    listarAutoresRegistrados();
                    break;
                case 4:
                    listarAutoresVivos();
                    break;
                case 5:
                    listarLibrosPorIdioma();
                    break;
                case 0:
                    System.out.println("Cerrando la aplicación...");
                    break;
                default:
                    System.out.println("Opción inválida");
            }
        }
    }

    // OPCIÓN 1: BUSCAR EN WEB Y GUARDAR (Ya la tenías)
    private void buscarLibroWeb() {
        System.out.println("Ingrese el nombre del libro que desea buscar:");
        var tituloLibro = teclado.nextLine();
        var json = consumoAPI.obtenerDatos(URL_BASE + "?search=" + tituloLibro.replace(" ", "+"));
        var datosBusqueda = conversor.obtenerDatos(json, DatosGutendex.class);

        if (datosBusqueda != null && datosBusqueda.resultados() != null && !datosBusqueda.resultados().isEmpty()) {
            DatosLibro datosLibro = datosBusqueda.resultados().get(0);

            // --- VALIDACIÓN DE DUPLICADOS ---
            // Antes de hacer nada, preguntamos a la BD si el libro ya existe
            Optional<Libro> libroExistente = libroRepository.findByTitulo(datosLibro.titulo());

            if (libroExistente.isPresent()) {
                System.out.println("\n-------------------------------------------");
                System.out.println("⚠️ ALERTA: El libro ya existe en la Base de Datos");
                System.out.println("No se puede guardar nuevamente: " + datosLibro.titulo());
                System.out.println("-------------------------------------------\n");
                // Terminamos aquí el método para no seguir ejecutando el guardado
                return;
            }

            // Si llegamos aquí, es porque NO existe. Procedemos a guardar normal.
            Libro libro = new Libro(datosLibro);
            System.out.println("\n----- LIBRO ENCONTRADO (Nuevo) -----");
            System.out.println(libro);
            System.out.println("------------------------------------");

            if (!datosLibro.autor().isEmpty()) {
                var datosAutor = datosLibro.autor().get(0);
                Autor autor;

                // Lógica del Autor (esta parte ya la tenías bien)
                Optional<Autor> autorExistente = autorRepository.findByNombre(datosAutor.nombre());

                if (autorExistente.isPresent()) {
                    autor = autorExistente.get();
                } else {
                    autor = new Autor(datosAutor);
                    autorRepository.save(autor);
                }

                libro.setAutor(autor);

                // Guardamos el libro (ahora seguro porque sabemos que no existe)
                libroRepository.save(libro);
                System.out.println(">> ¡Libro guardado exitosamente!");
            }
        } else {
            System.out.println("Libro no encontrado.");
        }
    }

    // OPCIÓN 2: LISTAR LIBROS REGISTRADOS
    private void listarLibrosRegistrados() {
        List<Libro> libros = libroRepository.findAll();
        if (libros.isEmpty()) {
            System.out.println("No hay libros registrados.");
        } else {
            System.out.println("\n----- LIBROS REGISTRADOS -----");
            libros.forEach(System.out::println);
            System.out.println("------------------------------");
        }
    }

    // OPCIÓN 3: LISTAR AUTORES REGISTRADOS
    private void listarAutoresRegistrados() {
        List<Autor> autores = autorRepository.findAll();
        if (autores.isEmpty()) {
            System.out.println("No hay autores registrados.");
        } else {
            System.out.println("\n----- AUTORES REGISTRADOS -----");
            autores.forEach(System.out::println);
            System.out.println("-------------------------------");
        }
    }

    // OPCIÓN 4: LISTAR AUTORES VIVOS EN UN AÑO
    private void listarAutoresVivos() {
        System.out.println("Ingrese el año vivo de autor(es) que desea buscar:");
        try {
            var anio = teclado.nextInt();
            teclado.nextLine();

            List<Autor> autoresVivos = autorRepository.autoresVivosEnDeterminadoAnio(anio);
            if (autoresVivos.isEmpty()) {
                System.out.println("No se encontraron autores vivos en el año " + anio);
            } else {
                System.out.println("\n--- AUTORES VIVOS EN " + anio + " ---");
                autoresVivos.forEach(System.out::println);
                System.out.println("--------------------------------");
            }
        } catch (Exception e) {
            System.out.println("Por favor, ingrese un año válido.");
            teclado.nextLine();
        }
    }

    // OPCIÓN 5: LISTAR LIBROS POR IDIOMA
    private void listarLibrosPorIdioma() {
        System.out.println("""
                Ingrese el idioma para buscar los libros:
                es - español
                en - inglés
                fr - francés
                pt - portugués
                """);
        var idioma = teclado.nextLine();
        List<Libro> librosPorIdioma = libroRepository.findByIdioma(idioma);

        if (librosPorIdioma.isEmpty()) {
            System.out.println("No hay libros registrados en ese idioma.");
        } else {
            System.out.println("\n--- LIBROS EN IDIOMA '" + idioma + "' ---");
            librosPorIdioma.forEach(System.out::println);
            System.out.println("-----------------------------------");
        }
    }
}