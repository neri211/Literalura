package com.alura.Buscador.de.Libros.service; // Asegúrate de que el paquete coincida con tu estructura

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class ConsumoAPI {

    // Este método recibe la URL y devuelve el JSON (el texto de respuesta)
    public String obtenerDatos(String url) {

        // 1. HttpClient: Es el "cliente" o navegador que hará la petición
        HttpClient client = HttpClient.newHttpClient();

        // 2. HttpRequest: Aquí construimos la petición (a dónde vamos y qué queremos)
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url)) // Definimos la dirección web
                .build();

        HttpResponse<String> response = null;

        try {
            // 3. HttpResponse: Enviamos la petición y guardamos la respuesta
            response = client.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException | InterruptedException e) {
            // Si algo falla (no hay internet, url mala), imprimimos el error
            e.printStackTrace();
            // Retornamos null o lanzamos una excepción controlada
            return null;
        }

        // --- REQUISITO: Evitar NullPointerException ---
        // Verificamos que 'response' no sea nulo antes de intentar leerlo.
        // También podríamos checar si response.body() es nulo.
        if (response == null || response.body() == null) {
            throw new RuntimeException("Error: La respuesta de la API fue nula.");
        }

        // Si todo salió bien, devolvemos el cuerpo de la respuesta (el JSON crudo)
        return response.body();
    }
}