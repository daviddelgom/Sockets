import java.io.*;
import java.net.*;

public class ChatServer {
    public static void main(String[] args) {
        int puerto = 5000;
        try (ServerSocket serverSocket = new ServerSocket(puerto)) {
            System.out.println("Servidor de Chat iniciado en el puerto " + puerto + "...");

            while (true) {
                try (Socket socket = serverSocket.accept();
                     BufferedReader entrada = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                     PrintWriter salida = new PrintWriter(socket.getOutputStream(), true)) {

                    System.out.println("Cliente conectado desde: " + socket.getInetAddress());

                    String mensajeRecibido;
                    while ((mensajeRecibido = entrada.readLine()) != null) {
                        System.out.println("Cliente dice: " + mensajeRecibido);
                        
                        if (mensajeRecibido.equalsIgnoreCase("EXIT")) {
                            System.out.println("Cierre ordenado solicitado por el cliente.");
                            salida.println("Desconectando...");
                            break;
                        }

                        salida.println("ECO: " + mensajeRecibido);
                    }
                    System.out.println("Cliente desconectado.\nEsperando nueva conexion...");
                } catch (IOException e) {
                    System.err.println("Error en la conexion con el cliente: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.err.println("Error al iniciar el servidor: " + e.getMessage());
        }
    }
}
