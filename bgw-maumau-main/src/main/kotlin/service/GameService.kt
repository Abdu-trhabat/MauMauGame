package service

import entity.*
import tools.aqua.bgw.util.Stack

/**
 * This service class is responsible for modifying the game entities and player actions.
 *
 * @constructor Creates a new GameService instance.
 *
 * @param rootService The [RootService] that manages the game state.
 */
class GameService(private val rootService: RootService) : AbstractRefreshingService() {

    /**
     * Starts a new game with the given players.
     *
     * @param players List of all player names to participate in the game
     */
    fun startNewGame(players: List<String>) {
        // Create players by mapping the player names to player objects
        val playerList = players.map { Player(it) }

        // Create game with the created player list
        val game = MauMauGame(playerList.toMutableList())

        // Create draw stack consisting of all possible 32 cards
        val drawStack = createDrawStack()

        // Separate top card from the draw stack
        val topCard = drawStack.pop()

        // Set the draw stack and play stack of the game
        game.drawStack = drawStack
        game.playStack.push(topCard)

        // Deal five cards to each player by iterating over the player list
        playerList.forEach { player ->
            repeat(5) {
                player.hand.add(drawStack.pop())
            }
        }

        // Set the current game of the root service to the created game
        rootService.currentGame = game

        // Trigger refresh to tell the GUI that a new game has started
        onAllRefreshables {
            refreshAfterGameStart()
        }

        // Start the first turn of the game automatically
        startTurn()
    }

    /**
     * Starts the turn of the current player.
     *
     * @throws IllegalStateException if no game is currently active
     */
    fun startTurn() {
        // Get the current game from the root service
        val game = rootService.currentGame
        // Check if a game is currently running
        checkNotNull(game) { "No game is currently active" }

        // Trigger refresh to tell the GUI that a turn has started
        onAllRefreshables {
            refreshAfterTurnStart()
        }

        // Check if the current player needs to be skipped
        if (game.nextIsSkipped) {
            // Reset the skip attribute
            game.nextIsSkipped = false

            // Trigger refresh to tell the GUI that the player should see a skip overlay
            onAllRefreshables {
                refreshAfterSkipPenalty()
            }

            return
        }

        // Check if the current player needs to draw cards
        if (game.nextMustDraw) {
            // Reset the draw attribute
            game.nextMustDraw = false

            // Trigger refresh to tell the GUI that the player should see a draw to cards overlay
            onAllRefreshables {
                refreshAfterDrawPenalty()
            }
        }
    }

    /**
     *  Ends the turn of the current player and starts the turn of the next player.
     *
     *  @throws IllegalStateException if no game is currently active
     */
    fun endTurn() {
        // Get the current game from the root service
        val game = rootService.currentGame
        // Check if a game is currently running
        checkNotNull(game) { "No game is currently active" }

        // Try refilling the draw stack after a turn if the previous turn made it necessary (less than two cards left)
        refillDrawStack()

        // Increment the current player index by one and wrap around if necessary
        game.currentPlayer = (game.currentPlayer + 1) % game.players.size

        // Start the turn of the next player automatically
        startTurn()
    }



    /**
     * Creates a new shuffled draw stack with all possible cards of a short deck (32 cards).
     *
     * @return The new draw stack
     */
    fun createDrawStack(): Stack<Card> {
        // Create an empty stack
        val drawStack = Stack<Card>()

        // Iterate over all possible card values of a short deck
        for (value in CardValue.shortDeck()) {
            // For each card value, iterate over all possible suits and add them to the draw stack
            for (suit in CardSuit.entries) {
                // Add the card to the draw stack
                drawStack.push(Card(suit, value))
            }
        }

        // Shuffle the draw stack
        drawStack.shuffle()

        // Return the shuffled draw stack
        return drawStack
    }

    /**
     * Refills the draw stack with cards from the play stack, if the draw stack has fewer than two cards.
     * The top card of the play stack is kept while the rest of the play stack is shuffled and added to the draw stack.
     *
     * @throws IllegalStateException if no game is currently active
     */
    fun refillDrawStack() {
        // Get current game and check if it is running
        val game = rootService.currentGame
        checkNotNull(game) { "No game is currently active" }

        // Return if the draw stack still has two or more cards (no need to refill)
        if (game.drawStack.size >= 2) return

        // Return if the play stack has fewer than two cards (no cards to refill from)
        if (game.playStack.size <= 1) return

        // Separate top card and rest of the play stack
        val topCard = game.playStack.pop()
        val rest = game.playStack.popAll(game.playStack.size)

        // Create a new draw stack with only the top card inside
        game.playStack = Stack()
        game.playStack.push(topCard)

        // Add the rest of the play stack to the draw stack
        game.drawStack.pushAll(rest)

        // Shuffle the draw stack
        game.drawStack.shuffle()

        // Notify all Refreshables that the draw stack has been shuffled
        onAllRefreshables {
            refreshAfterDrawStackShuffled()
        }
    }
}