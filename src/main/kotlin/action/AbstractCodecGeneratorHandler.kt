package action

import com.intellij.codeInsight.generation.ClassMember
import com.intellij.codeInsight.generation.GenerateMembersHandlerBase
import com.intellij.codeInsight.generation.GenerationInfo
import com.intellij.codeInsight.generation.PsiMethodMember
import com.intellij.psi.PsiClass
import com.intellij.psi.PsiModifier
import mapping.Mapping
import mapping.TypeToCodecResolver

abstract class AbstractCodecGeneratorHandler(
    chooserTitle: String,
    override val codecResolver: TypeToCodecResolver,
    override val fieldType: Mapping,
    override val fieldNameGetter: () -> String
) : GenerateMembersHandlerBase(chooserTitle), CodecGeneratorHandler {
    override fun getAllOriginalMembers(aClass: PsiClass): Array<out ClassMember> {
        val methods = aClass.methods.toList() + aClass.supers.flatMap { it.methods.toList() }
        val array = ArrayList<ClassMember?>(methods.size)
        for (method in methods) {
            if (method.hasModifierProperty(PsiModifier.STATIC)) continue
            if (method.isConstructor) continue

            array.add(PsiMethodMember(method))
        }

        return array.toArray(ClassMember.EMPTY_ARRAY)
    }

    override fun generateMemberPrototypes(
        aClass: PsiClass,
        originalMember: ClassMember
    ): Array<out GenerationInfo> =
        arrayOf(this.createCodec(aClass, this.getAllOriginalMembers(aClass)))
}