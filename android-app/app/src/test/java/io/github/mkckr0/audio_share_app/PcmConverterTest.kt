package io.github.mkckr0.audio_share_app

import io.github.mkckr0.audio_share_app.service.PcmConverter
import org.junit.Assert.assertEquals
import org.junit.Test
import java.nio.ByteBuffer
import java.nio.ByteOrder

class PcmConverterTest {

    private fun floats(b: ByteBuffer): List<Float> {
        val f = b.order(ByteOrder.LITTLE_ENDIAN)
        return List(f.remaining() / 4) { f.getFloat() }
    }

    private fun s24(vararg v: Int): ByteBuffer {
        val b = ByteBuffer.allocate(v.size * 3).order(ByteOrder.LITTLE_ENDIAN)
        for (x in v) {
            b.put(x.toByte()); b.put((x shr 8).toByte()); b.put((x shr 16).toByte())
        }
        b.flip()
        return b
    }

    private fun s32(vararg v: Int): ByteBuffer {
        val b = ByteBuffer.allocate(v.size * 4).order(ByteOrder.LITTLE_ENDIAN)
        v.forEach { b.putInt(it) }
        b.flip()
        return b
    }

    @Test
    fun int24_values() {
        val out = floats(PcmConverter.toFloat(s24(0, 4_194_304, -4_194_304, 8_388_607, -8_388_608), PcmConverter.Source.INT24))
        assertEquals(listOf(0f, 0.5f, -0.5f, 8_388_607f / 8_388_608f, -1f), out)
    }

    @Test
    fun int32_values() {
        val out = floats(PcmConverter.toFloat(s32(0, 1 shl 30, -(1 shl 30), Int.MIN_VALUE), PcmConverter.Source.INT32))
        assertEquals(listOf(0f, 0.5f, -0.5f, -1f), out)
    }

    @Test
    fun inputPositionIsUntouched() {
        val input = s24(1, 2, 3)
        PcmConverter.toFloat(input, PcmConverter.Source.INT24)
        assertEquals(9, input.remaining())
    }

    @Test
    fun partialTrailingSampleIsIgnored() {
        val b = ByteBuffer.wrap(byteArrayOf(0, 0, 0x40, 1, 2))
        assertEquals(1, floats(PcmConverter.toFloat(b, PcmConverter.Source.INT24)).size)
    }
}
