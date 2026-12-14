package action

import com.intellij.codeInsight.CodeInsightActionHandler
import com.intellij.codeInsight.generation.actions.BaseGenerateAction
import com.intellij.lang.java.JavaLanguage
import com.intellij.openapi.editor.Editor
import com.intellij.openapi.project.Project
import com.intellij.psi.PsiClass
import com.intellij.psi.PsiFile
import org.jetbrains.kotlin.idea.KotlinLanguage

abstract class AbstractCodecGeneratorAction(handler: CodeInsightActionHandler) : BaseGenerateAction(handler) {
    override fun isValidForClass(targetClass: PsiClass): Boolean =
        targetClass.isWritable && !targetClass.isAnnotationType

    override fun isValidForFile(project: Project, editor: Editor, psiFile: PsiFile): Boolean =
        super.isValidForFile(project, editor, psiFile) && (psiFile.language == JavaLanguage.INSTANCE || psiFile.language == KotlinLanguage.INSTANCE)
}