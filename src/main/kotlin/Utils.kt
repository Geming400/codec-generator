import com.intellij.openapi.editor.Editor
import com.intellij.openapi.editor.EditorFactory
import com.intellij.openapi.fileEditor.FileDocumentManager
import com.intellij.openapi.project.Project
import com.intellij.psi.PsiClassType
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiType
import com.intellij.psi.search.GlobalSearchScope
import com.intellij.util.concurrency.ThreadingAssertions
import kotlinx.collections.immutable.toImmutableList
import org.jetbrains.kotlin.idea.codeinsight.utils.findExistingEditor
import kotlin.reflect.KClass

val PsiType.generics: List<PsiType>
    get() {
        val classType = this as? PsiClassType ?: return emptyList()
        return classType.parameters.toImmutableList()
    }

fun PsiType.isAssignableFrom(clazz: KClass<*>, project: Project, searchScope: GlobalSearchScope): Boolean =
    this.isAssignableFrom(PsiType.getTypeByName(clazz.java.canonicalName!!, project, searchScope))

fun PsiType.canBeCastedTo(clazz: KClass<*>, project: Project, searchScope: GlobalSearchScope) =
    PsiType.getTypeByName(clazz.java.canonicalName!!, project, searchScope).isAssignableFrom(this)

fun PsiType.isConvertibleFrom(clazz: KClass<*>, project: Project, searchScope: GlobalSearchScope): Boolean =
    this.isConvertibleFrom(PsiType.getTypeByName(clazz.java.canonicalName!!, project, searchScope))

/**
 * [PsiElement.findExistingEditor] doesn't work because [NoClassDefFoundError] so
 * I just copied it
 */
fun PsiElement.findExistingEditorButItWorksIg(): Editor? {
    ThreadingAssertions.softAssertReadAccess()

    val containingFile = containingFile
    if (!containingFile.isValid) return null

    val file = containingFile?.virtualFile ?: return null
    val document = FileDocumentManager.getInstance().getDocument(file) ?: return null

    val editorFactory = EditorFactory.getInstance()
    val editors = editorFactory.getEditors(document)
    return editors.firstOrNull()
}
