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

    override fun equals(other: Any?): Boolean {
        if( other === this ) return true;
        return if( other is Complex ){
            i == other.i && r == other.r
        } else{
            false;
        }
    }

    override fun toString(): String {
        return when {
            i == 0.0 -> "$r"
            r == 0.0 -> "${i}i"
            i < 0.0  -> "$r - ${-i}i"
            else     -> "$r + ${i}i"
        }
    }

    override fun hashCode(): Int {
        var result = r.hashCode()
        result = 31 * result + i.hashCode()
        return result
    }
}