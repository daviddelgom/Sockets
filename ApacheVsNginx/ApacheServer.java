import java.io.*;
import java.net.*;

public class ApacheServer {
    public static void main(String[] args) throws IOException {
        int puerto = 8080;
        try (ServerSocket serverSocket = new ServerSocket(puerto)) {
            System.out.println("Apache Server (Modelo Bloqueante de Hilos) en puerto " + puerto);

            while (true) {
                Socket socket = serverSocket.accept();
                new Thread(new Worker(socket)).start();
            }
        }
    }

    private static class Worker implements Runnable {
        private Socket socket;

        public Worker(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {
            try {
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true);

                String peticion = in.readLine();
                if (peticion != null) {
                    System.out.println("Apache Hilo " + Thread.currentThread().getName() + " procesando: " + peticion);
                    
                    try { Thread.sleep(500); } catch (Exception e) {} // Simula carga
                    
                    String respBody = "<h1>Respuesta desde Apache Simulado (Bloqueante)</h1>";
                    
                    out.println("HTTP/1.1 200 OK");
                    out.println("Content-Type: text/html");
                    out.println("Content-Length: " + respBody.length());
                    out.println();
                    out.println(respBody);
                }

                socket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}
