package settings

import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.components.PersistentStateComponent
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage
import mapping.MappingProvider

@State(
    name = "fr.geming400.codecgen.settings",
    storages = [Storage("CodecGeneratorSettings.xml")]
)
class PluginSettings : PersistentStateComponent<PluginSettings.State> {
    companion object {
        val INSTANCE: PluginSettings
            get() = ApplicationManager.getApplication()
                .getService(PluginSettings::class.java)
    }

    @get:JvmName("getStateFromKT")
    var state: State = State()
        private set

    override fun getState(): PluginSettings.State = this.state

    override fun loadState(state: PluginSettings.State) {
        this.state = state
    }

    data class State(var mapping: MappingProvider = MappingProvider.MOJMAP, var codecNameCasing: Casing = Casing.SNAKE_CASE) {
        companion object {
            inline val PluginSettings.Companion.STATE_INSTANCE: State
                get() = INSTANCE.state
        }
    }
}