package service

import entity.CardSuit
import org.junit.jupiter.api.assertDoesNotThrow
import org.junit.jupiter.api.assertThrows
import tools.aqua.bgw.util.Stack
import kotlin.test.*

/**
 * Class for testing multiple different methods of the [PlayerActionService].
 */
class PlayerActionServiceTest {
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

    /** Test skipping a turn. */
    @Test
    fun testSkipTurn() {
        val game = rootService.currentGame
        checkNotNull(game)

        // Set the game in the correct state to start the test
        game.currentPlayer = 0

        // Test: The player draws two cards without an error
        assertDoesNotThrow { rootService.playerActionService.skipTurn() }

        // Test: The state of the game has changed
        assertEquals(1, game.currentPlayer)
    }

    /** Test skipping a turn with no game active. */
    @Test
    fun testSkipTurnNoGame() {
        // Set the current game of the root service to null
        rootService.currentGame = null

        // Test: No game is currently active
        assertThrows<IllegalStateException> { rootService.playerActionService.skipTurn() }
    }

    /** Test setting a wished suit by playing a jack. */
    @Test
    fun testPlayJack() {
        val game = rootService.currentGame
        checkNotNull(game)

        // Set the game in the correct state to start the test
        game.currentPlayer = 0
        game.playStack = Stack()

        // Test: The wished suit is null
        assertNull(game.wishedSuit)

        // Test: The player wishes a suit without an error
        assertDoesNotThrow { rootService.playerActionService.playJack(CardSuit.SPADES) }

        // Test: The wished suit is set to spades
        assertNotNull(game.wishedSuit)
        assertEquals(CardSuit.SPADES, game.wishedSuit)
    }

    /** Test skipping a turn with no game active. */
    @Test
    fun testPlayJackNoGame() {
        // Set the current game of the root service to null
        rootService.currentGame = null

        // Test: No game is currently active
        assertThrows<IllegalStateException> { rootService.playerActionService.playJack(CardSuit.HEARTS) }
    }

    /** Test playing the last card with no game active. */
    @Test
    fun testPlayLastCardNoGame() {
        // Set the current game of the root service to null
        rootService.currentGame = null

        // Test: No game is currently active
        assertThrows<IllegalStateException> { rootService.playerActionService.playLastCard() }
    }
}