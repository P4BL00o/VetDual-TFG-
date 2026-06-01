package es.studium.vetdual.ui.cliente;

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

public class FragmentConsultasCliente extends Fragment {

    private RecyclerView recyclerConsultasCliente;
    private TextView tvSinConsultasCliente;

    private ArrayList<ConsultaCliente> listaConsultas;
    private ConsultaClienteAdapter adapter;

    /*
     * Si usas EMULADOR:
     * http://10.0.2.2/TFG2/consultas.php?id_cliente=
     *
     * Si usas MÓVIL FÍSICO:
     * http://TU_IP/TFG2/consultas.php?id_cliente=
     */
    private static final String URL_CONSULTAS_CLIENTE = "http://10.0.2.2/TFG2/consultas.php?id_cliente=";

    public FragmentConsultasCliente() {
        // Constructor vacío obligatorio
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View vista = inflater.inflate(R.layout.fragment_consultas_cliente, container, false);

        recyclerConsultasCliente = vista.findViewById(R.id.recyclerConsultasCliente);
        tvSinConsultasCliente = vista.findViewById(R.id.tvSinConsultasCliente);

        listaConsultas = new ArrayList<ConsultaCliente>();
        adapter = new ConsultaClienteAdapter(listaConsultas);

        recyclerConsultasCliente.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerConsultasCliente.setAdapter(adapter);

        int idCliente = requireActivity()
                .getIntent()
                .getIntExtra("id_cliente", -1);

        if (idCliente == -1) {
            idCliente = requireActivity()
                    .getIntent()
                    .getIntExtra("id_usuario", -1);
        }

        Log.d("CONSULTAS_CLIENTE_ID", "ID cliente recibido: " + idCliente);

        if (idCliente != -1) {
            cargarConsultasCliente(idCliente);
        } else {
            Toast.makeText(getContext(), "No se recibió el cliente", Toast.LENGTH_SHORT).show();
        }

        return vista;
    }

    private void cargarConsultasCliente(int idCliente) {

        String url = URL_CONSULTAS_CLIENTE + idCliente;

        Log.d("CONSULTAS_CLIENTE_URL", url);

        StringRequest request = new StringRequest(
                Request.Method.GET,
                url,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {

                        Log.d("CONSULTAS_CLIENTE_RES", response);

                        try {
                            JSONObject json = new JSONObject(response);

                            boolean success = json.optBoolean("success", false);

                            if (!success) {
                                String error = json.optString("error", "Error al cargar consultas");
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
                                String nombreAnimal = obj.optString("nombre_animal", "");
                                String nombreVeterinario = obj.optString("nombre_veterinario", "");

                                ConsultaCliente consulta = new ConsultaCliente(
                                        idConsulta,
                                        titulo,
                                        descripcion,
                                        estado,
                                        fechaCreacion,
                                        nombreAnimal,
                                        nombreVeterinario
                                );

                                listaConsultas.add(consulta);
                            }

                            adapter.notifyDataSetChanged();

                            if (listaConsultas.isEmpty()) {
                                tvSinConsultasCliente.setVisibility(View.VISIBLE);
                                recyclerConsultasCliente.setVisibility(View.GONE);
                            } else {
                                tvSinConsultasCliente.setVisibility(View.GONE);
                                recyclerConsultasCliente.setVisibility(View.VISIBLE);
                            }

                        } catch (Exception e) {

                            Log.e("CONSULTAS_CLIENTE_JSON", "Error: " + e.getMessage());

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

                            Log.e("CONSULTAS_CLIENTE_ERR", body);

                            Toast.makeText(
                                    getContext(),
                                    body,
                                    Toast.LENGTH_LONG
                            ).show();

                        } else {

                            Log.e("CONSULTAS_CLIENTE_ERR", error.toString());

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