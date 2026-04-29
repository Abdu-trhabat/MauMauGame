package entity

/**
 * Represents a player in a MauMau game.
 *
 * @constructor Creates a player with the given name.
 *
 * @param name The name of the player
 *
 * @property name The name of the player
 */
class Player(val name: String) {
    /** The hand of [Card]s of the player */
    var hand: MutableList<Card> = mutableListOf()
}
