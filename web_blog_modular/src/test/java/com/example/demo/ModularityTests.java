package com.example.demo;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;
import org.springframework.modulith.docs.Documenter;

class ModularityTests {

    private final ApplicationModules modules = ApplicationModules.of(WebSpringBootApplication.class);

    /** Thất bại nếu có vòng phụ thuộc hoặc module truy cập vào phần internal của module khác. */
    @Test
    void verifiesModularStructure() {
        modules.verify();
    }

    /** Sinh sơ đồ module vào target/spring-modulith-docs. */
    @Test
    void writesDocumentation() {
        new Documenter(modules).writeModulesAsPlantUml().writeIndividualModulesAsPlantUml();
    }
}
