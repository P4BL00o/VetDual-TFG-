package es.studium.vetdual.ui.Veterinario.cliente;

public class Cliente {

    private int idCliente;
    private String nombre;
    private int numAnimales;
    private String foto;

    public Cliente(int idCliente, String nombre, int numAnimales, String foto) {
        this.idCliente = idCliente;
        this.nombre = nombre;
        this.numAnimales = numAnimales;
        this.foto = foto;
    }

    public int getIdCliente() {
        return idCliente;
    }

    public String getNombre() {
        return nombre;
    }

    public int getNumAnimales() {
        return numAnimales;
    }

    public String getFoto() {
        return foto;
    }
}