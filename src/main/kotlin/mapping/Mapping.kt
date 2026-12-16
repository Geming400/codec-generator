package mapping

import settings.PluginSettings
import kotlinx.collections.immutable.toImmutableSet

data class Mapping(private val mappingMap: Map<MappingProvider, String>) {
    companion object {
        val CODEC = Mapping("com.mojang.serialization.Codec")
        val RECORD_CODEC_BUILDER = Mapping("com.mojang.serialization.codecs.RecordCodecBuilder")
        val STRING_IDENTIFIABLE = Mapping("net.minecraft.util.StringRepresentable", "net.minecraft.util.StringIdentifiable")
        val STRING_IDENTIFIABLE_CREATE_CODEC = Mapping("fromEnum", "createCodec")

        val PACKET_CODEC = Mapping("net.minecraft.network.codec.StreamCodec", "net.minecraft.network.codec.PacketCodec")
        val PRIMITIVE_PACKET_CODEC = Mapping("net.minecraft.network.codec.ByteBufCodecs", "net.minecraft.network.codec.PacketCodecs")
        val PACKET_CODEC_COLLECTION = Mapping("collection")
        val PACKET_CODEC_MAP = Mapping("map")
        val PACKET_CODEC_OPTIONAL = Mapping("optional")
        val PACKET_CODEC_TUPLE = Mapping("composite", "tuple")
        val PACKET_CODEC_BYTEBUFFER = Mapping("net.minecraft.network.FriendlyByteBuf", "net.minecraft.network.PacketByteBuf")
        val PACKET_CODE_OF_STATIC = Mapping("of", "ofStatic")
        val PACKET_CODEC_BYTEBUFFER_WRITE_ENUM = Mapping("writeEnum", "writeEnumConstant")
        val PACKET_CODEC_BYTEBUFFER_READ_ENUM = Mapping("readEnum", "readEnumConstant")
    }

    constructor(mojmapMapping: String, loomMapping: String) : this(mapOf(Pair(MappingProvider.MOJMAP, mojmapMapping), Pair(MappingProvider.LOOM, loomMapping)))
    constructor(universalMapping: String) : this(UniversalValueBindMap(MappingProvider.entries, universalMapping))

    init {
        if (this.mappingMap.any { it.value.isEmpty() })
            error("A mapping has an empty string value, this is not allowed !")
    }

    operator fun get(mapping: MappingProvider): String =
        this.mappingMap[mapping]!!

    override fun toString(): String = this.actualValue

    val mojmap: String = this[MappingProvider.MOJMAP]
    val loom: String = this[MappingProvider.LOOM]

    /**
     * The actual value that's going to be used
     * @see PluginSettings
     */
    val actualValue: String by lazy { this[PluginSettings.INSTANCE.state.mapping] }

    private class UniversalValueBindMap<K, V>(keys: Collection<K>, private val value: V) : Map<K, V> {
        override val keys: Set<K> = keys.toImmutableSet()

        override val size: Int = this.keys.size

        override val values: Collection<V>
            get() {
                val set = mutableSetOf<V>()
                for (i in 0..this.size)
                    set.add(this.value)

                return set.toImmutableSet()
            }

        override val entries: Set<Map.Entry<K, V>>
            get() {
                val set = mutableSetOf<Map.Entry<K, V>>()
                for (key in this.keys)
                    set.add(MapEntry(key, this.value))

                return set.toImmutableSet()
            }

        override fun isEmpty(): Boolean = false

        override fun containsKey(key: K): Boolean = true

        override fun containsValue(value: V): Boolean = value == this.value

        override fun get(key: K): V = this.value

        private data class MapEntry<K, V>(override val key: K, override val value: V) : Map.Entry<K, V>
    }
}
