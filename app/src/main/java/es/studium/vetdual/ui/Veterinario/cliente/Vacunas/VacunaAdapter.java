package es.studium.vetdual.ui.Veterinario.cliente.Vacunas;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import es.studium.vetdual.R;

public class VacunaAdapter extends RecyclerView.Adapter<VacunaAdapter.VacunaViewHolder> {

    public interface OnVacunaClickListener {
        void onVacunaClick(Vacuna vacuna);
    }

    private List<Vacuna> listaVacunas;
    private OnVacunaClickListener listener;

    public VacunaAdapter(List<Vacuna> listaVacunas, OnVacunaClickListener listener) {
        this.listaVacunas = listaVacunas;
        this.listener = listener;
    }

    @NonNull
    @Override
    public VacunaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_vacuna_catalogo, parent, false);

        return new VacunaViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull VacunaViewHolder holder, int position) {

        final Vacuna vacuna = listaVacunas.get(position);

        holder.tvNombreVacunaCatalogo.setText(vacuna.getNombreVacuna());

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (listener != null) {
                    listener.onVacunaClick(vacuna);
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return listaVacunas.size();
    }

    public static class VacunaViewHolder extends RecyclerView.ViewHolder {

        TextView tvNombreVacunaCatalogo;

        public VacunaViewHolder(@NonNull View itemView) {
            super(itemView);

            tvNombreVacunaCatalogo = itemView.findViewById(R.id.tvNombreVacunaCatalogo);
        }
    }
}