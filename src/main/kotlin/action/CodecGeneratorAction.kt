package action

import com.intellij.psi.PsiClass
import com.intellij.psi.PsiElementFactory
import com.intellij.psi.PsiExpression
import com.intellij.psi.PsiMethod
import MessageBundle
import mapping.Mapping
import mapping.TypeToCodecResolver

class CodecGeneratorAction : AbstractCodecGeneratorAction(CodecGeneratorActionHandler())

class CodecGeneratorActionHandler : AbstractCodecGeneratorHandler(
    MessageBundle.message("action.CodecGeneratorAction.title"),
    TypeToCodecResolver.Codec,
    Mapping.CODEC,
    { "CODEC" }
) {
    override fun getCodecAdderField(
        aClass: PsiClass,
        getterMethod: PsiMethod,
        methodNameForCodec: String
    ): String {
        val retType = getterMethod.returnType!!

        val suffix = ".fieldOf(\"$methodNameForCodec\").forGetter(${aClass.name}::${getterMethod.name})"
        return if (this.codecResolver.hasBuiltinCodec(retType.canonicalText)) {
            this.codecResolver.getCorrespondingField(retType.canonicalText) + suffix
        } else {
            "${retType.canonicalText}.${this.fieldName}$suffix"
        }
    }

    override fun getCodecFieldInitializer(
        elemFactory: PsiElementFactory,
        aClass: PsiClass,
        codecFields: List<String>
    ): PsiExpression =
        elemFactory.createExpressionFromText(
            """
${Mapping.RECORD_CODEC_BUILDER}.create(instance -> instance.group(
    ${codecFields.joinToString(",\n")}
).apply(instance, ${aClass.name}::new))
            """.trimIndent(),
            aClass
        )
}
