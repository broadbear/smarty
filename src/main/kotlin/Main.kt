package smarty

import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

fun main() {
    println("Hello from smarty")
    val membership = mutableListOf<Float>()
    for (x in 1..100) {
        val g = gaussian(x.toFloat(), 50.0f, 20.0f)
//        println(g)
        membership.add(g)
    }

//    println("gaussian")
//    printMembership(membership)

    membership.clear()
    for (x in 1..100) {
        val b = bell(x.toFloat(), 20f, 4f, 50f)
//        println(b)
        membership.add(b)
    }

//    println("bell")
//    printMembership(membership)

//    val gx = createGaussian(50f, 20f)
//    val gy = createGaussian(50f, 20f)
    val gx = Gaussian(50f, 20f)
    val gy = Gaussian(50f, 20f)
    val gaussian2dMem: Array<FloatArray> = Array(100) { FloatArray(100) }
    for (x in 1..100) {
        for (y in 1..100) {
            val g2d = mf2d(x.toFloat(), y.toFloat(), gx, gy)
            gaussian2dMem[x-1][y-1] = g2d
        }
    }

    printMembership2d("Gaussian 2d", gaussian2dMem)

    val gaussianCylindricalExtentionMemY: Array<FloatArray> = Array(100) { FloatArray(100) }
    for (x in 1..100) {
        for (y in 1..100) {
            val g2d = mf2d(x.toFloat(), y.toFloat(), gx, null)
            gaussianCylindricalExtentionMemY[x-1][y-1] = g2d
        }
    }

    printMembership2d("Gaussian Cylindrical Extension on Y", gaussianCylindricalExtentionMemY)

    val gaussianCylindricalExtentionMemX: Array<FloatArray> = Array(100) { FloatArray(100) }
    for (x in 1..100) {
        for (y in 1..100) {
            val g2d = mf2d(x.toFloat(), y.toFloat(), null, gy)
            gaussianCylindricalExtentionMemX[x-1][y-1] = g2d
        }
    }

    printMembership2d("Gaussian Cylindrical Extension on X", gaussianCylindricalExtentionMemX)

    val gaussianProjectionX = mutableListOf<Float>()
    for (x in 1..100) {
        var maxY: Float = 0f
        for (y in 1..100) {
            val g2d = mf2d(x.toFloat(), y.toFloat(), gx, gy)
            maxY = if (g2d > maxY) g2d else maxY
        }
        gaussianProjectionX.add(maxY)
    }

    println("Projection onto X")
    printMembership(gaussianProjectionX)

    demoExtensionPrinciple()
    demoModifiers()
    demoRelations()
    demoReasoning()
}

fun demoExtensionPrinciple() {
    val gx = Bell(1.5f, 2f, 0.5f)
    val f = {
        x: Float ->
        if (x >= 0) {
            (x - 1).pow(2f) - 1
        } else {
            x
        }
    }

    val B = extension(f, gx)
    println("extension principle")
    printMembershipByPoints(B)
}

fun demoModifiers() {
    val gx = Bell(20f, 2f, 0f)
    val gy = Bell(30f, 3f, 100f)

    printGraph("bell", gx, 1, 100, 5)
    printGraph("concentrated bell", con(gx), 1, 100, 5)
    printGraph("super con", con(con(con(gx))), 1, 100, 5)
    printGraph("dilated bell", dil(gx), 1, 100, 5)
    printGraph("not bell", not(gx), 1, 100, 5)
    printGraph("gx and gy", and(gx, gy), 1, 100, 5)
    printGraph("gx or gy", or(gx, gy), 1, 100, 5)

    val young = gx
    val old = gy
    printGraph("more or less old", dil(old), 1, 100, 5)
    printGraph("not young and not old", and(not(young), not(old)), 1, 100, 5)
    printGraph("young but not too young", and(young, not(con(young))), 1, 100, 5)
}

fun demoRelations() {
    // Implication functions and fuzzy relations.
    // Below defines fuzzy relations by applying different
    // implication functions to pairs of mfs.

    // The first for represent the implication functions
    // associated with "A coupled with B" (basically intersection)

    // The next set (if I do them) represent the implication
    // functions associated with "A entails B" (basically union)

    val mfa = Bell(4f, 3f, 10f)
    val mfb = Bell(4f, 3f, 10f)

    val Rm = mRelation(mfa, mfb)
    printGraph2d("mRelation", Rm, 0, 20, 1)

    val Rp = pRelation(mfa, mfb)
    printGraph2d("pRelation", Rp, 0, 20, 1)

    val Rbp = bpRelation(mfa, mfb)
    printGraph2d("bpRelation", Rbp, 0, 20, 1)

    val Rdp = dpRelation(mfa, mfb)
    printGraph2d("dpRelation", Rdp, 0, 20, 1)
}

