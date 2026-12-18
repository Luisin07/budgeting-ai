package dio.budgeting.application;

import dio.budgeting.domain.Category;
import dio.budgeting.domain.Transaction;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class SummarizeTransactionsByCategoryUseCaseTest {
    private final InMemoryTransactionRepository repository = new InMemoryTransactionRepository();
    private final SummarizeTransactionsByCategoryUseCase useCase =
            new SummarizeTransactionsByCategoryUseCase(repository);

    @Test
    void should_sumOnlyRequestedCategory() {
        repository.save(new Transaction("Mercado", 8050, Category.GROCERIES));
        repository.save(new Transaction("Feira", 1975, Category.GROCERIES));
        repository.save(new Transaction("Gasolina", 20000, Category.AUTO));

        var summary = useCase.execute(Category.GROCERIES);

        assertThat(summary.category()).isEqualTo("GROCERIES");
        assertThat(summary.transactionCount()).isEqualTo(2);
        assertThat(summary.total()).isEqualTo(100.25);
    }

    @Test
    void should_returnZero_when_categoryHasNoTransactions() {
        var summary = useCase.execute(Category.PHARMA);

        assertThat(summary.transactionCount()).isZero();
        assertThat(summary.total()).isZero();
    }
}
