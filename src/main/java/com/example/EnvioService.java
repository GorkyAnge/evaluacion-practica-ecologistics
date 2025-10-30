package com.example;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.apache.camel.Header;

public class EnvioService {
    private final List<Envio> envios = new ArrayList<>();

    // Método para cargar la lista inicial desde el CSV
    public void cargarEnvios(List<Envio> enviosIniciales) {
        envios.clear();
        envios.addAll(enviosIniciales);
        System.out.println("[INFO] Datos transformados y cargados en memoria. Total: " + envios.size());
    }

    // Método para GET /envios
    public List<Envio> getEnvios() {
        return envios;
    }

    // Método para GET /envios/{id}
    public Optional<Envio> getEnvioById(@Header("id") String id) {
        return envios.stream().filter(e -> e.getId().equals(id)).findFirst();
    }

    // Método para POST /envios
    public Envio addEnvio(Envio envio) {
        envios.add(envio);
        System.out.println("[INFO] Nuevo envío registrado: " + envio.getId());
        return envio;
    }
}
