package es.studium.vetdual.ui.Veterinario.cliente;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import es.studium.vetdual.R;

public class DetalleClienteFragment extends Fragment {

    private TextView tvNombreDetalleCliente;
    private RecyclerView recyclerAnimales;
    private Button btnAnadirAnimal;

    private ArrayList<Animal> listaAnimales;
    private AnimalAdapter adapter;

    private int idCliente;
    private String nombreCliente;

    private static final String URL_ANIMALES = "http://10.0.2.2/TFG2/animales.php?id_cliente=";
    private static final String URL_BORRAR_ANIMAL = "http://10.0.2.2/TFG2/borrar_animal.php";

    public DetalleClienteFragment() {

    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        final View vista = inflater.inflate(R.layout.fragment_detalle_cliente, container, false);

        tvNombreDetalleCliente = vista.findViewById(R.id.tvNombreDetalleCliente);
        recyclerAnimales = vista.findViewById(R.id.recyclerAnimales);
        btnAnadirAnimal = vista.findViewById(R.id.btnAnadirAnimal);

        Bundle datos = getArguments();

        if (datos != null) {
            idCliente = datos.getInt("id_cliente", -1);
            nombreCliente = datos.getString("nombre_cliente", "");
        } else {
            idCliente = -1;
            nombreCliente = "";
        }

        tvNombreDetalleCliente.setText(nombreCliente);

        listaAnimales = new ArrayList<Animal>();

        adapter = new AnimalAdapter(
                listaAnimales,
                new AnimalAdapter.OnAnimalClickListener() {
                    @Override
                    public void onAnimalClick(Animal animal) {

                        Toast.makeText(
                                getContext(),
                                "Mascota seleccionada: " + animal.getNombre(),
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                },
                new AnimalAdapter.OnAnimalLongClickListener() {
                    @Override
                    public void onAnimalLongClick(Animal animal) {

                        mostrarOpcionesAnimal(animal);
                    }
                }
        );

        recyclerAnimales.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerAnimales.setAdapter(adapter);

        if (idCliente != -1) {
            cargarAnimales(idCliente);
        } else {
            Toast.makeText(getContext(), "No se recibió el cliente", Toast.LENGTH_SHORT).show();
        }

        btnAnadirAnimal.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Bundle bundle = new Bundle();

                bundle.putInt("id_cliente", idCliente);
                bundle.putString("nombre_cliente", nombreCliente);
                bundle.putInt("num_mascotas_total", 1);
                bundle.putInt("mascota_actual", 1);
                bundle.putBoolean("volver_detalle_cliente", true);

                Navigation.findNavController(vista)
                        .navigate(R.id.nav_nuevo_animal, bundle);
            }
        });

