package com.Lokkizi4.Peqcub.data.sample

import com.Lokkizi4.Peqcub.R
import com.Lokkizi4.Peqcub.core.config.GameConfig
import com.Lokkizi4.Peqcub.domain.model.GameSymbol
import com.Lokkizi4.Peqcub.domain.model.Objective
import com.Lokkizi4.Peqcub.domain.model.ObjectiveType
import com.Lokkizi4.Peqcub.domain.model.StoryNode
import kotlin.random.Random

object SampleData {

    private val fourSymbols = listOf(
        GameSymbol.PRISM,
        GameSymbol.COIL,
        GameSymbol.KEY,
        GameSymbol.BLOOM
    )

    private val fiveSymbols = fourSymbols + GameSymbol.RUNE

    val storyNodes: List<StoryNode> = listOf(
        StoryNode(0, R.string.node_1_name, R.string.node_1_fragment, fourSymbols, 20, 3),
        StoryNode(1, R.string.node_2_name, R.string.node_2_fragment, fourSymbols, 19, 3),
        StoryNode(2, R.string.node_3_name, R.string.node_3_fragment, fourSymbols, 18, 4),
        StoryNode(3, R.string.node_4_name, R.string.node_4_fragment, fiveSymbols, 17, 4),
        StoryNode(4, R.string.node_5_name, R.string.node_5_fragment, fiveSymbols, 16, 5),
        StoryNode(5, R.string.node_6_name, R.string.node_6_fragment, fiveSymbols, 15, 5),
        StoryNode(6, R.string.node_7_name, R.string.node_7_fragment, fiveSymbols, 14, 6),
        StoryNode(7, R.string.node_8_name, R.string.node_8_fragment, fiveSymbols, 13, 6)
    )

    fun nodeAt(index: Int): StoryNode = storyNodes[index.coerceIn(0, storyNodes.lastIndex)]

    fun objectiveQueue(node: StoryNode, random: Random): List<Objective> {
        val queue = mutableListOf<Objective>()
        val length = node.objectiveTarget + GameConfig.RIBBON_SIZE + 3
        for (position in 0 until length) {
            val type = when (random.nextInt(10)) {
                in 0..5 -> ObjectiveType.COLLECT
                6, 7 -> ObjectiveType.SHAPE
                8 -> ObjectiveType.CHAIN
                else -> ObjectiveType.PATH
            }
            queue.add(buildObjective(position, type, node, random))
        }
        return queue
    }

    private fun buildObjective(
        id: Int,
        type: ObjectiveType,
        node: StoryNode,
        random: Random
    ): Objective = when (type) {
        ObjectiveType.COLLECT -> Objective(
            id = id,
            type = type,
            symbol = node.symbols[random.nextInt(node.symbols.size)],
            target = 5 + random.nextInt(5)
        )
        ObjectiveType.SHAPE -> Objective(id, type, null, 1 + random.nextInt(2))
        ObjectiveType.CHAIN -> Objective(id, type, null, 2 + random.nextInt(2))
        ObjectiveType.PATH -> Objective(id, type, null, 1 + random.nextInt(2))
    }
}
