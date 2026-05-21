public class EjercicioCardio extends Ejercicio {
    private static final long serialVersionUID = 1L;
    private int minutos; private String intensidad;
    public EjercicioCardio(String nombre, int minutos, String intensidad, String pasos) {
        super(nombre, pasos); this.minutos = minutos; this.intensidad = intensidad;
    }
    @Override public String obtenerGuiaEjecucion() { return "Duración: " + minutos + " min\nIntensidad IA: " + intensidad; }
}