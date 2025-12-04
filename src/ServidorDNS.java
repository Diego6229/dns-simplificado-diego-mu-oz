import java.io.*;
import java.net.Socket;
import java.net.ServerSocket;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Scanner;

public class ServidorDNS {

    private static final int PORT = 5053;

    // HashMap: dominio → lista de registros
    private static HashMap<String, ArrayList<Registro>> registros = new HashMap<>();

    public static void main(String[] args) {

        // 1. Cargar fichero
        cargarArchivo("DNS.txt");

        try {
            ServerSocket server = new ServerSocket(PORT);
            System.out.println("Servidor DNS iniciado en puerto " + PORT);

            while (true) {
                System.out.println("Esperando cliente...");
                Socket socket = server.accept();
                System.out.println("Cliente conectado");

                atenderCliente(socket);

                socket.close();
                System.out.println("Cliente desconectado");
            }

        } catch (IOException e) {
            System.out.println("ERROR iniciando servidor: " + e.getMessage());
        }
    }

    private static void atenderCliente(Socket socket) {
        try {
            BufferedReader entrada = new BufferedReader(
                    new InputStreamReader(socket.getInputStream())
            );

            BufferedWriter salida = new BufferedWriter(
                    new OutputStreamWriter(socket.getOutputStream())
            );

            String linea;

            while ((linea = entrada.readLine()) != null) {

                linea = linea.trim();

                if (linea.equalsIgnoreCase("EXIT")) {
                    break;
                }

                try {

                    String respuesta = procesarComando(linea);
                    salida.write(respuesta);
                    salida.newLine();
                    salida.flush();

                } catch (Exception e) {
                    // Si algo sale mal, siempre 500
                    salida.write("500 Server error");
                    salida.newLine();
                    salida.flush();
                }
            }

        } catch (IOException e) {
            System.out.println("Error con el cliente: " + e.getMessage());
        }
    }

    private static String procesarComando(String linea) {

        String[] partes = linea.split(" ");

        if (partes.length != 3 || !partes[0].equalsIgnoreCase("LOOKUP")) {
            return "400 Bad request";
        }

        String tipo = partes[1];
        String dominio = partes[2];

        // FASE 1: solo tipo A
        if (!tipo.equalsIgnoreCase("A")) {
            return "404 Not Found";
        }

        ArrayList<Registro> lista = registros.get(dominio);

        if (lista == null) {
            return "404 Not Found";
        }

        // devolver el primer registro tipo A
        for (Registro r : lista) {
            if (r.tipo.equalsIgnoreCase("A")) {
                return "200 " + r.valor;
            }
        }

        return "404 Not Found";
    }

    private static void cargarArchivo(String nombre) {
        File f = new File(nombre);

        if (!f.exists()) {
            System.out.println("No existe records.txt — BD vacía.");
            return;
        }

        try {
            Scanner sc = new Scanner(f);

            while (sc.hasNextLine()) {
                String linea = sc.nextLine().trim();
                if (linea.isEmpty() ) continue;

                String[] partes = linea.split("\\s+");
                if (partes.length < 3) continue;

                String dominio = partes[0];
                String tipo = partes[1];
                String valor = partes[2];

                Registro r = new Registro(dominio, tipo, valor);

                registros.putIfAbsent(dominio, new ArrayList<>());
                registros.get(dominio).add(r);
            }

            sc.close();
            System.out.println("Registros cargados: " + registros.size());

        } catch (Exception e) {
            System.out.println("Error leyendo fichero: " + e.getMessage());
        }
    }
}
