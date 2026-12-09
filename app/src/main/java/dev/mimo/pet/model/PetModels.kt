package dev.mimo.pet.model

enum class PetMode { INTERACTIVE, AMBIENT }
enum class PetState { IDLE, HAPPY, SLEEPY, CURIOUS, DRAGGING, INTERACTING, PAUSED }

data class PetSettings(
    val themeId: String = "DEFAULT_SQUARE",
    val x: Int = 40,
    val y: Int = 180,
    val sizeDp: Int = 96,
    val opacity: Float = 1f,
    val animationSpeed: Float = 1f,
    val movementIntensity: Float = 0.25f,
    val mode: PetMode = PetMode.INTERACTIVE,
    val touchEnabled: Boolean = true,
    val ambientEnabled: Boolean = true,
    val paused: Boolean = false,
    val snapToEdge: Boolean = true,
)

data class PetFrame(val state: PetState, val elapsedFraction: Float)

interface PetTheme {
    val id: String
    val displayName: String
    val supportedStates: Set<PetState>
    val defaultSizeDp: Int
    fun palette(): ThemePalette
}

data class ThemePalette(val body: Long, val ink: Long, val accent: Long)

object DefaultSquareTheme : PetTheme {
    override val id = "DEFAULT_SQUARE"
    override val displayName = "Default Square"
    override val supportedStates = PetState.entries.toSet()
    override val defaultSizeDp = 96
    override fun palette() = ThemePalette(0xFFFFD166, 0xFF222222, 0xFFEF476F)
}

class PetStateMachine {
    var state: PetState = PetState.IDLE
        private set
    fun transition(event: Event) {
        state = when (event) {
            Event.TAP -> PetState.HAPPY
            Event.LONG_IDLE -> PetState.SLEEPY
            Event.NOTICE -> PetState.CURIOUS
            Event.DRAG_START -> PetState.DRAGGING
            Event.DRAG_END -> PetState.HAPPY
            Event.PAUSE -> PetState.PAUSED
            Event.RESUME, Event.TIMEOUT -> PetState.IDLE
        }
    }
    enum class Event { TAP, LONG_IDLE, NOTICE, DRAG_START, DRAG_END, PAUSE, RESUME, TIMEOUT }
}

fun clampPosition(x: Int, y: Int, screenWidth: Int, screenHeight: Int, size: Int): Pair<Int, Int> =
    x.coerceIn(0, (screenWidth - size).coerceAtLeast(0)) to y.coerceIn(0, (screenHeight - size).coerceAtLeast(0))
