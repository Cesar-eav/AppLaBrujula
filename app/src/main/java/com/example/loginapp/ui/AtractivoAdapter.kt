package com.example.loginapp.ui

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.TextView
import com.example.loginapp.R
import com.example.loginapp.modelo.AtractivoTuristico

class AtractivoAdapter(
    context: Context,
    private val items: List<AtractivoTuristico>
) : ArrayAdapter<AtractivoTuristico>(context, 0, items) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val rowView = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.item_atractivo, parent, false)

        val current = items[position]

        val img = rowView.findViewById<ImageView>(R.id.imgPokemon)
        val name = rowView.findViewById<TextView>(R.id.txtName)
        val type = rowView.findViewById<TextView>(R.id.txtType)

        // Cambios aquí - usar las propiedades del modelo
        img.setImageResource(current.imagenResourceId)
        name.text = current.nombre
        type.text = current.tipo

        // Accesibilidad
        img.contentDescription = "Imagen de ${current.nombre}"

        return rowView
    }
}