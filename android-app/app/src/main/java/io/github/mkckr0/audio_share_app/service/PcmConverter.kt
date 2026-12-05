package io.github.mkckr0.audio_share_app.service

import java.nio.ByteBuffer
import java.nio.ByteOrder

// AudioTrack only takes int24/int32 from API 31, so older devices play float instead
object PcmConverter {

    enum class Source(val bytesPerSample: Int) {
        INT24(3),
        INT32(4),
    }

    private const val SCALE_24 = 1.0f / 8_388_608.0f
    private const val SCALE_32 = 1.0f / 2_147_483_648.0f

    fun toFloat(input: ByteBuffer, source: Source): ByteBuffer {
        val inBuf = input.duplicate().order(ByteOrder.LITTLE_ENDIAN)
        val count = inBuf.remaining() / source.bytesPerSample
        val out = ByteBuffer.allocate(count * Float.SIZE_BYTES).order(ByteOrder.LITTLE_ENDIAN)
        when (source) {
            Source.INT24 -> repeat(count) {
                val b0 = inBuf.get().toInt() and 0xff
                val b1 = inBuf.get().toInt() and 0xff
                val b2 = inBuf.get().toInt() // keeps the sign
                out.putFloat(((b2 shl 16) or (b1 shl 8) or b0) * SCALE_24)
            }

            Source.INT32 -> repeat(count) {
                out.putFloat(inBuf.getInt() * SCALE_32)
            }
        }
        out.flip()
        return out
    }
}
