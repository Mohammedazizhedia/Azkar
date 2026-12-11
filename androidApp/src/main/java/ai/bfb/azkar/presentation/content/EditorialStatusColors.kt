package ai.bfb.azkar

import ai.bfb.azkar.domain.content.EditorialStatus
import androidx.compose.ui.graphics.Color

internal fun editorialStatusColor(status: EditorialStatus): Color = when (status) {
    ai.bfb.azkar.domain.content.EditorialStatus.VERIFIED -> Color(0xFF27865A)
    ai.bfb.azkar.domain.content.EditorialStatus.IJTIHAD -> Color(0xFF8067B8)
    ai.bfb.azkar.domain.content.EditorialStatus.USER_SUBMITTED_UNVERIFIED -> Color(0xFFB87524)
    ai.bfb.azkar.domain.content.EditorialStatus.UNDER_REVIEW -> Color(0xFF3976B8)
    ai.bfb.azkar.domain.content.EditorialStatus.REJECTED -> Color(0xFFB94C52)
}
