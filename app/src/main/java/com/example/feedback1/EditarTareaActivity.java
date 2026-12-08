package com.example.feedback1;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import android.view.Menu;
import android.view.MenuItem;


public class EditarTareaActivity extends AppCompatActivity {

    private TextView textViewTituloPantalla;
    private EditText editTextTitulo;
    private EditText editTextDescripcion;
    private Spinner spinnerCategoria;
    private CheckBox checkBoxEstado;
    private Button buttonGuardar;
    private Button buttonCancelar;

    private BaseDatos databaseHelper;
    private ExecutorService executorService;

    private int tareaId = -1;

    private final String[] categorias = {
            "General", "Estudio", "Deporte", "Trabajo"
    };

    private final String[] clavesCategorias = {
            "general", "estudio", "deporte", "trabajo"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_editar_tarea);

        //Configurar el ActionBar
        if (getSupportActionBar() != null) {

            getSupportActionBar().setTitle("Editar tarea");

            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        //Para evitar la superposición con las barras del sistema
        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {

                    Insets barras = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                                    | WindowInsetsCompat.Type.ime());

                    v.setPadding(
                            barras.left,
                            barras.top,
                            barras.right,
                            barras.bottom
                    );

                    return insets;
                });

        //Obtener los ajustes XML
        textViewTituloPantalla =
                findViewById(R.id.textViewTituloPantalla);

        editTextTitulo = findViewById(R.id.editTextTitulo);
        editTextDescripcion = findViewById(R.id.editTextDescripcion);
        spinnerCategoria = findViewById(R.id.spinnerCategoria);
        checkBoxEstado = findViewById(R.id.checkBoxEstado);
        buttonGuardar = findViewById(R.id.buttonGuardar);
        buttonCancelar = findViewById(R.id.buttonCancelar);


        databaseHelper = new BaseDatos(this);

        executorService = Executors.newSingleThreadExecutor();

        //Configurar el Spinner
        ArrayAdapter<String> adapterCategorias =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        categorias
                );

        adapterCategorias.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerCategoria.setAdapter(adapterCategorias);

        //Comprobar si se está creando o modificando
        tareaId = getIntent().getIntExtra("tarea_id", -1);

        if (tareaId != -1) {

            textViewTituloPantalla.setText("Modificar tarea");
            cargarTarea();

        } else {

            textViewTituloPantalla.setText("Nueva tarea");
        }


        buttonGuardar.setOnClickListener(v -> guardarTarea());

        buttonCancelar.setOnClickListener(v -> finish());
    }

    private void cargarTarea() {

        habilitarFormulario(false);

        executorService.execute(() -> {

            try {

                Tarea tarea = databaseHelper.obtenerTarea(tareaId);

                runOnUiThread(() -> {

                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    if (tarea != null) {

                        editTextTitulo.setText(tarea.getTitulo());

                        editTextDescripcion.setText(
                                tarea.getDescripcion());

                        checkBoxEstado.setChecked(
                                tarea.isCompletada());

                        spinnerCategoria.setSelection(
                                obtenerPosicionCategoria(
                                        tarea.getImagen()));

                        habilitarFormulario(true);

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

    private int obtenerPosicionCategoria(String categoria) {

        for (int i = 0; i < clavesCategorias.length; i++) {

            if (clavesCategorias[i].equals(categoria)) {
                return i;
            }
        }

        return 0;
    }

    private void guardarTarea() {

        String titulo = editTextTitulo.getText()
                .toString().trim();

        String descripcion = editTextDescripcion.getText()
                .toString().trim();

        boolean completada = checkBoxEstado.isChecked();

        String imagen = clavesCategorias[
                spinnerCategoria.getSelectedItemPosition()
                ];

        if (titulo.isEmpty()) {

            editTextTitulo.setError("Introduce un título");
            editTextTitulo.requestFocus();

            return;
        }

        Tarea tarea = new Tarea(
                tareaId,
                titulo,
                descripcion,
                completada,
                imagen
        );

        //Para evitar modificaciones o pulsaciones repetidas
        habilitarFormulario(false);
        buttonCancelar.setEnabled(false);

        //Guardar en segundo plano
        executorService.execute(() -> {

            try {

                boolean resultado;

                if (tareaId == -1) {        //Insertar una nueva tarea

                    long id = databaseHelper.insertarTarea(tarea);
                    resultado = id != -1;

                } else {                    //Modificar una tarea existente

                    int filas = databaseHelper.actualizarTarea(tarea);
                    resultado = filas > 0;
                }

                runOnUiThread(() -> {

                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    if (resultado) {

                        Toast.makeText(
                                this,
                                "Tarea guardada correctamente",
                                Toast.LENGTH_SHORT
                        ).show();

                        finish();

                    } else {

                        habilitarFormulario(true);
                        buttonCancelar.setEnabled(true);

                        Toast.makeText(
                                this,
                                "No se pudo guardar la tarea",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                });

            } catch (Exception e) {

                mostrarError("Error al guardar la tarea", false);
            }
        });
    }

    private void habilitarFormulario(boolean habilitado) {

        editTextTitulo.setEnabled(habilitado);
        editTextDescripcion.setEnabled(habilitado);
        spinnerCategoria.setEnabled(habilitado);
        checkBoxEstado.setEnabled(habilitado);
        buttonGuardar.setEnabled(habilitado);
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

                habilitarFormulario(true);
                buttonCancelar.setEnabled(true);
            }
        });
    }

    // Crear el menú de edición
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {

        getMenuInflater().inflate(R.menu.menu_editar, menu);

        return true;
    }

    // Gestionar las opciones del menú
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {

        int id = item.getItemId();

        if (id == R.id.menuGuardar) {

            if (buttonGuardar.isEnabled()) {
                guardarTarea();
            }

            return true;

        } else if (id == R.id.menuCancelar
                || id == android.R.id.home) {

            if (buttonCancelar.isEnabled()) {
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