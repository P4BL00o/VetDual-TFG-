package es.studium.vetdual.ui.Veterinario.cliente.consulta;

import android.app.AlertDialog;
import android.content.DialogInterface;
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

public class ModificarVacunaAnimalFragment extends Fragment {

    private TextView tvAnimalModificarVacuna;
    private Spinner spinnerVacunaModificar;
    private EditText etFechaAplicadaModificar;
    private EditText etProximaFechaModificar;
    private Spinner spinnerEstadoVacunaModificar;
    private Button btnModificarVacuna;
    private Button btnBorrarVacuna;

    private int idAnimal;
    private int idVacunaOriginal;
    private String nombreAnimal;
    private String nombreVacuna;
    private String estado;
    private String fechaAplicadaOriginal;
    private String fechaAplicada;
    private String proximaFecha;

    private int idVeterinario;

    private ArrayList<VacunaDisponible> listaVacunasDisponibles;
    private ArrayAdapter<VacunaDisponible> adapterVacunas;

    private static final String URL_MODIFICAR_VACUNA = "http://10.0.2.2/TFG2/modificar_vacuna_animal.php";
    private static final String URL_BORRAR_VACUNA = "http://10.0.2.2/TFG2/borrar_vacuna_animal.php";
    private static final String URL_VACUNAS_DISPONIBLES = "http://10.0.2.2/TFG2/vacunas.php?id_veterinario=";

