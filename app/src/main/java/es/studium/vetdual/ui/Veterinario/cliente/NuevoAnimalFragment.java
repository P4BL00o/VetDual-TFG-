package es.studium.vetdual.ui.Veterinario.cliente;

import android.app.AlertDialog;
import android.content.DialogInterface;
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

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import es.studium.vetdual.R;

public class NuevoAnimalFragment extends Fragment {

    private TextView tvTituloNuevoAnimal;
    private TextView btnCerrarAltaAnimal;

    private EditText etNombreAnimal;
    private EditText etRazaAnimal;
    private EditText etEdadAnimal;

    private Button btnCrearAnimal;
    private Button btnCancelarNuevoAnimal;
    private Button btnSeleccionarFotoAnimal;

    private ImageView imgFotoNuevoAnimal;

    private int idCliente;
    private String nombreCliente;
    private int numMascotasTotal;
    private int mascotaActual;

    private boolean volverDetalleCliente;

    private String imagenBase64;

    private static final int CODIGO_SELECCIONAR_IMAGEN = 100;

    private static final String URL_CREAR_ANIMAL = "http://10.0.2.2/TFG2/animales.php";
    private static final String URL_SUBIR_FOTO_ANIMAL = "http://10.0.2.2/TFG2/subir_foto_animal.php";
    private static final String URL_CANCELAR_ALTA = "http://10.0.2.2/TFG2/cancelar_alta_cliente.php";

