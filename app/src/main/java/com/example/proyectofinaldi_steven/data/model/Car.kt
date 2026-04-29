package com.example.proyectofinaldi_steven.data.model

import java.text.NumberFormat
import java.util.Locale

data class Car(
    val id: Int,
    val name: String,
    val brand: String,
    val modelId: Int,
    val makeId: Int,
    val year: Int = 2025,
    val segment: String = "Modelo oficial",
    val fuelType: String = "Consulta de seguridad",
    val horsepower: Int = 0,
    val topSpeedKmh: Int = 0,
    val zeroToHundredSeconds: Double = 0.0,
    val rangeKm: Int = 0,
    val priceEuro: Int = 0,
    val originCountry: String = "Base de datos NHTSA",
    val description: String = "Modelo de referencia 2025. Elige el ano real del coche para consultar avisos oficiales de seguridad en la API publica de NHTSA.",
    val highlights: List<String> = listOf("API real", "Datos oficiales", "Avisos de seguridad"),
) {
    val displaySubtitle: String
        get() = "$brand | ID modelo $modelId"

    val performanceCategory: String
        get() = "Modelo verificado"

    val efficiencyCategory: String
        get() = "Seguridad vial"

    val formattedPrice: String
        get() = if (priceEuro > 0) {
            NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-ES")).format(priceEuro)
        } else {
            "No disponible en la API"
        }

    fun recommendations(): List<String> {
        return listOf(
            "Comprueba si existen avisos oficiales antes de comprar un coche usado o planificar una reparacion.",
            "Si aparece una llamada a revision, contacta con el fabricante o un taller oficial para confirmar si tu unidad esta afectada.",
            "La consulta por modelo ayuda a detectar riesgos generales; para un resultado exacto conviene revisar tambien el VIN del vehiculo.",
        )
    }
}
