package settings

import com.intellij.openapi.options.Configurable
import com.intellij.openapi.util.NlsContexts
import MessageBundle
import settings.PluginSettings.State.Companion.STATE_INSTANCE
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
        return this.settingsComponent.mainPanel
    }

    override fun isModified(): Boolean {
        val state = PluginSettings.STATE_INSTANCE
        return this.settingsComponent.currentMapping != state.mapping && this.settingsComponent.currentCasing != state.codecNameCasing
    }

    override fun apply() =
        this.settingsComponent.copyToState(PluginSettings.STATE_INSTANCE)

    override fun reset() =
        this.settingsComponent.reset(PluginSettings.STATE_INSTANCE)

    override fun disposeUIResources() {
        this._settingsComponent = null
    }
}