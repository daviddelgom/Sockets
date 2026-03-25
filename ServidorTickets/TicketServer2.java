import java.io.*;
import java.net.*;

public class TicketServer2 {
    private static int ticketActual = 1;

    public static void main(String[] args) {
        int puerto = 5002;

        try (ServerSocket serverSocket = new ServerSocket(puerto)) {
            System.out.println("Servidor de Tickets V2 (Concurrente Hilos) en " + puerto);

            while (true) {
                Socket socket = serverSocket.accept();
                new Thread(() -> handle(socket)).start();
            }
        } catch (IOException e) {
            System.err.println("Error al iniciar el servidor: " + e.getMessage());
        }
    }

    private static void handle(Socket socket) {
        try {
            System.out.println("Cliente atendiendose en Hilo: " + Thread.currentThread().getName());
            BufferedReader entrada = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter salida = new PrintWriter(socket.getOutputStream(), true);

            String peticion = entrada.readLine();
            if (peticion != null && peticion.equalsIgnoreCase("Dame ticket")) {
                salida.println("Ticket: " + ticketActual++);
            }

            socket.close();
        } catch (IOException e) {
            System.err.println("Error en cliente: " + e.getMessage());
        }
    }
}
