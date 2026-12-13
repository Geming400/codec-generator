package settings

import com.intellij.openapi.ui.ComboBox
import com.intellij.ui.components.JBLabel
import com.intellij.util.ui.FormBuilder
import i18n
import mapping.MappingProvider
import javax.swing.JComponent
import javax.swing.JPanel

class PluginSettingsComponent {
    val panel: JPanel
    private val mappingDropdown = ComboBox(MappingProvider.entries.toTypedArray())

    init {
        this.panel = FormBuilder.createFormBuilder()
            .addLabeledComponent(JBLabel(i18n("settings.PluginSettingsConfigurable.ui.currentMapping")), mappingDropdown, 1)
            .addComponentFillVertically(JPanel(), 0)
            .panel
    }

    val preferredFocusedComponent: JComponent = this.mappingDropdown

    var currentMapping: MappingProvider
        get() = mappingDropdown.item
        set(mapping) {
            mappingDropdown.item = mapping
        }

    fun copyToState(state: PluginSettings.State) {
        state.mapping = this.currentMapping
    }

    fun reset(state: PluginSettings.State) {
        this.currentMapping = state.mapping
    }
}