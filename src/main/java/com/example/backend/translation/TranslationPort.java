package com.example.backend.translation;

public interface TranslationPort {
    String translate(String text);

    String translate(String key, String locale);
}
