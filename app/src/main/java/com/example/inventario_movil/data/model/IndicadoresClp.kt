package com.example.inventario_movil.data.model

import com.google.gson.annotations.SerializedName
import java.util.Locale
import kotlin.math.roundToLong

data class IndicadorItemDto(
    @SerializedName("codigo") val codigo: String = "",
    @SerializedName("nombre") val nombre: String = "",
    @SerializedName("unidad_medida") val unidadMedida: String = "",
    @SerializedName("fecha") val fecha: String = "",
    @SerializedName("valor") val valor: Double = 0.0
)

data class MindicadorResponse(
    @SerializedName("fecha") val fecha: String = "",
    @SerializedName("uf") val uf: IndicadorItemDto? = null,
    @SerializedName("utm") val utm: IndicadorItemDto? = null,
    @SerializedName("ipc") val ipc: IndicadorItemDto? = null
)

/**
 * Indicadores económicos chilenos expresados en pesos chilenos (CLP)
 * obtenidos desde la API pública https://mindicador.cl/api
 */
data class IndicadoresEconomicosClp(
    val valorUfClp: Double,
    val valorUtmClp: Double,
    val ipcPorcentaje: Double,
    val fechaActualizacion: String
) {
    val ufFormateadaClp: String
        get() = formatearClp(valorUfClp.roundToLong())

    val utmFormateadaClp: String
        get() = formatearClp(valorUtmClp.roundToLong())

    fun calcularEquivalenteUf(montoClp: Long): String {
        if (valorUfClp <= 0.0 || montoClp <= 0L) return "0,00 UF"
        val uf = montoClp / valorUfClp
        return String.format(Locale("es", "CL"), "%.2f UF", uf)
    }
}
