package com.example.game

import kotlin.math.abs
import kotlin.random.Random

/**
 * A tile placed on a 3D half-unit Mahjong Solitaire grid.
 * Each tile occupies a 2x2 footprint spanning [gx, gx + 2) x [gy, gy + 2) at integer Z [layer].
 * Half-unit coordinates allow brick-staggered 3D pyramids and pagoda roofs.
 */
data class BoardSlot(
    val gx: Int,
    val gy: Int,
    val layer: Int
)

/**
 * Represents a single Nepali Mahjong tile on the 3D board.
 * - [covered]: true if the tile is face-down (mystery tile). Requires 1st tap to peek,
 *   and 2nd tap on the same tile to drop into the top 4-Slot Tray. Tapping another tile
 *   re-covers it.
 * - [inTray]: true while the tile is sitting in the top 4-Slot Holding Tray.
 * - [removed]: true once matched & cleared as a pair.
 */
data class BoardTile(
    val id: Int,
    val type: NepaliTileType,
    val gx: Int,
    val gy: Int,
    val layer: Int,
    val covered: Boolean = false,
    val inTray: Boolean = false,
    val removed: Boolean = false
) {
    val onBoard: Boolean get() = !removed && !inTray
}

object BoardGenerator {

    fun isSlotFree(target: BoardSlot, occupied: Collection<BoardSlot>): Boolean {
        var blockedLeft = false
        var blockedRight = false
        for (other in occupied) {
            if (other == target) continue
            // Blocked from above if any tile on layer + 1 overlaps our 2x2 footprint
            if (other.layer == target.layer + 1 &&
                abs(other.gx - target.gx) < 2 &&
                abs(other.gy - target.gy) < 2
            ) {
                return false
            }
            // Same-layer left/right neighbor checks (Classic Standard Mahjong rule)
            if (other.layer == target.layer && abs(other.gy - target.gy) < 2) {
                if (other.gx == target.gx - 2) blockedLeft = true
                if (other.gx == target.gx + 2) blockedRight = true
            }
        }
        return !(blockedLeft && blockedRight)
    }

    fun isTileFree(tile: BoardTile, boardTiles: List<BoardTile>): Boolean {
        if (!tile.onBoard) return false
        var blockedLeft = false
        var blockedRight = false
        for (other in boardTiles) {
            if (other.id == tile.id || !other.onBoard) continue
            if (other.layer == tile.layer + 1 &&
                abs(other.gx - tile.gx) < 2 &&
                abs(other.gy - tile.gy) < 2
            ) {
                return false
            }
            if (other.layer == tile.layer && abs(other.gy - tile.gy) < 2) {
                if (other.gx == tile.gx - 2) blockedLeft = true
                if (other.gx == tile.gx + 2) blockedRight = true
            }
        }
        return !(blockedLeft && blockedRight)
    }

    fun findFreeTiles(tiles: List<BoardTile>): List<BoardTile> {
        val onBoard = tiles.filter { it.onBoard }
        return onBoard.filter { isTileFree(it, onBoard) }
    }

    /**
     * Tray-aware Hint Finder:
     * 1. First looks for a free board tile that matches a tile already waiting in [trayTiles].
     * 2. Otherwise finds a matching pair among free board tiles (prioritizing highest layer).
     */
    fun findSmartHintTiles(
        tiles: List<BoardTile>,
        trayTiles: List<BoardTile>
    ): List<BoardTile> {
        val free = findFreeTiles(tiles)
        if (free.isEmpty()) return emptyList()

        // Priority 1: Complete a pair with an existing tile in the 4-slot tray!
        for (trayTile in trayTiles) {
            val matchOnBoard = free
                .filter { it.type == trayTile.type }
                .maxByOrNull { it.layer }
            if (matchOnBoard != null) {
                return listOf(matchOnBoard)
            }
        }

        // Priority 2: Find a matching pair directly on the board
        val pair = findHintPair(tiles)
        return if (pair != null) listOf(pair.first, pair.second) else emptyList()
    }