    public NuevoAnimalFragment() {

    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        final View vista = inflater.inflate(R.layout.fragment_nuevo_animal, container, false);

        tvTituloNuevoAnimal = vista.findViewById(R.id.tvTituloNuevoAnimal);
        btnCerrarAltaAnimal = vista.findViewById(R.id.btnCerrarAltaAnimal);

        etNombreAnimal = vista.findViewById(R.id.etNombreAnimal);
        etRazaAnimal = vista.findViewById(R.id.etRazaAnimal);
        etEdadAnimal = vista.findViewById(R.id.etEdadAnimal);

        btnCrearAnimal = vista.findViewById(R.id.btnCrearAnimal);
        btnCancelarNuevoAnimal = vista.findViewById(R.id.btnCancelarNuevoAnimal);
        btnSeleccionarFotoAnimal = vista.findViewById(R.id.btnSeleccionarFotoAnimal);

        imgFotoNuevoAnimal = vista.findViewById(R.id.imgFotoNuevoAnimal);

        imagenBase64 = "";

        Bundle datos = getArguments();

        if (datos != null) {
            idCliente = datos.getInt("id_cliente", -1);
            nombreCliente = datos.getString("nombre_cliente", "");
            numMascotasTotal = datos.getInt("num_mascotas_total", 1);
            mascotaActual = datos.getInt("mascota_actual", 1);
            volverDetalleCliente = datos.getBoolean("volver_detalle_cliente", false);
        } else {
            idCliente = -1;
            nombreCliente = "";
            numMascotasTotal = 1;
            mascotaActual = 1;
            volverDetalleCliente = false;
        }

        tvTituloNuevoAnimal.setText("Mascota Nº " + mascotaActual);

        btnSeleccionarFotoAnimal.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                abrirGaleria();
            }
        });

        btnCrearAnimal.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                crearAnimal(vista);
            }
        });

        btnCerrarAltaAnimal.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                gestionarSalida(vista);
            }
        });

        btnCancelarNuevoAnimal.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                gestionarSalida(vista);
            }
        });

        /*
            También controlamos el botón atrás del móvil.
            Si está en alta de cliente, pregunta antes de cancelar.
        */
        requireActivity().getOnBackPressedDispatcher().addCallback(
                getViewLifecycleOwner(),
                new OnBackPressedCallback(true) {
                    @Override
                    public void handleOnBackPressed() {

                        gestionarSalida(vista);
                    }
                }
        );

        return vista;
    }

    private void gestionarSalida(final View vista) {

        if (volverDetalleCliente) {

            Navigation.findNavController(vista)
                    .popBackStack();

        } else {

            confirmarCancelarAlta(vista);
        }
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

                imgFotoNuevoAnimal.setImageBitmap(bitmapReducido);

                imagenBase64 = convertirBitmapABase64(bitmapReducido);

                Toast.makeText(getContext(), "Foto seleccionada", Toast.LENGTH_SHORT).show();

            } catch (Exception e) {

                Log.e("IMAGEN_ANIMAL_ERROR", "Error: " + e.getMessage());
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

    private void crearAnimal(final View vista) {

        String nombre = etNombreAnimal.getText().toString().trim();
        String raza = etRazaAnimal.getText().toString().trim();
        String edadTexto = etEdadAnimal.getText().toString().trim();

        if (idCliente == -1) {
            Toast.makeText(getContext(), "No se encontró el cliente", Toast.LENGTH_SHORT).show();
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

        final String nombreFinal = nombre;
        final String razaFinal = raza;
        final int edadFinal = edad;

        StringRequest request = new StringRequest(
                Request.Method.POST,
                URL_CREAR_ANIMAL,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {

                        Log.d("CREAR_ANIMAL_RESPONSE", response);

                        try {

                            JSONObject json = new JSONObject(response);

                            boolean success = json.optBoolean("success", false);

                            if (success) {

                                int idAnimalCreado = json.optInt("id_animal", -1);

                                if (idAnimalCreado != -1 && imagenBase64 != null && !imagenBase64.trim().isEmpty()) {

                                    subirFotoAnimal(idAnimalCreado, vista);

                                } else {

                                    finalizarCreacionAnimal(vista);
                                }

                            } else {

                                String error = json.optString("error", "No se pudo crear la mascota");
                                Toast.makeText(getContext(), error, Toast.LENGTH_LONG).show();
                            }

                        } catch (Exception e) {

                            Log.e("CREAR_ANIMAL_JSON", "Error: " + e.getMessage());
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

                            Log.e("CREAR_ANIMAL_ERROR", body);
                            Toast.makeText(getContext(), body, Toast.LENGTH_LONG).show();

                        } else {

                            Log.e("CREAR_ANIMAL_ERROR", error.toString());
                            Toast.makeText(getContext(), "Error de conexión", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
        ) {
            @Override
            protected Map<String, String> getParams() {

                Map<String, String> params = new HashMap<String, String>();

                params.put("nombre", nombreFinal);
                params.put("edad", String.valueOf(edadFinal));
                params.put("raza", razaFinal);
                params.put("id_cliente", String.valueOf(idCliente));

                return params;
            }
        };

        RequestQueue queue = Volley.newRequestQueue(requireContext());
        queue.add(request);
    }

    private void subirFotoAnimal(final int idAnimalCreado, final View vista) {

        StringRequest request = new StringRequest(
                Request.Method.POST,
                URL_SUBIR_FOTO_ANIMAL,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {

                        Log.d("SUBIR_FOTO_ANIMAL_RES", response);

                        finalizarCreacionAnimal(vista);
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {

                        Toast.makeText(
                                getContext(),
                                "Mascota creada, pero no se pudo subir la foto",
                                Toast.LENGTH_LONG
                        ).show();

                        finalizarCreacionAnimal(vista);
                    }
                }
        ) {
            @Override
            protected Map<String, String> getParams() {

                Map<String, String> params = new HashMap<String, String>();

                params.put("id_animal", String.valueOf(idAnimalCreado));
                params.put("imagen_base64", imagenBase64);

                return params;
            }
        };

        RequestQueue queue = Volley.newRequestQueue(requireContext());
        queue.add(request);
    }

    private void finalizarCreacionAnimal(View vista) {

        if (mascotaActual < numMascotasTotal) {

            Toast.makeText(getContext(), "Mascota creada", Toast.LENGTH_SHORT).show();

            Bundle bundle = new Bundle();
            bundle.putInt("id_cliente", idCliente);
            bundle.putString("nombre_cliente", nombreCliente);
            bundle.putInt("num_mascotas_total", numMascotasTotal);
            bundle.putInt("mascota_actual", mascotaActual + 1);
            bundle.putBoolean("volver_detalle_cliente", false);

            Navigation.findNavController(vista)
                    .navigate(R.id.nav_nuevo_animal, bundle);

        } else {

            if (volverDetalleCliente) {

                Toast.makeText(getContext(), "Mascota añadida", Toast.LENGTH_SHORT).show();

                Navigation.findNavController(vista)
                        .popBackStack();

            } else {

                Toast.makeText(getContext(), "Cliente y mascotas creados", Toast.LENGTH_SHORT).show();

                Navigation.findNavController(vista)
                        .navigate(R.id.nav_clientes);
            }
        }
    }

    private void confirmarCancelarAlta(final View vista) {

        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());

        builder.setTitle("Cancelar alta");
        builder.setMessage("¿Seguro que quieres cancelar el alta? Se eliminará el cliente que acabas de crear y sus mascotas.");

        builder.setPositiveButton("Sí, cancelar", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {

                cancelarAlta(vista);
            }
        });

        builder.setNegativeButton("No", null);

        builder.show();
    }

    private void cancelarAlta(final View vista) {

        if (idCliente == -1) {

            Navigation.findNavController(vista)
                    .navigate(R.id.nav_clientes);

            return;
        }

        StringRequest request = new StringRequest(
                Request.Method.POST,
                URL_CANCELAR_ALTA,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {

                        Log.d("CANCELAR_ALTA_RES", response);

                        try {

                            JSONObject json = new JSONObject(response);

                            boolean success = json.optBoolean("success", false);

                            if (success) {

                                Toast.makeText(
                                        getContext(),
                                        "Alta cancelada correctamente",
                                        Toast.LENGTH_SHORT
                                ).show();

                            } else {

                                String error = json.optString("error", "No se pudo cancelar el alta");

                                Toast.makeText(
                                        getContext(),
                                        error,
                                        Toast.LENGTH_LONG
                                ).show();
                            }

                        } catch (Exception e) {

                            Log.e("CANCELAR_ALTA_JSON", "Error: " + e.getMessage());

                            Toast.makeText(
                                    getContext(),
                                    "Alta cancelada",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }

                        Navigation.findNavController(vista)
                                .navigate(R.id.nav_clientes);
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

                            Log.e("CANCELAR_ALTA_ERR", body);

                            Toast.makeText(
                                    getContext(),
                                    body,
                                    Toast.LENGTH_LONG
                            ).show();

                        } else {

                            Log.e("CANCELAR_ALTA_ERR", error.toString());

                            Toast.makeText(
                                    getContext(),
                                    "Error al cancelar el alta",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }

                        Navigation.findNavController(vista)
                                .navigate(R.id.nav_clientes);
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
}