package com.example.feedback1;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class BaseDatos extends SQLiteOpenHelper {


    private static final String DATABASE_NAME = "taskmanager.db";
    private static final int DATABASE_VERSION = 1;


    private static final String TABLE_TASKS = "tareas";     //Nombre de la tabla


    private static final String COLUMN_ID = "id";
    private static final String COLUMN_TITULO = "titulo";
    private static final String COLUMN_DESCRIPCION = "descripcion";
    private static final String COLUMN_COMPLETADA = "completada";
    private static final String COLUMN_IMAGEN = "imagen";


    public BaseDatos(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    //Creación
    @Override
    public void onCreate(SQLiteDatabase db) {

        String sql = "CREATE TABLE " + TABLE_TASKS + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_TITULO + " TEXT NOT NULL, " +
                COLUMN_DESCRIPCION + " TEXT, " +
                COLUMN_COMPLETADA + " INTEGER NOT NULL DEFAULT 0, " +
                COLUMN_IMAGEN + " TEXT)";

        db.execSQL(sql);
    }

    //Actualización
    @Override
    public void onUpgrade(SQLiteDatabase db,
                          int oldVersion, int newVersion) {

        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TASKS);
        onCreate(db);
    }


    public long insertarTarea(Tarea tarea) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues valores = new ContentValues();

        valores.put(COLUMN_TITULO, tarea.getTitulo());
        valores.put(COLUMN_DESCRIPCION, tarea.getDescripcion());
        valores.put(COLUMN_COMPLETADA,
                tarea.isCompletada() ? 1 : 0);
        valores.put(COLUMN_IMAGEN, tarea.getImagen());

        return db.insert(TABLE_TASKS, null, valores);
    }


    public ArrayList<Tarea> obtenerTareas() {

        ArrayList<Tarea> tareas = new ArrayList<>();

        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.query(
                TABLE_TASKS,
                null,
                null,
                null,
                null,
                null,
                COLUMN_ID + " DESC"
        );

        try {
            while (cursor.moveToNext()) {
                tareas.add(leerTarea(cursor));
            }
        } finally {
            cursor.close();
        }

        return tareas;
    }


    public Tarea obtenerTarea(int id) {

        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.query(
                TABLE_TASKS,
                null,
                COLUMN_ID + " = ?",
                new String[]{String.valueOf(id)},
                null,
                null,
                null
        );

        Tarea tarea = null;

        try {
            if (cursor.moveToFirst()) {
                tarea = leerTarea(cursor);
            }
        } finally {
            cursor.close();
        }

        return tarea;
    }


    public int actualizarTarea(Tarea tarea) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues valores = new ContentValues();

        valores.put(COLUMN_TITULO, tarea.getTitulo());
        valores.put(COLUMN_DESCRIPCION, tarea.getDescripcion());
        valores.put(COLUMN_COMPLETADA,
                tarea.isCompletada() ? 1 : 0);
        valores.put(COLUMN_IMAGEN, tarea.getImagen());

        return db.update(
                TABLE_TASKS,
                valores,
                COLUMN_ID + " = ?",
                new String[]{String.valueOf(tarea.getId())}
        );
    }


    public int eliminarTarea(int id) {

        SQLiteDatabase db = getWritableDatabase();

        return db.delete(
                TABLE_TASKS,
                COLUMN_ID + " = ?",
                new String[]{String.valueOf(id)}
        );
    }

    //Para convertir un registro de SQLite en un objeto Task
    private Tarea leerTarea(Cursor cursor) {

        int id = cursor.getInt(
                cursor.getColumnIndexOrThrow(COLUMN_ID));

        String titulo = cursor.getString(
                cursor.getColumnIndexOrThrow(COLUMN_TITULO));

        String descripcion = cursor.getString(
                cursor.getColumnIndexOrThrow(COLUMN_DESCRIPCION));

        boolean completada = cursor.getInt(
                cursor.getColumnIndexOrThrow(COLUMN_COMPLETADA)) == 1;

        String imagen = cursor.getString(
                cursor.getColumnIndexOrThrow(COLUMN_IMAGEN));

        return new Tarea(id, titulo, descripcion,
                completada, imagen);
    }
}