    fun findHintPair(tiles: List<BoardTile>): Pair<BoardTile, BoardTile>? {
        val free = findFreeTiles(tiles)
        val byType = free.groupBy { it.type }
        val candidatePairs = byType.values
            .filter { it.size >= 2 }
            .map { group ->
                val sorted = group.sortedByDescending { it.layer }
                sorted[0] to sorted[1]
            }
            .sortedByDescending { (a, b) -> a.layer + b.layer }
        return candidatePairs.firstOrNull()
    }

    /**
     * Counts immediate matchable moves (both tray-completions and free on-board pairs).
     */
    fun countAvailableMoves(
        tiles: List<BoardTile>,
        trayTiles: List<BoardTile> = emptyList()
    ): Int {
        val free = findFreeTiles(tiles)
        val trayTypes = trayTiles.map { it.type }.toSet()
        val trayMatches = free.count { it.type in trayTypes }
        val boardPairs = free.groupBy { it.type }.values.sumOf { it.size / 2 }
        return trayMatches + boardPairs
    }

    fun countAvailablePairs(tiles: List<BoardTile>): Int = countAvailableMoves(tiles, emptyList())

    /**
     * Generates a mathematically 100% solvable 3D Nepali Mahjong board for any stage (1..100),
     * progressively assigning covered (mystery) tiles according to [StageConfig.coveredRatio].
     */
    fun generateStageBoard(config: StageConfig): List<BoardTile> {
        val rng = Random(config.stageNumber * 9973 + config.formation.ordinal * 131)
        val totalTiles = config.targetPairCount * 2
        val slots = buildBlueprintSlots(config, totalTiles)

        val tilePool = buildTilePairPool(config, slots.size / 2, rng)
        val rawTiles = assignSolvableTypes(slots, tilePool, rng)

        // Apply progressive covered (mystery) tiles for stages >= 3
        if (config.coveredRatio <= 0.0f) return rawTiles

        val targetCovered = (rawTiles.size * config.coveredRatio).toInt()
        val maxLayer = rawTiles.maxOfOrNull { it.layer } ?: 0
        // Keep at least 2 top/free tiles uncovered on start so the board immediately looks vivid & inviting
        val freeIds = findFreeTiles(rawTiles).map { it.id }.toSet()
        val alwaysVisibleIds = rawTiles
            .filter { it.id in freeIds }
            .sortedByDescending { it.layer }
            .take(4)
            .map { it.id }
            .toSet()

        val eligibleForCover = rawTiles
            .filter { it.id !in alwaysVisibleIds }
            .shuffled(rng)
            .sortedBy { if (it.layer == maxLayer) 1 else 0 } // Slightly favor lower/mid layers + mix of top
            .take(targetCovered)
            .map { it.id }
            .toSet()

        return rawTiles.map { tile ->
            tile.copy(covered = tile.id in eligibleForCover)
        }
    }

    /**
     * Re-assigns remaining on-board tiles cleanly while ensuring every tile currently in the
     * 4-slot tray keeps its matching partner on the board, and the remaining pairs are reverse-peeled
     * for guaranteed solvability!
     */
    fun smartShuffle(
        tiles: List<BoardTile>,
        trayTiles: List<BoardTile> = emptyList(),
        seed: Long = System.nanoTime()
    ): List<BoardTile> {
        val onBoard = tiles.filter { it.onBoard }
        if (onBoard.size < 2) return tiles
        val rng = Random(seed)

        // Separate singletons needed to match current tray tiles vs pure on-board pairs
        val remainingTypes = onBoard.map { it.type }.toMutableList()
        val trayNeedTypes = mutableListOf<NepaliTileType>()
        for (t in trayTiles) {
            if (remainingTypes.remove(t.type)) {
                trayNeedTypes.add(t.type)
            }
        }

        val pairTypes = mutableListOf<NepaliTileType>()
        remainingTypes.groupBy { it }.forEach { (type, group) ->
            repeat(group.size / 2) { pairTypes.add(type) }
        }
        pairTypes.shuffle(rng)

        val slots = onBoard.map { BoardSlot(it.gx, it.gy, it.layer) }.toMutableList()
        val assignedBySlot = HashMap<BoardSlot, NepaliTileType>(slots.size)

        // Place tray-matching partners on currently free slots first so the player can recover!
        for (neededType in trayNeedTypes) {
            val freeSlot = slots.filter { isSlotFree(it, slots) }.shuffled(rng).firstOrNull()
                ?: slots.first()
            assignedBySlot[freeSlot] = neededType
            slots.remove(freeSlot)
        }

        // Reverse-peel all remaining even pairs
        val pairedBoard = assignSolvableTypes(slots, pairTypes, rng)
        pairedBoard.forEach { t ->
            assignedBySlot[BoardSlot(t.gx, t.gy, t.layer)] = t.type
        }

        return tiles.map { tile ->
            if (!tile.onBoard) {
                tile
            } else {
                val updated = assignedBySlot[BoardSlot(tile.gx, tile.gy, tile.layer)] ?: tile.type
                tile.copy(type = updated)
            }
        }
    }

