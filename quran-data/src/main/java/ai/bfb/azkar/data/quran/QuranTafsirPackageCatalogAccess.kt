package ai.bfb.azkar.data.quran

/** Public host-neutral gate for the pinned Quranpedia package IDs. */
fun isSupportedQuranpediaTafsirPackage(packageId: String): Boolean =
    QuranpediaTafsirPackageDownloadWorker.PACKAGES.containsKey(packageId)
