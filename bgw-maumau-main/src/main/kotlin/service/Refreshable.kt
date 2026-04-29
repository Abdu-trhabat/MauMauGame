package service

import entity.Card
import entity.Player

/**
 * This interface provides a mechanism for the service layer classes to communicate
 * (usually to the GUI classes) that certain changes have been made to the entity
 * layer, so that the user interface can be updated accordingly.
 *
 * Default (empty) implementations are provided for all methods, so that implementing
 * GUI classes only need to react to events relevant to them.
 *
 * @see AbstractRefreshingService
 */
interface Refreshable {
    /** Refreshes the GUI after a new game has been started. */
    fun refreshAfterGameStart() {}

    /** Refreshes the GUI after a new turn has been started. */
    fun refreshAfterTurnStart() {}

    /** Refreshes the GUI after a turn has ended. */
    fun refreshAfterTurnEnd() {}

    /** Refreshes the GUI after a card has been played. */
    fun refreshAfterCardPlayed() {}

    /**
     * Refreshes the GUI after a card has been drawn.
     *
     * @param card The [Card] that has been drawn
     */
    fun refreshAfterCardDrawn(card: Card) {}

    /** Refreshes the GUI after a player plays a jack. */
    fun refreshAfterSuitPrompt() {}

    /** Refreshes the GUI after a player needs to draw two cards. */
    fun refreshAfterDrawPrompt() {}

    /** Refreshes the GUI after a player needs to skip their turn. */
    fun refreshAfterSkipPrompt() {}

    /** Refreshes the GUI after a player has drawn two cards. */
    fun refreshAfterDrawPenalty() {}

    /** Refreshes the GUI after a player was skipped. */
    fun refreshAfterSkipPenalty() {}

    /** Refreshes the GUI after the draw stack has been refilled and shuffled. */
    fun refreshAfterDrawStackShuffled() {}

    /**
     * Refreshes the GUI after the game has ended.
     *
     * @param winner The [Player] who has won the game
     */
    fun refreshAfterGameEnd(winner : Player) {}

    /** Refreshes the GUI after the game has been restarted. */
    fun refreshAfterGameRestart() {}
}