public class ListaProductos {

    private Nodo cabeza;

    public ListaProductos() {
        cabeza = null;
    }

    private boolean estaVacia() {
        return cabeza == null;
    }

    public int getTamano() {
        int contador = 0;
        Nodo aux = cabeza;
        while (aux != null) {
            contador++;
            aux = aux.siguiente;
        }
        return contador;
    }


    public void agregarProducto(Producto producto) {
        if (producto == null) return;
        Nodo nuevo = new Nodo(producto);
        if (estaVacia()) {
            cabeza = nuevo;
            return;
        }
        Nodo aux = cabeza;
        while (aux.siguiente != null) aux = aux.siguiente;
        aux.siguiente = nuevo;
    }

    // ===== INSERTAR =====

    public void insertarProductoInicio(String nombre, double precio, String categoria,
                                       String vencimiento, int cantidad) {
        Nodo nuevo = new Nodo(new Producto(nombre, precio, categoria, vencimiento, cantidad));
        nuevo.siguiente = cabeza;
        cabeza = nuevo;
    }

    public void insertarProductoFinal(String nombre, double precio, String categoria,
                                      String vencimiento, int cantidad) {
        Nodo nuevo = new Nodo(new Producto(nombre, precio, categoria, vencimiento, cantidad));
        if (estaVacia()) {
            cabeza = nuevo;
            return;
        }
        Nodo aux = cabeza;
        while (aux.siguiente != null) {
            aux = aux.siguiente;
        }
        aux.siguiente = nuevo;
    }

    // ===== BUSCAR =====

    public Producto buscarProducto(String nombre) {
        Nodo aux = cabeza;
        while (aux != null) {
            if (aux.producto.getNombre().equalsIgnoreCase(nombre)) {
                return aux.producto;
            }
            aux = aux.siguiente;
        }
        return null;
    }

    // ===== ELIMINAR =====

    public Producto eliminarProducto(String nombre) {
        if (estaVacia()) return null;

        if (cabeza.producto.getNombre().equalsIgnoreCase(nombre)) {
            Producto eliminado = cabeza.producto;
            cabeza = cabeza.siguiente;
            return eliminado;
        }

        Nodo anterior = cabeza;
        Nodo actual = cabeza.siguiente;
        while (actual != null) {
            if (actual.producto.getNombre().equalsIgnoreCase(nombre)) {
                anterior.siguiente = actual.siguiente;
                return actual.producto;
            }
            anterior = actual;
            actual = actual.siguiente;
        }
        return null;
    }

    // ===== MODIFICAR =====

    public boolean modificarProducto(String nombreActual, String nombre, double precio,
                                     String categoria, String vencimiento, int cantidad) {
        Producto p = buscarProducto(nombreActual);
        if (p == null) return false;

        p.setNombre(nombre);
        p.setPrecio(precio);
        p.setCategoria(categoria);
        p.setFechaVencimiento(vencimiento);
        p.setCantidad(cantidad);
        return true;
    }

    // ===== MOSTRAR =====

    public void mostrarLista() {
        System.out.println(obtenerLista());
    }

    public String obtenerLista() {
        if (estaVacia()) return "El inventario está vacío.";

        StringBuilder sb = new StringBuilder();
        Nodo aux = cabeza;
        while (aux != null) {
            sb.append(aux.producto).append("\n");
            aux = aux.siguiente;
        }
        return sb.toString();
    }

    // ===== REPORTE DE COSTOS =====

    public void reporteCostos() {
        System.out.println(obtenerReporteCostos());
    }

    public String obtenerReporteCostos() {
        if (estaVacia()) return "El inventario está vacío.";

        StringBuilder sb = new StringBuilder("Reporte de costos\n\n");
        double total = 0;
        Nodo aux = cabeza;
        while (aux != null) {
            Producto p = aux.producto;
            sb.append(p.getNombre())
                    .append(": ").append(p.getPrecio())
                    .append(" x ").append(p.getCantidad())
                    .append(" = ").append(p.costoTotal()).append("\n");
            total += p.costoTotal();
            aux = aux.siguiente;
        }
        sb.append("\nCosto total: ").append(total);
        return sb.toString();
    }

    /** Calcula el costo total de todos los productos de la lista. */
    public double obtenerTotal() {
        double total = 0;
        Nodo aux = cabeza;
        while (aux != null) {
            total += aux.producto.costoTotal();
            aux = aux.siguiente;
        }
        return total;
    }

    // ===== IMÁGENES =====

    public boolean agregarImagen(String nombre, String ruta) {
        Producto p = buscarProducto(nombre);
        if (p == null) return false;
        p.agregarImagen(ruta);
        return true;
    }
}
