package dio.budgeting.application;

import dio.budgeting.application.input.PersistTransactionInput;
import dio.budgeting.domain.Category;
import dio.budgeting.domain.InvalidTransactionException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PersistTransactionUseCaseTest {
    private final InMemoryTransactionRepository repository = new InMemoryTransactionRepository();
    private final PersistTransactionUseCase useCase = new PersistTransactionUseCase(repository);

    @Test
    void should_returnValueInReais_when_amountIsInCents() {
        var output = useCase.execute(new PersistTransactionInput("Mercado", 8050, Category.GROCERIES));

        assertThat(output.value()).isEqualTo(80.50);
    }

    @Test
    void should_notSave_when_transactionIsInvalid() {
        assertThatThrownBy(() -> useCase.execute(new PersistTransactionInput("Mercado", 0, Category.GROCERIES)))
                .isInstanceOf(InvalidTransactionException.class);

        assertThat(repository.findAllByCategory(Category.GROCERIES)).isEmpty();
    }
}
