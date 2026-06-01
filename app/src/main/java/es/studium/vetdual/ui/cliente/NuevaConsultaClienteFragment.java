package es.studium.vetdual.ui.cliente;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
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

import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import es.studium.vetdual.R;

public class NuevaConsultaClienteFragment extends Fragment {

    private TextView tvMascotaNuevaConsultaCliente;
    private EditText etTituloConsultaCliente;
    private EditText etDescripcionConsultaCliente;
    private Button btnEnviarConsultaCliente;

    private int idCliente;
    private int idAnimal;
    private int idVeterinario;
    private String nombreAnimal;

    /*
     * Si usas EMULADOR:
     * http://10.0.2.2/TFG2/consultas.php
     *
     * Si usas MÓVIL FÍSICO:
     * http://TU_IP/TFG2/consultas.php
     */
    private static final String URL_CREAR_CONSULTA = "http://10.0.2.2/TFG2/consultas.php";

    public NuevaConsultaClienteFragment() {
        // Constructor vacío obligatorio
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        final View vista = inflater.inflate(R.layout.fragment_nueva_consulta_cliente, container, false);

        tvMascotaNuevaConsultaCliente = vista.findViewById(R.id.tvMascotaNuevaConsultaCliente);
        etTituloConsultaCliente = vista.findViewById(R.id.etTituloConsultaCliente);
        etDescripcionConsultaCliente = vista.findViewById(R.id.etDescripcionConsultaCliente);
        btnEnviarConsultaCliente = vista.findViewById(R.id.btnEnviarConsultaCliente);

        Bundle datos = getArguments();

        if (datos != null) {
            idCliente = datos.getInt("id_cliente", -1);
            idAnimal = datos.getInt("id_animal", -1);
            idVeterinario = datos.getInt("id_veterinario", -1);
            nombreAnimal = datos.getString("nombre_animal", "");
        } else {
            idCliente = -1;
            idAnimal = -1;
            idVeterinario = -1;
            nombreAnimal = "";
        }

        tvMascotaNuevaConsultaCliente.setText("Mascota: " + nombreAnimal);

        btnEnviarConsultaCliente.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                enviarConsulta(vista);
            }
        });

        return vista;
    }

    private void enviarConsulta(final View vista) {

        final String titulo = etTituloConsultaCliente.getText().toString().trim();
        final String descripcion = etDescripcionConsultaCliente.getText().toString().trim();

        if (idCliente == -1) {
            Toast.makeText(getContext(), "No se recibió el cliente", Toast.LENGTH_SHORT).show();
            return;
        }

        if (idAnimal == -1) {
            Toast.makeText(getContext(), "No se recibió la mascota", Toast.LENGTH_SHORT).show();
            return;
        }

        if (idVeterinario == -1) {
            Toast.makeText(getContext(), "No se recibió el veterinario", Toast.LENGTH_SHORT).show();
            return;
        }

        if (titulo.isEmpty()) {
            Toast.makeText(getContext(), "Introduce un título", Toast.LENGTH_SHORT).show();
            return;
        }

        if (descripcion.isEmpty()) {
            Toast.makeText(getContext(), "Introduce una descripción", Toast.LENGTH_SHORT).show();
            return;
        }

        StringRequest request = new StringRequest(
                Request.Method.POST,
                URL_CREAR_CONSULTA,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {

                        Log.d("CREAR_CONSULTA_RES", response);

                        try {
                            JSONObject json = new JSONObject(response);

                            boolean success = json.optBoolean("success", false);

                            if (success) {

                                Toast.makeText(
                                        getContext(),
                                        "Consulta enviada correctamente",
                                        Toast.LENGTH_SHORT
                                ).show();

                                Navigation.findNavController(vista)
                                        .navigate(R.id.nav_principal_cliente);

                            } else {

                                String error = json.optString("error", "No se pudo crear la consulta");

                                Toast.makeText(
                                        getContext(),
                                        error,
                                        Toast.LENGTH_LONG
                                ).show();
                            }

                        } catch (Exception e) {

                            Log.e("CREAR_CONSULTA_JSON", "Error: " + e.getMessage());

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

                            Log.e("CREAR_CONSULTA_ERR", body);

                            try {
                                JSONObject json = new JSONObject(body);

                                String mensaje = json.optString(
                                        "error",
                                        "No se pudo crear la consulta"
                                );

                                Toast.makeText(
                                        getContext(),
                                        mensaje,
                                        Toast.LENGTH_LONG
                                ).show();

                            } catch (Exception e) {

                                Toast.makeText(
                                        getContext(),
                                        "No se pudo crear la consulta",
                                        Toast.LENGTH_LONG
                                ).show();
                            }

                        } else {

                            Log.e("CREAR_CONSULTA_ERR", error.toString());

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

                params.put("titulo", titulo);
                params.put("descripcion", descripcion);
                params.put("estado", "Pendiente");
                params.put("id_cliente", String.valueOf(idCliente));
                params.put("id_animal", String.valueOf(idAnimal));
                params.put("id_veterinario", String.valueOf(idVeterinario));

                Log.d("CREAR_CONSULTA_PAR", params.toString());

                return params;
            }
        };

        RequestQueue queue = Volley.newRequestQueue(requireContext());
        queue.add(request);
    }
}