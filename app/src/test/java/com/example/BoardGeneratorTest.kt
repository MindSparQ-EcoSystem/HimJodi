package com.example

import com.example.game.BoardGenerator
import com.example.game.StageCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BoardGeneratorTest {

    @Test
    fun allHundredStagesGenerateValidSolvableBoardsWithProgressiveMysteryTiles() {
        assertEquals(100, StageCatalog.allStages.size)
        for (stageNumber in 1..100) {
            val config = StageCatalog.getStage(stageNumber)
            val board = BoardGenerator.generateStageBoard(config)

            assertTrue("Stage $stageNumber must have >= 12 tiles", board.size >= 12)
            assertEquals("Stage $stageNumber must have an even tile count", 0, board.size % 2)

            // Every tile type must appear an even number of times
            val countsByType = board.groupingBy { it.type }.eachCount()
            countsByType.forEach { (type, count) ->
                assertEquals(
                    "Stage $stageNumber tile $type must have even occurrences",
                    0,
                    count % 2
                )
            }

            // Stages 1-2 have 0 covered tiles; Stages 3..100 progressively introduce covered mystery tiles
            val coveredCount = board.count { it.covered }
            if (stageNumber <= 2) {
                assertEquals("Stage $stageNumber should start uncovered", 0, coveredCount)
            } else {
                assertTrue("Stage $stageNumber should include covered mystery tiles", coveredCount > 0)
            }

            // At least one immediately playable pair exists
            val hint = BoardGenerator.findHintPair(board)
            assertNotNull("Stage $stageNumber must start with a playable pair", hint)
        }
    }

    @Test
    fun smartShufflePreservesTrayPartnersAndPlayableMoves() {
        val config = StageCatalog.getStage(50)
        val board = BoardGenerator.generateStageBoard(config)
        val free = BoardGenerator.findFreeTiles(board)
        assertTrue(free.isNotEmpty())

        // Simulate putting one tile in the top 4-slot tray
        val trayTile = free.first()
        val withTray = board.map { if (it.id == trayTile.id) it.copy(inTray = true) else it }
        val trayList = withTray.filter { it.inTray }

        val shuffled = BoardGenerator.smartShuffle(withTray, trayList, seed = 42L)
        assertEquals(board.size, shuffled.size)
        val smartHints = BoardGenerator.findSmartHintTiles(shuffled, shuffled.filter { it.inTray })
        assertTrue("Smart shuffle must guarantee a valid move for tray or board", smartHints.isNotEmpty())
    }
}
