package es.studium.vetdual.ui.cliente;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import es.studium.vetdual.R;

public class ConsultaClienteAdapter extends RecyclerView.Adapter<ConsultaClienteAdapter.ConsultaViewHolder> {

    private List<ConsultaCliente> listaConsultas;

    public ConsultaClienteAdapter(List<ConsultaCliente> listaConsultas) {
        this.listaConsultas = listaConsultas;
    }

    @NonNull
    @Override
    public ConsultaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_consulta_cliente, parent, false);

        return new ConsultaViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull ConsultaViewHolder holder, int position) {

        ConsultaCliente consulta = listaConsultas.get(position);

        holder.tvTituloConsultaCliente.setText(consulta.getTitulo());
        holder.tvMascotaConsultaCliente.setText("Mascota: " + consulta.getNombreAnimal());
        holder.tvEstadoConsultaCliente.setText("Estado: " + consulta.getEstado());
        holder.tvFechaConsultaCliente.setText("Fecha: " + formatearFechaHoraEuropea(consulta.getFechaCreacion()));
        holder.tvVeterinarioConsultaCliente.setText("Veterinario: " + consulta.getNombreVeterinario());
    }

    @Override
    public int getItemCount() {
        return listaConsultas.size();
    }

    public static class ConsultaViewHolder extends RecyclerView.ViewHolder {

        TextView tvTituloConsultaCliente;
        TextView tvMascotaConsultaCliente;
        TextView tvEstadoConsultaCliente;
        TextView tvFechaConsultaCliente;
        TextView tvVeterinarioConsultaCliente;

        public ConsultaViewHolder(@NonNull View itemView) {
            super(itemView);

            tvTituloConsultaCliente = itemView.findViewById(R.id.tvTituloConsultaCliente);
            tvMascotaConsultaCliente = itemView.findViewById(R.id.tvMascotaConsultaCliente);
            tvEstadoConsultaCliente = itemView.findViewById(R.id.tvEstadoConsultaCliente);
            tvFechaConsultaCliente = itemView.findViewById(R.id.tvFechaConsultaCliente);
            tvVeterinarioConsultaCliente = itemView.findViewById(R.id.tvVeterinarioConsultaCliente);
        }
    }

    private String formatearFechaHoraEuropea(String fechaMysql) {

        if (fechaMysql == null) {
            return "";
        }

        fechaMysql = fechaMysql.trim();

        if (fechaMysql.isEmpty() || fechaMysql.equals("null")) {
            return "";
        }

        String fecha = fechaMysql;
        String hora = "";

        if (fechaMysql.contains(" ")) {
            String[] partesFechaHora = fechaMysql.split(" ");
            fecha = partesFechaHora[0];

            if (partesFechaHora.length > 1) {
                hora = partesFechaHora[1];
            }
        }

        String[] partesFecha = fecha.split("-");

        if (partesFecha.length != 3) {
            return fechaMysql;
        }

        String anio = partesFecha[0];
        String mes = partesFecha[1];
        String dia = partesFecha[2];

        String fechaEuropea = dia + "/" + mes + "/" + anio;

        if (!hora.isEmpty()) {
            String[] partesHora = hora.split(":");

            if (partesHora.length >= 2) {
                fechaEuropea = fechaEuropea + " " + partesHora[0] + ":" + partesHora[1];
            }
        }

        return fechaEuropea;
    }
}