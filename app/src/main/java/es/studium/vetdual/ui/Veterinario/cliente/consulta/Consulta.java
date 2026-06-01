package es.studium.vetdual.ui.Veterinario.cliente.consulta;

public class Consulta {

    private int idConsulta;
    private String titulo;
    private String descripcion;
    private String estado;
    private String fechaCreacion;

    private int idCliente;
    private String nombreCliente;

    private int idAnimal;
    private String nombreAnimal;
    private String raza;
    private int edad;
    private String fotoAnimal;

    public Consulta(int idConsulta,
                    String titulo,
                    String descripcion,
                    String estado,
                    String fechaCreacion,
                    int idCliente,
                    String nombreCliente,
                    int idAnimal,
                    String nombreAnimal,
                    String raza,
                    int edad,
                    String fotoAnimal) {

        this.idConsulta = idConsulta;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.estado = estado;
        this.fechaCreacion = fechaCreacion;
        this.idCliente = idCliente;
        this.nombreCliente = nombreCliente;
        this.idAnimal = idAnimal;
        this.nombreAnimal = nombreAnimal;
        this.raza = raza;
        this.edad = edad;
        this.fotoAnimal = fotoAnimal;
    }

    public int getIdConsulta() {
        return idConsulta;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public String getEstado() {
        return estado;
    }

    public String getFechaCreacion() {
        return fechaCreacion;
    }

    public int getIdCliente() {
        return idCliente;
    }

    public String getNombreCliente() {
        return nombreCliente;
    }

    public int getIdAnimal() {
        return idAnimal;
    }

    public String getNombreAnimal() {
        return nombreAnimal;
    }

    public String getRaza() {
        return raza;
    }

    public int getEdad() {
        return edad;
    }

    public String getFotoAnimal() {
        return fotoAnimal;
    }
}