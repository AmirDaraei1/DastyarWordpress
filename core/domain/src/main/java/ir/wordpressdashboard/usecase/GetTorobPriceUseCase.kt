package ir.wordpressdashboard.usecase

import ir.wordpressdashboard.model.TorobPriceInfo
import ir.wordpressdashboard.repository.SalesEngineRepository
import javax.inject.Inject

class GetTorobPriceUseCase @Inject constructor(
    private val repository: SalesEngineRepository
) {
    suspend operator fun invoke(productName: String): TorobPriceInfo =
        repository.getTorobPrice(productName)
}
