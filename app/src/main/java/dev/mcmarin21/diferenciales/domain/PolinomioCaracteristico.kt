package dev.mcmarin21.diferenciales.domain

import kotlin.math.sqrt

class PolinomioCaracteristico (
    val a: Double,
    val b: Double,
    val c: Double,
){
    fun solve(): List<Complex> {
        val sol = mutableListOf<Complex>();
        val s1 = (-b) / (2 * a);
        val s2 = b*b - 4*a*c;
        if(s2 >= 0){
            sol.add(Complex(
                s1 + sqrt(s2) / (2*a),
                0.0
            ))
            sol.add(Complex(
                s1 - sqrt(s2) / (2*a),
                0.0
            ))
        }
        else{
            sol.add(Complex(
                s1,
                sqrt((-1)*s2) / (2*a)
            ))
            sol.add(Complex(
                s1,
                - ( sqrt((-1) * s2) / (2*a))
            ))
        }
        return sol;
    }
}