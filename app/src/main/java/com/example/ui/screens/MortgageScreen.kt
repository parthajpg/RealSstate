package com.example.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.MortgageCalculation
import com.example.ui.components.MortgageCalculatorCard
import com.example.ui.theme.Slate900
import com.example.ui.theme.Teal600

@Composable
fun MortgageScreen(
    mortgageCalculation: MortgageCalculation,
    onUpdateMortgage: (
        homePrice: Double?,
        downPaymentPercent: Double?,
        interestRate: Double?,
        loanTermYears: Int?,
        propertyTaxAnnual: Double?,
        homeInsuranceAnnual: Double?,
        hoaMonthly: Double?
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
            .testTag("mortgage_calculator_screen")
    ) {
        Text(
            text = "Mortgage & Affordability",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
            color = Slate900
        )
        Text(
            text = "Calculate exact monthly payments and customize interest rates.",
            style = MaterialTheme.typography.bodyMedium,
            color = Teal600,
            modifier = Modifier.padding(bottom = 20.dp)
        )

        MortgageCalculatorCard(
            calculation = mortgageCalculation,
            onUpdateCalculation = onUpdateMortgage
        )

        Spacer(modifier = Modifier.height(30.dp))
    }
}
