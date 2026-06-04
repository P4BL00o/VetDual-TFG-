package es.studium.vetdual;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;

import com.google.android.material.navigation.NavigationView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.navigation.NavController;
import androidx.navigation.NavDestination;
import androidx.navigation.Navigation;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;

import es.studium.vetdual.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {

    private AppBarConfiguration mAppBarConfiguration;
    private ActivityMainBinding binding;

    private String tipoUsuario;
    private int idUsuario;
    private int idVeterinario;
    private int idCliente;
    private String nombreUsuario;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.appBarMain.toolbar);

        final DrawerLayout drawer = binding.drawerLayout;
        final NavigationView navigationView = binding.navView;

        tipoUsuario = getIntent().getStringExtra("tipo");
        nombreUsuario = getIntent().getStringExtra("nombre");

        idUsuario = getIntent().getIntExtra("id_usuario", -1);
        idVeterinario = getIntent().getIntExtra("id_veterinario", -1);
        idCliente = getIntent().getIntExtra("id_cliente", -1);

        if (tipoUsuario == null || tipoUsuario.trim().isEmpty()) {
            tipoUsuario = "veterinario";
        }

        if (nombreUsuario == null) {
            nombreUsuario = "";
        }

        Menu menu = navigationView.getMenu();
        menu.clear();

        if (tipoUsuario.equals("cliente")) {

            navigationView.inflateMenu(R.menu.menu_cliente);

        } else {

            navigationView.inflateMenu(R.menu.menu_veterinario);

        }

        final NavController navController = Navigation.findNavController(
                this,
                R.id.nav_host_fragment_content_main
        );

        mAppBarConfiguration = new AppBarConfiguration.Builder(
                R.id.nav_principal,
                R.id.nav_clientes,
                R.id.nav_consultas,
                R.id.nav_vacunas,
                R.id.nav_inicio_cliente,
                R.id.nav_principal_cliente,
                R.id.nav_consultas_cliente
        )
                .setOpenableLayout(drawer)
                .build();

        NavigationUI.setupActionBarWithNavController(
                this,
                navController,
                mAppBarConfiguration
        );

        NavigationUI.setupWithNavController(
                navigationView,
                navController
        );

        navController.addOnDestinationChangedListener(
                new NavController.OnDestinationChangedListener() {
                    @Override
                    public void onDestinationChanged(@NonNull NavController controller,
                                                     @NonNull NavDestination destination,
                                                     @Nullable Bundle arguments) {

                        int destino = destination.getId();

                        /*
                            SOLO en Nueva Mascota quitamos la flecha superior.
                            En el resto de pantallas se mantiene normal.
                        */
                        if (destino == R.id.nav_nuevo_animal) {

                            drawer.setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED);

                            if (getSupportActionBar() != null) {
                                getSupportActionBar().setDisplayHomeAsUpEnabled(false);
                                getSupportActionBar().setHomeButtonEnabled(false);
                            }

                            binding.appBarMain.toolbar.setNavigationIcon(null);
                            binding.appBarMain.toolbar.setNavigationOnClickListener(null);

                            binding.appBarMain.toolbar.post(new Runnable() {
                                @Override
                                public void run() {

                                    if (getSupportActionBar() != null) {
                                        getSupportActionBar().setDisplayHomeAsUpEnabled(false);
                                        getSupportActionBar().setHomeButtonEnabled(false);
                                    }

                                    binding.appBarMain.toolbar.setNavigationIcon(null);
                                    binding.appBarMain.toolbar.setNavigationOnClickListener(null);
                                }
                            });

                        } else {

                            drawer.setDrawerLockMode(DrawerLayout.LOCK_MODE_UNLOCKED);

                            NavigationUI.setupActionBarWithNavController(
                                    MainActivity.this,
                                    navController,
                                    mAppBarConfiguration
                            );

                            binding.appBarMain.toolbar.setNavigationOnClickListener(
                                    new View.OnClickListener() {
                                        @Override
                                        public void onClick(View v) {

                                            onSupportNavigateUp();
                                        }
                                    }
                            );
                        }
                    }
                }
        );

        navigationView.setNavigationItemSelectedListener(
                new NavigationView.OnNavigationItemSelectedListener() {
                    @Override
                    public boolean onNavigationItemSelected(@NonNull MenuItem item) {

                        int id = item.getItemId();

                        if (id == R.id.nav_logout) {

                            cerrarSesion();
                            drawer.closeDrawers();
                            return true;

                        } else if (id == R.id.nav_inicio_cliente) {

                            navController.navigate(R.id.nav_inicio_cliente);
                            drawer.closeDrawers();
                            return true;

                        } else if (id == R.id.nav_principal_cliente) {

                            navController.navigate(R.id.nav_principal_cliente);
                            drawer.closeDrawers();
                            return true;

                        } else if (id == R.id.nav_consultas_cliente) {

                            navController.navigate(R.id.nav_consultas_cliente);
                            drawer.closeDrawers();
                            return true;

                        } else if (id == R.id.nav_principal) {

                            navController.navigate(R.id.nav_principal);
                            drawer.closeDrawers();
                            return true;

                        } else if (id == R.id.nav_clientes) {

                            navController.navigate(R.id.nav_clientes);
                            drawer.closeDrawers();
                            return true;

                        } else if (id == R.id.nav_consultas) {

                            navController.navigate(R.id.nav_consultas);
                            drawer.closeDrawers();
                            return true;

                        } else if (id == R.id.nav_vacunas) {

                            navController.navigate(R.id.nav_vacunas);
                            drawer.closeDrawers();
                            return true;

                        } else {

                            boolean handled = NavigationUI.onNavDestinationSelected(
                                    item,
                                    navController
                            );

                            if (handled) {
                                drawer.closeDrawers();
                            }

                            return handled;
                        }
                    }
                }
        );

        if (savedInstanceState == null) {

            if (tipoUsuario.equals("cliente")) {

                navigationView.setCheckedItem(R.id.nav_inicio_cliente);
                navController.navigate(R.id.nav_inicio_cliente);

            } else {

                navigationView.setCheckedItem(R.id.nav_principal);
                navController.navigate(R.id.nav_principal);
            }
        }
    }

    private void cerrarSesion() {

        Intent intent = new Intent(MainActivity.this, LoginActivity.class);

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
        finish();
    }

    @Override
    public boolean onSupportNavigateUp() {

        NavController navController = Navigation.findNavController(
                this,
                R.id.nav_host_fragment_content_main
        );

        NavDestination destinoActual = navController.getCurrentDestination();

        if (destinoActual != null) {

            int destino = destinoActual.getId();

            if (destino == R.id.nav_nuevo_animal) {
                return true;
            }
        }

        return NavigationUI.navigateUp(navController, mAppBarConfiguration)
                || super.onSupportNavigateUp();
    }
}