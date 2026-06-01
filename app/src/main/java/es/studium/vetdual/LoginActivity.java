package es.studium.vetdual;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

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
    private EditText etPassword;
    private Spinner spinnerTipo;
    private Button btnEntrar;

    /*
     * Si usas EMULADOR:
     * http://10.0.2.2/TFG2/login.php
     *
     * Si usas MÓVIL FÍSICO:
     * http://TU_IP/TFG2/login.php
     */
    private static final String URL_LOGIN = "http://10.0.2.2/TFG2/login.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etUsuario = findViewById(R.id.etUsuario);
        etPassword = findViewById(R.id.etPassword);
        spinnerTipo = findViewById(R.id.spinnerTipo);
        btnEntrar = findViewById(R.id.btnEntrar);

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this,
                R.array.tipos_usuario,
                android.R.layout.simple_spinner_item
        );

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerTipo.setAdapter(adapter);

        btnEntrar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                String user = etUsuario.getText().toString().trim();
                String pass = etPassword.getText().toString().trim();
                String tipo = spinnerTipo.getSelectedItem().toString().trim().toLowerCase();

                if (user.isEmpty() || pass.isEmpty()) {
                    Toast.makeText(
                            LoginActivity.this,
                            "Introduce usuario y contraseña",
                            Toast.LENGTH_SHORT
                    ).show();
                    return;
                }

                if (tipo.equals("elige como registrarte")) {
                    Toast.makeText(
                            LoginActivity.this,
                            "Selecciona Veterinario o Cliente",
                            Toast.LENGTH_SHORT
                    ).show();
                    return;
                }

                if (!tipo.equals("veterinario") && !tipo.equals("cliente")) {
                    Toast.makeText(
                            LoginActivity.this,
                            "Tipo de usuario no válido",
                            Toast.LENGTH_SHORT
                    ).show();
                    return;
                }

                login(user, pass, tipo);
            }
        });
    }

    private void login(final String user, final String pass, final String tipo) {

        StringRequest request = new StringRequest(
                Request.Method.POST,
                URL_LOGIN,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {

                        Log.d("LOGIN_RESPONSE", response);

                        try {
                            JSONObject obj = new JSONObject(response);

                            boolean success = obj.optBoolean("success", false);

                            if (!success) {
                                String error = obj.optString("error", "Credenciales incorrectas");

                                Toast.makeText(
                                        LoginActivity.this,
                                        error,
                                        Toast.LENGTH_LONG
                                ).show();
                                return;
                            }

                            JSONObject usuario = obj.getJSONObject("usuario");

                            Intent intent = new Intent(LoginActivity.this, MainActivity.class);

                            if (tipo.equals("veterinario")) {

                                int idVeterinario = usuario.getInt("id_veterinario");
                                String nombre = usuario.getString("nombre");

                                intent.putExtra("id_usuario", idVeterinario);
                                intent.putExtra("id_veterinario", idVeterinario);
                                intent.putExtra("nombre", nombre);
                                intent.putExtra("tipo", "veterinario");

                                Toast.makeText(
                                        LoginActivity.this,
                                        "Bienvenido " + nombre,
                                        Toast.LENGTH_SHORT
                                ).show();

                            } else if (tipo.equals("cliente")) {

                                int idCliente = usuario.getInt("id_cliente");
                                String nombre = usuario.getString("nombre");

                                int idVeterinario = -1;

                                if (usuario.has("id_veterinario") && !usuario.isNull("id_veterinario")) {
                                    idVeterinario = usuario.getInt("id_veterinario");
                                }

                                intent.putExtra("id_usuario", idCliente);
                                intent.putExtra("id_cliente", idCliente);
                                intent.putExtra("id_veterinario", idVeterinario);
                                intent.putExtra("nombre", nombre);
                                intent.putExtra("tipo", "cliente");

                                Toast.makeText(
                                        LoginActivity.this,
                                        "Bienvenido " + nombre,
                                        Toast.LENGTH_SHORT
                                ).show();
                            }

                            startActivity(intent);
                            finish();

                        } catch (Exception e) {

                            Log.e("LOGIN_JSON_ERROR", "Respuesta recibida: " + response);
                            Log.e("LOGIN_JSON_ERROR", "Error: " + e.getMessage());

                            Toast.makeText(
                                    LoginActivity.this,
                                    "Error leyendo datos: " + e.getMessage(),
                                    Toast.LENGTH_LONG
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

                            Log.e("LOGIN_VOLLEY_ERROR", body);

                            Toast.makeText(
                                    LoginActivity.this,
                                    body,
                                    Toast.LENGTH_LONG
                            ).show();

                        } else {

                            Log.e("LOGIN_VOLLEY_ERROR", error.toString());

                            Toast.makeText(
                                    LoginActivity.this,
                                    "Error de conexión: " + error.toString(),
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }
                }
        ) {
            @Override
            protected Map<String, String> getParams() {

                Map<String, String> params = new HashMap<String, String>();

                params.put("nombre", user);
                params.put("contrasena", pass);
                params.put("tipo", tipo);

                Log.d("LOGIN_PARAMS", params.toString());

                return params;
            }
        };

        RequestQueue queue = Volley.newRequestQueue(this);
        queue.add(request);
    }
}