import java.io.*;
import java.net.*;
import java.util.concurrent.*;

public class TicketServer3Sync {
    private static int ticketActual = 1;
    private static final int THREADS = 10;
    
    public static void main(String[] args) {
        int puerto = 5004;
        ExecutorService pool = Executors.newFixedThreadPool(THREADS);

        try (ServerSocket serverSocket = new ServerSocket(puerto)) {
            System.out.println("Servidor de Tickets V3 (Synchronized) en " + puerto);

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
                int ticketAsignado;
                synchronized (TicketServer3Sync.class) {
                    ticketAsignado = ticketActual;
                    try { Thread.sleep(10); } catch (InterruptedException e) {}
                    ticketActual = ticketAsignado + 1;
                }
                salida.println("Ticket: " + ticketAsignado);
            }
            socket.close();
        } catch (IOException e) {
            System.err.println("Error en cliente: " + e.getMessage());
        }
    }
}
