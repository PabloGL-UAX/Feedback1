package com.example.feedback1;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import android.view.Menu;
import android.view.MenuItem;


public class DetallesTareaActivity extends AppCompatActivity {

    private ImageView imageViewDetalle;
    private TextView textViewDetalleTitulo;
    private TextView textViewDetalleDescripcion;
    private TextView textViewDetalleCategoria;
    private TextView textViewDetalleEstado;

    private Button buttonModificar;
    private Button buttonEliminar;
    private Button buttonVolver;

    private BaseDatos databaseHelper;
    private ExecutorService executorService;


    private int tareaId;
    private Tarea tareaActual;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detalles_tarea);

        //Configurar el ActionBar
        if (getSupportActionBar() != null) {

            getSupportActionBar().setTitle("Detalles de la tarea");

            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        //Para evitar la superposición con las barras del sistema
        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {

                    Insets barras = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());

                    v.setPadding(
                            barras.left,
                            barras.top,
                            barras.right,
                            barras.bottom
                    );

                    return insets;
                });

        //Configuración XML
        imageViewDetalle = findViewById(R.id.imageViewDetalle);

        textViewDetalleTitulo =
                findViewById(R.id.textViewDetalleTitulo);

        textViewDetalleDescripcion =
                findViewById(R.id.textViewDetalleDescripcion);

        textViewDetalleCategoria =
                findViewById(R.id.textViewDetalleCategoria);

        textViewDetalleEstado =
                findViewById(R.id.textViewDetalleEstado);

        buttonModificar = findViewById(R.id.buttonModificar);
        buttonEliminar = findViewById(R.id.buttonEliminar);
        buttonVolver = findViewById(R.id.buttonVolver);



        databaseHelper = new BaseDatos(this);
        executorService = Executors.newSingleThreadExecutor();

        tareaId = getIntent().getIntExtra("tarea_id", -1);

        if (tareaId == -1) {

            Toast.makeText(
                    this,
                    "Identificador de tarea incorrecto",
                    Toast.LENGTH_SHORT
            ).show();

            finish();
            return;
        }

        buttonModificar.setOnClickListener(v -> modificarTarea());

        buttonEliminar.setOnClickListener(v -> confirmarEliminacion());

        buttonVolver.setOnClickListener(v -> finish());
    }

    //Actualizar los datos al regresar a esta Activity
    @Override
    protected void onResume() {

        super.onResume();

        if (tareaId != -1) {
            cargarTarea();
        }
    }

    //Obtener la tarea desde SQLite
    private void cargarTarea() {

        buttonModificar.setEnabled(false);
        buttonEliminar.setEnabled(false);

        executorService.execute(() -> {

            try {

                Tarea tarea = databaseHelper.obtenerTarea(tareaId);

                runOnUiThread(() -> {

                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    if (tarea != null) {

                        tareaActual = tarea;
                        mostrarTarea();

                        buttonModificar.setEnabled(true);
                        buttonEliminar.setEnabled(true);

                    } else {

                        Toast.makeText(
                                this,
                                "No se encontró la tarea",
                                Toast.LENGTH_SHORT
                        ).show();

                        finish();
                    }
                });

            } catch (Exception e) {

                mostrarError("Error al cargar la tarea", true);
            }
        });
    }

    private void mostrarTarea() {

        textViewDetalleTitulo.setText(
                tareaActual.getTitulo());

        String descripcion = tareaActual.getDescripcion();

        if (descripcion == null || descripcion.trim().isEmpty()) {

            textViewDetalleDescripcion.setText("Sin descripción");

        } else {

            textViewDetalleDescripcion.setText(descripcion);
        }

        textViewDetalleCategoria.setText(
                obtenerCategoria(tareaActual.getImagen()));

        imageViewDetalle.setImageResource(
                obtenerImagen(tareaActual.getImagen()));

        if (tareaActual.isCompletada()) {

            textViewDetalleEstado.setText("Completada");

        } else {

            textViewDetalleEstado.setText("Pendiente");
        }
    }

    private String obtenerCategoria(String categoria) {

        if ("estudio".equals(categoria)) {
            return "Estudio";

        } else if ("deporte".equals(categoria)) {
            return "Deporte";

        } else if ("trabajo".equals(categoria)) {
            return "Trabajo";

        } else {
            return "General";
        }
    }

    private int obtenerImagen(String categoria) {

        if ("estudio".equals(categoria)) {
            return android.R.drawable.ic_menu_edit;

        } else if ("deporte".equals(categoria)) {
            return android.R.drawable.ic_menu_compass;

        } else if ("trabajo".equals(categoria)) {
            return android.R.drawable.ic_menu_manage;

        } else {
            return android.R.drawable.ic_menu_agenda;
        }
    }

    private void modificarTarea() {

        Intent intent = new Intent(
                DetallesTareaActivity.this,
                EditarTareaActivity.class
        );

        intent.putExtra("tarea_id", tareaId);

        startActivity(intent);
    }

    private void confirmarEliminacion() {

        if (tareaActual == null) {
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Eliminar tarea")
                .setMessage(
                        "¿Estás seguro de que quieres eliminar "
                                + tareaActual.getTitulo() + "?"
                )
                .setPositiveButton("Eliminar", (dialog, which) -> {

                    eliminarTarea();

                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void eliminarTarea() {

        buttonModificar.setEnabled(false);
        buttonEliminar.setEnabled(false);
        buttonVolver.setEnabled(false);

        executorService.execute(() -> {

            try {

                int filas = databaseHelper.eliminarTarea(tareaId);

                runOnUiThread(() -> {

                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    if (filas > 0) {

                        Toast.makeText(
                                this,
                                "Tarea eliminada correctamente",
                                Toast.LENGTH_SHORT
                        ).show();

                        finish();

                    } else {

                        mostrarError(
                                "No se pudo eliminar la tarea",
                                false
                        );
                    }
                });

            } catch (Exception e) {

                mostrarError("Error al eliminar la tarea", false);
            }
        });
    }

    private void mostrarError(String mensaje, boolean cerrar) {

        runOnUiThread(() -> {

            if (isFinishing() || isDestroyed()) {
                return;
            }

            Toast.makeText(
                    this,
                    mensaje,
                    Toast.LENGTH_SHORT
            ).show();

            if (cerrar) {

                finish();

            } else {

                buttonModificar.setEnabled(true);
                buttonEliminar.setEnabled(true);
                buttonVolver.setEnabled(true);
            }
        });
    }

    //Crear el menú de detalles
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {

        getMenuInflater().inflate(R.menu.menu_detalles, menu);

        return true;
    }

    //Gestionar las opciones del menú
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {

        int id = item.getItemId();

        if (id == R.id.menuModificar) {

            if (buttonModificar.isEnabled()) {
                modificarTarea();
            }

            return true;

        } else if (id == R.id.menuEliminar) {

            if (buttonEliminar.isEnabled()) {
                confirmarEliminacion();
            }

            return true;

        } else if (id == R.id.menuVolver
                || id == android.R.id.home) {

            if (buttonVolver.isEnabled()) {
                finish();
            }

            return true;

        } else if (id == R.id.menuAcercaDe) {

            AcercaDe.mostrar(this);

            return true;
        }

        return super.onOptionsItemSelected(item);
    }


    //Liberar recursos
    @Override
    protected void onDestroy() {

        executorService.execute(() -> databaseHelper.close());
        executorService.shutdown();

        super.onDestroy();
    }
}