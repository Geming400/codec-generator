package fr.geming400.codecgen.settings

import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.components.PersistentStateComponent
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage
import fr.geming400.codecgen.mapping.MappingProvider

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

    fun reset() {
        this.state.reset()
    }

    data class State(var mapping: MappingProvider = MappingProvider.MOJMAP) {
        fun reset() {
            val original = State()
            this.mapping = original.mapping
        }
    }
}