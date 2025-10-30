package com.example;

import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.main.Main;

import java.util.ArrayList;

public class App extends RouteBuilder {

    public static void main(String[] args) throws Exception {
        EnvioService envioService = new EnvioService();

        Main main = new Main();
        main.configure().addRoutesBuilder(new App());
        
        // Registrar el servicio en el registry
        main.bind("envioService", envioService);
        
        System.out.println("[INFO] Iniciando aplicación Camel...");
        main.run(args);
    }

    @Override
    public void configure() {

        // --- Configuración REST y OpenAPI (Basada en Taller 02) ---
        restConfiguration()
            .component("netty-http")
            .port(8081) // NOTA: Cambiar a 8080 si este puerto no está en uso
            .contextPath("/api")
            .apiContextPath("/api-doc")
            .apiProperty("api.title", "API de Envíos - EcoLogistics")
            .apiProperty("api.version", "1.0.0")
            .apiProperty("cors", "true");

        // --- Tarea 1 y 2: Ruta de Archivo a Memoria ---
        from("file:.?fileName=envios.csv&noop=true&initialDelay=1000")
            .routeId("file-to-memory")
            .log("[INFO] Archivo cargado: ${file:name}")
            .unmarshal().csv() // Deserializa CSV a List<List<String>>
            .process(exchange -> {
                // Procesar todo el CSV y convertir a lista de Envios
                @SuppressWarnings("unchecked")
                java.util.List<java.util.List<String>> rows = (java.util.List<java.util.List<String>>) exchange.getIn().getBody();
                ArrayList<Envio> envios = new ArrayList<>();
                
                for (int i = 0; i < rows.size(); i++) {
                    java.util.List<String> row = rows.get(i);
                    // Saltar la cabecera (primera fila)
                    if (i == 0 || row.get(0).equals("id_envio")) {
                        continue;
                    }
                    // Crear objeto Envio
                    Envio envio = new Envio();
                    envio.setId(row.get(0));
                    envio.setCliente(row.get(1));
                    envio.setDireccion(row.get(2));
                    envio.setEstado(row.get(3));
                    envios.add(envio);
                }
                
                exchange.getIn().setBody(envios);
            })
            .to("bean:envioService?method=cargarEnvios")
            .log("[INFO] Datos transformados a formato JSON (en memoria).");

        // --- Tarea 3: Definición de la API REST ---
        rest("/envios").description("API de Gestión de Envíos")
            .produces("application/json")
            .consumes("application/json")

            // GET /envios
            .get().description("Listar todos los envíos")
                .outType(Envio[].class)
                .to("direct:getEnvios")

            // POST /envios
            .post().description("Registrar un nuevo envío")
                .type(Envio.class)
                .outType(Envio.class)
                .to("direct:addEnvio");

        rest("/envios/{id}").description("Operaciones por ID de envío")
            .produces("application/json")
        
            // GET /envios/{id}
            .get().description("Obtener un envío por ID")
                .outType(Envio.class)
                .to("direct:getEnvioById");

        // Rutas directas para los endpoints REST
        from("direct:getEnvios")
            .log("[INFO] GET /api/envios - Consultando todos los envíos")
            .to("bean:envioService?method=getEnvios")
            .log("[INFO] Respuesta: ${body.size()} envíos encontrados")
            .marshal().json();

        from("direct:addEnvio")
            .log("[INFO] POST /api/envios - Recibiendo nuevo envío")
            .unmarshal().json(Envio.class)
            .log("[INFO] Datos recibidos: ID=${body.id}, Cliente=${body.cliente}")
            .to("bean:envioService?method=addEnvio")
            .log("[INFO] Nuevo envío registrado exitosamente")
            .marshal().json();

        from("direct:getEnvioById")
            .log("[INFO] GET /api/envios/${header.id} - Consultando envío por ID")
            .to("bean:envioService?method=getEnvioById(${header.id})")
            .process(exchange -> {
                // Extraer el valor del Optional
                @SuppressWarnings("unchecked")
                java.util.Optional<Envio> optional = exchange.getIn().getBody(java.util.Optional.class);
                if (optional != null && optional.isPresent()) {
                    exchange.getIn().setBody(optional.get());
                    exchange.getIn().setHeader("found", true);
                } else {
                    exchange.getIn().setHeader("CamelHttpResponseCode", 404);
                    exchange.getIn().setBody("{\"error\":\"Envío no encontrado\"}");
                    exchange.getIn().setHeader("found", false);
                }
            })
            .choice()
                .when(header("found").isEqualTo(true))
                    .log("[INFO] Envío encontrado: ID=${body.id}, Cliente=${body.cliente}")
                .otherwise()
                    .log("[WARN] Envío no encontrado: ID=${header.id}")
            .end()
            .marshal().json();

        // Log de inicio de API
        from("timer:api-start?repeatCount=1&delay=2000")
            .log("[INFO] API iniciada en puerto 8081. Documentación disponible en http://localhost:8081/api/api-doc");
    }
}
