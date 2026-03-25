import java.io.*;
import java.net.*;

public class Cliente {
    public static void main(String[] args) {
        String host = "127.0.0.1";
        int puerto = args.length > 0 ? Integer.parseInt(args[0]) : 8080;

        try (Socket socket = new Socket(host, puerto);
                PrintWriter salida = new PrintWriter(socket.getOutputStream(), true);
                BufferedReader entrada = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

            System.out.println("Enviando peticion HTTP GET...");
            salida.println("GET / HTTP/1.1");
            salida.println("Host: " + host);
            salida.println();

            System.out.println("Respuesta Servidor:");
            String linea;
            while ((linea = entrada.readLine()) != null) {
                System.out.println(linea);
            }

        } catch (IOException e) {
            System.err.println("Error cliente HTTP: " + e.getMessage());
        }
    }
}
