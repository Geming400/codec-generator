package action

import com.intellij.psi.PsiClass
import com.intellij.psi.PsiElementFactory
import com.intellij.psi.PsiExpression
import com.intellij.psi.PsiMethod
import MessageBundle
import com.intellij.codeInsight.generation.OverrideImplementUtil
import com.intellij.openapi.editor.Editor
import com.intellij.openapi.project.Project
import com.intellij.psi.JavaPsiFacade
import com.intellij.psi.PsiClassType
import com.intellij.psi.PsiFile
import com.intellij.psi.search.GlobalSearchScope
import generics
import isConvertibleFrom
import mapping.Mapping
import mapping.TypeToCodecResolver
import java.util.Optional

private val CODEC_RESOLVER = TypeToCodecResolver.Codec
private val FIELD_TYPE = Mapping.CODEC
private val FIELD_NAME: () -> String
    get() = { "CODEC" }

private fun codecAdderField(
    editor: Editor,
    aClass: PsiClass,
    getterMethod: PsiMethod,
    methodNameForCodec: String,
    codecGenerator: CodecGeneratorHandler
): String {
    val isTypeOptional = getterMethod.returnType!!.isConvertibleFrom(Optional::class, editor.project!!, GlobalSearchScope.allScope(editor.project!!))

    val codecType = if (isTypeOptional)
        getterMethod.returnType!!.generics.first()
    else
        getterMethod.returnType!!


    val fieldType = if (isTypeOptional)
        "optionalFieldOf"
    else
        "fieldOf"

    val suffix = ".$fieldType(\"$methodNameForCodec\").forGetter(${aClass.name}::${getterMethod.name})"
    val codec = TypeToCodecResolver.Codec.createCodec(aClass, getterMethod, editor, codecType, methodNameForCodec, codecGenerator)
    return codec + suffix
}

private fun codecFieldType(
    aClass: PsiClass,
    codecClass: PsiClass,
    elemFactory: PsiElementFactory
) =
    elemFactory.createType(
        codecClass,
        elemFactory.createType(aClass)
    )

class CodecGeneratorAction : AbstractCodecGeneratorAction(CodecGeneratorActionHandler()) {
    override fun isValidForClass(targetClass: PsiClass): Boolean =
        super.isValidForClass(targetClass) && !targetClass.isEnum
}

class CodecGeneratorActionHandler : AbstractCodecGeneratorHandler(
    MessageBundle.message("action.CodecGeneratorAction.title"),
    CODEC_RESOLVER,
    FIELD_TYPE,
    FIELD_NAME
) {
    override fun getCodecInitializer(
        aClass: PsiClass,
        getterMethod: PsiMethod,
        methodNameForCodec: String,
        editor: Editor
    ): String = codecAdderField(editor, aClass, getterMethod, methodNameForCodec, this)

    override fun getCodecFieldType(
        aClass: PsiClass,
        codecClass: PsiClass,
        elemFactory: PsiElementFactory,
        javaPsiFacade: JavaPsiFacade
    ): PsiClassType =
        codecFieldType(aClass, codecClass, elemFactory)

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

class EnumCodecGeneratorAction : AbstractCodecGeneratorAction(EnumCodecGeneratorActionHandler()) {
    override fun isValidForClass(targetClass: PsiClass): Boolean =
        super.isValidForClass(targetClass) && targetClass.isEnum
}

class EnumCodecGeneratorActionHandler : CodecGeneratorHandler {
    override val fieldType: Mapping = FIELD_TYPE
    override val fieldNameGetter: () -> String = FIELD_NAME
    override val codecResolver: TypeToCodecResolver = CODEC_RESOLVER

    override fun getCodecInitializer(
        aClass: PsiClass,
        getterMethod: PsiMethod,
        methodNameForCodec: String,
        editor: Editor
    ): String = codecAdderField(editor, aClass, getterMethod, methodNameForCodec, this)

    override fun getCodecFieldType(
        aClass: PsiClass,
        codecClass: PsiClass,
        elemFactory: PsiElementFactory,
        javaPsiFacade: JavaPsiFacade
    ): PsiClassType = codecFieldType(aClass, codecClass, elemFactory)

    override fun getCodecFieldInitializer(
        elemFactory: PsiElementFactory,
        aClass: PsiClass,
        codecFields: List<String>
    ): PsiExpression =
        elemFactory.createExpressionFromText(
            "${Mapping.STRING_IDENTIFIABLE}.${Mapping.STRING_IDENTIFIABLE_CREATE_CODEC}(${aClass.name}::values)",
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
