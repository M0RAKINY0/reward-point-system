package com.rewardpoint.system.infrastructure.web;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import jakarta.servlet.ServletException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.web.servlet.HandlerMapping;

import java.io.IOException;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class RequestAuditFilterTest {

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void recordsOperationStatusDurationOutcomeAndAuthenticatedUser() throws ServletException, IOException {
        UUID userId = UUID.randomUUID();
        Logger logger = (Logger) LoggerFactory.getLogger("request.audit");
        ListAppender<ILoggingEvent> appender = new ListAppender<>();
        appender.start();
        logger.addAppender(appender);

        try {
            SecurityContextHolder.getContext().setAuthentication(
                    new TestingAuthenticationToken(userId.toString(), null, "ROLE_USER"));
            MockHttpServletRequest request = new MockHttpServletRequest("GET",
                    "/api/v1/users/" + userId + "/wallet");
            request.setAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE,
                    "/api/v1/users/{userId}/wallet");
            MockHttpServletResponse response = new MockHttpServletResponse();

            new RequestAuditFilter().doFilter(request, response, new MockFilterChain());

            ILoggingEvent event = appender.list.get(0);
            assertThat(event.getMessage()).isEqualTo("request.completed");
            assertThat(event.getMDCPropertyMap())
                    .containsEntry("audit.operation", "GET_/api/v1/users/{userId}/wallet")
                    .containsEntry("audit.status", "200")
                    .containsEntry("audit.userId", userId.toString())
                    .containsEntry("audit.outcome", "SUCCESS")
                    .containsKey("audit.durationMs");
        } finally {
            logger.detachAppender(appender);
            appender.stop();
        }
    }
}
