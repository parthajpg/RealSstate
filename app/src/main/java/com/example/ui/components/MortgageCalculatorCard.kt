package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.MortgageCalculation
import com.example.ui.theme.Amber500
import com.example.ui.theme.Slate800
import com.example.ui.theme.Slate900
import com.example.ui.theme.Teal600
import java.text.NumberFormat
import java.util.Locale

@Composable
fun MortgageCalculatorCard(
    calculation: MortgageCalculation,
    onUpdateCalculation: (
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
    val currencyFormatter = remember {
        NumberFormat.getCurrencyInstance(Locale.US).apply {
            maximumFractionDigits = 0
        }
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("mortgage_calculator_card")
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = "Estimated Monthly Payment",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Slate900
            )

            // Huge Payment Total Header
            Text(
                text = "${currencyFormatter.format(calculation.totalMonthlyPayment)} / mo",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.ExtraBold,
                color = Teal600,
                modifier = Modifier.padding(vertical = 4.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Multi-color Breakdown Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
                    .clip(RoundedCornerShape(6.dp))
            ) {
                val total = calculation.totalMonthlyPayment.coerceAtLeast(1.0)
                val piWeight = (calculation.monthlyPrincipalAndInterest / total).toFloat()
                val taxWeight = (calculation.monthlyPropertyTax / total).toFloat()
                val insWeight = (calculation.monthlyInsurance / total).toFloat()
                val hoaWeight = (calculation.hoaMonthly / total).toFloat()

                Box(
                    modifier = Modifier
                        .weight(piWeight.coerceAtLeast(0.01f))
                        .background(Teal600)
                )
                Box(
                    modifier = Modifier
                        .weight(taxWeight.coerceAtLeast(0.01f))
                        .background(Amber500)
                )
                Box(
                    modifier = Modifier
                        .weight(insWeight.coerceAtLeast(0.01f))
                        .background(Color(0xFF3B82F6))
                )
                Box(
                    modifier = Modifier
                        .weight(hoaWeight.coerceAtLeast(0.01f))
                        .background(Color(0xFF8B5CF6))
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Cost Items Legend
            PaymentLegendRow(
                label = "Principal & Interest",
                amount = currencyFormatter.format(calculation.monthlyPrincipalAndInterest),
                color = Teal600
            )
            PaymentLegendRow(
                label = "Property Taxes",
                amount = currencyFormatter.format(calculation.monthlyPropertyTax),
                color = Amber500
            )
            PaymentLegendRow(
                label = "Homeowners Insurance",
                amount = currencyFormatter.format(calculation.monthlyInsurance),
                color = Color(0xFF3B82F6)
            )
            PaymentLegendRow(
                label = "HOA Fees",
                amount = currencyFormatter.format(calculation.hoaMonthly),
                color = Color(0xFF8B5CF6)
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Adjustable Sliders
            Text(
                text = "Home Price: ${currencyFormatter.format(calculation.homePrice)}",
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = Slate900
            )
            Slider(
                value = calculation.homePrice.toFloat(),
                onValueChange = { onUpdateCalculation(it.toDouble(), null, null, null, null, null, null) },
                valueRange = 100000f..5000000f,
                colors = SliderDefaults.colors(thumbColor = Teal600, activeTrackColor = Teal600)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Down Payment (${calculation.downPaymentPercent.toInt()}%)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = Slate900
                )
                Text(
                    text = currencyFormatter.format(calculation.downPaymentAmount),
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = Teal600
                )
            }
            Slider(
                value = calculation.downPaymentPercent.toFloat(),
                onValueChange = { onUpdateCalculation(null, it.toDouble(), null, null, null, null, null) },
                valueRange = 5f..50f,
                colors = SliderDefaults.colors(thumbColor = Teal600, activeTrackColor = Teal600)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Interest Rate (${String.format(Locale.US, "%.2f", calculation.interestRate)}%)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = Slate900
                )
            }
            Slider(
                value = calculation.interestRate.toFloat(),
                onValueChange = { onUpdateCalculation(null, null, it.toDouble(), null, null, null, null) },
                valueRange = 3.0f..10.0f,
                colors = SliderDefaults.colors(thumbColor = Teal600, activeTrackColor = Teal600)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Loan Term Choice
            Text(
                text = "Loan Term",
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = Slate900
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(top = 4.dp)
            ) {
                listOf(15, 30).forEach { term ->
                    FilterChip(
                        selected = calculation.loanTermYears == term,
                        onClick = { onUpdateCalculation(null, null, null, term, null, null, null) },
                        label = { Text("$term-Year Fixed") }
                    )
                }
            }
        }
    }
}

@Composable
private fun PaymentLegendRow(
    label: String,
    amount: String,
    color: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = label, fontSize = 13.sp, color = Slate800)
        }
        Text(text = amount, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Slate900)
    }
}
