package com.alura.Buscador.de.Libros;

import com.alura.Buscador.de.Libros.principal.Principal;
import com.alura.Buscador.de.Libros.repository.AutorRepository;
import com.alura.Buscador.de.Libros.repository.LibroRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class BuscadorDeLibrosApplication implements CommandLineRunner {

	@Autowired // Esto le dice a Spring: "Inyéctame aquí el repositorio"
	private LibroRepository libroRepository;

	@Autowired
	private AutorRepository autorRepository;

	public static void main(String[] args) {
		SpringApplication.run(BuscadorDeLibrosApplication.class, args);
	}

	@Override
	public void run(String... args) throws Exception {
		// Pasamos los repositorios al constructor de Principal
		Principal principal = new Principal(libroRepository, autorRepository);
		principal.muestraElMenu();
	}
}