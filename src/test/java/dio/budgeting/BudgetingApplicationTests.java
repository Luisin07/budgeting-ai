package dio.budgeting;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "spring.ai.openai.api-key=chave-falsa-para-teste")
class BudgetingApplicationTests {

    @Test
    void contextLoads() {
    }

}
