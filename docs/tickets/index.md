# One record per ticket: what changed and how it was checked

* [PGAPP-0006: Remove the Maven repository that no longer exists](PGAPP-0006-remove-dead-maven-repository.md) - The build listed the Compose dev Maven repository on maven.pkg.jetbrains.space first, and that host no longer resolves.
* [PGAPP-0007: The build runs on JDK 17 whatever JDK launches Gradle](PGAPP-0007-gradle-daemon-jdk-17.md) - Android lint and compilation failed in JdkImageTransform when Gradle was started with JDK 21, because Android Gradle Plugin 8.1.4 does not support it and nothing pinned the JVM.
* [PGAPP-0008: Stop tracking generated and machine-specific files](PGAPP-0008-untrack-generated-files.md) - The repository tracked 148 Gradle cache files, two Xcode user-state files and local.properties, so every build left the working tree dirty.
* [PGAPP-0009: Documentation matches the repository](PGAPP-0009-documentation-matches-repository.md) - The README and the contributing guide stated things the repository contradicts: an MIT license, Kotlin 2.0.0, fixed 'build passing' badges, MVVM, a finished MVP and links to a previous owner.
* [PGAPP-0012: Android runs the shared app instead of a greeting](PGAPP-0012-android-shared-app-root.md) - Android showed a template greeting while desktop and iOS each kept their own copy of the app root; the root now lives once in commonMain and all three call it.