        return vista;
    }

    private void cargarAnimales(int idCliente) {

        String url = URL_ANIMALES + idCliente;

        Log.d("ANIMALES_URL", url);

        StringRequest request = new StringRequest(
                Request.Method.GET,
                url,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {

                        Log.d("ANIMALES_RESPONSE", response);

                        try {
                            JSONArray animales = new JSONArray(response);

                            listaAnimales.clear();

                            for (int i = 0; i < animales.length(); i++) {

                                JSONObject obj = animales.getJSONObject(i);

                                int idAnimal = obj.getInt("id_animal");
                                String nombre = obj.optString("nombre", "");

                                int edad = 0;

                                if (!obj.isNull("edad")) {
                                    edad = obj.optInt("edad", 0);
                                }

                                String raza = obj.optString("raza", "");
                                String foto = obj.optString("foto", "");

                                Animal animal = new Animal(
                                        idAnimal,
                                        nombre,
                                        edad,
                                        raza,
                                        foto
                                );

                                listaAnimales.add(animal);
                            }

                            adapter.notifyDataSetChanged();

                        } catch (Exception e) {

                            Log.e("ANIMALES_JSON_ERROR", "Error: " + e.getMessage());

                            Toast.makeText(
                                    getContext(),
                                    "Error leyendo mascotas",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {

                        if (error.networkResponse != null && error.networkResponse.data != null) {

                            String body = new String(
                                    error.networkResponse.data,
                                    StandardCharsets.UTF_8
                            );

                            Log.e("ANIMALES_VOLLEY_ERROR", body);

                            Toast.makeText(
                                    getContext(),
                                    body,
                                    Toast.LENGTH_LONG
                            ).show();

                        } else {

                            Log.e("ANIMALES_VOLLEY_ERROR", error.toString());

                            Toast.makeText(
                                    getContext(),
                                    "Error de conexión",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    }
                }
        );

        RequestQueue queue = Volley.newRequestQueue(requireContext());
        queue.add(request);
    }

    private void mostrarOpcionesAnimal(final Animal animal) {

        String[] opciones = {"Editar mascota", "Eliminar mascota"};

        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle(animal.getNombre());

        builder.setItems(opciones, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {

                if (which == 0) {

                    Bundle bundle = new Bundle();

                    bundle.putInt("id_animal", animal.getIdAnimal());
                    bundle.putString("nombre_animal", animal.getNombre());
                    bundle.putInt("edad", animal.getEdad());
                    bundle.putString("raza", animal.getRaza());
                    bundle.putString("foto", animal.getFoto());

                    bundle.putInt("id_cliente", idCliente);
                    bundle.putString("nombre_cliente", nombreCliente);

                    Navigation.findNavController(requireView())
                            .navigate(R.id.nav_editar_animal, bundle);

                } else if (which == 1) {

                    confirmarEliminarAnimal(animal);
                }
            }
        });

        builder.show();
    }

    private void confirmarEliminarAnimal(final Animal animal) {

        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());

        builder.setTitle("Eliminar mascota");
        builder.setMessage("¿Seguro que quieres eliminar a " + animal.getNombre() + "? También se eliminarán sus consultas y vacunas asociadas.");

        builder.setPositiveButton("Eliminar", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {

                eliminarAnimal(animal.getIdAnimal());
            }
        });

        builder.setNegativeButton("Cancelar", null);

        builder.show();
    }

    private void eliminarAnimal(final int idAnimal) {

        StringRequest request = new StringRequest(
                Request.Method.POST,
                URL_BORRAR_ANIMAL,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {

                        Log.d("BORRAR_ANIMAL_RES", response);

                        try {
                            JSONObject json = new JSONObject(response);

                            boolean success = json.optBoolean("success", false);

                            if (success) {

                                Toast.makeText(
                                        getContext(),
                                        "Mascota eliminada correctamente",
                                        Toast.LENGTH_SHORT
                                ).show();

                                if (idCliente != -1) {
                                    cargarAnimales(idCliente);
                                }

                            } else {

                                String error = json.optString("error", "No se pudo eliminar la mascota");

                                Toast.makeText(
                                        getContext(),
                                        error,
                                        Toast.LENGTH_LONG
                                ).show();
                            }

                        } catch (Exception e) {

                            Log.e("BORRAR_ANIMAL_JSON", "Error: " + e.getMessage());

                            Toast.makeText(
                                    getContext(),
                                    "Error leyendo respuesta",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {

                        if (error.networkResponse != null && error.networkResponse.data != null) {

                            String body = new String(
                                    error.networkResponse.data,
                                    StandardCharsets.UTF_8
                            );

                            Log.e("BORRAR_ANIMAL_ERR", body);

                            Toast.makeText(
                                    getContext(),
                                    body,
                                    Toast.LENGTH_LONG
                            ).show();

                        } else {

                            Log.e("BORRAR_ANIMAL_ERR", error.toString());

                            Toast.makeText(
                                    getContext(),
                                    "Error de conexión",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    }
                }
        ) {
            @Override
            protected Map<String, String> getParams() {

                Map<String, String> params = new HashMap<String, String>();

                params.put("id_animal", String.valueOf(idAnimal));

                return params;
            }
        };

        RequestQueue queue = Volley.newRequestQueue(requireContext());
        queue.add(request);
    }
}