fun demoReasoning() {
    val mfA = Gaussian(4f, 2f)
    val mfAp = Gaussian(8f, 2f)
    val mfB = Gaussian(6f, 2f)
    val mfBp = Gaussian(12f, 2f)
    val mfC = Gaussian(10f, 2f)

/**
    fact        x is A'
    rule        if x is A then y is B
    conclusion  y is B'

    B' = A' o R = A' o (A -> B)
*/

    val mfBpDer = maxMinComposition(mfAp, mRelation(mfA, mfB))
    println("if x is Ap, y is Bp")
    printGraph("mfA", mfA, 0, 20, 2)
    printGraph("mfAp", mfAp, 0, 20, 2)
    printGraph("mfB", mfB, 0, 20, 2)
    printGraph("mfBp Derived", mfBpDer, 0, 20, 2)

/**
    fact        x is A' and y is B'
    rule        if x is A and y is B then z is C
    conclusion  z is C'

    C' = (A' x B') o (A x B -> C)
*/

    val mfCp = maxMinComposition(and(mfAp, mfBp), mRelation(and(mfA, mfB), mfC))
    println("if x is Ap and y is Bp, z is Cp")
    printGraphs("mfA and mfAp", listOf(mfA, mfAp), 0, 16, 1)
    printGraphs("mfB and mfBp", listOf(mfB, mfBp), 0, 16, 1)
    printGraph("mfCp", mfCp, 0, 16, 1)
}

fun createGaussian(c: Float, sigma: Float): (Float) -> Float = {
    x ->
    val inner = -0.5f * ((x - c) / sigma).pow(2.0f)
    exp(inner)
}

val gaussian: (Float, Float, Float) -> Float = {
    x, c, sigma -> 
    val inner = -0.5f * ((x - c) / sigma).pow(2.0f)
    exp(inner)
}

data class Gaussian(val c: Float, val sigma: Float): MF {
    override operator fun invoke(x: Float): Float {
        val inner = -0.5f * ((x - c) / sigma).pow(2.0f)
        return exp(inner)
    }
}

val bell: (Float, Float, Float, Float) -> Float = {
    x, a, b, c ->
    1 / (1 + abs((x - c) / a).pow(2 * b))
}

data class Bell(val a: Float, val b: Float, val c: Float): MF {
    override operator fun invoke(x: Float): Float {
        return 1 / (1 + abs((x - c) / a).pow(2 * b))
    }
}

interface MF {
    operator fun invoke(x: Float): Float { println("default impl"); return 0f; }
    operator fun invoke(x: Float, y: Float): Float { println("default impl"); return 0f; }
}

val maxMinComposition: (MF, MF) -> MF = {
    r1, r2 ->
    object: MF {
        override operator fun invoke(y: Float): Float {
            var maxx: Float = 0f
            for (x in 0..20) {
                val minVal = min(r1(x.toFloat()), r2(x.toFloat(), y))
                maxx = max(minVal, maxx)
            }

            return maxx
        }
    }
}

val mRelation: (MF, MF) -> MF = {
    mfa, mfb ->
    object: MF {
        override operator fun invoke(x: Float, y: Float): Float {
            return min(mfa(x), mfb(y))
        }
    }
}

val pRelation: (MF, MF) -> MF = {
    mfa, mfb ->
    object: MF {
        override operator fun invoke(x: Float, y: Float): Float {
            return mfa(x) * mfb(y)
        }
    }
}

val bpRelation: (MF, MF) -> MF = {
    mfa, mfb ->
    object: MF {
        override operator fun invoke(x: Float, y: Float): Float {
            return max(0f, (mfa(x) + mfb(y) - 1))
        }
    }
}

val dpRelation: (MF, MF) -> MF = {
    mfa, mfb ->
    object: MF {
        override operator fun invoke(x: Float, y: Float): Float {
            return when {
                mfb(y) == 1f -> mfa(x)
                mfa(x) == 1f -> mfb(y)
                else -> 0f
            }
        }
    }
}

val con: (MF) -> MF = {
    mf ->
    object : MF {
        override operator fun invoke(x: Float): Float {
            return mf(x).pow(2f)
        }
    }
}

val dil: (MF) -> MF = {
    mf ->
    object : MF {
        override operator fun invoke(x: Float): Float {
            return sqrt(mf(x).toDouble()).toFloat()
        }
    }
}

val not: (MF) -> MF = {
    mf ->
    object : MF {
        override operator fun invoke(x: Float): Float {
            return 1 - mf(x)
        }
    }
}

