package es.studium.vetdual.ui.cliente;

public class ConsultaCliente {

    private int idConsulta;
    private String titulo;
    private String descripcion;
    private String estado;
    private String fechaCreacion;
    private String nombreAnimal;
    private String nombreVeterinario;

    public ConsultaCliente(int idConsulta, String titulo, String descripcion, String estado,
                           String fechaCreacion, String nombreAnimal, String nombreVeterinario) {
        this.idConsulta = idConsulta;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.estado = estado;
        this.fechaCreacion = fechaCreacion;
        this.nombreAnimal = nombreAnimal;
        this.nombreVeterinario = nombreVeterinario;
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

    public String getNombreAnimal() {
        return nombreAnimal;
    }

    public String getNombreVeterinario() {
        return nombreVeterinario;
    }
}