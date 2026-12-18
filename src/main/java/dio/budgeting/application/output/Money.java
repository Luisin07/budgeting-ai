package dio.budgeting.application.output;

import java.math.BigDecimal;

final class Money {
    private Money() {
    }

    // ===== BLOCO 1: converte_centavos_para_reais =====
    static double toReais(long cents) {
        return BigDecimal.valueOf(cents, 2).doubleValue();
    }
}
