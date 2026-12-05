import java.util.ArrayList;

public class ArbolProductos {
    private NodoArbol raiz;

    public ArbolProductos() {
        raiz = null;
    }

    public boolean insertar(Producto producto) {
        if (producto == null || buscar(producto.getNombre()) != null) {
            return false;
        }
        raiz = insertar(raiz, producto);
        return true;
    }

    private NodoArbol insertar(NodoArbol actual, Producto producto) {
        if (actual == null) {
            return new NodoArbol(producto);
        }
        int cmp = producto.getNombre().compareToIgnoreCase(actual.getProducto().getNombre());
        if (cmp < 0) {
            actual.setIzquierdo(insertar(actual.getIzquierdo(), producto));
        } else {
            actual.setDerecho(insertar(actual.getDerecho(), producto));
        }
        return actual;
    }

    public Producto buscar(String nombre) {
        NodoArbol actual = raiz;
        while (actual != null) {
            int cmp = nombre.compareToIgnoreCase(actual.getProducto().getNombre());
            if (cmp == 0) return actual.getProducto();
            actual = (cmp < 0) ? actual.getIzquierdo() : actual.getDerecho();
        }
        return null;
    }

    public ArrayList<Producto> obtenerProductos() {
        ArrayList<Producto> lista = new ArrayList<>();
        inorden(raiz, lista);
        return lista;
    }

    private void inorden(NodoArbol nodo, ArrayList<Producto> lista) {
        if (nodo == null) return;
        inorden(nodo.getIzquierdo(), lista);
        lista.add(nodo.getProducto());
        inorden(nodo.getDerecho(), lista);
    }

    public String obtenerInventario() {
        if (raiz == null) return "El inventario está vacío.";

        StringBuilder sb = new StringBuilder();
        for (Producto p : obtenerProductos()) {
            sb.append(p).append("\n");
        }
        return sb.toString();
    }

    public void mostrarInventario() {
        System.out.println(obtenerInventario());
    }
}

