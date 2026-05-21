import java.io.File;
import java.io.Serializable;

public abstract class Ejercicio implements Serializable {
    private static final long serialVersionUID = 2L;
    protected String nombre, pasosTecnica;
    
    public Ejercicio(String nombre, String pasosTecnica) { 
        this.nombre = nombre; this.pasosTecnica = pasosTecnica; 
    }
    
    public String getNombre() { return nombre; }
    public String getPasosTecnica() { return pasosTecnica; }
    public abstract String obtenerGuiaEjecucion();
    
    public String obtenerRutaVideoLocal() {
        String n = this.nombre.toLowerCase();
        String base = "cardio"; 
        if (n.contains("sentadilla") || n.contains("prensa") || n.contains("hack")) base = "sentadilla";
        else if (n.contains("zancada") || n.contains("rumano") || n.contains("femoral") || n.contains("puente") || n.contains("hip thrust")) base = "zancada";
        else if (n.contains("banca") || n.contains("flexion") || n.contains("plana") || n.contains("lagartija")) base = "pecho_plano";
        else if (n.contains("inclinado") || n.contains("cruce") || n.contains("apertura")) base = "pecho_inclinado";
        else if (n.contains("dominada") || n.contains("jalon") || n.contains("pullover")) base = "espalda_vertical";
        else if (n.contains("remo") || n.contains("muerto")) base = "espalda_horizontal";
        else if (n.contains("militar") || n.contains("lateral") || n.contains("frontal") || n.contains("pajaro")) base = "hombros";
        else if (n.contains("biceps") || n.contains("curl") || n.contains("martillo")) base = "bicep";
        else if (n.contains("triceps") || n.contains("fondo") || n.contains("frances") || n.contains("tiron") || n.contains("copa")) base = "tricep";
        else if (n.contains("crunch") || n.contains("plancha") || n.contains("elevacion") || n.contains("rueda")) base = "abdomen";

        for (String ruta : new String[]{"media/" + base + ".mp4", "src/media/" + base + ".mp4"}) {
            File file = new File(ruta);
            if (file.exists()) return file.toURI().toString();
        }
        return "ARCHIVO_NO_ENCONTRADO"; 
    }
    @Override public String toString() { return this.nombre; }
}