package fr.geming400.codecgen.mapping

enum class MappingProvider(val mappingName: String) {
    MOJMAP("Mojmap"),
    LOOM("Loom");

    override fun toString() = this.mappingName
}