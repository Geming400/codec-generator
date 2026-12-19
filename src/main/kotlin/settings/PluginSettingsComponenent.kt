package settings

import com.intellij.ide.setToolTipText
import com.intellij.openapi.ui.ComboBox
import com.intellij.openapi.util.text.HtmlChunk
import com.intellij.ui.components.JBLabel
import com.intellij.util.ui.FormBuilder
import i18n
import mapping.MappingProvider
import javax.swing.JComponent
import javax.swing.JPanel

class PluginSettingsComponent {
    val mainPanel: JPanel
    private val mappingDropdown = ComboBox(MappingProvider.entries.toTypedArray())
    private val casingDropdown = ComboBox(Casing.entries.toTypedArray())

    init {
        this.mainPanel = FormBuilder.createFormBuilder()
            .addLabeledComponent(JBLabel(i18n("settings.PluginSettingsConfigurable.ui.currentMapping")), this.mappingDropdown, 1)
            .addLabeledComponent(JBLabel(i18n("settings.PluginSettingsConfigurable.ui.currentCasing")), this.casingDropdown, 1)
            .addComponentFillVertically(JPanel(), 0)
            .panel

        this.casingDropdown.setToolTipText(HtmlChunk.text(i18n("settings.PluginSettingsConfigurable.ui.currentCasing.tooltip")))
    }

    val preferredFocusedComponent: JComponent = this.mappingDropdown

    var currentMapping: MappingProvider
        get() = this.mappingDropdown.item
        set(mapping) {
            this.mappingDropdown.item = mapping
        }

    var currentCasing: Casing
        get() = this.casingDropdown.item
        set(casing) {
            this.casingDropdown.item = casing
        }

    fun copyToState(state: PluginSettings.State) {
        state.mapping = this.currentMapping
        state.codecNameCasing = this.currentCasing
    }

    fun reset(state: PluginSettings.State) {
        this.currentMapping = state.mapping
        this.currentCasing = state.codecNameCasing
    }
}