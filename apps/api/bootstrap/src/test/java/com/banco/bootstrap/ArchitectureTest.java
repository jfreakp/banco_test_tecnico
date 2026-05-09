package com.banco.bootstrap;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

class ArchitectureTest {

    private final JavaClasses classes = new ClassFileImporter()
            .importPackages("com.banco");

    @Test
    void domain_must_not_depend_on_application() {
        ArchRule rule = noClasses()
                .that().resideInAPackage("com.banco.domain..")
                .should().dependOnClassesThat()
                .resideInAPackage("com.banco.application..");
        rule.check(classes);
    }

    @Test
    void domain_must_not_depend_on_infrastructure() {
        ArchRule rule = noClasses()
                .that().resideInAPackage("com.banco.domain..")
                .should().dependOnClassesThat()
                .resideInAPackage("com.banco.infrastructure..");
        rule.check(classes);
    }

    @Test
    void application_must_not_depend_on_infrastructure() {
        ArchRule rule = noClasses()
                .that().resideInAPackage("com.banco.application..")
                .should().dependOnClassesThat()
                .resideInAPackage("com.banco.infrastructure..");
        rule.check(classes);
    }

    @Test
    void application_must_not_depend_on_web() {
        ArchRule rule = noClasses()
                .that().resideInAPackage("com.banco.application..")
                .should().dependOnClassesThat()
                .resideInAPackage("com.banco.web..");
        rule.check(classes);
    }
}
