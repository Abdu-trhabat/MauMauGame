package entity

import tools.aqua.bgw.util.Stack

/**
 * Represents a MauMau game.
 *
 * @constructor Creates a MauMau game with the given players.
 *
 * @param players The players of the game
 *
 * @property players The players of the game
 */
class MauMauGame(val players: MutableList<Player>) {
    /** Index of the current player */
    var currentPlayer: Int = 0

    /** The stack of cards that can be drawn */
    var drawStack: Stack<Card> = Stack()
    /** The stack of cards that have been played */
    var playStack: Stack<Card> = Stack()

    /** The suit that the next player must play */
    var wishedSuit: CardSuit? = null
    /** Whether the next player must draw two cards */
    var nextMustDraw: Boolean = false
    /** Whether the next player is skipped */
    var nextIsSkipped: Boolean = false
}