package es.deusto.sd.contsocket.server;

import es.deusto.sd.contsocket.service.PlantaServiceSocket;

import java.net.ServerSocket;
import java.net.Socket;

public class ContSocketServer {

    public static final int PORT = 9200;

    public static void main(String[] args) {

        System.out.println("=== Servidor ContSocket escuchando en puerto " + PORT + " ===");

        // ⬅️ Crear servicio UNA sola vez (mantiene memoria de los días)
        PlantaServiceSocket service = new PlantaServiceSocket();

        try (ServerSocket server = new ServerSocket(PORT)) {

            while (true) {
                Socket client = server.accept();
                System.out.println("Cliente conectado");

                // ⬅️ Ahora sí: pasamos Socket + Service
                new Thread(new ClientHandler(client, service)).start();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
