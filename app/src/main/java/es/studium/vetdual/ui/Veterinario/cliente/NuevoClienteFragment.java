package es.studium.vetdual.ui.Veterinario.cliente;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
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
import com.bumptech.glide.Glide;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import es.studium.vetdual.R;

public class NuevoClienteFragment extends Fragment {

    private TextView tvTituloNuevoCliente;
    private TextView btnCerrarNuevoCliente;

    private ImageView imgFotoCliente;
    private Button btnSeleccionarFotoCliente;
    private Button btnCrearCliente;

    private EditText etNombreCliente;
    private EditText etContrasenaCliente;
    private EditText etNumMascotas;

    private int idVeterinario;
    private String imagenBase64;

    private static final int CODIGO_SELECCIONAR_IMAGEN = 200;

    private static final String URL_CLIENTES = "http://10.0.2.2/TFG2/clientes.php";
    private static final String URL_SUBIR_FOTO_CLIENTE = "http://10.0.2.2/TFG2/subir_foto_cliente.php";

    public NuevoClienteFragment() {

    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        final View vista = inflater.inflate(R.layout.fragment_nuevo_cliente, container, false);

        tvTituloNuevoCliente = vista.findViewById(R.id.tvTituloNuevoCliente);
        btnCerrarNuevoCliente = vista.findViewById(R.id.btnCerrarNuevoCliente);

        imgFotoCliente = vista.findViewById(R.id.imgFotoCliente);
        btnSeleccionarFotoCliente = vista.findViewById(R.id.btnSeleccionarFotoCliente);
        btnCrearCliente = vista.findViewById(R.id.btnCrearCliente);

        etNombreCliente = vista.findViewById(R.id.etNombreCliente);
        etContrasenaCliente = vista.findViewById(R.id.etContrasenaCliente);
        etNumMascotas = vista.findViewById(R.id.etNumMascotas);

        imagenBase64 = "";

        idVeterinario = requireActivity()
                .getIntent()
                .getIntExtra("id_veterinario", -1);

        if (idVeterinario == -1) {
            idVeterinario = requireActivity()
                    .getIntent()
                    .getIntExtra("id_usuario", -1);
        }

        imgFotoCliente.setImageResource(R.drawable.ic_paw);

        btnCerrarNuevoCliente.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Navigation.findNavController(vista)
                        .popBackStack();
            }
        });

        btnSeleccionarFotoCliente.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                abrirGaleria();
            }
        });

        btnCrearCliente.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                crearCliente(vista);
            }
        });

        /*
            Botón atrás del móvil.
            En Nuevo Cliente solo vuelve atrás porque todavía no se ha creado nada.
        */
        requireActivity().getOnBackPressedDispatcher().addCallback(
                getViewLifecycleOwner(),
                new OnBackPressedCallback(true) {
                    @Override
                    public void handleOnBackPressed() {

                        Navigation.findNavController(vista)
                                .popBackStack();
                    }
                }
        );

        return vista;
    }

    private void abrirGaleria() {

        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        intent.setType("image/*");

        startActivityForResult(intent, CODIGO_SELECCIONAR_IMAGEN);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {

        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == CODIGO_SELECCIONAR_IMAGEN && data != null && data.getData() != null) {

            Uri uriImagen = data.getData();

            try {

                Bitmap bitmap = MediaStore.Images.Media.getBitmap(
                        requireActivity().getContentResolver(),
                        uriImagen
                );

                Bitmap bitmapReducido = reducirBitmap(bitmap, 800);

                imgFotoCliente.setImageBitmap(bitmapReducido);

                imagenBase64 = convertirBitmapABase64(bitmapReducido);

                Toast.makeText(getContext(), "Foto seleccionada", Toast.LENGTH_SHORT).show();

            } catch (Exception e) {

                Log.e("NUEVO_CLIENTE_IMG", "Error: " + e.getMessage());

                Toast.makeText(
                        getContext(),
                        "No se pudo cargar la imagen",
                        Toast.LENGTH_SHORT
                ).show();
            }
        }
    }

    private Bitmap reducirBitmap(Bitmap bitmapOriginal, int maximo) {

        int ancho = bitmapOriginal.getWidth();
        int alto = bitmapOriginal.getHeight();

        if (ancho <= maximo && alto <= maximo) {
            return bitmapOriginal;
        }

        float escala;

        if (ancho > alto) {
            escala = (float) maximo / ancho;
        } else {
            escala = (float) maximo / alto;
        }

        int nuevoAncho = Math.round(ancho * escala);
        int nuevoAlto = Math.round(alto * escala);

        return Bitmap.createScaledBitmap(bitmapOriginal, nuevoAncho, nuevoAlto, true);
    }

    private String convertirBitmapABase64(Bitmap bitmap) {

        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        bitmap.compress(Bitmap.CompressFormat.JPEG, 75, baos);

        byte[] imagenBytes = baos.toByteArray();

        return Base64.encodeToString(imagenBytes, Base64.DEFAULT);
    }

    private void crearCliente(final View vista) {

        String nombre = etNombreCliente.getText().toString().trim();
        String contrasena = etContrasenaCliente.getText().toString().trim();
        String numMascotasTexto = etNumMascotas.getText().toString().trim();

        if (idVeterinario == -1) {
            Toast.makeText(getContext(), "No se recibió el veterinario", Toast.LENGTH_SHORT).show();
            return;
        }

        if (nombre.isEmpty()) {
            Toast.makeText(getContext(), "Introduce el nombre del cliente", Toast.LENGTH_SHORT).show();
            return;
        }

        if (contrasena.isEmpty()) {
            Toast.makeText(getContext(), "Introduce la contraseña", Toast.LENGTH_SHORT).show();
            return;
        }

        if (numMascotasTexto.isEmpty()) {
            Toast.makeText(getContext(), "Introduce el número de mascotas", Toast.LENGTH_SHORT).show();
            return;
        }

        int numMascotas;

        try {
            numMascotas = Integer.parseInt(numMascotasTexto);
        } catch (Exception e) {
            Toast.makeText(getContext(), "Número de mascotas no válido", Toast.LENGTH_SHORT).show();
            return;
        }

        if (numMascotas <= 0) {
            Toast.makeText(getContext(), "El cliente debe tener al menos una mascota", Toast.LENGTH_SHORT).show();
            return;
        }

        crearClienteEnServidor(nombre, contrasena, numMascotas, vista);
    }

    private void crearClienteEnServidor(final String nombre,
                                        final String contrasena,
                                        final int numMascotas,
                                        final View vista) {

        StringRequest request = new StringRequest(
                Request.Method.POST,
                URL_CLIENTES,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {

                        Log.d("CREAR_CLIENTE_RES", response);

                        try {

                            JSONObject json = new JSONObject(response);

                            boolean success = json.optBoolean("success", false);

                            if (success) {

                                int idClienteCreado = json.optInt("id_cliente", -1);

                                if (idClienteCreado == -1) {
                                    Toast.makeText(
                                            getContext(),
                                            "Cliente creado, pero no se recibió su ID",
                                            Toast.LENGTH_LONG
                                    ).show();
                                    return;
                                }

                                if (imagenBase64 != null && !imagenBase64.trim().isEmpty()) {

                                    subirFotoCliente(idClienteCreado, nombre, numMascotas, vista);

                                } else {

                                    irANuevoAnimal(idClienteCreado, nombre, numMascotas, vista);
                                }

                            } else {

                                String error = json.optString("error", "No se pudo crear el cliente");

                                Toast.makeText(
                                        getContext(),
                                        error,
                                        Toast.LENGTH_LONG
                                ).show();
                            }

                        } catch (Exception e) {

                            Log.e("CREAR_CLIENTE_JSON", "Error: " + e.getMessage());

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

                            Log.e("CREAR_CLIENTE_ERR", body);

                            Toast.makeText(
                                    getContext(),
                                    body,
                                    Toast.LENGTH_LONG
                            ).show();

                        } else {

                            Log.e("CREAR_CLIENTE_ERR", error.toString());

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

                params.put("nombre", nombre);
                params.put("contrasena", contrasena);
                params.put("id_veterinario", String.valueOf(idVeterinario));

                return params;
            }
        };

        RequestQueue queue = Volley.newRequestQueue(requireContext());
        queue.add(request);
    }

    private void subirFotoCliente(final int idClienteCreado,
                                  final String nombreCliente,
                                  final int numMascotas,
                                  final View vista) {

        StringRequest request = new StringRequest(
                Request.Method.POST,
                URL_SUBIR_FOTO_CLIENTE,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {

                        Log.d("SUBIR_FOTO_CLIENTE", response);

                        irANuevoAnimal(idClienteCreado, nombreCliente, numMascotas, vista);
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

                            Log.e("SUBIR_FOTO_CLIENTE_ERR", body);

                        } else {

                            Log.e("SUBIR_FOTO_CLIENTE_ERR", error.toString());
                        }

                        Toast.makeText(
                                getContext(),
                                "Cliente creado, pero no se pudo subir la foto",
                                Toast.LENGTH_LONG
                        ).show();

                        irANuevoAnimal(idClienteCreado, nombreCliente, numMascotas, vista);
                    }
                }
        ) {
            @Override
            protected Map<String, String> getParams() {

                Map<String, String> params = new HashMap<String, String>();

                params.put("id_cliente", String.valueOf(idClienteCreado));
                params.put("imagen_base64", imagenBase64);

                return params;
            }
        };

        RequestQueue queue = Volley.newRequestQueue(requireContext());
        queue.add(request);
    }

    private void irANuevoAnimal(int idClienteCreado,
                                String nombreCliente,
                                int numMascotas,
                                View vista) {

        Toast.makeText(getContext(), "Cliente creado", Toast.LENGTH_SHORT).show();

        Bundle bundle = new Bundle();

        bundle.putInt("id_cliente", idClienteCreado);
        bundle.putString("nombre_cliente", nombreCliente);
        bundle.putInt("num_mascotas_total", numMascotas);
        bundle.putInt("mascota_actual", 1);
        bundle.putBoolean("volver_detalle_cliente", false);

        Navigation.findNavController(vista)
                .navigate(R.id.nav_nuevo_animal, bundle);
    }
}