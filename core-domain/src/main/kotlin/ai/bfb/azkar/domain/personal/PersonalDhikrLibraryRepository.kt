package ai.bfb.azkar.domain.personal

/** Durable user-owned personal Dhikr content; separate from the packaged V12 encyclopedia source. */
interface PersonalDhikrLibraryRepository {
    fun load(): PersonalDhikrLibrary
    fun save(library: PersonalDhikrLibrary)
}
