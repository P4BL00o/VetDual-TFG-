package es.studium.vetdual.ui.Veterinario.cliente;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.ArrayList;
import java.util.List;

import es.studium.vetdual.R;

public class ClienteAdapter extends RecyclerView.Adapter<ClienteAdapter.ClienteViewHolder> {

    public interface OnClienteClickListener {
        void onClienteClick(Cliente cliente);
    }

    public interface OnClienteLongClickListener {
        void onClienteLongClick(Cliente cliente);
    }

    private List<Cliente> listaClientes;
    private List<Cliente> listaClientesCompleta;
    private OnClienteClickListener listener;
    private OnClienteLongClickListener longClickListener;

    private static final String URL_BASE = "http://10.0.2.2/TFG2/";

    public ClienteAdapter(List<Cliente> listaClientes,
                          OnClienteClickListener listener,
                          OnClienteLongClickListener longClickListener) {

        this.listaClientes = listaClientes;
        this.listaClientesCompleta = new ArrayList<Cliente>();
        this.listaClientesCompleta.addAll(listaClientes);
        this.listener = listener;
        this.longClickListener = longClickListener;
    }

    @NonNull
    @Override
    public ClienteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_cliente, parent, false);

        return new ClienteViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull ClienteViewHolder holder, int position) {

        final Cliente cliente = listaClientes.get(position);

        holder.tvNombreCliente.setText(cliente.getNombre());
        holder.tvNumMascotas.setText("N° Mascotas: " + cliente.getNumAnimales());

        String foto = cliente.getFoto();

        if (foto != null && !foto.trim().isEmpty() && !foto.equals("null")) {

            Glide.with(holder.itemView.getContext())
                    .load(URL_BASE + foto)
                    .placeholder(R.drawable.ic_paw)
                    .error(R.drawable.ic_paw)
                    .centerCrop()
                    .into(holder.imgCliente);

        } else {

            holder.imgCliente.setImageResource(R.drawable.ic_paw);
        }

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (listener != null) {
                    listener.onClienteClick(cliente);
                }
            }
        });

        holder.itemView.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {

                if (longClickListener != null) {
                    longClickListener.onClienteLongClick(cliente);
                }

                return true;
            }
        });
    }

    @Override
    public int getItemCount() {
        return listaClientes.size();
    }

    public void actualizarListaCompleta(List<Cliente> nuevaLista) {

        listaClientesCompleta.clear();
        listaClientesCompleta.addAll(nuevaLista);

        notifyDataSetChanged();
    }

    public void filtrar(String texto) {

        listaClientes.clear();

        if (texto == null || texto.trim().isEmpty()) {

            listaClientes.addAll(listaClientesCompleta);

        } else {

            String filtro = texto.toLowerCase().trim();

            for (int i = 0; i < listaClientesCompleta.size(); i++) {

                Cliente cliente = listaClientesCompleta.get(i);

                if (cliente.getNombre().toLowerCase().contains(filtro)) {
                    listaClientes.add(cliente);
                }
            }
        }

        notifyDataSetChanged();
    }

    public static class ClienteViewHolder extends RecyclerView.ViewHolder {

        ImageView imgCliente;
        TextView tvNombreCliente;
        TextView tvNumMascotas;

        public ClienteViewHolder(@NonNull View itemView) {
            super(itemView);

            imgCliente = itemView.findViewById(R.id.imgCliente);
            tvNombreCliente = itemView.findViewById(R.id.tvNombreCliente);
            tvNumMascotas = itemView.findViewById(R.id.tvNumMascotas);
        }
    }
}