import java.io.*;
import java.net.*;
import java.util.concurrent.*;

public class TicketServer3 {
    private static int ticketActual = 1;
    private static final int THREADS = 10;
    
    public static void main(String[] args) {
        int puerto = 5003;
        ExecutorService pool = Executors.newFixedThreadPool(THREADS);

        try (ServerSocket serverSocket = new ServerSocket(puerto)) {
            System.out.println("Servidor de Tickets V3 (Pool p. Condicion de Carrera) en " + puerto);

            while (true) {
                Socket socket = serverSocket.accept();
                pool.execute(() -> handle(socket));
            }
        } catch (IOException e) {
            System.err.println("Error al iniciar el servidor: " + e.getMessage());
        }
    }

    private static void handle(Socket socket) {
        try {
            BufferedReader entrada = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter salida = new PrintWriter(socket.getOutputStream(), true);

            String peticion = entrada.readLine();
            if (peticion != null && peticion.equalsIgnoreCase("Dame ticket")) {
                int ticket = ticketActual;
                // Pequeña pausa para forzar condicion de carrera
                try { Thread.sleep(10); } catch (InterruptedException e) {}
                ticketActual = ticket + 1;

                salida.println("Ticket: " + ticket);
            }

            socket.close();
        } catch (IOException e) {
            System.err.println("Error en cliente: " + e.getMessage());
        }
    }
}
