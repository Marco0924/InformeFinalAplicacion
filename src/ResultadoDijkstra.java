import java.util.Collections;
import java.util.List;

public class ResultadoDijkstra {

    private final List<String> camino;
    private final int distanciaTotal;

    public ResultadoDijkstra(List<String> camino, int distanciaTotal) {
        this.camino = camino;
        this.distanciaTotal = distanciaTotal;
    }

    public List<String> getCamino() {
        return Collections.unmodifiableList(camino);
    }

    public int getDistanciaTotal() {
        return distanciaTotal;
    }


    public boolean existeCamino() {
        return camino != null && !camino.isEmpty() && distanciaTotal >= 0;
    }

    @Override
    public String toString() {
        if (!existeCamino()) {
            return "No existe un camino disponible entre las ubicaciones indicadas.";
        }
        return "Camino más corto: " + String.join(" -> ", camino)
                + " | Distancia total: " + distanciaTotal + " km";
    }
}