import java.io.Serializable;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class Reporte implements Serializable {
    private static final long serialVersionUID = 4L;
    private LocalDate fecha; private String diaSemana; private int porcentajeCompletado;
    private List<String> realizados; private List<String> omitidos; private String dictamenCoach;

    public Reporte(String dia, int pct, List<String> realizados, List<String> omitidos, String dictamen) {
        this.fecha = LocalDate.now(); this.diaSemana = dia; this.porcentajeCompletado = pct;
        this.realizados = realizados; this.omitidos = omitidos; this.dictamenCoach = dictamen;
    }
    public String getResumen() { return fecha.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) + " - " + diaSemana + " | Rendimiento: " + porcentajeCompletado + "%"; }
    public int getPorcentaje() { return porcentajeCompletado; } public List<String> getRealizados() { return realizados; } 
    public List<String> getOmitidos() { return omitidos; } public String getDictamenCoach() { return dictamenCoach; }
}