package es.studium.vetdual.ui.Veterinario.cliente.consulta;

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

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;

import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import es.studium.vetdual.R;

public class DetalleConsultaFragment extends Fragment {

    private ImageView imgDetalleConsultaAnimal;

    private TextView tvTituloDetalleConsulta;
    private TextView tvAnimalDetalleConsulta;
    private TextView tvEdadDetalleConsulta;
    private TextView tvRazaDetalleConsulta;
    private TextView tvClienteDetalleConsulta;
    private TextView tvEstadoDetalleConsulta;
    private TextView tvFechaDetalleConsulta;
    private TextView tvDescripcionDetalleConsulta;

    private Button btnVacunasConsulta;
    private Button btnCompletarConsulta;

    private int idConsulta;
    private int idCliente;
    private int idAnimal;

    private String titulo;
    private String descripcion;
    private String estado;
    private String fechaCreacion;

    private String nombreCliente;
    private String nombreAnimal;
    private String raza;
    private int edad;
    private String fotoAnimal;

    private static final String URL_BASE = "http://10.0.2.2/TFG2/";
    private static final String URL_ACTUALIZAR_ESTADO = "http://10.0.2.2/TFG2/actualizar_estado_consulta.php";

    public DetalleConsultaFragment() {

    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        final View vista = inflater.inflate(R.layout.fragment_detalle_consulta, container, false);

        imgDetalleConsultaAnimal = vista.findViewById(R.id.imgDetalleConsultaAnimal);

        tvTituloDetalleConsulta = vista.findViewById(R.id.tvTituloDetalleConsulta);
        tvAnimalDetalleConsulta = vista.findViewById(R.id.tvAnimalDetalleConsulta);
        tvEdadDetalleConsulta = vista.findViewById(R.id.tvEdadDetalleConsulta);
        tvRazaDetalleConsulta = vista.findViewById(R.id.tvRazaDetalleConsulta);
        tvClienteDetalleConsulta = vista.findViewById(R.id.tvClienteDetalleConsulta);
        tvEstadoDetalleConsulta = vista.findViewById(R.id.tvEstadoDetalleConsulta);
        tvFechaDetalleConsulta = vista.findViewById(R.id.tvFechaDetalleConsulta);
        tvDescripcionDetalleConsulta = vista.findViewById(R.id.tvDescripcionDetalleConsulta);

        btnVacunasConsulta = vista.findViewById(R.id.btnVacunasConsulta);
        btnCompletarConsulta = vista.findViewById(R.id.btnCompletarConsulta);

        Bundle datos = getArguments();

        if (datos != null) {

            idConsulta = datos.getInt("id_consulta", -1);
            titulo = datos.getString("titulo", "");
            descripcion = datos.getString("descripcion", "");
            estado = datos.getString("estado", "");
            fechaCreacion = datos.getString("fecha_creacion", "");

            idCliente = datos.getInt("id_cliente", -1);
            nombreCliente = datos.getString("nombre_cliente", "");

            idAnimal = datos.getInt("id_animal", -1);
            nombreAnimal = datos.getString("nombre_animal", "");
            raza = datos.getString("raza", "");
            edad = datos.getInt("edad", 0);
            fotoAnimal = datos.getString("foto_animal", "");

        } else {

            idConsulta = -1;
            titulo = "";
            descripcion = "";
            estado = "";
            fechaCreacion = "";

            idCliente = -1;
            nombreCliente = "";

            idAnimal = -1;
            nombreAnimal = "";
            raza = "";
            edad = 0;
            fotoAnimal = "";
        }

        tvTituloDetalleConsulta.setText(titulo);
        tvAnimalDetalleConsulta.setText("Mascota: " + nombreAnimal);
        tvEdadDetalleConsulta.setText("Edad: " + edad + " años");
        tvRazaDetalleConsulta.setText("Raza: " + raza);
        tvClienteDetalleConsulta.setText("Cliente: " + nombreCliente);
        tvEstadoDetalleConsulta.setText("Estado: " + estado);
        tvFechaDetalleConsulta.setText("Fecha: " + formatearFechaHoraEuropea(fechaCreacion));
        tvDescripcionDetalleConsulta.setText(descripcion);

        cargarImagenAnimal();

        btnVacunasConsulta.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (idAnimal == -1) {
                    Toast.makeText(getContext(), "No se recibió la mascota", Toast.LENGTH_SHORT).show();
                    return;
                }

                Bundle bundle = new Bundle();

                bundle.putInt("id_animal", idAnimal);
                bundle.putString("nombre_animal", nombreAnimal);

                Navigation.findNavController(vista)
                        .navigate(R.id.nav_vacunas_animal, bundle);
            }
        });

        btnCompletarConsulta.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (idConsulta == -1) {
                    Toast.makeText(getContext(), "No se recibió la consulta", Toast.LENGTH_SHORT).show();
                    return;
                }

                completarConsulta(vista);
            }
        });

        return vista;
    }

    private void cargarImagenAnimal() {

        if (fotoAnimal != null && !fotoAnimal.trim().isEmpty() && !fotoAnimal.equals("null")) {

            Glide.with(requireContext())
                    .load(URL_BASE + fotoAnimal)
                    .placeholder(R.drawable.ic_paw)
                    .error(R.drawable.ic_paw)
                    .centerCrop()
                    .into(imgDetalleConsultaAnimal);

        } else {

            imgDetalleConsultaAnimal.setImageResource(R.drawable.ic_paw);
        }
    }

    private void completarConsulta(final View vista) {

        StringRequest request = new StringRequest(
                Request.Method.POST,
                URL_ACTUALIZAR_ESTADO,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {

                        Log.d("COMPLETAR_CONSULTA_RES", response);

                        try {

                            JSONObject json = new JSONObject(response);

                            boolean success = json.optBoolean("success", false);

                            if (success) {

                                Toast.makeText(
                                        getContext(),
                                        "Consulta completada",
                                        Toast.LENGTH_SHORT
                                ).show();

                                Navigation.findNavController(vista)
                                        .popBackStack();

                            } else {

                                String error = json.optString("error", "No se pudo completar la consulta");

                                Toast.makeText(
                                        getContext(),
                                        error,
                                        Toast.LENGTH_LONG
                                ).show();
                            }

                        } catch (Exception e) {

                            Log.e("COMPLETAR_CONSULTA_JSON", "Error: " + e.getMessage());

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

                            Log.e("COMPLETAR_CONSULTA_ERR", body);

                            Toast.makeText(
                                    getContext(),
                                    body,
                                    Toast.LENGTH_LONG
                            ).show();

                        } else {

                            Log.e("COMPLETAR_CONSULTA_ERR", error.toString());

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

                params.put("id_consulta", String.valueOf(idConsulta));
                params.put("estado", "Atendida");

                return params;
            }
        };

        RequestQueue queue = Volley.newRequestQueue(requireContext());
        queue.add(request);
    }

    private String formatearFechaHoraEuropea(String fechaMysql) {

        if (fechaMysql == null) {
            return "";
        }

        fechaMysql = fechaMysql.trim();

        if (fechaMysql.isEmpty() || fechaMysql.equals("null")) {
            return "";
        }

        String fecha = fechaMysql;
        String hora = "";

        if (fechaMysql.contains(" ")) {
            String[] partesFechaHora = fechaMysql.split(" ");
            fecha = partesFechaHora[0];

            if (partesFechaHora.length > 1) {
                hora = partesFechaHora[1];
            }
        }

        String[] partesFecha = fecha.split("-");

        if (partesFecha.length != 3) {
            return fechaMysql;
        }

        String anio = partesFecha[0];
        String mes = partesFecha[1];
        String dia = partesFecha[2];

        String fechaEuropea = dia + "/" + mes + "/" + anio;

        if (!hora.isEmpty()) {
            String[] partesHora = hora.split(":");

            if (partesHora.length >= 2) {
                fechaEuropea = fechaEuropea + " " + partesHora[0] + ":" + partesHora[1];
            }
        }

        return fechaEuropea;
    }
}