import java.io.*;
import java.net.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class TicketServer3Atomic {
    private static AtomicInteger ticketActual = new AtomicInteger(1);
    private static final int THREADS = 10;
    
    public static void main(String[] args) {
        int puerto = 5005;
        ExecutorService pool = Executors.newFixedThreadPool(THREADS);

        try (ServerSocket serverSocket = new ServerSocket(puerto)) {
            System.out.println("Servidor de Tickets V3 (Atomic) en " + puerto);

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
                try { Thread.sleep(10); } catch (InterruptedException e) {}
                
                int ticket = ticketActual.getAndIncrement();
                salida.println("Ticket: " + ticket);
            }

            socket.close();
        } catch (IOException e) {
            System.err.println("Error en cliente: " + e.getMessage());
        }
    }
}
