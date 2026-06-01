package es.studium.vetdual.ui.cliente;

public class MascotaCliente {

    private int idAnimal;
    private String nombre;
    private int edad;
    private String raza;
    private String foto;

    public MascotaCliente(int idAnimal, String nombre, int edad, String raza, String foto) {
        this.idAnimal = idAnimal;
        this.nombre = nombre;
        this.edad = edad;
        this.raza = raza;
        this.foto = foto;
    }

    public int getIdAnimal() {
        return idAnimal;
    }

    public String getNombre() {
        return nombre;
    }

    public int getEdad() {
        return edad;
    }

    public String getRaza() {
        return raza;
    }

    public String getFoto() {
        return foto;
    }
}