package service

import entity.Card
import entity.Player

/**
 * [Refreshable] implementation that refreshes nothing, but remembers
 * if a refresh method has been called (since last [reset])
 *
 * @constructor Creates a new [TestRefreshable] with the given [rootService]
 *
 * @param rootService The root service to which this service belongs
 */
class TestRefreshable(val rootService: RootService): Refreshable {

    var refreshAfterGameStartCalled: Boolean = false
        private set

    var refreshAfterTurnStartCalled: Boolean = false
        private set

    var refreshAfterTurnEndCalled: Boolean = false
        private set

    var refreshAfterCardPlayedCalled: Boolean = false
        private set

    var refreshAfterCardDrawnCalled: Boolean = false
        private set

    var refreshAfterSuitPromptCalled: Boolean = false
        private set

    var refreshAfterDrawPromptCalled: Boolean = false
        private set

    var refreshAfterSkipPromptCalled: Boolean = false
        private set

    var refreshAfterDrawPenaltyCalled: Boolean = false
        private set

    var refreshAfterSkipPenaltyCalled: Boolean = false
        private set

    var refreshAfterDrawStackShuffledCalled: Boolean = false
        private set

    var refreshAfterGameEndCalled: Boolean = false
        private set

    /**
     * Resets all called properties to false
     */
    fun reset() {
        refreshAfterGameStartCalled = false
        refreshAfterTurnStartCalled = false
        refreshAfterTurnEndCalled = false
        refreshAfterCardPlayedCalled = false
        refreshAfterCardDrawnCalled = false
        refreshAfterSuitPromptCalled = false
        refreshAfterDrawPromptCalled = false
        refreshAfterSkipPromptCalled = false
        refreshAfterDrawPenaltyCalled = false
        refreshAfterSkipPenaltyCalled = false
        refreshAfterDrawStackShuffledCalled = false
        refreshAfterGameEndCalled = false
    }

    override fun refreshAfterGameStart() {
        refreshAfterGameStartCalled = true
    }

    override fun refreshAfterTurnStart() {
        refreshAfterTurnStartCalled = true
    }

    override fun refreshAfterTurnEnd() {
        refreshAfterTurnEndCalled = true

        // End the turn after the refresh (done in the GameScene normally)
        rootService.gameService.endTurn()
    }

    override fun refreshAfterCardPlayed() {
        refreshAfterCardPlayedCalled = true
    }

    override fun refreshAfterCardDrawn(card: Card) {
        refreshAfterCardDrawnCalled = true
    }

    override fun refreshAfterSuitPrompt() {
        refreshAfterSuitPromptCalled = true
    }

    override fun refreshAfterDrawPrompt() {
        refreshAfterDrawPromptCalled = true
    }

    override fun refreshAfterSkipPrompt() {
        refreshAfterSkipPromptCalled = true
    }

    override fun refreshAfterDrawPenalty() {
        refreshAfterDrawPenaltyCalled = true

        // Draw two cards after the refresh (done in the GameScene normally)
        rootService.playerActionService.drawTwoCards()
    }

    override fun refreshAfterSkipPenalty() {
        refreshAfterSkipPenaltyCalled = true

        // Skip the turn after the refresh (done in the GameScene normally)
        rootService.playerActionService.skipTurn()
    }

    override fun refreshAfterDrawStackShuffled() {
        refreshAfterDrawStackShuffledCalled = true
    }

    override fun refreshAfterGameEnd(winner: Player) {
        refreshAfterGameEndCalled = true
    }
}
