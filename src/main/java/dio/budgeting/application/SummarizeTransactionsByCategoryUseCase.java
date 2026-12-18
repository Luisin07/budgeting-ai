package dio.budgeting.application;

import dio.budgeting.application.output.CategorySummaryOutput;
import dio.budgeting.domain.Category;
import dio.budgeting.domain.Transaction;
import dio.budgeting.domain.TransactionRepository;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

@Service
public class SummarizeTransactionsByCategoryUseCase {
    private final TransactionRepository transactionRepository;

    public SummarizeTransactionsByCategoryUseCase(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    @Tool(name = "summarize-transactions-by-category",
            description = "Calcula o total gasto, em reais, e a quantidade de transações de uma categoria")
    public CategorySummaryOutput execute(@ToolParam(description = "Categoria de uma transação") Category category) {
        // ===== BLOCO 1: soma_em_centavos (cálculo no código, não na IA) =====
        var transactions = transactionRepository.findAllByCategory(category);
        var totalInCents = transactions.stream().mapToLong(Transaction::getAmount).sum();

        return CategorySummaryOutput.of(category, transactions.size(), totalInCents);
    }
}