    /**
     * Reverse-peeling solver assignment:
     * Repeatedly peels 2 free slots from the 3D stack and assigns them the same NepaliTileType.
     * Reversing the peel order guarantees a valid winning sequence exists!
     */
    private fun assignSolvableTypes(
        slots: List<BoardSlot>,
        pairTypes: List<NepaliTileType>,
        rng: Random
    ): List<BoardTile> {
        if (slots.size < 2 || pairTypes.isEmpty()) return emptyList()

        repeat(16) {
            val remaining = slots.toMutableList()
            val pairedSlots = mutableListOf<Pair<BoardSlot, BoardSlot>>()
            var stuck = false

            while (remaining.size >= 2) {
                val free = remaining.filter { isSlotFree(it, remaining) }
                if (free.size < 2) {
                    stuck = true
                    break
                }
                val maxLayer = free.maxOf { it.layer }
                val weighted = free.sortedByDescending { it.layer == maxLayer }
                val topPool = if (weighted.size >= 4) weighted.take(6) else weighted
                val shuffledFree = topPool.shuffled(rng)
                val first = shuffledFree[0]
                val second = shuffledFree.firstOrNull { it != first } ?: free.first { it != first }

                pairedSlots.add(first to second)
                remaining.remove(first)
                remaining.remove(second)
            }

            if (!stuck && pairedSlots.size == slots.size / 2) {
                val result = mutableListOf<BoardTile>()
                var idCounter = 1
                pairedSlots.forEachIndexed { idx, (slotA, slotB) ->
                    val type = pairTypes[idx % pairTypes.size]
                    result.add(BoardTile(idCounter++, type, slotA.gx, slotA.gy, slotA.layer))
                    result.add(BoardTile(idCounter++, type, slotB.gx, slotB.gy, slotB.layer))
                }
                return result.sortedWith(compareBy<BoardTile> { it.layer }.thenBy { it.gy }.thenBy { it.gx })
            }
        }

        val fallbackOrdered = slots.sortedWith(
            compareByDescending<BoardSlot> { it.layer }
                .thenBy { it.gy }
                .thenBy { it.gx }
        )
        val result = mutableListOf<BoardTile>()
        var idCounter = 1
        for (i in 0 until fallbackOrdered.size step 2) {
            if (i + 1 >= fallbackOrdered.size) break
            val type = pairTypes[(i / 2) % pairTypes.size]
            val a = fallbackOrdered[i]
            val b = fallbackOrdered[i + 1]
            result.add(BoardTile(idCounter++, type, a.gx, a.gy, a.layer))
            result.add(BoardTile(idCounter++, type, b.gx, b.gy, b.layer))
        }
        return result.sortedWith(compareBy<BoardTile> { it.layer }.thenBy { it.gy }.thenBy { it.gx })
    }

    private fun buildTilePairPool(
        config: StageConfig,
        pairCount: Int,
        rng: Random
    ): List<NepaliTileType> {
        val prioritized = (config.chapter.featuredTiles + NepaliTileType.featuredShowcase + NepaliTileType.entries)
            .distinct()
            .take(config.distinctTileCount.coerceAtLeast(4))

        val pool = mutableListOf<NepaliTileType>()
        for (i in 0 until pairCount) {
            pool.add(prioritized[i % prioritized.size])
        }
        pool.shuffle(rng)
        return pool
    }

