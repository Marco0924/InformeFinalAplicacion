import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

/**
 * Punto de entrada de la aplicación de gestión de inventarios.
 * Integra las estructuras de datos del proyecto:
 *  - Árbol binario de búsqueda
 *  - Lista enlazada
 *  - Cola de prioridad
 *  - Grafo ponderado no dirigido + Dijkstra
 */
public class Main {

    private static final String UBICACION_TIENDA = "San José";

    private static final Scanner scanner = new Scanner(System.in);
    private static final Tienda tienda = new Tienda(UBICACION_TIENDA);

    // ===== RUTINA PRINCIPAL =====

    public static void main(String[] args) {
        cargarMapaInicial();
        System.out.println("Bienvenido. La tienda está ubicada en: " + tienda.getUbicacion());
        menu();
        scanner.close();
    }

    // ===== DATOS INICIALES =====

    /**
     * Carga un mapa básico (distancias en km, aproximadas) para que el programa
     * pueda operarse desde el inicio. Hay rutas alternativas para que Dijkstra
     * tenga que elegir entre varios caminos.
     */
    private static void cargarMapaInicial() {
        Grafo mapa = tienda.getGrafo();

        mapa.insertarArista("San José", "Heredia", 11);
        mapa.insertarArista("San José", "Alajuela", 19);
        mapa.insertarArista("San José", "Cartago", 24);
        mapa.insertarArista("San José", "Puntarenas", 97);
        mapa.insertarArista("San José", "Pérez Zeledón", 134);
        mapa.insertarArista("Heredia", "Alajuela", 15);
        mapa.insertarArista("Heredia", "Limón", 147);
        mapa.insertarArista("Cartago", "Limón", 118);
        mapa.insertarArista("Cartago", "Turrialba", 30);
        mapa.insertarArista("Cartago", "Pérez Zeledón", 110);
        mapa.insertarArista("Alajuela", "San Carlos", 60);
        mapa.insertarArista("Alajuela", "Puntarenas", 80);
        mapa.insertarArista("Alajuela", "Liberia", 185);
        mapa.insertarArista("Puntarenas", "Liberia", 140);
    }

    // ===== MENÚ =====

    /** Muestra el menú en bucle hasta que el usuario elija salir. */
    public static void menu() {
        int opcion;
        do {
            System.out.println("\n===== GESTIÓN DE INVENTARIOS =====");
            System.out.println("--- Inventario ---");
            System.out.println(" 1. Insertar producto al inventario");
            System.out.println(" 2. Ver inventario");
            System.out.println("--- Clientes ---");
            System.out.println(" 3. Insertar cliente en la cola");
            System.out.println(" 4. Ver cola de clientes");
            System.out.println(" 5. Atender siguiente cliente");
            System.out.println("--- Mapa de entregas ---");
            System.out.println(" 6. Insertar ubicación (vértice)");
            System.out.println(" 7. Insertar ruta entre ubicaciones (arista)");
            System.out.println(" 8. Ver mapa");
            System.out.println(" 9. Salir");
            opcion = leerEntero("Seleccione una opción: ", 1, 9);

            switch (opcion) {
                case 1 -> insertarProducto();
                case 2 -> verInventario();
                case 3 -> insertarCliente();
                case 4 -> tienda.getColaClientes().mostrarCola();
                case 5 -> atenderCliente();
                case 6 -> insertarVertice();
                case 7 -> insertarArista();
                case 8 -> verMapa();
                case 9 -> System.out.println("Saliendo del sistema. ¡Hasta pronto!");
            }
        } while (opcion != 9);
    }

    // ===== INVENTARIO =====

    private static void insertarProducto() {
        System.out.println("\n--- Nuevo producto ---");
        String nombre = leerTexto("Nombre: ");
        double precio = leerDouble("Precio: ");
        String categoria = leerTexto("Categoría: ");
        String vencimiento = leerFecha("Fecha de vencimiento (AAAA-MM-DD): ");
        int cantidad = leerEntero("Cantidad: ", 1, Integer.MAX_VALUE);

        Producto producto = new Producto(nombre, precio, categoria, vencimiento, cantidad);
        if (tienda.agregarProducto(producto)) {
            System.out.println("Producto agregado al inventario.");
        } else {
            System.out.println("Ya existe un producto con ese nombre.");
        }
    }

    private static void verInventario() {
        System.out.println("\n--- Inventario ---");
        tienda.getInventario().mostrarInventario();
    }

    // ===== CLIENTES =====

    private static void insertarCliente() {
        if (tienda.getInventario().obtenerProductos().isEmpty()) {
            System.out.println("\nEl inventario está vacío. Agregue productos primero.");
            return;
        }

        System.out.println("\n--- Nuevo cliente ---");
        String nombre = leerTexto("Nombre: ");
        String id = leerTexto("Identificación: ");
        System.out.println("Prioridad: 1 = Básico, 2 = Afiliado, 3 = Premium");
        int prioridad = leerEntero("Prioridad: ", 1, 3);
        String ubicacion = leerUbicacionCliente();

        Cliente cliente = new Cliente(nombre, id, prioridad, ubicacion);
        llenarCarrito(cliente);

        // La ubicación del cliente se agrega como vértice del grafo al entrar a la cola.
        tienda.agregarCliente(cliente);
        System.out.println("Cliente agregado a la cola.");
    }

    /**
     * Pide la ubicación del cliente. Si coincide con una
     * ubicación existente se reutiliza; si es nueva se crea, pero queda desconectada
     * hasta que se le agregue una ruta desde el menú.
     */
    private static String leerUbicacionCliente() {
        System.out.println("Ubicaciones conocidas: " + String.join(", ", tienda.getGrafo().obtenerVertices()));
        String ingresada = leerTexto("Ubicación del cliente: ");
        String existente = buscarUbicacion(ingresada);
        if (existente != null) {
            return existente;
        }
        System.out.println("Aviso: '" + ingresada + "' es una ubicación nueva y no tiene rutas todavía. "
                + "El cliente no podrá ser atendido hasta conectarla (opción 7).");
        return ingresada;
    }

