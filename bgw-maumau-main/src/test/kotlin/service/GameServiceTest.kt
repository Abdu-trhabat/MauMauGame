package service

import entity.Card
import entity.CardSuit
import entity.CardValue
import org.junit.jupiter.api.assertDoesNotThrow
import org.junit.jupiter.api.assertThrows
import tools.aqua.bgw.util.Stack
import kotlin.test.*

/**
 * Class for testing multiple different methods of the [GameService].
 */
class GameServiceTest {
    /** The [RootService] used for testing. Will be initialized before each test. */
    private lateinit var rootService: RootService
    /** The [TestRefreshable] used for testing. Will be initialized before each test. */
    private lateinit var testRefreshable : TestRefreshable

    /**
     * Sets up a new game before each test with [TestRefreshable]s attached to a newly created [RootService].
     * Starts a new game before each test with three players (Alice, Bob, Charlie) and 5 cards each.
     */
    @BeforeTest
    fun setUp() {
        rootService = RootService()
        testRefreshable = TestRefreshable(rootService)
        rootService.addRefreshable(testRefreshable)
        rootService.gameService.startNewGame(listOf("Alice", "Bob", "Charlie"))
    }

    /** Test starting a turn by ending a previous turn. */
    @Test
    fun testStartAndEndTurn() {
        val game = rootService.currentGame
        checkNotNull(game)

        // Set the game in the correct state to start the test
        game.currentPlayer = 0
        game.nextIsSkipped = false
        game.nextMustDraw = false

        // Test: Calling endTurn will also call startTurn
        assertDoesNotThrow { rootService.gameService.endTurn() }

        // Test: The state of the game has changed
        assertTrue(testRefreshable.refreshAfterTurnStartCalled)
        assertEquals(1, game.currentPlayer)
        assertFalse(game.nextIsSkipped)
        assertFalse(game.nextMustDraw)
    }

    /** Test starting a turn by ending a previous turn with a skip turn penalty. */
    @Test
    fun testStartAndEndTurnMustSkip() {
        val game = rootService.currentGame
        checkNotNull(game)

        // Set the game in the correct state to start the test
        game.currentPlayer = 0
        game.nextIsSkipped = true
        game.nextMustDraw = false

        // Test: Calling endTurn will also call startTurn
        assertDoesNotThrow { rootService.gameService.endTurn() }

        // Test: The state of the game has changed
        assertTrue(testRefreshable.refreshAfterTurnStartCalled)
        assertTrue(testRefreshable.refreshAfterSkipPenaltyCalled)
        assertEquals(2, game.currentPlayer)
        assertFalse(game.nextIsSkipped)
        assertFalse(game.nextMustDraw)
    }

    /** Test starting a turn by ending a previous turn with a must draw penalty. */
    @Test
    fun testStartAndEndTurnMustDraw() {
        val game = rootService.currentGame
        checkNotNull(game)

        // Set the game in the correct state to start the test
        game.currentPlayer = 0
        game.nextIsSkipped = false
        game.nextMustDraw = true

        // Test: The state of the game is correct
        assertEquals(DEFAULT_HAND_SIZE, game.players[1].hand.size)

        // Test: Calling endTurn will also call startTurn
        assertDoesNotThrow { rootService.gameService.endTurn() }

        // Test: The state of the game has changed
        assertTrue(testRefreshable.refreshAfterTurnStartCalled)
        assertTrue(testRefreshable.refreshAfterDrawPenaltyCalled)
        assertEquals(1, game.currentPlayer)
        assertEquals(DEFAULT_HAND_SIZE + 2, game.players[1].hand.size)
        assertFalse(game.nextIsSkipped)
        assertFalse(game.nextMustDraw)
    }

    /** Test creating a game with players. */
    @Test
    fun testStartNewGame() {
        val game = rootService.currentGame
        checkNotNull(game)

        // Test: The game has been created with the correct players
        assertEquals(3, game.players.size)
        assertEquals("Alice", game.players[0].name)
        assertEquals("Bob", game.players[1].name)
        assertEquals("Charlie", game.players[2].name)
    }

    /** Test starting a turn with no game active. */
    @Test
    fun testStartTurnNoGame() {
        // Set the current game of the root service to null
        rootService.currentGame = null

        // Test: No game is currently active
        assertThrows<IllegalStateException> { rootService.gameService.startTurn() }
    }

    /** Test ending a turn with no game active. */
    @Test
    fun testEndTurnNoGame() {
        // Set the current game of the root service to null
        rootService.currentGame = null

        // Test: No game is currently active
        assertThrows<IllegalStateException> { rootService.gameService.endTurn() }
    }

    /** Test refilling the draw stack with more than two cards in the play stack. */
    @Test
    fun testRefillDrawStackValid() {
        val game = rootService.currentGame
        checkNotNull(game)

        // Set the game in the correct state to start the test
        game.currentPlayer = 0
        game.playStack = Stack<Card>().apply {
            push(Card(CardSuit.HEARTS, CardValue.NINE))
            push(Card(CardSuit.HEARTS, CardValue.TEN))
            push(Card(CardSuit.HEARTS, CardValue.QUEEN))
        }
        game.drawStack = Stack()

        // Test: The state of the game is correct
        assertEquals(Card(CardSuit.HEARTS, CardValue.QUEEN), game.playStack.peek())
        assertEquals(0, game.drawStack.size)

        // Test: The draw stack is refilled without an error
        assertDoesNotThrow { rootService.gameService.refillDrawStack() }

        // Test: The state of the game has changed
        assertEquals(0, game.currentPlayer)
        assertEquals(2, game.drawStack.size)
        assertEquals(Card(CardSuit.HEARTS, CardValue.QUEEN), game.playStack.peek())

        val cardsInDrawStack = game.drawStack.clear()
        assertContains(cardsInDrawStack, Card(CardSuit.HEARTS, CardValue.NINE))
        assertContains(cardsInDrawStack, Card(CardSuit.HEARTS, CardValue.TEN))
    }

    /** Test refilling the draw stack with less than two cards in the play stack. */
    @Test
    fun testRefillDrawStackInvalid() {
        val game = rootService.currentGame
        checkNotNull(game)

        // Set the game in the correct state to start the test
        game.currentPlayer = 0
        game.playStack = Stack<Card>().apply {
            push(Card(CardSuit.HEARTS, CardValue.NINE))
        }
        game.drawStack = Stack()

        // Test: The state of the game is correct
        assertEquals(Card(CardSuit.HEARTS, CardValue.NINE), game.playStack.peek())
        assertEquals(0, game.drawStack.size)

        // Test: The refill method may still be executed without an error
        assertDoesNotThrow { rootService.gameService.refillDrawStack() }

        // Test: The state of the game has not changed
        assertEquals(0, game.currentPlayer)
        assertEquals(0, game.drawStack.size)
        assertEquals(Card(CardSuit.HEARTS, CardValue.NINE), game.playStack.peek())
    }

    /** Test refilling the draw stack with no game active. */
    @Test
    fun testRefillDrawStackNoGame() {
        // Set the current game of the root service to null
        rootService.currentGame = null

        // Test: No game is currently active
        assertThrows<IllegalStateException> { rootService.gameService.refillDrawStack() }
    }

    /** Static hand card size for each player. */
    companion object {
        /** Default hand size for each player. */
        private const val DEFAULT_HAND_SIZE = 5
    }
}