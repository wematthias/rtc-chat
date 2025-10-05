package eu.weidenthaler.rtc_chat.signaling.architecture;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

public class ArchitectureTest {
    @Test
    public void interContextDependencyTest() {
        ArchRule rule = noClasses().should().dependOnClassesThat().resideInAPackage("eu.weidenthaler.rtc_chat.sfu..");

        JavaClasses importedClasses = new ClassFileImporter().importPackages("eu.weidenthaler.rtc_chat.signaling");
        rule.check(importedClasses);
    }

    @Test
    public void messageDependencyTest() {
        ArchRule entityRule = noClasses().should().dependOnClassesThat().resideInAPackage("eu.weidenthaler.rtc_chat.signaling.entity..");
        ArchRule websocketRule = noClasses().should().dependOnClassesThat().resideInAPackage("eu.weidenthaler.rtc_chat.signaling.websocket..");
        ArchRule eventRule = noClasses().should().dependOnClassesThat().resideInAPackage("eu.weidenthaler.rtc_chat.signaling.event..");

        JavaClasses importedClasses = new ClassFileImporter().importPackages("eu.weidenthaler.rtc_chat.signaling.messages");
        entityRule.check(importedClasses);
        websocketRule.check(importedClasses);
        eventRule.check(importedClasses);
    }

    @Test
    public void entityDependencyTest() {
        ArchRule entityRule = noClasses().should()
                .dependOnClassesThat().resideInAnyPackage(
                        "..signaling.event.application..",
                                "..signaling.messages..",
                                "..signaling.service..",
                                "..signaling.websocket.."
                );

        JavaClasses importedClasses = new ClassFileImporter().importPackages("eu.weidenthaler.rtc_chat.signaling.entity..");
        entityRule.check(importedClasses);
    }

    @Test
    public void noCyclesTest() {
        slices().matching("eu.weidenthaler.signaling.(*)..").should().beFreeOfCycles();
    }

}
