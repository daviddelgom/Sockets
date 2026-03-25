import java.io.*;
import java.net.*;
import java.util.*;

public class TicketClientMulti {
    public static void main(String[] args) {
        int puerto = args.length > 0 ? Integer.parseInt(args[0]) : 5003;
        int maxClientes = 50;
        Set<String> ticketsSet = new HashSet<>();
        List<Thread> threads = new ArrayList<>();

        System.out.println("Lanzando " + maxClientes + " clientes concurrentes contra el puerto " + puerto);

        for (int i = 0; i < maxClientes; i++) {
            Thread t = new Thread(() -> {
                try (Socket socket = new Socket("127.0.0.1", puerto);
                     PrintWriter salida = new PrintWriter(socket.getOutputStream(), true);
                     BufferedReader entrada = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
                    
                    salida.println("Dame ticket");
                    String respuesta = entrada.readLine();
                    if (respuesta != null) {
                        synchronized(ticketsSet) {
                            if (!ticketsSet.add(respuesta)) {
                                System.out.println("¡TICKET REPETIDO DETECTADO! -> " + respuesta);
                            }
                        }
                    }
                } catch (IOException e) {
                    System.err.println("Error cliente: " + e.getMessage());
                }
            });
            threads.add(t);
        }
        
        for (Thread t : threads) { t.start(); }
        for (Thread t : threads) { 
            try { t.join(); } catch (Exception e) {}
        }
        
        System.out.println("Prueba terminada. Tickets distintos obtenidos: " + ticketsSet.size() + " / " + maxClientes);
    }
}
