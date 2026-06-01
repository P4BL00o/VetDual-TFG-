package es.studium.vetdual.ui.Veterinario.cliente.consulta;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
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

import org.json.JSONArray;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import es.studium.vetdual.R;

public class NuevaVacunaAnimalFragment extends Fragment {

    private TextView tvAnimalNuevaVacuna;
    private Spinner spinnerVacunasDisponibles;
    private EditText etFechaAplicada;
    private EditText etProximaFecha;
    private Spinner spinnerEstadoVacuna;
    private Button btnCrearNuevaVacuna;

    private int idAnimal;
    private String nombreAnimal;
    private int idVeterinario;

    private ArrayList<VacunaDisponible> listaVacunasDisponibles;
    private ArrayAdapter<VacunaDisponible> adapterVacunas;


    private static final String URL_VACUNAS_DISPONIBLES = "http://10.0.2.2/TFG2/vacunas.php?id_veterinario=";
    private static final String URL_ASOCIAR_VACUNA = "http://10.0.2.2/TFG2/animales_vacunas.php";

    public NuevaVacunaAnimalFragment() {

    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        final View vista = inflater.inflate(R.layout.fragment_nueva_vacuna_animal, container, false);

        tvAnimalNuevaVacuna = vista.findViewById(R.id.tvAnimalNuevaVacuna);
        spinnerVacunasDisponibles = vista.findViewById(R.id.spinnerVacunasDisponibles);
        etFechaAplicada = vista.findViewById(R.id.etFechaAplicada);
        etProximaFecha = vista.findViewById(R.id.etProximaFecha);
        spinnerEstadoVacuna = vista.findViewById(R.id.spinnerEstadoVacuna);
        btnCrearNuevaVacuna = vista.findViewById(R.id.btnCrearNuevaVacuna);

        Bundle datos = getArguments();

        if (datos != null) {
            idAnimal = datos.getInt("id_animal", -1);
            nombreAnimal = datos.getString("nombre_animal", "Mascota");
        } else {
            idAnimal = -1;
            nombreAnimal = "Mascota";
        }

        idVeterinario = requireActivity()
                .getIntent()
                .getIntExtra("id_veterinario", -1);

        if (idVeterinario == -1) {
            idVeterinario = requireActivity()
                    .getIntent()
                    .getIntExtra("id_usuario", -1);
        }

        tvAnimalNuevaVacuna.setText("Mascota: " + nombreAnimal);

        prepararSpinnerEstados();
        prepararSpinnerVacunas();

        if (idVeterinario != -1) {
            cargarVacunasDisponibles();
        } else {
            Toast.makeText(getContext(), "No se recibió el veterinario", Toast.LENGTH_SHORT).show();
        }

        btnCrearNuevaVacuna.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                asociarVacunaAnimal(vista);
            }
        });

        return vista;
    }

    private void prepararSpinnerEstados() {

        String[] estados = {"Puesta", "Pendiente"};

        ArrayAdapter<String> adapterEstados = new ArrayAdapter<String>(
                requireContext(),
                android.R.layout.simple_spinner_item,
                estados
        );

        adapterEstados.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerEstadoVacuna.setAdapter(adapterEstados);
    }

    private void prepararSpinnerVacunas() {

        listaVacunasDisponibles = new ArrayList<VacunaDisponible>();

        adapterVacunas = new ArrayAdapter<VacunaDisponible>(
                requireContext(),
                android.R.layout.simple_spinner_item,
                listaVacunasDisponibles
        );

        adapterVacunas.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerVacunasDisponibles.setAdapter(adapterVacunas);
    }

    private void cargarVacunasDisponibles() {

        String url = URL_VACUNAS_DISPONIBLES + idVeterinario;

        Log.d("VACUNAS_DISP_URL", url);

        StringRequest request = new StringRequest(
                Request.Method.GET,
                url,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {

                        Log.d("VACUNAS_DISP_RESPONSE", response);

                        try {
                            JSONObject json = new JSONObject(response);

                            boolean success = json.optBoolean("success", false);

                            if (!success) {
                                String error = json.optString("error", "No se pudieron cargar las vacunas");
                                Toast.makeText(getContext(), error, Toast.LENGTH_LONG).show();
                                return;
                            }

                            JSONArray vacunas = json.getJSONArray("vacunas");

                            listaVacunasDisponibles.clear();

                            for (int i = 0; i < vacunas.length(); i++) {

                                JSONObject obj = vacunas.getJSONObject(i);

                                int idVacuna = obj.getInt("id_vacuna");
                                String nombreVacuna = obj.getString("nombre_vacuna");

                                VacunaDisponible vacuna = new VacunaDisponible(
                                        idVacuna,
                                        nombreVacuna
                                );

                                listaVacunasDisponibles.add(vacuna);
                            }

                            adapterVacunas.notifyDataSetChanged();

                            if (listaVacunasDisponibles.isEmpty()) {
                                Toast.makeText(
                                        getContext(),
                                        "No hay vacunas registradas. Crea primero una vacuna en el menú Vacunas.",
                                        Toast.LENGTH_LONG
                                ).show();

                                btnCrearNuevaVacuna.setEnabled(false);
                            } else {
                                btnCrearNuevaVacuna.setEnabled(true);
                            }

                        } catch (Exception e) {

                            Log.e("VACUNAS_DISP_JSON", "Error: " + e.getMessage());

                            Toast.makeText(
                                    getContext(),
                                    "Error leyendo vacunas disponibles",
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

                            Log.e("VACUNAS_DISP_ERROR", body);

                            Toast.makeText(
                                    getContext(),
                                    body,
                                    Toast.LENGTH_LONG
                            ).show();

                        } else {

                            Log.e("VACUNAS_DISP_ERROR", error.toString());

                            Toast.makeText(
                                    getContext(),
                                    "Error de conexión al cargar vacunas",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    }
                }
        );

        RequestQueue queue = Volley.newRequestQueue(requireContext());
        queue.add(request);
    }

    private void asociarVacunaAnimal(final View vista) {

        if (idAnimal == -1) {
            Toast.makeText(getContext(), "No se recibió la mascota", Toast.LENGTH_SHORT).show();
            return;
        }

        if (listaVacunasDisponibles == null || listaVacunasDisponibles.isEmpty()) {
            Toast.makeText(getContext(), "No hay vacunas disponibles", Toast.LENGTH_SHORT).show();
            return;
        }

        VacunaDisponible vacunaSeleccionada = (VacunaDisponible) spinnerVacunasDisponibles.getSelectedItem();

        if (vacunaSeleccionada == null) {
            Toast.makeText(getContext(), "Selecciona una vacuna", Toast.LENGTH_SHORT).show();
            return;
        }

        final int idVacuna = vacunaSeleccionada.getIdVacuna();

        final String fechaAplicadaTexto = etFechaAplicada.getText().toString().trim();
        final String proximaFechaTexto = etProximaFecha.getText().toString().trim();
        final String estado = spinnerEstadoVacuna.getSelectedItem().toString();

        if (fechaAplicadaTexto.isEmpty()) {
            Toast.makeText(getContext(), "Introduce la fecha aplicada", Toast.LENGTH_SHORT).show();
            return;
        }

        final String fechaAplicada = convertirFechaAMysql(fechaAplicadaTexto);

        if (fechaAplicada.isEmpty()) {
            Toast.makeText(getContext(), "La fecha aplicada debe tener formato DD/MM/AAAA", Toast.LENGTH_SHORT).show();
            return;
        }

        String proximaFechaConvertida = "";

        if (!proximaFechaTexto.isEmpty()) {

            proximaFechaConvertida = convertirFechaAMysql(proximaFechaTexto);

            if (proximaFechaConvertida.isEmpty()) {
                Toast.makeText(getContext(), "La próxima fecha debe tener formato DD/MM/AAAA", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        final String proximaFecha = proximaFechaConvertida;

        StringRequest request = new StringRequest(
                Request.Method.POST,
                URL_ASOCIAR_VACUNA,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {

                        Log.d("ASOCIAR_VACUNA_RESPONSE", response);

                        try {
                            JSONObject json = new JSONObject(response);

                            boolean success = json.optBoolean("success", false);

                            if (success) {

                                Toast.makeText(
                                        getContext(),
                                        "Vacuna añadida a la mascota",
                                        Toast.LENGTH_SHORT
                                ).show();

                                Bundle bundle = new Bundle();
                                bundle.putInt("id_animal", idAnimal);
                                bundle.putString("nombre_animal", nombreAnimal);

                                Navigation.findNavController(vista)
                                        .navigate(R.id.nav_vacunas_animal, bundle);

                            } else {

                                String error = json.optString("error", "No se pudo asociar la vacuna");

                                Toast.makeText(
                                        getContext(),
                                        error,
                                        Toast.LENGTH_LONG
                                ).show();
                            }

                        } catch (Exception e) {

                            Log.e("ASOCIAR_VACUNA_JSON", "Error: " + e.getMessage());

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

                            Log.e("ASOCIAR_VACUNA_ERROR", body);

                            Toast.makeText(
                                    getContext(),
                                    body,
                                    Toast.LENGTH_LONG
                            ).show();

                        } else {

                            Log.e("ASOCIAR_VACUNA_ERROR", error.toString());

                            Toast.makeText(
                                    getContext(),
                                    "Error de conexión al asociar vacuna",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    }
                }
        ) {
            @Override
            protected Map<String, String> getParams() {

                Map<String, String> params = new HashMap<String, String>();

                params.put("id_animal", String.valueOf(idAnimal));
                params.put("id_vacuna", String.valueOf(idVacuna));
                params.put("estado", estado);
                params.put("fecha_aplicada", fechaAplicada);

                if (!proximaFecha.isEmpty()) {
                    params.put("proxima_fecha", proximaFecha);
                }

                Log.d("ASOCIAR_VACUNA_PARAMS", params.toString());

                return params;
            }
        };

        RequestQueue queue = Volley.newRequestQueue(requireContext());
        queue.add(request);
    }

    private String convertirFechaAMysql(String fechaEsp) {

        if (fechaEsp == null || fechaEsp.trim().isEmpty()) {
            return "";
        }

        fechaEsp = fechaEsp.trim();
        fechaEsp = fechaEsp.replace("-", "/");

        String[] partes = fechaEsp.split("/");

        if (partes.length != 3) {
            return "";
        }

        String dia = partes[0].trim();
        String mes = partes[1].trim();
        String anio = partes[2].trim();

        if (dia.length() == 1) {
            dia = "0" + dia;
        }

        if (mes.length() == 1) {
            mes = "0" + mes;
        }

        if (dia.length() != 2 || mes.length() != 2 || anio.length() != 4) {
            return "";
        }

        return anio + "-" + mes + "-" + dia;
    }

    private static class VacunaDisponible {

        private int idVacuna;
        private String nombreVacuna;

        public VacunaDisponible(int idVacuna, String nombreVacuna) {
            this.idVacuna = idVacuna;
            this.nombreVacuna = nombreVacuna;
        }

        public int getIdVacuna() {
            return idVacuna;
        }

        public String getNombreVacuna() {
            return nombreVacuna;
        }

        @NonNull
        @Override
        public String toString() {
            return nombreVacuna;
        }
    }
}