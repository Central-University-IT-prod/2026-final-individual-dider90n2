package com.mvnh.feature.loans.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.mvnh.core.ui.component.ContentSection
import com.mvnh.core.ui.theme.size.dimens
import com.mvnh.core.ui.util.UiText
import com.mvnh.feature.loans.R
import com.mvnh.feature.loans.presentation.model.LoanAdvantageUi
import com.mvnh.feature.loans.presentation.model.LoanAttributeUi
import kotlinx.collections.immutable.ImmutableList

@Composable
internal fun ProductInfoApplicationStep(
    advantages: ImmutableList<LoanAdvantageUi>,
    attributes: ImmutableList<LoanAttributeUi>,
    requirements: ImmutableList<UiText>,
    modifier: Modifier = Modifier
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.dimens.l),
        modifier = modifier
    ) {
        ContentSection(
            title = UiText.Resource(R.string.advantages),
            modifier = Modifier.fillMaxWidth(),
            content = { LoanAdvantagesList(advantages) }
        )
        ContentSection(
            title = UiText.Resource(R.string.terms),
            modifier = Modifier.fillMaxWidth(),
            content = { LoanAttributesSection(attributes) }
        )
        ContentSection(
            title = UiText.Resource(R.string.requirements),
            modifier = Modifier.fillMaxWidth(),
            content = { LoanRequirementsBlock(requirements) }
        )
    }
}