import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;

public class Main {
    public static void main(String[] args) throws IOException {
        Main main = new Main();
        main.init();
    }

    public void init() throws IOException {
        ServerSocket server = new ServerSocket(8080);
        boolean isAlive = true;
        while (isAlive){
            System.out.println("Esperando clientes...");
            Socket socket = server.accept();
            System.out.println("Cliente conectado");
            dispatchWorker(socket);
        }
    }

    public void dispatchWorker(Socket socket){
        new Thread(
            ()-> {
                try {
                    handleRequest(socket);
                } catch (IOException e){
                    throw new RuntimeException(e);
                }
            }
        ).start();
    }

    public void handleRequest(Socket socket) throws IOException {
        var reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        String line;
        while ((line = reader.readLine()) != null && !line.isEmpty()) {
            if(line.startsWith("GET")){
                var resource = line.split(" ")[1].replace("/", "");
                System.out.println("El cliente esta pidiendo: "+resource);
                sendResponse(socket, resource);
            }
        }
    }
    public void sendResponse(Socket socket, String resource) throws IOException {
        File res = new File("resources/" + (resource.isEmpty() ? "gato.html" : resource));

        BufferedOutputStream writer = new BufferedOutputStream(socket.getOutputStream());

        if (res.exists() && res.isFile()) {
            String contentType = getContentType(resource);

            FileInputStream fis = new FileInputStream(res);
            byte[] response = fis.readAllBytes();
            fis.close();

            String headers = "HTTP/1.1 200 OK\r\n" +
                    "Content-Type: " + contentType + "\r\n" +
                    "Content-Length: " + response.length + "\r\n" +
                    "Connection: close\r\n" +
                    "\r\n";

            writer.write(headers.getBytes());
            writer.write(response);

        } else {
            String response = "<html><body><h1>404 - Recurso no encontrado</h1></body></html>";
            String headers = "HTTP/1.1 404 Not Found\r\n" +
                    "Content-Type: text/html; charset=UTF-8\r\n" +
                    "Content-Length: " + response.length() + "\r\n" +
                    "Connection: close\r\n" +
                    "\r\n";

            writer.write(headers.getBytes());
            writer.write(response.getBytes());
        }

        writer.flush();
        writer.close();
        socket.close();
    }

    private String getContentType(String resource) {
        if (resource.endsWith(".html") || resource.endsWith(".htm")) return "text/html";
        if (resource.endsWith(".css")) return "text/css";
        if (resource.endsWith(".js")) return "application/javascript";
        if (resource.endsWith(".png")) return "image/png";
        if (resource.endsWith(".jpg") || resource.endsWith(".jpeg")) return "image/jpeg";
        if (resource.endsWith(".gif")) return "image/gif";
        if (resource.endsWith(".ico")) return "image/x-icon";
        return "application/octet-stream";
    }

}