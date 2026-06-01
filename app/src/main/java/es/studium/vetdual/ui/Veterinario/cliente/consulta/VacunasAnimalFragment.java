package es.studium.vetdual.ui.Veterinario.cliente.consulta;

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

import es.studium.vetdual.R;

public class VacunasAnimalFragment extends Fragment {

    private TextView tvNombreAnimalVacunas;
    private TextView tvSinVacunasAnimal;
    private RecyclerView recyclerVacunasAnimal;
    private Button btnNuevaVacunaAnimal;
    private Button btnModificarVacunaAnimal;

    private ArrayList<VacunaAnimal> listaVacunas;
    private VacunaAnimalAdapter adapter;

    private int idAnimal;
    private String nombreAnimal;

    private static final String URL_VACUNAS_ANIMAL = "http://10.0.2.2/TFG2/animales_vacunas.php?id_animal=";

    public VacunasAnimalFragment() {

    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        final View vista = inflater.inflate(R.layout.fragment_vacunas_animal, container, false);

        tvNombreAnimalVacunas = vista.findViewById(R.id.tvNombreAnimalVacunas);
        tvSinVacunasAnimal = vista.findViewById(R.id.tvSinVacunasAnimal);
        recyclerVacunasAnimal = vista.findViewById(R.id.recyclerVacunasAnimal);
        btnNuevaVacunaAnimal = vista.findViewById(R.id.btnNuevaVacunaAnimal);
        btnModificarVacunaAnimal = vista.findViewById(R.id.btnModificarVacunaAnimal);

        listaVacunas = new ArrayList<VacunaAnimal>();
        adapter = new VacunaAnimalAdapter(listaVacunas);

        recyclerVacunasAnimal.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerVacunasAnimal.setAdapter(adapter);

        Bundle datos = getArguments();

        if (datos != null) {
            idAnimal = datos.getInt("id_animal", -1);
            nombreAnimal = datos.getString("nombre_animal", "Mascota");
        } else {
            idAnimal = -1;
            nombreAnimal = "Mascota";
        }

        tvNombreAnimalVacunas.setText("Mascota: " + nombreAnimal);

        if (idAnimal != -1) {
            cargarVacunas(idAnimal);
        } else {
            Toast.makeText(getContext(), "No se recibió la mascota", Toast.LENGTH_SHORT).show();
        }

        btnNuevaVacunaAnimal.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Bundle bundle = new Bundle();
                bundle.putInt("id_animal", idAnimal);
                bundle.putString("nombre_animal", nombreAnimal);

                Navigation.findNavController(vista)
                        .navigate(R.id.nav_nueva_vacuna_animal, bundle);
            }
        });

        btnModificarVacunaAnimal.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                VacunaAnimal vacunaSeleccionada = adapter.getVacunaSeleccionada();

                if (vacunaSeleccionada == null) {
                    Toast.makeText(
                            getContext(),
                            "Selecciona una vacuna primero",
                            Toast.LENGTH_SHORT
                    ).show();
                    return;
                }

                Bundle bundle = new Bundle();

                bundle.putInt("id_animal", idAnimal);
                bundle.putString("nombre_animal", nombreAnimal);

                bundle.putInt("id_vacuna", vacunaSeleccionada.getIdVacuna());
                bundle.putString("nombre_vacuna", vacunaSeleccionada.getNombreVacuna());
                bundle.putString("estado", vacunaSeleccionada.getEstado());

                bundle.putString("fecha_aplicada_original", vacunaSeleccionada.getFechaAplicada());
                bundle.putString("fecha_aplicada", vacunaSeleccionada.getFechaAplicada());
                bundle.putString("proxima_fecha", vacunaSeleccionada.getProximaFecha());

                Navigation.findNavController(vista)
                        .navigate(R.id.nav_modificar_vacuna_animal, bundle);
            }
        });

        return vista;
    }

    private void cargarVacunas(int idAnimal) {

        String url = URL_VACUNAS_ANIMAL + idAnimal;

        Log.d("VACUNAS_ANIMAL_URL", url);

        StringRequest request = new StringRequest(
                Request.Method.GET,
                url,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {

                        Log.d("VACUNAS_ANIMAL_RESPONSE", response);

                        try {
                            JSONArray vacunas = new JSONArray(response);

                            listaVacunas.clear();

                            for (int i = 0; i < vacunas.length(); i++) {

                                JSONObject obj = vacunas.getJSONObject(i);

                                int idVacuna = obj.getInt("id_vacuna");
                                String nombreVacuna = obj.getString("nombre_vacuna");
                                String estado = obj.getString("estado");

                                String fechaAplicada = "";
                                if (!obj.isNull("fecha_aplicada")) {
                                    fechaAplicada = obj.getString("fecha_aplicada");
                                }

                                String proximaFecha = "";
                                if (!obj.isNull("proxima_fecha")) {
                                    proximaFecha = obj.getString("proxima_fecha");
                                }

                                VacunaAnimal vacunaAnimal = new VacunaAnimal(
                                        idVacuna,
                                        nombreVacuna,
                                        estado,
                                        fechaAplicada,
                                        proximaFecha
                                );

                                listaVacunas.add(vacunaAnimal);
                            }

                            adapter.notifyDataSetChanged();

                            if (listaVacunas.isEmpty()) {
                                tvSinVacunasAnimal.setVisibility(View.VISIBLE);
                                recyclerVacunasAnimal.setVisibility(View.GONE);
                            } else {
                                tvSinVacunasAnimal.setVisibility(View.GONE);
                                recyclerVacunasAnimal.setVisibility(View.VISIBLE);
                            }

                        } catch (Exception e) {

                            Log.e("VACUNAS_ANIMAL_JSON", "Error: " + e.getMessage());

                            Toast.makeText(
                                    getContext(),
                                    "Error leyendo vacunas",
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

                            Log.e("VACUNAS_ANIMAL_ERROR", body);

                            Toast.makeText(
                                    getContext(),
                                    body,
                                    Toast.LENGTH_LONG
                            ).show();

                        } else {

                            Log.e("VACUNAS_ANIMAL_ERROR", error.toString());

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
}