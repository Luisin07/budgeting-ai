package dio.budgeting.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TransactionTest {

    @Test
    void should_createTransaction_when_dataIsValid() {
        var transaction = new Transaction("Mercado", 8000, Category.GROCERIES);

        assertThat(transaction.getId()).isNotNull();
        assertThat(transaction.getAmount()).isEqualTo(8000);
    }

    @Test
    void should_reject_when_amountIsZeroOrNegative() {
        assertThatThrownBy(() -> new Transaction("Mercado", 0, Category.GROCERIES))
                .isInstanceOf(InvalidTransactionException.class);
        assertThatThrownBy(() -> new Transaction("Mercado", -100, Category.GROCERIES))
                .isInstanceOf(InvalidTransactionException.class);
    }

    @Test
    void should_reject_when_descriptionIsMissing() {
        assertThatThrownBy(() -> new Transaction(null, 8000, Category.GROCERIES))
                .isInstanceOf(InvalidTransactionException.class);
        assertThatThrownBy(() -> new Transaction("  ", 8000, Category.GROCERIES))
                .isInstanceOf(InvalidTransactionException.class);
    }

    @Test
    void should_reject_when_categoryIsMissing() {
        assertThatThrownBy(() -> new Transaction("Mercado", 8000, null))
                .isInstanceOf(InvalidTransactionException.class);
    }
}
