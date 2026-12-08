package com.example.feedback1;

import android.os.Bundle;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import android.content.Intent;

import android.view.Menu;
import android.view.MenuItem;


public class MainActivity extends AppCompatActivity {


    private ListView listViewTareas;
    private TextView textViewContador;
    private Button buttonNuevaTarea;


    private BaseDatos baseDatos;
    private AdaptarTarea taskAdapter;


    private ExecutorService executorService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        //Para evitar que los controles se superpongan con las barras del sistema
        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {

                    Insets barras = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());

                    int margen = (int) (16 *
                            getResources().getDisplayMetrics().density);

                    v.setPadding(
                            barras.left + margen,
                            barras.top + margen,
                            barras.right + margen,
                            barras.bottom + margen
                    );

                    return insets;
                });

        //Obtener los ajustes XML
        listViewTareas = findViewById(R.id.listViewTareas);
        textViewContador = findViewById(R.id.textViewContador);
        buttonNuevaTarea = findViewById(R.id.buttonNuevaTarea);


        baseDatos = new BaseDatos(this);

        executorService = Executors.newSingleThreadExecutor();

        taskAdapter = new AdaptarTarea(
                this,
                new ArrayList<>(),
                (tarea, completada) -> {

                    actualizarEstado(tarea, completada);

                });


        listViewTareas.setAdapter(taskAdapter);


        buttonNuevaTarea.setOnClickListener(v -> {

            Intent intent = new Intent(
                    MainActivity.this,
                    EditarTareaActivity.class
            );

            startActivity(intent);

        });

        listViewTareas.setOnItemClickListener(
                (parent, view, position, id) -> {

                    Tarea tarea = taskAdapter.getItem(position);

                    Intent intent = new Intent(
                            MainActivity.this,
                            DetallesTareaActivity.class
                    );

                    intent.putExtra("tarea_id", tarea.getId());

                    startActivity(intent);

                });
    }


    @Override
    protected void onResume() {

        super.onResume();
        cargarTareas();
    }

    private void cargarTareas() {

        executorService.execute(() -> {

            try {

                ArrayList<Tarea> tareas =
                        baseDatos.obtenerTareas();

                runOnUiThread(() -> {

                    if (!isFinishing() && !isDestroyed()) {

                        taskAdapter.actualizarLista(tareas);

                        textViewContador.setText(
                                tareas.size() + " tareas registradas");

                    }
                });

            } catch (Exception e) {

                mostrarError("Error al cargar las tareas");
            }
        });
    }


    private void actualizarEstado(Tarea tarea,
                                  boolean completada) {

        Tarea tareaActualizada = new Tarea(
                tarea.getId(),
                tarea.getTitulo(),
                tarea.getDescripcion(),
                completada,
                tarea.getImagen()
        );

        executorService.execute(() -> {

            try {

                int filas = baseDatos.actualizarTarea(
                        tareaActualizada);

                if (filas == 0) {
                    mostrarError("No se pudo actualizar la tarea");
                }

            } catch (Exception e) {

                mostrarError("Error al actualizar la tarea");
            }
        });

        cargarTareas();
    }


    private void mostrarError(String mensaje) {

        runOnUiThread(() -> {

            if (!isFinishing() && !isDestroyed()) {

                Toast.makeText(
                        this,
                        mensaje,
                        Toast.LENGTH_SHORT
                ).show();
            }
        });
    }


    // Crear el menú de opciones
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {

        getMenuInflater().inflate(R.menu.menu_main, menu);

        return true;
    }

    // Gestionar las pulsaciones del menú
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {

        int id = item.getItemId();

        if (id == R.id.menuNuevaTarea) {

            Intent intent = new Intent(
                    MainActivity.this,
                    EditarTareaActivity.class
            );

            startActivity(intent);

            return true;

        } else if (id == R.id.menuActualizar) {

            cargarTareas();

            return true;

        } else if (id == R.id.menuAcercaDe) {

            AcercaDe.mostrar(this);

            return true;
        }

        return super.onOptionsItemSelected(item);
    }


    //Para liberar los recursos
    @Override
    protected void onDestroy() {

        executorService.execute(() -> baseDatos.close());
        executorService.shutdown();

        super.onDestroy();
    }
}