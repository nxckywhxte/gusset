package io.gusset.javafx

import org.gradle.api.provider.ListProperty
import org.gradle.api.provider.Property

interface GussetJavaFxExtension {

    /** JavaFX modules to add, e.g. "javafx.base", "javafx.controls". */
    val modules: ListProperty<String>

    /** When true, dependencies go to the api configuration: JavaFX types leak into public signatures. */
    val exported: Property<Boolean>
}
