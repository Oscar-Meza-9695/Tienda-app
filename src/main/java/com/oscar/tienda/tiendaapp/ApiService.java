package com.oscar.tienda.tiendaapp;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class ApiService {
    //URL base de la api
    private static final String BASE_URL = "http://localhost:8080/api";

    //HTTPClient es el cliente HTTP de Java 11+
    private static final HttpClient client = HttpClient.newHttpClient();

    //Metodo para el login
    public static boolean login(String usuario, String password) {
        try {
            // Construimos el JSON manualmente
            String json = String.format(
                    "{\"usuario\":\"%s\",\"password\":\"%s\"}",
                    usuario, password
            );

            // Construimos la petición HTTP
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/auth/login"))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            // Enviamos la petición y obtenemos la respuesta
            HttpResponse<String> response = client.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

            // Si el status es 200 el login fue exitoso
            return response.statusCode() == 200;

        } catch (Exception e) {
            System.out.println("Error conectando con la API: " + e.getMessage());
            return false;
        }
    }

    //Obtencion de los getters
    public static String get(String endpoint){
        try{
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + endpoint))
                    .GET()
                    .build();
            HttpResponse<String> response = client.send(
                    request, HttpResponse.BodyHandlers.ofString()
            );
            if (response.statusCode() == 200) return response.body();
            return null;
        } catch (Exception e) {
            System.out.println("Error Get: " + e.getMessage());
            return null;
        }
    }

    //Post - crear datos
    public static String post(String endpoint, String json){
        try{
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + endpoint))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();
            HttpResponse<String> response = client.send(
                    request, HttpResponse.BodyHandlers.ofString()
            );
            if(response.statusCode() == 200) return response.body();
            return null;
        } catch (Exception e) {
            System.out.println("Error POST: "+ e.getMessage());
            return null;
        }
    }

    //Metod DELET eliminar datos
    public static void delete(String endpoint){
        try{
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + endpoint))
                    .DELETE()
                    .build();
            client.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (Exception e) {
            System.out.println("Error DELETE: " + e.getMessage());
        }
    }

    //Put
    public static String put(String endpoint, String json){
        try{
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL+endpoint))
                    .header("Content-Type", "application/json")
                    .PUT(HttpRequest.BodyPublishers.ofString(json))
                    .build();
            HttpResponse<String> response = client.send(
                    request, HttpResponse.BodyHandlers.ofString()
            );
            if(response.statusCode() == 200) return response.body();
            return null;
        } catch (Exception e) {
            System.out.println("Error PUT: "+e.getMessage());
            return null;
        }
    }
}
