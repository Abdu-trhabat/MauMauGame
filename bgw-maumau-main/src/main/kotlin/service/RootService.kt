package service

import entity.MauMauGame

/**
 * This base service class provides access to all other services.
 *
 * @constructor Creates a new RootService instance.
 */
class RootService {
    /** The connected [GameService] for this rootService */
    val gameService = GameService(this)
    /** The connected [PlayerActionService] for this rootService */
    val playerActionService = PlayerActionService(this)

    /**
     * The currently active [entity.MauMauGame]. Can be `null`, if no game has started yet.
     */
    var currentGame: MauMauGame? = null

    /**
     * Adds the provided [newRefreshable] to all services connected to this root service
     *
     * @param newRefreshable The [Refreshable] to be added
     */
    fun addRefreshable(newRefreshable: Refreshable) {
        gameService.addRefreshable(newRefreshable)
        playerActionService.addRefreshable(newRefreshable)
    }

    /**
     * Adds each of the provided [newRefreshables] to all services
     * connected to this root service
     *
     * @param newRefreshables The [Refreshable]s to be added
     */
    fun addRefreshables(vararg newRefreshables: Refreshable) {
        newRefreshables.forEach { addRefreshable(it) }
    }

}