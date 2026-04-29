package entity

/**
 * Enum to distinguish between the four possible suits in a french-suited card game:
 * clubs, spades, hearts, or diamonds
 */
enum class CardSuit {
    CLUBS,
    SPADES,
    HEARTS,
    DIAMONDS,
    ;

    /**
     * Provide a single character to represent this suit.
     *
     * @return The name representing this suit
     */
    override fun toString() = when (this) {
        CLUBS -> "Kreuz"
        SPADES -> "Pik"
        HEARTS -> "Herz"
        DIAMONDS -> "Karo"
    }


}