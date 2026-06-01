package es.studium.vetdual.ui.Veterinario.cliente.consulta;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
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

public class FragmentConsultas extends Fragment {

    private RecyclerView recyclerConsultas;
    private TextView tvSinConsultas;

    private ArrayList<Consulta> listaConsultas;
    private ConsultaAdapter adapter;

    private int idVeterinario = -1;

    private static final String URL_CONSULTAS = "http://10.0.2.2/TFG2/consultas.php?id_veterinario=";

    public FragmentConsultas() {

    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        final View vista = inflater.inflate(R.layout.fragment_consultas, container, false);

        recyclerConsultas = vista.findViewById(R.id.recyclerConsultas);
        tvSinConsultas = vista.findViewById(R.id.tvSinConsultas);

        listaConsultas = new ArrayList<Consulta>();

        adapter = new ConsultaAdapter(listaConsultas, new ConsultaAdapter.OnConsultaClickListener() {
            @Override
            public void onConsultaClick(Consulta consulta) {

                Bundle bundle = new Bundle();

                bundle.putInt("id_consulta", consulta.getIdConsulta());
                bundle.putString("titulo", consulta.getTitulo());
                bundle.putString("descripcion", consulta.getDescripcion());
                bundle.putString("estado", consulta.getEstado());
                bundle.putString("fecha_creacion", consulta.getFechaCreacion());

                bundle.putInt("id_cliente", consulta.getIdCliente());
                bundle.putString("nombre_cliente", consulta.getNombreCliente());

                bundle.putInt("id_animal", consulta.getIdAnimal());
                bundle.putString("nombre_animal", consulta.getNombreAnimal());
                bundle.putString("raza", consulta.getRaza());
                bundle.putInt("edad", consulta.getEdad());
                bundle.putString("foto_animal", consulta.getFotoAnimal());

                Navigation.findNavController(vista)
                        .navigate(R.id.nav_detalle_consulta, bundle);
            }
        });

        recyclerConsultas.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerConsultas.setAdapter(adapter);

        idVeterinario = requireActivity()
                .getIntent()
                .getIntExtra("id_veterinario", -1);

        if (idVeterinario == -1) {
            idVeterinario = requireActivity()
                    .getIntent()
                    .getIntExtra("id_usuario", -1);
        }

        Log.d("CONSULTAS_ID_VET", "ID veterinario recibido: " + idVeterinario);

        if (idVeterinario != -1) {
            cargarConsultas(idVeterinario);
        } else {
            Toast.makeText(getContext(), "No se recibió el veterinario", Toast.LENGTH_SHORT).show();
        }

        return vista;
    }

    @Override
    public void onResume() {
        super.onResume();

        if (idVeterinario != -1) {
            cargarConsultas(idVeterinario);
        }
    }

    private void cargarConsultas(int idVeterinario) {

        String url = URL_CONSULTAS + idVeterinario;

        Log.d("CONSULTAS_URL", url);

        StringRequest request = new StringRequest(
                Request.Method.GET,
                url,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {

                        Log.d("CONSULTAS_RESPONSE", response);

                        try {
                            JSONObject json = new JSONObject(response);

                            boolean success = json.optBoolean("success", false);

                            if (!success) {
                                String error = json.optString("error", "Error cargando consultas");
                                Toast.makeText(getContext(), error, Toast.LENGTH_LONG).show();
                                return;
                            }

                            JSONArray consultas = json.getJSONArray("consultas");

                            listaConsultas.clear();

                            for (int i = 0; i < consultas.length(); i++) {

                                JSONObject obj = consultas.getJSONObject(i);

                                int idConsulta = obj.getInt("id_consulta");
                                String titulo = obj.optString("titulo", "");
                                String descripcion = obj.optString("descripcion", "");
                                String estado = obj.optString("estado", "");
                                String fechaCreacion = obj.optString("fecha_creacion", "");

                                int idCliente = obj.optInt("id_cliente", -1);
                                String nombreCliente = obj.optString("nombre_cliente", "");

                                int idAnimal = obj.optInt("id_animal", -1);
                                String nombreAnimal = obj.optString("nombre_animal", "");
                                String raza = obj.optString("raza", "");
                                int edad = obj.optInt("edad", 0);
                                String fotoAnimal = obj.optString("foto_animal", "");

                                Consulta consulta = new Consulta(
                                        idConsulta,
                                        titulo,
                                        descripcion,
                                        estado,
                                        fechaCreacion,
                                        idCliente,
                                        nombreCliente,
                                        idAnimal,
                                        nombreAnimal,
                                        raza,
                                        edad,
                                        fotoAnimal
                                );

                                listaConsultas.add(consulta);
                            }

                            adapter.notifyDataSetChanged();

                            if (listaConsultas.isEmpty()) {
                                tvSinConsultas.setVisibility(View.VISIBLE);
                                recyclerConsultas.setVisibility(View.GONE);
                            } else {
                                tvSinConsultas.setVisibility(View.GONE);
                                recyclerConsultas.setVisibility(View.VISIBLE);
                            }

                        } catch (Exception e) {

                            Log.e("CONSULTAS_JSON_ERROR", "Error: " + e.getMessage());

                            Toast.makeText(
                                    getContext(),
                                    "Error leyendo consultas",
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

                            Log.e("CONSULTAS_VOLLEY_ERROR", body);

                            Toast.makeText(
                                    getContext(),
                                    body,
                                    Toast.LENGTH_LONG
                            ).show();

                        } else {

                            Log.e("CONSULTAS_VOLLEY_ERROR", error.toString());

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