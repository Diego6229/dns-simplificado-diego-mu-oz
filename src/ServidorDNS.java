import java.io.*;
import java.net.Socket;
import java.net.ServerSocket;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Scanner;

public class ServidorDNS {

    private static final int PORT = 5000;

    private static HashMap<String, ArrayList<Registro>> registros = new HashMap<>();

    public static void main(String[] args) {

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
        //FASE 2
        if (linea.equalsIgnoreCase("LIST")) {

            String resultado = "150 Inicio listado\r\n";

            try {
                BufferedReader br = new BufferedReader(new FileReader("DNS.txt"));
                String list;

                while ((list = br.readLine()) != null) {
                    resultado += list + "\r\n";
                }

                resultado += "226 Fin listado";
                br.close();

                return resultado;

            } catch (Exception e) {
                return "500 Server error";
            }
        }
        //Fase_4
        String[] partesRegister = linea.split("\\s+");

        if (partesRegister.length == 4 && partesRegister[0].equalsIgnoreCase("REGISTER")) {
            String dominio = partesRegister[1];
            String tipo =  partesRegister[2];
            String valor = partesRegister[3];

            try{
                //Para guardarlo en el hashMap
                Registro nuevo = new Registro(dominio, tipo, valor);
                if (!registros.containsKey(dominio)) {
                    registros.put(dominio, new ArrayList<>());
                }
                registros.get(dominio).add(nuevo);


                //Para guardarlo en el fichero
                FileWriter escribir = new FileWriter("DNS.txt", true);
                escribir.write( "\n"+tipo+ " " +dominio + " " +valor  );
                escribir.close();

                return  "200 Record added";
            } catch (IOException e) {
                return "500 Server error";
            }
        }


        //FASE_3
        String[] partes = linea.split("\\s+");
        if (partes.length == 3 && partes[0].equalsIgnoreCase("LOOKUP")) {
            String tipo = partes[1];
            String dominio = partes[2];

            ArrayList<Registro> lista = registros.get(dominio);

            if (lista == null) {
                return "404 Not Found";
            }

            String resultado = "";

            for (Registro r : lista) {
                if (r.tipo.equalsIgnoreCase(tipo)) {
                    resultado += "200 " + r.valor + "\r\n";
                }
            }
            if (resultado.equals("")) {
                return "404 Not Found";
            }
            return resultado.trim();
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
