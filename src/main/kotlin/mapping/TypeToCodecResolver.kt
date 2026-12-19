@file:Suppress("PLATFORM_CLASS_MAPPED_TO_KOTLIN")

package mapping

import action.CodecGeneratorHandler
import action.removeGenerics
import canBeCastedTo
import com.intellij.openapi.editor.Editor
import com.intellij.psi.PsiClass
import com.intellij.psi.PsiMethod
import com.intellij.psi.PsiType
import com.intellij.psi.search.GlobalSearchScope
import generics
import settings.PluginSettings
import settings.PluginSettings.State.Companion.STATE_INSTANCE
import java.util.*

typealias JavaList = java.util.List<*>
typealias JavaSet = java.util.Set<*>
typealias JavaCollection = java.util.Collection<*>
typealias JavaMap = java.util.Map<*, *>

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

    fun createCodec(
        aClass: PsiClass,
        getterMethod: PsiMethod,
        editor: Editor,
        codecType: PsiType,
        methodNameForCodec: String,
        codecGenerator: CodecGeneratorHandler
    ): String


    private class CodecResolver : TypeToCodecResolver {
        companion object {
            private inline val PRIMITIVE_CODECS_CLASS
                get() = Mapping.CODEC.actualValue

            private val PRIMITIVE_RESOLVER = mapOf(
                // Primitive types
                Pair("boolean", "BOOL"),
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

        override fun createCodec(
            aClass: PsiClass,
            getterMethod: PsiMethod,
            editor: Editor,
            codecType: PsiType,
            methodNameForCodec: String,
            codecGenerator: CodecGeneratorHandler
        ): String {
            val canonicalCodecType = codecType.canonicalText.removeGenerics()

            val project = editor.project ?: return "ERROR"

            val generics = codecType.generics
            if (codecType.canBeCastedTo(JavaCollection::class, project, GlobalSearchScope.allScope(project))) {
                val isList = codecType.canBeCastedTo(JavaList::class, project, GlobalSearchScope.allScope(project))
                val suffix = if (isList) "" else "/* Properly cast the collection */"

                val elemCodec = this.createCodec(aClass, getterMethod, editor, generics.first(), methodNameForCodec, codecGenerator)
                return "${Mapping.CODEC}.list($elemCodec)" + suffix
            } else if (codecType.canBeCastedTo(JavaMap::class, project, GlobalSearchScope.allScope(project))) {
                val keyCodec = this.createCodec(aClass, getterMethod, editor, generics.first(), methodNameForCodec, codecGenerator)
                val valueCodec = this.createCodec(aClass, getterMethod, editor, generics[1], methodNameForCodec, codecGenerator)
                return "${Mapping.CODEC}.unboundedMap($keyCodec, $valueCodec)"
            }

            return if (codecGenerator.codecResolver.hasBuiltinCodec(canonicalCodecType)) {
                codecGenerator.codecResolver.getCodec(canonicalCodecType)
            } else {
                "${canonicalCodecType}.${codecGenerator.fieldName}"
            }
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
                Pair("boolean", "BOOL"),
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

        override fun createCodec(
            aClass: PsiClass,
            getterMethod: PsiMethod,
            editor: Editor,
            codecType: PsiType,
            methodNameForCodec: String,
            codecGenerator: CodecGeneratorHandler
        ): String {
            val canonicalCodecType = codecType.canonicalText.removeGenerics()
            val project = editor.project ?: return "ERROR"

            val generics = codecType.generics
            val scope = GlobalSearchScope.allScope(project)
            if (codecType.canBeCastedTo(JavaMap::class, project, scope)) {
                val collectionFactory = HashMap::class.qualifiedName + "::new"

                val keyCodec = this.createCodec(aClass, getterMethod, editor, generics.first(), methodNameForCodec, codecGenerator)
                val valueCodec = this.createCodec(aClass, getterMethod, editor, generics[1], methodNameForCodec, codecGenerator)
                return "${Mapping.PRIMITIVE_PACKET_CODEC}.${Mapping.PACKET_CODEC_MAP}($collectionFactory, $keyCodec, $valueCodec)"
            } else if (codecType.canBeCastedTo(JavaCollection::class, project, scope)) {
                val collectionFactory = if (codecType.canBeCastedTo(JavaSet::class, project, scope))
                    HashSet::class.qualifiedName + "::new"
                else
                    ArrayList::class.qualifiedName + "::new"

                val elemType = generics.first()
                val elemCodec = this.createCodec(aClass, getterMethod, editor, elemType, methodNameForCodec, codecGenerator)
                return "${Mapping.PRIMITIVE_PACKET_CODEC}.${Mapping.PACKET_CODEC_COLLECTION}($collectionFactory, $elemCodec)"
            } else if (codecType.canBeCastedTo(Optional::class, project, scope)) {
                val elemType = generics.first()
                val elemCodec = this.createCodec(aClass, getterMethod, editor, elemType, methodNameForCodec, codecGenerator)
                return "${Mapping.PRIMITIVE_PACKET_CODEC}.${Mapping.PACKET_CODEC_OPTIONAL}($elemCodec)"
            }

            return if (codecGenerator.codecResolver.hasBuiltinCodec(canonicalCodecType)) {
                codecGenerator.codecResolver.getCodec(canonicalCodecType)
            } else {
                "${canonicalCodecType}.${codecGenerator.fieldName}"
            }
        }
    }
}