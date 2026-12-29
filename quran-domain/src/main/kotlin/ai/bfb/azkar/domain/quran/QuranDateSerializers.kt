package ai.bfb.azkar.domain.quran

import java.time.LocalDate
import java.time.LocalTime
import kotlinx.serialization.KSerializer
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.descriptors.nullable
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder

object QuranLocalDateSerializer : KSerializer<LocalDate> {
    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("QuranLocalDate", PrimitiveKind.STRING)
    override fun serialize(encoder: Encoder, value: LocalDate) = encoder.encodeString(value.toString())
    override fun deserialize(decoder: Decoder): LocalDate =
        runCatching { LocalDate.parse(decoder.decodeString()) }
            .getOrElse { throw IllegalArgumentException("Invalid stored Quran date.", it) }
}

object QuranLocalTimeSerializer : KSerializer<LocalTime> {
    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("QuranLocalTime", PrimitiveKind.STRING)
    override fun serialize(encoder: Encoder, value: LocalTime) = encoder.encodeString(value.toString())
    override fun deserialize(decoder: Decoder): LocalTime =
        runCatching { LocalTime.parse(decoder.decodeString()) }
            .getOrElse { throw IllegalArgumentException("Invalid stored Quran time.", it) }
}

object QuranNullableLocalDateSerializer : KSerializer<LocalDate?> {
    override val descriptor: SerialDescriptor = QuranLocalDateSerializer.descriptor.nullable
    override fun serialize(encoder: Encoder, value: LocalDate?) {
        if (value == null) encoder.encodeNull() else QuranLocalDateSerializer.serialize(encoder, value)
    }
    override fun deserialize(decoder: Decoder): LocalDate? =
        if (decoder.decodeNotNullMark()) QuranLocalDateSerializer.deserialize(decoder)
        else { decoder.decodeNull(); null }
}

object QuranNullableLocalTimeSerializer : KSerializer<LocalTime?> {
    override val descriptor: SerialDescriptor = QuranLocalTimeSerializer.descriptor.nullable
    override fun serialize(encoder: Encoder, value: LocalTime?) {
        if (value == null) encoder.encodeNull() else QuranLocalTimeSerializer.serialize(encoder, value)
    }
    override fun deserialize(decoder: Decoder): LocalTime? =
        if (decoder.decodeNotNullMark()) QuranLocalTimeSerializer.deserialize(decoder)
        else { decoder.decodeNull(); null }
}
