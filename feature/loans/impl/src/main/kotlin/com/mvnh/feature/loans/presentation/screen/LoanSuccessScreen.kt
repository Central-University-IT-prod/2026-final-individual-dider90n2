package com.mvnh.feature.loans.presentation.screen

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mvnh.core.navigation.OnNavigateTo
import com.mvnh.core.ui.component.AnimatedCheckmark
import com.mvnh.core.ui.theme.size.dimens
import com.mvnh.core.ui.util.UiText
import com.mvnh.core.ui.util.asString
import com.mvnh.feature.applications.api.ApplicationsGraph
import com.mvnh.feature.loans.R
import com.mvnh.feature.loans.api.navigation.LoansGraph
import com.mvnh.feature.loans.api.navigation.LoansRoute

@Composable
internal fun LoanSuccessScreen(
    onNavigateTo: OnNavigateTo,
    modifier: Modifier = Modifier
) {
    BackHandler {
        onNavigateTo(LoansRoute) {
            popUpTo<LoansRoute> { inclusive = true }
        }
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.dimens.l)
        ) {
            AnimatedCheckmark(
                modifier = Modifier
                    .size(100.dp)
                    .align(Alignment.CenterHorizontally),
                strokeWidth = 16f
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(MaterialTheme.dimens.s)
            ) {
                Text(
                    text = UiText.Resource(
                        resId = R.string.application_submitted_successfully
                    ).asString(),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )

                Text(
                    text = UiText.Resource(
                        resId = R.string.track_application_status_in_the_applications_section
                    ).asString(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }

            Button(
                onClick = {
                    onNavigateTo(ApplicationsGraph) {
                        popUpTo<LoansGraph> { inclusive = true }
                    }
                },
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text(
                    text = UiText.Resource(
                        resId = R.string.go_to_applications
                    ).asString()
                )
            }
        }
    }
}