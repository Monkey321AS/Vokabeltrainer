package com.aschmid.vocabtrainer;

import com.aschmid.vocabtrainer.config.KeycloakTestConfig;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
@Import(KeycloakTestConfig.class)
class VocabTrainerApiApplicationTests {

  @Test
  void contextLoads() {
  }

}