    public ModificarVacunaAnimalFragment() {
        // Constructor vacío obligatorio
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        final View vista = inflater.inflate(R.layout.fragment_modificar_vacuna_animal, container, false);

        tvAnimalModificarVacuna = vista.findViewById(R.id.tvAnimalModificarVacuna);
        spinnerVacunaModificar = vista.findViewById(R.id.spinnerVacunaModificar);
        etFechaAplicadaModificar = vista.findViewById(R.id.etFechaAplicadaModificar);
        etProximaFechaModificar = vista.findViewById(R.id.etProximaFechaModificar);
        spinnerEstadoVacunaModificar = vista.findViewById(R.id.spinnerEstadoVacunaModificar);
        btnModificarVacuna = vista.findViewById(R.id.btnModificarVacuna);
        btnBorrarVacuna = vista.findViewById(R.id.btnBorrarVacuna);

        Bundle datos = getArguments();

        if (datos != null) {
            idAnimal = datos.getInt("id_animal", -1);
            idVacunaOriginal = datos.getInt("id_vacuna", -1);
            nombreAnimal = datos.getString("nombre_animal", "Mascota");
            nombreVacuna = datos.getString("nombre_vacuna", "");
            estado = datos.getString("estado", "Puesta");
            fechaAplicadaOriginal = datos.getString("fecha_aplicada_original", "");
            fechaAplicada = datos.getString("fecha_aplicada", "");
            proximaFecha = datos.getString("proxima_fecha", "");
        } else {
            idAnimal = -1;
            idVacunaOriginal = -1;
            nombreAnimal = "Mascota";
            nombreVacuna = "";
            estado = "Puesta";
            fechaAplicadaOriginal = "";
            fechaAplicada = "";
            proximaFecha = "";
        }

        idVeterinario = requireActivity()
                .getIntent()
                .getIntExtra("id_veterinario", -1);

        if (idVeterinario == -1) {
            idVeterinario = requireActivity()
                    .getIntent()
                    .getIntExtra("id_usuario", -1);
        }

        tvAnimalModificarVacuna.setText("Mascota: " + nombreAnimal);

        etFechaAplicadaModificar.setText(convertirFechaAEspanol(fechaAplicada));
        etProximaFechaModificar.setText(convertirFechaAEspanol(proximaFecha));

        prepararSpinnerEstados();
        prepararSpinnerVacunas();

        if (idVeterinario != -1) {
            cargarVacunasDisponibles();
        } else {
            Toast.makeText(getContext(), "No se recibió el veterinario", Toast.LENGTH_SHORT).show();
        }

        btnModificarVacuna.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                modificarVacuna(vista);
            }
        });

        btnBorrarVacuna.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                confirmarBorrado(vista);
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
        spinnerEstadoVacunaModificar.setAdapter(adapterEstados);

        if (estado.equalsIgnoreCase("Pendiente")) {
            spinnerEstadoVacunaModificar.setSelection(1);
        } else {
            spinnerEstadoVacunaModificar.setSelection(0);
        }
    }

    private void prepararSpinnerVacunas() {

        listaVacunasDisponibles = new ArrayList<VacunaDisponible>();

        adapterVacunas = new ArrayAdapter<VacunaDisponible>(
                requireContext(),
                android.R.layout.simple_spinner_item,
                listaVacunasDisponibles
        );

        adapterVacunas.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerVacunaModificar.setAdapter(adapterVacunas);
    }

    private void cargarVacunasDisponibles() {

        String url = URL_VACUNAS_DISPONIBLES + idVeterinario;

        Log.d("VACUNAS_MOD_URL", url);

        StringRequest request = new StringRequest(
                Request.Method.GET,
                url,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {

                        Log.d("VACUNAS_MOD_RESPONSE", response);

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

                            int posicionSeleccionada = 0;

                            for (int i = 0; i < vacunas.length(); i++) {

                                JSONObject obj = vacunas.getJSONObject(i);

                                int idVacuna = obj.getInt("id_vacuna");
                                String nombre = obj.getString("nombre_vacuna");

                                VacunaDisponible vacuna = new VacunaDisponible(
                                        idVacuna,
                                        nombre
                                );

                                listaVacunasDisponibles.add(vacuna);

                                if (idVacuna == idVacunaOriginal) {
                                    posicionSeleccionada = i;
                                }
                            }

                            adapterVacunas.notifyDataSetChanged();

                            if (listaVacunasDisponibles.isEmpty()) {
                                Toast.makeText(
                                        getContext(),
                                        "No hay vacunas registradas en el catálogo.",
                                        Toast.LENGTH_LONG
                                ).show();

                                btnModificarVacuna.setEnabled(false);
                            } else {
                                btnModificarVacuna.setEnabled(true);
                                spinnerVacunaModificar.setSelection(posicionSeleccionada);
                            }

                        } catch (Exception e) {

                            Log.e("VACUNAS_MOD_JSON", "Error: " + e.getMessage());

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

                            Log.e("VACUNAS_MOD_ERROR", body);

                            Toast.makeText(
                                    getContext(),
                                    body,
                                    Toast.LENGTH_LONG
                            ).show();

                        } else {

                            Log.e("VACUNAS_MOD_ERROR", error.toString());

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

    private void modificarVacuna(final View vista) {

        final String fechaAplicadaTexto = etFechaAplicadaModificar.getText().toString().trim();
        final String proximaFechaTexto = etProximaFechaModificar.getText().toString().trim();
        final String nuevoEstado = spinnerEstadoVacunaModificar.getSelectedItem().toString();

        if (idAnimal == -1 || idVacunaOriginal == -1) {
            Toast.makeText(getContext(), "No se recibió la vacuna", Toast.LENGTH_SHORT).show();
            return;
        }

        if (listaVacunasDisponibles == null || listaVacunasDisponibles.isEmpty()) {
            Toast.makeText(getContext(), "No hay vacunas disponibles", Toast.LENGTH_SHORT).show();
            return;
        }

        VacunaDisponible vacunaSeleccionada = (VacunaDisponible) spinnerVacunaModificar.getSelectedItem();

        if (vacunaSeleccionada == null) {
            Toast.makeText(getContext(), "Selecciona una vacuna", Toast.LENGTH_SHORT).show();
            return;
        }

        final int idVacunaNueva = vacunaSeleccionada.getIdVacuna();

        if (fechaAplicadaTexto.isEmpty()) {
            Toast.makeText(getContext(), "Introduce la fecha aplicada", Toast.LENGTH_SHORT).show();
            return;
        }

        final String nuevaFechaAplicada = convertirFechaAMysql(fechaAplicadaTexto);

        if (nuevaFechaAplicada.isEmpty()) {
            Toast.makeText(getContext(), "La fecha aplicada debe tener formato DD/MM/AAAA", Toast.LENGTH_SHORT).show();
            return;
        }

        String nuevaProximaFechaTemporal = "";

        if (!proximaFechaTexto.isEmpty()) {

            nuevaProximaFechaTemporal = convertirFechaAMysql(proximaFechaTexto);

            if (nuevaProximaFechaTemporal.isEmpty()) {
                Toast.makeText(getContext(), "La próxima fecha debe tener formato DD/MM/AAAA", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        final String nuevaProximaFecha = nuevaProximaFechaTemporal;

        StringRequest request = new StringRequest(
                Request.Method.POST,
                URL_MODIFICAR_VACUNA,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {

                        Log.d("MODIFICAR_VACUNA_RES", response);

                        try {
                            JSONObject json = new JSONObject(response);

                            boolean success = json.optBoolean("success", false);

                            if (success) {

                                Toast.makeText(
                                        getContext(),
                                        "Vacuna modificada correctamente",
                                        Toast.LENGTH_SHORT
                                ).show();

                                volverAVacunas(vista);

                            } else {

                                String error = json.optString("error", "No se pudo modificar la vacuna");

                                Toast.makeText(
                                        getContext(),
                                        error,
                                        Toast.LENGTH_LONG
                                ).show();
                            }

                        } catch (Exception e) {

                            Log.e("MODIFICAR_VACUNA_JSON", "Error: " + e.getMessage());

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

                            Log.e("MODIFICAR_VACUNA_ERR", body);

                            Toast.makeText(
                                    getContext(),
                                    body,
                                    Toast.LENGTH_LONG
                            ).show();

                        } else {

                            Log.e("MODIFICAR_VACUNA_ERR", error.toString());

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

                params.put("id_animal", String.valueOf(idAnimal));
                params.put("id_vacuna_original", String.valueOf(idVacunaOriginal));
                params.put("id_vacuna_nueva", String.valueOf(idVacunaNueva));
                params.put("estado", nuevoEstado);
                params.put("fecha_aplicada_original", limpiarFechaMysql(fechaAplicadaOriginal));
                params.put("fecha_aplicada", nuevaFechaAplicada);

                if (!nuevaProximaFecha.isEmpty()) {
                    params.put("proxima_fecha", nuevaProximaFecha);
                } else {
                    params.put("proxima_fecha", "");
                }

                Log.d("MODIFICAR_VACUNA_PAR", params.toString());

                return params;
            }
        };

        RequestQueue queue = Volley.newRequestQueue(requireContext());
        queue.add(request);
    }

    private void confirmarBorrado(final View vista) {

        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());

        builder.setTitle("Borrar vacuna");
        builder.setMessage("¿Estás seguro de que quieres borrar esta vacuna de la mascota?");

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

        if (idAnimal == -1 || idVacunaOriginal == -1) {
            Toast.makeText(getContext(), "No se recibió la vacuna", Toast.LENGTH_SHORT).show();
            return;
        }

        StringRequest request = new StringRequest(
                Request.Method.POST,
                URL_BORRAR_VACUNA,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {

                        Log.d("BORRAR_VACUNA_RES", response);

                        try {
                            JSONObject json = new JSONObject(response);

                            boolean success = json.optBoolean("success", false);

                            if (success) {

                                Toast.makeText(
                                        getContext(),
                                        "Vacuna borrada correctamente",
                                        Toast.LENGTH_SHORT
                                ).show();

                                volverAVacunas(vista);

                            } else {

                                String error = json.optString("error", "No se pudo borrar la vacuna");

                                Toast.makeText(
                                        getContext(),
                                        error,
                                        Toast.LENGTH_LONG
                                ).show();
                            }

                        } catch (Exception e) {

                            Log.e("BORRAR_VACUNA_JSON", "Error: " + e.getMessage());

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

                            Log.e("BORRAR_VACUNA_ERR", body);

                            Toast.makeText(
                                    getContext(),
                                    body,
                                    Toast.LENGTH_LONG
                            ).show();

                        } else {

                            Log.e("BORRAR_VACUNA_ERR", error.toString());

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

                params.put("id_animal", String.valueOf(idAnimal));
                params.put("id_vacuna", String.valueOf(idVacunaOriginal));
                params.put("fecha_aplicada", limpiarFechaMysql(fechaAplicadaOriginal));

                Log.d("BORRAR_VACUNA_PAR", params.toString());

                return params;
            }
        };

        RequestQueue queue = Volley.newRequestQueue(requireContext());
        queue.add(request);
    }

    private void volverAVacunas(View vista) {

        Bundle bundle = new Bundle();
        bundle.putInt("id_animal", idAnimal);
        bundle.putString("nombre_animal", nombreAnimal);

        Navigation.findNavController(vista)
                .navigate(R.id.nav_vacunas_animal, bundle);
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

    private String convertirFechaAEspanol(String fechaMysql) {

        if (fechaMysql == null) {
            return "";
        }

        fechaMysql = fechaMysql.trim();

        if (fechaMysql.isEmpty() || fechaMysql.equals("null")) {
            return "";
        }

        if (fechaMysql.contains(" ")) {
            fechaMysql = fechaMysql.split(" ")[0];
        }

        String[] partes = fechaMysql.split("-");

        if (partes.length != 3) {
            return fechaMysql;
        }

        String anio = partes[0];
        String mes = partes[1];
        String dia = partes[2];

        return dia + "/" + mes + "/" + anio;
    }

    private String limpiarFechaMysql(String fechaMysql) {

        if (fechaMysql == null) {
            return "";
        }

        fechaMysql = fechaMysql.trim();

        if (fechaMysql.contains(" ")) {
            return fechaMysql;
        }

        return fechaMysql + " 00:00:00";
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

        @NonNull
        @Override
        public String toString() {
            return nombreVacuna;
        }
    }
}