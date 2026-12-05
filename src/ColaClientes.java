public class ColaClientes {

    private NodoCliente frente;
    private int tamano;

    public ColaClientes() {
        this.frente = null;
        this.tamano = 0;
    }

    public boolean estaVacia() {
        return frente == null;
    }

    public int getTamano() {
        return tamano;
    }


    public void insertarCliente(Cliente nuevoCliente) {
        if (nuevoCliente == null) return;

        NodoCliente nuevoNodo = new NodoCliente(nuevoCliente);

        if (estaVacia() ||
                nuevoCliente.getPrioridad() > frente.getCliente().getPrioridad()) {
            nuevoNodo.setSiguiente(frente);
            frente = nuevoNodo;
        } else {
            NodoCliente actual = frente;

            while (actual.getSiguiente() != null &&
                    actual.getSiguiente().getCliente().getPrioridad() >= nuevoCliente.getPrioridad()) {
                actual = actual.getSiguiente();
            }

            nuevoNodo.setSiguiente(actual.getSiguiente());
            actual.setSiguiente(nuevoNodo);
        }

        tamano++;
    }

    public Cliente atenderCliente() {
        if (estaVacia()) return null;

        Cliente clienteAtendido = frente.getCliente();
        frente = frente.getSiguiente();
        tamano--;
        return clienteAtendido;
    }

    public Cliente verFrente() {
        return estaVacia() ? null : frente.getCliente();
    }

    public void mostrarCola() {
        if (estaVacia()) {
            System.out.println("No hay clientes pendientes.");
            return;
        }

        System.out.println("Fila de clientes:");
        NodoCliente actual = frente;
        int posicion = 1;

        while (actual != null) {
            System.out.println(posicion + ". " + actual.getCliente());
            actual = actual.getSiguiente();
            posicion++;
        }
    }
}

