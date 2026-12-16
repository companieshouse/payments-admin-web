package uk.gov.companieshouse.payments.admin.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.HashMap;
import java.util.Locale;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.context.MessageSource;
import org.springframework.context.support.ResourceBundleMessageSource;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.config.annotation.InterceptorRegistration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.i18n.LocaleChangeInterceptor;
import uk.gov.companieshouse.common.web.internationalisation.ChSessionLocaleResolver;
import uk.gov.companieshouse.common.web.internationalisation.SessionProvider;
import uk.gov.companieshouse.session.Session;


class MessageConfigTest {

    private MessageConfig messageConfig;
    private MessageSource messageSource;
    private LocaleResolver localeResolver;
    private SessionProvider sessionProvider;

    @BeforeEach
    void setUp() {
        messageConfig = new MessageConfig();
        messageSource = messageConfig.messageSource();
        sessionProvider = mock(SessionProvider.class);
        localeResolver = messageConfig.localeResolver(sessionProvider);
    }

    @Test
    @DisplayName("MessageSource includes local and shared message bundles")
    void testMessageSourceBeanConfiguration() {
        var resourceBundleMessageSource = assertInstanceOf(ResourceBundleMessageSource.class, messageSource);

        assertEquals(Set.of("locales/messages", "locales/common-messages"),
                resourceBundleMessageSource.getBasenameSet());
    }

    @Test
    @DisplayName("MessageSource resolves English language selector text")
    void testMessageSourceResolvesEnglishMessages() {
        assertEquals("English", messageSource.getMessage("label.lang.en", null, Locale.ENGLISH));
    }

    @Test
    @DisplayName("MessageSource resolves Welsh language selector text")
    void testMessageSourceResolvesWelshMessages() {
        assertEquals("Cymraeg", messageSource.getMessage("label.lang.cy", null, Locale.forLanguageTag("cy")));
    }

    @Test
    @DisplayName("MessageSource resolves local refund messages in English")
    void testMessageSourceResolvesLocalEnglishMessages() {
        assertEquals("Payment service refunds",
                messageSource.getMessage("refund.summary.heading", null, Locale.ENGLISH));
    }

    @Test
    @DisplayName("MessageSource resolves local refund messages in Welsh")
    void testMessageSourceResolvesLocalWelshMessages() {
        Locale welsh = Locale.forLanguageTag("cy");

        assertEquals("Ail-geisio ad-daliadau",
                messageSource.getMessage("refund.summary.retry", null, welsh));
        assertEquals("Lanlwytho ffeil ad-daliad",
                messageSource.getMessage("refund.summary.upload-file", null, welsh));
        assertEquals("Mae 3 ad-daliadau wedi methu",
                messageSource.getMessage("refund.summary.failed-count", new Object[] {3}, welsh));
        assertEquals("Ad-daliadau gwasanaeth taliadau",
                messageSource.getMessage("refund.summary.heading", null, welsh));
    }

    @Test
    @DisplayName("MessageSource resolves shared common-web-java footer messages")
    void testMessageSourceResolvesSharedFooterMessages() {
        assertEquals("Cookies", messageSource.getMessage("label.footer.cookies", null, Locale.ENGLISH));
        assertEquals("Cwcis", messageSource.getMessage("label.footer.cookies", null, Locale.forLanguageTag("cy")));
    }

    @Test
    @DisplayName("Resolves to English when no language is stored in the CH session")
    void testResolveDefaultLocale() {
        when(sessionProvider.getSessionDataFromContext()).thenReturn(new HashMap<>());

        var request = new MockHttpServletRequest();

        assertInstanceOf(ChSessionLocaleResolver.class, localeResolver);
        assertEquals(Locale.ENGLISH, localeResolver.resolveLocale(request));
    }

    @Test
    @DisplayName("Selected Welsh locale is retained in the CH session")
    void testSetLocale() {
        var session = mock(Session.class);
        var sessionData = new HashMap<String, Object>();
        when(sessionProvider.getSessionFromContext()).thenReturn(session);
        when(sessionProvider.getSessionDataFromContext()).thenReturn(sessionData);
        when(session.getData()).thenReturn(sessionData);

        var request = new MockHttpServletRequest();
        var response = new MockHttpServletResponse();
        var welsh = Locale.forLanguageTag("cy");

        localeResolver.setLocale(request, response, welsh);

        assertEquals("cy", sessionData.get("lang"));
        verify(session).store();
        assertEquals(welsh, localeResolver.resolveLocale(new MockHttpServletRequest()));
    }
    @Test
    @DisplayName("Language selection uses the lang request parameter")
    void testLocaleChangeInterceptorConfiguration() {
        assertEquals("lang", messageConfig.localeChangeInterceptor().getParamName());
    }

    @Test
    @DisplayName("Excludes healthcheck endpoint from locale change interceptor")
    void testExcludeHealthcheckFromLocaleChangeInterceptor() {
        InterceptorRegistry registry = mock(InterceptorRegistry.class);
        InterceptorRegistration registration = mock(InterceptorRegistration.class);

        when(registry.addInterceptor(any(LocaleChangeInterceptor.class))).thenReturn(registration);

        new MessageConfig().addInterceptors(registry);

        verify(registration).excludePathPatterns("/admin/payments/healthcheck");
    }
}
