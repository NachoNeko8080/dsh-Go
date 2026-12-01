package io.github.ccch1mneyyy.dsh_app.runtime

/**
 * An Android APK on a HarmonyOS host only runs inside a compatibility container
 * (卓易通/DroiTong, Anco…): HarmonyOS NEXT has no Android runtime of its own.
 *
 * That container keeps a strict syscall allowlist and kills `ptrace` with SIGSYS
 * (measured in #24: about 40 of 461 aarch64 syscalls pass). PRoot translates by
 * tracing the guest, so it can never start the engine there. What the person sees
 * instead is `sh: 0: getcwd() failed: Function not implemented`, then
 * `exec /usr/local/bin/dsh: Bad address` and exit 126 — neither line names the
 * real cause, and retrying or freeing memory cannot change it.
 *
 * `hw_sc.build.platform.version` is set by HarmonyOS and empty on plain Android and
 * EMUI; it is the property [io.github.ccch1mneyyy.dsh_app.usage.UsagePlugin] already
 * reads for the maker's name.
 */
object CompatContainer {
    const val HARMONY = "hw_sc.build.platform.version"

    /** [readProperty] returns one system property, or null when it is not set. */
    fun detect(readProperty: (String) -> String?): Boolean = !readProperty(HARMONY).isNullOrBlank()

    /** Whether this process runs in such a container. Read once: the host cannot change. */
    val active: Boolean by lazy { detect(::property) }

    private fun property(key: String): String? = runCatching {
        Class.forName("android.os.SystemProperties")
            .getMethod("get", String::class.java)
            .invoke(null, key) as? String
    }.getOrNull()
}
