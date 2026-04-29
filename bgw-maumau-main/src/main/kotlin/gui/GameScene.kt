package gui

import entity.Card
import entity.CardSuit
import entity.CardValue
import service.Refreshable
import service.RootService
import tools.aqua.bgw.animation.DelayAnimation
import tools.aqua.bgw.components.ComponentView
import tools.aqua.bgw.components.container.Area
import tools.aqua.bgw.components.container.CardStack
import tools.aqua.bgw.components.container.LinearLayout
import tools.aqua.bgw.components.gamecomponentviews.CardView
import tools.aqua.bgw.components.gamecomponentviews.TokenView
import tools.aqua.bgw.components.layoutviews.Pane
import tools.aqua.bgw.components.uicomponents.Label
import tools.aqua.bgw.core.Alignment
import tools.aqua.bgw.core.BoardGameScene
import tools.aqua.bgw.core.Color
import tools.aqua.bgw.util.BidirectionalMap
import tools.aqua.bgw.util.Font
import tools.aqua.bgw.visual.ColorVisual
import tools.aqua.bgw.visual.ImageVisual
import kotlin.math.min

/**
 * The GameScene class is a BoardGameScene that displays the game board and all game components.
 *
 * @constructor Creates a new Game Scene with the specified rootService.
 *
 * @param rootService The [RootService] that manages the game state.
 */
