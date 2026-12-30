package com.example.domain

enum class UnitCategory(val label: String, val units: List<UnitDef>) {
    LENGTH(
        "Length",
        listOf(
            UnitDef("m", "Meter", 1.0),
            UnitDef("km", "Kilometer", 1000.0),
            UnitDef("cm", "Centimeter", 0.01),
            UnitDef("mm", "Millimeter", 0.001),
            UnitDef("µm", "Micrometer", 1e-6),
            UnitDef("mi", "Mile", 1609.344),
            UnitDef("yd", "Yard", 0.9144),
            UnitDef("ft", "Foot", 0.3048),
            UnitDef("in", "Inch", 0.0254),
            UnitDef("nmi", "Nautical Mile", 1852.0)
        )
    ),
    WEIGHT(
        "Weight",
        listOf(
            UnitDef("kg", "Kilogram", 1.0),
            UnitDef("g", "Gram", 0.001),
            UnitDef("mg", "Milligram", 1e-6),
            UnitDef("t", "Metric Ton", 1000.0),
            UnitDef("lb", "Pound", 0.45359237),
            UnitDef("oz", "Ounce", 0.028349523125),
            UnitDef("st", "Stone", 6.35029318)
        )
    ),
    TEMPERATURE(
        "Temperature",
        listOf(
            UnitDef("°C", "Celsius", 1.0),
            UnitDef("°F", "Fahrenheit", 1.0),
            UnitDef("K", "Kelvin", 1.0)
        )
    ),
    AREA(
        "Area",
        listOf(
            UnitDef("m²", "Sq Meter", 1.0),
            UnitDef("km²", "Sq Kilometer", 1_000_000.0),
            UnitDef("cm²", "Sq Centimeter", 0.0001),
            UnitDef("ft²", "Sq Foot", 0.09290304),
            UnitDef("yd²", "Sq Yard", 0.83612736),
            UnitDef("in²", "Sq Inch", 0.00064516),
            UnitDef("ac", "Acre", 4046.8564224),
            UnitDef("ha", "Hectare", 10_000.0)
        )
    ),
    VOLUME(
        "Volume",
        listOf(
            UnitDef("L", "Liter", 1.0),
            UnitDef("mL", "Milliliter", 0.001),
            UnitDef("m³", "Cubic Meter", 1000.0),
            UnitDef("gal", "Gallon (US)", 3.785411784),
            UnitDef("imp gal", "Gallon (UK)", 4.54609),
            UnitDef("qt", "Quart (US)", 0.946352946),
            UnitDef("pt", "Pint (US)", 0.473176473),
            UnitDef("cup", "Cup (US)", 0.2365882365),
            UnitDef("fl oz", "Fluid Oz (US)", 0.0295735295625)
        )
    ),
    SPEED(
        "Speed",
        listOf(
            UnitDef("m/s", "Meter/sec", 1.0),
            UnitDef("km/h", "Kilometer/hr", 1.0 / 3.6),
            UnitDef("mph", "Miles/hr", 0.44704),
            UnitDef("ft/s", "Feet/sec", 0.3048),
            UnitDef("kn", "Knot", 0.5144444444)
        )
    ),
    TIME(
        "Time",
        listOf(
            UnitDef("s", "Second", 1.0),
            UnitDef("ms", "Millisecond", 0.001),
            UnitDef("min", "Minute", 60.0),
            UnitDef("h", "Hour", 3600.0),
            UnitDef("d", "Day", 86_400.0),
            UnitDef("wk", "Week", 604_800.0),
            UnitDef("mo", "Month (30d)", 2_592_000.0),
            UnitDef("yr", "Year (365d)", 31_536_000.0)
        )
    ),
    DATA(
        "Data",
        listOf(
            UnitDef("B", "Byte", 1.0),
            UnitDef("bit", "Bit", 0.125),
            UnitDef("KB", "Kilobyte (10³)", 1_000.0),
            UnitDef("MB", "Megabyte (10⁶)", 1_000_000.0),
            UnitDef("GB", "Gigabyte (10⁹)", 1_000_000_000.0),
            UnitDef("TB", "Terabyte (10¹²)", 1_000_000_000_000.0),
            UnitDef("PB", "Petabyte (10¹⁵)", 1_000_000_000_000_000.0),
            UnitDef("KiB", "Kibibyte (2¹⁰)", 1024.0),
            UnitDef("MiB", "Mebibyte (2²⁰)", 1_048_576.0),
            UnitDef("GiB", "Gibibyte (2³⁰)", 1_073_741_824.0),
            UnitDef("TiB", "Tebibyte (2⁴⁰)", 1_099_511_627_776.0)
        )
    )
}

data class UnitDef(
    val symbol: String,
    val name: String,
    val toBaseFactor: Double
)

object UnitConverterEngine {
    fun convert(
        category: UnitCategory,
        value: Double,
        from: UnitDef,
        to: UnitDef
    ): Double {
        if (from.symbol == to.symbol) return value
        return if (category == UnitCategory.TEMPERATURE) {
            convertTemperature(value, from.symbol, to.symbol)
        } else {
            val baseValue = value * from.toBaseFactor
            baseValue / to.toBaseFactor
        }
    }

    private fun convertTemperature(value: Double, from: String, to: String): Double {
        val celsius = when (from) {
            "°C" -> value
            "°F" -> (value - 32.0) * 5.0 / 9.0
            "K" -> value - 273.15
            else -> value
        }
        return when (to) {
            "°C" -> celsius
            "°F" -> celsius * 9.0 / 5.0 + 32.0
            "K" -> celsius + 273.15
            else -> celsius
        }
    }
}
