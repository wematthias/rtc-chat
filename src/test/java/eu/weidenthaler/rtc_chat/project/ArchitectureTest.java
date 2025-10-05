package eu.weidenthaler.rtc_chat.project;

import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

public class ArchitectureTest {

    @Test
    public void noCyclesTest() {
        slices().matching("eu.weidenthaler.(*)..").should().beFreeOfCycles();
    }
}
