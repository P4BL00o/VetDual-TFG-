package es.studium.vetdual.ui.cliente;

import android.content.Intent;
import android.net.Uri;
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

import es.studium.vetdual.R;

public class FragmentInicioCliente extends Fragment {

    private TextView tvSaludoCliente;
    private TextView tvTotalMascotasCliente;
    private TextView tvTotalConsultasCliente;
    private TextView tvTotalPendientesCliente;

    private Button btnVerMascotasInicioCliente;
    private Button btnVerConsultasInicioCliente;
    private Button btnLlamarVeterinario;

    private int idCliente = -1;
    private String nombreCliente = "";


    private static final String TELEFONO_VETERINARIO = "+34600123456";

    private static final String URL_DASHBOARD_CLIENTE = "http://10.0.2.2/TFG2/dashboard_cliente.php?id_cliente=";

    public FragmentInicioCliente() {

    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        final View vista = inflater.inflate(R.layout.fragment_inicio_cliente, container, false);

        tvSaludoCliente = vista.findViewById(R.id.tvSaludoCliente);
        tvTotalMascotasCliente = vista.findViewById(R.id.tvTotalMascotasCliente);
        tvTotalConsultasCliente = vista.findViewById(R.id.tvTotalConsultasCliente);
        tvTotalPendientesCliente = vista.findViewById(R.id.tvTotalPendientesCliente);

        btnVerMascotasInicioCliente = vista.findViewById(R.id.btnVerMascotasInicioCliente);
        btnVerConsultasInicioCliente = vista.findViewById(R.id.btnVerConsultasInicioCliente);
        btnLlamarVeterinario = vista.findViewById(R.id.btnLlamarVeterinario);

        idCliente = requireActivity()
                .getIntent()
                .getIntExtra("id_cliente", -1);

        if (idCliente == -1) {
            idCliente = requireActivity()
                    .getIntent()
                    .getIntExtra("id_usuario", -1);
        }

        nombreCliente = requireActivity()
                .getIntent()
                .getStringExtra("nombre");

        if (nombreCliente == null || nombreCliente.trim().isEmpty()) {
            nombreCliente = "cliente";
        }

        tvSaludoCliente.setText("Hola " + nombreCliente + " 👋");

        if (idCliente != -1) {
            cargarDashboardCliente(idCliente);
        } else {
            Toast.makeText(getContext(), "No se recibió el cliente", Toast.LENGTH_SHORT).show();
        }

        btnVerMascotasInicioCliente.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Navigation.findNavController(vista)
                        .navigate(R.id.nav_principal_cliente);
            }
        });

        btnVerConsultasInicioCliente.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Navigation.findNavController(vista)
                        .navigate(R.id.nav_consultas_cliente);
            }
        });

        btnLlamarVeterinario.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                abrirLlamadaVeterinario();
            }
        });

        return vista;
    }

    @Override
    public void onResume() {
        super.onResume();

        if (idCliente != -1) {
            cargarDashboardCliente(idCliente);
        }
    }

    private void abrirLlamadaVeterinario() {

        Intent intent = new Intent(Intent.ACTION_DIAL);
        intent.setData(Uri.parse("tel:" + TELEFONO_VETERINARIO));

        try {

            startActivity(intent);

        } catch (Exception e) {

            Toast.makeText(
                    getContext(),
                    "No se pudo abrir la aplicación de teléfono",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    private void cargarDashboardCliente(int idCliente) {

        String url = URL_DASHBOARD_CLIENTE + idCliente;

        Log.d("DASHBOARD_CLIENTE_URL", url);

        StringRequest request = new StringRequest(
                Request.Method.GET,
                url,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {

                        Log.d("DASHBOARD_CLIENTE_RES", response);

                        try {

                            JSONObject json = new JSONObject(response);

                            boolean success = json.optBoolean("success", false);

                            if (!success) {
                                String error = json.optString("error", "Error cargando inicio");
                                Toast.makeText(getContext(), error, Toast.LENGTH_LONG).show();
                                return;
                            }

                            int mascotas = json.optInt("mascotas", 0);
                            int consultas = json.optInt("consultas", 0);
                            int pendientes = json.optInt("consultas_pendientes", 0);

                            tvTotalMascotasCliente.setText(String.valueOf(mascotas));
                            tvTotalConsultasCliente.setText(String.valueOf(consultas));
                            tvTotalPendientesCliente.setText(String.valueOf(pendientes));

                        } catch (Exception e) {

                            Log.e("DASHBOARD_CLIENTE_JSON", "Error: " + e.getMessage());

                            Toast.makeText(
                                    getContext(),
                                    "Error leyendo inicio del cliente",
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

                            Log.e("DASHBOARD_CLIENTE_ERR", body);

                            Toast.makeText(
                                    getContext(),
                                    body,
                                    Toast.LENGTH_LONG
                            ).show();

                        } else {

                            Log.e("DASHBOARD_CLIENTE_ERR", error.toString());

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