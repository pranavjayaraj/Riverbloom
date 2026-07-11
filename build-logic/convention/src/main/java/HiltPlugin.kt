import Constants.IMPLEMENTATION
import Constants.KSP
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies
import base.plugins.libs

class HiltPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            with(pluginManager) {
                // KSP (not KAPT) runs the Dagger/Hilt processor: its symbol reader tracks the
                // Kotlin compiler, so it consumes newer Kotlin metadata (e.g. LiteRT-LM's) that
                // KAPT's bundled kotlinx-metadata cannot.
                apply("com.google.devtools.ksp")

                dependencies {
                    add(IMPLEMENTATION, libs.findLibrary("hilt-core").get())
                    add(KSP, libs.findLibrary("hilt-compiler").get())
                }

                // For Android modules, also wire the Hilt Android plugin + runtime.
                withPlugin("com.android.base") {
                    apply("com.google.dagger.hilt.android")
                    dependencies {
                        add(IMPLEMENTATION, libs.findLibrary("hilt-base").get())
                        add(KSP, libs.findLibrary("hilt-androidxCompiler").get())
                    }
                }
            }
        }
    }
}
