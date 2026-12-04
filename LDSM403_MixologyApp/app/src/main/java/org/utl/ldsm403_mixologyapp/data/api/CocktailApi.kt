package org.utl.ldsm403_mixologyapp.data.api

import com.google.gson.JsonObject
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Endpoints de TheCocktailDB (https://www.thecocktaildb.com/api/json/v1/1/).
 *
 * Se regresa un JsonObject porque la API es inconsistente: cuando no hay
 * resultados a veces manda "drinks": null y otras "drinks": "None Found".
 * Con un modelo fijo Gson truena en el segundo caso, así que el JSON se
 * interpreta a mano en CoctelRepository.
 */
interface CocktailApi {

    // Cóctel aleatorio
    @GET("random.php")
    suspend fun aleatorio(): JsonObject

    // Buscar por nombre (ej. margarita)
    @GET("search.php")
    suspend fun buscarPorNombre(@Query("s") nombre: String): JsonObject

    // Filtrar por categoría (ej. Cocktail, Shot)
    @GET("filter.php")
    suspend fun filtrarPorCategoria(@Query("c") categoria: String): JsonObject

    // Filtrar por tipo (Alcoholic, Non_Alcoholic)
    @GET("filter.php")
    suspend fun filtrarPorAlcohol(@Query("a") tipo: String): JsonObject

    // Detalle por ID (ej. 11007)
    @GET("lookup.php")
    suspend fun detallePorId(@Query("i") id: String): JsonObject
}

object RetrofitClient {
    private const val BASE_URL = "https://www.thecocktaildb.com/api/json/v1/1/"

    val api: CocktailApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(CocktailApi::class.java)
    }
}
