import java.io.*;
import java.net.*;
import java.nio.file.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class ApacheCompletoServer {
    private static int puerto = 80; // default
    private static String documentRoot = "";
    private static String customLog = "access.log";

    public static void main(String[] args) {
        cargarConfiguracion("httpd.conf");

        try (ServerSocket serverSocket = new ServerSocket(puerto)) {
            System.out.println("Servidor Apache Simulado escuchando en puerto " + puerto);
            System.out.println("DocumentRoot: " + documentRoot);

            while (true) {
                Socket cliente = serverSocket.accept();
                new Thread(new ProcesadorPeticiones(cliente)).start();
            }
        } catch (IOException e) {
            System.err.println("Error al iniciar el servidor Apache: " + e.getMessage());
        }
    }

    private static void cargarConfiguracion(String configFile) {
        try (BufferedReader br = new BufferedReader(new FileReader(configFile))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                if (linea.startsWith("Listen")) {
                    puerto = Integer.parseInt(linea.split(" ")[1]);
                } else if (linea.startsWith("DocumentRoot")) {
                    documentRoot = linea.split(" ")[1].replace("\"", "");
                } else if (linea.startsWith("CustomLog")) {
                    customLog = linea.split(" ")[1].replace("\"", "");
                }
            }
        } catch (Exception e) {
            System.out.println("Aviso: No se pudo cargar " + configFile + ", usando cfg por defecto.");
            documentRoot = "www";
            customLog = "access.log";
            puerto = 8080;
        }
    }

    static class ProcesadorPeticiones implements Runnable {
        private Socket socket;

        public ProcesadorPeticiones(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {
            try {
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                OutputStream out = socket.getOutputStream();
                PrintWriter writer = new PrintWriter(out, true);

                String peticion = in.readLine();
                if (peticion == null || peticion.isEmpty()) {
                    socket.close();
                    return;
                }

                String[] partes = peticion.split(" ");
                if (partes.length < 3) {
                    socket.close();
                    return;
                }

                String metodo = partes[0];
                String recurso = partes[1];
                
                logAccess(socket.getInetAddress().getHostAddress(), peticion);

                if (metodo.equals("GET")) {
                    if (recurso.equals("/")) recurso = "/index.html";
                    
                    File archivo = new File(documentRoot, recurso);
                    if (archivo.exists() && archivo.isFile()) {
                        byte[] contenido = Files.readAllBytes(archivo.toPath());
                        String contentType = "text/html";
                        if (recurso.endsWith(".css")) contentType = "text/css";
                        if (recurso.endsWith(".js")) contentType = "text/javascript";

                        writer.println("HTTP/1.1 200 OK");
                        writer.println("Content-Type: " + contentType);
                        writer.println("Content-Length: " + contenido.length);
                        writer.println("Connection: close");
                        writer.println();
                        writer.flush();
                        
                        out.write(contenido);
                        out.flush();
                    } else {
                        writer.println("HTTP/1.1 404 Not Found");
                        writer.println("Content-Type: text/html");
                        writer.println("Connection: close");
                        writer.println();
                        writer.println("<h1>404 Not Found</h1>");
                    }
                } else {
                    writer.println("HTTP/1.1 405 Method Not Allowed");
                    writer.println("Connection: close");
                    writer.println();
                }

                socket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private static synchronized void logAccess(String ip, String request) {
        try (FileWriter fw = new FileWriter(customLog, true);
             PrintWriter out = new PrintWriter(fw)) {
            String timestamp = new SimpleDateFormat("dd/MMM/yyyy:HH:mm:ss Z").format(new Date());
            String logMessage = ip + " - - [" + timestamp + "] \"" + request + "\" 200 -";
            out.println(logMessage);
            System.out.println("[LOG] " + logMessage);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
