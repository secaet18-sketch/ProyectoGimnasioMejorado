import java.io.Serializable;
import java.util.*;

public class Usuario implements Serializable {
    private static final long serialVersionUID = 6L;
    private String username, password, nombreReal, objetivoPrincipal, genero, nivelExperiencia;
    private int edad, rachaDisciplina; private double pesoActual, altura, imcActual;
    private Map<String, RutinaDiaria> planSemanal = new HashMap<>(); 
    private PlanNutricional dietaActual;

    public Usuario(String u, String p, String nombre, String obj, int ed, String gen, String exp, double peso, double alt) {
        this.username = u; this.password = p; this.nombreReal = nombre; this.objetivoPrincipal = obj; 
        this.edad = ed; this.genero = gen; this.nivelExperiencia = exp; this.pesoActual = peso; this.altura = alt;
        this.imcActual = peso / (alt * alt); this.rachaDisciplina = 0;
    }
    public void actualizarFisico(double nuevoPeso, boolean mantuvoDisciplina) {
        this.pesoActual = nuevoPeso; this.imcActual = nuevoPeso / (altura * altura);
        if(mantuvoDisciplina) this.rachaDisciplina++; else this.rachaDisciplina = 0; 
    }
    public void actualizarDatosPersonales(String pass, String obj, double p, double a) {
        this.password = pass; this.objetivoPrincipal = obj; this.pesoActual = p; this.altura = a; this.imcActual = p / (a * a);
    }
    public String getUsername() { return username; } public String getPassword() { return password; } public String getNombreReal() { return nombreReal; }
    public String getObjetivo() { return objetivoPrincipal; } public String getGenero() { return genero; } public String getNivelExperiencia() { return nivelExperiencia; }
    public int getEdad() { return edad; } public double getPesoActual() { return pesoActual; } public double getAltura() { return altura; }
    public double getImcActual() { return imcActual; } public int getRachaDisciplina() { return rachaDisciplina; }
    public void asignarRutina(RutinaDiaria r) { planSemanal.put(r.getDiaAsignado(), r); } public RutinaDiaria obtenerRutinaDelDia(String d) { return planSemanal.get(d); }
    public void asignarDieta(PlanNutricional d) { this.dietaActual = d; } public PlanNutricional getDietaActual() { return dietaActual; }
}