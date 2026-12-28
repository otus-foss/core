package com.otusfoss.core.storage

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.io.IOException
import platform.Foundation.NSApplicationSupportDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSFileProtectionCompleteUntilFirstUserAuthentication
import platform.Foundation.NSFileProtectionKey
import platform.Foundation.NSSearchPathForDirectoriesInDomains
import platform.Foundation.NSURL
import platform.Foundation.NSURLIsExcludedFromBackupKey
import platform.Foundation.NSUserDomainMask

/** The folder [name] in Application Support, made ready by [preparePrivateFolder]. */
public fun privateFolder(name: String): String {
    val support = NSSearchPathForDirectoriesInDomains(NSApplicationSupportDirectory, NSUserDomainMask, true)
    return "${support.first()}/$name".also(::preparePrivateFolder)
}

/**
 * Creates the folder at [path] when it is missing, with a protection class that files made inside
 * take, readable only after the first unlock, and every time keeps it out of backups.
 */
@OptIn(ExperimentalForeignApi::class)
public fun preparePrivateFolder(path: String) {
    val protection = mapOf<Any?, Any?>(NSFileProtectionKey to NSFileProtectionCompleteUntilFirstUserAuthentication)
    val ready =
        // With intermediate folders on, this succeeds for a folder that exists.
        NSFileManager.defaultManager.createDirectoryAtPath(path, true, protection, null) &&
            NSURL.fileURLWithPath(path).setResourceValue(true, NSURLIsExcludedFromBackupKey, null)
    if (!ready) throw IOException("Cannot prepare $path")
}
