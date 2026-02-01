import java.io.*;
import java.net.*;
import java.security.MessageDigest;
import java.util.Arrays;

public class ServerMain {

    public static void main(String[] args) throws Exception {

        if (args.length != 1) {
            System.out.println("Uso: java ServerMain <puerto>");
            return;
        }

        int puerto = Integer.parseInt(args[0]);
        ServerSocket serverSocket = new ServerSocket(puerto);

        System.out.println("Servidor listo para atender peticiones en el puerto " + puerto);

        while (true) {
            Socket cliente = serverSocket.accept();
            new Thread(new ClienteHandler(cliente)).start();
        }
    }
}

class ClienteHandler implements Runnable {

    private Socket socket;

    public ClienteHandler(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {
        try {
            InputStream in = socket.getInputStream();
            DataInputStream dis = new DataInputStream(in);

            ByteArrayOutputStream bufferArchivo = new ByteArrayOutputStream();
            MessageDigest md = MessageDigest.getInstance("SHA-256");

            while (true) {
                int tipo = dis.read();
                if (tipo == -1) break;

                if (tipo == 0) { // bloque de datos
                    byte[] bloque = new byte[16];
                    dis.readFully(bloque);
                    byte lrc = dis.readByte();

                    if (calcularLRC(bloque) != lrc) {
                        System.out.println("Error LRC. Bloque descartado.");
                        continue;
                    }

                    bufferArchivo.write(bloque);
                    md.update(bloque);

                } else if (tipo == 1) { // hash final
                    int len = dis.readInt();
                    byte[] hashCliente = new byte[len];
                    dis.readFully(hashCliente);

                    byte[] hashServidor = md.digest();

                    if (Arrays.equals(hashCliente, hashServidor)) {
                        System.out.println("HASH correcto. Transferencia válida.");
                    } else {
                        System.out.println("HASH incorrecto. Transferencia corrupta.");
                    }
                    break;
                }
            }

            socket.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private byte calcularLRC(byte[] datos) {
        byte lrc = 0;
        for (byte b : datos) {
            lrc ^= b;
        }
        return lrc;
    }
}