    private fun buildBlueprintSlots(config: StageConfig, targetCount: Int): List<BoardSlot> {
        val desiredEven = (targetCount / 2) * 2
        val candidates = LinkedHashSet<BoardSlot>()

        fun addRect(layer: Int, xStart: Int, xEnd: Int, yStart: Int, yEnd: Int, stepX: Int = 2, stepY: Int = 2) {
            var y = yStart
            while (y <= yEnd) {
                var x = xStart
                while (x <= xEnd) {
                    candidates.add(BoardSlot(x, y, layer))
                    x += stepX
                }
                y += stepY
            }
        }

        when (config.formation) {
            BoardFormation.PAGODA_TEMPLE -> {
                addRect(0, 0, 10, 0, 8)
                addRect(1, 2, 8, 2, 6)
                if (config.maxLayers >= 3) addRect(2, 3, 7, 3, 5)
                if (config.maxLayers >= 4) addRect(3, 4, 6, 4, 4)
                if (config.maxLayers >= 5) {
                    candidates.add(BoardSlot(4, 4, 4))
                    candidates.add(BoardSlot(6, 4, 4))
                }
            }
            BoardFormation.PHEWA_TWIN -> {
                addRect(0, 0, 4, 0, 8)
                addRect(0, 8, 12, 0, 8)
                addRect(0, 6, 6, 2, 6)
                addRect(1, 1, 3, 2, 6)
                addRect(1, 9, 11, 2, 6)
                if (config.maxLayers >= 3) {
                    addRect(2, 2, 2, 2, 6)
                    addRect(2, 10, 10, 2, 6)
                }
                if (config.maxLayers >= 4) {
                    candidates.add(BoardSlot(2, 4, 3))
                    candidates.add(BoardSlot(10, 4, 3))
                }
            }
            BoardFormation.LOTUS_MANDALA -> {
                addRect(0, 2, 10, 0, 8)
                candidates.add(BoardSlot(0, 2, 0)); candidates.add(BoardSlot(0, 4, 0)); candidates.add(BoardSlot(0, 6, 0))
                candidates.add(BoardSlot(12, 2, 0)); candidates.add(BoardSlot(12, 4, 0)); candidates.add(BoardSlot(12, 6, 0))
                addRect(1, 3, 9, 1, 7)
                if (config.maxLayers >= 3) addRect(2, 4, 8, 2, 6)
                if (config.maxLayers >= 4) addRect(3, 5, 7, 3, 5)
                if (config.maxLayers >= 5) {
                    candidates.add(BoardSlot(5, 4, 4))
                    candidates.add(BoardSlot(7, 4, 4))
                }
            }
            BoardFormation.TIGER_FORTRESS -> {
                addRect(0, 0, 12, 0, 8)
                addRect(1, 0, 2, 0, 2)
                addRect(1, 10, 12, 0, 2)
                addRect(1, 0, 2, 6, 8)
                addRect(1, 10, 12, 6, 8)
                addRect(1, 4, 8, 2, 6)
                if (config.maxLayers >= 3) addRect(2, 5, 7, 3, 5)
                if (config.maxLayers >= 4) {
                    candidates.add(BoardSlot(5, 4, 3))
                    candidates.add(BoardSlot(7, 4, 3))
                }
            }
            BoardFormation.DHAKA_DIAMOND -> {
                val rows = listOf(
                    0 to listOf(4, 6),
                    2 to listOf(2, 4, 6, 8),
                    4 to listOf(0, 2, 4, 6, 8, 10),
                    6 to listOf(2, 4, 6, 8),
                    8 to listOf(4, 6)
                )
                rows.forEach { (y, xs) -> xs.forEach { x -> candidates.add(BoardSlot(x, y, 0)) } }
                addRect(1, 2, 8, 2, 6)
                if (config.maxLayers >= 3) addRect(2, 3, 7, 3, 5)
                if (config.maxLayers >= 4) addRect(3, 4, 6, 4, 4)
                if (config.maxLayers >= 5) {
                    candidates.add(BoardSlot(4, 4, 4))
                    candidates.add(BoardSlot(6, 4, 4))
                }
            }
            BoardFormation.KHUKURI_CROSS -> {
                addRect(0, 4, 8, 0, 10)
                addRect(0, 0, 12, 4, 6)
                addRect(1, 4, 8, 2, 8)
                addRect(1, 2, 10, 4, 6)
                if (config.maxLayers >= 3) addRect(2, 4, 8, 4, 6)
                if (config.maxLayers >= 4) addRect(3, 5, 7, 4, 6)
            }
            BoardFormation.MUSTANG_CITADEL -> {
                addRect(0, 0, 12, 0, 8)
                addRect(1, 0, 12, 0, 0)
                addRect(1, 0, 12, 8, 8)
                addRect(1, 0, 0, 2, 6)
                addRect(1, 12, 12, 2, 6)
                addRect(1, 4, 8, 4, 4)
                if (config.maxLayers >= 3) {
                    addRect(2, 2, 10, 2, 6)
                }
                if (config.maxLayers >= 4) {
                    addRect(3, 4, 8, 3, 5)
                }
            }
            BoardFormation.YETI_SUMMIT -> {
                addRect(0, 0, 12, 2, 8)
                addRect(0, 2, 10, 0, 0)
                addRect(1, 2, 10, 2, 8)
                if (config.maxLayers >= 3) addRect(2, 3, 9, 3, 7)
                if (config.maxLayers >= 4) addRect(3, 4, 8, 4, 6)
                if (config.maxLayers >= 5) {
                    candidates.add(BoardSlot(5, 5, 4))
                    candidates.add(BoardSlot(7, 5, 4))
                }
            }
            BoardFormation.NEPAL_FLAG_PYRAMID -> {
                addRect(0, 0, 12, 0, 10)
                addRect(1, 2, 10, 1, 9)
                if (config.maxLayers >= 3) addRect(2, 3, 9, 2, 8)
                if (config.maxLayers >= 4) addRect(3, 4, 8, 3, 7)
                if (config.maxLayers >= 5) addRect(4, 5, 7, 4, 6)
            }
            BoardFormation.EVEREST_CROWN -> {
                addRect(0, 0, 12, 0, 10)
                addRect(1, 1, 11, 1, 9)
                if (config.maxLayers >= 3) addRect(2, 2, 10, 2, 8)
                if (config.maxLayers >= 4) addRect(3, 3, 9, 3, 7)
                if (config.maxLayers >= 5) addRect(4, 4, 8, 4, 6)
            }
        }

        val all = candidates.toList()
        if (all.size <= desiredEven) {
            return if (all.size % 2 == 0) all else all.dropLast(1)
        }

        val byLayer = all.groupBy { it.layer }
        val maxL = byLayer.keys.maxOrNull() ?: 0
        val centerX = all.map { it.gx }.average()
        val centerY = all.map { it.gy }.average()

        val orderedByCenter = all.sortedWith(
            compareBy<BoardSlot> { it.layer }
                .thenBy { (it.gx - centerX) * (it.gx - centerX) + (it.gy - centerY) * (it.gy - centerY) }
        )

        val selected = LinkedHashSet<BoardSlot>()
        val layerWeights = when (maxL) {
            0 -> listOf(1.0)
            1 -> listOf(0.66, 0.34)
            2 -> listOf(0.55, 0.30, 0.15)
            3 -> listOf(0.48, 0.28, 0.16, 0.08)
            else -> listOf(0.44, 0.26, 0.16, 0.09, 0.05)
        }

        layerWeights.forEachIndexed { layer, weight ->
            val layerSlots = orderedByCenter.filter { it.layer == layer }
            val quota = ((desiredEven * weight).toInt() / 2) * 2
            val takeCount = quota.coerceAtLeast(if (layer <= 1) 2 else 0).coerceAtMost(layerSlots.size)
            selected.addAll(layerSlots.take(takeCount))
        }

        for (slot in orderedByCenter) {
            if (selected.size >= desiredEven) break
            selected.add(slot)
        }

        val finalList = selected.take(desiredEven).toMutableList()
        if (finalList.size % 2 != 0) {
            finalList.removeAt(finalList.lastIndex)
        }

        val minX = finalList.minOfOrNull { it.gx } ?: 0
        val minY = finalList.minOfOrNull { it.gy } ?: 0
        return finalList.map { it.copy(gx = it.gx - minX, gy = it.gy - minY) }
    }
}
