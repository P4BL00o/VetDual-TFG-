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

public class EditarAnimalFragment extends Fragment {

    private ImageView imgEditarAnimal;
    private EditText etEditarNombreAnimal;
    private EditText etEditarRazaAnimal;
    private EditText etEditarEdadAnimal;
    private Button btnCambiarFotoAnimal;
    private Button btnGuardarEditarAnimal;
    private Button btnCancelarEditarAnimal;

    private int idAnimal;
    private int idCliente;
    private String nombreCliente;

    private String nombreAnimal;
    private String razaAnimal;
    private int edadAnimal;
    private String fotoAnimal;

    private String imagenBase64;

    private static final int CODIGO_SELECCIONAR_IMAGEN = 400;

    private static final String URL_BASE = "http://10.0.2.2/TFG2/";
    private static final String URL_ACTUALIZAR_ANIMAL = "http://10.0.2.2/TFG2/actualizar_animal.php";
    private static final String URL_SUBIR_FOTO_ANIMAL = "http://10.0.2.2/TFG2/subir_foto_animal.php";

    public EditarAnimalFragment() {

    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        final View vista = inflater.inflate(R.layout.fragment_editar_animal, container, false);

        imgEditarAnimal = vista.findViewById(R.id.imgEditarAnimal);
        etEditarNombreAnimal = vista.findViewById(R.id.etEditarNombreAnimal);
        etEditarRazaAnimal = vista.findViewById(R.id.etEditarRazaAnimal);
        etEditarEdadAnimal = vista.findViewById(R.id.etEditarEdadAnimal);
        btnCambiarFotoAnimal = vista.findViewById(R.id.btnCambiarFotoAnimal);
        btnGuardarEditarAnimal = vista.findViewById(R.id.btnGuardarEditarAnimal);
        btnCancelarEditarAnimal = vista.findViewById(R.id.btnCancelarEditarAnimal);

        imagenBase64 = "";

        Bundle datos = getArguments();

        if (datos != null) {
            idAnimal = datos.getInt("id_animal", -1);
            idCliente = datos.getInt("id_cliente", -1);
            nombreCliente = datos.getString("nombre_cliente", "");

            nombreAnimal = datos.getString("nombre_animal", "");
            razaAnimal = datos.getString("raza", "");
            edadAnimal = datos.getInt("edad", 0);
            fotoAnimal = datos.getString("foto", "");
        } else {
            idAnimal = -1;
            idCliente = -1;
            nombreCliente = "";

            nombreAnimal = "";
            razaAnimal = "";
            edadAnimal = 0;
            fotoAnimal = "";
        }

        etEditarNombreAnimal.setText(nombreAnimal);
        etEditarRazaAnimal.setText(razaAnimal);
        etEditarEdadAnimal.setText(String.valueOf(edadAnimal));

        if (fotoAnimal != null && !fotoAnimal.trim().isEmpty() && !fotoAnimal.equals("null")) {

            Glide.with(requireContext())
                    .load(URL_BASE + fotoAnimal)
                    .placeholder(R.drawable.ic_paw)
                    .error(R.drawable.ic_paw)
                    .centerCrop()
                    .into(imgEditarAnimal);

        } else {

            imgEditarAnimal.setImageResource(R.drawable.ic_paw);
        }

        btnCambiarFotoAnimal.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                abrirGaleria();
            }
        });

        btnGuardarEditarAnimal.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                guardarCambios(vista);
            }
        });

        btnCancelarEditarAnimal.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                volverDetalleCliente(vista);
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

                imgEditarAnimal.setImageBitmap(bitmapReducido);

                imagenBase64 = convertirBitmapABase64(bitmapReducido);

                Toast.makeText(getContext(), "Foto seleccionada", Toast.LENGTH_SHORT).show();

            } catch (Exception e) {

                Log.e("EDITAR_ANIMAL_IMG", "Error: " + e.getMessage());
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

        String nombre = etEditarNombreAnimal.getText().toString().trim();
        String raza = etEditarRazaAnimal.getText().toString().trim();
        String edadTexto = etEditarEdadAnimal.getText().toString().trim();

        if (idAnimal == -1) {
            Toast.makeText(getContext(), "No se recibió la mascota", Toast.LENGTH_SHORT).show();
            return;
        }

        if (nombre.isEmpty()) {
            Toast.makeText(getContext(), "Introduce el nombre de la mascota", Toast.LENGTH_SHORT).show();
            return;
        }

        if (raza.isEmpty()) {
            Toast.makeText(getContext(), "Introduce la raza", Toast.LENGTH_SHORT).show();
            return;
        }

        if (edadTexto.isEmpty()) {
            Toast.makeText(getContext(), "Introduce la edad", Toast.LENGTH_SHORT).show();
            return;
        }

        int edad;

        try {
            edad = Integer.parseInt(edadTexto);
        } catch (Exception e) {
            Toast.makeText(getContext(), "Edad no válida", Toast.LENGTH_SHORT).show();
            return;
        }

        actualizarAnimal(idAnimal, nombre, raza, edad, vista);
    }

    private void actualizarAnimal(final int idAnimal,
                                  final String nombre,
                                  final String raza,
                                  final int edad,
                                  final View vista) {

        StringRequest request = new StringRequest(
                Request.Method.POST,
                URL_ACTUALIZAR_ANIMAL,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {

                        Log.d("EDITAR_ANIMAL_RES", response);

                        try {

                            JSONObject json = new JSONObject(response);

                            boolean success = json.optBoolean("success", false);

                            if (success) {

                                if (imagenBase64 != null && !imagenBase64.trim().isEmpty()) {

                                    subirFotoAnimal(idAnimal, vista);

                                } else {

                                    Toast.makeText(getContext(), "Mascota actualizada", Toast.LENGTH_SHORT).show();

                                    volverDetalleCliente(vista);
                                }

                            } else {

                                String error = json.optString("error", "No se pudo actualizar la mascota");
                                Toast.makeText(getContext(), error, Toast.LENGTH_LONG).show();
                            }

                        } catch (Exception e) {

                            Log.e("EDITAR_ANIMAL_JSON", "Error: " + e.getMessage());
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

                            Log.e("EDITAR_ANIMAL_ERR", body);
                            Toast.makeText(getContext(), body, Toast.LENGTH_LONG).show();

                        } else {

                            Log.e("EDITAR_ANIMAL_ERR", error.toString());
                            Toast.makeText(getContext(), "Error de conexión", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
        ) {
            @Override
            protected Map<String, String> getParams() {

                Map<String, String> params = new HashMap<String, String>();

                params.put("id_animal", String.valueOf(idAnimal));
                params.put("nombre", nombre);
                params.put("raza", raza);
                params.put("edad", String.valueOf(edad));

                return params;
            }
        };

        RequestQueue queue = Volley.newRequestQueue(requireContext());
        queue.add(request);
    }

    private void subirFotoAnimal(final int idAnimal, final View vista) {

        StringRequest request = new StringRequest(
                Request.Method.POST,
                URL_SUBIR_FOTO_ANIMAL,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {

                        Log.d("EDITAR_FOTO_ANIMAL", response);

                        try {

                            JSONObject json = new JSONObject(response);

                            boolean success = json.optBoolean("success", false);

                            if (success) {

                                Toast.makeText(getContext(), "Mascota actualizada", Toast.LENGTH_SHORT).show();

                            } else {

                                String error = json.optString("error", "Mascota actualizada, pero no se pudo cambiar la foto");
                                Toast.makeText(getContext(), error, Toast.LENGTH_LONG).show();
                            }

                            volverDetalleCliente(vista);

                        } catch (Exception e) {

                            Log.e("EDITAR_FOTO_ANIMAL_JSON", "Error: " + e.getMessage());

                            Toast.makeText(getContext(), "Mascota actualizada, pero error con la foto", Toast.LENGTH_SHORT).show();

                            volverDetalleCliente(vista);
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

                            Log.e("EDITAR_FOTO_ANIMAL_ERR", body);

                        } else {

                            Log.e("EDITAR_FOTO_ANIMAL_ERR", error.toString());
                        }

                        Toast.makeText(getContext(), "Mascota actualizada, pero no se pudo cambiar la foto", Toast.LENGTH_LONG).show();

                        volverDetalleCliente(vista);
                    }
                }
        ) {
            @Override
            protected Map<String, String> getParams() {

                Map<String, String> params = new HashMap<String, String>();

                params.put("id_animal", String.valueOf(idAnimal));
                params.put("imagen_base64", imagenBase64);

                return params;
            }
        };

        RequestQueue queue = Volley.newRequestQueue(requireContext());
        queue.add(request);
    }

    private void volverDetalleCliente(View vista) {

        Navigation.findNavController(vista)
                .popBackStack();
    }
}