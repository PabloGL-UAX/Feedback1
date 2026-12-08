package com.example.feedback1;


import android.content.Context;

import androidx.appcompat.app.AlertDialog;

public class AcercaDe {

    public static void mostrar(Context context) {

        new AlertDialog.Builder(context)
                .setTitle("Acerca de Gestor de Tareas")
                .setIcon(android.R.drawable.ic_menu_info_details)
                .setMessage(
                        "Gestor de Tareas\n" +
                                "Versión 4\n\n" +
                                "API 24+ (Android 7)\n\n" +
                                "Pablo García de Lucas\n\n" +
                                "NP: 157612\n\n" +
                                "Feedback 1 - Programación dirigida por eventos\n\n"
                )
                .setPositiveButton("Aceptar", null)
                .show();
    }
}