package cl.duoc.vetgarrasybigotes.model;

public abstract   class Mascota implements Atendible{
    private int id;
    private String nombre;
    private double peso;
    private Propietario propietario;
    private boolean vacunasAlDia;
    private boolean consultaAgendada;

    public Mascota() {
    }

    public Mascota(int id, String nombre, double peso, Propietario propietario, boolean vacunasAlDia, boolean consultaAgendada) {
        this.id = id;
        this.nombre = nombre;
        this.peso = peso;
        this.propietario = propietario;
        this.vacunasAlDia = vacunasAlDia;
        this.consultaAgendada = consultaAgendada;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public double getPeso() {
        return peso;
    }

    public void setPeso(double peso) {
        this.peso = peso;
    }

    public Propietario getPropietario() {
        return propietario;
    }

    public void setPropietario(Propietario propietario) {
        this.propietario = propietario;
    }

    public boolean isVacunasAlDia() {
        return vacunasAlDia;
    }

    public void setVacunasAlDia(boolean vacunasAlDia) {
        this.vacunasAlDia = vacunasAlDia;
    }

    public boolean isConsultaAgendada() {
        return consultaAgendada;
    }

    public void setConsultaAgendada(boolean consultaAgendada) {
        this.consultaAgendada = consultaAgendada;
    }

    @Override
    public String toString() {
        return "Mascota{" +
                "id=" + id +
                ", nombre='" + nombre + '\'' +
                ", peso=" + peso +
                ", propietario=" + propietario +
                ", vacunasAlDia=" + vacunasAlDia +
                ", consultaAgendada=" + consultaAgendada +
                '}';
    }
}
