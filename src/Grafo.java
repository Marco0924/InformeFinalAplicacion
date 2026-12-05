import java.util.*;

public class Grafo {

    // Atributos
    private final Map<String, List<Arista>> listaAdyacencia;

    // Constructor
    public Grafo() {
        listaAdyacencia = new LinkedHashMap<>(); // conserva el orden de inserción al mostrar el mapa
    }

    public void insertarVertice(String nuevaVertice) {
        if (nuevaVertice != null && !nuevaVertice.isBlank()) {
            listaAdyacencia.putIfAbsent(nuevaVertice.trim(), new ArrayList<>());
        }
    }

    public boolean insertarArista(String origen, String nuevoDestino, int pesoArista) {
        // 1. Validación de nulos y peso positivo (el peso debe ser positivo)
        if (origen == null || nuevoDestino == null || pesoArista <= 0) {
            return false;
        }
        origen = origen.trim();
        nuevoDestino = nuevoDestino.trim();

        // 2. No se permite una arista de un vértice hacia sí mismo
        if (origen.equals(nuevoDestino)) {
            return false;
        }
        // 3. No se permiten aristas repetidas
        if (existeArista(origen, nuevoDestino)) {
            return false;
        }

        insertarVertice(origen); // El algoritmo se asegura de agregar los vértices si son nuevos
        insertarVertice(nuevoDestino);
        // El algoritmo agrega la arista a ambos vértices involucrados
        listaAdyacencia.get(origen).add(new Arista(nuevoDestino, pesoArista));
        listaAdyacencia.get(nuevoDestino).add(new Arista(origen, pesoArista));
        return true;
    }


    /** Devuelve los nombres de todas las ubicaciones del grafo, en orden de inserción. */
    public List<String> obtenerVertices() {
        return new ArrayList<>(listaAdyacencia.keySet());
    }

    public boolean existeVertice(String nombre) {
        if (nombre == null) return false;
        return listaAdyacencia.containsKey(nombre.trim());
    }

    public boolean existeArista(String origen, String destino) {
        if (origen == null || destino == null) return false;
        for (Arista arista : obtenerVecinos(origen.trim())) {
            if (arista.getDestino().equals(destino.trim())) {
                return true;
            }
        }
        return false;
    }


    public List<Arista> obtenerVecinos(String nombre) {
        if (nombre == null) return new ArrayList<>();
        return listaAdyacencia.getOrDefault(nombre.trim(), new ArrayList<>());
    }


    public boolean estaConectado(String ubicacion) {
        if (!existeVertice(ubicacion)) {
            return false;
        }
        return !obtenerVecinos(ubicacion).isEmpty();
    }

    public void mostrarGrafo() {
        if (listaAdyacencia.isEmpty()) {
            System.out.println("El mapa no tiene ubicaciones.");
            return;
        }
        for (Map.Entry<String, List<Arista>> entry : listaAdyacencia.entrySet()) {
            System.out.print(entry.getKey() + " -> ");
            for (Arista arista : entry.getValue()) {
                System.out.print("(" + arista.getDestino() + ", " + arista.getPeso() + " km) ");
            }
            System.out.println();
        }
    }

    public ResultadoDijkstra dijkstra(String origen, String destino) {
        if (!existeVertice(origen) || !existeVertice(destino)) {
            return new ResultadoDijkstra(new ArrayList<>(), -1);
        }
        origen = origen.trim();
        destino = destino.trim();

        Map<String, Integer> distancias = new HashMap<>();
        Map<String, String> predecesores = new HashMap<>();

        algoritmoDijkstra(origen, distancias, predecesores);

        int distanciaFinal = distancias.getOrDefault(destino, Integer.MAX_VALUE);
        if (distanciaFinal == Integer.MAX_VALUE) {
            return new ResultadoDijkstra(new ArrayList<>(), -1);
        }

        List<String> camino = reconstruirCamino(origen, destino, predecesores);
        if (camino.isEmpty()) {
            return new ResultadoDijkstra(new ArrayList<>(), -1);
        }

        return new ResultadoDijkstra(camino, distanciaFinal);
    }

    public void algoritmoDijkstra(String inicio,
                                  Map<String, Integer> distancias,
                                  Map<String, String> predecesores) {
        // Validar si hay un inicio que no existe
        if (!existeVertice(inicio)) return;

        // Se inicializa una cola de prioridad (funcionalidad min-heap) para explorar los vértices
        PriorityQueue<Vertice> colaVertices = new PriorityQueue<>(Comparator.comparingInt(Vertice::getDistancia));

        // Inicialización
        for (String vertice : listaAdyacencia.keySet()) {
            distancias.put(vertice, Integer.MAX_VALUE);  // Inicialmente, todas las distancias son infinitas por defecto
            predecesores.put(vertice, null);
        }

        distancias.put(inicio, 0);  // La distancia al vértice de inicio es 0 por defecto
        colaVertices.add(new Vertice(inicio, 0));

        while (!colaVertices.isEmpty()) {
            Vertice v = colaVertices.poll();
            String verticeActual = v.getNombre();

            if (v.getDistancia() > distancias.get(verticeActual)) {
                continue;
            }

            // Explorar todos los vecinos
            for (Arista arista : listaAdyacencia.get(verticeActual)) {
                String vecino = arista.getDestino();
                int nuevaDistancia = distancias.get(verticeActual) + arista.getPeso();

                if (nuevaDistancia < distancias.get(vecino)) {
                    distancias.put(vecino, nuevaDistancia);
                    predecesores.put(vecino, verticeActual);
                    colaVertices.add(new Vertice(vecino, nuevaDistancia));
                }
            }
        }
    }

    public List<String> reconstruirCamino(String inicio, String destino, Map<String, String> predecesores) {
        List<String> camino = new ArrayList<>();

        for (String verticeActual = destino; verticeActual != null; verticeActual = predecesores.get(verticeActual)) {
            camino.add(verticeActual);
        }

        Collections.reverse(camino);
        if (camino.isEmpty()) return camino;
        if (camino.getFirst().equals(inicio)) {
            return camino;
        }

        return new ArrayList<>();
    }
}
