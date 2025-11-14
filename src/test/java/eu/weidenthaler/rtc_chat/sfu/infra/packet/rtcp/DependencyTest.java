package eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

public class DependencyTest {
    @Test
    public void testPacketParserDependency() {
        ArchRule rule = noClasses().should().dependOnClassesThat().resideInAPackage("eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.parser..");

        JavaClasses importedClasses = new ClassFileImporter().importPackages("eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.packet");
        rule.check(importedClasses);
    }

}
