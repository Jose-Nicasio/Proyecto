package org.utl.ldsm403_mixologyapp.data.coctel

/** Datos mínimos de un cóctel para mostrarlo en una lista (foto + nombre). */
data class CoctelResumen(
    val id: String,
    val nombre: String,
    val imagen: String,
    val subtitulo: String = ""
)

data class IngredienteReceta(
    val nombre: String,
    val medida: String
)

/** Ficha completa de un cóctel (pantalla de detalle). */
data class Coctel(
    val id: String,
    val nombre: String,
    val categoria: String,
    val tipo: String,
    val vaso: String,
    val imagen: String,
    val instrucciones: String,
    val ingredientes: List<IngredienteReceta>
)

/** Botones de la pantalla Categorías. */
enum class FiltroCategoria(
    val etiqueta: String,
    val porAlcohol: Boolean,
    val valor: String
) {
    COCKTAILS("Cocktails", false, "Cocktail"),
    SHOTS("Shots", false, "Shot"),
    ALCOHOL("Alcohol", true, "Alcoholic"),
    SIN_ALCOHOL("Sin alcohol", true, "Non_Alcoholic")
}

/** Estado de una carga de datos desde la API. */
sealed interface Estado<out T> {
    data object Inicial : Estado<Nothing>
    data object Cargando : Estado<Nothing>
    data class Exito<T>(val datos: T) : Estado<T>
    data class Error(val mensaje: String) : Estado<Nothing>
}
