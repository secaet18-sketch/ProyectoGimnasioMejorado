import java.io.Serializable;
import java.time.LocalDate;

public class EstadoFisico implements Serializable {
    private static final long serialVersionUID = 3L;
    private LocalDate fechaRegistro; private double pesoCalculado, imcCalculado;
    private String clasificacionMedica, recomendacionIA, snapshotDieta, analisisDetallado;

    public EstadoFisico(double p, double imc, String clasif, String rec, String snapDieta, String analisisExtenso) {
        this.fechaRegistro = LocalDate.now(); this.pesoCalculado = p; this.imcCalculado = imc;
        this.clasificacionMedica = clasif; this.recomendacionIA = rec; 
        this.snapshotDieta = snapDieta; this.analisisDetallado = analisisExtenso;
    }
    public String getClasificacion() { return clasificacionMedica; } public double getPeso() { return pesoCalculado; } public double getImc() { return imcCalculado; }
    public String getRecomendacion() { return recomendacionIA; } public String getSnapshotDieta() { return snapshotDieta; } 
    public LocalDate getFecha() { return fechaRegistro; } public String getAnalisisDetallado() { return analisisDetallado; }
    public String getDetalleCompleto() { return "Masa Corporal Evaluada: " + String.format("%.1f", pesoCalculado) + " kg\nIMC Calculado por IA: " + String.format("%.2f", imcCalculado) + "\nRango Clínico Actual: " + clasificacionMedica; }
}