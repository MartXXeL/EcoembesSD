package es.deusto.sd.ecoembes.client;

import java.io.*;
import java.net.Socket;

public class ContSocketClient {

    private final String host;
    private final int port;

    public ContSocketClient(String host, int port) {
        this.host = host;
        this.port = port;
    }

    /** Envia un mensaje JSON y recibe la respuesta */
    public String enviarMensaje(String json) {
        try (Socket socket = new Socket(host, port);
             BufferedWriter writer = new BufferedWriter(
                     new OutputStreamWriter(socket.getOutputStream()));
             BufferedReader reader = new BufferedReader(
                     new InputStreamReader(socket.getInputStream()))) {

            // enviar JSON
            writer.write(json);
            writer.newLine();
            writer.flush();

            // leer respuesta del servidor
            return reader.readLine();

        } catch (Exception e) {
            return "{\"error\":\"" + e.getMessage() + "\"}";
        }
    }
}
