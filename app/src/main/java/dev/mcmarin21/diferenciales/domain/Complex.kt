package dev.mcmarin21.diferenciales.domain

data class Complex(
    var r: Double,
    var i: Double,
){
    operator fun plus(b: Complex){
        r += b.r;
        i += b.i;
    }

    operator fun minus(b: Complex){
        r -= b.r;
        i -= b.i;
    }
}