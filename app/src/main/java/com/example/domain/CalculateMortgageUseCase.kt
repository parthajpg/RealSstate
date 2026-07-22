package com.example.domain

import com.example.data.model.MortgageCalculation

class CalculateMortgageUseCase {
    operator fun invoke(calculation: MortgageCalculation): MortgageCalculation {
        return calculation
    }
}
