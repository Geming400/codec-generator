package fr.geming400.codecgen.settings

import com.intellij.openapi.options.Configurable
import com.intellij.openapi.util.NlsContexts
import fr.geming400.codecgen.MessageBundle
import org.jetbrains.annotations.Nls
import javax.swing.JComponent

class PluginSettingsConfigurable : Configurable {
    private var _settingsComponent: PluginSettingsComponent? = null
    private val settingsComponent
        get() = this._settingsComponent!!

    @Nls(capitalization = Nls.Capitalization.Title)
    @NlsContexts.ConfigurableName
    override fun getDisplayName(): String = MessageBundle.message("settings.PluginSettingsConfigurable.displayName")

    override fun getPreferredFocusedComponent(): JComponent {
        return this.settingsComponent.preferredFocusedComponent
    }

    override fun createComponent(): JComponent {
        this._settingsComponent = PluginSettingsComponent()
        return this.settingsComponent.panel
    }

    override fun isModified(): Boolean {
        val state = PluginSettings.INSTANCE.getState()
        return this.settingsComponent.currentMapping == state.mapping
    }

    override fun apply() {
        val state = PluginSettings.INSTANCE.getState()
        state.mapping = this.settingsComponent.currentMapping
    }

    override fun reset() =
        PluginSettings.INSTANCE.reset()

    override fun disposeUIResources() {
        this._settingsComponent = null
    }
}