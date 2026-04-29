package service

import entity.Card
import entity.CardSuit
import entity.CardValue
import org.junit.jupiter.api.assertThrows
import tools.aqua.bgw.util.Stack
import kotlin.test.*

/**
 * Class for testing the [PlayerActionService.isCardValid] method of the [PlayerActionService].
 */
class IsCardValidTest {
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

    /** Test playing jack on-top of a jack (invalid). */
    @Test
    fun testCardValidJackOnJack() {
        val game = rootService.currentGame
        checkNotNull(game)

        // Set the game in the correct state to start the test
        game.playStack = Stack<Card>().apply { push(Card(CardSuit.HEARTS, CardValue.JACK)) }

        // Test: No suit is wished
        assertNull(game.wishedSuit)

        // Test: A jack cannot be played on a jack
        assertFalse(rootService.playerActionService.isCardValid(Card(CardSuit.SPADES, CardValue.JACK)))
    }

    /** Test playing a card of the same value (valid). */
    @Test
    fun testCardValidSameValue() {
        val game = rootService.currentGame
        checkNotNull(game)

        // Set the game in the correct state to start the test
        game.playStack = Stack<Card>().apply { push(Card(CardSuit.HEARTS, CardValue.TEN)) }

        // Test: No suit is wished
        assertNull(game.wishedSuit)

        // Test: A ten can be played on a ten
        assertTrue(rootService.playerActionService.isCardValid(Card(CardSuit.SPADES, CardValue.TEN)))
    }

    /** Test playing a card of the same suit (valid). */
    @Test
    fun testCardValidSameSuit() {
        val game = rootService.currentGame
        checkNotNull(game)

        // Set the game in the correct state to start the test
        game.playStack = Stack<Card>().apply { push(Card(CardSuit.HEARTS, CardValue.TEN)) }

        // Test: No suit is wished
        assertNull(game.wishedSuit)

        // Test: A queen of hearts can be played on a ten of hearts
        assertTrue(rootService.playerActionService.isCardValid(Card(CardSuit.HEARTS, CardValue.QUEEN)))
    }

    /** Test playing a card of the wished suit (valid). */
    @Test
    fun testCardValidWishedSuit() {
        val game = rootService.currentGame
        checkNotNull(game)

        // Set the game in the correct state to start the test
        game.playStack = Stack<Card>().apply { push(Card(CardSuit.HEARTS, CardValue.TEN)) }
        game.wishedSuit = CardSuit.SPADES

        // Test: A suit is wished
        assertNotNull(game.wishedSuit)
        assertEquals(CardSuit.SPADES, game.wishedSuit)

        // Test: A spade can be played on a ten of hearts
        assertTrue(rootService.playerActionService.isCardValid(Card(CardSuit.SPADES, CardValue.ACE)))
    }

    /** Test playing a card of a different suit (invalid). */
    @Test
    fun testCardValidDifferentSuit() {
        val game = rootService.currentGame
        checkNotNull(game)

        // Set the game in the correct state to start the test
        game.playStack = Stack<Card>().apply { push(Card(CardSuit.HEARTS, CardValue.TEN)) }

        // Test: No suit is wished
        assertNull(game.wishedSuit)

        // Test: A spade cannot be played on a ten of hearts
        assertFalse(rootService.playerActionService.isCardValid(Card(CardSuit.SPADES, CardValue.ACE)))
    }

    /** Test playing a wrong suit after a suit was wished (invalid). */
    @Test
    fun testCardValidWrongSuitAfterWish() {
        val game = rootService.currentGame
        checkNotNull(game)

        // Set the game in the correct state to start the test
        game.playStack = Stack<Card>().apply { push(Card(CardSuit.HEARTS, CardValue.TEN)) }
        game.wishedSuit = CardSuit.SPADES

        // Test: A suit is wished
        assertNotNull(game.wishedSuit)
        assertEquals(CardSuit.SPADES, game.wishedSuit)

        // Test: A heart cannot be played on a ten of hearts after a spade was wished
        assertFalse(rootService.playerActionService.isCardValid(Card(CardSuit.HEARTS, CardValue.ACE)))
    }

    /** Test checking validity if no game is currently active. */
    @Test
    fun testCardValidNoGame() {
        // Set the current game of the root service to null
        rootService.currentGame = null

        // Test: No game is currently active
        assertThrows<IllegalStateException> {
            rootService.playerActionService.isCardValid(
                Card(
                    CardSuit.HEARTS,
                    CardValue.ACE
                )
            )
        }
    }
}