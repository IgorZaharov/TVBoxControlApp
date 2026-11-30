package com.tvboxremote.app.ir

/** The icons that the user can pick for an IR button (Preferences, "IR buttons"). The UI maps each to a vector. */
enum class IrIcon {
    ONE, TWO, THREE,
    POWER, PLAY_PAUSE, STOP,
    UP, DOWN, LEFT, RIGHT,
    VOLUME_UP, VOLUME_DOWN, MUTE,
    CHANNEL_UP, CHANNEL_DOWN, INPUT,
    MENU, HOME, FAN, LIGHT, STAR;

    /** Arrow, volume and channel buttons repeat while held, like the same keys of the remote. */
    val repeats: Boolean
        get() = this in setOf(UP, DOWN, LEFT, RIGHT, VOLUME_UP, VOLUME_DOWN, CHANNEL_UP, CHANNEL_DOWN)
}

/**
 * One of the three IR buttons. [code] is null until the user programs the button.
 * [brand] and [key] are set when the code comes from the built-in list, so the app can show its name.
 */
data class IrSlot(
    val icon: IrIcon,
    val code: IrCode? = null,
    val brand: String? = null,
    val key: IrKey? = null,
) {
    /**
     * The button repeats while held when its icon is an arrow, volume or channel icon. A power or input key
     * from the code list never repeats, because a held button would turn the device on and off.
     */
    val repeats: Boolean
        get() = icon.repeats && key !in setOf(IrKey.POWER, IrKey.POWER_ON, IrKey.POWER_OFF, IrKey.INPUT)

    fun encode(): String = listOf(icon.name, brand.orEmpty(), key?.name.orEmpty(), code?.encode().orEmpty()).joinToString("|")

    companion object {
        const val COUNT = 3

        val defaults: List<IrSlot> = listOf(IrSlot(IrIcon.ONE), IrSlot(IrIcon.TWO), IrSlot(IrIcon.THREE))

        fun decode(text: String?, fallback: IrSlot): IrSlot {
            if (text.isNullOrEmpty()) return fallback
            val parts = text.split('|', limit = 4)
            if (parts.size < 4) return fallback
            val icon = IrIcon.entries.firstOrNull { it.name == parts[0] } ?: fallback.icon
            val code = IrCode.decode(parts[3])
            return IrSlot(
                icon = icon,
                code = code,
                brand = parts[1].takeIf { it.isNotEmpty() && code != null },
                key = IrKey.entries.firstOrNull { it.name == parts[2] }?.takeIf { code != null },
            )
        }
    }
}
