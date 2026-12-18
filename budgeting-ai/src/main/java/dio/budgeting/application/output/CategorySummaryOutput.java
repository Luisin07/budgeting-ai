package dio.budgeting.application.output;

import dio.budgeting.domain.Category;

public record CategorySummaryOutput(String category, int transactionCount, double total) {
    public static CategorySummaryOutput of(Category category, int transactionCount, long totalInCents) {
        return new CategorySummaryOutput(category.name(), transactionCount, Money.toReais(totalInCents));
    }
}
