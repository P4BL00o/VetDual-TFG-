package es.studium.vetdual.ui.Veterinario.cliente;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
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
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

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

public class FragmentClientes extends Fragment {

    private RecyclerView recyclerClientes;
    private Button btnNuevoCliente;
    private EditText etBuscarCliente;

    private ArrayList<Cliente> listaClientes;
    private ClienteAdapter adapter;

    private int idVeterinario;

    private static final String URL_CLIENTES = "http://10.0.2.2/TFG2/clientes.php?id_veterinario=";
    private static final String URL_BORRAR_CLIENTE = "http://10.0.2.2/TFG2/borrar_cliente.php";

    public FragmentClientes() {

    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        final View vista = inflater.inflate(R.layout.fragment_clientes, container, false);

        recyclerClientes = vista.findViewById(R.id.recyclerClientes);
        btnNuevoCliente = vista.findViewById(R.id.btnNuevoCliente);
        etBuscarCliente = vista.findViewById(R.id.etBuscarCliente);

        listaClientes = new ArrayList<Cliente>();

        adapter = new ClienteAdapter(
                listaClientes,
                new ClienteAdapter.OnClienteClickListener() {
                    @Override
                    public void onClienteClick(Cliente cliente) {

                        Bundle bundle = new Bundle();
                        bundle.putInt("id_cliente", cliente.getIdCliente());
                        bundle.putString("nombre_cliente", cliente.getNombre());

                        Navigation.findNavController(vista)
                                .navigate(R.id.nav_detalle_cliente, bundle);
                    }
                },
                new ClienteAdapter.OnClienteLongClickListener() {
                    @Override
                    public void onClienteLongClick(Cliente cliente) {

                        mostrarOpcionesCliente(cliente, vista);
                    }
                }
        );

        recyclerClientes.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerClientes.setAdapter(adapter);

        etBuscarCliente.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

                adapter.filtrar(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });

        idVeterinario = requireActivity()
                .getIntent()
                .getIntExtra("id_veterinario", -1);

        if (idVeterinario == -1) {
            idVeterinario = requireActivity()
                    .getIntent()
                    .getIntExtra("id_usuario", -1);
        }

        Log.d("CLIENTES_ID_VET", "ID veterinario recibido: " + idVeterinario);

        if (idVeterinario != -1) {
            cargarClientes(idVeterinario);
        } else {
            Log.e("CLIENTES_ID_VET", "No se recibió id_veterinario");
        }

        btnNuevoCliente.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Navigation.findNavController(vista)
                        .navigate(R.id.nav_nuevo_cliente);
            }
        });

        return vista;
    }

    private void mostrarOpcionesCliente(final Cliente cliente, final View vista) {

        String[] opciones = {"Editar cliente", "Eliminar cliente"};

        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle(cliente.getNombre());

        builder.setItems(opciones, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {

                if (which == 0) {

                    Bundle bundle = new Bundle();
                    bundle.putInt("id_cliente", cliente.getIdCliente());
                    bundle.putString("nombre_cliente", cliente.getNombre());
                    bundle.putString("foto_cliente", cliente.getFoto());

                    Navigation.findNavController(vista)
                            .navigate(R.id.nav_editar_cliente, bundle);

                } else if (which == 1) {

                    confirmarEliminarCliente(cliente);
                }
            }
        });

        builder.show();
    }

    private void confirmarEliminarCliente(final Cliente cliente) {

        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());

        builder.setTitle("Eliminar cliente");
        builder.setMessage("¿Seguro que quieres eliminar a " + cliente.getNombre() + "? También se eliminarán sus mascotas, consultas y vacunas asociadas.");

        builder.setPositiveButton("Eliminar", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {

                eliminarCliente(cliente.getIdCliente());
            }
        });

        builder.setNegativeButton("Cancelar", null);

        builder.show();
    }

    private void eliminarCliente(final int idCliente) {

        StringRequest request = new StringRequest(
                Request.Method.POST,
                URL_BORRAR_CLIENTE,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {

                        Log.d("BORRAR_CLIENTE_RES", response);

                        try {
                            JSONObject json = new JSONObject(response);

                            boolean success = json.optBoolean("success", false);

                            if (success) {

                                Toast.makeText(
                                        getContext(),
                                        "Cliente eliminado correctamente",
                                        Toast.LENGTH_SHORT
                                ).show();

                                if (idVeterinario != -1) {
                                    cargarClientes(idVeterinario);
                                }

                            } else {

                                String error = json.optString("error", "No se pudo eliminar el cliente");

                                Toast.makeText(
                                        getContext(),
                                        error,
                                        Toast.LENGTH_LONG
                                ).show();
                            }

                        } catch (Exception e) {

                            Log.e("BORRAR_CLIENTE_JSON", "Error: " + e.getMessage());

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

                            Log.e("BORRAR_CLIENTE_ERR", body);

                            Toast.makeText(
                                    getContext(),
                                    body,
                                    Toast.LENGTH_LONG
                            ).show();

                        } else {

                            Log.e("BORRAR_CLIENTE_ERR", error.toString());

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

                params.put("id_cliente", String.valueOf(idCliente));

                return params;
            }
        };

        RequestQueue queue = Volley.newRequestQueue(requireContext());
        queue.add(request);
    }

    private void cargarClientes(int idVeterinario) {

        String url = URL_CLIENTES + idVeterinario;

        Log.d("CLIENTES_URL", url);

        StringRequest request = new StringRequest(
                Request.Method.GET,
                url,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {

                        Log.d("CLIENTES_RESPONSE", response);

                        try {
                            JSONObject json = new JSONObject(response);

                            boolean success = json.optBoolean("success", false);

                            if (!success) {
                                Log.e("CLIENTES_ERROR", json.optString("error"));
                                return;
                            }

                            JSONArray clientes = json.getJSONArray("clientes");

                            listaClientes.clear();

                            for (int i = 0; i < clientes.length(); i++) {

                                JSONObject obj = clientes.getJSONObject(i);

                                int idCliente = obj.getInt("id_cliente");
                                String nombre = obj.getString("nombre");
                                int numAnimales = obj.getInt("num_animales");
                                String foto = obj.optString("foto", "");

                                Cliente cliente = new Cliente(
                                        idCliente,
                                        nombre,
                                        numAnimales,
                                        foto
                                );

                                listaClientes.add(cliente);
                            }

                            adapter.actualizarListaCompleta(listaClientes);

                            String textoBusqueda = etBuscarCliente.getText().toString();

                            if (!textoBusqueda.trim().isEmpty()) {
                                adapter.filtrar(textoBusqueda);
                            } else {
                                adapter.notifyDataSetChanged();
                            }

                        } catch (Exception e) {
                            Log.e("CLIENTES_JSON_ERROR", "Error: " + e.getMessage());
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

                            Log.e("CLIENTES_VOLLEY_ERROR", body);

                        } else {

                            Log.e("CLIENTES_VOLLEY_ERROR", error.toString());
                        }
                    }
                }
        );

        RequestQueue queue = Volley.newRequestQueue(requireContext());
        queue.add(request);
    }
}