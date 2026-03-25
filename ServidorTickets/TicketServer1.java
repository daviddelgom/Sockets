import java.io.*;
import java.net.*;

public class TicketServer1 {
    public static void main(String[] args) {
        int puerto = 5001;
        int ticketActual = 1;

        try (ServerSocket serverSocket = new ServerSocket(puerto)) {
            System.out.println("Servidor de Tickets V1 (Iterativo) en el puerto " + puerto);

            while (true) {
                try {
                    Socket socket = serverSocket.accept();
                    System.out.println("Cliente conectado: " + socket.getInetAddress());

                    BufferedReader entrada = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                    PrintWriter salida = new PrintWriter(socket.getOutputStream(), true);

                    String peticion = entrada.readLine();
                    if (peticion != null && peticion.equalsIgnoreCase("Dame ticket")) {
                        salida.println("Ticket: " + ticketActual++);
                    } else {
                        salida.println("Peticion no valida.");
                    }

                    socket.close();
                } catch (IOException e) {
                    System.err.println("Error procesando cliente: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.err.println("Error al iniciar el servidor: " + e.getMessage());
        }
    }
}
