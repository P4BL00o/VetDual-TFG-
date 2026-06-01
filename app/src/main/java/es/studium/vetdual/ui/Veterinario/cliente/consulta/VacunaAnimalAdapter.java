package es.studium.vetdual.ui.Veterinario.cliente.consulta;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import es.studium.vetdual.R;

public class VacunaAnimalAdapter extends RecyclerView.Adapter<VacunaAnimalAdapter.VacunaAnimalViewHolder> {

    private List<VacunaAnimal> listaVacunas;
    private VacunaAnimal vacunaSeleccionada;

    public VacunaAnimalAdapter(List<VacunaAnimal> listaVacunas) {
        this.listaVacunas = listaVacunas;
    }

    @NonNull
    @Override
    public VacunaAnimalViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_vacuna_animal, parent, false);

        return new VacunaAnimalViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull VacunaAnimalViewHolder holder, int position) {

        final VacunaAnimal vacuna = listaVacunas.get(position);

        holder.tvNombreVacunaItem.setText(vacuna.getNombreVacuna());

        String fechaAplicada = formatearFechaEspanola(vacuna.getFechaAplicada());
        String proximaFecha = formatearFechaEspanola(vacuna.getProximaFecha());

        if (!proximaFecha.isEmpty()) {
            holder.tvFechaVacunaItem.setText(fechaAplicada + "\nPróx: " + proximaFecha);
        } else {
            holder.tvFechaVacunaItem.setText(fechaAplicada);
        }

        holder.tvEstadoVacunaItem.setText(vacuna.getEstado());

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                vacunaSeleccionada = vacuna;

                Toast.makeText(
                        v.getContext(),
                        "Seleccionada: " + vacuna.getNombreVacuna(),
                        Toast.LENGTH_SHORT
                ).show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return listaVacunas.size();
    }

    public VacunaAnimal getVacunaSeleccionada() {
        return vacunaSeleccionada;
    }

    private String formatearFechaEspanola(String fechaMysql) {

        if (fechaMysql == null) {
            return "";
        }

        fechaMysql = fechaMysql.trim();

        if (fechaMysql.isEmpty()) {
            return "";
        }

        if (fechaMysql.equals("null")) {
            return "";
        }

        if (fechaMysql.equals("0000-00-00")) {
            return "";
        }

        if (fechaMysql.equals("0000-00-00 00:00:00")) {
            return "";
        }


        if (fechaMysql.contains(" ")) {
            fechaMysql = fechaMysql.split(" ")[0];
        }

        String[] partes = fechaMysql.split("-");

        if (partes.length != 3) {
            return fechaMysql;
        }

        String anio = partes[0];
        String mes = partes[1];
        String dia = partes[2];

        return dia + "/" + mes + "/" + anio;
    }

    public static class VacunaAnimalViewHolder extends RecyclerView.ViewHolder {

        TextView tvNombreVacunaItem;
        TextView tvFechaVacunaItem;
        TextView tvEstadoVacunaItem;

        public VacunaAnimalViewHolder(@NonNull View itemView) {
            super(itemView);

            tvNombreVacunaItem = itemView.findViewById(R.id.tvNombreVacunaItem);
            tvFechaVacunaItem = itemView.findViewById(R.id.tvFechaVacunaItem);
            tvEstadoVacunaItem = itemView.findViewById(R.id.tvEstadoVacunaItem);
        }
    }
}