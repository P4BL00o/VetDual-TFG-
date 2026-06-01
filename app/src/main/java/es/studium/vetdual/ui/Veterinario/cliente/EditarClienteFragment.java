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
import com.bumptech.glide.Glide;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import es.studium.vetdual.R;

public class EditarClienteFragment extends Fragment {

    private ImageView imgEditarCliente;
    private EditText etEditarNombreCliente;
    private EditText etEditarContrasenaCliente;
    private Button btnCambiarFotoCliente;
    private Button btnGuardarEditarCliente;
    private Button btnCancelarEditarCliente;

    private int idCliente;
    private String nombreCliente;
    private String fotoCliente;
    private String imagenBase64;

    private static final int CODIGO_SELECCIONAR_IMAGEN = 300;

    private static final String URL_BASE = "http://10.0.2.2/TFG2/";
    private static final String URL_ACTUALIZAR_CLIENTE = "http://10.0.2.2/TFG2/actualizar_cliente.php";
    private static final String URL_SUBIR_FOTO_CLIENTE = "http://10.0.2.2/TFG2/subir_foto_cliente.php";

    public EditarClienteFragment() {

    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        final View vista = inflater.inflate(R.layout.fragment_editar_cliente, container, false);

        imgEditarCliente = vista.findViewById(R.id.imgEditarCliente);
        etEditarNombreCliente = vista.findViewById(R.id.etEditarNombreCliente);
        etEditarContrasenaCliente = vista.findViewById(R.id.etEditarContrasenaCliente);
        btnCambiarFotoCliente = vista.findViewById(R.id.btnCambiarFotoCliente);
        btnGuardarEditarCliente = vista.findViewById(R.id.btnGuardarEditarCliente);
        btnCancelarEditarCliente = vista.findViewById(R.id.btnCancelarEditarCliente);

        imagenBase64 = "";

        Bundle datos = getArguments();

        if (datos != null) {
            idCliente = datos.getInt("id_cliente", -1);
            nombreCliente = datos.getString("nombre_cliente", "");
            fotoCliente = datos.getString("foto_cliente", "");
        } else {
            idCliente = -1;
            nombreCliente = "";
            fotoCliente = "";
        }

        etEditarNombreCliente.setText(nombreCliente);

        if (fotoCliente != null && !fotoCliente.trim().isEmpty() && !fotoCliente.equals("null")) {

            Glide.with(requireContext())
                    .load(URL_BASE + fotoCliente)
                    .placeholder(R.drawable.ic_paw)
                    .error(R.drawable.ic_paw)
                    .centerCrop()
                    .into(imgEditarCliente);

        } else {

            imgEditarCliente.setImageResource(R.drawable.ic_paw);
        }

        btnCambiarFotoCliente.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                abrirGaleria();
            }
        });

        btnGuardarEditarCliente.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                guardarCambios(vista);
            }
        });

        btnCancelarEditarCliente.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Navigation.findNavController(vista)
                        .popBackStack();
            }
        });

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

                imgEditarCliente.setImageBitmap(bitmapReducido);

                imagenBase64 = convertirBitmapABase64(bitmapReducido);

                Toast.makeText(getContext(), "Foto seleccionada", Toast.LENGTH_SHORT).show();

            } catch (Exception e) {

                Log.e("EDITAR_CLIENTE_IMG", "Error: " + e.getMessage());
                Toast.makeText(getContext(), "No se pudo cargar la imagen", Toast.LENGTH_SHORT).show();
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

    private void guardarCambios(final View vista) {

        String nombre = etEditarNombreCliente.getText().toString().trim();
        String contrasena = etEditarContrasenaCliente.getText().toString().trim();

        if (idCliente == -1) {
            Toast.makeText(getContext(), "No se recibió el cliente", Toast.LENGTH_SHORT).show();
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

        actualizarCliente(idCliente, nombre, contrasena, vista);
    }

    private void actualizarCliente(final int idCliente,
                                   final String nombre,
                                   final String contrasena,
                                   final View vista) {

        StringRequest request = new StringRequest(
                Request.Method.POST,
                URL_ACTUALIZAR_CLIENTE,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {

                        Log.d("EDITAR_CLIENTE_RES", response);

                        try {

                            JSONObject json = new JSONObject(response);

                            boolean success = json.optBoolean("success", false);

                            if (success) {

                                if (imagenBase64 != null && !imagenBase64.trim().isEmpty()) {

                                    subirFotoCliente(idCliente, vista);

                                } else {

                                    Toast.makeText(getContext(), "Cliente actualizado", Toast.LENGTH_SHORT).show();

                                    Navigation.findNavController(vista)
                                            .popBackStack();
                                }

                            } else {

                                String error = json.optString("error", "No se pudo actualizar el cliente");
                                Toast.makeText(getContext(), error, Toast.LENGTH_LONG).show();
                            }

                        } catch (Exception e) {

                            Log.e("EDITAR_CLIENTE_JSON", "Error: " + e.getMessage());
                            Toast.makeText(getContext(), "Error leyendo respuesta", Toast.LENGTH_SHORT).show();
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

                            Log.e("EDITAR_CLIENTE_ERR", body);
                            Toast.makeText(getContext(), body, Toast.LENGTH_LONG).show();

                        } else {

                            Log.e("EDITAR_CLIENTE_ERR", error.toString());
                            Toast.makeText(getContext(), "Error de conexión", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
        ) {
            @Override
            protected Map<String, String> getParams() {

                Map<String, String> params = new HashMap<String, String>();

                params.put("id_cliente", String.valueOf(idCliente));
                params.put("nombre", nombre);
                params.put("contrasena", contrasena);

                return params;
            }
        };

        RequestQueue queue = Volley.newRequestQueue(requireContext());
        queue.add(request);
    }

    private void subirFotoCliente(final int idCliente, final View vista) {

        StringRequest request = new StringRequest(
                Request.Method.POST,
                URL_SUBIR_FOTO_CLIENTE,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {

                        Log.d("EDITAR_FOTO_CLIENTE", response);

                        try {

                            JSONObject json = new JSONObject(response);

                            boolean success = json.optBoolean("success", false);

                            if (success) {

                                Toast.makeText(getContext(), "Cliente actualizado", Toast.LENGTH_SHORT).show();

                            } else {

                                String error = json.optString("error", "Cliente actualizado, pero no se pudo cambiar la foto");
                                Toast.makeText(getContext(), error, Toast.LENGTH_LONG).show();
                            }

                            Navigation.findNavController(vista)
                                    .popBackStack();

                        } catch (Exception e) {

                            Log.e("EDITAR_FOTO_JSON", "Error: " + e.getMessage());

                            Toast.makeText(getContext(), "Cliente actualizado, pero error con la foto", Toast.LENGTH_SHORT).show();

                            Navigation.findNavController(vista)
                                    .popBackStack();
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

                            Log.e("EDITAR_FOTO_ERR", body);

                        } else {

                            Log.e("EDITAR_FOTO_ERR", error.toString());
                        }

                        Toast.makeText(getContext(), "Cliente actualizado, pero no se pudo cambiar la foto", Toast.LENGTH_LONG).show();

                        Navigation.findNavController(vista)
                                .popBackStack();
                    }
                }
        ) {
            @Override
            protected Map<String, String> getParams() {

                Map<String, String> params = new HashMap<String, String>();

                params.put("id_cliente", String.valueOf(idCliente));
                params.put("imagen_base64", imagenBase64);

                return params;
            }
        };

        RequestQueue queue = Volley.newRequestQueue(requireContext());
        queue.add(request);
    }
}