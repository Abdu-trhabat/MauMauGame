package service

import entity.Card
import entity.CardSuit
import entity.CardValue

/**
 * This service provides functionality related to player actions, such as playing a card,
 * drawing a card, skipping a turn, and drawing two cards.
 *
 * @constructor Creates a new PlayerActionService instance.
 *
 * @param rootService The [RootService] that manages the game state.
 */
class PlayerActionService(private val rootService: RootService) : AbstractRefreshingService() {
    /**
     *  Plays the given card from the current player's hand.
     *
     *  @param card The card to be played
     *  @throws IllegalStateException if no game is currently active
     *  @throws IllegalArgumentException if the card is not valid
     */
    fun playCard(card: Card) {
        // Get current game and check if it is running
        val game = rootService.currentGame
        // Check if the game is running
        checkNotNull(game) { "No game is currently active" }

        // Check if the card is valid
        val cardValid = isCardValid(card)
        // Throw exception if the card is not valid
        require(cardValid) { "Card is not valid" }

        // Check if the card is a seven and set the next player to draw two cards if so
        if (card.value == CardValue.SEVEN) game.nextMustDraw = true

        // Check if the card is an eight and set the next player to be skipped if so
        if (card.value == CardValue.EIGHT) game.nextIsSkipped = true

        // Remove the card from the current player's hand and push it to the play stack
        game.players[game.currentPlayer].hand.remove(card)
        game.playStack.push(card)

        // Trigger refresh to tell the GUI that a card has been played
        onAllRefreshables {
            refreshAfterCardPlayed()
        }

        // Check if the current player is playing their last card
        if (game.players[game.currentPlayer].hand.isEmpty()) {
            playLastCard()
            return
        }

        // Reset the wished suit in all cases
        game.wishedSuit = null

        // Check if the card is a jack and prompt the player to choose a suit if so
        if (card.value == CardValue.JACK) {
            // Trigger refresh to tell the GUI that the player should see an overlay to wish a suit
            onAllRefreshables {
                refreshAfterSuitPrompt()
            }
            return
        }

        // Trigger refresh to tell the GUI that the turn has ended and start a delay before the next turn
        onAllRefreshables {
            refreshAfterTurnEnd()
        }
    }

    /**
     * Checks if the given card is valid to be played on the current top card of the play stack.
     *
     * @param card The card to be checked
     * @return True if the card is valid, false otherwise
     * @throws IllegalStateException if no game is currently active
     */
    fun isCardValid(card: Card): Boolean {
        // Get current game and check if it is running
        val game = rootService.currentGame
        // Check if the game is running
        checkNotNull(game) { "Game has to be running" }

        // Get the top card of the play stack
        val topCard = game.playStack.peek()

        return when {
            // If the card is a jack, it is always valid except if the top card is also a jack
            card.value == CardValue.JACK -> topCard.value != CardValue.JACK
            // If the value is not a jack, the card has to match the value of the top card
            card.value == topCard.value -> true
            // If a suit has been wished, the card has to match the wished suit
            game.wishedSuit != null -> card.suit == game.wishedSuit
            // If no suit has been wished, the card has to match the suit of the top card
            else -> card.suit == topCard.suit
        }
    }

    /**
     * Sets the wished suit of the current player to the given suit.
     *
     * @param suit The suit that the player wishes
     * @throws IllegalStateException if no game is currently active
     */
    fun playJack(suit: CardSuit) {
        // Get current game and check if it is running
        val game = rootService.currentGame
        // Check if the game is running
        checkNotNull(game) { "No game is currently active" }

        // Set the wished suit of the game
        game.wishedSuit = suit

        // Trigger refresh to tell the GUI that the turn has ended and start a delay before the next turn
        onAllRefreshables {
            refreshAfterTurnEnd()
        }
    }

    /**
     * Plays the last card of the current player and ends the game.
     *
     * @throws IllegalStateException if no game is currently active
     */
    fun playLastCard() {
        // Get current game and check if it is running
        val game = rootService.currentGame
        // Check if the game is running
        checkNotNull(game) { "No game is currently active" }

        // Trigger refresh to tell the GUI that the game has ended
        onAllRefreshables {
            refreshAfterGameEnd(game.players[game.currentPlayer])
        }

        // Reset the current game to null to end the game and disable further actions
        rootService.currentGame = null
    }

    /**
     * Draws two cards from the draw stack and adds them to the current player's hand.
     *
     * @throws IllegalStateException if no game is currently active
     */
    fun drawTwoCards() {
        // Get current game and check if it is running
        val game = rootService.currentGame
        // Check if the game is running
        checkNotNull(game) { "No game is currently active" }

        // Draw two cards from the draw stack and add them to the current player's hand
        repeat(2) {
            // Only draw a card if the draw stack is not empty
            if (game.drawStack.isNotEmpty()) {
                // Get the top card of the draw stack and add it to the current player's hand
                val drawnCard = game.drawStack.pop()
                game.players[game.currentPlayer].hand.add(drawnCard)

                // Trigger refresh to tell the GUI that a card has been drawn
                onAllRefreshables {
                    refreshAfterCardDrawn(drawnCard)
                }
            }
        }

        // Trigger refresh to tell the GUI that the draw cards overlay should be hidden
        // and the player should be allowed to play a card
        onAllRefreshables {
            refreshAfterDrawPrompt()
        }
    }

    /**
     * Skips the turn of the current player by showing a skip overlay.
     *
     * @throws IllegalStateException if no game is currently active
     */
    fun skipTurn() {
        // Get current game and check if it is running
        val game = rootService.currentGame
        // Check if the game is running
        checkNotNull(game) { "No game is currently active" }

        onAllRefreshables {
            // Trigger refresh to tell the GUI that the player should see a skip overlay for 1s
            refreshAfterSkipPrompt()
            // Trigger refresh to tell the GUI that the turn has ended and start a delay before the next turn
            refreshAfterTurnEnd()
        }
    }

    /**
     * Draws a card from the draw stack and adds it to the current player's hand.
     *
     * @throws IllegalStateException if no game is currently active
     */
    fun drawCard() {
        // Get current game and check if it is running
        val game = rootService.currentGame
        // Check if the game is running
        checkNotNull(game) { "No game is currently active" }

        // Only draw a card if the draw stack is not empty
        if (game.drawStack.isNotEmpty()) {
            // Get the top card of the draw stack and add it to the current player's hand
            val drawnCard = game.drawStack.pop()
            game.players[game.currentPlayer].hand.add(drawnCard)

            // Trigger refresh to tell the GUI that a card has been drawn and the turn can be ended
            onAllRefreshables {
                refreshAfterCardDrawn(drawnCard)
                refreshAfterTurnEnd()
            }

            // If the draw stack is empty, it wasn't refilled and the turn can be ended
            // This indicates that the player has to play a card or be skipped otherwise
        } else {
            // If the player has no card to play, the turn will be ended
            if (game.players[game.currentPlayer].hand.none { isCardValid(it) }) {
                onAllRefreshables {
                    refreshAfterTurnEnd()
                }
            }

            // Otherwise the player will not be able to draw a card but instead has to play a card from his hand
            return
        }
    }
}