package entity

import java.util.*

/**
 * Enum to distinguish between the 13 possible values in a french-suited card game:
 * 2-10, Jack, Queen, King, and Ace.
 *
 * The values are ordered according to their most common ordering:
 * 2 < 3 < ... < 10 < Jack < Queen < King < Ace
 */
enum class CardValue {
    TWO,
    THREE,
    FOUR,
    FIVE,
    SIX,
    SEVEN,
    EIGHT,
    NINE,
    TEN,
    JACK,
    QUEEN,
    KING,
    ACE,
    ;

    /**
     * provide a single character to represent this value.
     *
     * @return A single number or letter representing the value
     */
    override fun toString() =
        when (this) {
            TWO -> "2"
            THREE -> "3"
            FOUR -> "4"
            FIVE -> "5"
            SIX -> "6"
            SEVEN -> "7"
            EIGHT -> "8"
            NINE -> "9"
            TEN -> "10"
            JACK -> "J"
            QUEEN -> "Q"
            KING -> "K"
            ACE -> "A"
        }

    /**
     * Provides utility functions for working with [CardValue].
     */
    companion object {
        /**
         * A set of values for a reduced set of 4x8 = 32 cards (starting with the 7).
         *
         * @return A Set of [CardValue]s representing the values of a deck with 32 cards starting at 7
         */
        fun shortDeck(): Set<CardValue> {
            return EnumSet.of(SEVEN, EIGHT, NINE, TEN, JACK, QUEEN, KING, ACE)
        }

    }


}