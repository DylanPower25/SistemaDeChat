import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;

public class Cliente {

    private String nombreCliente;
    private String direccionIP;
    private int puertoCliente;
    private Cliente clienteAnterior;
    private Cliente clienteSiguiente;
    private BufferedReader lectorAnterior;
    private PrintWriter escritorAnterior;
    private BufferedReader lectorSiguiente;
    private PrintWriter escritorSiguiente;
    private volatile boolean activo = true;

    public Cliente(String archivoClientes, String nombreBuscado) {
        try (BufferedReader lectorArchivo = new BufferedReader(new FileReader(archivoClientes))) {
            String linea;
            while ((linea = lectorArchivo.readLine()) != null) {
                String[] clientes = linea.split("/");

                for (int i = 0; i < clientes.length; i++) {
                    String[] detallesCliente = clientes[i].split(":");
                    if (detallesCliente[0].equalsIgnoreCase(nombreBuscado)) {
                        Cliente clienteActual = crearClienteDesdeDetalles(detallesCliente);
                        this.nombreCliente = clienteActual.getNombreCliente();
                        this.direccionIP = clienteActual.getDireccionIP();
                        this.puertoCliente = clienteActual.getPuertoCliente();
                        this.clienteAnterior = (i > 0) ? crearClienteDesdeDetalles(clientes[i - 1].split(":")) : null;
                        this.clienteSiguiente = (i < clientes.length - 1) ? crearClienteDesdeDetalles(clientes[i + 1].split(":")) : null;
                    }
                }
            }
        } catch (IOException e) {
            System.err.println(e.getMessage());
        }
    }

    public void iniciarComunicacion() {
        if (clienteAnterior != null) {
            iniciarComunicacionConAnterior();
        }
        if (clienteSiguiente != null) {
            iniciarComunicacionConSiguiente();
        }
/*
            if (clienteAnterior != null && clienteSiguiente.get(Cliente).get(this.nombreCliente) = null) {
    iniciarA();
            }

        if (clienteSiguiente != null && clienteAnterior.get(Cliente).get(this.nombreCliente) = null) {

            iniciarS();
        }
*/
    }

    public void recibirEntrada() {
        try (BufferedReader lectorEntrada = new BufferedReader(new InputStreamReader(System.in))) {
            String mensaje;
            while (activo) {
                mensaje = lectorEntrada.readLine();
                if (mensaje == null) {
                    break;
                }
                mensaje = this.nombreCliente + "-" + mensaje;
                if (clienteAnterior != null && escritorAnterior != null) {
                    escritorAnterior.println(mensaje);
                }
                if (clienteSiguiente != null && escritorSiguiente != null) {
                    escritorSiguiente.println(mensaje);
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private Cliente(String nombreCliente, String direccionIP, int puertoCliente) {
        this.nombreCliente = nombreCliente;
        this.direccionIP = direccionIP;
        this.puertoCliente = puertoCliente;
    }

    protected Cliente crearClienteDesdeDetalles(String[] detalles) {
        if (detalles.length >= 3) {
            int puerto = Integer.parseInt(detalles[2]);
            return new Cliente(detalles[0], detalles[1], puerto);
        }
        return null;
    }

    protected void iniciarComunicacionConSiguiente() {
        new Thread(() -> {
            try (Socket socketCliente = new Socket(this.clienteSiguiente.direccionIP, this.clienteSiguiente.puertoCliente)) {
                System.out.println("Conexión establecida con " + this.clienteSiguiente.nombreCliente);

                try (BufferedReader in = new BufferedReader(new InputStreamReader(socketCliente.getInputStream()));
                     PrintWriter out = new PrintWriter(socketCliente.getOutputStream(), true)) {

                    this.lectorSiguiente = in;
                    this.escritorSiguiente = out;

                    String mensaje;
                    while (activo && (mensaje = in.readLine()) != null) {
                        String[] partes = mensaje.split("-");
                        String remitente = partes[0];
                        String contenido = partes[1];
                        // Procesar el mensaje recibido
                    }
                }
            } catch (IOException e) {
                System.err.println("Error de conexión con " + this.clienteSiguiente.nombreCliente + ": " + e.getMessage());
            }
        }, "clienteSiguiente").start();
    }

    protected void iniciarComunicacionConAnterior() {
        new Thread(() -> {
            try (ServerSocket serverSocket = new ServerSocket(this.puertoCliente);
                 Socket socketAnterior = serverSocket.accept()) {

                System.out.println("Conexión establecida con " + this.clienteAnterior.getNombreCliente());

                try (BufferedReader in = new BufferedReader(new InputStreamReader(socketAnterior.getInputStream()));
                     PrintWriter out = new PrintWriter(socketAnterior.getOutputStream(), true)) {

                    this.lectorAnterior = in;
                    this.escritorAnterior = out;

                    String mensaje;
                    while (activo && (mensaje = in.readLine()) != null) {
                        String[] partes = mensaje.split("-");
                        if (!partes[1].equalsIgnoreCase(this.nombreCliente)) {
                            if (this.clienteSiguiente != null && escritorSiguiente != null) {
                                escritorSiguiente.println(mensaje);
                            }
                            continue;
                        }

                        StringBuilder contenido = new StringBuilder();
                        for (int i = 2; i < partes.length; i++) {
                            contenido.append(partes[i]);
                            if (i < partes.length - 1) {
                                contenido.append("-");
                            }
                        }
                        System.out.println(partes[0] + ": " + contenido);
                    }
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }, "clienteAnterior").start();
    }

    public void detenerComunicacion() {
        activo = false;
    }

    public String getNombreCliente() {
        return nombreCliente;
    }

    public String getDireccionIP() {
        return direccionIP;
    }

    public int getPuertoCliente() {
        return puertoCliente;
    }

    public Cliente getClienteAnterior() {
        return clienteAnterior;
    }

    public Cliente getClienteSiguiente() {
        return clienteSiguiente;
    }

    @Override
    public String toString() {
        return "Cliente{" +
                "nombreCliente='" + nombreCliente + '\'' +
                ", direccionIP='" + direccionIP + '\'' +
                ", puertoCliente=" + puertoCliente +
                ", clienteAnterior=" + (clienteAnterior != null ? clienteAnterior.getNombreCliente() : "null") +
                ", clienteSiguiente=" + (clienteSiguiente != null ? clienteSiguiente.getNombreCliente() : "null") +
                '}';
    }
}
