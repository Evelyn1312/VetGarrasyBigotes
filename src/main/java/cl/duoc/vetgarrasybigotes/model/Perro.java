package cl.duoc.vetgarrasybigotes.model;

/**Atención canina Costo consulta: $20.000
 * si la mascota tiene vacunas al día tiene descuento de $5.000
 * De lo contrario consulta se cobra completa
 */
public class Perro extends Mascota{

    private static final double COSTO_BASE = 20000;
    private static final double DESCUENTO_VACUNAS = 5000;

    public Perro() {
    }

    public Perro(int id, String nombre, double peso,
                 Propietario propietario, boolean vacunasAlDia,
                 boolean consultaAgendada) {

        super(id, nombre, peso, propietario,
                vacunasAlDia, consultaAgendada);
    }

    @Override
    public double calcularValorConsulta() {
        if (isVacunasAlDia()){
            return COSTO_BASE - DESCUENTO_VACUNAS;

        }
        return COSTO_BASE;
    }
}
