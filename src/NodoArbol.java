public class NodoArbol {
    private Producto producto;
    private NodoArbol izquierdo;
    private NodoArbol derecho;

    public NodoArbol(Producto producto) {
        this.producto = producto;
        this.izquierdo = null;
        this.derecho = null;
    }

    public Producto getProducto() { return producto; }
    public NodoArbol getIzquierdo() { return izquierdo; }
    public NodoArbol getDerecho() { return derecho; }

    public void setProducto(Producto producto) { this.producto = producto; }
    public void setIzquierdo(NodoArbol izquierdo) { this.izquierdo = izquierdo; }
    public void setDerecho(NodoArbol derecho) { this.derecho = derecho; }
}

