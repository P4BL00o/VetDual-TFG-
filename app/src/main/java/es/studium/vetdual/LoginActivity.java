package es.studium.vetdual;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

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

public class LoginActivity extends AppCompatActivity {

    private EditText etUsuario;
    private EditText etContrasena;
    private Spinner spinnerTipo;
    private Button btnLogin;

    private static final String URL_LOGIN = "http://10.0.2.2/TFG2/login.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etUsuario = findViewById(R.id.etUsuario);
        etContrasena = findViewById(R.id.etPassword);
        spinnerTipo = findViewById(R.id.spinnerTipo);
        btnLogin = findViewById(R.id.btnEntrar);

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this,
                R.array.tipos_usuario,
                android.R.layout.simple_spinner_item
        );

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerTipo.setAdapter(adapter);

        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                login();
            }
        });
    }

    private void login() {

        final String nombre = etUsuario.getText().toString().trim();
        final String contrasena = etContrasena.getText().toString().trim();
        String tipoSeleccionado = spinnerTipo.getSelectedItem().toString();

        if (nombre.isEmpty()) {
            Toast.makeText(this, "Introduce el usuario", Toast.LENGTH_SHORT).show();
            return;
        }

        if (contrasena.isEmpty()) {
            Toast.makeText(this, "Introduce la contraseña", Toast.LENGTH_SHORT).show();
            return;
        }

        if (tipoSeleccionado.equalsIgnoreCase("Elige")) {
            Toast.makeText(this, "Selecciona un tipo de usuario", Toast.LENGTH_SHORT).show();
            return;
        }

        final String tipo;

        if (tipoSeleccionado.equalsIgnoreCase("Veterinario")) {
            tipo = "veterinario";
        } else if (tipoSeleccionado.equalsIgnoreCase("Cliente")) {
            tipo = "cliente";
        } else {
            Toast.makeText(this, "Tipo de usuario no válido", Toast.LENGTH_SHORT).show();
            return;
        }

        StringRequest request = new StringRequest(
                Request.Method.POST,
                URL_LOGIN,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {

                        try {

                            JSONObject json = new JSONObject(response);

                            boolean success = json.optBoolean("success", false);

                            if (success) {

                                String rol = json.optString("rol", "");
                                String nombreUsuario = json.optString("nombre", "");
                                int id = json.optInt("id", -1);

                                Intent intent = new Intent(LoginActivity.this, MainActivity.class);

                                intent.putExtra("tipo", rol);
                                intent.putExtra("nombre", nombreUsuario);
                                intent.putExtra("id_usuario", id);

                                if (rol.equals("veterinario")) {

                                    int idVeterinario = json.optInt("id_veterinario", id);

                                    intent.putExtra("id_veterinario", idVeterinario);

                                } else if (rol.equals("cliente")) {

                                    int idCliente = json.optInt("id_cliente", id);
                                    int idVeterinario = json.optInt("id_veterinario", -1);

                                    intent.putExtra("id_cliente", idCliente);
                                    intent.putExtra("id_veterinario", idVeterinario);
                                }

                                startActivity(intent);
                                finish();

                            } else {

                                String error = json.optString("error", "Usuario o contraseña incorrectos");

                                Toast.makeText(
                                        LoginActivity.this,
                                        error,
                                        Toast.LENGTH_SHORT
                                ).show();
                            }

                        } catch (Exception e) {

                            Toast.makeText(
                                    LoginActivity.this,
                                    "Error leyendo respuesta del servidor",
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

                            try {

                                JSONObject json = new JSONObject(body);

                                String mensaje = json.optString(
                                        "error",
                                        "Usuario o contraseña incorrectos"
                                );

                                Toast.makeText(
                                        LoginActivity.this,
                                        mensaje,
                                        Toast.LENGTH_SHORT
                                ).show();

                            } catch (Exception e) {

                                Toast.makeText(
                                        LoginActivity.this,
                                        "Usuario o contraseña incorrectos",
                                        Toast.LENGTH_SHORT
                                ).show();
                            }

                        } else {

                            Toast.makeText(
                                    LoginActivity.this,
                                    "Error de conexión con el servidor",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    }
                }
        ) {
            @Override
            protected Map<String, String> getParams() {

                Map<String, String> params = new HashMap<String, String>();

                params.put("tipo", tipo);
                params.put("nombre", nombre);
                params.put("contrasena", contrasena);

                return params;
            }
        };

        RequestQueue queue = Volley.newRequestQueue(this);
        queue.add(request);
    }
}