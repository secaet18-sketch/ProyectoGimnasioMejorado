import java.io.Serializable;
import java.util.*;

public class RutinaDiaria implements Serializable {
    private static final long serialVersionUID = 1L;
    private String diaAsignado, enfoqueDelDia; private List<Ejercicio> ejercicios = new ArrayList<>();
    public RutinaDiaria(String dia, String enf) { this.diaAsignado = dia; this.enfoqueDelDia = enf; }
    public void agregarEjercicio(Ejercicio ej) { ejercicios.add(ej); }
    public List<Ejercicio> getEjercicios() { return ejercicios; } 
    public String getDiaAsignado() { return diaAsignado; }
}