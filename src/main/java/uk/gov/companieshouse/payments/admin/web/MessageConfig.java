package uk.gov.companieshouse.payments.admin.web;

import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.ResourceBundleMessageSource;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.i18n.LocaleChangeInterceptor;
import uk.gov.companieshouse.common.web.internationalisation.ChSessionLocaleResolver;
import uk.gov.companieshouse.common.web.internationalisation.SessionProvider;

import java.util.Locale;

@Configuration
public class MessageConfig implements WebMvcConfigurer {
    private static final String HEALTHCHECK_PATH = "/admin/payments/healthcheck";

    @Bean
    public MessageSource messageSource() {
        var messageSource = new ResourceBundleMessageSource();

        messageSource.setBasenames("locales/messages", "locales/common-messages");
        messageSource.setDefaultEncoding("UTF-8");
        return messageSource;
    }

    /**
     * Provides access to the current CH session.
     *
     * @return the shared session provider
     */
    @Bean
    public SessionProvider sessionProvider() {
        return new SessionProvider();
    }

    /**
     * Creates a locale resolver that reads the language preference from the
     * shared CH session, defaulting to English when no preference is present.
     *
     * @param sessionProvider the provider of the current CH session
     * @return the shared session locale resolver
     */
    @Bean
    public LocaleResolver localeResolver(SessionProvider sessionProvider) {
        return new ChSessionLocaleResolver(sessionProvider, Locale.ENGLISH);
    }

    @Bean
    public LocaleChangeInterceptor localeChangeInterceptor() {
        var localeChangeInterceptor = new LocaleChangeInterceptor();
        localeChangeInterceptor.setParamName("lang");
        // Ignore malformed values such as ?lang=<script> instead of returning a 500 error page.
        localeChangeInterceptor.setIgnoreInvalidLocale(true);
        return localeChangeInterceptor;
    }

    /**
     * Registers language switching, excluding the health check.
     *
     * @param registry the interceptor registry
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(localeChangeInterceptor())
                .excludePathPatterns(HEALTHCHECK_PATH);
    }
}
