package com.example.backend.translation;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.util.Locale;
import java.util.ResourceBundle;

@ApplicationScoped
public class TranslationService implements TranslationPort {

    LocaleConfig localeConfig;

    @Inject
    public TranslationService(LocaleConfig localeConfig) {
        this.localeConfig = localeConfig;
    }

    @Override
    public String translate(String key) {
        ResourceBundle bundle = ResourceBundle.getBundle("messages", localeConfig.getLocale());
        return bundle.getString(key);
    }

    @Override
    public String translate(String key, String locale) {
        ResourceBundle bundle = ResourceBundle.getBundle("messages", Locale.of(locale));
        return bundle.getString(key);
    }
}
