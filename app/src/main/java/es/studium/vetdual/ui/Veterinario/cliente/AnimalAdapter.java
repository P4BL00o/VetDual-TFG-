package es.studium.vetdual.ui.Veterinario.cliente;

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

public class AnimalAdapter extends RecyclerView.Adapter<AnimalAdapter.AnimalViewHolder> {

    public interface OnAnimalClickListener {
        void onAnimalClick(Animal animal);
    }

    public interface OnAnimalLongClickListener {
        void onAnimalLongClick(Animal animal);
    }

    private List<Animal> listaAnimales;
    private OnAnimalClickListener listener;
    private OnAnimalLongClickListener longClickListener;

    private static final String URL_BASE = "http://10.0.2.2/TFG2/";

    public AnimalAdapter(List<Animal> listaAnimales,
                         OnAnimalClickListener listener,
                         OnAnimalLongClickListener longClickListener) {

        this.listaAnimales = listaAnimales;
        this.listener = listener;
        this.longClickListener = longClickListener;
    }

    @NonNull
    @Override
    public AnimalViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_animal, parent, false);

        return new AnimalViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull AnimalViewHolder holder, int position) {

        final Animal animal = listaAnimales.get(position);

        holder.tvNombreAnimal.setText(animal.getNombre());
        holder.tvRazaAnimal.setText("Raza: " + animal.getRaza());
        holder.tvEdadAnimal.setText("Edad: " + animal.getEdad() + " años");

        String foto = animal.getFoto();

        if (foto != null && !foto.trim().isEmpty() && !foto.equals("null")) {

            Glide.with(holder.itemView.getContext())
                    .load(URL_BASE + foto)
                    .placeholder(R.drawable.ic_paw)
                    .error(R.drawable.ic_paw)
                    .centerCrop()
                    .into(holder.imgAnimal);

        } else {

            holder.imgAnimal.setImageResource(R.drawable.ic_paw);
        }

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (listener != null) {
                    listener.onAnimalClick(animal);
                }
            }
        });

        holder.itemView.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {

                if (longClickListener != null) {
                    longClickListener.onAnimalLongClick(animal);
                }

                return true;
            }
        });
    }

    @Override
    public int getItemCount() {
        return listaAnimales.size();
    }

    public static class AnimalViewHolder extends RecyclerView.ViewHolder {

        ImageView imgAnimal;
        TextView tvNombreAnimal;
        TextView tvRazaAnimal;
        TextView tvEdadAnimal;

        public AnimalViewHolder(@NonNull View itemView) {
            super(itemView);

            imgAnimal = itemView.findViewById(R.id.imgAnimal);
            tvNombreAnimal = itemView.findViewById(R.id.tvNombreAnimal);
            tvRazaAnimal = itemView.findViewById(R.id.tvRazaAnimal);
            tvEdadAnimal = itemView.findViewById(R.id.tvEdadAnimal);
        }
    }
}