class GameScene(private val rootService: RootService) :
    BoardGameScene(1920, 1080, background = ColorVisual(Color(0xEDEFEF))), Refreshable {

    // BidirectionalMap is a data structure that allows to map keys to values in both directions
    // BGW Components should be initialized once (like real board game components) and then reused
    // In this case, it is used to map Card objects to CardView objects
    private val cards: BidirectionalMap<Card, CardView> = BidirectionalMap()

    // This variable is used to keep track of the number of opened penalty cards
    private var openedPenaltyCards = 0 to 0
        // A custom setter checks if the number of opened penalty cards is equal to the number of penalty cards
        // If so, it triggers the drawTwoCards method of the playerActionService and hides the overlayPane
        set(value) {
            field = value
            if (value.first == value.second) {
                playAnimation(
                    DelayAnimation(1000).apply {
                        onFinished = {
                            rootService.playerActionService.drawTwoCards()
                            overlayPane.isVisible = false
                        }
                    }
                )
                field = 0 to 0
            }
        }

    // This pane is used to overlay the game scene with information or prompts for
    // wishing a suit, drawing cards or skipping a turn
    private val overlayPane = Pane<ComponentView>(
        posX = 0,
        posY = 0,
        width = 1920,
        height = 1080,
        visual = ColorVisual(Color(12, 32, 39, 240))
    ).apply {
        isVisible = false
    }

    // This LinearLayout is used to display the player's hand
    private val playerHand = LinearLayout<CardView>(
        posX = 0,
        posY = 1080 - 275,
        width = 1920,
        height = 200,
        alignment = Alignment.CENTER,
        spacing = -60
    )

    // This Label is used to display the current player's name
    private val playerName = Label(
        posX = 1920 - 250,
        posY = 1080 - 100,
        width = 200,
        height = 50,
        text = "Spieler",
        alignment = Alignment.CENTER,
        visual = ColorVisual(Color(0x0C2027)),
        font = Font(22, Color(0xFFFFFFF), "JetBrains Mono ExtraBold")
    )

    // These LinearLayouts are used to display the hands of the opponents from left to right
    private val opponentHand1 = LinearLayout<CardView>(
        posX = -390,
        posY = 400,
        width = 1080,
        height = 200,
        alignment = Alignment.TOP_CENTER,
        spacing = -60
    ).apply {
        rotation = 90.0
    }

    private val opponentHand2 = LinearLayout<CardView>(
        posX = 0,
        posY = 50,
        width = 1920,
        height = 200,
        alignment = Alignment.TOP_CENTER,
        spacing = -60
    ).apply {
        rotation = 180.0
    }

    private val opponentHand3 = LinearLayout<CardView>(
        posX = 1920 - 690,
        posY = 400,
        width = 1080,
        height = 200,
        alignment = Alignment.TOP_CENTER,
        spacing = -60
    ).apply {
        rotation = -90.0
    }

    // Group all opponent hands for easier access
    private val opponentHands = listOf(opponentHand1, opponentHand2, opponentHand3)

    // These Labels are used to display the names of the opponents from left to right
    private val opponentName1 = Label(
        posX = 50,
        posY = 1080 / 2 - 65,
        width = 200,
        height = 50,
        text = "Spieler",
        alignment = Alignment.CENTER,
        visual = ColorVisual(Color(0x0C2027)),
        font = Font(22, Color(0xFFFFFFF), "JetBrains Mono ExtraBold")
    ).apply {
        rotation = 90.0
    }
    private val opponentName2 = Label(
        posX = 1920 / 2 - 100,
        posY = 125,
        width = 200,
        height = 50,
        text = "Spieler",
        alignment = Alignment.CENTER,
        visual = ColorVisual(Color(0x0C2027)),
        font = Font(22, Color(0xFFFFFFF), "JetBrains Mono ExtraBold")
    ).apply {
        rotation = 180.0
    }

    private val opponentName3 = Label(
        posX = 1920 - 250,
        posY = 1080 / 2 - 65,
        width = 200,
        height = 50,
        text = "Spieler",
        alignment = Alignment.CENTER,
        visual = ColorVisual(Color(0x0C2027)),
        font = Font(22, Color(0xFFFFFFF), "JetBrains Mono ExtraBold")
    ).apply {
        rotation = -90.0
    }

    // Group all opponent names for easier access
    private val opponentNames = listOf(opponentName1, opponentName2, opponentName3)

    // This CardStack is used to display the top card of the play stack
    private val playStack = CardStack<CardView>(
        posX = 1920 / 2 - 81 + 150,
        posY = 1080 / 2 - 155,
        width = 162,
        height = 250,
        alignment = Alignment.CENTER
    )

    // This Area is used for dragging and dropping cards from the player's hand onto the play stack
    // The dropAcceptor is not directly defined on the playStack, because this invisible area has a larger size
    // and makes dropping card more forgiving
    private val dropArea = Area<CardView>(
        posX = 1920 / 2 - 131 + 150,
        posY = 1080 / 2 - 205,
        width = 262,
        height = 350,
    ).apply {
        // A dropAcceptor function checks if the dragged card is valid to be played
        // and consumes the dragged element if true
        dropAcceptor = { dragEvent ->
            when (dragEvent.draggedComponent) {
                // If the dragged component is a CardView, the dropAcceptor checks if the card is valid
                is CardView -> {
                    // The card is looked up in the BidirectionalMap "cards" and checked
                    val card = cards.backward(dragEvent.draggedComponent as CardView)
                    // If the card is valid, the card can be dropped and played
                    // Otherwise, the card is not accepted and the dragEvent is consumed (dragged element is reset)
                    rootService.playerActionService.isCardValid(card)
                }

                else -> false
            }
        }

        // The onDragDropped event handler plays the card if it is valid
        onDragDropped = { event ->
            // Get the CardView from the drag event and look up
            // the corresponding Card in the BidirectionalMap "cards"
            val cardView = event.draggedComponent as CardView
            val card = cards.backward(cardView)

            // Play the card
            rootService.playerActionService.playCard(card)
        }
    }

    // This CardStack is used to display the draw stack
    private val drawStack = CardView(
        posX = 1920 / 2 - 81 - 150,
        posY = 1080 / 2 - 155,
        width = 162,
        height = 250,
        front = ImageVisual("card_back.png")
    )

    // This Label displays the number of cards in the draw stack on top
    // of the draw stack and allows the player to draw a card
    private val drawStackCount = Label(
        posX = 1920 / 2 - 81 - 150,
        posY = 1080 / 2 - 155,
        width = 162,
        height = 250,
        text = "0",
        alignment = Alignment.CENTER,
        font = Font(80, Color(0xE7EFF2), "Staatliches", Font.FontWeight.NORMAL)
    ).apply {
        onMouseClicked = {
            rootService.playerActionService.drawCard()
        }
    }

    // This CardStack is used to display the wished suit
    private val wishedStack = CardStack<CardView>(
        posX = 1920 / 2 - 25,
        posY = 1080 / 2 - 68,
        width = 50,
        height = 76,
        alignment = Alignment.CENTER
    )

    // Initialize the scene and all components to it
    init {
        // Add all components to the scene
        addComponents(
            playerHand,
            opponentHand1,
            opponentHand2,
            opponentHand3,
            playerName,
            opponentName1,
            opponentName2,
            opponentName3,
            playStack,
            drawStack,
            wishedStack,
            drawStackCount,
            dropArea,
            overlayPane
        )
    }

    /**
     *   The refreshAfterGameStart method is called by the service layer after a new game has been started.
     *   It clears the playStack and adds the top card of the play stack to it,
     *   by looking up the corresponding CardView in the BidirectionalMap "cards".
     */
    override fun refreshAfterGameStart() {
        // Get the current game from the rootService and return if no game is currently active
        val game = rootService.currentGame ?: return

        // Initializes the CardView objects for all cards in the deck and adds them to the BidirectionalMap "cards"
        cards.clear()
        CardValue.shortDeck().forEach { value ->
            CardSuit.entries.forEach { suit ->
                cards[Card(suit, value)] = CardView(
                    posX = 0,
                    posY = 0,
                    width = 162,
                    height = 250,
                    front = ImageVisual("card_${suit.ordinal}_${value.ordinal}.png"),
                    back = ImageVisual("card_back.png")
                )
            }
        }

        // Clear the playStack and add the top card of the play stack to it
        playStack.clear()
        playStack.add(cards[game.playStack.peek()])

        // Show the front of the top card of the play stack
        playStack.peek().showFront()

        // Hide opponent names if there are fewer than 3 opponents
        opponentNames.forEachIndexed { index, label -> if (index >= game.players.size - 1) label.isVisible = false }
    }

    /**
     *   The refreshAfterDrawStackShuffled method is called by the service layer after the draw stack has been refilled.
     *   It resets the entire playStack and re-adds the top card of the play stack to it.
     *   In addition, it updates the drawStackCount to display the number of cards in the draw stack.
     */
    override fun refreshAfterDrawStackShuffled() {
        // Get the current game from the rootService and return if no game is currently active
        val game = rootService.currentGame ?: return

        // Clear the playStack and add the top card of the play stack to it
        playStack.clear()
        playStack.add(cards[game.playStack.peek()])

        // Show the front of the top card of the play stack
        playStack.peek().showFront()

        // Update the drawStackCount to display the number of cards in the draw stack
        drawStackCount.text = game.drawStack.size.toString()
    }

    /**
     *   The refreshAfterTurnStart method is called by the service layer after a new turn has started.
     *   It clears all hands and adds the cards of the current player's hand to
     *   the playerHand and the cards of the opponents' hands to the opponentHands.
     */
    override fun refreshAfterTurnStart() {
        // Get the current game from the rootService and return if no game is currently active
        val game = rootService.currentGame ?: return

        // Clear all hands
        playerHand.clear()
        opponentHands.forEach { it.clear() }

        // Set the playerName to the name of the current player
        playerName.text = game.players[game.currentPlayer].name

        // Add all cards of the current player's hand to the playerHand
        game.players[game.currentPlayer].hand.forEach { card ->
            playerHand.add(
                (cards[card]).apply {
                    // Apply hover effect to the card
                    applyHoverEffect(this)
                }
            )
        }

        // Iterate over the size of opponents and add the cards of the opponents' hands to the opponentHands
        repeat(game.players.size - 1) { index ->
            // Get the player at the current opponent index
            val player = game.players[(game.currentPlayer + 1 + index) % game.players.size]

            // Add all cards of the opponent's hand to the opponentHand
            player.hand.forEach { card ->
                opponentHands[index].add(
                    (cards[card]).apply {
                        // Remove hover effect from the card
                        removeHoverEffect(this)
                    }
                )
            }

            // Set the opponentName to the name of the opponent
            opponentNames[index].text = player.name
        }

        // Update the drawStackCount to display the number of cards in the draw stack
        drawStackCount.text = game.drawStack.size.toString()
    }

    /**
     *   The refreshAfterCardPlayed method is called by the service layer after a card has been played.
     *   It removes the played card from the playerHand and adds it to the playStack.
     *   In addition, it clears the wishedStack.
     */
    override fun refreshAfterCardPlayed() {
        // Get the current game from the rootService and return if no game is currently active
        val game = rootService.currentGame ?: return

        // Get the top card of the play stack
        val card = game.playStack.peek()
        // Look up the corresponding CardView in the BidirectionalMap "cards" and reset all event handlers
        // Additionally reset its position, give it a random rotation and show the front of the card
        val cardView = (cards[card]).apply {
            onMouseEntered = null
            onMouseExited = null
            onMouseClicked = null
            posY = 0.0
            rotation = (-10..10).random().toDouble()
            isDraggable = false
            showFront()
        }

        // Remove the card from the playerHand and add it to the playStack
        playerHand.remove(cardView)
        playStack.push(cardView)

        // Clear the wishedStack, because the wishedSuit is no longer valid
        wishedStack.clear()
    }

    /**
     *   The refreshAfterCardDrawn method is called by the service layer after a card has been drawn.
     *   It adds the drawn card to the playerHand and updates the
     *   drawStackCount to display the number of cards in the draw stack.
     */
    override fun refreshAfterCardDrawn(card: Card) {
        // Get the current game from the rootService and return if no game is currently active
        val game = rootService.currentGame ?: return

        // Look up the corresponding CardView in the BidirectionalMap "cards" and add hover effects
        val cardView = (cards[card]).apply {
            applyHoverEffect(this)
        }

        // Add the card to the playerHand
        playerHand.add(cardView)

        // Update the drawStackCount to display the number of cards in the draw stack
        drawStackCount.text = game.drawStack.size.toString()
    }

    /**
     *   The refreshAfterTurnEnd method is called by the service layer after a turn has ended.
     *   It hides the overlayPane and ends the turn automatically after a delay of 1 second.
     *   During this delay, the scene is locked to prevent further actions and unlocked after.
     */
    override fun refreshAfterTurnEnd() {
        // Lock the scene to prevent further actions
        lock()

        // Play a delay animation to end the turn after 1 second
        playAnimation(
            DelayAnimation(1000).apply {
                // When the animation ends, hide the overlayPane and end the turn
                onFinished = {
                    overlayPane.isVisible = false
                    rootService.gameService.endTurn()
                    unlock()
                }
            }
        )
    }

    /**
     *   The refreshAfterSuitPrompt method is called by the service layer after a Jack has been played.
     *   It displays the overlayPane to allow the player to wish a suit.
     */
    override fun refreshAfterSuitPrompt() {
        // Clear the overlayPane from possible previous components and make it visible
        overlayPane.clear()
        overlayPane.isVisible = true

        // Add components related to wishing a suit to the overlayPane
        overlayPane.addAll(buildWishPane())
    }

    /**
     *   The refreshAfterDrawPenalty method is called by the service layer after a player has to draw two cards.
     *   It displays the overlayPane to allow the player to draw two cards.
     */
    override fun refreshAfterDrawPenalty() {
        // Clear the overlayPane from possible previous components and make it visible
        overlayPane.clear()
        overlayPane.isVisible = true

        // Add components related to drawing two cards to the overlayPane
        overlayPane.addAll(buildDrawPane())
    }

    /**
     *   The refreshAfterSkipPenalty method is called by the service layer
     *   after a player has to skip a turn.
     *   It displays the overlayPane to inform the player about the skipped
     *   turn and ends the turn automatically after a delay of 1 second.
     *
     *   @return A list of components to be added to the overlayPane
     */
    override fun refreshAfterSkipPenalty() {
        // Get the current game from the rootService and return if no game is currently active
        val game = rootService.currentGame ?: return

        // Get the active player from the game
        val activePlayer = game.players[game.currentPlayer]

        // Clear the overlayPane from possible previous components and make it visible
        overlayPane.clear()
        overlayPane.isVisible = true

        // Add a label with the current player's name to the overlayPane
        overlayPane.add(
            Label(
                posX = 0,
                posY = 1080 / 2 - 65,
                width = 1920,
                height = 35,
                text = activePlayer.name,
                alignment = Alignment.CENTER,
                font = Font(35, Color(0xE7EFF2), "JetBrains Mono ExtraBold")
            )
        )

        // Add a label to inform the player about the skipped turn to the overlayPane
        overlayPane.add(
            Label(
                posX = 0,
                posY = 1080 / 2 - 15,
                width = 1920,
                height = 50,
                text = "Du musst eine Runde aussetzen!",
                alignment = Alignment.CENTER,
                font = Font(50, Color(0xE7EFF2), "JetBrains Mono ExtraBold")
            )
        )

        // Play a delay animation to skip the turn after 1 second
        playAnimation(
            DelayAnimation(1000).apply {
                // When the animation ends, skip the turn on behalf of the player
                onFinished = {
                    rootService.playerActionService.skipTurn()
                }
            }
        )
    }

    /**
     *   The refreshAfterDrawPrompt method is called by the service layer after a player has to draw two cards.
     *   It allows the player to continue his turn after drawing two cards from penalty.
     */
    override fun refreshAfterDrawPrompt() {
        overlayPane.isVisible = false
    }

    /**
     *   The buildDrawPane method is used to create the components for the
     *   overlayPane when the player has to draw two cards.
     *   It creates a LinearLayout with the at most two cards to be drawn
     *   and adds a label with the current player's name.
     *
     *   @return A list of components to be added to the overlayPane
     */
    private fun buildDrawPane(): MutableList<ComponentView> {
        // Get the current game from the rootService and return if no game is currently active
        val game = rootService.currentGame ?: return mutableListOf()

        // Create a LinearLayout to display the cards to be drawn
        val pane = LinearLayout<CardView>(
            posX = 0,
            posY = 1080 / 2 + 55,
            width = 1920,
            spacing = 30,
            alignment = Alignment.CENTER
        )

        // Get the top cards from the draw stack
        val topCards = game.drawStack.peekAll(min(2, game.drawStack.size))

        // Set the number of opened penalty cards to 0 and the maximum number
        // of penalty cards to the size of the top cards
        // This variable is used to keep track of the number of opened penalty cards
        openedPenaltyCards = 0 to topCards.size

        // Add the cards to be drawn to the LinearLayout
        topCards.forEach { card ->
            pane.add((
                    CardView(
                        posX = 0,
                        posY = 0,
                        width = 130,
                        height = 200,
                        front = ImageVisual("card_${card.suit.ordinal}_${card.value.ordinal}.png"),
                        back = ImageVisual("card_back.png")
                    ).apply {
                        onMouseClicked = {
                            this.showFront()
                            // Increment the number of opened penalty cards
                            openedPenaltyCards = openedPenaltyCards.first + 1 to topCards.size
                        }

                        onMouseEntered = { scale = 1.05 }

                        onMouseExited = { scale = 1.0 }
                    }
                    ))
        }

        // Get the active player from the game
        val activePlayer = game.players[game.currentPlayer]

        // Add a label with the current player's name to the overlayPane
        val name = Label(
            posX = 0,
            posY = 1080 / 2 - 180,
            width = 1920,
            height = 35,
            text = activePlayer.name,
            alignment = Alignment.CENTER,
            font = Font(35, Color(0xE7EFF2), "JetBrains Mono ExtraBold")
        )

        // Add a label to inform the player about the number of cards to be drawn to the overlayPane
        val text = Label(
            posX = 0,
            posY = 1080 / 2 - 130,
            width = 1920,
            height = 40,
            text = "Du musst zwei Karten ziehen:",
            alignment = Alignment.CENTER,
            font = Font(40, Color(0xE7EFF2), "JetBrains Mono ExtraBold")
        )

        // Return the components to be added to the overlayPane
        return mutableListOf(pane, text, name)
    }

    /**
     *   The buildWishPane method is used to create the components for the
     *   overlayPane when the player has to wish a suit.
     *   It creates a LinearLayout with the four suits to be wished and adds a
     *   label with the current player's name.
     *
     *   @return A list of components to be added to the overlayPane
     */
    private fun buildWishPane(): MutableList<ComponentView> {
        // Get the current game from the rootService and return if no game is currently active
        val game = rootService.currentGame ?: return mutableListOf()

        // Create a LinearLayout to display the suits to be wished
        val pane = LinearLayout<TokenView>(
            posX = 0,
            posY = 1080 / 2 + 55,
            width = 1920,
            spacing = 30,
            alignment = Alignment.CENTER
        )

        // Add all possible suits to be wished to the LinearLayout
        CardSuit.entries.forEach { suit ->
            pane.add((
                    TokenView(
                        posX = 0,
                        posY = 0,
                        width = 130,
                        height = 200,
                        visual = ImageVisual("wish_${suit.ordinal}.png"),
                    ).apply {
                        onMouseClicked = {
                            // Play the Jack with the wished suit if clicked
                            rootService.playerActionService.playJack(suit)
                            // Clear the wishedStack and replace it with the newly wished suit
                            wishedStack.clear()
                            wishedStack.push(
                                CardView(
                                    posX = 0,
                                    posY = 0,
                                    width = 49,
                                    height = 75,
                                    front = ImageVisual("wish_${suit.ordinal}.png"),
                                )
                            )
                            // Hide the overlayPane
                            overlayPane.isVisible = false
                        }

                        onMouseEntered = { scale = 1.05 }

                        onMouseExited = { scale = 1.0 }
                    }
                    ))
        }

        // Get the active player from the game
        val activePlayer = game.players[game.currentPlayer]

        // Add a label with the current player's name to the overlayPane
        val name = Label(
            posX = 0,
            posY = 1080 / 2 - 180,
            width = 1920,
            height = 35,
            text = activePlayer.name,
            alignment = Alignment.CENTER,
            font = Font(35, Color(0xE7EFF2), "JetBrains Mono ExtraBold")
        )

        // Add a label to inform the player about the suits to be wished to the overlayPane
        val text = Label(
            posX = 0,
            posY = 1080 / 2 - 130,
            width = 1920,
            height = 40,
            text = "Wähle eine Farbe:",
            alignment = Alignment.CENTER,
            font = Font(40, Color(0xE7EFF2), "JetBrains Mono ExtraBold")
        )

        // Return the components to be added to the overlayPane
        return mutableListOf(pane, text, name)
    }

    /**
     *   The applyHoverEffect method is used to apply a hover effect to a CardView.
     *   It moves the CardView up by 25 pixels when the mouse enters and moves it back down when the mouse exits.
     *
     *   @param cardView The CardView to apply the hover effect and properties to
     */
    private fun applyHoverEffect(cardView: CardView) {
        cardView.onMouseEntered = {
            cardView.posY = -25.0
        }
        cardView.onMouseExited = {
            cardView.posY = 0.0
        }
        cardView.width = 162.0
        cardView.height = 250.0
        cardView.rotation = 0.0
        cardView.showFront()
        cardView.isDraggable = true
    }

    /**
     *   The removeHoverEffect method is used to remove the hover effect from a CardView.
     *   It resets the CardView to its original position and size and removes all event handlers.
     *
     *   @param cardView The CardView to remove the hover effect and properties from
     */
    private fun removeHoverEffect(cardView: CardView) {
        cardView.onMouseEntered = null
        cardView.onMouseExited = null
        cardView.posY = 0.0
        cardView.width = 130.0
        cardView.height = 200.0
        cardView.rotation = 0.0
        cardView.showBack()
        cardView.isDraggable = false
    }
}