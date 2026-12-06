package com.example.feedback1;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.ArrayList;

public class AdaptarTarea extends BaseAdapter {

    private final Context context;
    private final ArrayList<Tarea> tareas;
    private final OnTaskCheckedListener listener;


    public interface OnTaskCheckedListener {
        void onTaskChecked(Tarea tarea, boolean completada);
    }


    public AdaptarTarea(Context context,
                        ArrayList<Tarea> tareas,
                        OnTaskCheckedListener listener) {

        this.context = context;
        this.tareas = tareas;
        this.listener = listener;
    }


    @Override
    public int getCount() {
        return tareas.size();
    }


    @Override
    public Tarea getItem(int position) {
        return tareas.get(position);
    }


    @Override
    public long getItemId(int position) {
        return tareas.get(position).getId();
    }


    @Override
    public View getView(int position,
                        View convertView,
                        ViewGroup parent) {

        if (convertView == null) {
            convertView = LayoutInflater.from(context)
                    .inflate(R.layout.item_tarea, parent, false);
        }


        Tarea tarea = getItem(position);


        ImageView imagen = convertView.findViewById(
                R.id.imageViewTarea);

        TextView titulo = convertView.findViewById(
                R.id.textViewTituloTarea);

        TextView descripcion = convertView.findViewById(
                R.id.textViewDescripcionTarea);

        CheckBox completada = convertView.findViewById(
                R.id.checkBoxCompletada);


        titulo.setText(tarea.getTitulo());
        descripcion.setText(tarea.getDescripcion());


        imagen.setImageResource(
                obtenerImagen(tarea.getImagen()));


        completada.setOnCheckedChangeListener(null);


        completada.setChecked(tarea.isCompletada());


        completada.setOnCheckedChangeListener(
                (buttonView, isChecked) -> {

                    if (listener != null) {
                        listener.onTaskChecked(
                                tarea, isChecked);
                    }
                });

        return convertView;
    }


    private int obtenerImagen(String tipo) {

        if ("estudio".equals(tipo)) {
            return android.R.drawable.ic_menu_edit;

        } else if ("deporte".equals(tipo)) {
            return android.R.drawable.ic_menu_compass;

        } else if ("trabajo".equals(tipo)) {
            return android.R.drawable.ic_menu_manage;

        } else {
            return android.R.drawable.ic_menu_agenda;
        }
    }


    public void actualizarLista(ArrayList<Tarea> nuevasTareas) {

        tareas.clear();
        tareas.addAll(nuevasTareas);

        notifyDataSetChanged();
    }
}