val and: (MF, MF) -> MF = {
    gx, gy ->
    object : MF {
        override operator fun invoke(x: Float): Float {
            return min(gx(x), gy(x))
        }
    }
}

val or: (MF, MF) -> MF = {
    gx, gy ->
    object : MF {
        override operator fun invoke(x: Float): Float {
            return max(gx(x), gy(x))
        }
    }
}

data class Point(var x: Float, var y: Float)

val extension: ((Float) -> Float, MF) -> List<Point> = {
    f, mf ->
    val A = mutableListOf<Point>()
//    for (x in -5..5) {
    for (i in -30..30) {
        val x = i / 10f
        A.add(Point(x.toFloat(), mf(x.toFloat())))
    }

    println("set to extend")
    printMembershipByPoints(A)

    // iterate A, calculating f(x) = y
    // lookup y in a map
    // if it exists, check the mv associated with it
    // if the current mv is larger, replace it
    val B = mutableListOf<Point>()
    val bMap = mutableMapOf<Float, Point>()
    A.forEach {
        (x, mfx) ->  
        // find every input that maps to y and take largest membership value
        val y = f(x)
        val point = bMap[y]
        if (point == null) {
            val p = Point(y, mfx)
            bMap[y] = p
            B.add(p)
        }
        else if (mfx > point.y) {
            point.y = mfx
        }
    }

    B
}

val mf2d: (Float, Float, Gaussian?, Gaussian?) -> Float = {
    x, y, mfA, mfB ->
    if (mfA != null && mfB != null) {
        min(mfA(x), mfB(y))
    } else if(mfA != null) {
        mfA(x)
    } else if (mfB != null) {
        mfB(y)
    } else {
        throw IllegalArgumentException("One or both membership functions must be non-null");
    }
}

val printMembershipByPoints: ( List<Point> ) -> Unit = {
    membership ->
    val memSorted = membership.sortedByDescending { it.x }
    memSorted.forEach {
        (x, m) ->
//        val resolution = 1
//        if (x % resolution == 0f) {
        if (true) {
            val numSpacing = when {
                x <= 9 -> "  "
                x <= 99 -> " "
                else -> ""
            }
            if (x > -5 && x < 5) {
//                println("${x} $numSpacing | ${" ".repeat((m * 10).toInt())} *")
//                println("x=$x m=$m")
                println("- | ${" ".repeat((m * 10).toInt())} *  x=$x m=$m")
            }
        }
    }
}

val printMembership: ( List<Float> ) -> Unit = {
    membership ->
//    println(title)
    var i: Int = 0

    while (i < membership.size) {
        var numSpacing = when {
            i + 1 < 10 -> "  "
            i + 1  < 100 -> " "
            else -> ""
        }
        println("${i + 1} $numSpacing | ${" ".repeat((membership.get(i) * 10).toInt())} *")
        i++
    }
}

val printMembership2d: ( String, Array<FloatArray> ) -> Unit = {
    title, membership2d ->
    println(title)
    val resolution = 5
    for (i in 0..membership2d.size-1) {
        if (i % resolution == 0) {
            printMembership(membership2d[i].toList().filterIndexed { index, _ -> index % resolution == 0 })
        }
    }
}

val printGraph: (String, MF, Int, Int, Int) -> Unit = {
    title, mf, lowerBound, upperBound, resolution ->

    println(title)
    for (i in lowerBound..upperBound) {
        if (i % resolution == 0) {
            var numSpacing = when {
                i < 10 -> "  "
                i < 100 -> " "
                else -> ""
            }
            val value = mf(i.toFloat())
            println("${i} $numSpacing | ${" ".repeat((value * 10).toInt())} *")
        }
    }
}

val printGraphs: (String, List<MF>, Int, Int, Int) -> Unit = {
    title, mfs, lBound, uBound, res ->

    println(title)
    for (i in lBound..uBound) {
        if (i % res == 0) {
            var numSpacing = when {
                i < 10 -> "  "
                i < 100 -> " "
                else -> ""
            }

            print("${i} $numSpacing | ")
            var sb = StringBuilder("           ")
            for (mf in mfs) {
                val value = mf(i.toFloat())
                sb[(value * 10).toInt()] = '*'
            }

            println(sb.toString())
        }
    }
}

val printGraph2d: (String, MF, Int, Int, Int) -> Unit = {
    title, mf, lowerBound, upperBound, resolution ->

    println(title)
    for (i in lowerBound..upperBound) {
        if (i % resolution == 0) {
            var numSpacing = when {
                i < 10 -> "  "
                i < 100 -> " "
                else -> ""
            }
            val value = mf(i.toFloat(), 10f)
            println("${i} $numSpacing | ${" ".repeat((value * 10).toInt())} *")
        }
    }
}
