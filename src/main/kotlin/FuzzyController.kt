package smarty

import io.micronaut.http.annotation.Controller
import io.micronaut.http.annotation.Get
import io.micronaut.http.annotation.QueryValue
import io.micronaut.serde.annotation.Serdeable

@Serdeable
data class MembershipResponse(
    val x: Float,
    val membership: Float,
    val type: String
)

@Serdeable
data class RelationResponse(
    val x: Float,
    val y: Float,
    val result: Float,
    val relation: String
)

@Controller("/fuzzy")
class FuzzyController {

    @Get("/gaussian")
    fun gaussianEval(
        @QueryValue(defaultValue = "10.0") x: Float,
        @QueryValue(defaultValue = "50.0") c: Float,
        @QueryValue(defaultValue = "20.0") sigma: Float
    ): MembershipResponse {
        val g = Gaussian(c, sigma)
        return MembershipResponse(x, g(x), "Gaussian")
    }

    @Get("/bell")
    fun bellEval(
        @QueryValue(defaultValue = "10.0") x: Float,
        @QueryValue(defaultValue = "20.0") a: Float,
        @QueryValue(defaultValue = "4.0") b: Float,
        @QueryValue(defaultValue = "50.0") c: Float
    ): MembershipResponse {
        val bel = Bell(a, b, c)
        return MembershipResponse(x, bel(x), "Bell")
    }

    @Get("/relation")
    fun relationEval(
        @QueryValue(defaultValue = "10.0") x: Float,
        @QueryValue(defaultValue = "10.0") y: Float,
        @QueryValue(defaultValue = "m") type: String
    ): RelationResponse {
        val mfa = Bell(4f, 3f, 10f)
        val mfb = Bell(4f, 3f, 10f)
        
        val rel = when (type.lowercase()) {
            "p" -> pRelation(mfa, mfb)
            "bp" -> bpRelation(mfa, mfb)
            "dp" -> dpRelation(mfa, mfb)
            else -> mRelation(mfa, mfb)
        }
        
        return RelationResponse(x, y, rel(x, y), "${type}Relation")
    }
}
