package com.rene.costup.ui.patterns

import com.rene.costup.data.ProfileEntity
import com.rene.costup.pattern.Fabric
import com.rene.costup.pattern.FabricCalculator
import com.rene.costup.pattern.MissingMeasurementException
import com.rene.costup.pattern.PatternBlock
import com.rene.costup.pattern.RenderPiece
import com.rene.costup.pattern.RenderPrep

const val DEFAULT_SEAM_ALLOWANCE_CM = 1.5
const val DEFAULT_EXTRA_PERCENT = 10.0

/** Resultado de trazar un molde para un perfil. */
sealed interface DraftState {
    data object NoProfile : DraftState
    data class Missing(val labels: List<String>) : DraftState
    data class Ready(val pieces: List<RenderPiece>, val warnings: List<String>) : DraftState {
        /** Piezas con curvas: van al papel. */
        val paper = RenderPrep.printable(pieces)
        /** Tiras y rectángulos: se trazan con regla directo en la tela. */
        val ruler = pieces.filter { it.strip }
    }
}

fun draftFor(block: PatternBlock, profile: ProfileEntity?, seamAllowance: Double): DraftState {
    if (profile == null) return DraftState.NoProfile
    return try {
        val r = block.draft(profile.measurements())
        DraftState.Ready(r.pieces.map { RenderPrep.prepare(it, seamAllowance) }, r.warnings)
    } catch (e: MissingMeasurementException) {
        DraftState.Missing(e.missing.map { it.label })
    }
}

/** Cuánto hace falta de cada material en una tela de [widthCm] de ancho. */
fun fabricFor(pieces: List<RenderPiece>, widthCm: Double, extraPercent: Double = DEFAULT_EXTRA_PERCENT): Map<Fabric, FabricCalculator.Result> =
    Fabric.entries.mapNotNull { f ->
        // Una pieza al doblez son dos mitades de tela.
        val pairs = pieces.mapNotNull { p -> p.cuts[f]?.let { p to if (p.onFold) it * 2 else it } }
        if (pairs.isEmpty()) null else f to FabricCalculator.estimate(pairs, widthCm, extraPercent)
    }.toMap()
