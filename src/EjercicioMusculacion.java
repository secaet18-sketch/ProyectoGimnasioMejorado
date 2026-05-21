public class EjercicioMusculacion extends Ejercicio {
    private static final long serialVersionUID = 1L;
    private int series, repeticiones, descansoSegundos; private double pesoKg;
    public EjercicioMusculacion(String nombre, int series, int reps, double pesoKg, int descanso, String pasos) {
        super(nombre, pasos); this.series = series; this.repeticiones = reps; this.pesoKg = pesoKg; this.descansoSegundos = descanso;
    }
    public void adaptarProgresion(double vP, int vD) { this.pesoKg = Math.max(0, this.pesoKg + vP); this.descansoSegundos = Math.max(30, this.descansoSegundos + vD); }
    @Override public String obtenerGuiaEjecucion() { return "Series: " + series + " | Reps: " + repeticiones + "\nCarga: " + String.format("%.1f", pesoKg) + " kg | Descanso: " + descansoSegundos + " seg"; }
}