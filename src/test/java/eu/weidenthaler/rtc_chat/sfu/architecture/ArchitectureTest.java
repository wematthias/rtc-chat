package eu.weidenthaler.rtc_chat.sfu.architecture;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

public class ArchitectureTest {
    @Test
    public void interContextDependencyTest() {
        ArchRule rule = noClasses().should().dependOnClassesThat().resideInAPackage("eu.weidenthaler.rtc_chat.signaling..");

        JavaClasses importedClasses = new ClassFileImporter().importPackages("eu.weidenthaler.rtc_chat.sfu");
        rule.check(importedClasses);
    }

    @Test
    public void noCyclesTest() {
        slices().matching("eu.weidenthaler.sfu.(*)..").should().beFreeOfCycles();
    }
}
