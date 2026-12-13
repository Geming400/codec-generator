package action

import com.intellij.codeInsight.generation.ClassMember
import com.intellij.codeInsight.generation.GenerateMembersHandlerBase
import com.intellij.codeInsight.generation.GenerationInfo
import com.intellij.codeInsight.generation.PsiGenerationInfo
import com.intellij.codeInsight.generation.PsiMethodMember
import com.intellij.psi.JavaPsiFacade
import com.intellij.psi.PsiClass
import com.intellij.psi.PsiClassType
import com.intellij.psi.PsiElementFactory
import com.intellij.psi.PsiExpression
import com.intellij.psi.PsiMethod
import com.intellij.psi.PsiModifier
import com.intellij.psi.codeStyle.CodeStyleManager
import com.intellij.psi.codeStyle.JavaCodeStyleManager
import com.intellij.psi.util.PsiUtil
import mapping.Mapping
import mapping.TypeToCodecResolver

abstract class AbstractCodecGeneratorHandler(
    chooserTitle: String,
    val codecResolver: TypeToCodecResolver,
    val codecMapping: Mapping,
    val fieldNameGetter: () -> String
) : GenerateMembersHandlerBase(chooserTitle) {
    inline val fieldName: String
        get() = this.fieldNameGetter()

    override fun getAllOriginalMembers(aClass: PsiClass): Array<out ClassMember> {
        val methods = aClass.methods
        val array = ArrayList<ClassMember?>(methods.size)
        for (method in methods) {
            if (method.hasModifierProperty(PsiModifier.STATIC)) continue
            if (method.isConstructor) continue

            array.add(PsiMethodMember(method))
        }

        return array.toArray(ClassMember.EMPTY_ARRAY)
    }

    abstract fun getCodecAdderField(aClass: PsiClass, getterMethod: PsiMethod, methodNameForCodec: String): String

    abstract fun getCodecFieldInitializer(elemFactory: PsiElementFactory, aClass: PsiClass, codecFields: List<String>): PsiExpression

    open fun getCodecFieldType(aClass: PsiClass, codecClass: PsiClass, elemFactory: PsiElementFactory, javaPsiFacade: JavaPsiFacade): PsiClassType =
        elemFactory.createType(
            codecClass,
            elemFactory.createType(aClass)
        )

    fun createCodec(aClass: PsiClass, classMembers: Array<out ClassMember> = this.getAllOriginalMembers(aClass)): GenerationInfo {
        val methods = classMembers.toList().filterIsInstance<PsiMethodMember>().map { it.element }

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
        val codecClass = javaPsiFacade.findClass(this.codecMapping.actualValue, aClass.resolveScope)!!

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

    override fun generateMemberPrototypes(
        aClass: PsiClass,
        originalMember: ClassMember
    ): Array<out GenerationInfo> =
        arrayOf(createCodec(aClass))
}