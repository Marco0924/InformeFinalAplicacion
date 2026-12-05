public class Tienda {

    private final ArbolProductos inventario;
    private final ColaClientes colaClientes;
    private final Grafo grafo;
    private String ubicacion;

    public Tienda(String ubicacion) {
        this.inventario = new ArbolProductos();
        this.colaClientes = new ColaClientes();
        this.grafo = new Grafo();
        this.setUbicacion(ubicacion);
        this.grafo.insertarVertice(this.ubicacion);
    }

    public ArbolProductos getInventario() {
        return inventario;
    }

    public ColaClientes getColaClientes() {
        return colaClientes;
    }

    public Grafo getGrafo() {
        return grafo;
    }

    public String getUbicacion() {
        return ubicacion;
    }

    public void setUbicacion(String ubicacion) {
        if (ubicacion == null || ubicacion.trim().isEmpty()) {
            this.ubicacion = "Tienda";
        } else {
            this.ubicacion = ubicacion.trim();
        }
        if (this.grafo != null) {
            this.grafo.insertarVertice(this.ubicacion);
        }
    }

    public boolean agregarProducto(Producto producto) {
        return inventario.insertar(producto);
    }

    public Producto buscarProducto(String nombre) {
        return inventario.buscar(nombre);
    }

    public boolean agregarCliente(Cliente cliente) {
        if (cliente == null) return false;
        // La ubicacion del cliente se registra automaticamente en el grafo al ingresar a la cola.
        if (cliente.getUbicacion() != null && !cliente.getUbicacion().trim().isEmpty()) {
            grafo.insertarVertice(cliente.getUbicacion());
        }
        colaClientes.insertarCliente(cliente);
        return true;
    }

    public boolean agregarAlCarrito(Cliente cliente, String nombreProducto, int cantidad) {
        if (cliente == null || nombreProducto == null || cantidad <= 0) {
            return false;
        }

        Producto productoInventario = inventario.buscar(nombreProducto);

        if (productoInventario == null || productoInventario.getCantidad() < cantidad) {
            return false;
        }

        Producto productoCarrito = new Producto(
                productoInventario.getNombre(),
                productoInventario.getPrecio(),
                productoInventario.getCategoria(),
                productoInventario.getFechaVencimiento(),
                cantidad
        );

        // Conserva las imágenes asociadas al producto.
        for (String imagen : productoInventario.getListaImagenes()) {
            productoCarrito.agregarImagen(imagen);
        }

        cliente.getCarro().agregarProducto(productoCarrito);

        // Descuenta del stock disponible.
        productoInventario.setCantidad(productoInventario.getCantidad() - cantidad);

        return true;
    }

    public Cliente procesarSiguienteCliente() {
        Cliente cliente = colaClientes.verFrente();

        if (cliente == null) {
            System.out.println("No hay clientes pendientes.");
            return null;
        }

        String ubicacionCliente = cliente.getUbicacion();
        if (ubicacionCliente == null || ubicacionCliente.trim().isEmpty()) {
            System.out.println("No se puede atender al cliente: no tiene una ubicacion registrada.");
            return null;
        }

        // Validacion requerida: no atender si la ubicacion del cliente esta desconectada.
        if (!grafo.estaConectado(ubicacionCliente)) {
            System.out.println("No se puede atender al cliente " + cliente.getNombre()
                    + " porque su ubicacion '" + ubicacionCliente + "' esta desconectada del grafo.");
            return null;
        }

        if (!grafo.existeVertice(ubicacion) || !grafo.estaConectado(ubicacion)) {
            System.out.println("No se puede atender al cliente porque la ubicacion de la tienda no esta conectada al grafo.");
            return null;
        }

        ResultadoDijkstra ruta = grafo.dijkstra(ubicacion, ubicacionCliente);
        if (!ruta.existeCamino()) {
            System.out.println("No se puede atender al cliente " + cliente.getNombre()
                    + " porque no existe un camino entre la tienda y su ubicacion.");
            return null;
        }

        cliente = colaClientes.atenderCliente();
        System.out.println(generarFactura(cliente, ruta));
        return cliente;
    }

    public String generarFactura(Cliente cliente, ResultadoDijkstra ruta) {
        if (cliente == null) {
            return "No se puede generar una factura sin cliente.";
        }

        StringBuilder factura = new StringBuilder();
        factura.append("\n========== FACTURA ==========\n");
        factura.append("Cliente: ").append(cliente.getNombre()).append("\n");
        factura.append("Identificacion: ").append(cliente.getIdentificacion()).append("\n");
        factura.append("Ubicacion: ").append(cliente.getUbicacion()).append("\n");
        factura.append("Tipo: ").append(cliente.getPrioridadTexto()).append("\n");
        factura.append("------------------------------\n");

        if (cliente.getCarro().getTamano() == 0) {
            factura.append("El carrito esta vacio.\n");
            factura.append("------------------------------\n");
            factura.append("TOTAL: \u20A10.00\n");
        } else {
            // Se usa el reporte de costos de la lista para detallar la compra.
            String reporte = cliente.getCarro().obtenerReporteCostos();
            factura.append(reporte).append("\n");
            factura.append("------------------------------\n");
            double total = calcularTotalCarrito(cliente);
            factura.append(String.format("TOTAL: \u20A1%.2f%n", total));
        }

        factura.append("------------------------------\n");
        factura.append("Ruta de entrega:\n");
        if (ruta != null && ruta.existeCamino()) {
            factura.append("Camino mas corto: ").append(String.join(" -> ", ruta.getCamino())).append("\n");
            factura.append("Distancia total: ").append(ruta.getDistanciaTotal()).append(" km\n");
        } else {
            factura.append("No existe un camino disponible entre la tienda y el cliente.\n");
        }
        factura.append("==============================");

        return factura.toString();
    }

    public double calcularTotalCarrito(Cliente cliente) {
        if (cliente == null) return 0;
        return cliente.getCarro().obtenerTotal();
    }

    public String obtenerInventario() {
        return inventario.obtenerInventario();
    }
}


