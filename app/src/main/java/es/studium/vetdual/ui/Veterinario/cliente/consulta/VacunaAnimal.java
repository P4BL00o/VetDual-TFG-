package es.studium.vetdual.ui.Veterinario.cliente.consulta;

public class VacunaAnimal {

    private int idVacuna;
    private String nombreVacuna;
    private String estado;
    private String fechaAplicada;
    private String proximaFecha;

    public VacunaAnimal(int idVacuna, String nombreVacuna, String estado, String fechaAplicada, String proximaFecha) {
        this.idVacuna = idVacuna;
        this.nombreVacuna = nombreVacuna;
        this.estado = estado;
        this.fechaAplicada = fechaAplicada;
        this.proximaFecha = proximaFecha;
    }

    public int getIdVacuna() {
        return idVacuna;
    }

    public String getNombreVacuna() {
        return nombreVacuna;
    }

    public String getEstado() {
        return estado;
    }

    public String getFechaAplicada() {
        return fechaAplicada;
    }

    public String getProximaFecha() {
        return proximaFecha;
    }
}