package com.payflow.app;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.library.dependencies.SlicesRuleDefinition;

import java.util.Arrays;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

/**
 * The rule that keeps a modular monolith modular.
 *
 * <p>A bounded context may only reach the outside world through {@code com.payflow.contracts}
 * (ports and events). The moment one module imports another module's entity or repository, this
 * test goes red - which is exactly the failure you want BEFORE it becomes a runtime failure in
 * production.
 */
@AnalyzeClasses(packages = "com.payflow", importOptions = ImportOption.DoNotIncludeTests.class)
class ModuleBoundaryTest {

    private static final String[] CONTEXTS = {"account", "payment", "ledger", "fraud", "notification"};

    @ArchTest
    static final ArchRule account_talks_only_through_contracts = isolatedFromOtherContexts("account");

    @ArchTest
    static final ArchRule payment_talks_only_through_contracts = isolatedFromOtherContexts("payment");

    @ArchTest
    static final ArchRule ledger_talks_only_through_contracts = isolatedFromOtherContexts("ledger");

    @ArchTest
    static final ArchRule fraud_talks_only_through_contracts = isolatedFromOtherContexts("fraud");

    @ArchTest
    static final ArchRule notification_talks_only_through_contracts = isolatedFromOtherContexts("notification");

    @ArchTest
    static final ArchRule contexts_have_no_cycles =
            SlicesRuleDefinition.slices()
                    .matching("com.payflow.(*)..")
                    .should().beFreeOfCycles();

    private static ArchRule isolatedFromOtherContexts(String context) {
        String[] otherContextPackages = Arrays.stream(CONTEXTS)
                .filter(c -> !c.equals(context))
                .map(c -> "com.payflow." + c + "..")
                .toArray(String[]::new);

        return noClasses()
                .that().resideInAPackage("com.payflow." + context + "..")
                .should().dependOnClassesThat().resideInAnyPackage(otherContextPackages)
                .because(context + " must only talk to other contexts through com.payflow.contracts")
                .as("context '%s' must not depend on another context");
    }
}
