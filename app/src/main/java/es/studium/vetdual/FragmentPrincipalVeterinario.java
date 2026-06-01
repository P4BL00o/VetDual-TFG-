package es.studium.vetdual;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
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

public class FragmentPrincipalVeterinario extends Fragment {

    private TextView tvSaludoVeterinario;
    private TextView tvTotalClientes;
    private TextView tvTotalMascotas;
    private TextView tvTotalConsultas;
    private TextView tvTotalVacunas;

    private Button btnVerClientesPrincipal;
    private Button btnVerConsultasPrincipal;
    private Button btnVerVacunasPrincipal;

    private int idVeterinario = -1;
    private String nombreVeterinario = "";

    private static final String URL_DASHBOARD = "http://10.0.2.2/TFG2/dashboard_veterinario.php?id_veterinario=";

    public FragmentPrincipalVeterinario() {

    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        final View vista = inflater.inflate(R.layout.fragment_principal_veterinario, container, false);

        tvSaludoVeterinario = vista.findViewById(R.id.tvSaludoVeterinario);
        tvTotalClientes = vista.findViewById(R.id.tvTotalClientes);
        tvTotalMascotas = vista.findViewById(R.id.tvTotalMascotas);
        tvTotalConsultas = vista.findViewById(R.id.tvTotalConsultas);
        tvTotalVacunas = vista.findViewById(R.id.tvTotalVacunas);

        btnVerClientesPrincipal = vista.findViewById(R.id.btnVerClientesPrincipal);
        btnVerConsultasPrincipal = vista.findViewById(R.id.btnVerConsultasPrincipal);
        btnVerVacunasPrincipal = vista.findViewById(R.id.btnVerVacunasPrincipal);

        idVeterinario = requireActivity()
                .getIntent()
                .getIntExtra("id_veterinario", -1);

        if (idVeterinario == -1) {
            idVeterinario = requireActivity()
                    .getIntent()
                    .getIntExtra("id_usuario", -1);
        }

        nombreVeterinario = requireActivity()
                .getIntent()
                .getStringExtra("nombre");

        if (nombreVeterinario == null || nombreVeterinario.trim().isEmpty()) {
            nombreVeterinario = "veterinario";
        }

        tvSaludoVeterinario.setText("Hola " + nombreVeterinario + " 👋");

        if (idVeterinario != -1) {
            cargarDashboard(idVeterinario);
        } else {
            Toast.makeText(getContext(), "No se recibió el veterinario", Toast.LENGTH_SHORT).show();
        }

        btnVerClientesPrincipal.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Navigation.findNavController(vista)
                        .navigate(R.id.nav_clientes);
            }
        });

        btnVerConsultasPrincipal.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Navigation.findNavController(vista)
                        .navigate(R.id.nav_consultas);
            }
        });

        btnVerVacunasPrincipal.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Navigation.findNavController(vista)
                        .navigate(R.id.nav_vacunas);
            }
        });

        return vista;
    }

    @Override
    public void onResume() {
        super.onResume();

        if (idVeterinario != -1) {
            cargarDashboard(idVeterinario);
        }
    }

    private void cargarDashboard(int idVeterinario) {

        String url = URL_DASHBOARD + idVeterinario;

        Log.d("DASHBOARD_URL", url);

        StringRequest request = new StringRequest(
                Request.Method.GET,
                url,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {

                        Log.d("DASHBOARD_RESPONSE", response);

                        try {

                            JSONObject json = new JSONObject(response);

                            boolean success = json.optBoolean("success", false);

                            if (!success) {
                                String error = json.optString("error", "Error cargando panel");
                                Toast.makeText(getContext(), error, Toast.LENGTH_LONG).show();
                                return;
                            }

                            int clientes = json.optInt("clientes", 0);
                            int mascotas = json.optInt("mascotas", 0);
                            int consultasPendientes = json.optInt("consultas_pendientes", 0);
                            int vacunas = json.optInt("vacunas", 0);

                            tvTotalClientes.setText(String.valueOf(clientes));
                            tvTotalMascotas.setText(String.valueOf(mascotas));
                            tvTotalConsultas.setText(String.valueOf(consultasPendientes));
                            tvTotalVacunas.setText(String.valueOf(vacunas));

                        } catch (Exception e) {

                            Log.e("DASHBOARD_JSON_ERROR", "Error: " + e.getMessage());

                            Toast.makeText(
                                    getContext(),
                                    "Error leyendo panel principal",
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

                            Log.e("DASHBOARD_VOLLEY_ERROR", body);

                            Toast.makeText(
                                    getContext(),
                                    body,
                                    Toast.LENGTH_LONG
                            ).show();

                        } else {

                            Log.e("DASHBOARD_VOLLEY_ERROR", error.toString());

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