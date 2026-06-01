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

public class FragmentPrincipalCliente extends Fragment {

    private RecyclerView recyclerMascotasCliente;
    private TextView tvSinMascotasCliente;

    private ArrayList<MascotaCliente> listaMascotas;
    private MascotaClienteAdapter adapter;

    private int idCliente;
    private int idVeterinario;

    private static final String URL_ANIMALES_CLIENTE = "http://10.0.2.2/TFG2/animales.php?id_cliente=";

    public FragmentPrincipalCliente() {

    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        final View vista = inflater.inflate(R.layout.fragment_mis_mascotas, container, false);

        recyclerMascotasCliente = vista.findViewById(R.id.recyclerMascotasCliente);
        tvSinMascotasCliente = vista.findViewById(R.id.tvSinMascotasCliente);

        listaMascotas = new ArrayList<MascotaCliente>();

        adapter = new MascotaClienteAdapter(listaMascotas, new MascotaClienteAdapter.OnMascotaClickListener() {
            @Override
            public void onMascotaClick(MascotaCliente mascota) {

                Bundle bundle = new Bundle();

                bundle.putInt("id_animal", mascota.getIdAnimal());
                bundle.putString("nombre_animal", mascota.getNombre());
                bundle.putInt("edad", mascota.getEdad());
                bundle.putString("raza", mascota.getRaza());
                bundle.putString("foto", mascota.getFoto());

                bundle.putInt("id_cliente", idCliente);
                bundle.putInt("id_veterinario", idVeterinario);

                Navigation.findNavController(vista)
                        .navigate(R.id.nav_detalle_mascota_cliente, bundle);
            }
        });

        recyclerMascotasCliente.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerMascotasCliente.setAdapter(adapter);

        idCliente = requireActivity()
                .getIntent()
                .getIntExtra("id_cliente", -1);

        if (idCliente == -1) {
            idCliente = requireActivity()
                    .getIntent()
                    .getIntExtra("id_usuario", -1);
        }

        idVeterinario = requireActivity()
                .getIntent()
                .getIntExtra("id_veterinario", -1);

        Log.d("CLIENTE_ID", "ID cliente recibido: " + idCliente);
        Log.d("CLIENTE_VETERINARIO_ID", "ID veterinario recibido: " + idVeterinario);

        if (idCliente != -1) {
            cargarMascotasCliente(idCliente);
        } else {
            Toast.makeText(getContext(), "No se recibió el cliente", Toast.LENGTH_SHORT).show();
        }

        return vista;
    }

    @Override
    public void onResume() {
        super.onResume();

        if (idCliente != -1) {
            cargarMascotasCliente(idCliente);
        }
    }

    private void cargarMascotasCliente(int idCliente) {

        String url = URL_ANIMALES_CLIENTE + idCliente;

        Log.d("MASCOTAS_CLIENTE_URL", url);

        StringRequest request = new StringRequest(
                Request.Method.GET,
                url,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {

                        Log.d("MASCOTAS_CLIENTE_RES", response);

                        try {
                            JSONArray animales = new JSONArray(response);

                            listaMascotas.clear();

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

                                MascotaCliente mascota = new MascotaCliente(
                                        idAnimal,
                                        nombre,
                                        edad,
                                        raza,
                                        foto
                                );

                                listaMascotas.add(mascota);
                            }

                            adapter.notifyDataSetChanged();

                            if (listaMascotas.isEmpty()) {
                                tvSinMascotasCliente.setVisibility(View.VISIBLE);
                                recyclerMascotasCliente.setVisibility(View.GONE);
                            } else {
                                tvSinMascotasCliente.setVisibility(View.GONE);
                                recyclerMascotasCliente.setVisibility(View.VISIBLE);
                            }

                        } catch (Exception e) {

                            Log.e("MASCOTAS_CLIENTE_JSON", "Error: " + e.getMessage());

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

                            Log.e("MASCOTAS_CLIENTE_ERR", body);

                            Toast.makeText(
                                    getContext(),
                                    body,
                                    Toast.LENGTH_LONG
                            ).show();

                        } else {

                            Log.e("MASCOTAS_CLIENTE_ERR", error.toString());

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