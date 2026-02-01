import java.io.*;
import java.net.*;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.Scanner;

public class ClientMain {

    public static void main(String[] args) throws Exception {

        if (args.length != 2) {
            System.out.println("Uso: java ClientMain <IP> <puerto>");
            return;
        }

        String ip = args[0];
        int puerto = Integer.parseInt(args[1]);

        Scanner sc = new Scanner(System.in);
        System.out.print("Introduce el path del archivo: ");
        String path = sc.nextLine();

        byte[] archivo = Files.readAllBytes(Paths.get(path));

        Socket socket = new Socket(ip, puerto);
        DataOutputStream dos = new DataOutputStream(socket.getOutputStream());

        MessageDigest md = MessageDigest.getInstance("SHA-256");

        for (int i = 0; i < archivo.length; i += 16) {
            byte[] bloque = new byte[16];
            int len = Math.min(16, archivo.length - i);
            System.arraycopy(archivo, i, bloque, 0, len);

            byte lrc = calcularLRC(bloque);

            dos.write(0);
            dos.write(bloque);
            dos.writeByte(lrc);

            md.update(bloque);
        }

        byte[] hash = md.digest();
        dos.write(1);
        dos.writeInt(hash.length);
        dos.write(hash);

        dos.flush();
        socket.close();
        sc.close();
    }

    private static byte calcularLRC(byte[] datos) {
        byte lrc = 0;
        for (byte b : datos) {
            lrc ^= b;
        }
        return lrc;
    }
}
