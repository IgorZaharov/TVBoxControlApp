package com.tvboxremote.app.ir

/**
 * The IR protocols that the app can encode. The hand-entry form uses [addressDigits] and [commandDigits]
 * to size the hex fields.
 */
enum class IrProtocol(val label: String, val addressDigits: Int, val commandDigits: Int) {
    NEC("NEC", 2, 2),
    NEC_EXTENDED("NEC (16-bit address)", 4, 2),
    SAMSUNG("Samsung", 2, 2),
    SONY12("Sony SIRC 12-bit", 2, 2),
    SONY15("Sony SIRC 15-bit", 2, 2),
    RC5("Philips RC5", 2, 2),
    PANASONIC("Panasonic (Kaseikyo)", 4, 2);

    /** The largest address and command values that the protocol can send. */
    val maxAddress: Int
        get() = when (this) {
            NEC, SAMSUNG, SONY15 -> 0xFF
            NEC_EXTENDED, PANASONIC -> 0xFFFF
            SONY12, RC5 -> 0x1F
        }
    val maxCommand: Int
        get() = when (this) {
            NEC, NEC_EXTENDED, SAMSUNG, PANASONIC -> 0xFF
            SONY12, SONY15, RC5 -> 0x7F
        }
}

/** One IR code: a protocol with an address and a command, or a Pronto hex code. */
sealed interface IrCode {
    data class Protocol(val protocol: IrProtocol, val address: Int, val command: Int) : IrCode {
        init {
            require(address in 0..protocol.maxAddress) { "Address out of range" }
            require(command in 0..protocol.maxCommand) { "Command out of range" }
        }
    }

    /** A Pronto hex code ("0000 006D ..."). [words] is the parsed and checked code. */
    data class Pronto(val words: List<Int>) : IrCode

    /** The stored form: "nec:04:08", "pronto:0000 006D ...". [decode] reads it back. */
    fun encode(): String = when (this) {
        is Protocol -> "${protocol.name.lowercase()}:${address.toString(16)}:${command.toString(16)}"
        is Pronto -> "pronto:" + words.joinToString(" ") { it.toString(16).padStart(4, '0').uppercase() }
    }

    /** A short text for the user, for example "NEC 04 08". */
    fun summary(): String = when (this) {
        is Protocol -> "${protocol.label} ${hex(address, protocol.addressDigits)} ${hex(command, protocol.commandDigits)}"
        is Pronto -> "Pronto, ${words.size} words"
    }

    companion object {
        fun decode(text: String?): IrCode? {
            if (text.isNullOrBlank()) return null
            val kind = text.substringBefore(':')
            val rest = text.substringAfter(':', "")
            return runCatching {
                if (kind == "pronto") parsePronto(rest)
                else {
                    val protocol = IrProtocol.valueOf(kind.uppercase())
                    val (address, command) = rest.split(':').map { it.toInt(16) }
                    Protocol(protocol, address, command)
                }
            }.getOrNull()
        }

        /**
         * Parses a Pronto hex code. Only learned, modulated codes (first word 0000) are allowed.
         * Throws [IllegalArgumentException] with a reason if the code is not valid.
         */
        fun parsePronto(text: String): Pronto {
            val parts = text.trim().split(Regex("[\\s,]+")).filter { it.isNotEmpty() }
            require(parts.all { it.length <= 4 && it.all { c -> c.isDigit() || c.uppercaseChar() in 'A'..'F' } }) {
                "Pronto words are groups of four hex digits"
            }
            val words = parts.map { it.toInt(16) }
            require(words.size >= 6) { "The code is too short" }
            require(words[0] == 0) { "Only Pronto codes that start with 0000 are supported" }
            require(words[1] > 0) { "The frequency word is 0" }
            val once = words[2]
            val repeat = words[3]
            require(once + repeat > 0) { "The code has no bursts" }
            require(words.size == 4 + 2 * (once + repeat)) {
                "The code must have ${4 + 2 * (once + repeat)} words, it has ${words.size}"
            }
            require(words.drop(4).all { it > 0 }) { "A burst length is 0" }
            return Pronto(words)
        }

        fun hex(value: Int, digits: Int): String = value.toString(16).uppercase().padStart(digits, '0')
    }
}

/** What the IR emitter sends: the carrier frequency in Hz and the on and off times in microseconds, on first. */
class IrSignal(val frequency: Int, val pattern: IntArray) {
    val durationMicros: Long get() = pattern.sumOf { it.toLong() }
}

/** Turns an [IrCode] into an [IrSignal]. Pure Kotlin, so unit tests can check the timings. */
object IrEncoder {
    /** Sony devices act on a key only after they see the frame at least three times. */
    private const val SONY_FRAMES = 3
    private const val SONY_PERIOD = 45_000

    /** [toggle] is the RC5 toggle bit. It must change between two separate presses of the same key. */
    fun encode(code: IrCode, toggle: Boolean = false): IrSignal = when (code) {
        is IrCode.Pronto -> pronto(code.words)
        is IrCode.Protocol -> when (code.protocol) {
            IrProtocol.NEC -> {
                val a = code.address
                nec(listOf(a, a.inv() and 0xFF, code.command, code.command.inv() and 0xFF), leaderSpace = 4500, leaderMark = 9000)
            }
            IrProtocol.NEC_EXTENDED -> nec(
                listOf(code.address and 0xFF, code.address shr 8, code.command, code.command.inv() and 0xFF),
                leaderSpace = 4500, leaderMark = 9000,
            )
            IrProtocol.SAMSUNG -> nec(
                listOf(code.address, code.address, code.command, code.command.inv() and 0xFF),
                leaderSpace = 4500, leaderMark = 4500,
            )
            IrProtocol.SONY12 -> sony(code.command, code.address, addressBits = 5)
            IrProtocol.SONY15 -> sony(code.command, code.address, addressBits = 8)
            IrProtocol.RC5 -> rc5(code.address, code.command, toggle)
            IrProtocol.PANASONIC -> panasonic(code.address, code.command)
        }
    }

