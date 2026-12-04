package com.Lokkizi4.Peqcub.core.ui

import androidx.compose.ui.graphics.Color
import com.Lokkizi4.Peqcub.R
import com.Lokkizi4.Peqcub.core.theme.SymbolBloom
import com.Lokkizi4.Peqcub.core.theme.SymbolCoil
import com.Lokkizi4.Peqcub.core.theme.SymbolKey
import com.Lokkizi4.Peqcub.core.theme.SymbolPrism
import com.Lokkizi4.Peqcub.core.theme.SymbolRune
import com.Lokkizi4.Peqcub.domain.model.GameSymbol

fun symbolDrawable(symbol: GameSymbol): Int = when (symbol) {
    GameSymbol.PRISM -> R.drawable.sprite_1
    GameSymbol.COIL -> R.drawable.sprite_2
    GameSymbol.KEY -> R.drawable.sprite_3
    GameSymbol.BLOOM -> R.drawable.sprite_4
    GameSymbol.RUNE -> R.drawable.sprite_5
}

fun symbolAccent(symbol: GameSymbol): Color = when (symbol) {
    GameSymbol.PRISM -> SymbolPrism
    GameSymbol.COIL -> SymbolCoil
    GameSymbol.KEY -> SymbolKey
    GameSymbol.BLOOM -> SymbolBloom
    GameSymbol.RUNE -> SymbolRune
}

fun symbolNameRes(symbol: GameSymbol): Int = when (symbol) {
    GameSymbol.PRISM -> R.string.symbol_prism
    GameSymbol.COIL -> R.string.symbol_coil
    GameSymbol.KEY -> R.string.symbol_key
    GameSymbol.BLOOM -> R.string.symbol_bloom
    GameSymbol.RUNE -> R.string.symbol_rune
}

fun symbolMarkRes(symbol: GameSymbol): Int = when (symbol) {
    GameSymbol.PRISM -> R.string.mark_prism
    GameSymbol.COIL -> R.string.mark_coil
    GameSymbol.KEY -> R.string.mark_key
    GameSymbol.BLOOM -> R.string.mark_bloom
    GameSymbol.RUNE -> R.string.mark_rune
}
