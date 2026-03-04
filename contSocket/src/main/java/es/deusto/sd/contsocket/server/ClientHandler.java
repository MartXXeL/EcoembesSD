package es.deusto.sd.contsocket.server;

import es.deusto.sd.contsocket.protocol.SocketProtocol;
import es.deusto.sd.contsocket.service.PlantaServiceSocket;

import java.io.*;
import java.net.Socket;

public class ClientHandler implements Runnable {

    private final Socket socket;
    private final PlantaServiceSocket service;

    public ClientHandler(Socket socket, PlantaServiceSocket service) {
        this.socket = socket;
        this.service = service;
    }

    @Override
    public void run() {
        try (
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            BufferedWriter out = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()))
        ) {
            String msg = in.readLine();
            String respuesta = SocketProtocol.procesarMensaje(msg, service);

            out.write(respuesta);
            out.newLine();  
            out.flush();    

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