    /** NEC and Samsung: a leader, 32 bits LSB first (560 µs mark, then 560 or 1690 µs space), and a stop mark. */
    private fun nec(bytes: List<Int>, leaderMark: Int, leaderSpace: Int): IrSignal {
        val out = Pulses()
        out.mark(leaderMark); out.space(leaderSpace)
        bytes.forEach { byte ->
            for (i in 0 until 8) {
                out.mark(560)
                out.space(if ((byte shr i) and 1 == 1) 1690 else 560)
            }
        }
        out.mark(560)
        return IrSignal(38_000, out.toPattern())
    }

    /** Sony SIRC: a 2400 µs header, 7 command bits and the address bits, LSB first. Sent three times, 45 ms apart. */
    private fun sony(command: Int, address: Int, addressBits: Int): IrSignal {
        val out = Pulses()
        repeat(SONY_FRAMES) { frame ->
            val start = out.total
            out.mark(2400)
            val bits = (0 until 7).map { (command shr it) and 1 } + (0 until addressBits).map { (address shr it) and 1 }
            bits.forEach { bit ->
                out.space(600)
                out.mark(if (bit == 1) 1200 else 600)
            }
            if (frame < SONY_FRAMES - 1) out.space(SONY_PERIOD - (out.total - start).toInt())
        }
        return IrSignal(40_000, out.toPattern())
    }

    /**
     * Philips RC5: 14 bi-phase bits of 1778 µs, MSB first. A 1 is space then mark, a 0 is mark then space.
     * The bits: start 1, field (inverted bit 6 of the command), toggle, 5 address bits, 6 command bits.
     */
    private fun rc5(address: Int, command: Int, toggle: Boolean): IrSignal {
        val half = 889
        val bits = mutableListOf(1, if (command and 0x40 == 0) 1 else 0, if (toggle) 1 else 0)
        for (i in 4 downTo 0) bits += (address shr i) and 1
        for (i in 5 downTo 0) bits += (command shr i) and 1
        val out = Pulses()
        bits.forEach { bit ->
            if (bit == 1) { out.space(half); out.mark(half) } else { out.mark(half); out.space(half) }
        }
        return IrSignal(36_000, out.toPattern())
    }

    /**
     * Panasonic (Kaseikyo 48-bit): a 3456/1728 µs leader, then the bytes 02 20 (the Panasonic maker code),
     * device, subdevice, command and the XOR of the last three, each LSB first (432 µs mark, then 432 or
     * 1296 µs space), and a stop mark. The low byte of [address] is the device, the high byte the subdevice.
     */
    private fun panasonic(address: Int, command: Int): IrSignal {
        val device = address and 0xFF
        val subdevice = address shr 8
        val bytes = listOf(0x02, 0x20, device, subdevice, command, device xor subdevice xor command)
        val t = 432
        val out = Pulses()
        out.mark(8 * t); out.space(4 * t)
        bytes.forEach { byte ->
            for (i in 0 until 8) {
                out.mark(t)
                out.space(if ((byte shr i) and 1 == 1) 3 * t else t)
            }
        }
        out.mark(t)
        return IrSignal(37_000, out.toPattern())
    }

    /**
     * Pronto: word 1 is the carrier period in units of 0.241246 µs. Each burst length counts carrier periods.
     * The phone sends the once sequence, then the repeat sequence once.
     * A code with only one of the two sequences at 40 kHz (the Sony carrier) sends it three times, because
     * Sony devices act only after three frames. Other codes do not repeat a full frame: a repeated power frame
     * could turn the device on and off again.
     */
    private fun pronto(words: List<Int>): IrSignal {
        val frequency = (1_000_000.0 / (words[1] * 0.241246)).toInt()
        val periodMicros = 1_000_000.0 / frequency
        val onceCount = words[2] * 2
        val once = words.subList(4, 4 + onceCount)
        val repeatSeq = words.subList(4 + onceCount, words.size)
        val sony = frequency in 39_000..41_000
        val sequence = when {
            once.isEmpty() && sony -> repeatSeq + repeatSeq + repeatSeq
            repeatSeq.isEmpty() && sony -> once + once + once
            else -> once + repeatSeq
        }
        val out = Pulses()
        sequence.forEachIndexed { i, count ->
            val micros = (count * periodMicros).toInt().coerceAtLeast(1)
            if (i % 2 == 0) out.mark(micros) else out.space(micros)
        }
        return IrSignal(frequency, out.toPattern())
    }

    /** Builds a pattern that starts with a mark and ends with a mark. Two marks or two spaces in a row join. */
    private class Pulses {
        private val list = mutableListOf<Int>()
        var total = 0L
            private set

        fun mark(micros: Int) = add(micros, mark = true)
        fun space(micros: Int) = add(micros, mark = false)

        private fun add(micros: Int, mark: Boolean) {
            if (list.isEmpty() && !mark) return // The emitter is off before the first mark anyway.
            val lastIsMark = list.size % 2 == 1
            if (list.isNotEmpty() && lastIsMark == mark) list[list.lastIndex] += micros else list += micros
            total += micros
        }

        fun toPattern(): IntArray {
            // A trailing space adds nothing but delay.
            val trimmed = if (list.size % 2 == 0) list.dropLast(1) else list
            return trimmed.toIntArray()
        }
    }
}
