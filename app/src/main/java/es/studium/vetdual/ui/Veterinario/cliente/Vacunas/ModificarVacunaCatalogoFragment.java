package es.studium.vetdual.ui.Veterinario.cliente.Vacunas;

import android.app.AlertDialog;
import android.content.DialogInterface;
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

public class ModificarVacunaCatalogoFragment extends Fragment {

    private EditText etNombreVacunaCatalogoModificar;
    private Button btnGuardarVacunaCatalogo;
    private Button btnBorrarVacunaCatalogo;

    private int idVacuna;
    private String nombreVacuna;


    private static final String URL_MODIFICAR_VACUNA = "http://10.0.2.2/TFG2/modificar_vacuna_catalogo.php";
    private static final String URL_BORRAR_VACUNA = "http://10.0.2.2/TFG2/borrar_vacuna_catalogo.php";

    public ModificarVacunaCatalogoFragment() {

    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        final View vista = inflater.inflate(R.layout.fragment_modificar_vacuna_catalogo, container, false);

        etNombreVacunaCatalogoModificar = vista.findViewById(R.id.etNombreVacunaCatalogoModificar);
        btnGuardarVacunaCatalogo = vista.findViewById(R.id.btnGuardarVacunaCatalogo);
        btnBorrarVacunaCatalogo = vista.findViewById(R.id.btnBorrarVacunaCatalogo);

        Bundle datos = getArguments();

        if (datos != null) {
            idVacuna = datos.getInt("id_vacuna", -1);
            nombreVacuna = datos.getString("nombre_vacuna", "");
        } else {
            idVacuna = -1;
            nombreVacuna = "";
        }

        etNombreVacunaCatalogoModificar.setText(nombreVacuna);

        btnGuardarVacunaCatalogo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                modificarVacuna(vista);
            }
        });

        btnBorrarVacunaCatalogo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                confirmarBorrado(vista);
            }
        });

        return vista;
    }

    private void modificarVacuna(final View vista) {

        final String nuevoNombre = etNombreVacunaCatalogoModificar.getText().toString().trim();

        if (idVacuna == -1) {
            Toast.makeText(getContext(), "No se recibió la vacuna", Toast.LENGTH_SHORT).show();
            return;
        }

        if (nuevoNombre.isEmpty()) {
            Toast.makeText(getContext(), "Introduce el nombre de la vacuna", Toast.LENGTH_SHORT).show();
            return;
        }

        StringRequest request = new StringRequest(
                Request.Method.POST,
                URL_MODIFICAR_VACUNA,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {

                        Log.d("MOD_VACUNA_CAT_RES", response);

                        try {
                            JSONObject json = new JSONObject(response);

                            boolean success = json.optBoolean("success", false);

                            if (success) {

                                Toast.makeText(
                                        getContext(),
                                        "Vacuna modificada correctamente",
                                        Toast.LENGTH_SHORT
                                ).show();

                                Navigation.findNavController(vista)
                                        .navigate(R.id.nav_vacunas);

                            } else {

                                String error = json.optString("error", "No se pudo modificar la vacuna");

                                Toast.makeText(
                                        getContext(),
                                        error,
                                        Toast.LENGTH_LONG
                                ).show();
                            }

                        } catch (Exception e) {

                            Log.e("MOD_VACUNA_CAT_JSON", "Error: " + e.getMessage());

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

                            Log.e("MOD_VACUNA_CAT_ERR", body);

                            try {
                                JSONObject json = new JSONObject(body);

                                String mensaje = json.optString(
                                        "error",
                                        "No se pudo modificar la vacuna"
                                );

                                Toast.makeText(
                                        getContext(),
                                        mensaje,
                                        Toast.LENGTH_LONG
                                ).show();

                            } catch (Exception e) {

                                Toast.makeText(
                                        getContext(),
                                        "No se pudo modificar la vacuna",
                                        Toast.LENGTH_LONG
                                ).show();
                            }

                        } else {

                            Log.e("MOD_VACUNA_CAT_ERR", error.toString());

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

                params.put("id_vacuna", String.valueOf(idVacuna));
                params.put("nombre_vacuna", nuevoNombre);

                Log.d("MOD_VACUNA_CAT_PAR", params.toString());

                return params;
            }
        };

        RequestQueue queue = Volley.newRequestQueue(requireContext());
        queue.add(request);
    }

    private void confirmarBorrado(final View vista) {

        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());

        builder.setTitle("Borrar vacuna");
        builder.setMessage("Solo se podrá borrar si no está asignada a ninguna mascota. ¿Quieres continuar?");

        builder.setPositiveButton("Sí", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {

                borrarVacuna(vista);
            }
        });

        builder.setNegativeButton("No", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {

                dialog.dismiss();
            }
        });

        builder.show();
    }

    private void borrarVacuna(final View vista) {

        if (idVacuna == -1) {
            Toast.makeText(getContext(), "No se recibió la vacuna", Toast.LENGTH_SHORT).show();
            return;
        }

        StringRequest request = new StringRequest(
                Request.Method.POST,
                URL_BORRAR_VACUNA,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {

                        Log.d("BORRAR_VACUNA_CAT_RES", response);

                        try {
                            JSONObject json = new JSONObject(response);

                            boolean success = json.optBoolean("success", false);

                            if (success) {

                                Toast.makeText(
                                        getContext(),
                                        "Vacuna borrada correctamente",
                                        Toast.LENGTH_SHORT
                                ).show();

                                Navigation.findNavController(vista)
                                        .navigate(R.id.nav_vacunas);

                            } else {

                                String error = json.optString(
                                        "error",
                                        "No se pudo borrar la vacuna"
                                );

                                Toast.makeText(
                                        getContext(),
                                        error,
                                        Toast.LENGTH_LONG
                                ).show();
                            }

                        } catch (Exception e) {

                            Log.e("BORRAR_VACUNA_CAT_JSON", "Error: " + e.getMessage());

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

                            Log.e("BORRAR_VACUNA_CAT_ERR", body);

                            try {
                                JSONObject json = new JSONObject(body);

                                String mensaje = json.optString(
                                        "error",
                                        "No se pudo borrar la vacuna"
                                );

                                Toast.makeText(
                                        getContext(),
                                        mensaje,
                                        Toast.LENGTH_LONG
                                ).show();

                            } catch (Exception e) {

                                Toast.makeText(
                                        getContext(),
                                        "No se pudo borrar la vacuna",
                                        Toast.LENGTH_LONG
                                ).show();
                            }

                        } else {

                            Log.e("BORRAR_VACUNA_CAT_ERR", error.toString());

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

                params.put("id_vacuna", String.valueOf(idVacuna));

                Log.d("BORRAR_VACUNA_CAT_PAR", params.toString());

                return params;
            }
        };

        RequestQueue queue = Volley.newRequestQueue(requireContext());
        queue.add(request);
    }
}