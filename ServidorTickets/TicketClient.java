import java.io.*;
import java.net.*;

public class TicketClient {
    public static void main(String[] args) {
        // Uso: java TicketClient [puerto]
        int puerto = args.length > 0 ? Integer.parseInt(args[0]) : 5001; 
        String host = "127.0.0.1";

        try (Socket socket = new Socket(host, puerto);
             PrintWriter salida = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader entrada = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
             
            System.out.println("Conectado. Solicitando ticket a puerto " + puerto + "...");
            salida.println("Dame ticket");

            String respuesta = entrada.readLine();
            System.out.println("Respuesta Servidor: " + respuesta);

        } catch (IOException e) {
            System.err.println("Error conectado " + host + ":" + puerto + " -> " + e.getMessage());
        }
    }
}
