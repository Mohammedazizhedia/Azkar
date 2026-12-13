package ai.bfb.azkar.domain.personal

/** Durable user-owned personal Dhikr content; separate from the packaged V11 seed. */
interface PersonalDhikrLibraryRepository {
    fun load(): PersonalDhikrLibrary
    fun save(library: PersonalDhikrLibrary)
}
