package es.studium.vetdual.ui.cliente;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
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
import com.bumptech.glide.Glide;

import org.json.JSONArray;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

import es.studium.vetdual.R;

public class DetalleMascotaClienteFragment extends Fragment {

    private ImageView imgDetalleMascotaCliente;

    private TextView tvNombreDetalleMascotaCliente;
    private TextView tvRazaDetalleMascotaCliente;
    private TextView tvEdadDetalleMascotaCliente;
    private TextView tvSinVacunasMascotaCliente;

    private Button btnCrearConsultaCliente;

    private RecyclerView recyclerVacunasMascotaCliente;

    private ArrayList<VacunaMascotaCliente> listaVacunas;
    private VacunaMascotaClienteAdapter adapter;

    private int idAnimal;
    private int idCliente;
    private int idVeterinario;

    private String nombreAnimal;
    private String raza;
    private int edad;
    private String foto;

    private static final String URL_BASE = "http://10.0.2.2/TFG2/";
    private static final String URL_VACUNAS_ANIMAL = "http://10.0.2.2/TFG2/animales_vacunas.php?id_animal=";

    public DetalleMascotaClienteFragment() {

    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        final View vista = inflater.inflate(R.layout.fragment_detalle_mascota_cliente, container, false);

        imgDetalleMascotaCliente = vista.findViewById(R.id.imgDetalleMascotaCliente);

        tvNombreDetalleMascotaCliente = vista.findViewById(R.id.tvNombreDetalleMascotaCliente);
        tvRazaDetalleMascotaCliente = vista.findViewById(R.id.tvRazaDetalleMascotaCliente);
        tvEdadDetalleMascotaCliente = vista.findViewById(R.id.tvEdadDetalleMascotaCliente);
        tvSinVacunasMascotaCliente = vista.findViewById(R.id.tvSinVacunasMascotaCliente);

        btnCrearConsultaCliente = vista.findViewById(R.id.btnCrearConsultaCliente);

        recyclerVacunasMascotaCliente = vista.findViewById(R.id.recyclerVacunasMascotaCliente);

        listaVacunas = new ArrayList<VacunaMascotaCliente>();

        adapter = new VacunaMascotaClienteAdapter(listaVacunas);

        recyclerVacunasMascotaCliente.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerVacunasMascotaCliente.setAdapter(adapter);

        Bundle datos = getArguments();

        if (datos != null) {

            idAnimal = datos.getInt("id_animal", -1);
            idCliente = datos.getInt("id_cliente", -1);
            idVeterinario = datos.getInt("id_veterinario", -1);

            nombreAnimal = datos.getString("nombre_animal", "");
            raza = datos.getString("raza", "");
            edad = datos.getInt("edad", 0);
            foto = datos.getString("foto", "");

        } else {

            idAnimal = -1;
            idCliente = -1;
            idVeterinario = -1;

            nombreAnimal = "";
            raza = "";
            edad = 0;
            foto = "";
        }

        tvNombreDetalleMascotaCliente.setText(nombreAnimal);
        tvRazaDetalleMascotaCliente.setText("Raza: " + raza);
        tvEdadDetalleMascotaCliente.setText("Edad: " + edad + " años");

        cargarImagenMascota();

        if (idAnimal != -1) {
            cargarVacunasMascota(idAnimal);
        } else {
            Toast.makeText(getContext(), "No se recibió la mascota", Toast.LENGTH_SHORT).show();
        }

        btnCrearConsultaCliente.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (idAnimal == -1 || idCliente == -1 || idVeterinario == -1) {
                    Toast.makeText(getContext(), "Faltan datos para crear la consulta", Toast.LENGTH_SHORT).show();
                    return;
                }

                Bundle bundle = new Bundle();

                bundle.putInt("id_animal", idAnimal);
                bundle.putInt("id_cliente", idCliente);
                bundle.putInt("id_veterinario", idVeterinario);

                bundle.putString("nombre_animal", nombreAnimal);
                bundle.putString("raza", raza);
                bundle.putInt("edad", edad);
                bundle.putString("foto", foto);

                Navigation.findNavController(vista)
                        .navigate(R.id.nav_nueva_consulta_cliente, bundle);
            }
        });

        return vista;
    }

    private void cargarImagenMascota() {

        Log.d("DETALLE_MASCOTA_FOTO", "Foto recibida: " + foto);

        if (foto != null && !foto.trim().isEmpty() && !foto.equals("null")) {

            Glide.with(requireContext())
                    .load(URL_BASE + foto)
                    .placeholder(R.drawable.ic_paw)
                    .error(R.drawable.ic_paw)
                    .centerCrop()
                    .into(imgDetalleMascotaCliente);

        } else {

            imgDetalleMascotaCliente.setImageResource(R.drawable.ic_paw);
        }
    }

    private void cargarVacunasMascota(int idAnimal) {

        String url = URL_VACUNAS_ANIMAL + idAnimal;

        Log.d("VACUNAS_MASCOTA_URL", url);

        StringRequest request = new StringRequest(
                Request.Method.GET,
                url,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {

                        Log.d("VACUNAS_MASCOTA_RES", response);

                        try {

                            String respuesta = response.trim();

                            JSONArray vacunas;

                            /*
                                Este código acepta dos formatos diferentes:

                                1) Formato array:
                                   [
                                     {...},
                                     {...}
                                   ]

                                2) Formato objeto:
                                   {
                                     "success": true,
                                     "vacunas": [...]
                                   }
                            */

                            if (respuesta.startsWith("[")) {

                                vacunas = new JSONArray(respuesta);

                            } else {

                                JSONObject json = new JSONObject(respuesta);

                                boolean success = json.optBoolean("success", true);

                                if (!success) {

                                    String error = json.optString("error", "Error cargando vacunas");
                                    Toast.makeText(getContext(), error, Toast.LENGTH_LONG).show();
                                    return;
                                }

                                vacunas = json.optJSONArray("vacunas");

                                if (vacunas == null) {
                                    vacunas = new JSONArray();
                                }
                            }

                            listaVacunas.clear();

                            for (int i = 0; i < vacunas.length(); i++) {

                                JSONObject obj = vacunas.getJSONObject(i);

                                int idVacuna = obj.optInt("id_vacuna", -1);
                                String nombreVacuna = obj.optString("nombre_vacuna", "");
                                String estado = obj.optString("estado", "");
                                String fechaAplicada = obj.optString("fecha_aplicada", "");
                                String proximaFecha = obj.optString("proxima_fecha", "");

                                if (fechaAplicada == null || fechaAplicada.equals("null")) {
                                    fechaAplicada = "";
                                }

                                if (proximaFecha == null || proximaFecha.equals("null")) {
                                    proximaFecha = "";
                                }

                                VacunaMascotaCliente vacuna = new VacunaMascotaCliente(
                                        idVacuna,
                                        nombreVacuna,
                                        estado,
                                        fechaAplicada,
                                        proximaFecha
                                );

                                listaVacunas.add(vacuna);
                            }

                            adapter.notifyDataSetChanged();

                            if (listaVacunas.isEmpty()) {
                                tvSinVacunasMascotaCliente.setVisibility(View.VISIBLE);
                                recyclerVacunasMascotaCliente.setVisibility(View.GONE);
                            } else {
                                tvSinVacunasMascotaCliente.setVisibility(View.GONE);
                                recyclerVacunasMascotaCliente.setVisibility(View.VISIBLE);
                            }

                        } catch (Exception e) {

                            Log.e("VACUNAS_MASCOTA_JSON", "Error: " + e.getMessage());
                            Log.e("VACUNAS_MASCOTA_JSON", "Respuesta recibida: " + response);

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

                            Log.e("VACUNAS_MASCOTA_ERR", body);

                            Toast.makeText(
                                    getContext(),
                                    body,
                                    Toast.LENGTH_LONG
                            ).show();

                        } else {

                            Log.e("VACUNAS_MASCOTA_ERR", error.toString());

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