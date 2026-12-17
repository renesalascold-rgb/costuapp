package com.rene.costup.pattern

const val CM_PER_INCH = 2.54

/** Pulgadas como las marca una cinta: 1.625 es «1 5/8». Redondea al dieciseisavo más cercano. */
fun inchFraction(inches: Double): String {
    val n = Math.round(inches * 16).toInt()
    val whole = n / 16
    var a = n % 16
    var b = 16
    while (a != 0 && a % 2 == 0) { a /= 2; b /= 2 }
    return when {
        a == 0 -> "$whole"
        whole == 0 -> "$a/$b"
        else -> "$whole $a/$b"
    }
}
