package service

import entity.Card
import entity.CardSuit
import entity.CardValue
import org.junit.jupiter.api.assertDoesNotThrow
import org.junit.jupiter.api.assertThrows
import tools.aqua.bgw.util.Stack
import kotlin.test.*

/**
 * Class for testing the [PlayerActionService.playCard] method of the [PlayerActionService].
 */
class PlayCardTest {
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

    /** Tests playing a completely wrong card (illegal move). */
    @Test
    fun testPlayCardWrong() {
        val game = rootService.currentGame
        checkNotNull(game)

        // Set the game in the correct state to start the test
        game.currentPlayer = 0
        game.playStack = Stack<Card>().apply { push(Card(CardSuit.HEARTS, CardValue.NINE)) }
        game.players[0].hand.add(Card(CardSuit.SPADES, CardValue.TEN))

        // Test: There is no suit wished that could interfere with the test
        assertNull(game.wishedSuit)

        // Test: A ten of spades cannot be played on a nine of hearts
        assertThrows<IllegalArgumentException> { rootService.playerActionService.playCard(game.players[0].hand.last()) }

        // Test: The game state has not changed
        assertEquals(1, game.playStack.size)
        assertEquals(DEFAULT_HAND_SIZE + 1, game.players[0].hand.size)
        assertEquals(0, game.currentPlayer)
    }

    /** Tests that playing a jack on a jack throws an error and is not allowed (illegal move). */
    @Test
    fun testPlayCardJackOnJack() {
        val game = rootService.currentGame
        checkNotNull(game)

        // Set the game in the correct state to start the test
        game.currentPlayer = 0
        game.playStack = Stack<Card>().apply { push(Card(CardSuit.SPADES, CardValue.JACK)) }
        game.players[0].hand = mutableListOf(Card(CardSuit.HEARTS, CardValue.JACK))

        // Test: A jack cannot be played on a jack
        assertThrows<IllegalArgumentException> {
            rootService.playerActionService.playCard(game.players[0].hand.first())
        }

        // Test: The game state has not changed
        assertEquals(1, game.playStack.size)
        assertEquals(1, game.players[0].hand.size)
        assertEquals(0, game.currentPlayer)
    }

    /** Tests that playing a jack on a valid card leads to the player wishing a suit (legal move). */
    @Test
    fun testPlayCardJackOnAll() {
        val game = rootService.currentGame
        checkNotNull(game)

        // Set the game in the correct state to start the test
        game.currentPlayer = 0
        game.playStack = Stack<Card>().apply { push(Card(CardSuit.SPADES, CardValue.QUEEN)) }
        game.players[0].hand.add(Card(CardSuit.HEARTS, CardValue.JACK))

        // Test: A jack of hearts can be played on a queen of spades
        assertDoesNotThrow { rootService.playerActionService.playCard(game.players[0].hand.last()) }

        // Test: The player is forced to wish a suit
        assertTrue(testRefreshable.refreshAfterSuitPromptCalled)

        // Test: The game state has changed correctly and the player must wish a suit
        assertEquals(2, game.playStack.size)
        assertEquals(DEFAULT_HAND_SIZE, game.players[0].hand.size)
        assertEquals(0, game.currentPlayer)

        // Test: The player must wish a suit
        assertDoesNotThrow { rootService.playerActionService.playJack(CardSuit.HEARTS) }

        // Test: The game state has changed correctly and the player has wished a suit
        assertNotNull(game.wishedSuit)
        assertEquals(CardSuit.HEARTS, game.wishedSuit)
    }

    /** Tests that playing eight leads to the next player being skipped (legal move). */
    @Test
    fun testPlayEightSkip() {
        val game = rootService.currentGame
        checkNotNull(game)

        // Set the game in the correct state to start the test
        game.currentPlayer = 0
        game.playStack = Stack<Card>().apply { push(Card(CardSuit.HEARTS, CardValue.NINE)) }
        game.players[0].hand.add(Card(CardSuit.HEARTS, CardValue.EIGHT))

        // Test: An eight of hearts can be played on a nine of hearts
        assertDoesNotThrow { rootService.playerActionService.playCard(game.players[0].hand.last()) }

        // Test: The game state has changed correctly and the next player is skipped
        assertEquals(2, game.playStack.size)
        assertEquals(DEFAULT_HAND_SIZE, game.players[0].hand.size)
        assertEquals(2, game.currentPlayer)
    }

    /** Tests that playing a seven leads to the next player drawing two cards (legal move). */
    @Test
    fun testPlaySevenDrawTwo() {
        val game = rootService.currentGame
        checkNotNull(game)

        // Set the game in the correct state to start the test
        game.currentPlayer = 0
        game.playStack = Stack<Card>().apply { push(Card(CardSuit.HEARTS, CardValue.NINE)) }
        game.players[0].hand.add(Card(CardSuit.HEARTS, CardValue.SEVEN))

        // Test: A seven of hearts can be played on a nine of hearts
        assertDoesNotThrow { rootService.playerActionService.playCard(game.players[0].hand.last()) }

        // Test: The game state has changed correctly and the next player must draw two cards
        assertEquals(2, game.playStack.size)
        assertEquals(DEFAULT_HAND_SIZE, game.players[0].hand.size)
        assertEquals(1, game.currentPlayer)
        assertEquals(DEFAULT_HAND_SIZE + 2, game.players[1].hand.size)
    }

    /** Tests that playing the last card of a player triggers the end of the game. */
    @Test
    fun testPlayLastCard() {
        val game = rootService.currentGame
        checkNotNull(game)

        // Set the game in the correct state to start the test
        game.currentPlayer = 0
        game.playStack = Stack<Card>().apply { push(Card(CardSuit.HEARTS, CardValue.TEN)) }
        game.players[0].hand = mutableListOf(Card(CardSuit.HEARTS, CardValue.NINE))

        // Test: The last card of the player can be played on a ten of hearts
        assertDoesNotThrow { rootService.playerActionService.playCard(game.players[0].hand.last()) }

        // Test: The game state has changed correctly and the game has ended (is null)
        assertEquals(2, game.playStack.size)
        assertEquals(0, game.players[0].hand.size)
        assertNull(rootService.currentGame)
    }

    /** Tests that playing a card while the game is not running throws an error. */
    @Test
    fun testPlayCardNoGame() {
        // Set the current game of the root service to null
        rootService.currentGame = null

        // Test: Playing a card throws an error
        assertThrows<IllegalStateException> {
            rootService.playerActionService.playCard(
                Card(
                    CardSuit.HEARTS,
                    CardValue.ACE
                )
            )
        }
    }

    /** Static hand card size for each player. */
    companion object {
        /** Default hand size for each player. */
        private const val DEFAULT_HAND_SIZE = 5
    }
}