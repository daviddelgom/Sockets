import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.*;
import java.util.Iterator;
import java.util.Set;

public class NginxServer {
    public static void main(String[] args) throws IOException {
        int puerto = 8081;
        Selector selector = Selector.open();
        ServerSocketChannel serverSocketChannel = ServerSocketChannel.open();
        
        serverSocketChannel.bind(new InetSocketAddress("127.0.0.1", puerto));
        serverSocketChannel.configureBlocking(false); 
        serverSocketChannel.register(selector, SelectionKey.OP_ACCEPT);

        System.out.println("Nginx Server (Modelo No Bloqueante - Event Loop) en puerto " + puerto);

        while (true) {
            selector.select(); // Se bloquea hasta una accion (espera eventos del SO)
            Set<SelectionKey> selectedKeys = selector.selectedKeys();
            Iterator<SelectionKey> iter = selectedKeys.iterator();

            while (iter.hasNext()) {
                SelectionKey key = iter.next();

                if (key.isAcceptable()) {
                    ServerSocketChannel serverChannel = (ServerSocketChannel) key.channel();
                    SocketChannel clientChannel = serverChannel.accept();
                    clientChannel.configureBlocking(false); // IO no bloqueante
                    clientChannel.register(selector, SelectionKey.OP_READ);
                    System.out.println("Conexion entrante. Registrando evento de lectura.");
                }

                if (key.isReadable()) {
                    SocketChannel clientChannel = (SocketChannel) key.channel();
                    ByteBuffer buffer = ByteBuffer.allocate(1024);
                    int bytesRead = clientChannel.read(buffer);

                    if (bytesRead > 0) {
                        System.out.println("Nginx Event Loop procesando evento READ.");
                        String responseBody = "<h1>Respuesta desde Nginx Simulado (NIO Non-Blocking)</h1>";
                        String response = "HTTP/1.1 200 OK\r\n" +
                                "Content-Type: text/html\r\n" +
                                "Content-Length: " + responseBody.length() + "\r\n" +
                                "\r\n" +
                                responseBody;
                        
                        ByteBuffer writeBuffer = ByteBuffer.wrap(response.getBytes());
                        clientChannel.write(writeBuffer);
                        clientChannel.close(); // Cierra en modo simple
                    } else if (bytesRead == -1) {
                        clientChannel.close();
                    }
                }
                iter.remove(); // Limpia iterador
            }
        }
    }
}
