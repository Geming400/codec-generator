package fr.geming400.codecgen.mapping

import fr.geming400.codecgen.settings.PluginSettings
import kotlinx.collections.immutable.toImmutableSet

data class Mapping(private val mappingMap: Map<MappingProvider, String>) {
    companion object {
        val CODEC = Mapping("com.mojang.serialization.Codec")
        val PACKET_CODEC = Mapping("net.minecraft.network.codec.StreamCodec", "net.minecraft.network.codec.PacketCodec")
    }

    constructor(mojmapMapping: String, loomMapping: String) : this(mapOf(Pair(MappingProvider.MOJMAP, mojmapMapping), Pair(MappingProvider.LOOM, loomMapping)))
    constructor(universalMapping: String) : this(UniversalValueBindMap(MappingProvider.entries, universalMapping))

    init {
        if (this.mappingMap.any { it.value.isEmpty() })
            error("A mapping has an empty string value, this is not allowed !")
    }

    operator fun get(mapping: MappingProvider): String =
        this.mappingMap[mapping]!!

    val mojmap: String = this[MappingProvider.MOJMAP]
    val loom: String = this[MappingProvider.LOOM]

    /**
     * The actual value that's going to be used
     * @see PluginSettings
     */
    val actualValue: String = this[PluginSettings.INSTANCE.state.mapping]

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
