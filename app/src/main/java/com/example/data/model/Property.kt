package com.example.data.model

import androidx.annotation.DrawableRes

enum class PropertyType(val displayName: String) {
    ALL("All Types"),
    SINGLE_FAMILY("Single Family"),
    CONDO("Condo / Apt"),
    TOWNHOUSE("Townhouse"),
    LUXURY_VILLA("Luxury Villa"),
    MULTI_FAMILY("Multi-Family")
}

enum class ListingStatus(val displayName: String, val badgeColorHex: Long) {
    FOR_SALE("For Sale", 0xFF0D9488),
    NEW_LISTING("New Listing", 0xFF059669),
    PRICE_DROP("Price Drop", 0xFFE11D48),
    OPEN_HOUSE("Open House", 0xFFD97706),
    FOR_RENT("For Rent", 0xFF2563EB)
}

data class PriceHistoryItem(
    val date: String,
    val event: String,
    val price: Double,
    val priceChangePercent: String? = null
)

data class SchoolInfo(
    val name: String,
    val rating: Int, // 1 to 10
    val grades: String,
    val distanceMiles: Double
)

data class AgentInfo(
    val id: String,
    val name: String,
    val title: String,
    val rating: Double,
    val reviewCount: Int,
    val phone: String,
    val email: String,
    val salesCount: Int
)

data class Property(
    val id: String,
    val title: String,
    val address: String,
    val city: String,
    val state: String,
    val zipCode: String,
    val price: Double,
    val originalPrice: Double = price,
    val bedrooms: Int,
    val bathrooms: Double,
    val squareFeet: Int,
    val lotSizeSqFt: Int,
    val yearBuilt: Int,
    val propertyType: PropertyType,
    val listingStatus: ListingStatus,
    val latitude: Double,
    val longitude: Double,
    val description: String,
    val imageUrls: List<String>,
    val amenities: List<String>,
    val hoaFeeMonthly: Double = 0.0,
    val annualPropertyTax: Double,
    val estimatedMonthlyInsurance: Double = 150.0,
    val havenEstimatedValue: Double,
    val walkScore: Int,
    val priceHistory: List<PriceHistoryItem>,
    val nearbySchools: List<SchoolInfo>,
    val listingAgent: AgentInfo,
    val isFavorite: Boolean = false,
    val userNotes: String = "",
    val daysOnMarket: Int = 5
)

data class FilterState(
    val query: String = "",
    val selectedPropertyType: PropertyType = PropertyType.ALL,
    val minPrice: Double = 0.0,
    val maxPrice: Double = 10000000.0,
    val minBeds: Int = 0,
    val minBaths: Int = 0,
    val selectedStatus: ListingStatus? = null,
    val hasPool: Boolean = false,
    val hasWaterfront: Boolean = false,
    val hasAirConditioning: Boolean = false,
    val hasGarage: Boolean = false,
    val sortBy: SortOption = SortOption.RECOMMENDED
)

enum class SortOption(val label: String) {
    RECOMMENDED("Recommended"),
    PRICE_LOW_HIGH("Price: Low to High"),
    PRICE_HIGH_LOW("Price: High to Low"),
    NEWEST("Newest Listings"),
    SQFT_HIGH_LOW("Largest Sq Ft")
}

data class MortgageCalculation(
    val homePrice: Double = 1250000.0,
    val downPaymentPercent: Double = 20.0,
    val interestRate: Double = 6.5,
    val loanTermYears: Int = 30,
    val propertyTaxAnnual: Double = 14500.0,
    val homeInsuranceAnnual: Double = 2100.0,
    val hoaMonthly: Double = 350.0
) {
    val downPaymentAmount: Double
        get() = homePrice * (downPaymentPercent / 100.0)

    val loanAmount: Double
        get() = homePrice - downPaymentAmount

    val monthlyPrincipalAndInterest: Double
        get() {
            if (loanAmount <= 0) return 0.0
            val monthlyRate = (interestRate / 100.0) / 12.0
            val numberOfPayments = loanTermYears * 12
            if (monthlyRate == 0.0) return loanAmount / numberOfPayments
            return loanAmount * (monthlyRate * Math.pow(1.0 + monthlyRate, numberOfPayments.toDouble())) /
                    (Math.pow(1.0 + monthlyRate, numberOfPayments.toDouble()) - 1.0)
        }

    val monthlyPropertyTax: Double
        get() = propertyTaxAnnual / 12.0

    val monthlyInsurance: Double
        get() = homeInsuranceAnnual / 12.0

    val totalMonthlyPayment: Double
        get() = monthlyPrincipalAndInterest + monthlyPropertyTax + monthlyInsurance + hoaMonthly
}
