import java.io.Serializable;

public class PlanNutricional implements Serializable {
    private static final long serialVersionUID = 1L;
    private int caloriasTotales, gramosProteina, gramosCarbohidratos; private double litrosAgua; private String detalleComidas;
    public PlanNutricional(int cal, int prot, int carbs, double agua, String det) {
        this.caloriasTotales = cal; this.gramosProteina = prot; this.gramosCarbohidratos = carbs; this.litrosAgua = agua; this.detalleComidas = det;
    }
    public int getCaloriasTotales() { return caloriasTotales; }
    public String obtenerPlanCompleto() { return "OBJETIVO CALÓRICO: " + caloriasTotales + " Kcal\nMACROS: " + gramosProteina + "g Proteína | " + gramosCarbohidratos + "g Carbo\nAGUA OBLIGATORIA: " + String.format("%.1f", litrosAgua) + " Lts\n\nMENÚ ESTRATÉGICO:\n" + detalleComidas; }
}