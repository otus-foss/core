import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.Project
import org.gradle.api.artifacts.component.ModuleComponentIdentifier
import org.gradle.api.artifacts.result.ResolvedComponentResult
import org.gradle.api.artifacts.result.ResolvedDependencyResult
import org.gradle.api.artifacts.result.UnresolvedDependencyResult
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.SetProperty
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.TaskAction
import org.gradle.kotlin.dsl.register

/** The task's name in each module that reports, which [CONTAINED_ARTIFACTS_FILE] in its build folder holds. */
internal const val CONTAINED_ARTIFACTS_TASK = "containedArtifacts"
internal const val CONTAINED_ARTIFACTS_FILE = "contained-artifacts.txt"

/** Writes the published artifacts a build contains, one group:name:version per line. */
abstract class ContainedArtifacts : DefaultTask() {
    @get:Input
    abstract val artifacts: SetProperty<String>

    @get:OutputFile
    abstract val report: RegularFileProperty

    @TaskAction
    fun write() {
        report.get().asFile.writeText(artifacts.get().sorted().joinToString("\n", postfix = "\n"))
    }
}

/**
 * Registers [ContainedArtifacts] for what [configuration] resolves to. It reads the dependency graph
 * only, so it downloads no libraries.
 */
internal fun Project.reportContainedArtifacts(configuration: String) {
    tasks.register<ContainedArtifacts>(CONTAINED_ARTIFACTS_TASK) {
        val root = configurations.named(configuration).flatMap { it.incoming.resolutionResult.rootComponent }
        artifacts.set(root.map(::publishedArtifacts))
        report.set(layout.buildDirectory.file(CONTAINED_ARTIFACTS_FILE))
    }
}

private fun publishedArtifacts(root: ResolvedComponentResult): Set<String> {
    val seen = mutableSetOf<ResolvedComponentResult>()
    val waiting = ArrayDeque(listOf(root))
    while (waiting.isNotEmpty()) {
        val component = waiting.removeFirst()
        if (seen.add(component)) {
            // A list without the dependency that failed would pass the check while leaving it out.
            component.dependencies.filterIsInstance<UnresolvedDependencyResult>().firstOrNull()?.let {
                throw GradleException("Unresolved dependency ${it.attempted.displayName}", it.failure)
            }
            waiting += component.dependencies.filterIsInstance<ResolvedDependencyResult>().map { it.selected }
        }
    }
    return seen
        .map { it.id }
        .filterIsInstance<ModuleComponentIdentifier>()
        .map { it.displayName }
        .toSet()
}