    /** Llena el carrito del cliente con productos disponibles en el inventario. */
    private static void llenarCarrito(Cliente cliente) {
        System.out.println("\nInventario disponible:");
        tienda.getInventario().mostrarInventario();

        while (true) {
            System.out.print("Producto a agregar (ENTER para terminar): ");
            String nombreProducto = scanner.nextLine().trim();
            if (nombreProducto.isEmpty()) {
                break;
            }
            int cantidad = leerEntero("Cantidad: ", 1, Integer.MAX_VALUE);

            if (tienda.agregarAlCarrito(cliente, nombreProducto, cantidad)) {
                System.out.println("Agregado al carrito.");
            } else {
                System.out.println("Producto inexistente o stock insuficiente.");
            }
        }
    }

    private static void atenderCliente() {
        Cliente atendido = tienda.procesarSiguienteCliente();
        // Si no se atendió pero hay clientes, el frente está bloqueado (sin conexión o sin ruta).
        if (atendido == null && !tienda.getColaClientes().estaVacia()) {
            System.out.println("Sugerencia: conecte esa ubicación con una ruta (opción 7) y vuelva a intentarlo.");
        }
    }

    // ===== MAPA DE ENTREGAS (GRAFO) =====

    private static void insertarVertice() {
        System.out.println("\n--- Nueva ubicación ---");
        String nombre = leerTexto("Nombre de la ubicación: ");

        if (buscarUbicacion(nombre) != null) {
            System.out.println("Esa ubicación ya existe en el mapa.");
            return;
        }
        tienda.getGrafo().insertarVertice(nombre);
        System.out.println("Ubicación '" + nombre + "' agregada. Conéctela con otras usando la opción 7.");
    }

    private static void insertarArista() {
        System.out.println("\n--- Nueva ruta ---");
        List<String> ubicaciones = tienda.getGrafo().obtenerVertices();
        if (ubicaciones.size() < 2) {
            System.out.println("Se necesitan al menos dos ubicaciones. Agréguelas con la opción 6.");
            return;
        }
        System.out.println("Ubicaciones disponibles: " + String.join(", ", ubicaciones));

        String origen = leerUbicacionExistente("Ubicación de origen: ");
        String destino = leerUbicacionExistente("Ubicación de destino: ");
        int distancia = leerEntero("Distancia en km: ", 1, Integer.MAX_VALUE);

        if (origen.equals(destino)) {
            System.out.println("Una ubicación no puede conectarse consigo misma.");
        } else if (tienda.getGrafo().existeArista(origen, destino)) {
            System.out.println("Ya existe una ruta entre " + origen + " y " + destino + ".");
        } else if (tienda.getGrafo().insertarArista(origen, destino, distancia)) {
            System.out.println("Ruta agregada: " + origen + " <-> " + destino + " (" + distancia + " km, en ambos sentidos).");
        } else {
            System.out.println("No se pudo agregar la ruta.");
        }
    }

    private static void verMapa() {
        System.out.println("\n--- Mapa (ubicación -> vecinos y distancia) ---");
        System.out.println("Ubicación de la tienda: " + tienda.getUbicacion());
        tienda.getGrafo().mostrarGrafo();
    }

    /** Busca una ubicación del grafo ignorando mayúsculas y espacios; devuelve null si no existe. */
    private static String buscarUbicacion(String nombre) {
        for (String ubicacion : tienda.getGrafo().obtenerVertices()) {
            if (ubicacion.equalsIgnoreCase(nombre.trim())) {
                return ubicacion;
            }
        }
        return null;
    }

    /** Repite la pregunta hasta que el usuario ingrese una ubicación que ya exista en el grafo. */
    private static String leerUbicacionExistente(String mensaje) {
        while (true) {
            String existente = buscarUbicacion(leerTexto(mensaje));
            if (existente != null) {
                return existente;
            }
            System.out.println("Esa ubicación no existe. Elija una de la lista o agréguela con la opción 6.");
        }
    }

    // ===== LECTURA DE DATOS VALIDADA =====

    private static String leerTexto(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String texto = scanner.nextLine().trim();
            if (!texto.isEmpty()) {
                return texto;
            }
            System.out.println("El valor no puede estar vacío.");
        }
    }

    private static int leerEntero(String mensaje, int min, int max) {
        while (true) {
            System.out.print(mensaje);
            try {
                int valor = Integer.parseInt(scanner.nextLine().trim());
                if (valor >= min && valor <= max) {
                    return valor;
                }
            } catch (NumberFormatException e) {
                // Se muestra el mensaje de error abajo.
            }
            System.out.println("Ingrese un número entero válido"
                    + (max == Integer.MAX_VALUE ? " (mayor o igual a " + min + ")." : " entre " + min + " y " + max + "."));
        }
    }

    private static double leerDouble(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            try {
                double valor = Double.parseDouble(scanner.nextLine().trim());
                if (valor > 0) {
                    return valor;
                }
            } catch (NumberFormatException e) {
                // Se muestra el mensaje de error abajo.
            }
            System.out.println("Ingrese un número mayor que 0.");
        }
    }

    private static String leerFecha(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String texto = scanner.nextLine().trim();
            try {
                LocalDate.parse(texto);
                return texto;
            } catch (DateTimeParseException e) {
                System.out.println("Formato inválido. Use AAAA-MM-DD.");
            }
        }
    }
}
