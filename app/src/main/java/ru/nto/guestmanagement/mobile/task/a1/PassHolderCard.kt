package ru.nto.guestmanagement.mobile.task.a1

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import ru.nto.guestmanagement.mobile.model.PassDetails
import java.time.format.DateTimeFormatter

@Composable
fun PassHolderCard(pass: PassDetails, modifier: Modifier = Modifier) {
    Column(modifier = modifier.padding(16.dp)) {
        Text(
            text = pass.visitor.fullName,
            modifier = Modifier.testTag("pass_holder")
        )

        val org = pass.visitor.organization
        if (!org.isNullOrBlank()) {
            Text(
                text = org,
                modifier = Modifier.testTag("pass_organization")
            )
        }

        Text(
            text = formatValidPeriod(pass),
            modifier = Modifier.testTag("pass_valid_period")
        )

        Text(
            text = formatEntriesLimit(pass.maxEntries),
            modifier = Modifier.testTag("pass_entries_limit")
        )
    }
}

private fun formatValidPeriod(pass: PassDetails): String {
    val dateFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy")
    val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

    val startDate = pass.validFrom.format(dateFormatter)
    val startTime = pass.validFrom.format(timeFormatter)
    val endDate = pass.validTo.format(dateFormatter)
    val endTime = pass.validTo.format(timeFormatter)

    return if (pass.validFrom.toLocalDate() == pass.validTo.toLocalDate()) {
        "Действует $startDate, $startTime–$endTime"
    } else {
        "Действует с $startDate $startTime по $endDate $endTime"
    }
}

private fun formatEntriesLimit(maxEntries: Int): String {
    if (maxEntries == 1) return "Разовый пропуск"

    val lastDigit = maxEntries % 10
    val lastTwoDigits = maxEntries % 100

    val word = when {
        lastDigit == 1 && lastTwoDigits != 11 -> "проход"
        lastDigit in 2..4 && lastTwoDigits !in 12..14 -> "прохода"
        else -> "проходов"
    }
    return "Лимит: $maxEntries $word"
}
