package service

import entity.Card
import entity.CardSuit
import entity.CardValue
import org.junit.jupiter.api.assertDoesNotThrow
import org.junit.jupiter.api.assertThrows
import tools.aqua.bgw.util.Stack
import kotlin.test.*

/**
 * Class for testing the [PlayerActionService.drawCard] and [PlayerActionService.drawTwoCards]
 * methods of the [PlayerActionService].
 */
class DrawCardTest {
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

    /** Test drawing a card from a non-empty draw stack. */
    @Test
    fun testDrawCard() {
        val game = rootService.currentGame
        checkNotNull(game)

        // Set the game in the correct state to start the test
        game.currentPlayer = 0
        game.drawStack = Stack<Card>().apply { push(Card(CardSuit.HEARTS, CardValue.NINE)) }

        // Test: The default state of the game is correct
        assertEquals(DEFAULT_HAND_SIZE, game.players[0].hand.size)
        assertTrue(game.drawStack.isNotEmpty())

        // Test: The player draws a card without an error
        assertDoesNotThrow { rootService.playerActionService.drawCard() }

        // Test: The state of the game has changed
        assertEquals(1, game.currentPlayer)
        assertEquals(DEFAULT_HAND_SIZE + 1, game.players[0].hand.size)
        assertTrue(game.drawStack.isEmpty())
        assertEquals(Card(CardSuit.HEARTS, CardValue.NINE), game.players[0].hand.last())
    }

    /** Test drawing a card from an empty draw stack and being able to play regardless. */
    @Test
    fun testDrawCardEmptyPlay() {
        val game = rootService.currentGame
        checkNotNull(game)

        // Set the game in the correct state to start the test
        game.currentPlayer = 0
        game.drawStack = Stack()
        game.playStack = Stack<Card>().apply { push(Card(CardSuit.HEARTS, CardValue.NINE)) }
        game.players[0].hand = mutableListOf(Card(CardSuit.HEARTS, CardValue.TEN))

        // Test: The default state of the game is correct
        assertEquals(1, game.players[0].hand.size)
        assertTrue(game.drawStack.isEmpty())

        // Test: The player draws a card without an error
        assertDoesNotThrow { rootService.playerActionService.drawCard() }

        // Test: The state of the game has changed (player stays the same)
        assertEquals(0, game.currentPlayer)
        assertEquals(1, game.players[0].hand.size)
        assertTrue(game.drawStack.isEmpty())
    }

    /** Test drawing a card from an empty draw stack and not being able to play. */
    @Test
    fun testDrawCardEmptySkip() {
        val game = rootService.currentGame
        checkNotNull(game)

        // Set the game in the correct state to start the test
        game.currentPlayer = 0
        game.drawStack = Stack()
        game.playStack = Stack<Card>().apply { push(Card(CardSuit.HEARTS, CardValue.NINE)) }
        game.players[0].hand = mutableListOf(Card(CardSuit.SPADES, CardValue.TEN))

        // Test: The default state of the game is correct
        assertEquals(1, game.players[0].hand.size)
        assertTrue(game.drawStack.isEmpty())

        // Test: The player draws a card without an error
        assertDoesNotThrow { rootService.playerActionService.drawCard() }

        // Test: The state of the game has changed (player gets skipped)
        assertEquals(1, game.currentPlayer)
        assertEquals(1, game.players[0].hand.size)
        assertTrue(game.drawStack.isEmpty())
    }

    /** Test drawing two cards from a non-empty draw stack. */
    @Test
    fun testDrawTwoCards() {
        val game = rootService.currentGame
        checkNotNull(game)

        // Set the game in the correct state to start the test
        game.currentPlayer = 0
        game.drawStack = Stack<Card>().apply {
            push(Card(CardSuit.HEARTS, CardValue.NINE))
            push(Card(CardSuit.HEARTS, CardValue.TEN))
        }

        // Test: The default state of the game is correct
        assertEquals(DEFAULT_HAND_SIZE, game.players[0].hand.size)
        assertTrue(game.drawStack.isNotEmpty())

        // Test: The player draws two cards without an error
        assertDoesNotThrow { rootService.playerActionService.drawTwoCards() }

        // Test: The state of the game has changed
        assertEquals(0, game.currentPlayer)
        assertTrue(game.drawStack.isEmpty())
        assertEquals(DEFAULT_HAND_SIZE + 2, game.players[0].hand.size)
        assertEquals(Card(CardSuit.HEARTS, CardValue.TEN), game.players[0].hand[5])
        assertEquals(Card(CardSuit.HEARTS, CardValue.NINE), game.players[0].hand[6])
    }

    /** Test drawing two cards from a draw stack with one card. */
    @Test
    fun testDrawTwoCardsOneCard() {
        val game = rootService.currentGame
        checkNotNull(game)

        // Set the game in the correct state to start the test
        game.currentPlayer = 0
        game.drawStack = Stack<Card>().apply { push(Card(CardSuit.HEARTS, CardValue.NINE)) }

        // Test: The default state of the game is correct
        assertEquals(DEFAULT_HAND_SIZE, game.players[0].hand.size)
        assertTrue(game.drawStack.isNotEmpty())

        // Test: The player draws two cards without an error
        assertDoesNotThrow { rootService.playerActionService.drawTwoCards() }

        // Test: The state of the game has changed
        assertEquals(0, game.currentPlayer)
        assertTrue(game.drawStack.isEmpty())
        assertEquals(DEFAULT_HAND_SIZE + 1, game.players[0].hand.size)
        assertEquals(Card(CardSuit.HEARTS, CardValue.NINE), game.players[0].hand[5])
    }

    /** Test drawing two cards from an empty draw stack. */
    @Test
    fun testDrawTwoCardsEmpty() {
        val game = rootService.currentGame
        checkNotNull(game)

        // Set the game in the correct state to start the test
        game.currentPlayer = 0
        game.drawStack = Stack()

        // Test: The default state of the game is correct
        assertEquals(DEFAULT_HAND_SIZE, game.players[0].hand.size)
        assertTrue(game.drawStack.isEmpty())

        // Test: The player draws two cards without an error
        assertDoesNotThrow { rootService.playerActionService.drawTwoCards() }

        // Test: The state of the game has changed
        assertEquals(0, game.currentPlayer)
        assertTrue(game.drawStack.isEmpty())
        assertEquals(DEFAULT_HAND_SIZE, game.players[0].hand.size)
    }

    /** Test drawing a card if no game is currently active. */
    @Test
    fun testDrawCardNoGame() {
        // Set the current game of the root service to null
        rootService.currentGame = null

        // Test: No game is currently active
        assertThrows<IllegalStateException> { rootService.playerActionService.drawCard() }
    }

    /** Test drawing two cards if no game is currently active. */
    @Test
    fun testDrawTwoCardsNoGame() {
        // Set the current game of the root service to null
        rootService.currentGame = null

        // Test: No game is currently active
        assertThrows<IllegalStateException> { rootService.playerActionService.drawTwoCards() }
    }

    /** Static hand card size for each player. */
    companion object {
        /** Default hand size for each player. */
        private const val DEFAULT_HAND_SIZE = 5
    }
}