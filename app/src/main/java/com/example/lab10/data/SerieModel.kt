package com.example.lab10.data

import com.google.gson.annotations.SerializedName

data class SerieModel(
    @SerializedName("id")
    var id: Int, // El ID nunca es nulo
    @SerializedName("name")
    var name: String, // El nombre probablemente es obligatorio (no nulo)
    @SerializedName("release_date")
    var release_date: String?, // ⬅️ CORRECCIÓN: Permitir nulo
    @SerializedName("rating")
    var rating: Int, // Opcional: si Django permite rating nulo, usa 'Int?'
    @SerializedName("category")
    var category: String? // ⬅️ CORRECCIÓN: Permitir nulo
)