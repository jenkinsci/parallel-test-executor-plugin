package org.jenkinsci.plugins.parallel_test_executor;

import static org.junit.jupiter.api.Assertions.assertEquals;

import hudson.model.FreeStyleProject;
import java.util.ArrayList;
import org.jenkinsci.plugins.parallel_test_executor.testmode.JavaClassName;
import org.junit.jupiter.api.Test;
import org.jvnet.hudson.test.Issue;
import org.jvnet.hudson.test.JenkinsRule;
import org.jvnet.hudson.test.junit.jupiter.WithJenkins;

@WithJenkins
class ParallelTestExecutorConfigurationTest {

    @Test
    @Issue("https://github.com/jenkinsci/parallel-test-executor-plugin/issues/365")
    void javaClassNameRemainsSelectedOnConfigure(JenkinsRule jenkinsRule) throws Exception {
        FreeStyleProject project = jenkinsRule.createFreeStyleProject();
        ParallelTestExecutor builder = new ParallelTestExecutor(
                new CountDrivenParallelism(1), "worker", "exclusions.txt", "reports/*.xml", true, new ArrayList<>());
        JavaClassName mode = new JavaClassName();
        builder.setTestMode(mode);
        project.getBuildersList().add(builder);
        project.save();

        try (var client = jenkinsRule.createWebClient()) {
            var page = client.getPage(project, "configure");
            String label = mode.getDescriptor().getDisplayName();
            String option = "//select/option[normalize-space(.)='" + label + "']";
            assertEquals(1, page.getByXPath(option).size(), "Expected exactly one option for " + label);
            assertEquals(1, page.getByXPath(option + "[@selected]").size(), "Expected selected mode: " + label);
        }
    }
}
