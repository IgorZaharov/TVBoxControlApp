package com.tvboxremote.app

import com.tvboxremote.app.ir.IrCatalog
import com.tvboxremote.app.ir.IrCode
import com.tvboxremote.app.ir.IrEncoder
import com.tvboxremote.app.ir.IrIcon
import com.tvboxremote.app.ir.IrKey
import com.tvboxremote.app.ir.IrProtocol
import com.tvboxremote.app.ir.IrSlot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class IrTest {
    /**
     * Reads pulse-distance bits (NEC, Samsung, Panasonic) back into bytes, LSB first.
     * [start] is the index of the first bit mark. The space after each mark gives the bit.
     */
    private fun distanceBytes(pattern: IntArray, start: Int, count: Int, oneSpace: Int): List<Int> =
        (0 until count).map { b ->
            (0 until 8).sumOf { i ->
                val space = pattern[start + 1 + 2 * (b * 8 + i)]
                if (space == oneSpace) 1 shl i else 0
            }
        }

    @Test
    fun necLgPower() {
        // LG power is the well-known 0x20DF10EF: address 04, command 08.
        val code = IrCatalog.brand("lg_tv")!!.codes.getValue(IrKey.POWER)
        val s = IrEncoder.encode(code)
        assertEquals(38_000, s.frequency)
        assertEquals(9000, s.pattern[0])
        assertEquals(4500, s.pattern[1])
        assertEquals(2 + 64 + 1, s.pattern.size)
        assertEquals(listOf(0x04, 0xFB, 0x08, 0xF7), distanceBytes(s.pattern, 2, 4, 1690))
        assertEquals(560, s.pattern.last())
    }

    @Test
    fun samsungPower() {
        // Samsung power is 0xE0E040BF: address 07 sent twice, command 02.
        val s = IrEncoder.encode(IrCode.Protocol(IrProtocol.SAMSUNG, 0x07, 0x02))
        assertEquals(4500, s.pattern[0])
        assertEquals(4500, s.pattern[1])
        assertEquals(listOf(0x07, 0x07, 0x02, 0xFD), distanceBytes(s.pattern, 2, 4, 1690))
    }

    @Test
    fun necExtendedSendsBothAddressBytes() {
        val s = IrEncoder.encode(IrCode.Protocol(IrProtocol.NEC_EXTENDED, 0x1234, 0x56))
        assertEquals(listOf(0x34, 0x12, 0x56, 0xA9), distanceBytes(s.pattern, 2, 4, 1690))
    }

    @Test
    fun panasonicPower() {
        // Panasonic power is 0x400401 00BCBD: maker 02 20, device 80, subdevice 00, command 3D, check BD.
        val s = IrEncoder.encode(IrCode.Protocol(IrProtocol.PANASONIC, 0x0080, 0x3D))
        assertEquals(37_000, s.frequency)
        assertEquals(3456, s.pattern[0])
        assertEquals(1728, s.pattern[1])
        assertEquals(listOf(0x02, 0x20, 0x80, 0x00, 0x3D, 0xBD), distanceBytes(s.pattern, 2, 6, 1296))
    }

    @Test
    fun sonyPowerSendsThreeFrames45MsApart() {
        val s = IrEncoder.encode(IrCode.Protocol(IrProtocol.SONY12, 0x01, 21))
        assertEquals(40_000, s.frequency)
        // A frame: header mark, then 12 (space, mark) pairs. Three frames and the two gap spaces between them.
        val frame = 1 + 2 * 12
        assertEquals(frame * 3 + 2, s.pattern.size)
        // Command 21 = 0010101 and address 1 = 00001, LSB first: 1,0,1,0,1,0,0, 1,0,0,0,0.
        val marks = (0 until 12).map { s.pattern[2 + 2 * it] }
        assertEquals(listOf(1200, 600, 1200, 600, 1200, 600, 600, 1200, 600, 600, 600, 600), marks)
        // From the start of one frame to the start of the next is 45 ms. Frame 1 ends with a mark,
        // then comes the gap space, then the header mark of frame 2.
        val startOfSecond = s.pattern.take(frame + 1).sum()
        assertEquals(45_000, startOfSecond)
    }

    @Test
    fun rc5PhilipsStandby() {
        // System 0, command 12, toggle 0: bits 1 1 0 00000 001100.
        val s = IrEncoder.encode(IrCode.Protocol(IrProtocol.RC5, 0, 12), toggle = false)
        assertEquals(36_000, s.frequency)
        val levels = mutableListOf<Boolean>()
        // Expand the pattern back into 889 µs half bits. The first half bit (a space) is not in the pattern.
        levels += false
        s.pattern.forEachIndexed { i, t -> repeat(t / 889) { levels += i % 2 == 0 } }
        while (levels.size < 28) levels += false
        val bits = (0 until 14).map { b -> if (!levels[2 * b] && levels[2 * b + 1]) 1 else 0 }
        assertEquals(listOf(1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 0, 0), bits)
        val toggled = IrEncoder.encode(IrCode.Protocol(IrProtocol.RC5, 0, 12), toggle = true)
        assertTrue(!s.pattern.contentEquals(toggled.pattern))
    }

    @Test
    fun patternsStartAndEndWithAMark() {
        val codes = IrCatalog.brands.flatMap { it.codes.values }
        assertTrue(codes.size >= 30)
        codes.forEach { code ->
            val s = IrEncoder.encode(code)
            assertTrue("$code: odd length", s.pattern.size % 2 == 1)
            assertTrue("$code: positive times", s.pattern.all { it > 0 })
            assertTrue("$code: under 2 s", s.durationMicros < 2_000_000)
        }
    }

    // A Pronto code of NEC address 04, command 08 (LG power): 38 kHz, 34 pairs, no repeat sequence.
    private val lgPronto = buildString {
        append("0000 006D 0022 0000 0158 00AC ")
        val bytes = listOf(0x04, 0xFB, 0x08, 0xF7)
        bytes.forEach { byte -> for (i in 0 until 8) append(if ((byte shr i) and 1 == 1) "0015 0041 " else "0015 0015 ") }
        append("0015 0689")
    }

    @Test
    fun prontoParsesAndEncodes() {
        val code = IrCode.parsePronto(lgPronto)
        val s = IrEncoder.encode(code)
        assertTrue(s.frequency in 37_900..38_100)
        assertEquals(67, s.pattern.size) // The long trailing space is dropped.
        assertTrue(s.pattern[0] in 8_900..9_100)
        assertEquals(listOf(0x04, 0xFB, 0x08, 0xF7), distanceBytes(s.pattern.map { if (it > 1000) 1690 else 560 }.toIntArray(), 2, 4, 1690))
    }

    @Test
    fun prontoRepeatsOnlySonyFrames() {
        // 0x0067 is about 40.2 kHz, the Sony carrier: a single sequence goes out three times.
        assertEquals(5, IrEncoder.encode(IrCode.parsePronto("0000 0067 0001 0000 0060 0018")).pattern.size)
        assertEquals(5, IrEncoder.encode(IrCode.parsePronto("0000 0067 0000 0001 0060 0018")).pattern.size)
        // 0x006D is about 38 kHz (NEC and others): one frame only, so a power key does not toggle twice.
        assertEquals(1, IrEncoder.encode(IrCode.parsePronto("0000 006D 0001 0000 0060 0018")).pattern.size)
        assertEquals(1, IrEncoder.encode(IrCode.parsePronto("0000 006D 0000 0001 0060 0018")).pattern.size)
        // With both sequences: the once sequence, then the repeat sequence once.
        assertEquals(3, IrEncoder.encode(IrCode.parsePronto("0000 006D 0001 0001 0060 0018 0010 0018")).pattern.size)
    }

    @Test
    fun powerKeysDoNotRepeat() {
        val power = IrCatalog.brand("lg_tv")!!.codes.getValue(IrKey.POWER)
        assertTrue(!IrSlot(IrIcon.UP, power, "lg_tv", IrKey.POWER).repeats)
        val volume = IrCatalog.brand("lg_tv")!!.codes.getValue(IrKey.VOLUME_UP)
        assertTrue(IrSlot(IrIcon.VOLUME_UP, volume, "lg_tv", IrKey.VOLUME_UP).repeats)
        assertTrue(!IrSlot(IrIcon.POWER, volume).repeats)
    }

    @Test
    fun prontoRejectsBadCodes() {
        listOf(
            "",
            "0100 006D 0001 0000 0010 0010", // not a learned code
            "0000 006D 0002 0000 0010 0010", // too few words for the header
            "0000 006D 0001 0000 0010 XYZ1",
            "0000 0000 0001 0000 0010 0010",
        ).forEach { text ->
            val failed = runCatching { IrCode.parsePronto(text) }.isFailure
            assertTrue("should reject: $text", failed)
        }
    }

    @Test
    fun codesAndSlotsSurviveStorage() {
        val codes = listOf(
            IrCode.Protocol(IrProtocol.NEC, 0x04, 0x08),
            IrCode.Protocol(IrProtocol.PANASONIC, 0x0080, 0x3D),
            IrCode.parsePronto(lgPronto),
        )
        codes.forEach { assertEquals(it, IrCode.decode(it.encode())) }

        val slot = IrSlot(IrIcon.POWER, codes[0], brand = "lg_tv", key = IrKey.POWER)
        assertEquals(slot, IrSlot.decode(slot.encode(), IrSlot.defaults[0]))
        val pronto = IrSlot(IrIcon.FAN, codes[2])
        assertEquals(pronto, IrSlot.decode(pronto.encode(), IrSlot.defaults[1]))
        assertEquals(IrSlot.defaults[2], IrSlot.decode(null, IrSlot.defaults[2]))
        assertEquals(IrSlot.defaults[2], IrSlot.decode("garbage", IrSlot.defaults[2]))
        assertNull(IrCode.decode("nec:zz:08"))
    }

    @Test
    fun outOfRangeValuesAreRejected() {
        assertTrue(runCatching { IrCode.Protocol(IrProtocol.RC5, 0x20, 1) }.isFailure)
        assertTrue(runCatching { IrCode.Protocol(IrProtocol.SONY12, 1, 0x80) }.isFailure)
        assertTrue(runCatching { IrCode.Protocol(IrProtocol.NEC, 0x100, 1) }.isFailure)
    }
}
