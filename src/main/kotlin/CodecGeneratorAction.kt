package fr.geming400.codecgen

import com.intellij.codeInsight.generation.*
import com.intellij.codeInsight.generation.actions.BaseGenerateAction
import com.intellij.lang.java.JavaLanguage
import com.intellij.openapi.editor.Editor
import com.intellij.openapi.project.Project
import com.intellij.psi.JVMElementFactories
import com.intellij.psi.PsiClass
import com.intellij.psi.PsiFile
import com.intellij.psi.PsiModifier
import org.jetbrains.kotlin.idea.KotlinLanguage

class CodecGeneratorAction : BaseGenerateAction(CodecGeneratorActionHandler()) {
    override fun isValidForClass(targetClass: PsiClass): Boolean {
        return targetClass.isWritable && !targetClass.isAnnotationType
    }

    override fun isValidForFile(project: Project, editor: Editor, psiFile: PsiFile): Boolean {
        return super.isValidForFile(project, editor, psiFile) && (psiFile.language == JavaLanguage.INSTANCE || psiFile.language == KotlinLanguage.INSTANCE)
    }
}

class CodecGeneratorActionHandler : GenerateMembersHandlerBase(MessageBundle.message("action.CodecGeneratorAction.title")) {
    override fun getAllOriginalMembers(aClass: PsiClass?): Array<out ClassMember> {
        val methods = aClass!!.methods
        val array = ArrayList<ClassMember?>()
        for (method in methods) {
            if (method.hasModifierProperty(PsiModifier.STATIC)) continue
            if (method.isConstructor) continue

            array.add(PsiMethodMember(method))
        }

        return array.toArray(ClassMember.EMPTY_ARRAY)
    }

    fun createCodec(aClass: PsiClass) {
        val project = aClass.project
        val factory = JVMElementFactories.requireFactory(aClass.language, project)
        // TODO
//        val constructor = factory.createField("CODEC", PsiType.getTypeByName(""))
    }

    override fun generateMemberPrototypes(
        aClass: PsiClass,
        originalMember: ClassMember
    ): Array<out GenerationInfo> {
        return arrayOf(PsiGenerationInfo(aClass))
    }
}
