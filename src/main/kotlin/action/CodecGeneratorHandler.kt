package action

import com.intellij.codeInsight.CodeInsightActionHandler
import com.intellij.codeInsight.generation.ClassMember
import com.intellij.codeInsight.generation.GenerationInfo
import com.intellij.codeInsight.generation.PsiGenerationInfo
import com.intellij.codeInsight.generation.PsiMethodMember
import com.intellij.psi.*
import com.intellij.psi.codeStyle.CodeStyleManager
import com.intellij.psi.codeStyle.JavaCodeStyleManager
import com.intellij.psi.util.PsiUtil
import mapping.Mapping
import mapping.TypeToCodecResolver

interface CodecGeneratorHandler : CodeInsightActionHandler {
    val fieldType: Mapping
    val fieldNameGetter: () -> String
    val codecResolver: TypeToCodecResolver

    val fieldName: String
        get() = this.fieldNameGetter()

    fun getCodecAdderField(aClass: PsiClass, getterMethod: PsiMethod, methodNameForCodec: String): String

    fun getCodecFieldInitializer(elemFactory: PsiElementFactory, aClass: PsiClass, codecFields: List<String>): PsiExpression

    fun getCodecFieldType(aClass: PsiClass, codecClass: PsiClass, elemFactory: PsiElementFactory, javaPsiFacade: JavaPsiFacade): PsiClassType =
        elemFactory.createType(codecClass)

    fun createCodec(aClass: PsiClass, classMembers: Array<out ClassMember>? = null): GenerationInfo {
        val methods = classMembers?.toList()?.filterIsInstance<PsiMethodMember>()?.map { it.element } ?: emptyList()

        val project = aClass.project

        val codecFields = mutableListOf<String>()
        methods.forEach { getterMethod ->
            val methodName = getterMethod.name
            val methodNameWithoutBloat = methodName.replace("get", "").replace("is", "").replace("has", "")
            val methodNameForCodec = methodNameWithoutBloat.first().lowercase() + methodNameWithoutBloat.slice(1..<methodNameWithoutBloat.length)

            codecFields.add(this.getCodecAdderField(aClass, getterMethod, methodNameForCodec))
        }

        val factory = PsiElementFactory.getInstance(project)
        val javaPsiFacade = JavaPsiFacade.getInstance(project)
        val codecClass = javaPsiFacade.findClass(this.fieldType.actualValue, aClass.resolveScope)!!

        val type = this.getCodecFieldType(aClass, codecClass, factory, javaPsiFacade)

        val codecField = factory.createField(this.fieldName, type)
        PsiUtil.setModifierProperty(codecField, PsiModifier.PUBLIC, true)
        PsiUtil.setModifierProperty(codecField, PsiModifier.STATIC, true)
        PsiUtil.setModifierProperty(codecField, PsiModifier.FINAL, true)

        val initializer = this.getCodecFieldInitializer(factory, aClass, codecFields)
        JavaCodeStyleManager.getInstance(project).shortenClassReferences(initializer)
        CodeStyleManager.getInstance(project).reformat(initializer)
        codecField.initializer = initializer

        return PsiGenerationInfo(codecField, true)
    }
}