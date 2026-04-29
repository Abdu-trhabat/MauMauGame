package entity

/**
 * Represents a card in a deck of cards.
 *
 * @constructor Creates a card with the given suit and value.
 *
 * @param suit The [CardSuit] of the card
 * @param value The [CardValue] of the card
 *
 * @property suit The [CardSuit] of the card
 * @property value The [CardValue] of the card
 */
class Card(val suit: CardSuit, val value: CardValue) {
    /**
     * Returns a string representation of the card.
     *
     * @return The string representation of the card
     */
    override fun toString() = "$suit $value"

    /**
     * Checks if the given card is equal to this card.
     *
     * @param other The card to compare to
     * @return True if the cards are equal, false otherwise
     */
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Card) return false

        if (suit != other.suit) return false
        if (value != other.value) return false

        return true
    }

    /**
     * Returns the hash code of the card.
     *
     * @return The hash code of the card
     */
    override fun hashCode(): Int {
        var result = suit.hashCode()
        result = 31 * result + value.hashCode()
        return result
    }
}
