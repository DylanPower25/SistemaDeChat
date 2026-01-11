public class Main {
    public static void main(String[] args) {
        if (args.length < 2) {
            System.out.println();
            return;
        }

        String nombre = args[0];
        String rutaArchivo = args[1];

        Cliente cliente = new Cliente(rutaArchivo, nombre);
        cliente.iniciarComunicacion();

        cliente.recibirEntrada();
    }
}
