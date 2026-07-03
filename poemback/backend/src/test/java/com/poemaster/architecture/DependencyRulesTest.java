package com.poemaster.architecture;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.syntax.ArchRuleDefinition;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.stereotype.Service;

/**
 * ArchUnit 架构依赖规则测试。
 * 验证分层架构的依赖方向是否符合 AGENTS.md 规定。
 */
class DependencyRulesTest {

    private static JavaClasses importedClasses;

    @BeforeAll
    static void setUp() {
        importedClasses = new ClassFileImporter()
                .importPackages("com.poemaster");
    }

    @Test
    void controllersShouldNotDependOnServicesImpl() {
        ArchRule rule = ArchRuleDefinition.noClasses()
                .that().resideInAPackage("..controller..")
                .should().dependOnClassesThat()
                .resideInAPackage("..service..impl..");
        rule.check(importedClasses);
    }

    @Test
    void controllersShouldNotDependOnMappers() {
        ArchRule rule = ArchRuleDefinition.noClasses()
                .that().resideInAPackage("..controller..")
                .should().dependOnClassesThat()
                .resideInAPackage("..mapper..");
        rule.check(importedClasses);
    }

    @Test
    void servicesShouldNotDependOnControllers() {
        ArchRule rule = ArchRuleDefinition.noClasses()
                .that().resideInAPackage("..service..")
                .should().dependOnClassesThat()
                .resideInAPackage("..controller..");
        rule.check(importedClasses);
    }

    @Test
    void mappersShouldNotDependOnServicesOrControllers() {
        ArchRule rule = ArchRuleDefinition.noClasses()
                .that().resideInAPackage("..mapper..")
                .should().dependOnClassesThat()
                .resideInAnyPackage("..service..", "..controller..");
        rule.check(importedClasses);
    }

    @Test
    void servicesShouldNotDependOnOtherServiceImpls() {
        // 被 @Service 注解的实现类之间不应直接依赖（排除测试类）
        ArchRule rule = ArchRuleDefinition.noClasses()
                .that().areAnnotatedWith(Service.class)
                .and().resideInAPackage("..service..impl..")
                .should().dependOnClassesThat()
                .resideInAPackage("..service..impl..");
        rule.check(importedClasses);
    }

    @Test
    void servicesShouldNotAccessControllers() {
        ArchRule rule = ArchRuleDefinition.noClasses()
                .that().resideInAPackage("..service..")
                .should().accessClassesThat()
                .resideInAPackage("..controller..");
        rule.check(importedClasses);
    }

    @Test
    void websocketShouldNotDependOnControllers() {
        ArchRule rule = ArchRuleDefinition.noClasses()
                .that().resideInAPackage("..websocket..")
                .should().dependOnClassesThat()
                .resideInAPackage("..controller..");
        rule.check(importedClasses);
    }

    @Test
    void websocketShouldNotDependOnMappers() {
        ArchRule rule = ArchRuleDefinition.noClasses()
                .that().resideInAPackage("..websocket..")
                .should().dependOnClassesThat()
                .resideInAPackage("..mapper..");
        rule.check(importedClasses);
    }

    @Test
    void configShouldNotDependOnControllerOrServiceOrMapper() {
        ArchRule rule = ArchRuleDefinition.noClasses()
                .that().resideInAPackage("..config..")
                .should().dependOnClassesThat()
                .resideInAnyPackage("..controller..", "..service..", "..mapper..");
        rule.check(importedClasses);
    }

    @Test
    void utilShouldNotDependOnControllerOrServiceOrMapper() {
        ArchRule rule = ArchRuleDefinition.noClasses()
                .that().resideInAPackage("..util..")
                .should().dependOnClassesThat()
                .resideInAnyPackage("..controller..", "..service..", "..mapper..");
        rule.check(importedClasses);
    }

    @Test
    void securityShouldNotDependOnControllers() {
        ArchRule rule = ArchRuleDefinition.noClasses()
                .that().resideInAPackage("..security..")
                .should().dependOnClassesThat()
                .resideInAPackage("..controller..");
        rule.check(importedClasses);
    }

    @Test
    void schedulerShouldNotDependOnMappers() {
        ArchRule rule = ArchRuleDefinition.noClasses()
                .that().resideInAPackage("..scheduler..")
                .should().dependOnClassesThat()
                .resideInAPackage("..mapper..");
        rule.check(importedClasses);
    }

}
