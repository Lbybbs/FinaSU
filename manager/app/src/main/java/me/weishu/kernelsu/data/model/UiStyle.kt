package me.weishu.kernelsu.data.model

/**
 * The overall visual language of the manager.
 *
 * [M3E] is the historical look: Material 3 Expressive typography, tonal surfaces and the existing
 * widgets. [COUI] renders the manager through the COUI component set (ColorOS 17 look). [MUIX] is
 * reserved for the Miuix based skin.
 *
 * The accent palette is not owned by the style. Every style consumes the same Monet-derived
 * `ColorScheme`, so switching the style never changes the user's colours or dark/light polarity.
 */
object UiStyle {
    /** Material 3 Expressive - the default, keeps every existing appearance option. */
    const val M3E = "m3e"

    /** COUI (ColorOS 17) - the manager is drawn with the COUI component set. */
    const val COUI = "coui"

    /** Miuix - HyperOS-flavoured component set. Secondary; falls back to [M3E] while absent. */
    const val MUIX = "miuix"

    /** Normalise a stored value to a supported token. */
    fun fromValue(value: String?): String = when (value) {
        COUI -> COUI
        MUIX -> MUIX
        else -> M3E
    }

    /** True when the style draws the COUI component set instead of Material 3 widgets. */
    fun isCoui(value: String): Boolean = fromValue(value) == COUI

    /** Every supported token, in display order. */
    val supported: List<String> = listOf(M3E, COUI)

    /**
     * Appearance options that only exist for the Material 3 widget set. The COUI style paints its
     * own top bars, cards and navigation, so these controls are hidden rather than left as dead
     * switches that appear to do nothing.
     */
    fun hidesMaterialOnlyOptions(value: String): Boolean = isCoui(value)
}
