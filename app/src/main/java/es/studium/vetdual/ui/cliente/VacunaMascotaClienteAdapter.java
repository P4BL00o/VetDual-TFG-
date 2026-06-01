package es.studium.vetdual.ui.cliente;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import es.studium.vetdual.R;

public class VacunaMascotaClienteAdapter extends RecyclerView.Adapter<VacunaMascotaClienteAdapter.VacunaViewHolder> {

    private List<VacunaMascotaCliente> listaVacunas;

    public VacunaMascotaClienteAdapter(List<VacunaMascotaCliente> listaVacunas) {
        this.listaVacunas = listaVacunas;
    }

    @NonNull
    @Override
    public VacunaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_vacuna_mascota_cliente, parent, false);

        return new VacunaViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull VacunaViewHolder holder, int position) {

        VacunaMascotaCliente vacuna = listaVacunas.get(position);

        holder.tvNombreVacunaCliente.setText(vacuna.getNombreVacuna());
        holder.tvEstadoVacunaCliente.setText("Estado: " + vacuna.getEstado());
        holder.tvFechaVacunaCliente.setText("Aplicada: " + vacuna.getFechaAplicada());
        holder.tvProximaVacunaCliente.setText("Próxima: " + vacuna.getProximaFecha());
    }

    @Override
    public int getItemCount() {
        return listaVacunas.size();
    }

    public static class VacunaViewHolder extends RecyclerView.ViewHolder {

        TextView tvNombreVacunaCliente;
        TextView tvEstadoVacunaCliente;
        TextView tvFechaVacunaCliente;
        TextView tvProximaVacunaCliente;

        public VacunaViewHolder(@NonNull View itemView) {
            super(itemView);

            tvNombreVacunaCliente = itemView.findViewById(R.id.tvNombreVacunaCliente);
            tvEstadoVacunaCliente = itemView.findViewById(R.id.tvEstadoVacunaCliente);
            tvFechaVacunaCliente = itemView.findViewById(R.id.tvFechaVacunaCliente);
            tvProximaVacunaCliente = itemView.findViewById(R.id.tvProximaVacunaCliente);
        }
    }
}