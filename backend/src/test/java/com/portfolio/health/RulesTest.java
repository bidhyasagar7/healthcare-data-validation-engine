package com.portfolio.health;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
class RulesTest {@Test void valid(){assertTrue(Rules.validate("C-1","M-1","2020-01-01","10.25",new BigDecimal("100")).isEmpty());} @Test void invalid(){assertEquals(4,Rules.validate("","","bad","-1",new BigDecimal("100")).size());} @Test void limit(){assertTrue(Rules.validate("C","M","2020-01-01","101",new BigDecimal("100")).contains("INVALID_AMOUNT"));}}
