package es.studium.vetdual.ui.Veterinario.cliente.Vacunas;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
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

public class NuevaVacunaCatalogoFragment extends Fragment {

    private EditText etNombreVacunaCatalogo;
    private Button btnCrearVacunaCatalogo;

    private int idVeterinario;

    private static final String URL_CREAR_VACUNA = "http://10.0.2.2/TFG2/vacunas.php";

    public NuevaVacunaCatalogoFragment() {
        // Constructor vacío obligatorio
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        final View vista = inflater.inflate(R.layout.fragment_nueva_vacuna_catalogo, container, false);

        etNombreVacunaCatalogo = vista.findViewById(R.id.etNombreVacunaCatalogo);
        btnCrearVacunaCatalogo = vista.findViewById(R.id.btnCrearVacunaCatalogo);

        idVeterinario = requireActivity()
                .getIntent()
                .getIntExtra("id_veterinario", -1);

        if (idVeterinario == -1) {
            idVeterinario = requireActivity()
                    .getIntent()
                    .getIntExtra("id_usuario", -1);
        }

        btnCrearVacunaCatalogo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                crearVacuna(vista);
            }
        });

        return vista;
    }

    private void crearVacuna(final View vista) {

        final String nombreVacuna = etNombreVacunaCatalogo.getText().toString().trim();

        if (idVeterinario == -1) {
            Toast.makeText(getContext(), "No se recibió el veterinario", Toast.LENGTH_SHORT).show();
            return;
        }

        if (nombreVacuna.isEmpty()) {
            Toast.makeText(getContext(), "Introduce el nombre de la vacuna", Toast.LENGTH_SHORT).show();
            return;
        }

        StringRequest request = new StringRequest(
                Request.Method.POST,
                URL_CREAR_VACUNA,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {

                        Log.d("CREAR_VACUNA_CAT_RES", response);

                        try {
                            JSONObject json = new JSONObject(response);

                            boolean success = json.optBoolean("success", false);

                            if (success) {

                                Toast.makeText(
                                        getContext(),
                                        "Vacuna creada correctamente",
                                        Toast.LENGTH_SHORT
                                ).show();

                                Navigation.findNavController(vista)
                                        .navigate(R.id.nav_vacunas);

                            } else {

                                String error = json.optString("error", "No se pudo crear la vacuna");

                                Toast.makeText(
                                        getContext(),
                                        error,
                                        Toast.LENGTH_LONG
                                ).show();
                            }

                        } catch (Exception e) {

                            Log.e("CREAR_VACUNA_CAT_JSON", "Error: " + e.getMessage());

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

                            Log.e("CREAR_VACUNA_CAT_ERR", body);

                            Toast.makeText(
                                    getContext(),
                                    body,
                                    Toast.LENGTH_LONG
                            ).show();

                        } else {

                            Log.e("CREAR_VACUNA_CAT_ERR", error.toString());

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

                params.put("nombre_vacuna", nombreVacuna);
                params.put("id_veterinario", String.valueOf(idVeterinario));

                Log.d("CREAR_VACUNA_CAT_PAR", params.toString());

                return params;
            }
        };

        RequestQueue queue = Volley.newRequestQueue(requireContext());
        queue.add(request);
    }
}