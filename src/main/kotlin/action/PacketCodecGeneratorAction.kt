package action

import MessageBundle
import com.intellij.codeInsight.generation.OverrideImplementUtil
import com.intellij.openapi.editor.Editor
import com.intellij.openapi.project.Project
import com.intellij.psi.*
import mapping.Mapping
import mapping.MappingProvider
import mapping.TypeToCodecResolver
import settings.PluginSettings
import settings.PluginSettings.State.Companion.STATE_INSTANCE

private val CODEC_RESOLVER = TypeToCodecResolver.PacketCodec
private val FIELD_TYPE = Mapping.PACKET_CODEC
private val FIELD_NAME: () -> String
    get() = {
        when (PluginSettings.STATE_INSTANCE.mapping) {
            MappingProvider.MOJMAP -> "STREAM_CODEC"
            MappingProvider.LOOM -> "PACKET_CODEC"
        }
    }

private fun codecAdderField(
    aClass: PsiClass,
    getterMethod: PsiMethod,
    codecGenerator: CodecGeneratorHandler
): String {
    val retType = getterMethod.returnType!!

    return if (codecGenerator.codecResolver.hasBuiltinCodec(retType.canonicalText)) {
        "${codecGenerator.codecResolver.getCorrespondingField(retType.canonicalText)}, ${aClass.name}::${getterMethod.name}"
    } else {
        "${retType.canonicalText}.${codecGenerator.fieldName}, ${aClass.name}::${getterMethod.name}"
    }
}

private fun codecFieldType(
    aClass: PsiClass,
    codecClass: PsiClass,
    elemFactory: PsiElementFactory,
    javaPsiFacade: JavaPsiFacade
): PsiClassType =
    elemFactory.createType(
        codecClass,
        elemFactory.createType(javaPsiFacade.findClass(Mapping.PACKET_CODEC_BYTEBUFFER.actualValue, aClass.resolveScope)!!),
        elemFactory.createType(aClass)
    )

class PacketCodecGeneratorAction : AbstractCodecGeneratorAction(PacketCodecGeneratorActionHandler()) {
    override fun isValidForClass(targetClass: PsiClass): Boolean =
        super.isValidForClass(targetClass) && !targetClass.isEnum
}

class PacketCodecGeneratorActionHandler : AbstractCodecGeneratorHandler(
    MessageBundle.message("action.PacketCodecGeneratorAction.title"),
    CODEC_RESOLVER,
    FIELD_TYPE,
    FIELD_NAME
) {
    override fun getCodecAdderField(
        aClass: PsiClass,
        getterMethod: PsiMethod,
        methodNameForCodec: String
    ): String = codecAdderField(aClass, getterMethod, this)

    override fun getCodecFieldType(
        aClass: PsiClass,
        codecClass: PsiClass,
        elemFactory: PsiElementFactory,
        javaPsiFacade: JavaPsiFacade
    ): PsiClassType = codecFieldType(aClass, codecClass, elemFactory, javaPsiFacade)

    override fun getCodecFieldInitializer(
        elemFactory: PsiElementFactory,
        aClass: PsiClass,
        codecFields: List<String>
    ): PsiExpression =
        elemFactory.createExpressionFromText(
            """
${Mapping.PACKET_CODEC}.${Mapping.PACKET_CODEC_TUPLE}(
${codecFields.joinToString(",\n")},
${aClass.name}::new
)""".trimIndent(),
            aClass
        )
}

class EnumPacketCodecGeneratorAction : AbstractCodecGeneratorAction(EnumPacketCodecGeneratorActionHandler()) {
    override fun isValidForClass(targetClass: PsiClass): Boolean =
        super.isValidForClass(targetClass) && targetClass.isEnum
}

class EnumPacketCodecGeneratorActionHandler : CodecGeneratorHandler {
    override val fieldType: Mapping = FIELD_TYPE
    override val fieldNameGetter: () -> String = FIELD_NAME
    override val codecResolver: TypeToCodecResolver = CODEC_RESOLVER

    override fun getCodecAdderField(
        aClass: PsiClass,
        getterMethod: PsiMethod,
        methodNameForCodec: String
    ): String = codecAdderField(aClass, getterMethod, this)

    override fun getCodecFieldType(
        aClass: PsiClass,
        codecClass: PsiClass,
        elemFactory: PsiElementFactory,
        javaPsiFacade: JavaPsiFacade
    ): PsiClassType = codecFieldType(aClass, codecClass, elemFactory, javaPsiFacade)

    override fun getCodecFieldInitializer(
        elemFactory: PsiElementFactory,
        aClass: PsiClass,
        codecFields: List<String>
    ): PsiExpression =
        elemFactory.createExpressionFromText(
            """
${Mapping.PACKET_CODEC}.${Mapping.PACKET_CODE_OF_STATIC}(
    ${Mapping.PACKET_CODEC_BYTEBUFFER}::${Mapping.PACKET_CODEC_BYTEBUFFER_WRITE_ENUM},
    buf -> buf.${Mapping.PACKET_CODEC_BYTEBUFFER_READ_ENUM}(${aClass.name}.class)
)""".trimIndent(),
            aClass
        )

    override fun invoke(
        project: Project,
        editor: Editor,
        psiFile: PsiFile
    ) {
        val aClass = OverrideImplementUtil.getContextClass(project, editor, psiFile, false)
        if (aClass != null) {
            val generationInfo = this.createCodec(aClass)
            generationInfo.insert(aClass, null, false)
        }
    }
}
