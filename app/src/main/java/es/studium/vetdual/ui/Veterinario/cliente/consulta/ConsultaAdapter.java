package es.studium.vetdual.ui.Veterinario.cliente.consulta;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;

import es.studium.vetdual.R;

public class ConsultaAdapter extends RecyclerView.Adapter<ConsultaAdapter.ConsultaViewHolder> {

    public interface OnConsultaClickListener {
        void onConsultaClick(Consulta consulta);
    }

    private List<Consulta> listaConsultas;
    private OnConsultaClickListener listener;

    private static final String URL_BASE = "http://10.0.2.2/TFG2/";

    public ConsultaAdapter(List<Consulta> listaConsultas, OnConsultaClickListener listener) {
        this.listaConsultas = listaConsultas;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ConsultaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_consulta, parent, false);

        return new ConsultaViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull ConsultaViewHolder holder, int position) {

        final Consulta consulta = listaConsultas.get(position);

        holder.tvTituloConsulta.setText(consulta.getTitulo());
        holder.tvAnimalConsulta.setText("Mascota: " + consulta.getNombreAnimal());
        holder.tvClienteConsulta.setText("Cliente: " + consulta.getNombreCliente());
        holder.tvEstadoConsulta.setText("Estado: " + consulta.getEstado());
        holder.tvFechaConsulta.setText("Fecha: " + formatearFechaHoraEuropea(consulta.getFechaCreacion()));

        String fotoAnimal = consulta.getFotoAnimal();

        if (fotoAnimal != null && !fotoAnimal.trim().isEmpty() && !fotoAnimal.equals("null")) {

            Glide.with(holder.itemView.getContext())
                    .load(URL_BASE + fotoAnimal)
                    .placeholder(R.drawable.ic_paw)
                    .error(R.drawable.ic_paw)
                    .centerCrop()
                    .into(holder.imgConsultaAnimal);

        } else {

            holder.imgConsultaAnimal.setImageResource(R.drawable.ic_paw);
        }

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (listener != null) {
                    listener.onConsultaClick(consulta);
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return listaConsultas.size();
    }

    public static class ConsultaViewHolder extends RecyclerView.ViewHolder {

        ImageView imgConsultaAnimal;
        TextView tvTituloConsulta;
        TextView tvAnimalConsulta;
        TextView tvClienteConsulta;
        TextView tvEstadoConsulta;
        TextView tvFechaConsulta;

        public ConsultaViewHolder(@NonNull View itemView) {
            super(itemView);

            imgConsultaAnimal = itemView.findViewById(R.id.imgConsultaAnimal);
            tvTituloConsulta = itemView.findViewById(R.id.tvTituloConsulta);
            tvAnimalConsulta = itemView.findViewById(R.id.tvAnimalConsulta);
            tvClienteConsulta = itemView.findViewById(R.id.tvClienteConsulta);
            tvEstadoConsulta = itemView.findViewById(R.id.tvEstadoConsulta);
            tvFechaConsulta = itemView.findViewById(R.id.tvFechaConsulta);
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