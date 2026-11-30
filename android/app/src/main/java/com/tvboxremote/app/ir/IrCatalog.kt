package com.tvboxremote.app.ir

import androidx.annotation.StringRes
import com.tvboxremote.app.R

/** The keys of the built-in code list. [icon] is the icon that a new button gets with this key. */
enum class IrKey(@StringRes val label: Int, val icon: IrIcon) {
    POWER(R.string.ir_key_power, IrIcon.POWER),
    POWER_ON(R.string.ir_key_power_on, IrIcon.POWER),
    POWER_OFF(R.string.ir_key_power_off, IrIcon.POWER),
    VOLUME_UP(R.string.ir_key_volume_up, IrIcon.VOLUME_UP),
    VOLUME_DOWN(R.string.ir_key_volume_down, IrIcon.VOLUME_DOWN),
    MUTE(R.string.ir_key_mute, IrIcon.MUTE),
    INPUT(R.string.ir_key_input, IrIcon.INPUT),
    CHANNEL_UP(R.string.ir_key_channel_up, IrIcon.CHANNEL_UP),
    CHANNEL_DOWN(R.string.ir_key_channel_down, IrIcon.CHANNEL_DOWN),
}

/** One brand of the code list, with the codes of its keys. [name] is a brand name, so it is not translated. */
class IrBrand(val id: String, val name: String, val codes: Map<IrKey, IrCode>)

/**
 * The built-in code list: the TV codes of common brands, from the published protocol tables
 * (the same values as LIRC and IRremote). Soundbars, receivers and other devices differ by model,
 * so the user enters their codes by hand (Pronto hex or protocol, address and command).
 */
object IrCatalog {
    private fun codes(protocol: IrProtocol, address: Int, vararg keys: Pair<IrKey, Int>) =
        keys.associate { (key, command) -> key to IrCode.Protocol(protocol, address, command) }

    val brands: List<IrBrand> = listOf(
        IrBrand(
            "samsung_tv", "Samsung TV",
            codes(
                IrProtocol.SAMSUNG, 0x07,
                IrKey.POWER to 0x02, IrKey.POWER_ON to 0x99, IrKey.POWER_OFF to 0x98,
                IrKey.VOLUME_UP to 0x07, IrKey.VOLUME_DOWN to 0x0B, IrKey.MUTE to 0x0F,
                IrKey.INPUT to 0x01, IrKey.CHANNEL_UP to 0x12, IrKey.CHANNEL_DOWN to 0x10,
            ),
        ),
        IrBrand(
            "lg_tv", "LG TV",
            codes(
                IrProtocol.NEC, 0x04,
                IrKey.POWER to 0x08, IrKey.POWER_ON to 0xC4, IrKey.POWER_OFF to 0xC5,
                IrKey.VOLUME_UP to 0x02, IrKey.VOLUME_DOWN to 0x03, IrKey.MUTE to 0x09,
                IrKey.INPUT to 0x0B, IrKey.CHANNEL_UP to 0x00, IrKey.CHANNEL_DOWN to 0x01,
            ),
        ),
        IrBrand(
            "sony_tv", "Sony TV",
            codes(
                IrProtocol.SONY12, 0x01,
                IrKey.POWER to 21, IrKey.POWER_ON to 46, IrKey.POWER_OFF to 47,
                IrKey.VOLUME_UP to 18, IrKey.VOLUME_DOWN to 19, IrKey.MUTE to 20,
                IrKey.INPUT to 37, IrKey.CHANNEL_UP to 16, IrKey.CHANNEL_DOWN to 17,
            ),
        ),
        IrBrand(
            "panasonic_tv", "Panasonic TV",
            codes(
                IrProtocol.PANASONIC, 0x0080,
                IrKey.POWER to 0x3D,
                IrKey.VOLUME_UP to 0x20, IrKey.VOLUME_DOWN to 0x21, IrKey.MUTE to 0x32,
                IrKey.INPUT to 0x05, IrKey.CHANNEL_UP to 0x34, IrKey.CHANNEL_DOWN to 0x35,
            ),
        ),
        IrBrand(
            "philips_tv_rc5", "Philips TV (RC5)",
            codes(
                IrProtocol.RC5, 0x00,
                IrKey.POWER to 12,
                IrKey.VOLUME_UP to 16, IrKey.VOLUME_DOWN to 17, IrKey.MUTE to 13,
                IrKey.INPUT to 56, IrKey.CHANNEL_UP to 32, IrKey.CHANNEL_DOWN to 33,
            ),
        ),
    )

    fun brand(id: String?): IrBrand? = brands.firstOrNull { it.id == id }
}
