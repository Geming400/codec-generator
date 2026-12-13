package action

import com.intellij.psi.PsiClass
import com.intellij.psi.PsiElementFactory
import com.intellij.psi.PsiExpression
import com.intellij.psi.PsiMethod
import MessageBundle
import com.intellij.psi.JavaPsiFacade
import com.intellij.psi.PsiClassType
import mapping.Mapping
import mapping.MappingProvider
import mapping.TypeToCodecResolver
import settings.PluginSettings
import settings.PluginSettings.State.Companion.STATE_INSTANCE

class PacketCodecGeneratorAction : AbstractCodecGeneratorAction(PacketCodecGeneratorActionHandler())

class PacketCodecGeneratorActionHandler : AbstractCodecGeneratorHandler(
    MessageBundle.message("action.PacketCodecGeneratorAction.title"),
    TypeToCodecResolver.PacketCodec,
    Mapping.PACKET_CODEC,
    {
        when (PluginSettings.STATE_INSTANCE.mapping) {
            MappingProvider.MOJMAP -> "STREAM_CODEC"
            MappingProvider.LOOM -> "PACKET_CODEC"
        }
    }
) {
    override fun getCodecAdderField(
        aClass: PsiClass,
        getterMethod: PsiMethod,
        methodNameForCodec: String
    ): String {
        val retType = getterMethod.returnType!!

        return if (this.codecResolver.hasBuiltinCodec(retType.canonicalText)) {
            "${this.codecResolver.getCorrespondingField(retType.canonicalText)}, ${aClass.name}::${getterMethod.name}"
        } else {
            "${retType.canonicalText}.${this.fieldName}, ${aClass.name}::${getterMethod.name}"
        }
    }

    override fun getCodecFieldType(
        aClass: PsiClass,
        codecClass: PsiClass,
        elemFactory: PsiElementFactory,
        javaPsiFacade: JavaPsiFacade
    ): PsiClassType =
        elemFactory.createType(
            codecClass,
            elemFactory.createType(javaPsiFacade.findClass(Mapping.PACKET_CODE_BYTEBUFFER.actualValue, aClass.resolveScope)!!),
            elemFactory.createType(aClass)
        )

    override fun getCodecFieldInitializer(
        elemFactory: PsiElementFactory,
        aClass: PsiClass,
        codecFields: List<String>
    ): PsiExpression =
        elemFactory.createExpressionFromText(
            """
${this.codecMapping}.${Mapping.PACKET_CODEC_TUPLE}(
    ${codecFields.joinToString(",\n")},
    ${aClass.name}::new
)""".trimIndent(),
            aClass
        )
}
