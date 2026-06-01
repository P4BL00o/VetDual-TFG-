package es.studium.vetdual.ui.cliente;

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

public class MascotaClienteAdapter extends RecyclerView.Adapter<MascotaClienteAdapter.MascotaViewHolder> {

    public interface OnMascotaClickListener {
        void onMascotaClick(MascotaCliente mascota);
    }

    private List<MascotaCliente> listaMascotas;
    private OnMascotaClickListener listener;

    private static final String URL_BASE = "http://10.0.2.2/TFG2/";

    public MascotaClienteAdapter(List<MascotaCliente> listaMascotas, OnMascotaClickListener listener) {
        this.listaMascotas = listaMascotas;
        this.listener = listener;
    }

    @NonNull
    @Override
    public MascotaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_mascota_cliente, parent, false);

        return new MascotaViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull MascotaViewHolder holder, int position) {

        final MascotaCliente mascota = listaMascotas.get(position);

        holder.tvNombreMascotaCliente.setText(mascota.getNombre());
        holder.tvRazaMascotaCliente.setText("Raza: " + mascota.getRaza());
        holder.tvEdadMascotaCliente.setText("Edad: " + mascota.getEdad() + " años");

        String foto = mascota.getFoto();

        if (foto != null && !foto.trim().isEmpty() && !foto.equals("null")) {

            Glide.with(holder.itemView.getContext())
                    .load(URL_BASE + foto)
                    .placeholder(R.drawable.ic_paw)
                    .error(R.drawable.ic_paw)
                    .centerCrop()
                    .into(holder.imgMascotaCliente);

        } else {

            holder.imgMascotaCliente.setImageResource(R.drawable.ic_paw);
        }

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (listener != null) {
                    listener.onMascotaClick(mascota);
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return listaMascotas.size();
    }

    public static class MascotaViewHolder extends RecyclerView.ViewHolder {

        ImageView imgMascotaCliente;
        TextView tvNombreMascotaCliente;
        TextView tvRazaMascotaCliente;
        TextView tvEdadMascotaCliente;

        public MascotaViewHolder(@NonNull View itemView) {
            super(itemView);

            imgMascotaCliente = itemView.findViewById(R.id.imgMascotaCliente);
            tvNombreMascotaCliente = itemView.findViewById(R.id.tvNombreMascotaCliente);
            tvRazaMascotaCliente = itemView.findViewById(R.id.tvRazaMascotaCliente);
            tvEdadMascotaCliente = itemView.findViewById(R.id.tvEdadMascotaCliente);
        }
    }
}