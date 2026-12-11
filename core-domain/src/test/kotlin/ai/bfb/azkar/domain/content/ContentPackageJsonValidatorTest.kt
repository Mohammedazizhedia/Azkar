package ai.bfb.azkar.domain.content

import org.junit.Assert.assertThrows
import org.junit.Test

class ContentPackageJsonValidatorTest {
    private fun validJson() = """
        {
          "schemaVersion": 1,
          "contentVersion": "1.0.0",
          "batch": {
            "id": "seed-1",
            "revision": 1,
            "status": "draft",
            "sourceDescription": "User submitted test fixture"
          },
          "dhikr": [{
            "id": "dhikr-1",
            "titleAr": "ذكر تجريبي",
            "bodyAr": "النص كما ورد",
            "editorialStatus": "user_submitted_unverified",
            "provenance": { "kind": "user_message", "batchId": "seed-1" }
          }],
          "placements": [{
            "id": "morning-1",
            "dhikrId": "dhikr-1",
            "collection": "morning",
            "position": 1,
            "repetition": { "default": 10, "options": [10, 100], "selectionPolicy": "user_selectable" }
          }]
        }
    """.trimIndent()

    @Test
    fun acceptsValidPackageAndSelectableRepetitionOptions() {
        ContentPackageJsonValidator.validate(validJson())
    }

    @Test
    fun acceptsNullableBatchMetadataWrittenByTheJsonCodec() {
        val withNullMetadata = validJson().replace(
            "\"sourceDescription\": \"User submitted test fixture\"",
            "\"sourceDescription\": \"User submitted test fixture\", \"submittedAt\": null, \"changeSummary\": null"
        )
        ContentPackageJsonValidator.validate(withNullMetadata)
    }

    @Test
    fun acceptsStructuredOccasionTriggersOnPlacements() {
        val withTrigger = validJson().replace(
            "\"position\": 1,",
            "\"position\": 1, \"occasionTriggers\": [{\"id\": \"friday\", \"type\": \"weekday\", \"weekdayIso\": 5}],"
        )
        ContentPackageJsonValidator.validate(withTrigger)
    }

    @Test
    fun rejectsMalformedStructuredOccasionTriggers() {
        val invalid = validJson().replace(
            "\"position\": 1,",
            "\"position\": 1, \"occasionTriggers\": [{\"id\": \"bad\", \"type\": \"weekday\", \"weekdayIso\": 8}],"
        )
        assertThrows(IllegalArgumentException::class.java) {
            ContentPackageJsonValidator.validate(invalid)
        }
    }

    @Test
    fun rejectsUnknownFieldsInsteadOfSilentlyIgnoringThem() {
        val invalid = validJson().replace(
            "\"contentVersion\": \"1.0.0\",",
            "\"contentVersion\": \"1.0.0\", \"unexpected\": true,"
        )
        assertThrows(IllegalArgumentException::class.java) {
            ContentPackageJsonValidator.validate(invalid)
        }
    }

    @Test
    fun rejectsInvalidStableIdentifiers() {
        val invalid = validJson().replace("\"id\": \"dhikr-1\"", "\"id\": \"Bad ID\"")
        assertThrows(IllegalArgumentException::class.java) {
            ContentPackageJsonValidator.validate(invalid)
        }
    }

    @Test
    fun rejectsDuplicateRepetitionOptions() {
        val invalid = validJson().replace("[10, 100]", "[10, 10]")
        assertThrows(IllegalArgumentException::class.java) {
            ContentPackageJsonValidator.validate(invalid)
        }
    }

    @Test
    fun rejectsFixedRepetitionWithAlternatives() {
        val invalid = validJson().replace("user_selectable", "fixed")
        assertThrows(IllegalArgumentException::class.java) {
            ContentPackageJsonValidator.validate(invalid)
        }
    }
}
