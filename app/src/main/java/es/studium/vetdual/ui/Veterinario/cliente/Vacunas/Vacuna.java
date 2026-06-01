package es.studium.vetdual.ui.Veterinario.cliente.Vacunas;

public class Vacuna {

    private int idVacuna;
    private String nombreVacuna;

    public Vacuna(int idVacuna, String nombreVacuna) {
        this.idVacuna = idVacuna;
        this.nombreVacuna = nombreVacuna;
    }

    public int getIdVacuna() {
        return idVacuna;
    }

    public String getNombreVacuna() {
        return nombreVacuna;
    }
}