package es.studium.vetdual.ui.Veterinario.cliente.Vacunas;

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

public class FragmentVacunas extends Fragment {

    private RecyclerView recyclerVacunasCatalogo;
    private TextView tvSinVacunasCatalogo;
    private Button btnNuevaVacunaCatalogo;

    private ArrayList<Vacuna> listaVacunas;
    private VacunaAdapter adapter;

    private static final String URL_VACUNAS = "http://10.0.2.2/TFG2/vacunas.php?id_veterinario=";

    public FragmentVacunas() {

    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        final View vista = inflater.inflate(R.layout.fragment_vacunas, container, false);

        recyclerVacunasCatalogo = vista.findViewById(R.id.recyclerVacunasCatalogo);
        tvSinVacunasCatalogo = vista.findViewById(R.id.tvSinVacunasCatalogo);
        btnNuevaVacunaCatalogo = vista.findViewById(R.id.btnNuevaVacunaCatalogo);

        listaVacunas = new ArrayList<Vacuna>();

        adapter = new VacunaAdapter(listaVacunas, new VacunaAdapter.OnVacunaClickListener() {
            @Override
            public void onVacunaClick(Vacuna vacuna) {

                Bundle bundle = new Bundle();
                bundle.putInt("id_vacuna", vacuna.getIdVacuna());
                bundle.putString("nombre_vacuna", vacuna.getNombreVacuna());

                Navigation.findNavController(vista)
                        .navigate(R.id.nav_modificar_vacuna_catalogo, bundle);
            }
        });

        recyclerVacunasCatalogo.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerVacunasCatalogo.setAdapter(adapter);

        int idVeterinario = requireActivity()
                .getIntent()
                .getIntExtra("id_veterinario", -1);

        if (idVeterinario == -1) {
            idVeterinario = requireActivity()
                    .getIntent()
                    .getIntExtra("id_usuario", -1);
        }

        if (idVeterinario != -1) {
            cargarVacunas(idVeterinario);
        } else {
            Toast.makeText(getContext(), "No se recibió el veterinario", Toast.LENGTH_SHORT).show();
        }

        btnNuevaVacunaCatalogo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Navigation.findNavController(vista)
                        .navigate(R.id.nav_nueva_vacuna_catalogo);
            }
        });

        return vista;
    }

    private void cargarVacunas(int idVeterinario) {

        String url = URL_VACUNAS + idVeterinario;

        Log.d("VACUNAS_CATALOGO_URL", url);

        StringRequest request = new StringRequest(
                Request.Method.GET,
                url,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {

                        Log.d("VACUNAS_CATALOGO_RES", response);

                        try {
                            JSONObject json = new JSONObject(response);

                            boolean success = json.optBoolean("success", false);

                            if (!success) {
                                String error = json.optString("error", "Error al cargar vacunas");
                                Toast.makeText(getContext(), error, Toast.LENGTH_LONG).show();
                                return;
                            }

                            JSONArray vacunas = json.getJSONArray("vacunas");

                            listaVacunas.clear();

                            for (int i = 0; i < vacunas.length(); i++) {

                                JSONObject obj = vacunas.getJSONObject(i);

                                int idVacuna = obj.getInt("id_vacuna");
                                String nombreVacuna = obj.getString("nombre_vacuna");

                                Vacuna vacuna = new Vacuna(
                                        idVacuna,
                                        nombreVacuna
                                );

                                listaVacunas.add(vacuna);
                            }

                            adapter.notifyDataSetChanged();

                            if (listaVacunas.isEmpty()) {
                                tvSinVacunasCatalogo.setVisibility(View.VISIBLE);
                                recyclerVacunasCatalogo.setVisibility(View.GONE);
                            } else {
                                tvSinVacunasCatalogo.setVisibility(View.GONE);
                                recyclerVacunasCatalogo.setVisibility(View.VISIBLE);
                            }

                        } catch (Exception e) {

                            Log.e("VACUNAS_CATALOGO_JSON", "Error: " + e.getMessage());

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

                            Log.e("VACUNAS_CATALOGO_ERR", body);

                            Toast.makeText(
                                    getContext(),
                                    body,
                                    Toast.LENGTH_LONG
                            ).show();

                        } else {

                            Log.e("VACUNAS_CATALOGO_ERR", error.toString());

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