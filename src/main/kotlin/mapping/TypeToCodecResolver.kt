package mapping

import settings.PluginSettings
import settings.PluginSettings.State.Companion.STATE_INSTANCE

/**
 * A [TypeToCodecResolver] is used to transform a type into the
 * fully qualified name of a field representing its codec
 * @see Codec
 * @see PacketCodec
 */
interface TypeToCodecResolver {
    companion object {
        val Codec: TypeToCodecResolver = CodecResolver()
        val PacketCodec: TypeToCodecResolver = PacketCodecResolver()
    }

    /**
     * The resolvers in the format `type: codec field`
     */
    val resolvers: Map<String, String>

    /**
     * Gets the fully qualified name for the field representing
     * the built-in codec for [type]
     * @throws NullPointerException if the given [type] has no associations
     * with any codec inside this resolver
     * @see hasBuiltinCodec
     */
    fun getCodec(type: String): String = this.resolvers[type]!!

    /**
     * Checks if this [TypeToCodecResolver] contains a built-in codec
     * for [type]
     * @see getCodec
     */
    fun hasBuiltinCodec(type: String): Boolean =
        type in this.resolvers


    private class CodecResolver : TypeToCodecResolver {
        companion object {
            private inline val PRIMITIVE_CODECS_CLASS
                get() = Mapping.CODEC.actualValue

            private val PRIMITIVE_RESOLVER = mapOf(
                // Primitive types
                Pair("bool", "BOOL"),
                Pair("java.lang.Boolean", "BOOL"),
                Pair("byte", "BYTE"),
                Pair("java.lang.Byte", "BYTE"),
                Pair("int", "INT"),
                Pair("java.lang.Integer", "INT"),
                Pair("short", "SHORT"),
                Pair("java.lang.Short", "SHORT"),
                Pair("long", "LONG"),
                Pair("java.lang.Long", "LONG"),
                Pair("double", "DOUBLE"),
                Pair("java.lang.Double", "DOUBLE"),
                Pair("java.lang.String", "STRING")
            )

            private val MOJMAP_RESOLVER = mapOf(
                Pair("java.util.UUID", "net.minecraft.core.UUIDUtil.CODEC")
            )

            private val LOOM_RESOLVER = mapOf(
                Pair("java.util.UUID", "net.minecraft.util.Uuids.CODEC")
            )

            private fun getPrimitiveName(type: String) =
                "$PRIMITIVE_CODECS_CLASS.${type.uppercase()}"
        }

        override val resolvers: Map<String, String>
            get() =
                when (PluginSettings.STATE_INSTANCE.mapping) {
                    MappingProvider.MOJMAP -> MOJMAP_RESOLVER + PRIMITIVE_RESOLVER.mapValues { getPrimitiveName(it.value) }
                    MappingProvider.LOOM -> LOOM_RESOLVER + PRIMITIVE_RESOLVER.mapValues { getPrimitiveName(it.value) }
                }
    }

    private class PacketCodecResolver : TypeToCodecResolver {
        companion object {
            private inline val PRIMITIVE_PACKET_CODECS_CLASS
                get() = Mapping.PRIMITIVE_PACKET_CODEC.actualValue

            private const val MOJMAP_PACKET_CODEC_PACKAGE = "net.minecraft.network.codec.ByteBufCodecs"
            private const val LOOM_PACKET_CODEC_PACKAGE = "net.minecraft.network.codec.PacketCodecs"

            private val PRIMITIVE_RESOLVER = mapOf(
                // Primitive types
                Pair("bool", "BOOL"),
                Pair("java.lang.Boolean", "BOOL"),
                Pair("byte", "BYTE"),
                Pair("java.lang.Byte", "BYTE"),
                Pair("int", "INTEGER"),
                Pair("java.lang.Integer", "INTEGER"),
                Pair("short", "SHORT"),
                Pair("java.lang.Short", "SHORT"),
                Pair("long", "LONG"),
                Pair("java.lang.Long", "LONG"),
                Pair("double", "DOUBLE"),
                Pair("java.lang.Double", "DOUBLE"),
                Pair("java.lang.String", "STRING")
            )

            private val MOJMAP_RESOLVER = mapOf(
                Pair("java.util.UUID", "net.minecraft.core.UUIDUtil.PACKET_CODEC")
            )

            private val LOOM_RESOLVER = mapOf(
                Pair("java.util.UUID", "net.minecraft.util.Uuids.STREAM_CODEC")
            )

            private fun getPrimitiveName(type: String) =
                "$PRIMITIVE_PACKET_CODECS_CLASS.${type.uppercase()}"

            private fun getMojmapName(type: String) =
                "$MOJMAP_PACKET_CODEC_PACKAGE.${type.uppercase()}"

            private fun getLoomName(type: String) =
                "$LOOM_PACKET_CODEC_PACKAGE.${type.uppercase()}"
        }

        override val resolvers: Map<String, String>
            get() =
                when (PluginSettings.STATE_INSTANCE.mapping) {
                    MappingProvider.MOJMAP -> MOJMAP_RESOLVER + PRIMITIVE_RESOLVER.mapValues { getPrimitiveName(it.value) }
                    MappingProvider.LOOM -> LOOM_RESOLVER + PRIMITIVE_RESOLVER.mapValues { getPrimitiveName(it.value) }
                }
    }
}