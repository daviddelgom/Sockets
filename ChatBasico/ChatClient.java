import java.io.*;
import java.net.*;
import java.util.Scanner;

public class ChatClient {
    public static void main(String[] args) {
        String host = "127.0.0.1";
        int puerto = 5000;

        try (Socket socket = new Socket(host, puerto);
             BufferedReader entrada = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter salida = new PrintWriter(socket.getOutputStream(), true);
             Scanner scanner = new Scanner(System.in)) {

            System.out.println("Conectado al servidor de Chat en " + host + ":" + puerto);
            System.out.println("Escribe tus mensajes. Escribe 'EXIT' para cerrar la conexion.");

            Thread listenerThread = new Thread(() -> {
                try {
                    String respuesta;
                    while ((respuesta = entrada.readLine()) != null) {
                        System.out.println("Servidor: " + respuesta);
                        if (respuesta.equalsIgnoreCase("Desconectando...")) {
                            break;
                        }
                    }
                } catch (IOException e) {
                    System.out.println("Conexion cerrada.");
                }
            });
            listenerThread.start();

            while (true) {
                String mensaje = scanner.nextLine();
                salida.println(mensaje);

                if (mensaje.equalsIgnoreCase("EXIT")) {
                    break;
                }
            }
            
            listenerThread.join();
            System.out.println("Cierre ordenado completado.");

        } catch (IOException | InterruptedException e) {
            System.err.println("Error en el cliente de chat: " + e.getMessage());
        }
    }
}
